package com.portfolio.kg.controller;

import com.portfolio.kg.model.Result;
import com.portfolio.kg.model.vo.SearchCriteriaVO;
import com.portfolio.kg.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/kg-api/search")
public class SearchController {

    @Autowired
    private SearchService searchService;

    @PostMapping("/neo4j/search")
    public Result search(@RequestBody SearchCriteriaVO criteria) {
        return Result.success(searchService.searchNodes(criteria));
    }
}
