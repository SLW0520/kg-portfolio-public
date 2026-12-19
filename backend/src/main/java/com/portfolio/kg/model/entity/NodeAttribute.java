package com.portfolio.kg.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.springframework.data.neo4j.core.schema.*;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 节点属性实体类
 */
@Data
@Node("NodeAttribute")
public class NodeAttribute {

    @Id @GeneratedValue
    private Long id;

    /**
     * 属性名称
     */
    @Property
    private String name;

    /**
     * 属性值
     */
    @Property
    private String value;

    /**
     * 数据类型 (string, number, date, time, datetime, boolean)
     */
    @Property
    private String dataType;

    /**
     * 属性描述
     */
    @Property
    private String description;

    /**
     * 父属性名称
     */
    @Property
    @Relationship(type = "HAS_ATTRIBUTE", direction = Relationship.Direction.INCOMING)
    private NodeAttribute parent;

    /**
     * 是否在知识卡片中显示
     */
    @Property
    private Boolean showInCard;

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
     * 所属节点
     */
    @Relationship(type = "HAS_ATTRIBUTE", direction = Relationship.Direction.INCOMING)
    @JsonIgnore
    private GraphNode node;

    @Relationship(type = "HAS_ATTRIBUTE", direction = Relationship.Direction.OUTGOING)
    @JsonIgnore
    private EntityNode entityNode;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NodeAttribute that = (NodeAttribute) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
