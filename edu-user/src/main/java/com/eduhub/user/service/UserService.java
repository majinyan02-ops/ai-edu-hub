package com.eduhub.user.service;

import com.eduhub.user.dto.LoginDTO;
import com.eduhub.user.dto.RegisterDTO;
import com.eduhub.user.vo.LoginVO;
import com.eduhub.user.vo.UserVO;

import java.math.BigDecimal;

public interface UserService {

    void register(RegisterDTO dto);

    LoginVO login(LoginDTO dto);

    UserVO getUserById(Long id);

    UserVO getCurrentUser();

    void deductBalance(Long userId, BigDecimal amount);

    /** 添加用户已购课程 */
    void addPurchasedCourse(Long userId, Long courseId);
}
