package com.portfolio.kg.repository;

import com.portfolio.kg.model.entity.NodeAttribute;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NodeAttributeRepository extends Neo4jRepository<NodeAttribute, Long> {

       Optional<NodeAttribute> findById(@Param("id") Long id);

       /**
        * 根据节点ID查找所有属性
        */
       @Query("MATCH (n:GraphNode)-[:HAS_ATTRIBUTE]->(a:NodeAttribute) " +
                     "WHERE id(n) = $nodeId " +
                     "RETURN a ORDER BY a.name")
       List<NodeAttribute> findByNodeId(@Param("nodeId") Long nodeId);

       /**
        * 根据节点ID和属性名称查找属性
        */
       @Query("MATCH (n:GraphNode)-[:HAS_ATTRIBUTE]->(a:NodeAttribute) " +
                     "WHERE id(n) = $nodeId AND a.name = $name " +
                     "RETURN a")
       Optional<NodeAttribute> findByNodeIdAndName(@Param("nodeId") Long nodeId,
                     @Param("name") String name);

       /**
        * 根据数据类型查找属性
        */
       @Query("MATCH (n:GraphNode)-[:HAS_ATTRIBUTE]->(a:NodeAttribute) " +
                     "WHERE id(n) = $nodeId AND a.dataType = $dataType " +
                     "RETURN a")
       List<NodeAttribute> findByNodeIdAndDataType(@Param("nodeId") Long nodeId,
                     @Param("dataType") String dataType);

       /**
        * 查找需要在知识卡片中显示的属性
        */
       @Query("MATCH (n:GraphNode)-[:HAS_ATTRIBUTE]->(a:NodeAttribute) " +
                     "WHERE id(n) = $nodeId AND a.showInCard = true " +
                     "RETURN a ORDER BY a.name")
       List<NodeAttribute> findDisplayAttributesByNodeId(@Param("nodeId") Long nodeId);

       /**
        * 根据父属性查找子属性
        */
       @Query("MATCH (n:GraphNode)-[:HAS_ATTRIBUTE]->(a:NodeAttribute) " +
                     "WHERE id(n) = $nodeId AND a.parentAttribute = $parentAttribute " +
                     "RETURN a")
       List<NodeAttribute> findByNodeIdAndParentAttribute(@Param("nodeId") Long nodeId,
                     @Param("parentAttribute") String parentAttribute);

       /**
        * 搜索属性（按名称或描述）
        */
       @Query("MATCH (n:GraphNode)-[:HAS_ATTRIBUTE]->(a:NodeAttribute) " +
                     "WHERE id(n) = $nodeId AND (a.name CONTAINS $keyword OR a.description CONTAINS $keyword) " +
                     "RETURN a ORDER BY a.name")
       List<NodeAttribute> searchByKeyword(@Param("nodeId") Long nodeId,
                     @Param("keyword") String keyword);

       /**
        * 统计节点的属性数量
        */
       @Query("MATCH (n:GraphNode)-[:HAS_ATTRIBUTE]->(a:NodeAttribute) " +
                     "WHERE id(n) = $nodeId " +
                     "RETURN count(a)")
       Long countByNodeId(@Param("nodeId") Long nodeId);

       /**
        * 删除节点的所有属性
        */
       @Query("MATCH (n:GraphNode)-[:HAS_ATTRIBUTE]->(a:NodeAttribute) " +
                     "WHERE id(n) = $nodeId " +
                     "DETACH DELETE a")
       void deleteAllByNodeId(@Param("nodeId") Long nodeId);

       /**
        * 批量创建属性
        */
       @Query("MATCH (n:GraphNode) WHERE id(n) = $nodeId " +
                     "UNWIND $attributes as attr " +
                     "CREATE (n)-[:HAS_ATTRIBUTE]->(a:NodeAttribute {" +
                     "name: attr.name, value: attr.value, dataType: attr.dataType, " +
                     "description: attr.description, parentAttribute: attr.parentAttribute, " +
                     "showInCard: attr.showInCard, createTime: datetime()}) " +
                     "RETURN a")
       List<NodeAttribute> createBatch(@Param("nodeId") Long nodeId,
                     @Param("attributes") List<NodeAttribute> attributes);
}
