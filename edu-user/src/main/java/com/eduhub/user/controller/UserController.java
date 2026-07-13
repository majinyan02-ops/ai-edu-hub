package com.eduhub.user.controller;

import com.eduhub.api.dto.user.BalanceDTO;
import com.eduhub.common.domain.R;
import com.eduhub.user.dto.LoginDTO;
import com.eduhub.user.dto.RegisterDTO;
import com.eduhub.user.service.UserService;
import com.eduhub.user.vo.LoginVO;
import com.eduhub.user.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 * 提供注册、登录、用户信息查询等接口
 */
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /** 用户注册，不需要Token */
    @PostMapping("/register")
    public R<Void> register(@RequestBody RegisterDTO dto) {
        userService.register(dto);
        return R.ok();
    }

    /** 用户登录，返回JWT Token */
    @PostMapping("/login")
    public R<LoginVO> login(@RequestBody LoginDTO dto) {
        LoginVO loginVO = userService.login(dto);
        return R.ok(loginVO);
    }

    /** 获取当前登录用户信息，需要Token */
    @GetMapping("/me")
    public R<UserVO> getCurrentUser() {
        UserVO userVO = userService.getCurrentUser();
        return R.ok(userVO);
    }

    /** 根据ID查询用户（Feign内部调用） */
    @GetMapping("/{id}")
    public R<UserVO> getUserById(@PathVariable("id") Long id) {
        UserVO userVO = userService.getUserById(id);
        return R.ok(userVO);
    }

    /** 扣减用户余额（Feign内部调用，交易服务下单时使用） */
    @PutMapping("/{userId}/balance/deduct")
    public R<Void> deductBalance(@PathVariable("userId") Long userId, @RequestBody BalanceDTO dto) {
        userService.deductBalance(userId, dto.getAmount());
        return R.ok();
    }

    /** 添加用户已购课程（Feign内部调用，交易服务下单成功后使用） */
    @PostMapping("/{userId}/courses/{courseId}")
    public R<Void> addPurchasedCourse(@PathVariable("userId") Long userId, @PathVariable("courseId") Long courseId) {
        userService.addPurchasedCourse(userId, courseId);
        return R.ok();
    }
}
