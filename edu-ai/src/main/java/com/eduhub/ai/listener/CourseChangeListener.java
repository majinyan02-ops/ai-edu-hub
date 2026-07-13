package com.eduhub.ai.listener;

import com.eduhub.ai.runner.CourseEmbeddingRunner;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 课程变更监听器
 * 监听 RabbitMQ 课程变更消息，增量更新向量索引
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CourseChangeListener {

    private final CourseEmbeddingRunner courseEmbeddingRunner;

    @RabbitListener(queues = "course.change.queue")
    public void onCourseChange(String courseId) {
        log.info("收到课程变更消息: courseId={}", courseId);
        // 收到变更消息后，重新生成所有课程向量（简化实现）
        // 生产环境应只更新变更的课程
        courseEmbeddingRunner.refreshEmbeddings();
    }
}
