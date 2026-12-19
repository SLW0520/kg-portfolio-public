package com.portfolio.kg.model.relationship;

import com.portfolio.kg.model.entity.GraphNode;
import com.portfolio.kg.model.entity.NodeBase;
import com.portfolio.kg.model.entity.RelationType;
import lombok.Data;
import org.springframework.data.neo4j.core.schema.*;

import java.util.Objects;

/**
 * 知识图谱关系实体类
 */
@Data
@Node("GraphRelationship")
public class GraphRelationship {

    @Id @GeneratedValue
    private Long id;

    /**
     * 关系名称
     */
    @Property
    private String name;

    /**
     * 关系描述
     */
    @Property
    private String description;

    @Property
    private Long graphId;


    /**
     * 源节点
     */
    @Relationship(type = "FROM_NODE", direction = Relationship.Direction.OUTGOING)
    private NodeBase source;

    /**
     * 目标节点
     */
    @Relationship(type = "TO_NODE", direction = Relationship.Direction.OUTGOING)
    private NodeBase target;

    /**
     * 关系类型
     */
    @Relationship(type = "HAS_TYPE", direction = Relationship.Direction.OUTGOING)
    private RelationType relationType;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        GraphRelationship that = (GraphRelationship) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
