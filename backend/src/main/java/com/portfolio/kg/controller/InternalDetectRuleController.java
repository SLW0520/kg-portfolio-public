package com.portfolio.kg.controller;

import com.portfolio.kg.model.entity.InternalDetectRule;
import com.portfolio.kg.service.InternalDetectRuleService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/kg-api/internalDetectRule")
public class InternalDetectRuleController {

    @Resource
    private InternalDetectRuleService internalDetectRuleService;

    @GetMapping("/selectAll")
    public List<InternalDetectRule> selectAll() {
        return internalDetectRuleService.selectAll();
    }

    @GetMapping("/selectById")
    public InternalDetectRule selectById(@RequestParam Long id) {
        return internalDetectRuleService.selectById(id);
    }

    @PostMapping("/insert")
    public int insert(@RequestBody InternalDetectRule internalDetectRule) {
        return internalDetectRuleService.insert(internalDetectRule);
    }

    @PostMapping("/update")
    public int update(@RequestBody InternalDetectRule internalDetectRule) {
        return internalDetectRuleService.update(internalDetectRule);
    }

    @PostMapping("/delete")
    public int delete(@RequestParam Long id) {
        return internalDetectRuleService.delete(id);
    }

}
