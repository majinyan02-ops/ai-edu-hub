package com.eduhub.trade.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderVO {

    private Long id;

    private Long courseId;

    private String courseName;

    private BigDecimal amount;

    private String status;

    private LocalDateTime createTime;

    private LocalDateTime payTime;
}
