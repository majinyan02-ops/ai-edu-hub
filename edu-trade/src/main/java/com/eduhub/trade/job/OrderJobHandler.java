package com.eduhub.trade.job;

import com.eduhub.trade.service.OrderService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderJobHandler {

    private final OrderService orderService;

    @XxlJob("cancelTimeoutOrders")
    public void cancelTimeoutOrders() {
        log.info("开始执行超时订单取消任务");
        orderService.cancelTimeoutOrders();
        log.info("超时订单取消任务完成");
    }
}
