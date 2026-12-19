package com.portfolio.kg.model.dto;

import com.portfolio.kg.model.entity.TaskPlan;
import lombok.Data;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@Data
public class TaskPlanDetectDTO extends TaskPlan {

    List<String> reasonList = new ArrayList<>();

    public TaskPlanDetectDTO fromTaskPlan(TaskPlan taskPlan) {
        Field[] fields = TaskPlan.class.getDeclaredFields();
        for (Field field : fields) {
            field.setAccessible(true); // 设置可访问性
            try {
                Object value = field.get(taskPlan); // 从b获取字段值
                field.set(this, value); // 将字段值设置到a
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }
        return this;
    }

}
