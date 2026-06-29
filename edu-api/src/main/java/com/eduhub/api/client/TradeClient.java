package com.eduhub.api.client;

import com.eduhub.api.dto.trade.OrderCreateDTO;
import com.eduhub.api.dto.trade.OrderVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 交易服务 Feign 客户端
 */
@FeignClient("trade-service")
public interface TradeClient {

    /**
     * 创建订单
     */
    @PostMapping("/orders")
    OrderVO createOrder(@RequestBody OrderCreateDTO dto);
}