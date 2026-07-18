package com.eduhub.trade.service;

import com.eduhub.trade.dto.OrderCreateDTO;
import com.eduhub.trade.vo.OrderConfirmVO;
import com.eduhub.trade.vo.OrderVO;

import java.util.List;

public interface OrderService {

    OrderConfirmVO prePlaceOrder(Long courseId);

    OrderVO createOrder(OrderCreateDTO dto);

    List<OrderVO> listUserOrders();

    void cancelOrder(Long orderId);

    void payOrder(Long orderId);

    void cancelTimeoutOrders();
}
