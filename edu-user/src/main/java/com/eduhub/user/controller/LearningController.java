package com.eduhub.user.controller;

import com.eduhub.common.domain.R;
import com.eduhub.common.exceptions.ForbiddenException;
import com.eduhub.common.utils.UserContext;
import com.eduhub.user.entity.LearningRecord;
import com.eduhub.user.entity.UserCourse;
import com.eduhub.user.mapper.LearningRecordMapper;
import com.eduhub.user.mapper.UserCourseMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 学习相关接口
 */
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class LearningController {

    private final UserCourseMapper userCourseMapper;
    private final LearningRecordMapper learningRecordMapper;

    /** 校验当前登录用户是否与请求中的 userId 一致 */
    private void checkOwner(Long userId) {
        Long currentUserId = UserContext.getUser();
        if (currentUserId == null || !currentUserId.equals(userId)) {
            throw new ForbiddenException("无权访问其他用户的学习数据");
        }
    }

    /**
     * 获取用户已购课程列表
     */
    @GetMapping("/{userId}/courses")
    public R<List<Map<String, Object>>> getUserCourses(@PathVariable Long userId) {
        checkOwner(userId);
        List<Map<String, Object>> courses = userCourseMapper.selectCoursesWithInfo(userId);
        return R.ok(courses);
    }

    /**
     * 记录学习进度（同一章节不重复计入）
     */
    @PostMapping("/{userId}/learning/record")
    public R<Map<String, Object>> recordLearning(
            @PathVariable Long userId,
            @RequestBody Map<String, Object> body) {
        checkOwner(userId);
        Long courseId = Long.valueOf(body.get("courseId").toString());
        Long chapterId = body.get("chapterId") != null
                ? Long.valueOf(body.get("chapterId").toString()) : null;

        // 同一章节不重复记录，但允许重复标记（只更新 duration）
        if (chapterId != null) {
            LambdaQueryWrapper<LearningRecord> lrWrapper = new LambdaQueryWrapper<>();
            lrWrapper.eq(LearningRecord::getUserId, userId)
                    .eq(LearningRecord::getCourseId, courseId)
                    .eq(LearningRecord::getChapterId, chapterId)
                    .eq(LearningRecord::getLearnDate, LocalDate.now());
            Long count = learningRecordMapper.selectCount(lrWrapper);
            if (count > 0) {
                // 已标记过，只返回当前进度，不重复插入
                int progress = calcProgress(userId, courseId);
                return R.ok(Map.of("progress", progress, "duplicate", true));
            }
        }

        LearningRecord record = new LearningRecord();
        record.setUserId(userId);
        record.setCourseId(courseId);
        record.setChapterId(chapterId);
        if (body.get("duration") != null) {
            record.setDuration(Integer.valueOf(body.get("duration").toString()));
        }
        record.setLearnDate(LocalDate.now());
        learningRecordMapper.insert(record);

        int progress = calcProgress(userId, courseId);
        return R.ok(Map.of("progress", progress));
    }

    private int calcProgress(Long userId, Long courseId) {
        int completed = learningRecordMapper.countCompletedChapters(userId, courseId);
        int total = learningRecordMapper.countCourseChapters(courseId);
        int progress = total > 0 ? Math.min(100, completed * 100 / total) : 0;

        LambdaQueryWrapper<UserCourse> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCourse::getUserId, userId).eq(UserCourse::getCourseId, courseId);
        UserCourse userCourse = userCourseMapper.selectOne(wrapper);
        if (userCourse != null) {
            userCourse.setProgress(progress);
            userCourseMapper.updateById(userCourse);
        }
        return progress;
    }

    /**
     * 学习统计：总学习天数、总学习小时、已购课程数
     */
    @GetMapping("/{userId}/learning/summary")
    public R<Map<String, Object>> getLearningSummary(@PathVariable Long userId) {
        checkOwner(userId);
        Map<String, Object> summary = new HashMap<>();

        // 学习天数
        Map<String, Object> daysResult = learningRecordMapper.countDays(userId);
        summary.put("learnDays", daysResult.get("days"));

        // 学习时长（转换为小时）
        Map<String, Object> secondsResult = learningRecordMapper.countTotalSeconds(userId);
        long totalSeconds = ((Number) secondsResult.get("total_seconds")).longValue();
        summary.put("learnHours", Math.round(totalSeconds / 3600.0 * 10) / 10.0);

        // 已购课程数
        LambdaQueryWrapper<UserCourse> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCourse::getUserId, userId);
        long courseCount = userCourseMapper.selectCount(wrapper);
        summary.put("courseCount", courseCount);

        return R.ok(summary);
    }

    /**
     * 学习图表数据：最近7天/30天每日学习时长
     */
    @GetMapping("/{userId}/learning/chart")
    public R<List<Map<String, Object>>> getLearningChart(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "7") int days) {
        checkOwner(userId);
        List<Map<String, Object>> chartData;
        if (days <= 7) {
            chartData = learningRecordMapper.selectDailyStats(userId);
        } else {
            chartData = learningRecordMapper.selectMonthlyStats(userId);
        }
        return R.ok(chartData);
    }

    /**
     * 学习记录列表（最近20条）
     */
    @GetMapping("/{userId}/learning/records")
    public R<List<Map<String, Object>>> getLearningRecords(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "20") int limit) {
        checkOwner(userId);
        List<Map<String, Object>> records = learningRecordMapper.selectRecentRecords(userId, limit);
        return R.ok(records);
    }
}
