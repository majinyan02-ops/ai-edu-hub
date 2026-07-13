package com.eduhub.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eduhub.common.constants.Constant;
import com.eduhub.common.constants.ErrorInfo;
import com.eduhub.common.exceptions.BizIllegalException;
import com.eduhub.common.utils.UserContext;
import com.eduhub.user.config.JwtUtil;
import com.eduhub.user.dto.LoginDTO;
import com.eduhub.user.dto.RegisterDTO;
import com.eduhub.user.entity.User;
import com.eduhub.user.entity.UserCourse;
import com.eduhub.user.mapper.UserMapper;
import com.eduhub.user.mapper.UserCourseMapper;
import com.eduhub.user.service.UserService;
import com.eduhub.user.vo.LoginVO;
import com.eduhub.user.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 用户服务实现类
 * 核心功能：注册（BCrypt加密）、登录（JWT签发）、用户查询、余额扣减
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserCourseMapper userCourseMapper;
    private final JwtUtil jwtUtil;

    /** BCrypt 密码编码器，单例使用 */
    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    /**
     * 用户注册：校验用户名唯一 → BCrypt加密密码 → 保存用户
     */
    @Override
    public void register(RegisterDTO dto) {
        // 校验用户名是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        Long count = userMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BizIllegalException(ErrorInfo.MSG_USERNAME_EXISTS);
        }

        // 构建用户对象，密码BCrypt加密存储
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(ENCODER.encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setBalance(BigDecimal.ZERO);
        user.setRole(Constant.ROLE_USER);
        user.setStatus(1);
        userMapper.insert(user);
    }

    /**
     * 用户登录：查询用户 → BCrypt验证密码 → 生成JWT Token
     */
    @Override
    public LoginVO login(LoginDTO dto) {
        // 根据用户名查询用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        User user = userMapper.selectOne(wrapper);

        // 验证密码（BCrypt 比对）
        if (user == null || !ENCODER.matches(dto.getPassword(), user.getPassword())) {
            throw new BizIllegalException(ErrorInfo.MSG_LOGIN_FAILED);
        }

        // 签发 JWT Token（载荷：userId、role，过期时间24h）
        String token = jwtUtil.createToken(user.getId(), user.getRole());
        return new LoginVO(token, user.getId(), user.getUsername(), user.getNickname());
    }

    @Override
    public UserVO getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return null;
        }
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setPhone(user.getPhone());
        vo.setBalance(user.getBalance());
        vo.setRole(user.getRole());
        return vo;
    }

    @Override
    public UserVO getCurrentUser() {
        Long userId = UserContext.getUser();
        return getUserById(userId);
    }

    @Override
    public void deductBalance(Long userId, BigDecimal amount) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizIllegalException(ErrorInfo.MSG_LOGIN_FAILED);
        }
        if (user.getBalance().compareTo(amount) < 0) {
            throw new BizIllegalException(ErrorInfo.MSG_BALANCE_NOT_ENOUGH);
        }
        user.setBalance(user.getBalance().subtract(amount));
        userMapper.updateById(user);
    }

    @Override
    public void addPurchasedCourse(Long userId, Long courseId) {
        // 检查是否已购买
        LambdaQueryWrapper<UserCourse> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCourse::getUserId, userId).eq(UserCourse::getCourseId, courseId);
        Long count = userCourseMapper.selectCount(wrapper);
        if (count > 0) {
            return; // 已购买，不重复添加
        }
        // 添加已购课程
        UserCourse userCourse = new UserCourse();
        userCourse.setUserId(userId);
        userCourse.setCourseId(courseId);
        userCourse.setProgress(0);
        userCourseMapper.insert(userCourse);
    }
}
