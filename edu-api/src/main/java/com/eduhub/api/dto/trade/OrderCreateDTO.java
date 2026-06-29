package com.eduhub.api.dto.trade;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 订单创建 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreateDTO {

    /** 用户 ID */
    private Long userId;
    /** 课程 ID */
    private Long courseId;
    /** 订单金额 */
    private BigDecimal amount;
}