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
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 课程服务实现类
 * 核心功能：课程CRUD、ES全文搜索、库存管理（分布式锁）、发布同步MQ
 */
@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseMapper courseMapper;
    private final CourseChapterMapper courseChapterMapper;
    private final CourseSearchService courseSearchService;
    private final RabbitTemplate rabbitTemplate;
    private final StringRedisTemplate redisTemplate;

    /** 课程详情缓存 Key 前缀 */
    private static final String COURSE_CACHE_PREFIX = "course:detail:";
    /** 课程详情缓存过期时间（分钟） */
    private static final long CACHE_EXPIRE_MINUTES = 10;

    /**
     * 课程分页列表查询
     * 支持关键词模糊搜索、分类过滤、价格区间筛选
     */
    @Override
    public Page<CourseVO> listCourses(CoursePageQuery query) {
        Page<Course> page = new Page<>(query.getPageNo(), query.getPageSize());
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        // 动态条件：关键词模糊匹配名称，分类精确匹配，价格区间过滤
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

    /**
     * 获取课程详情（带 Redis 缓存）
     * 缓存策略：Cache Aside，写入时删除缓存
     */
    @Override
    public CourseVO getCourseById(Long id) {
        // 1. 先查 Redis 缓存
        String cacheKey = COURSE_CACHE_PREFIX + id;
        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return com.eduhub.common.utils.JsonUtils.fromJson(cached, CourseVO.class);
        }

        // 2. 缓存未命中，查数据库
        Course course = courseMapper.selectById(id);
        if (course == null) {
            throw new BizIllegalException(ErrorInfo.MSG_COURSE_NOT_FOUND);
        }
        CourseVO vo = toVO(course);
        vo.setChapters(getChapters(id));

        // 3. 写入缓存
        redisTemplate.opsForValue().set(cacheKey,
                com.eduhub.common.utils.JsonUtils.toJson(vo),
                CACHE_EXPIRE_MINUTES, TimeUnit.MINUTES);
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

        // 删除缓存（Cache Aside Pattern）
        redisTemplate.delete(COURSE_CACHE_PREFIX + id);

        LambdaQueryWrapper<CourseChapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CourseChapter::getCourseId, id);
        courseChapterMapper.delete(wrapper);
        saveChapters(id, dto.getChapters());
    }

    /**
     * 发布课程：状态改为PUBLISHED → 同步ES索引 → 发送RabbitMQ通知AI服务
     */
    @Override
    @Transactional
    public void publishCourse(Long id) {
        Course course = courseMapper.selectById(id);
        if (course == null) {
            throw new BizIllegalException(ErrorInfo.MSG_COURSE_NOT_FOUND);
        }
        course.setStatus("PUBLISHED");
        courseMapper.updateById(course);

        // 删除缓存
        redisTemplate.delete(COURSE_CACHE_PREFIX + id);

        // 同步写入 ES 索引，支持全文搜索
        courseSearchService.indexCourse(course);

        // 发送 MQ 通知，AI 服务监听后更新向量索引
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                RabbitMQConfig.ROUTING_KEY,
                String.valueOf(id)
        );
    }

    /**
     * 扣减课程库存
     * 使用 @Lock 分布式锁（Redisson）防止超卖
     */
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
        // 库存变更，删除缓存
        redisTemplate.delete(COURSE_CACHE_PREFIX + courseId);
    }

    /**
     * 恢复课程库存（订单取消时调用）
     */
    @Override
    @Lock(value = "course_stock_#{courseId}", waitTime = 5, leaseTime = 10)
    public void restoreStock(Long courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            return;
        }
        course.setStock(course.getStock() + 1);
        courseMapper.updateById(course);
        // 库存变更，删除缓存
        redisTemplate.delete(COURSE_CACHE_PREFIX + courseId);
    }

    /**
     * 获取热点课程
     * 根据不同类型排序：view-浏览最多，purchase-购买最多，hot-综合热度
     */
    @Override
    public List<CourseVO> getHotCourses(int limit, String type) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Course::getStatus, "PUBLISHED");

        // 根据类型选择排序字段
        switch (type != null ? type : "hot") {
            case "view":
                wrapper.orderByDesc(Course::getViewCount);
                break;
            case "purchase":
                wrapper.orderByDesc(Course::getPurchaseCount);
                break;
            case "hot":
            default:
                wrapper.orderByDesc(Course::getHotScore);
                break;
        }

        wrapper.last("LIMIT " + limit);

        return courseMapper.selectList(wrapper).stream()
                .map(this::toVO)
                .collect(Collectors.toList());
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
        vo.setViewCount(course.getViewCount());
        vo.setPurchaseCount(course.getPurchaseCount());
        vo.setHotScore(course.getHotScore());
        vo.setCreateTime(course.getCreateTime());
        return vo;
    }
}
