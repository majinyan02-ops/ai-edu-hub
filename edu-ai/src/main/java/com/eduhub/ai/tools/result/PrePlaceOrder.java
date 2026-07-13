package com.eduhub.ai.tools.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 预下单结果（工具调用结果）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PrePlaceOrder {

    private Long courseId;
    private String courseName;
    private BigDecimal amount;
    private String message;
}
