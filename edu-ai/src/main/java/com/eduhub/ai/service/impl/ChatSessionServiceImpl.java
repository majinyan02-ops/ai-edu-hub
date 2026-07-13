package com.eduhub.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eduhub.ai.entity.ChatSession;
import com.eduhub.ai.mapper.ChatSessionMapper;
import com.eduhub.ai.service.ChatSessionService;
import com.eduhub.ai.vo.SessionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 会话管理服务实现
 */
@Service
@RequiredArgsConstructor
public class ChatSessionServiceImpl implements ChatSessionService {

    private final ChatSessionMapper chatSessionMapper;

    @Override
    public SessionVO createSession(Long userId, String title) {
        ChatSession session = new ChatSession();
        session.setUserId(userId);
        session.setTitle(title);
        chatSessionMapper.insert(session);

        return new SessionVO(String.valueOf(session.getId()), session.getTitle(), session.getCreateTime());
    }

    @Override
    public List<SessionVO> listSessions(Long userId) {
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatSession::getUserId, userId).orderByDesc(ChatSession::getCreateTime);
        return chatSessionMapper.selectList(wrapper).stream()
                .map(s -> new SessionVO(String.valueOf(s.getId()), s.getTitle(), s.getCreateTime()))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteSession(Long id) {
        chatSessionMapper.deleteById(id);
    }
}
