package com.portfolio.kg.controller;

import com.portfolio.kg.model.Result;
import com.portfolio.kg.model.entity.*;
import com.portfolio.kg.model.relationship.GraphRelationship;
import com.portfolio.kg.service.EntityGraphService;
import com.portfolio.kg.service.FileImportService;
import com.portfolio.kg.service.DataExtractionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 知识图谱控制器
 */
@RestController
@RequestMapping("/kg-api/entity-graph")
@Slf4j
public class EntityGraphController {

    @Resource
    private EntityGraphService entityGraphService;

    @Resource
    private FileImportService fileImportService;

    @Resource
    private DataExtractionService dataExtractionService;

    // ==================== 图谱管理相关接口 ====================

    /**
     * 获取图谱列表
     */
    @GetMapping("/graphs")
    public Result getGraphList() {
        List<Graph> graphs = entityGraphService.getAllGraphs();
        return Result.success(graphs);
    }

    /**
     * 创建新图谱
     */
    @PostMapping("/graphs")
    public Result createGraph(@RequestBody Graph graph) {
        Graph createdGraph = entityGraphService.createGraph(graph);
        return Result.success(createdGraph);
    }

    /**
     * 获取图谱详情
     */
    @GetMapping("/graphs/{graphId}")
    public Result getGraphDetail(@PathVariable Long graphId) {
        Graph graph = entityGraphService.getGraphById(graphId);
        if (graph == null) {
            return Result.fail(404, "图谱不存在");
        }
        return Result.success(graph);
    }

    /**
     * 更新图谱信息
     */
    @PutMapping("/graphs/{graphId}")
    public Result updateGraph(@PathVariable Long graphId, @RequestBody Graph graph) {
        Graph updatedGraph = entityGraphService.updateGraph(graphId, graph);
        if (updatedGraph == null) {
            return Result.fail(404, "图谱不存在");
        }
        return Result.success(updatedGraph);
    }

    /**
     * 删除图谱
     */
    @DeleteMapping("/graphs/{graphId}")
    public Result deleteGraph(@PathVariable Long graphId) {
        boolean success = entityGraphService.deleteGraph(graphId);
        if (!success) {
            return Result.fail(404, "图谱不存在或删除失败");
        }
        return Result.success("删除成功");
    }

    // ==================== 图谱数据相关接口 ====================

    /**
     * 获取图谱数据(节点和关系)
     */
    @GetMapping("/graph-data/{graphId}")
    public Result getGraphData(@PathVariable Long graphId) {
        List<GraphNode> graphData = entityGraphService.getGraphData(graphId);
        return Result.success(graphData);
    }

    // ==================== 节点管理相关接口 ====================

    /**
     * 获取节点列表
     */
    @GetMapping("/nodes")
    public Result getNodeList(@RequestParam(required = false) Long graphId,
                             @RequestParam(required = false) String keyword,
                             @RequestParam(required = false, defaultValue = "50") Integer limit) {
        List<GraphNode> nodes;
        if (keyword != null && !keyword.trim().isEmpty()) {
            nodes = entityGraphService.searchNodes(graphId, keyword, limit);
        } else {
            nodes = entityGraphService.getNodesByGraphId(graphId);
        }
        return Result.success(nodes);
    }

    /**
     * 创建节点
     */
    @PostMapping("/nodes")
    public Result createNode(@RequestBody GraphNode node) {
        GraphNode createdNode = entityGraphService.createNode(node);
        return Result.success(createdNode);
    }

    /**
     * 获取节点详情
     */
    @GetMapping("/nodes/{nodeId}")
    public Result getNodeDetail(@PathVariable Long nodeId) {
        GraphNode node = entityGraphService.getNodeById(nodeId);
        if (node == null) {
            return Result.fail(404, "节点不存在");
        }
        return Result.success(node);
    }

    /**
     * 更新节点
     */
    @PutMapping("/nodes/{nodeId}")
    public Result updateNode(@PathVariable Long nodeId, @RequestBody GraphNode node) {
        GraphNode updatedNode = entityGraphService.updateNode(nodeId, node);
        if (updatedNode == null) {
            return Result.fail(404, "节点不存在");
        }
        return Result.success(updatedNode);
    }

    /**
     * 删除节点
     */
    @DeleteMapping("/nodes/{nodeId}")
    public Result deleteNode(@PathVariable Long nodeId) {
        boolean success = entityGraphService.deleteNode(nodeId);
        if (!success) {
            return Result.fail(404, "节点不存在或删除失败");
        }
        return Result.success("删除成功");
    }

    /**
     * 搜索节点
     */
    @GetMapping("/nodes/search")
    public Result searchNodes(@RequestParam(required = false) Long graphId,
                             @RequestParam String keyword,
                             @RequestParam(required = false, defaultValue = "50") Integer limit) {
        List<GraphNode> nodes = entityGraphService.searchNodes(graphId, keyword, limit);
        return Result.success(nodes);
    }

    // ==================== 关系管理相关接口 ====================

    /**
     * 获取关系列表
     */
    @GetMapping("/relationships")
    public Result getRelationshipList(@RequestParam(required = false) Long graphId) {
        List<GraphRelationship> relationships = entityGraphService.getRelationshipsByGraphId(graphId);
        return Result.success(relationships);
    }

    /**
     * 创建关系
     */
    @PostMapping("/relationships")
    public Result createRelationship(@RequestBody Map<String, Object> relationData) {
        Long sourceNodeId = Long.valueOf(relationData.get("sourceNodeId").toString());
        Long targetNodeId = Long.valueOf(relationData.get("targetNodeId").toString());
        Long graphId = Long.valueOf(relationData.get("graphId").toString());
        String relationName = relationData.get("name").toString();
        Long relationTypeId = Long.valueOf(relationData.get("relationTypeId").toString());

        GraphRelationship relationship = entityGraphService.createRelationship(
            graphId, sourceNodeId, targetNodeId, relationName, relationTypeId);

        if (relationship == null) {
            return Result.fail(500, "创建关系失败");
        }
        return Result.success(relationship);
    }

    /**
     * 更新关系
     */
    @PutMapping("/relationships/{relationId}")
    public Result updateRelationship(@PathVariable Long relationId, @RequestBody Map<String, Object> relationData) {
        GraphRelationship updatedRelation = entityGraphService.updateRelationshipById(relationId, relationData);
        if (updatedRelation == null) {
            return Result.fail(404, "关系不存在");
        }
        return Result.success(updatedRelation);
    }

    /**
     * 删除关系
     */
    @DeleteMapping("/relationships/{relationId}")
    public Result deleteRelationship(@PathVariable Long relationId) {
        boolean success = entityGraphService.deleteRelationshipById(relationId);
        if (!success) {
            return Result.fail(404, "关系不存在或删除失败");
        }
        return Result.success("删除成功");
    }

    /**
     * 搜索关系
     */
    @GetMapping("/relationships/search")
    public Result searchRelationships(@RequestParam String keyword,
                                    @RequestParam(required = false, defaultValue = "50") Integer limit) {
        List<GraphRelationship> relationships = entityGraphService.searchRelationships(keyword, limit);
        return Result.success(relationships);
    }

    // ==================== 关系类型管理接口 ====================

    /**
     * 获取关系类型列表
     */
    @GetMapping("/relation-types")
    public Result getRelationTypes() {
        List<RelationType> relationTypes = entityGraphService.getAllRelationTypes();
        return Result.success(relationTypes);
    }

    /**
     * 创建关系类型
     */
    @PostMapping("/relation-types")
    public Result createRelationType(@RequestBody RelationType relationType) {
        RelationType createdType = entityGraphService.createRelationType(relationType);
        return Result.success(createdType);
    }

    /**
     * 更新关系类型
     */
    @PutMapping("/relation-types/{typeId}")
    public Result updateRelationType(@PathVariable Long typeId, @RequestBody RelationType relationType) {
        RelationType updatedType = entityGraphService.updateRelationType(typeId, relationType);
        if (updatedType == null) {
            return Result.fail(404, "关系类型不存在");
        }
        return Result.success(updatedType);
    }

    /**
     * 删除关系类型
     */
    @DeleteMapping("/relation-types/{typeId}")
    public Result deleteRelationType(@PathVariable Long typeId) {
        boolean success = entityGraphService.deleteRelationType(typeId);
        if (!success) {
            return Result.fail(404, "关系类型不存在或删除失败");
        }
        return Result.success("删除成功");
    }

    // ==================== 查询相关接口 ====================

    /**
     * 全局搜索
     */
    @GetMapping("/search")
    public Result globalSearch(@RequestParam String keyword,
                              @RequestParam(required = false, defaultValue = "50") Integer limit) {
        Map<String, Object> searchResult = entityGraphService.globalSearch(keyword, limit);
        return Result.success(searchResult);
    }

    /**
     * 路径查询
     */
    @PostMapping("/path-query")
    public Result pathQuery(@RequestBody Map<String, Object> queryParams) {
        Long startNodeId = Long.valueOf(queryParams.get("startNodeId").toString());
        Long endNodeId = Long.valueOf(queryParams.get("endNodeId").toString());
        String algorithm = queryParams.get("algorithm") != null ?
            queryParams.get("algorithm").toString() : "shortest";

        List<Object> paths;
        if ("shortest".equals(algorithm)) {
            paths = entityGraphService.findShortestPath(startNodeId, endNodeId);
        } else {
            Integer maxDepth = queryParams.get("maxDepth") != null ?
                Integer.valueOf(queryParams.get("maxDepth").toString()) : 5;
            Integer limit = queryParams.get("limit") != null ?
                Integer.valueOf(queryParams.get("limit").toString()) : 10;
            paths = entityGraphService.findAllPaths(startNodeId, endNodeId, maxDepth, limit);
        }

        // 包装返回结果，确保前端能正确解析
        Map<String, Object> result = new HashMap<>();
        result.put("path", paths);
        result.put("algorithm", algorithm);
        result.put("startNodeId", startNodeId);
        result.put("endNodeId", endNodeId);

        return Result.success(result);
    }

    // ==================== 属性管理相关接口 ====================

    /**
     * 获取节点属性列表
     */
    @GetMapping("/nodes/{nodeId}/attributes")
    public Result getNodeAttributes(@PathVariable Long nodeId) {
        List<NodeAttribute> attributes = entityGraphService.getNodeAttributes(nodeId);
        return Result.success(attributes);
    }

    /**
     * 添加节点属性
     */
    @PostMapping("/nodes/{nodeId}/attributes")
    public Result addNodeAttribute(@PathVariable Long nodeId, @RequestBody NodeAttribute attribute) {
        NodeAttribute createdAttribute = entityGraphService.addNodeAttribute(nodeId, attribute);
        return Result.success(createdAttribute);
    }

    /**
     * 更新节点属性
     */
    @PutMapping("/nodes/{nodeId}/attributes/{attributeId}")
    public Result updateNodeAttribute(@PathVariable Long nodeId,
                                    @PathVariable Long attributeId,
                                    @RequestBody NodeAttribute attribute) {
        NodeAttribute updatedAttribute = entityGraphService.updateNodeAttribute(nodeId, attributeId, attribute);
        if (updatedAttribute == null) {
            return Result.fail(404, "属性不存在");
        }
        return Result.success(updatedAttribute);
    }

    /**
     * 删除节点属性
     */
    @DeleteMapping("/nodes/{nodeId}/attributes/{attributeId}")
    public Result deleteNodeAttribute(@PathVariable Long nodeId, @PathVariable Long attributeId) {
        boolean success = entityGraphService.deleteNodeAttribute(nodeId, attributeId);
        if (!success) {
            return Result.fail(404, "属性不存在或删除失败");
        }
        return Result.success("删除成功");
    }

    // ==================== 批量导入相关接口 ====================

    /**
     * Excel文件导入
     */
    @PostMapping("/import/excel")
    public Result importFromExcel(@RequestParam("file") MultipartFile file,
                                 @RequestParam("graphId") Long graphId,
                                 @RequestParam(value = "directImport", required = false, defaultValue = "false") Boolean directImport) {
        FileImportService.ImportResult importResult = fileImportService.importFromExcel(file, graphId, directImport);
        return Result.success(importResult);
    }

    /**
     * 文档文件导入
     */
    @PostMapping("/import/document")
    public Result importFromDocument(@RequestParam("file") MultipartFile file,
                                   @RequestParam("graphId") Long graphId) {
        FileImportService.ImportResult importResult = fileImportService.importFromDocument(file, graphId);
        return Result.success(importResult);
    }

    /**
     * 确认导入数据
     */
    @PostMapping("/import/confirm")
    public Result confirmImport(@RequestBody Map<String, Object> importData) {
        Long graphId = Long.valueOf(importData.get("graphId").toString());
        FileImportService.ImportResult data = (FileImportService.ImportResult) importData.get("data");
        Map<String, Object> result = fileImportService.confirmImport(graphId, data);
        return Result.success(result);
    }

    // ==================== 实体管理相关接口 ====================

    /**
     * 获取实体树结构
     */
    @GetMapping("/entity/{graphId}")
    public Result getEntityTree(@PathVariable Long graphId) {
        List<GraphNode> entityNodes = entityGraphService.getEntityTree(graphId);
        return Result.success(entityNodes);
    }

    /**
     * 创建实体节点
     */
    @PostMapping("/entity")
    public Result createEntityNode(@RequestBody EntityNode entityNode) {
        EntityNode createdNode = entityGraphService.createEntityNode(entityNode);
        return Result.success(createdNode);
    }

    /**
     * 更新实体节点
     */
    @PutMapping("/entity/{nodeId}")
    public Result updateEntityNode(@PathVariable Long nodeId, @RequestBody EntityNode entityNode) {
        EntityNode updatedNode = entityGraphService.updateEntityNode(nodeId, entityNode);
        if (updatedNode == null) {
            return Result.fail(404, "实体节点不存在");
        }
        return Result.success(updatedNode);
    }

    /**
     * 删除实体节点
     */
    @DeleteMapping("/entity/{nodeId}")
    public Result deleteEntityNode(@PathVariable Long nodeId) {
        boolean success = entityGraphService.deleteEntityNode(nodeId);
        if (!success) {
            return Result.fail(404, "实体节点不存在或删除失败");
        }
        return Result.success("删除成功");
    }

    // ==================== 数据提取与标注接口 ====================

    /**
     * 文本数据提取
     */
    @PostMapping("/extract/text")
    public Result extractFromText(@RequestBody Map<String, Object> requestData) {
        String text = (String) requestData.get("text");
        if (text == null || text.trim().isEmpty()) {
            return Result.fail(400, "文本内容不能为空");
        }

        DataExtractionService.ExtractionResult result = dataExtractionService.extractFromText(text);
        return Result.success(result);
    }

    /**
     * 转换提取结果为图谱数据
     */
    @PostMapping("/extract/convert")
    public Result convertExtractionToGraph(@RequestBody Map<String, Object> requestData) {
        Long graphId = Long.valueOf(requestData.get("graphId").toString());
        String text = (String) requestData.get("text");

        DataExtractionService.ExtractionResult extractionResult = dataExtractionService.extractFromText(text);
        Map<String, Object> graphData = dataExtractionService.convertToGraphData(extractionResult, graphId);

        return Result.success(graphData);
    }

    /**
     * 确认提取数据并保存
     */
    @PostMapping("/extract/confirm")
    public Result confirmExtractionData(@RequestBody Map<String, Object> requestData) {
        Long graphId = Long.valueOf(requestData.get("graphId").toString());
        @SuppressWarnings("unchecked")
        Map<String, Object> extractionData = (Map<String, Object>) requestData.get("data");

        Map<String, Object> result = dataExtractionService.confirmExtractionData(graphId, extractionData);
        return Result.success(result);
    }

    // ==================== 样式配置相关接口 ====================

    /**
     * 获取图谱样式配置
     */
    @GetMapping("/graphs/{graphId}/style")
    public Result getStyleConfig(@PathVariable Long graphId) {
        Map<String, Object> styleConfig = entityGraphService.getStyleConfig(graphId);
        if (styleConfig == null) {
            return Result.fail(404, "图谱不存在");
        }
        return Result.success(styleConfig);
    }

    /**
     * 更新图谱样式配置
     */
    @PutMapping("/graphs/{graphId}/style")
    public Result updateStyleConfig(@PathVariable Long graphId, @RequestBody Map<String, Object> styleConfig) {
        Map<String, Object> updatedConfig = entityGraphService.updateStyleConfig(graphId, styleConfig);
        if (updatedConfig == null) {
            return Result.fail(404, "图谱不存在");
        }
        return Result.success(updatedConfig);
    }

    // ==================== 关系规约相关接口 ====================

    /**
     * 获取相关关系
     */
    @GetMapping("/relationships/{relationshipId}/related")
    public Result getRelatedRelationships(@PathVariable Long relationshipId) {
        List<GraphRelationship> relatedRelationships = entityGraphService.getRelatedRelationships(relationshipId);
        return Result.success(relatedRelationships);
    }

    /**
     * 合并关系
     */
    @PostMapping("/relationships/merge")
    public Result mergeRelationships(@RequestBody Map<String, Object> mergeData) {
        // 安全地转换primaryRelationshipId
        Long primaryRelationshipId = null;
        Object primaryIdObj = mergeData.get("primaryRelationshipId");
        if (primaryIdObj instanceof Integer) {
            primaryRelationshipId = ((Integer) primaryIdObj).longValue();
        } else if (primaryIdObj instanceof Long) {
            primaryRelationshipId = (Long) primaryIdObj;
        } else {
            primaryRelationshipId = Long.valueOf(primaryIdObj.toString());
        }

        @SuppressWarnings("unchecked")
        List<?> relationshipIds = (List<?>) mergeData.get("relationshipIds");

        try {
            Map<String, Object> result = entityGraphService.mergeRelationships(primaryRelationshipId, relationshipIds);
            return Result.success(result);
        } catch (IllegalArgumentException e) {
            return Result.fail(400, e.getMessage());
        } catch (Exception e) {
            log.error("合并关系失败", e);
            return Result.fail(500, "合并关系失败");
        }
    }

    /**
     * 简化关系
     */
    @PostMapping("/relationships/{relationshipId}/simplify")
    public Result simplifyRelationships(@PathVariable Long relationshipId,
                                       @RequestBody Map<String, Object> simplifyData) {
        String simplifyRule = simplifyData.get("rule").toString();

        try {
            Map<String, Object> result = entityGraphService.simplifyRelationships(relationshipId, simplifyRule);
            return Result.success(result);
        } catch (IllegalArgumentException e) {
            return Result.fail(400, e.getMessage());
        } catch (Exception e) {
            log.error("简化关系失败", e);
            return Result.fail(500, "简化关系失败");
        }
    }

    /**
     * 批量关系规约
     */
    @PostMapping("/graphs/{graphId}/relationships/batch-contract")
    public Result batchRelationshipContract(@PathVariable Long graphId,
                                           @RequestBody Map<String, Object> contractData) {
        String contractRule = contractData.get("rule").toString();

        try {
            Map<String, Object> result = entityGraphService.batchRelationshipContract(graphId, contractRule);
            return Result.success(result);
        } catch (Exception e) {
            log.error("批量关系规约失败", e);
            return Result.fail(500, "批量关系规约失败");
        }
    }

    /**
     * 关系规约预览
     * 预览规约操作的影响，不实际执行
     */
    @PostMapping("/relationships/{relationshipId}/contract-preview")
    public Result previewRelationshipContract(@PathVariable Long relationshipId,
                                             @RequestBody Map<String, Object> previewData) {
        String contractType = previewData.get("contractType").toString();

        try {
            Map<String, Object> previewResult = new HashMap<>();

            if ("merge".equals(contractType)) {
                // 预览合并操作
                List<GraphRelationship> relatedRelationships = entityGraphService.getRelatedRelationships(relationshipId);
                previewResult.put("relatedRelationships", relatedRelationships);
                previewResult.put("operation", "合并关系");
                previewResult.put("description", "将选择的关系合并为一个关系，合并后的关系将包含所有原关系的信息");
            } else if ("simplify".equals(contractType)) {
                // 预览简化操作
                String simplifyRule = previewData.get("rule").toString();
                previewResult.put("rule", simplifyRule);
                previewResult.put("operation", "简化关系");

                switch (simplifyRule) {
                    case "remove_duplicate":
                        previewResult.put("description", "移除重复的关系（相同源节点、目标节点和关系类型的关系）");
                        break;
                    case "remove_transitive":
                        previewResult.put("description", "移除传递关系（如果存在A->B、B->C、A->C，则移除A->C）");
                        break;
                    case "merge_bidirectional":
                        previewResult.put("description", "合并双向关系（将A->B和B->A合并为一个双向关系）");
                        break;
                    default:
                        return Result.fail(400, "不支持的简化规则");
                }
            }

            return Result.success(previewResult);
        } catch (Exception e) {
            log.error("关系规约预览失败", e);
            return Result.fail(500, "关系规约预览失败");
        }
    }
}
