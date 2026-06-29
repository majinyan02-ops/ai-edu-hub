package com.eduhub.api.dto.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 余额扣减 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BalanceDTO {

    /** 扣减金额 */
    private BigDecimal amount;
}