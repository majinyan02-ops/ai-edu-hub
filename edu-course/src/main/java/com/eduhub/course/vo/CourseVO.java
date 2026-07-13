package com.eduhub.course.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CourseVO {

    private Long id;

    private String name;

    private String description;

    private BigDecimal price;

    private String coverUrl;

    private String teacherName;

    private String category;

    private Integer stock;

    private String status;

    private Integer viewCount;

    private Integer purchaseCount;

    private BigDecimal hotScore;

    private LocalDateTime createTime;

    private List<ChapterVO> chapters;

    @Data
    public static class ChapterVO {
        private Long id;
        private String title;
        private String description;
        private Integer orderNum;
    }
}
