package com.portfolio.kg.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.springframework.data.neo4j.core.schema.*;

import java.util.List;
import java.util.Objects;

/**
 * 知识图谱节点实体类
 */
@Data
@Node("GraphNode")
public class GraphNode extends NodeBase {

    /**
     * 节点名称
     */
    @Property
    private String name;

    /**
     * 节点类别 (0-核心概念, 1-一级概念, 2-二级概念, 3-具体技术)
     */
    @Property
    private Integer category;

    /**
     * 节点定义
     */
    @Property
    private String definition;

    @Property
    private String type = "GraphNode";

    /**
     * 别名列表 (JSON字符串)
     */
    @Property
    private List<String> aliases;

    /**
     * 标签列表 (JSON字符串)
     */
    @Property
    private List<String> tags;

    /**
     * 相关文献 (JSON字符串)
     */
    @Property
    private String relatedLiterature;

    /**
     * 参与者 (JSON字符串)
     */
    @Property
    private String participants;

    /**
     * 事件信息 (JSON字符串)
     */
    @Property
    private String eventInfo;

    /**
     * 节点在图谱中的显示大小
     */
    @Property
    private Integer symbolSize;

    /**
     * 所属图谱
     */
    @Relationship(type = "BELONGS_TO", direction = Relationship.Direction.OUTGOING)
    private Graph graph;

    /**
     * 节点属性
     */
    @Relationship(type = "HAS_ATTRIBUTE", direction = Relationship.Direction.OUTGOING)
    private List<NodeAttribute> attributes;

    /**
     * 父节点关系
     */
    @Relationship(type = "PARENT_OF", direction = Relationship.Direction.INCOMING)
    private GraphNode parent;

    /**
     * 子节点关系
     */
    @Relationship(type = "PARENT_OF", direction = Relationship.Direction.OUTGOING)
    @JsonIgnore
    private List<GraphNode> children;

    /**
     * 实体节点关系
     */
    @Relationship(type = "BELONGS_TO", direction = Relationship.Direction.INCOMING)
    private List<EntityNode> entityNodes;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        GraphNode graphNode = (GraphNode) o;
        return Objects.equals(getId(), graphNode.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getId());
    }
}
