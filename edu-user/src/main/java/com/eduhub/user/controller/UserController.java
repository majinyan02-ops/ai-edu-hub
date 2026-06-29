package com.eduhub.user.controller;

import com.eduhub.common.domain.R;
import com.eduhub.user.dto.LoginDTO;
import com.eduhub.user.dto.RegisterDTO;
import com.eduhub.user.service.UserService;
import com.eduhub.user.vo.LoginVO;
import com.eduhub.user.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public R<Void> register(@RequestBody RegisterDTO dto) {
        userService.register(dto);
        return R.ok();
    }

    @PostMapping("/login")
    public R<LoginVO> login(@RequestBody LoginDTO dto) {
        LoginVO loginVO = userService.login(dto);
        return R.ok(loginVO);
    }

    @GetMapping("/me")
    public R<UserVO> getCurrentUser() {
        UserVO userVO = userService.getCurrentUser();
        return R.ok(userVO);
    }

    @GetMapping("/{id}")
    public R<UserVO> getUserById(@PathVariable Long id) {
        UserVO userVO = userService.getUserById(id);
        return R.ok(userVO);
    }
}
