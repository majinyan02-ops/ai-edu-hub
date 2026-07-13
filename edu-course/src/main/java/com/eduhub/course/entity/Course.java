package com.eduhub.course.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 课程实体类，对应 course 表
 * description 字段用于 RAG 向量化检索
 */
@Data
@TableName("course")
public class Course {

    /** 课程ID，主键自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 课程名称 */
    private String name;

    /** 课程描述，RAG 向量化的核心数据源 */
    private String description;

    /** 课程价格，DECIMAL 精确到分 */
    private BigDecimal price;

    /** 封面图片 URL */
    private String coverUrl;

    /** 讲师名称 */
    private String teacherName;

    /** 课程分类：Java/Python/前端/AI/架构 */
    private String category;

    /** 库存数量，下单时扣减 */
    private Integer stock;

    /** 状态：DRAFT-草稿, PUBLISHED-已发布 */
    private String status;

    /** 浏览次数 */
    private Integer viewCount;

    /** 购买次数 */
    private Integer purchaseCount;

    /** 热度评分 */
    private BigDecimal hotScore;

    /** 创建时间，插入时自动填充 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间，插入和更新时自动填充 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
