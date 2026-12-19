package com.portfolio.kg.repository;

import com.portfolio.kg.model.entity.RelationType;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RelationTypeRepository extends Neo4jRepository<RelationType, Long> {

    /**
     * 根据名称查找关系类型
     */
    Optional<RelationType> findByName(String name);

    /**
     * 查找所有启用的关系类型
     */
    @Query("MATCH (rt:RelationType) WHERE rt.enabled = true RETURN rt ORDER BY rt.name")
    List<RelationType> findEnabledTypes();

    /**
     * 根据方向查找关系类型
     */
    List<RelationType> findByDirection(String direction);

    /**
     * 根据创建者查找关系类型
     */
    List<RelationType> findByCreator(String creator);

    /**
     * 搜索关系类型（按名称或描述）
     */
    @Query("MATCH (rt:RelationType) " +
           "WHERE rt.name CONTAINS $keyword OR rt.description CONTAINS $keyword " +
           "RETURN rt ORDER BY rt.name")
    List<RelationType> searchByKeyword(@Param("keyword") String keyword);

    /**
     * 统计启用的关系类型数量
     */
    @Query("MATCH (rt:RelationType) WHERE rt.enabled = true RETURN count(rt)")
    Long countEnabledTypes();

    /**
     * 禁用关系类型
     */
    @Query("MATCH (rt:RelationType) WHERE id(rt) = $typeId SET rt.enabled = false RETURN rt")
    RelationType disableType(@Param("typeId") Long typeId);

    /**
     * 启用关系类型
     */
    @Query("MATCH (rt:RelationType) WHERE id(rt) = $typeId SET rt.enabled = true RETURN rt")
    RelationType enableType(@Param("typeId") Long typeId);

    /**
     * 查找使用指定关系类型的关系数量
     */
    @Query("MATCH ()-[r:GRAPH_RELATIONSHIP]-() WHERE r.relationTypeId = $typeId RETURN count(r)")
    Long countUsageByTypeId(@Param("typeId") Long typeId);

    /**
     * 批量创建关系类型
     */
    @Query("UNWIND $types as type " +
           "CREATE (rt:RelationType {" +
           "name: type.name, description: type.description, color: type.color, " +
           "direction: type.direction, enabled: true, createTime: datetime(), " +
           "creator: type.creator}) " +
           "RETURN rt")
    List<RelationType> createBatch(@Param("types") List<RelationType> types);
}
