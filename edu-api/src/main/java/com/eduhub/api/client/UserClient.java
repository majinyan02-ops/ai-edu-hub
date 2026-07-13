package com.eduhub.api.client;

import com.eduhub.api.dto.user.BalanceDTO;
import com.eduhub.api.dto.user.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 用户服务 Feign 客户端
 */
@FeignClient("user-service")
public interface UserClient {

    /**
     * 根据 ID 查询用户
     */
    @GetMapping("/users/{id}")
    UserDTO getUserById(@PathVariable("id") Long id);

    /**
     * 扣减余额
     */
    @PutMapping("/users/{userId}/balance/deduct")
    void deductBalance(@PathVariable("userId") Long userId, @RequestBody BalanceDTO dto);
}
