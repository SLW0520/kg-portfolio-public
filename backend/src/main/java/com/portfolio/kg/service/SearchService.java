package com.portfolio.kg.service;

import com.portfolio.kg.model.vo.SearchCriteriaVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 图节点查询示例。
 * 查询结构固定，用户输入通过参数绑定，避免把输入直接拼接进 Cypher。
 */
@Service
public class SearchService {

    @Autowired
    private Neo4jClient neo4jClient;

    public List<Map<String, Object>> searchNodes(SearchCriteriaVO criteria) {
        String keyword = criteria == null || criteria.getKeyword() == null
                ? ""
                : criteria.getKeyword().trim();
        int limit = criteria == null || criteria.getLimit() == null
                ? 20
                : Math.min(Math.max(criteria.getLimit(), 1), 100);

        String query = """
                MATCH (n:GraphNode)
                WHERE $keyword = '' OR toLower(coalesce(n.name, '')) CONTAINS toLower($keyword)
                RETURN id(n) AS id, labels(n) AS labels, properties(n) AS properties
                ORDER BY n.name
                LIMIT $limit
                """;

        return neo4jClient.query(query)
                .bind(keyword).to("keyword")
                .bind(limit).to("limit")
                .fetch()
                .all();
    }
}
