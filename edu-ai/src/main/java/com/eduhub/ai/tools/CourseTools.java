package com.eduhub.ai.tools;

import com.eduhub.ai.config.ToolResultHolder;
import com.eduhub.ai.tools.result.CourseInfo;
import com.eduhub.api.client.CourseClient;
import com.eduhub.api.dto.course.CourseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 课程工具（Spring AI Function Calling）
 * 供 AI 智能体调用，查询课程详细信息
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CourseTools {

    private final CourseClient courseClient;
    private final ToolResultHolder toolResultHolder;

    /**
     * 根据课程ID查询课程详细信息
     * AI 会根据描述自动决定何时调用此工具
     */
    @Tool(description = "根据课程ID查询课程详细信息，包括课程名称、价格、简介、章节等")
    public CourseInfo queryCourseById(
            @ToolParam(description = "课程ID") Long courseId,
            org.springframework.ai.chat.model.ToolContext toolContext) {
        log.info("AI 工具调用: queryCourseById, courseId={}", courseId);

        var courseRes = courseClient.getCourseById(courseId);
        CourseDTO course = courseRes != null ? courseRes.getData() : null;
        if (course == null) {
            return null;
        }

        CourseInfo info = new CourseInfo();
        info.setId(course.getId());
        info.setName(course.getName());
        info.setPrice(course.getPrice());
        info.setDescription(course.getDescription());
        info.setTeacherName(course.getTeacherName());
        info.setCoverUrl(course.getCoverUrl());

        // 将结果存入 ToolResultHolder，供 SSE 事件回传
        String requestId = (String) toolContext.getContext().get("requestId");
        if (requestId != null) {
            toolResultHolder.put(requestId, info);
        }

        return info;
    }
}
