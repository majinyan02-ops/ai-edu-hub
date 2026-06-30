package com.eduhub.course.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CourseSaveDTO {

    private Long id;

    private String name;

    private String description;

    private BigDecimal price;

    private String coverUrl;

    private String teacherName;

    private String category;

    private Integer stock;

    private List<ChapterDTO> chapters;

    @Data
    public static class ChapterDTO {
        private Long id;
        private String title;
        private String description;
        private Integer orderNum;
    }
}
