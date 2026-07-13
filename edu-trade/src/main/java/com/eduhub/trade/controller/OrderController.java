package com.eduhub.trade.controller;

import com.eduhub.common.domain.R;
import com.eduhub.trade.dto.OrderCreateDTO;
import com.eduhub.trade.service.OrderService;
import com.eduhub.trade.vo.OrderConfirmVO;
import com.eduhub.trade.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单控制器
 * 提供预下单、创建订单、订单列表、取消订单等接口
 */
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /** 预下单：返回课程信息供用户确认 */
    @PostMapping("/pre-place")
    public R<OrderConfirmVO> prePlaceOrder(@RequestParam Long courseId) {
        OrderConfirmVO confirmVO = orderService.prePlaceOrder(courseId);
        return R.ok(confirmVO);
    }

    /** 确认下单：触发跨服务分布式事务（扣库存 + 扣余额 + 创建订单） */
    @PostMapping
    public R<OrderVO> createOrder(@RequestBody OrderCreateDTO dto) {
        OrderVO orderVO = orderService.createOrder(dto);
        return R.ok(orderVO);
    }

    /** 查询当前用户的订单列表 */
    @GetMapping
    public R<List<OrderVO>> listUserOrders() {
        List<OrderVO> orders = orderService.listUserOrders();
        return R.ok(orders);
    }

    /** 手动取消订单（仅UNPAID状态可取消） */
    @PostMapping("/{id}/cancel")
    public R<Void> cancelOrder(@PathVariable("id") Long id) {
        orderService.cancelOrder(id);
        return R.ok();
    }

    /** 模拟支付（当前实现为取消订单，简化处理） */
    @PostMapping("/{id}/pay")
    public R<Void> payOrder(@PathVariable("id") Long id) {
        orderService.cancelOrder(id);
        return R.ok();
    }
}
