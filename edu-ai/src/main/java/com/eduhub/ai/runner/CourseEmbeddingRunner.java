package com.eduhub.ai.runner;

import com.eduhub.api.client.CourseClient;
import com.eduhub.api.dto.course.CourseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 课程向量初始化 Runner
 * 启动时将所有已发布课程生成向量嵌入，存入 Redis VectorStore
 * 供 RAG 检索使用
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CourseEmbeddingRunner implements ApplicationRunner {

    private final CourseClient courseClient;
    private final VectorStore vectorStore;

    /**
     * 启动完成后自动调用，初始化所有课程向量
     * @param args
     */
    @Override
    public void run(ApplicationArguments args) {
        // 异步初始化，避免阻塞启动；延迟 10 秒等待其他服务就绪
        new Thread(() -> {
            try {
                Thread.sleep(10_000);
                refreshEmbeddings();
            } catch (Exception e) {
                log.error("课程向量初始化失败: {}", e.getMessage(), e);
            }
        }, "embedding-init").start();
    }

    /**
     * 刷新所有课程向量
     * 供 EmbeddingController 手动调用
     */
    public void refreshEmbeddings() {
        log.info("开始刷新课程向量嵌入...");

        // 获取所有已发布课程（通过批量查询）
        // TODO这里简化处理，实际应调用课程服务的列表接口
        try {
            // 获取已发布课程列表
            var listRes = courseClient.getCourseListByIds(List.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L));
            List<CourseDTO> courses = listRes != null ? listRes.getData() : List.of();
            

            List<Document> documents = courses.stream()
                    .filter(c -> c != null)
                    .map(course -> {
                        // 将课程信息拼接为文档内容（用于向量化）
                        String content = String.format(
                                "课程名称：%s，价格：¥%s，分类：%s，讲师：%s，简介：%s",
                                course.getName(),
                                course.getPrice(),
                                course.getCategory(),
                                course.getTeacherName(),
                                course.getDescription()
                        );
                        return new Document(content, java.util.Map.of(
                                "courseId", course.getId(),
                                "courseName", course.getName()
                        ));
                    })
                    .collect(Collectors.toList());

            if (!documents.isEmpty()) {
                vectorStore.add(documents);
                log.info("课程向量嵌入刷新完成: count={}", documents.size());
            }
        } catch (Exception e) {
            log.error("课程向量刷新失败: {} (cause: {})", e.getMessage(),
                    e.getCause() != null ? e.getCause().getMessage() : "无");
        }
    }
}
