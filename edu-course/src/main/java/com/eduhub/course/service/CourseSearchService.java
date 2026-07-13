package com.eduhub.course.service;

import com.eduhub.course.entity.Course;
import com.eduhub.course.vo.CourseSearchVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.action.admin.indices.create.CreateIndexRequest;
import org.elasticsearch.action.admin.indices.create.CreateIndexResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.index.IndexResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.xcontent.XContentType;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightField;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 课程搜索服务
 * 基于 Elasticsearch 7.x 实现全文搜索，支持中文分词（IK插件）和关键词高亮
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CourseSearchService {

    private final RestHighLevelClient restHighLevelClient;

    /** ES 索引名称 */
    private static final String INDEX_NAME = "courses";

    /**
     * 将课程文档索引到 ES
     * 首次调用时自动创建索引（带 IK 中文分词映射）
     */
    public void indexCourse(Course course) {
        try {
            createIndexIfNotExists();

            // 构建 ES 文档，字段与索引映射对应
            Map<String, Object> doc = Map.of(
                    "id", course.getId(),
                    "name", course.getName(),
                    "description", course.getDescription() != null ? course.getDescription() : "",
                    "price", course.getPrice(),
                    "coverUrl", course.getCoverUrl() != null ? course.getCoverUrl() : "",
                    "teacherName", course.getTeacherName() != null ? course.getTeacherName() : "",
                    "category", course.getCategory() != null ? course.getCategory() : "",
                    "stock", course.getStock()
            );

            // 使用课程ID作为文档ID，支持更新覆盖
            IndexRequest request = new IndexRequest(INDEX_NAME)
                    .id(String.valueOf(course.getId()))
                    .source(doc, XContentType.JSON);
            IndexResponse response = restHighLevelClient.index(request, RequestOptions.DEFAULT);
            log.info("课程索引成功: courseId={}, result={}", course.getId(), response.getResult());
        } catch (IOException e) {
            log.error("课程索引失败: courseId={}", course.getId(), e);
        }
    }

    /**
     * ES 全文搜索
     * @param keyword  搜索关键词（多字段匹配：name + description）
     * @param category 分类过滤（term 精确匹配）
     * @param page     页码（从1开始）
     * @param size     每页条数
     * @return 搜索结果列表（含高亮片段）
     */
    public List<CourseSearchVO> search(String keyword, String category, int page, int size) {
        try {
            SearchRequest searchRequest = new SearchRequest(INDEX_NAME);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

            // 构建查询：关键词多字段匹配 或 全量查询
            if (keyword != null && !keyword.isBlank()) {
                sourceBuilder.query(QueryBuilders.boolQuery()
                        .must(QueryBuilders.multiMatchQuery(keyword, "name", "description")));
            } else {
                sourceBuilder.query(QueryBuilders.matchAllQuery());
            }

            // 分类过滤（在 must 查询基础上追加 filter）
            if (category != null && !category.isBlank()) {
                sourceBuilder.query(QueryBuilders.boolQuery()
                        .must(sourceBuilder.query())
                        .filter(QueryBuilders.termQuery("category", category)));
            }

            // 配置高亮：name 和 description 字段，用 <em> 标签包裹命中词
            HighlightBuilder highlightBuilder = new HighlightBuilder();
            highlightBuilder.field("name").preTags("<em>").postTags("</em>");
            highlightBuilder.field("description").preTags("<em>").postTags("</em>");
            sourceBuilder.highlighter(highlightBuilder);

            // 分页
            sourceBuilder.from((page - 1) * size);
            sourceBuilder.size(size);

            // 执行搜索并解析结果
            searchRequest.source(sourceBuilder);
            SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

            List<CourseSearchVO> results = new ArrayList<>();
            for (SearchHit hit : response.getHits().getHits()) {
                CourseSearchVO vo = new CourseSearchVO();
                Map<String, Object> source = hit.getSourceAsMap();
                vo.setId(Long.valueOf(hit.getId()));
                vo.setName((String) source.get("name"));
                vo.setDescription((String) source.get("description"));
                vo.setPrice(new java.math.BigDecimal(String.valueOf(source.get("price"))));
                vo.setCoverUrl((String) source.get("coverUrl"));
                vo.setTeacherName((String) source.get("teacherName"));
                vo.setCategory((String) source.get("category"));

                HighlightField nameHighlight = hit.getHighlightFields().get("name");
                if (nameHighlight != null) {
                    vo.setHighlightName(nameHighlight.getFragments()[0].toString());
                } else {
                    vo.setHighlightName(vo.getName());
                }

                HighlightField descHighlight = hit.getHighlightFields().get("description");
                if (descHighlight != null) {
                    vo.setHighlightDesc(descHighlight.getFragments()[0].toString());
                } else {
                    vo.setHighlightDesc(vo.getDescription());
                }

                results.add(vo);
            }
            return results;
        } catch (IOException e) {
            log.error("ES 搜索失败: keyword={}", keyword, e);
            return List.of();
        }
    }

    /**
     * 创建 ES 索引（如果不存在）
     * 映射配置：name/description 使用 IK 中文分词器，category/teacherName 使用 keyword 类型
     */
    private void createIndexIfNotExists() throws IOException {
        try {
            restHighLevelClient.indices().get(new org.elasticsearch.client.indices.GetIndexRequest(INDEX_NAME), RequestOptions.DEFAULT);
        } catch (org.elasticsearch.client.ResponseException e) {
            if (e.getResponse().getStatusLine().getStatusCode() == 404) {
                CreateIndexRequest request = new CreateIndexRequest(INDEX_NAME);
                request.mapping("{\n" +
                        "  \"properties\": {\n" +
                        "    \"id\": {\"type\": \"long\"},\n" +
                        "    \"name\": {\"type\": \"text\", \"analyzer\": \"ik_max_word\", \"search_analyzer\": \"ik_smart\"},\n" +
                        "    \"description\": {\"type\": \"text\", \"analyzer\": \"ik_max_word\", \"search_analyzer\": \"ik_smart\"},\n" +
                        "    \"price\": {\"type\": \"double\"},\n" +
                        "    \"coverUrl\": {\"type\": \"keyword\"},\n" +
                        "    \"teacherName\": {\"type\": \"keyword\"},\n" +
                        "    \"category\": {\"type\": \"keyword\"},\n" +
                        "    \"stock\": {\"type\": \"integer\"}\n" +
                        "  }\n" +
                        "}", XContentType.JSON);
                CreateIndexResponse response = restHighLevelClient.indices().create(request, RequestOptions.DEFAULT);
                log.info("ES 索引创建成功: {}", response.isAcknowledged());
            }
        }
    }
}
