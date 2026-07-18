package com.eduhub.trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eduhub.api.client.CourseClient;
import com.eduhub.api.client.UserClient;
import com.eduhub.api.dto.course.CourseDTO;
import com.eduhub.api.dto.user.BalanceDTO;
import com.eduhub.common.constants.ErrorInfo;
import com.eduhub.common.exceptions.BizIllegalException;
import com.eduhub.common.utils.UserContext;
import com.eduhub.trade.dto.OrderCreateDTO;
import com.eduhub.trade.entity.Order;
import com.eduhub.trade.mapper.OrderMapper;
import com.eduhub.trade.service.OrderService;
import com.eduhub.trade.vo.OrderConfirmVO;
import com.eduhub.trade.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 订单服务实现类
 * 核心功能：预下单、创建订单（Feign跨服务调用）、取消订单、超时批量取消
 * 注意：生产环境应使用 Seata @GlobalTransactional 替代本地 @Transactional
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final CourseClient courseClient;  // Feign 调用课程服务
    private final UserClient userClient;      // Feign 调用用户服务
    private final RabbitTemplate rabbitTemplate;

    /**
     * 预下单：查询课程信息，返回确认页面数据
     */
    @Override
    public OrderConfirmVO prePlaceOrder(Long courseId) {
        var courseRes = courseClient.getCourseById(courseId);
        CourseDTO course = courseRes != null ? courseRes.getData() : null;
        if (course == null) {
            throw new BizIllegalException(ErrorInfo.MSG_COURSE_NOT_FOUND);
        }
        return new OrderConfirmVO(course.getId(), course.getName(), course.getPrice(), "确认下单");
    }

    /**
     * 创建订单（核心方法，跨3个服务的分布式事务）
     * 流程：Feign扣课程库存 → Feign扣用户余额 → 本地保存订单 → MQ通知
     * 生产环境需在方法上加 @GlobalTransactional（Seata）
     */
    @Override
    @Transactional
    public OrderVO createOrder(OrderCreateDTO dto) {
        Long userId = UserContext.getUser();

        // 0. 检查是否已购买过该课程
        LambdaQueryWrapper<Order> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(Order::getUserId, userId)
                .eq(Order::getCourseId, dto.getCourseId())
                .eq(Order::getStatus, "PAID");
        Long existCount = orderMapper.selectCount(existWrapper);
        if (existCount > 0) {
            throw new BizIllegalException("您已购买过该课程，无需重复购买");
        }

        // 1. 查询课程信息
        var courseRes = courseClient.getCourseById(dto.getCourseId());
        CourseDTO course = courseRes != null ? courseRes.getData() : null;
        if (course == null) {
            throw new BizIllegalException(ErrorInfo.MSG_COURSE_NOT_FOUND);
        }

        // 2. Feign 调用课程服务扣减库存（带分布式锁）
        courseClient.deductStock(dto.getCourseId());

        // 3. Feign 调用用户服务扣减余额
        BalanceDTO balanceDTO = new BalanceDTO();
        balanceDTO.setAmount(course.getPrice());
        userClient.deductBalance(userId, balanceDTO);

        // 4. 本地保存订单（状态直接为 PAID，模拟支付成功）
        Order order = new Order();
        order.setUserId(userId);
        order.setCourseId(dto.getCourseId());
        order.setAmount(course.getPrice());
        order.setStatus("PAID");
        orderMapper.insert(order);

        // 5. 添加用户已购课程
        userClient.addPurchasedCourse(userId, dto.getCourseId());

        // 6. 发送 MQ 通知（AI 服务等可监听订单创建事件）
        try {
            rabbitTemplate.convertAndSend("order.change.exchange", "order.change",
                    Map.of("orderId", order.getId(), "status", "PAID"));
        } catch (Exception e) {
            log.warn("订单创建消息发送失败: orderId={}", order.getId(), e);
        }

        return new OrderVO(order.getId(), order.getCourseId(), course.getName(),
                order.getAmount(), order.getStatus(), order.getCreateTime(), null);
    }

    @Override
    public List<OrderVO> listUserOrders() {
        Long userId = UserContext.getUser();
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId).orderByDesc(Order::getCreateTime);
        List<Order> orders = orderMapper.selectList(wrapper);

        return orders.stream().map(order -> {
            String courseName = "";
            try {
                var courseRes = courseClient.getCourseById(order.getCourseId());
                CourseDTO course = courseRes != null ? courseRes.getData() : null;
                if (course != null) {
                    courseName = course.getName();
                }
            } catch (Exception e) {
                log.warn("查询课程信息失败: courseId={}", order.getCourseId());
            }
            return new OrderVO(order.getId(), order.getCourseId(), courseName,
                    order.getAmount(), order.getStatus(), order.getCreateTime(), order.getPayTime());
        }).collect(Collectors.toList());
    }

    /**
     * 手动取消订单
     * 仅 UNPAID 状态可取消，取消后恢复课程库存
     */
    @Override
    @Transactional
    public void cancelOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizIllegalException(ErrorInfo.MSG_ORDER_NOT_FOUND);
        }
        if (!"UNPAID".equals(order.getStatus())) {
            throw new BizIllegalException(ErrorInfo.MSG_ORDER_STATUS);
        }
        order.setStatus("CANCELLED");
        orderMapper.updateById(order);

        // 恢复课程库存
        try {
            courseClient.restoreStock(order.getCourseId());
        } catch (Exception e) {
            log.error("恢复库存失败: courseId={}", order.getCourseId(), e);
        }
    }

    /**
     * 模拟支付：将 UNPAID 订单改为 PAID 状态
     */
    @Override
    @Transactional
    public void payOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizIllegalException(ErrorInfo.MSG_ORDER_NOT_FOUND);
        }
        if (!"UNPAID".equals(order.getStatus())) {
            throw new BizIllegalException(ErrorInfo.MSG_ORDER_STATUS);
        }
        order.setStatus("PAID");
        order.setPayTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    /**
     * 批量取消超时订单（XXL-Job 定时任务调用）
     * 查询超过15分钟未支付的订单，批量取消并恢复库存
     */
    @Override
    @Transactional
    public void cancelTimeoutOrders() {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getStatus, "UNPAID")
                .lt(Order::getCreateTime, LocalDateTime.now().minusMinutes(15));
        List<Order> timeoutOrders = orderMapper.selectList(wrapper);

        for (Order order : timeoutOrders) {
            order.setStatus("CANCELLED");
            orderMapper.updateById(order);

            try {
                courseClient.restoreStock(order.getCourseId());
            } catch (Exception e) {
                log.error("超时订单恢复库存失败: orderId={}, courseId={}", order.getId(), order.getCourseId(), e);
            }
        }

        if (!timeoutOrders.isEmpty()) {
            log.info("批量取消超时订单: count={}", timeoutOrders.size());
        }
    }
}
