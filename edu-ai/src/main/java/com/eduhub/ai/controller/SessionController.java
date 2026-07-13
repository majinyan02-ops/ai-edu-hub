package com.eduhub.ai.controller;

import com.eduhub.ai.service.ChatSessionService;
import com.eduhub.ai.vo.SessionVO;
import com.eduhub.common.domain.R;
import com.eduhub.common.utils.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 会话控制器
 * 提供会话的创建、列表、删除接口
 */
@RestController
@RequestMapping("/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final ChatSessionService chatSessionService;

    /** 创建会话 */
    @PostMapping
    public R<SessionVO> createSession(@RequestParam(required = false) String title) {
        Long userId = UserContext.getUser();
        SessionVO session = chatSessionService.createSession(userId, title);
        return R.ok(session);
    }

    /** 查询我的会话列表 */
    @GetMapping
    public R<List<SessionVO>> listSessions() {
        Long userId = UserContext.getUser();
        List<SessionVO> sessions = chatSessionService.listSessions(userId);
        return R.ok(sessions);
    }

    /** 删除会话 */
    @DeleteMapping("/{id}")
    public R<Void> deleteSession(@PathVariable("id") Long id) {
        chatSessionService.deleteSession(id);
        return R.ok();
    }
}
