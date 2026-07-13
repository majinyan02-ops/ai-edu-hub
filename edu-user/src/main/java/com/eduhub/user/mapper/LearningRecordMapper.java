package com.eduhub.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eduhub.user.entity.LearningRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface LearningRecordMapper extends BaseMapper<LearningRecord> {

    /** 统计不同学习天数 */
    @Select("SELECT COUNT(DISTINCT learn_date) as days FROM learning_record WHERE user_id = #{userId}")
    Map<String, Object> countDays(Long userId);

    /** 统计总学习时长（秒） */
    @Select("SELECT COALESCE(SUM(duration), 0) as total_seconds FROM learning_record WHERE user_id = #{userId}")
    Map<String, Object> countTotalSeconds(Long userId);

    /** 最近7天每日学习时长 */
    @Select("SELECT learn_date, COALESCE(SUM(duration), 0) as seconds " +
            "FROM learning_record " +
            "WHERE user_id = #{userId} AND learn_date >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) " +
            "GROUP BY learn_date " +
            "ORDER BY learn_date")
    List<Map<String, Object>> selectDailyStats(Long userId);

    /** 最近30天每日学习时长 */
    @Select("SELECT learn_date, COALESCE(SUM(duration), 0) as seconds " +
            "FROM learning_record " +
            "WHERE user_id = #{userId} AND learn_date >= DATE_SUB(CURDATE(), INTERVAL 29 DAY) " +
            "GROUP BY learn_date " +
            "ORDER BY learn_date")
    List<Map<String, Object>> selectMonthlyStats(Long userId);

    /** 最近学习记录 */
    @Select("SELECT lr.*, c.name as course_name " +
            "FROM learning_record lr " +
            "LEFT JOIN edu_hub.course c ON lr.course_id = c.id " +
            "WHERE lr.user_id = #{userId} " +
            "ORDER BY lr.create_time DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> selectRecentRecords(Long userId, int limit);

    /** 统计某课程已完成的章节数（去重） */
    @Select("SELECT COUNT(DISTINCT chapter_id) FROM learning_record " +
            "WHERE user_id = #{userId} AND course_id = #{courseId} AND chapter_id IS NOT NULL")
    int countCompletedChapters(Long userId, Long courseId);

    /** 统计某课程总章节数（跨库查 course_chapter 表） */
    @Select("SELECT COUNT(*) FROM edu_hub.course_chapter WHERE course_id = #{courseId}")
    int countCourseChapters(Long courseId);
}
