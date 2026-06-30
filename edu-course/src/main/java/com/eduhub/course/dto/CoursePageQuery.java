package com.eduhub.course.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CoursePageQuery {

    private String keyword;

    private String category;

    private BigDecimal minPrice;

    private BigDecimal maxPrice;

    private Integer pageNo = 1;

    private Integer pageSize = 10;

    private String sortBy;
}
