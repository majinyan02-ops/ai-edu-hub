package com.eduhub.course.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CourseSearchVO {

    private Long id;

    private String name;

    private String description;

    private BigDecimal price;

    private String coverUrl;

    private String teacherName;

    private String category;

    private String highlightName;

    private String highlightDesc;
}
