package com.eduhub.course.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eduhub.common.domain.R;
import com.eduhub.course.dto.CoursePageQuery;
import com.eduhub.course.dto.CourseSaveDTO;
import com.eduhub.course.service.CourseService;
import com.eduhub.course.service.CourseSearchService;
import com.eduhub.course.vo.CourseSearchVO;
import com.eduhub.course.vo.CourseVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final CourseSearchService courseSearchService;

    @GetMapping
    public R<Page<CourseVO>> listCourses(CoursePageQuery query) {
        Page<CourseVO> page = courseService.listCourses(query);
        return R.ok(page);
    }

    @GetMapping("/search")
    public R<List<CourseSearchVO>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<CourseSearchVO> results = courseSearchService.search(keyword, category, page, size);
        return R.ok(results);
    }

    @GetMapping("/{id}")
    public R<CourseVO> getCourseById(@PathVariable Long id) {
        CourseVO courseVO = courseService.getCourseById(id);
        return R.ok(courseVO);
    }

    @PostMapping
    public R<Void> createCourse(@RequestBody CourseSaveDTO dto) {
        courseService.createCourse(dto);
        return R.ok();
    }

    @PutMapping("/{id}")
    public R<Void> updateCourse(@PathVariable Long id, @RequestBody CourseSaveDTO dto) {
        courseService.updateCourse(id, dto);
        return R.ok();
    }

    @PutMapping("/{id}/publish")
    public R<Void> publishCourse(@PathVariable Long id) {
        courseService.publishCourse(id);
        return R.ok();
    }

    @GetMapping("/{id}/baseInfo")
    public R<CourseVO> getBaseInfo(@PathVariable Long id) {
        CourseVO courseVO = courseService.getCourseById(id);
        return R.ok(courseVO);
    }

    @PostMapping("/batch")
    public R<List<CourseVO>> getCourseListByIds(@RequestBody List<Long> ids) {
        List<CourseVO> courses = courseService.getCoursesByIds(ids);
        return R.ok(courses);
    }

    @PutMapping("/{courseId}/stock/deduct")
    public R<Void> deductStock(@PathVariable Long courseId) {
        courseService.deductStock(courseId);
        return R.ok();
    }

    @PutMapping("/{courseId}/stock/restore")
    public R<Void> restoreStock(@PathVariable Long courseId) {
        courseService.restoreStock(courseId);
        return R.ok();
    }
}
