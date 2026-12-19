package com.portfolio.kg.repository;

import com.portfolio.kg.model.entity.GraphNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GraphNodeRepository extends Neo4jRepository<GraphNode, Long> {

    /**
     * 根据图谱ID查找所有节点
     */
    List<GraphNode> findByGraphId(@Param("graphId") Long graphId);

    /**
     * 根据名称和图谱ID查找节点
     */
    @Query("MATCH (g:Graph)<-[:BELONGS_TO]-(n:GraphNode) WHERE id(g) = $graphId AND n.name = $name RETURN n")
    Optional<GraphNode> findByNameAndGraphId(@Param("name") String name, @Param("graphId") Long graphId);

    /**
     * 根据类别查找节点
     */
    @Query("MATCH (g:Graph)<-[:BELONGS_TO]-(n:GraphNode) WHERE id(g) = $graphId AND n.category = $category RETURN n")
    List<GraphNode> findByCategoryAndGraphId(@Param("category") Integer category, @Param("graphId") Long graphId);

    /**
     * 搜索节点（按名称模糊匹配）
     */
    @Query("MATCH (g:Graph)<-[:BELONGS_TO]-(n:GraphNode) " +
           "WHERE id(g) = $graphId AND n.name CONTAINS $keyword " +
           "RETURN n ORDER BY n.name LIMIT $limit")
    List<GraphNode> searchByKeyword(@Param("graphId") Long graphId,
                                   @Param("keyword") String keyword,
                                   @Param("limit") Integer limit);

    /**
     * 全局搜索节点（跨图谱）
     */
    @Query("MATCH (n:GraphNode) WHERE n.name CONTAINS $keyword " +
           "RETURN n ORDER BY n.name LIMIT $limit")
    List<GraphNode> globalSearchByKeyword(@Param("keyword") String keyword,
                                         @Param("limit") Integer limit);

    /**
     * 查找节点的所有子节点
     */
    @Query("MATCH (parent:GraphNode)-[:PARENT_OF*]->(child:GraphNode) " +
           "WHERE id(parent) = $parentId RETURN child")
    List<GraphNode> findAllChildren(@Param("parentId") Long parentId);

    /**
     * 查找节点的直接子节点
     */
    @Query("MATCH (parent:GraphNode)-[:PARENT_OF]->(child:GraphNode) " +
           "WHERE id(parent) = $parentId RETURN child")
    List<GraphNode> findDirectChildren(@Param("parentId") Long parentId);

    /**
     * 查找根节点（没有父节点的节点）
     */
    @Query("MATCH (g:Graph)<-[:BELONGS_TO]-(n:GraphNode) " +
           "WHERE id(g) = $graphId AND NOT (n)<-[:PARENT_OF]-() " +
           "RETURN n ORDER BY n.category, n.name")
    List<GraphNode> findRootNodes(@Param("graphId") Long graphId);

    /**
     * 统计图谱中的节点数量
     */
    @Query("MATCH (g:Graph)<-[:BELONGS_TO]-(n:GraphNode) WHERE id(g) = $graphId RETURN count(n)")
    Long countByGraphId(@Param("graphId") Long graphId);

    /**
     * 查找与指定节点有关系的所有节点
     */
    @Query("MATCH (n:GraphNode)-[r]-(connected:GraphNode) " +
           "WHERE id(n) = $nodeId " +
           "RETURN DISTINCT connected")
    List<GraphNode> findConnectedNodes(@Param("nodeId") Long nodeId);

    /**
     * 删除节点及其所有关系
     */
    @Query("MATCH (n:GraphNode) WHERE id(n) = $nodeId " +
           "DETACH DELETE n")
    void deleteNodeWithRelationships(@Param("nodeId") Long nodeId);
}
