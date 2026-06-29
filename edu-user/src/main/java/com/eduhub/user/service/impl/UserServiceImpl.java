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
import com.eduhub.user.mapper.UserMapper;
import com.eduhub.user.service.UserService;
import com.eduhub.user.vo.LoginVO;
import com.eduhub.user.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    @Override
    public void register(RegisterDTO dto) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        Long count = userMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BizIllegalException(ErrorInfo.MSG_USERNAME_EXISTS);
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(ENCODER.encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setBalance(BigDecimal.ZERO);
        user.setRole(Constant.ROLE_USER);
        user.setStatus(1);
        userMapper.insert(user);
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        User user = userMapper.selectOne(wrapper);

        if (user == null || !ENCODER.matches(dto.getPassword(), user.getPassword())) {
            throw new BizIllegalException(ErrorInfo.MSG_LOGIN_FAILED);
        }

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
}
