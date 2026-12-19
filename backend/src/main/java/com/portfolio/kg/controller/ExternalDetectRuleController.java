package com.portfolio.kg.controller;

import com.portfolio.kg.model.entity.ExternalDetectRule;
import com.portfolio.kg.service.ExternalDetectRuleService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/kg-api/externalDetectRule")
public class ExternalDetectRuleController {

    @Resource
    private ExternalDetectRuleService externalDetectRuleService;

    @GetMapping("/selectAll")
    public List<ExternalDetectRule> selectAll() {
        return externalDetectRuleService.selectAll();
    }

    @GetMapping("/selectById")
    public ExternalDetectRule selectById(@RequestParam Long id) {
        return externalDetectRuleService.selectById(id);
    }

    @PostMapping("/insert")
    public int insert(@RequestBody ExternalDetectRule externalDetectRule) {
        return externalDetectRuleService.insert(externalDetectRule);
    }

    @PostMapping("/update")
    public int update(@RequestBody ExternalDetectRule externalDetectRule) {
        return externalDetectRuleService.update(externalDetectRule);
    }

    @PostMapping("/delete")
    public int delete(@RequestParam Long id) {
        return externalDetectRuleService.delete(id);
    }

}
