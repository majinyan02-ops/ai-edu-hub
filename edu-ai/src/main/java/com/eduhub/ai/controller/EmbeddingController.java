package com.eduhub.ai.controller;

import com.eduhub.ai.runner.CourseEmbeddingRunner;
import com.eduhub.common.domain.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 向量管理控制器
 * 提供手动刷新课程向量的接口
 */
@RestController
@RequestMapping("/admin/embeddings")
@RequiredArgsConstructor
public class EmbeddingController {

    private final CourseEmbeddingRunner courseEmbeddingRunner;

    /** 手动刷新所有课程向量嵌入 */
    @PostMapping("/refresh")
    public R<Void> refresh() {
        courseEmbeddingRunner.refreshEmbeddings();
        return R.ok();
    }
}
