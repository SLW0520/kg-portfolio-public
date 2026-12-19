package com.portfolio.kg.model.entity;

import lombok.Data;
import org.springframework.data.neo4j.core.schema.*;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 关系类型实体类
 */
@Data
@Node("RelationType")
public class RelationType {

    @Id @GeneratedValue
    private Long id;

    /**
     * 关系类型名称
     */
    @Property
    private String name;

    /**
     * 关系类型描述
     */
    @Property
    private String description;

    /**
     * 关系颜色 (用于图谱显示)
     */
    @Property
    private String color;

    /**
     * 关系方向 (INCOMING, OUTGOING, UNDIRECTED)
     */
    @Property
    private String direction;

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
     * 是否启用
     */
    @Property
    private Boolean enabled;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RelationType that = (RelationType) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
