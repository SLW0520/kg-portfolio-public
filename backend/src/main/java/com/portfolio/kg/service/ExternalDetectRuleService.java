package com.portfolio.kg.service;

import com.portfolio.kg.mapper.ExternalDetectRuleMapper;
import com.portfolio.kg.model.dto.TaskPlanDetectDTO;
import com.portfolio.kg.model.entity.TaskPlan;
import com.portfolio.kg.model.entity.ExternalDetectResult;
import com.portfolio.kg.model.entity.ExternalDetectRule;
import com.portfolio.kg.model.entity.ExternalDetectValue;
import org.apache.commons.beanutils.PropertyUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExternalDetectRuleService {

    @Resource
    private ExternalDetectRuleMapper externalDetectRuleMapper;

    public List<ExternalDetectRule> selectAll() {
        return externalDetectRuleMapper.selectList(null);
    }

    public ExternalDetectRule selectById(Long id) {
        return externalDetectRuleMapper.selectById(id);
    }

    public int insert(ExternalDetectRule externalDetectRule) {
        List<ExternalDetectRule> existed = externalDetectRuleMapper.selectList(null);
        validatePriorities(externalDetectRule, existed);
        return externalDetectRuleMapper.insert(externalDetectRule);
    }

    public int update(ExternalDetectRule externalDetectRule) {
        return externalDetectRuleMapper.updateById(externalDetectRule);
    }

    public int delete(Long id) {
        return externalDetectRuleMapper.deleteById(id);
    }

    /**
     * 验证检测规则及其检测值的优先级是否合法。
     * @param externalDetectRule 待验证的检测规则
     * @param existed 已存在的检测规则
     */
    private static void validatePriorities(ExternalDetectRule externalDetectRule, List<ExternalDetectRule> existed) {
        // 检查DetectRule中是否有重复的priority值
        Set<Integer> rulePrioritySet = existed.stream()
                .map(ExternalDetectRule::getPriority)
                .collect(Collectors.toSet());

        if (!rulePrioritySet.add(externalDetectRule.getPriority())) {
            throw new IllegalArgumentException("检测规则中包含重复的优先级值");
        }

        // 检查DetectValueList中是否有重复的priority值
        if (externalDetectRule.getExternalDetectValueList() == null || externalDetectRule.getExternalDetectValueList().isEmpty()) {
            throw new IllegalArgumentException("检测规则中没有检测值");
        }
        Set<Integer> valuePrioritySet = new HashSet<>();
        List<Integer> duplicatePriorities = externalDetectRule.getExternalDetectValueList().stream()
                .map(ExternalDetectValue::getPriority)
                .filter(priority -> !valuePrioritySet.add(priority))
                .collect(Collectors.toList());

        if (!duplicatePriorities.isEmpty()) {
            throw new IllegalArgumentException("检测值中包含重复的优先级值");
        }
    }

    /**
     * 对任务计划列表进行执行优先级排序
     * @param plans 待排序的任务计划列表
     * @param rules 检测规则列表
     * @return 排序后的检修计划列表
     */
    public static List<TaskPlanDetectDTO> sortTaskPlans(List<TaskPlan> plans, List<ExternalDetectRule> rules) {
        ExternalDetectResult externalDetectResult = new ExternalDetectResult();
        // 对检测规则按优先级排序
        Collections.sort(rules, Comparator.comparingInt(ExternalDetectRule::getPriority));

        List<TaskPlanDetectDTO> sortedPlans = plans.stream().map(taskPlan -> new TaskPlanDetectDTO().fromTaskPlan(taskPlan)).collect(Collectors.toList());

        // 根据规则列表排序任务计划
        Collections.sort(sortedPlans, (p1, p2) -> {
            try {
                for (ExternalDetectRule rule : rules) {
                    Object value1 = PropertyUtils.getProperty(p1, rule.getField());
                    Object value2 = PropertyUtils.getProperty(p2, rule.getField());

                    int result = 0;
                    if (value1 instanceof Comparable && value2 instanceof Comparable) {
                        result = ((Comparable) value1).compareTo(value2);
                    }

                    // 如果当前规则的字段值不相等，则根据这个结果返回
                    if (result != 0) {
                        p1.getReasonList().add(rule.getField());
                        p2.getReasonList().add(rule.getField());
                        return result;
                    }
                    // 如果相等，继续按照下一个规则的字段比较
                }
            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException("外部冲突检测失败");
            }
            // 所有规则比较后都相等，则按id排序
            return p1.getIdentify().compareTo(p2.getIdentify());
        });
        return sortedPlans;
    }

}
