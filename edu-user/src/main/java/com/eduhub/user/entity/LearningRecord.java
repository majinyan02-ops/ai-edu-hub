package com.eduhub.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("learning_record")
public class LearningRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long courseId;

    private Long chapterId;

    /** 学习时长（秒） */
    private Integer duration;

    private LocalDate learnDate;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
