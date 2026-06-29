package com.eduhub.api.dto.course;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 课程信息 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseDTO {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String coverUrl;
    private String teacherName;
    private String category;
    private Integer stock;
}