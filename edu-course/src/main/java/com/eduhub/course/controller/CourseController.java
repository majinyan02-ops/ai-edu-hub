package com.eduhub.course.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eduhub.api.dto.course.CourseDTO;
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

    @GetMapping("/hot")
    public R<List<CourseVO>> getHotCourses(
            @RequestParam(defaultValue = "6") int limit,
            @RequestParam(required = false) String type) {
        List<CourseVO> hotCourses = courseService.getHotCourses(limit, type);
        return R.ok(hotCourses);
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

    @GetMapping("/{id:[0-9]+}")
    public R<CourseVO> getCourseById(@PathVariable("id") Long id) {
        CourseVO courseVO = courseService.getCourseById(id);
        return R.ok(courseVO);
    }

    @PostMapping
    public R<Void> createCourse(@RequestBody CourseSaveDTO dto) {
        courseService.createCourse(dto);
        return R.ok();
    }

    @PutMapping("/{id:[0-9]+}")
    public R<Void> updateCourse(@PathVariable("id") Long id, @RequestBody CourseSaveDTO dto) {
        courseService.updateCourse(id, dto);
        return R.ok();
    }

    @PutMapping("/{id:[0-9]+}/publish")
    public R<Void> publishCourse(@PathVariable("id") Long id) {
        courseService.publishCourse(id);
        return R.ok();
    }

    @GetMapping("/{id:[0-9]+}/baseInfo")
    public R<CourseDTO> getBaseInfo(@PathVariable("id") Long id) {
        CourseVO courseVO = courseService.getCourseById(id);
        return R.ok(toCourseDTO(courseVO));
    }

    @PostMapping("/batch")
    public R<List<CourseDTO>> getCourseListByIds(@RequestBody List<Long> ids) {
        List<CourseVO> courses = courseService.getCoursesByIds(ids);
        List<CourseDTO> dtos = courses.stream()
                .map(this::toCourseDTO)
                .toList();
        return R.ok(dtos);
    }

    private CourseDTO toCourseDTO(CourseVO vo) {
        if (vo == null) return null;
        return new CourseDTO(vo.getId(), vo.getName(), vo.getDescription(),
                vo.getPrice(), vo.getCoverUrl(), vo.getTeacherName(),
                vo.getCategory(), vo.getStock());
    }

    @PutMapping("/{courseId:[0-9]+}/stock/deduct")
    public R<Void> deductStock(@PathVariable("courseId") Long courseId) {
        courseService.deductStock(courseId);
        return R.ok();
    }

    @PutMapping("/{courseId:[0-9]+}/stock/restore")
    public R<Void> restoreStock(@PathVariable("courseId") Long courseId) {
        courseService.restoreStock(courseId);
        return R.ok();
    }
}
