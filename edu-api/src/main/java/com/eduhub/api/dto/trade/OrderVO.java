package com.eduhub.api.dto.trade;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单视图对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderVO {

    private Long id;
    private Long userId;
    private Long courseId;
    private String courseName;
    private BigDecimal amount;
    private String status;
    private LocalDateTime createTime;
}