package com.portfolio.kg.repository;

import com.portfolio.kg.model.relationship.GraphRelationship;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GraphRelationshipRepository extends Neo4jRepository<GraphRelationship, Long> {

    /**
     * 查找两个节点之间的所有关系
     */
    @Query("MATCH (r:GraphRelationship)-[:FROM_NODE]->(source:GraphNode), " +
           "(r)-[:TO_NODE]->(target:GraphNode), " +
           "(r)-[:HAS_TYPE]->(rt:RelationType) " +
           "WHERE id(source) = $sourceId AND id(target) = $targetId " +
           "RETURN r, source, target, rt")
    List<GraphRelationship> findBetweenNodes(@Param("sourceId") Long sourceId,
                                           @Param("targetId") Long targetId);

    /**
     * 查找指定节点的所有关系
     */
    @Query("MATCH (r:GraphRelationship)-[:FROM_NODE]->(source:NodeBase), " +
           "(r)-[:TO_NODE]->(target:NodeBase), " +
           "(r)-[:HAS_TYPE]->(rt:RelationType) " +
           "WHERE id(source) = $nodeId OR id(target) = $nodeId " +
           "RETURN r, source, target, rt")
    List<GraphRelationship> findByNodeId(@Param("nodeId") Long nodeId);

    /**
     * 根据关系类型查找关系
     */
    @Query("MATCH (r:GraphRelationship)-[:HAS_TYPE]->(rt:RelationType) " +
           "WHERE id(rt) = $relationTypeId " +
           "RETURN r")
    List<GraphRelationship> findByRelationTypeId(@Param("relationTypeId") Long relationTypeId);

    /**
     * 根据关系名称搜索关系
     */
    @Query("MATCH (r:GraphRelationship) " +
           "WHERE r.name CONTAINS $keyword " +
           "RETURN r LIMIT $limit")
    List<GraphRelationship> searchByName(@Param("keyword") String keyword,
                                       @Param("limit") Integer limit);


    /**
     * 统计图谱中的关系数量
     */
    @Query("MATCH (g:Graph)<-[:BELONGS_TO]-(n1:GraphNode), " +
           "(g)<-[:BELONGS_TO]-(n2:GraphNode), " +
           "(r:GraphRelationship)-[:FROM_NODE]->(source:GraphNode), " +
           "(r)-[:TO_NODE]->(target:GraphNode) " +
           "WHERE id(g) = $graphId AND " +
           "(id(source) = id(n1) OR id(source) = id(n2)) AND " +
           "(id(target) = id(n1) OR id(target) = id(n2)) " +
           "RETURN count(DISTINCT r)")
    Long countByGraphId(@Param("graphId") Long graphId);

    /**
     * 查找最短路径 - 基于关系节点的路径查找
     */
    @Query("MATCH (start:GraphNode), (end:GraphNode) " +
           "WHERE id(start) = $startId AND id(end) = $endId " +
           "MATCH path = (start)-[:CONNECTED*]-(end) " +
           "RETURN path LIMIT 1")
    List<Object> findShortestPath(@Param("startId") Long startId,
                                 @Param("endId") Long endId);

    /**
     * 查找指定深度内的所有路径
     */
    @Query("MATCH (start:GraphNode), (end:GraphNode) " +
           "WHERE id(start) = $startId AND id(end) = $endId " +
           "MATCH path = (start)-[:CONNECTED*1..$maxDepth]-(end) " +
           "RETURN path LIMIT $limit")
    List<Object> findAllPaths(@Param("startId") Long startId,
                             @Param("endId") Long endId,
                             @Param("maxDepth") Integer maxDepth,
                             @Param("limit") Integer limit);

    /**
     * 删除两个节点之间的特定关系
     */
    @Query("MATCH (r:GraphRelationship)-[:FROM_NODE]->(source:GraphNode), " +
           "(r)-[:TO_NODE]->(target:GraphNode) " +
           "WHERE id(source) = $sourceId AND id(target) = $targetId AND r.name = $relationName " +
           "DELETE r")
    void deleteRelationship(@Param("sourceId") Long sourceId,
                           @Param("targetId") Long targetId,
                           @Param("relationName") String relationName);

    /**
     * 根据图谱ID查找所有关系
     */
    List<GraphRelationship> findAllByGraphId(Long graphId);

    /**
     * 创建关系
     */
    @Query("MATCH (source:NodeBase), (target:NodeBase), (relationType:RelationType) " +
           "WHERE id(source) = $sourceId AND id(target) = $targetId AND id(relationType) = $relationTypeId " +
           "CREATE (r:GraphRelationship {name: $relationName, graphId: $graphId}) " +
           "CREATE (r)-[:FROM_NODE]->(source) " +
           "CREATE (r)-[:TO_NODE]->(target) " +
           "CREATE (r)-[:HAS_TYPE]->(relationType) " +
           "RETURN r")
    GraphRelationship createRelationship(@Param("sourceId") Long sourceId,
                                        @Param("targetId") Long targetId,
                                        @Param("relationName") String relationName,
                                        @Param("relationTypeId") Long relationTypeId,
                                        @Param("graphId") Long graphId);

    // ==================== 关系规约相关查询方法 ====================

    /**
     * 查找相关关系
     */
    @Query("MATCH (r:GraphRelationship)-[:FROM_NODE]->(source:NodeBase), " +
           "(r)-[:TO_NODE]->(target:NodeBase), " +
           "(r)-[:HAS_TYPE]->(rt:RelationType) " +
           "WHERE (id(source) = $sourceNodeId OR id(target) = $sourceNodeId " +
           "OR id(source) = $targetNodeId OR id(target) = $targetNodeId) " +
           "AND id(r) <> $excludeRelationshipId " +
           "RETURN r, source, target, rt")
    List<GraphRelationship> findRelatedRelationships(@Param("sourceNodeId") Long sourceNodeId,
                                                     @Param("targetNodeId") Long targetNodeId,
                                                     @Param("excludeRelationshipId") Long excludeRelationshipId);

    /**
     * 查找重复关系
     */
    @Query("MATCH (r:GraphRelationship)-[:FROM_NODE]->(source:NodeBase), " +
           "(r)-[:TO_NODE]->(target:NodeBase), " +
           "(r)-[:HAS_TYPE]->(rt:RelationType) " +
           "WHERE id(source) = $sourceNodeId AND id(target) = $targetNodeId " +
           "AND id(rt) = $relationTypeId AND id(r) <> $excludeRelationshipId " +
           "RETURN r, source, target, rt")
    List<GraphRelationship> findDuplicateRelationships(@Param("sourceNodeId") Long sourceNodeId,
                                                       @Param("targetNodeId") Long targetNodeId,
                                                       @Param("relationTypeId") Long relationTypeId,
                                                       @Param("excludeRelationshipId") Long excludeRelationshipId);

    /**
     * 查找传递关系
     */
    @Query("MATCH (r1:GraphRelationship)-[:FROM_NODE]->(source:NodeBase), " +
           "(r1)-[:TO_NODE]->(intermediate:NodeBase), " +
           "(r1)-[:HAS_TYPE]->(rt:RelationType), " +
           "(r2:GraphRelationship)-[:FROM_NODE]->(intermediate), " +
           "(r2)-[:TO_NODE]->(target:NodeBase), " +
           "(r2)-[:HAS_TYPE]->(rt), " +
           "(r3:GraphRelationship)-[:FROM_NODE]->(source), " +
           "(r3)-[:TO_NODE]->(target), " +
           "(r3)-[:HAS_TYPE]->(rt) " +
           "WHERE id(source) = $sourceNodeId AND id(target) = $targetNodeId " +
           "AND id(rt) = $relationTypeId AND id(r3) <> $excludeRelationshipId " +
           "RETURN r3, source, target, rt")
    List<GraphRelationship> findTransitiveRelationships(@Param("sourceNodeId") Long sourceNodeId,
                                                        @Param("targetNodeId") Long targetNodeId,
                                                        @Param("relationTypeId") Long relationTypeId,
                                                        @Param("excludeRelationshipId") Long excludeRelationshipId);

    /**
     * 查找双向关系
     */
    @Query("MATCH (r:GraphRelationship)-[:FROM_NODE]->(target:NodeBase), " +
           "(r)-[:TO_NODE]->(source:NodeBase), " +
           "(r)-[:HAS_TYPE]->(rt:RelationType) " +
           "WHERE id(source) = $sourceNodeId AND id(target) = $targetNodeId " +
           "AND id(r) <> $excludeRelationshipId " +
           "RETURN r, source, target, rt")
    List<GraphRelationship> findBidirectionalRelationships(@Param("sourceNodeId") Long sourceNodeId,
                                                           @Param("targetNodeId") Long targetNodeId,
                                                           @Param("excludeRelationshipId") Long excludeRelationshipId);
}
