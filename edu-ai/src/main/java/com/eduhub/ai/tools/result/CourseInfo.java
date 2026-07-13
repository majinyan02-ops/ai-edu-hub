package com.eduhub.ai.tools.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 课程信息（工具调用结果）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseInfo {

    private Long id;
    private String name;
    private BigDecimal price;
    private String description;
    private String teacherName;
    private String coverUrl;
    private List<String> chapters;
}
