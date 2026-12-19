package com.portfolio.kg.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.springframework.data.neo4j.core.schema.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * 知识图谱实体类
 */
@Data
@Node("Graph")
public class Graph {

    @Id @GeneratedValue
    private Long id;

    /**
     * 图谱名称
     */
    @Property
    private String name;

    /**
     * 图谱描述
     */
    @Property
    private String description;

    /**
     * 创建时间
     */
    @Property
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Property
    private LocalDateTime updateTime;

    /**
     * 创建者
     */
    @Property
    private String creator;

    /**
     * 节点数量
     */
    @Property
    private Integer nodeCount;

    /**
     * 关系数量
     */
    @Property
    private Integer relationshipCount;

    /**
     * 图谱状态 (ACTIVE, INACTIVE, DELETED)
     */
    @Property
    private String status;

    /**
     * 图谱包含的节点
     */
    @Relationship(type = "BELONGS_TO", direction = Relationship.Direction.INCOMING)
    @JsonIgnore
    private List<GraphNode> nodes;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Graph graph = (Graph) o;
        return Objects.equals(id, graph.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
