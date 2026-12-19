package com.portfolio.kg.repository;

import com.portfolio.kg.model.entity.Graph;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GraphRepository extends Neo4jRepository<Graph, Long> {

    /**
     * 根据名称查找图谱
     */
    Optional<Graph> findByName(String name);

    /**
     * 查找所有活跃状态的图谱
     */
    @Query("MATCH (g:Graph) WHERE g.status = 'ACTIVE' RETURN g ORDER BY g.createTime DESC")
    List<Graph> findActiveGraphs();

    /**
     * 根据创建者查找图谱
     */
    List<Graph> findByCreator(String creator);

    /**
     * 更新图谱的节点和关系数量
     */
    @Query("MATCH (g:Graph) WHERE id(g) = $graphId " +
           "OPTIONAL MATCH (g)<-[:BELONGS_TO]-(n:GraphNode) " +
           "WITH g, count(n) as nodeCount " +
           "OPTIONAL MATCH (n1:GraphNode)-[r:GRAPH_RELATIONSHIP]-(n2:GraphNode) " +
           "WHERE (n1)-[:BELONGS_TO]->(g) AND (n2)-[:BELONGS_TO]->(g) " +
           "WITH g, nodeCount, count(r)/2 as relationshipCount " +
           "SET g.nodeCount = nodeCount, g.relationshipCount = relationshipCount " +
           "RETURN g")
    Graph updateCounts(@Param("graphId") Long graphId);

    /**
     * 软删除图谱
     */
    @Query("MATCH (g:Graph) WHERE id(g) = $graphId SET g.status = 'DELETED' RETURN g")
    Graph softDelete(@Param("graphId") Long graphId);

    /**
     * 统计图谱总数
     */
    @Query("MATCH (g:Graph) WHERE g.status <> 'DELETED' RETURN count(g)")
    Long countActiveGraphs();
}
