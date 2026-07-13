package com.eduhub.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eduhub.user.entity.UserCourse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserCourseMapper extends BaseMapper<UserCourse> {

    @Select("SELECT uc.id, uc.user_id, uc.course_id, uc.progress, uc.create_time, " +
            "c.name as course_name, c.cover_url, c.category, c.teacher_name, c.price " +
            "FROM user_course uc " +
            "LEFT JOIN course c ON uc.course_id = c.id " +
            "WHERE uc.user_id = #{userId} " +
            "ORDER BY uc.create_time DESC")
    List<Map<String, Object>> selectCoursesWithInfo(Long userId);
}
