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

@Slf4j
@Service
@RequiredArgsConstructor
public class CourseSearchService {

    private final RestHighLevelClient restHighLevelClient;

    private static final String INDEX_NAME = "courses";

    public void indexCourse(Course course) {
        try {
            createIndexIfNotExists();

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

            IndexRequest request = new IndexRequest(INDEX_NAME)
                    .id(String.valueOf(course.getId()))
                    .source(doc, XContentType.JSON);
            IndexResponse response = restHighLevelClient.index(request, RequestOptions.DEFAULT);
            log.info("课程索引成功: courseId={}, result={}", course.getId(), response.getResult());
        } catch (IOException e) {
            log.error("课程索引失败: courseId={}", course.getId(), e);
        }
    }

    public List<CourseSearchVO> search(String keyword, String category, int page, int size) {
        try {
            SearchRequest searchRequest = new SearchRequest(INDEX_NAME);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

            if (keyword != null && !keyword.isBlank()) {
                sourceBuilder.query(QueryBuilders.boolQuery()
                        .must(QueryBuilders.multiMatchQuery(keyword, "name", "description")));
            } else {
                sourceBuilder.query(QueryBuilders.matchAllQuery());
            }

            if (category != null && !category.isBlank()) {
                sourceBuilder.query(QueryBuilders.boolQuery()
                        .must(sourceBuilder.query())
                        .filter(QueryBuilders.termQuery("category", category)));
            }

            HighlightBuilder highlightBuilder = new HighlightBuilder();
            highlightBuilder.field("name").preTags("<em>").postTags("</em>");
            highlightBuilder.field("description").preTags("<em>").postTags("</em>");
            sourceBuilder.highlighter(highlightBuilder);

            sourceBuilder.from((page - 1) * size);
            sourceBuilder.size(size);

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
