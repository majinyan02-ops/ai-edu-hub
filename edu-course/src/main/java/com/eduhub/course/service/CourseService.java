package com.eduhub.course.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eduhub.course.dto.CoursePageQuery;
import com.eduhub.course.dto.CourseSaveDTO;
import com.eduhub.course.vo.CourseVO;

import java.util.List;

public interface CourseService {

    Page<CourseVO> listCourses(CoursePageQuery query);

    CourseVO getCourseById(Long id);

    List<CourseVO> getCoursesByIds(List<Long> ids);

    void createCourse(CourseSaveDTO dto);

    void updateCourse(Long id, CourseSaveDTO dto);

    void publishCourse(Long id);

    void deductStock(Long courseId);

    void restoreStock(Long courseId);
}
