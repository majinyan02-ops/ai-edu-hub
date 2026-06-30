package com.eduhub.course.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eduhub.common.annotations.Lock;
import com.eduhub.common.constants.ErrorInfo;
import com.eduhub.common.exceptions.BizIllegalException;
import com.eduhub.course.config.RabbitMQConfig;
import com.eduhub.course.dto.CoursePageQuery;
import com.eduhub.course.dto.CourseSaveDTO;
import com.eduhub.course.entity.Course;
import com.eduhub.course.entity.CourseChapter;
import com.eduhub.course.mapper.CourseChapterMapper;
import com.eduhub.course.mapper.CourseMapper;
import com.eduhub.course.service.CourseService;
import com.eduhub.course.service.CourseSearchService;
import com.eduhub.course.vo.CourseVO;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseMapper courseMapper;
    private final CourseChapterMapper courseChapterMapper;
    private final CourseSearchService courseSearchService;
    private final RabbitTemplate rabbitTemplate;

    @Override
    public Page<CourseVO> listCourses(CoursePageQuery query) {
        Page<Course> page = new Page<>(query.getPageNo(), query.getPageSize());
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getKeyword()), Course::getName, query.getKeyword())
                .eq(StringUtils.hasText(query.getCategory()), Course::getCategory, query.getCategory())
                .ge(query.getMinPrice() != null, Course::getPrice, query.getMinPrice())
                .le(query.getMaxPrice() != null, Course::getPrice, query.getMaxPrice())
                .eq(Course::getStatus, "PUBLISHED")
                .orderByDesc(Course::getCreateTime);

        Page<Course> coursePage = courseMapper.selectPage(page, wrapper);

        Page<CourseVO> voPage = new Page<>(coursePage.getCurrent(), coursePage.getSize(), coursePage.getTotal());
        voPage.setRecords(coursePage.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
        return voPage;
    }

    @Override
    public CourseVO getCourseById(Long id) {
        Course course = courseMapper.selectById(id);
        if (course == null) {
            throw new BizIllegalException(ErrorInfo.MSG_COURSE_NOT_FOUND);
        }
        CourseVO vo = toVO(course);
        vo.setChapters(getChapters(id));
        return vo;
    }

    @Override
    public List<CourseVO> getCoursesByIds(List<Long> ids) {
        return ids.stream().map(id -> {
            Course course = courseMapper.selectById(id);
            return course != null ? toVO(course) : null;
        }).filter(v -> v != null).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void createCourse(CourseSaveDTO dto) {
        Course course = new Course();
        course.setName(dto.getName());
        course.setDescription(dto.getDescription());
        course.setPrice(dto.getPrice());
        course.setCoverUrl(dto.getCoverUrl());
        course.setTeacherName(dto.getTeacherName());
        course.setCategory(dto.getCategory());
        course.setStock(dto.getStock() != null ? dto.getStock() : 100);
        course.setStatus("DRAFT");
        courseMapper.insert(course);

        saveChapters(course.getId(), dto.getChapters());
    }

    @Override
    @Transactional
    public void updateCourse(Long id, CourseSaveDTO dto) {
        Course course = courseMapper.selectById(id);
        if (course == null) {
            throw new BizIllegalException(ErrorInfo.MSG_COURSE_NOT_FOUND);
        }
        course.setName(dto.getName());
        course.setDescription(dto.getDescription());
        course.setPrice(dto.getPrice());
        course.setCoverUrl(dto.getCoverUrl());
        course.setTeacherName(dto.getTeacherName());
        course.setCategory(dto.getCategory());
        if (dto.getStock() != null) {
            course.setStock(dto.getStock());
        }
        courseMapper.updateById(course);

        LambdaQueryWrapper<CourseChapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CourseChapter::getCourseId, id);
        courseChapterMapper.delete(wrapper);
        saveChapters(id, dto.getChapters());
    }

    @Override
    @Transactional
    public void publishCourse(Long id) {
        Course course = courseMapper.selectById(id);
        if (course == null) {
            throw new BizIllegalException(ErrorInfo.MSG_COURSE_NOT_FOUND);
        }
        course.setStatus("PUBLISHED");
        courseMapper.updateById(course);

        courseSearchService.indexCourse(course);

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                RabbitMQConfig.ROUTING_KEY,
                String.valueOf(id)
        );
    }

    @Override
    @Lock(value = "course_stock_#{courseId}", waitTime = 5, leaseTime = 10)
    public void deductStock(Long courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new BizIllegalException(ErrorInfo.MSG_COURSE_NOT_FOUND);
        }
        if (course.getStock() <= 0) {
            throw new BizIllegalException(ErrorInfo.MSG_STOCK_NOT_ENOUGH);
        }
        course.setStock(course.getStock() - 1);
        courseMapper.updateById(course);
    }

    @Override
    @Lock(value = "course_stock_#{courseId}", waitTime = 5, leaseTime = 10)
    public void restoreStock(Long courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            return;
        }
        course.setStock(course.getStock() + 1);
        courseMapper.updateById(course);
    }

    private List<CourseVO.ChapterVO> getChapters(Long courseId) {
        LambdaQueryWrapper<CourseChapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CourseChapter::getCourseId, courseId)
                .orderByAsc(CourseChapter::getOrderNum);
        return courseChapterMapper.selectList(wrapper).stream().map(ch -> {
            CourseVO.ChapterVO vo = new CourseVO.ChapterVO();
            vo.setId(ch.getId());
            vo.setTitle(ch.getTitle());
            vo.setDescription(ch.getDescription());
            vo.setOrderNum(ch.getOrderNum());
            return vo;
        }).collect(Collectors.toList());
    }

    private void saveChapters(Long courseId, List<CourseSaveDTO.ChapterDTO> chapters) {
        if (chapters == null || chapters.isEmpty()) {
            return;
        }
        for (int i = 0; i < chapters.size(); i++) {
            CourseSaveDTO.ChapterDTO dto = chapters.get(i);
            CourseChapter chapter = new CourseChapter();
            chapter.setCourseId(courseId);
            chapter.setTitle(dto.getTitle());
            chapter.setDescription(dto.getDescription());
            chapter.setOrderNum(dto.getOrderNum() != null ? dto.getOrderNum() : i + 1);
            courseChapterMapper.insert(chapter);
        }
    }

    private CourseVO toVO(Course course) {
        CourseVO vo = new CourseVO();
        vo.setId(course.getId());
        vo.setName(course.getName());
        vo.setDescription(course.getDescription());
        vo.setPrice(course.getPrice());
        vo.setCoverUrl(course.getCoverUrl());
        vo.setTeacherName(course.getTeacherName());
        vo.setCategory(course.getCategory());
        vo.setStock(course.getStock());
        vo.setStatus(course.getStatus());
        vo.setCreateTime(course.getCreateTime());
        return vo;
    }
}
