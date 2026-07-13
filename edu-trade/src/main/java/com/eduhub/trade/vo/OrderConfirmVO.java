package com.eduhub.trade.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderConfirmVO {

    private Long courseId;

    private String courseName;

    private BigDecimal amount;

    private String message;
}
