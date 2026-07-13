package com.eduhub.ai.service;

import com.eduhub.ai.vo.SessionVO;

import java.util.List;

/**
 * 会话管理服务接口
 */
public interface ChatSessionService {

    /** 创建会话 */
    SessionVO createSession(Long userId, String title);

    /** 查询用户会话列表 */
    List<SessionVO> listSessions(Long userId);

    /** 删除会话 */
    void deleteSession(Long id);
}
