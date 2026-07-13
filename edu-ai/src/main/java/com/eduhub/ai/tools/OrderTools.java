package com.eduhub.ai.tools;

import com.eduhub.ai.config.ToolResultHolder;
import com.eduhub.ai.tools.result.PrePlaceOrder;
import com.eduhub.common.utils.UserContext;
import com.eduhub.api.client.CourseClient;
import com.eduhub.api.client.TradeClient;
import com.eduhub.api.dto.course.CourseDTO;
import com.eduhub.api.dto.trade.OrderCreateDTO;
import com.eduhub.api.dto.trade.OrderVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单工具（Spring AI Function Calling）
 * 供 AI 智能体调用，生成预下单订单
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderTools {

    private final TradeClient tradeClient;
    private final CourseClient courseClient;
    private final ToolResultHolder toolResultHolder;

    /**
     * 为用户预下单购买课程
     * 返回订单确认信息，用户确认后才会真正下单
     */
    @Tool(description = "为用户预下单购买课程，返回订单确认信息。用户确认后才会真正下单")
    public PrePlaceOrder prePlaceOrder(
            @ToolParam(description = "课程ID") Long courseId,
            org.springframework.ai.chat.model.ToolContext toolContext) {
        log.info("AI 工具调用: prePlaceOrder, courseId={}", courseId);

        // 从 toolContext 获取用户ID，设置到 UserContext
        Long userId = (Long) toolContext.getContext().get("userId");
        if (userId != null) {
            UserContext.setUser(userId);
        }

        // 查询课程信息
        var courseRes = courseClient.getCourseById(courseId);
        CourseDTO course = courseRes != null ? courseRes.getData() : null;
        if (course == null) {
            return new PrePlaceOrder(courseId, "课程不存在", BigDecimal.ZERO, "课程不存在");
        }

        // 创建订单
        OrderCreateDTO orderDTO = new OrderCreateDTO();
        orderDTO.setUserId(userId);
        orderDTO.setCourseId(courseId);
        orderDTO.setAmount(course.getPrice());

        OrderVO order = tradeClient.createOrder(orderDTO);

        PrePlaceOrder result = new PrePlaceOrder(
                courseId, course.getName(), course.getPrice(),
                "订单创建成功，订单ID: " + order.getId()
        );

        // 存入 ToolResultHolder
        String requestId = (String) toolContext.getContext().get("requestId");
        if (requestId != null) {
            toolResultHolder.put(requestId, result);
        }

        return result;
    }
}
