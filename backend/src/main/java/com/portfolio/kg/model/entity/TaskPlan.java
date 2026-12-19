package com.portfolio.kg.model.entity;

import lombok.Data;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;

/**
 * 通用任务计划模型，用于展示规则检测与排序的领域对象。
 */
@Data
@Node("TaskPlan")
public class TaskPlan {

    @Id
    @GeneratedValue
    private Long identify;

    @Property
    private String name;

    @Property
    private String guideType;

    @Property
    private String status;

    @Property
    private String startTime;

    @Property
    private String endTime;
}
