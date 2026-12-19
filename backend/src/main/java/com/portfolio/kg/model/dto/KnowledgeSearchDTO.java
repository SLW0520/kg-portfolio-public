package com.portfolio.kg.model.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class KnowledgeSearchDTO {

    private List<Map<String, String>> searchParams;
    private int currentPage;
    private int pageSize;
    private String searchScene;


}
