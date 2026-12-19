package com.portfolio.kg.service;

import com.portfolio.kg.mapper.InternalDetectRuleMapper;
import com.portfolio.kg.model.entity.TaskPlan;
import com.portfolio.kg.model.entity.InternalDetectResult;
import com.portfolio.kg.model.entity.InternalDetectRule;
import org.apache.commons.beanutils.PropertyUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InternalDetectRuleService {

    @Autowired
    private InternalDetectRuleMapper internalDetectRuleMapper;

    public List<InternalDetectRule> selectAll() {
        return internalDetectRuleMapper.selectList(null);
    }

    public InternalDetectRule selectById(Long id) {
        return internalDetectRuleMapper.selectById(id);
    }

    public int insert(InternalDetectRule InternalDetectRule) {
        List<InternalDetectRule> existed = internalDetectRuleMapper.selectList(null);
        return internalDetectRuleMapper.insert(InternalDetectRule);
    }

    public int update(InternalDetectRule InternalDetectRule) {
        return internalDetectRuleMapper.updateById(InternalDetectRule);
    }

    public int delete(Long id) {
        return internalDetectRuleMapper.deleteById(id);
    }

    public static InternalDetectResult evaluateTaskPlan(TaskPlan taskPlan, List<InternalDetectRule> internalDetectRuleList) {
        int count = 0;
        InternalDetectResult internalDetectResult = new InternalDetectResult();
        try {
            for (InternalDetectRule internalDetectRule : internalDetectRuleList) {
                if (internalDetectRule.getValue().equals(PropertyUtils.getProperty(taskPlan, internalDetectRule.getField()))) {
                    internalDetectResult.addConflictField(internalDetectRule.getName(), internalDetectRule.getValue());
                    count++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("内部冲突检测失败");
        }
        if (count == internalDetectRuleList.size()) {
            internalDetectResult.setConflict(true);
        }
        return internalDetectResult;
    }

}
