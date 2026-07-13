package com.eduhub.ai.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 会话视图 VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionVO {

    private String sessionId;

    private String title;

    private LocalDateTime createTime;
}
