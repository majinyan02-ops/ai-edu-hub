package com.eduhub.api.client;

import com.eduhub.api.dto.course.CourseDTO;
import com.eduhub.common.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 课程服务 Feign 客户端
 */
@FeignClient("course-service")
public interface CourseClient {

    /**
     * 根据 ID 查询课程
     */
    @GetMapping("/courses/{id}/baseInfo")
    R<CourseDTO> getCourseById(@PathVariable("id") Long id);

    /**
     * 批量查询课程
     */
    @PostMapping("/courses/batch")
    R<List<CourseDTO>> getCourseListByIds(@RequestBody List<Long> ids);

    /**
     * 扣减库存
     */
    @PutMapping("/courses/{courseId}/stock/deduct")
    void deductStock(@PathVariable("courseId") Long courseId);

    /**
     * 恢复库存
     */
    @PutMapping("/courses/{courseId}/stock/restore")
    void restoreStock(@PathVariable("courseId") Long courseId);
}
