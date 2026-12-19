package com.portfolio.kg.model.vo;

import lombok.Data;

@Data
public class SearchCriteriaVO {

    private String keyword;

    private Integer limit = 20;
}
