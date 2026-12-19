package com.portfolio.kg.service;

import com.portfolio.kg.model.entity.*;
import com.portfolio.kg.model.relationship.GraphRelationship;
import com.portfolio.kg.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 知识图谱核心服务类
 */
@Service
@Slf4j
public class EntityGraphService {

    @Resource
    private GraphRepository graphRepository;

    @Resource
    private GraphNodeRepository graphNodeRepository;

    @Resource
    private GraphRelationshipRepository graphRelationshipRepository;

    @Resource
    private NodeAttributeRepository nodeAttributeRepository;

        @Resource
    private RelationTypeRepository relationTypeRepository;

    @Resource
    private EntityNodeRepository entityNodeRepository;


    // ==================== 图谱管理相关方法 ====================

    /**
     * 获取所有活跃图谱列表
     */
    public List<Graph> getAllGraphs() {
        return graphRepository.findActiveGraphs();
    }

    /**
     * 根据ID获取图谱详情
     */
    public Graph getGraphById(Long graphId) {
        return graphRepository.findById(graphId).orElse(null);
    }

    /**
     * 创建新图谱
     */
    @Transactional
    public Graph createGraph(Graph graph) {
        graph.setCreateTime(LocalDateTime.now());
        graph.setUpdateTime(LocalDateTime.now());
        graph.setStatus("ACTIVE");
        graph.setNodeCount(0);
        graph.setRelationshipCount(0);

        Graph savedGraph = graphRepository.save(graph);
        log.info("创建新图谱: {}", savedGraph.getName());
        return savedGraph;
    }

    /**
     * 更新图谱信息
     */
    @Transactional
    public Graph updateGraph(Long graphId, Graph graphUpdate) {
        Graph existingGraph = graphRepository.findById(graphId).orElse(null);
        if (existingGraph == null) {
            return null;
        }

        if (StringUtils.hasText(graphUpdate.getName())) {
            existingGraph.setName(graphUpdate.getName());
        }
        if (StringUtils.hasText(graphUpdate.getDescription())) {
            existingGraph.setDescription(graphUpdate.getDescription());
        }
        existingGraph.setUpdateTime(LocalDateTime.now());

        Graph updatedGraph = graphRepository.save(existingGraph);
        log.info("更新图谱: {}", updatedGraph.getName());
        return updatedGraph;
    }

    /**
     * 删除图谱（软删除）
     */
    @Transactional
    public boolean deleteGraph(Long graphId) {
        Graph deletedGraph = graphRepository.softDelete(graphId);
        log.info("删除图谱: {}", deletedGraph.getName());
        return true;
    }

    // ==================== 节点管理相关方法 ====================

    /**
     * 获取图谱的所有节点
     */
    public List<GraphNode> getNodesByGraphId(Long graphId) {
        return graphNodeRepository.findByGraphId(graphId);
    }

    /**
     * 根据ID获取节点详情
     */
    public GraphNode getNodeById(Long nodeId) {
        return graphNodeRepository.findById(nodeId).orElse(null);
    }

    /**
     * 创建新节点
     */
    @Transactional
    public GraphNode createNode(GraphNode node) {

        if (node.getSymbolSize() == null) {
            node.setSymbolSize(40); // 默认大小
        }
        if (node.getParent() != null) {
            GraphNode parentNode = graphNodeRepository.findById(node.getParent().getId()).orElse(null);
            // 循环引用检测
            if (parentNode != null && parentNode.getParent() != null && parentNode.getParent().equals(node)) {
                throw new IllegalArgumentException("不能将节点设置为自身的父节点");
            }
            node.setParent(parentNode);
        }
        if (node.getGraph() != null) {
            node.setGraph(graphRepository.findById(node.getGraph().getId()).orElse(null));
        }
        GraphNode savedNode = graphNodeRepository.save(node);

        // 更新图谱节点数量
        if (node.getGraph() != null) {
            graphRepository.updateCounts(node.getGraph().getId());
        }

        log.info("创建新节点: {}", savedNode.getName());
        return savedNode;
    }

    /**
     * 更新节点信息
     */
    @Transactional
    public GraphNode updateNode(Long nodeId, GraphNode nodeUpdate) {
        GraphNode existingNode = graphNodeRepository.findById(nodeId).orElse(null);
        if (existingNode == null) {
            return null;
        }

        if (StringUtils.hasText(nodeUpdate.getName())) {
            existingNode.setName(nodeUpdate.getName());
        }
        if (nodeUpdate.getCategory() != null) {
            existingNode.setCategory(nodeUpdate.getCategory());
        }
        if (StringUtils.hasText(nodeUpdate.getDefinition())) {
            existingNode.setDefinition(nodeUpdate.getDefinition());
        }

        if (nodeUpdate.getParent() != null) {
            GraphNode parentNode = graphNodeRepository.findById(nodeUpdate.getParent().getId()).orElse(null);
            // 循环引用检测
            if (parentNode != null && parentNode.getParent() != null &&parentNode.getParent().equals(existingNode)) {
                throw new IllegalArgumentException("不能将节点设置为自身的父节点");
            }
            existingNode.setParent(parentNode);
        }

        GraphNode updatedNode = graphNodeRepository.save(existingNode);
        log.info("更新节点: {}", updatedNode.getName());
        return updatedNode;
    }

    /**
     * 删除节点
     */
    @Transactional
    public boolean deleteNode(Long nodeId) {
        GraphNode node = graphNodeRepository.findById(nodeId).orElse(null);
        if (node == null) {
            return false;
        }

        // 删除节点的所有属性
        nodeAttributeRepository.deleteAllByNodeId(nodeId);

        // 删除节点及其所有关系
        graphNodeRepository.deleteNodeWithRelationships(nodeId);

        // 更新图谱统计
        if (node.getGraph() != null) {
            graphRepository.updateCounts(node.getGraph().getId());
        }

        log.info("删除节点: {}", node.getName());
        return true;
    }

    /**
     * 搜索节点
     */
    public List<GraphNode> searchNodes(Long graphId, String keyword, Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 50; // 默认限制
        }

        if (graphId != null) {
            return graphNodeRepository.searchByKeyword(graphId, keyword, limit);
        } else {
            return graphNodeRepository.globalSearchByKeyword(keyword, limit);
        }
    }

    // ==================== 关系管理相关方法 ====================

    /**
     * 获取图谱的所有关系
     */
    public List<GraphRelationship> getRelationshipsByGraphId(Long graphId) {
        return graphRelationshipRepository.findAllByGraphId(graphId);
    }

    /**
     * 创建关系 - 使用ORM方式
     */
    @Transactional
    public GraphRelationship createRelationship(Long graphId, Long sourceNodeId, Long targetNodeId,
                                               String relationName, Long relationTypeId) {
        // 使用新的RelationshipService创建关系
        GraphRelationship relationship = graphRelationshipRepository.createRelationship(
            sourceNodeId, targetNodeId, relationName, relationTypeId, graphId);

        log.info("创建关系: {} -> {} ({})", sourceNodeId, targetNodeId, relationName);
        return relationship;
    }

    /**
     * 根据关系ID更新关系
     */
    @Transactional
    public GraphRelationship updateRelationshipById(Long relationId, Map<String, Object> relationData) {
        GraphRelationship existingRelation = graphRelationshipRepository.findById(relationId).orElse(null);
        if (existingRelation == null) {
            return null;
        }

        // 更新关系属性
        if (relationData.containsKey("relationName")) {
            existingRelation.setName(relationData.get("relationName").toString());
        }
        if (relationData.containsKey("relationTypeId")) {
            Long relationTypeId = relationData.get("relationTypeId") != null ?
                Long.valueOf(relationData.get("relationTypeId").toString()) : null;
            if (relationTypeId != null) {
                RelationType relationType = relationTypeRepository.findById(relationTypeId).orElse(null);
                existingRelation.setRelationType(relationType);
            }
        }

        GraphRelationship updatedRelation = graphRelationshipRepository.save(existingRelation);
        log.info("更新关系: {}", updatedRelation.getName());
        return updatedRelation;
    }

    /**
     * 根据关系ID删除关系 - 使用ORM方式
     */
    @Transactional
    public boolean deleteRelationshipById(Long relationId) {
        GraphRelationship relation = graphRelationshipRepository.findById(relationId).orElse(null);
        if (relation == null) {
            return false;
        }

        graphRelationshipRepository.deleteById(relationId);

        log.info("删除关系: {}", relation.getName());
        return true;
    }

    /**
     * 搜索关系
     */
    public List<GraphRelationship> searchRelationships(String keyword, Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 50;
        }
        return graphRelationshipRepository.searchByName(keyword, limit);
    }

    // ==================== 路径查询相关方法 ====================

    /**
     * 查找最短路径
     */
    public List<Object> findShortestPath(Long startNodeId, Long endNodeId) {
        return graphRelationshipRepository.findShortestPath(startNodeId, endNodeId);
    }

    /**
     * 查找所有路径
     */
    public List<Object> findAllPaths(Long startNodeId, Long endNodeId, Integer maxDepth, Integer limit) {
        if (maxDepth == null || maxDepth <= 0) {
            maxDepth = 5; // 默认最大深度
        }
        if (limit == null || limit <= 0) {
            limit = 10; // 默认限制
        }
        return graphRelationshipRepository.findAllPaths(startNodeId, endNodeId, maxDepth, limit);
    }

    // ==================== 属性管理相关方法 ====================

    /**
     * 获取节点的所有属性
     */
    public List<NodeAttribute> getNodeAttributes(Long nodeId) {
        return nodeAttributeRepository.findByNodeId(nodeId);
    }

    /**
     * 添加节点属性
     */
    @Transactional
    public NodeAttribute addNodeAttribute(Long nodeId, NodeAttribute attribute) {
        GraphNode node = graphNodeRepository.findById(nodeId).orElse(null);
        if (node == null) {
            return null;
        }

        // 循环检测
        if (attribute.getParent() != null) {
            Optional<NodeAttribute> parentAttribute = nodeAttributeRepository.findById(attribute.getParent().getId());
            if (parentAttribute.isPresent() && parentAttribute.get().getParent() != null && parentAttribute.get().getParent().getId().equals(nodeId)) {
                throw new IllegalArgumentException("不能将节点属性设置为自身的父属性");
            }
        }

        attribute.setNode(node);
        attribute.setCreateTime(LocalDateTime.now());
        attribute.setUpdateTime(LocalDateTime.now());

        NodeAttribute savedAttribute = nodeAttributeRepository.save(attribute);
        log.info("为节点 {} 添加属性: {}", node.getName(), attribute.getName());
        return savedAttribute;
    }

    /**
     * 更新节点属性
     */
    @Transactional
    public NodeAttribute updateNodeAttribute(Long nodeId, Long attributeId, NodeAttribute attributeUpdate) {
        NodeAttribute existingAttribute = nodeAttributeRepository.findById(attributeId).orElse(null);
        if (existingAttribute == null || !existingAttribute.getNode().getId().equals(nodeId)) {
            return null;
        }

        if (StringUtils.hasText(attributeUpdate.getName())) {
            existingAttribute.setName(attributeUpdate.getName());
        }
        if (StringUtils.hasText(attributeUpdate.getValue())) {
            existingAttribute.setValue(attributeUpdate.getValue());
        }
        if (StringUtils.hasText(attributeUpdate.getDataType())) {
            existingAttribute.setDataType(attributeUpdate.getDataType());
        }
        if (StringUtils.hasText(attributeUpdate.getDescription())) {
            existingAttribute.setDescription(attributeUpdate.getDescription());
        }
        if (attributeUpdate.getShowInCard() != null) {
            existingAttribute.setShowInCard(attributeUpdate.getShowInCard());
        }

        // 循环检测
        if (attributeUpdate.getParent() != null) {
            Optional<NodeAttribute> parentAttribute = nodeAttributeRepository.findById(attributeUpdate.getParent().getId());
            if (parentAttribute.isPresent() && parentAttribute.get().getParent() != null && parentAttribute.get().getParent().getId().equals(nodeId)) {
                throw new IllegalArgumentException("不能将节点属性设置为自身的父属性");
            }
        }

        existingAttribute.setUpdateTime(LocalDateTime.now());

        NodeAttribute updatedAttribute = nodeAttributeRepository.save(existingAttribute);
        log.info("更新节点属性: {}", updatedAttribute.getName());
        return updatedAttribute;
    }

    /**
     * 删除节点属性
     */
    @Transactional
    public boolean deleteNodeAttribute(Long nodeId, Long attributeId) {
        NodeAttribute attribute = nodeAttributeRepository.findById(attributeId).orElse(null);
        if (attribute == null || !attribute.getNode().getId().equals(nodeId)) {
            return false;
        }

        nodeAttributeRepository.deleteById(attributeId);
        log.info("删除节点属性: {}", attribute.getName());
        return true;
    }

    // ==================== 关系类型管理相关方法 ====================

    /**
     * 获取所有关系类型
     */
    public List<RelationType> getAllRelationTypes() {
        return relationTypeRepository.findEnabledTypes();
    }

    /**
     * 创建关系类型
     */
    @Transactional
    public RelationType createRelationType(RelationType relationType) {
        relationType.setCreateTime(LocalDateTime.now());
        relationType.setUpdateTime(LocalDateTime.now());
        relationType.setEnabled(true);

        RelationType savedType = relationTypeRepository.save(relationType);
        log.info("创建关系类型: {}", savedType.getName());
        return savedType;
    }

    /**
     * 更新关系类型
     */
    @Transactional
    public RelationType updateRelationType(Long typeId, RelationType typeUpdate) {
        RelationType existingType = relationTypeRepository.findById(typeId).orElse(null);
        if (existingType == null) {
            return null;
        }

        if (StringUtils.hasText(typeUpdate.getName())) {
            existingType.setName(typeUpdate.getName());
        }
        if (StringUtils.hasText(typeUpdate.getDescription())) {
            existingType.setDescription(typeUpdate.getDescription());
        }
        if (StringUtils.hasText(typeUpdate.getColor())) {
            existingType.setColor(typeUpdate.getColor());
        }
        if (StringUtils.hasText(typeUpdate.getDirection())) {
            existingType.setDirection(typeUpdate.getDirection());
        }

        existingType.setUpdateTime(LocalDateTime.now());

        RelationType updatedType = relationTypeRepository.save(existingType);
        log.info("更新关系类型: {}", updatedType.getName());
        return updatedType;
    }

    /**
     * 删除关系类型
     */
    @Transactional
    public boolean deleteRelationType(Long typeId) {
        // 检查是否有关系在使用此类型
        Long usageCount = relationTypeRepository.countUsageByTypeId(typeId);
        if (usageCount > 0) {
            log.warn("关系类型 {} 正在被 {} 个关系使用，无法删除", typeId, usageCount);
            return false;
        }

        relationTypeRepository.deleteById(typeId);
        log.info("删除关系类型: {}", typeId);
        return true;
    }

    // ==================== 图谱数据获取方法 ====================

    /**
     * 获取完整的图谱数据（节点和关系）
     */
    public List<GraphNode> getGraphData(Long graphId) {
        List<GraphNode> nodes = graphNodeRepository.findByGraphId(graphId);
        return nodes;
    }

    /**
     * 全局搜索（节点和关系）
     */
    public Map<String, Object> globalSearch(String keyword, Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 50;
        }

        List<GraphNode> nodes = graphNodeRepository.globalSearchByKeyword(keyword, limit);
        List<GraphRelationship> relationships = graphRelationshipRepository.searchByName(keyword, limit);

        Map<String, Object> searchResult = new HashMap<>();
        searchResult.put("nodes", nodes);
        searchResult.put("relationships", relationships);

        return searchResult;
    }

    // ==================== 本体管理相关方法 ====================

    /**
     * 获取本体树结构
     */
    public List<GraphNode> getEntityTree(Long graphId) {
        // 直接获取根节点（没有父节点的节点）
        List<GraphNode> rootNodes = graphNodeRepository.findByGraphId(graphId);

        return rootNodes;
    }

    /**
     * 创建实体节点
     */
    @Transactional
    public EntityNode createEntityNode(EntityNode entityNode) {
        entityNode.setParent(graphNodeRepository.findById(entityNode.getParent().getId()).orElse(null));
        if (entityNode.getParent() == null) {
            throw new IllegalArgumentException("父节点不能为空");
        }
        EntityNode savedNode = entityNodeRepository.save(entityNode);

        log.info("创建实体节点: {}", savedNode.getName());
        return savedNode;
    }

    /**
     * 更新实体节点
     */
    @Transactional
    public EntityNode updateEntityNode(Long nodeId, EntityNode nodeUpdate) {
        EntityNode existingNode = entityNodeRepository.findById(nodeId).orElse(null);
        if (existingNode == null) {
            return null;
        }

        if (StringUtils.hasText(nodeUpdate.getName())) {
            existingNode.setName(nodeUpdate.getName());
        }
        if (nodeUpdate.getAliases() != null) {
            existingNode.setAliases(nodeUpdate.getAliases());
        }
        if (StringUtils.hasText(nodeUpdate.getDescription())) {
            existingNode.setDescription(nodeUpdate.getDescription());
        }
        if (nodeUpdate.getAttributes() != null) {
            existingNode.setAttributes(nodeUpdate.getAttributes());
        }

        EntityNode updatedNode = entityNodeRepository.save(existingNode);
        log.info("更新实体节点: {}", updatedNode.getName());
        return updatedNode;
    }

    /**
     * 删除实体节点
     */
    @Transactional
    public boolean deleteEntityNode(Long nodeId) {
        EntityNode node = entityNodeRepository.findById(nodeId).orElse(null);
        if (node == null) {
            return false;
        }

        entityNodeRepository.deleteById(nodeId);

        log.info("删除实体节点: {}", node.getName());
        return true;
    }

    // ==================== 样式配置相关方法 ====================

    /**
     * 获取图谱样式配置
     */
    public Map<String, Object> getStyleConfig(Long graphId) {
        Graph graph = graphRepository.findById(graphId).orElse(null);
        if (graph == null) {
            return null;
        }

        Map<String, Object> styleConfig = new HashMap<>();

        // 返回默认样式配置
        styleConfig.put("nodeColor", "#1f77b4");
        styleConfig.put("lineColor", "#999");
        styleConfig.put("fontSize", 14);
        styleConfig.put("layout", "force");
        styleConfig.put("nodeSize", 40);
        styleConfig.put("linkWidth", 2);

        return styleConfig;
    }

    /**
     * 更新图谱样式配置
     */
    @Transactional
    public Map<String, Object> updateStyleConfig(Long graphId, Map<String, Object> styleConfig) {
        Graph graph = graphRepository.findById(graphId).orElse(null);
        if (graph == null) {
            return null;
        }

        // 暂时只记录日志，实际的样式配置可以存储在单独的配置表中
        log.info("更新图谱样式配置: {}, 配置: {}", graph.getName(), styleConfig);
        return styleConfig;
    }

    // ==================== 关系规约相关方法 ====================

    /**
     * 获取相关关系
     * 根据源节点或目标节点获取相关的关系列表
     */
    public List<GraphRelationship> getRelatedRelationships(Long relationshipId) {
        GraphRelationship relationship = graphRelationshipRepository.findById(relationshipId).orElse(null);
        if (relationship == null) {
            return new ArrayList<>();
        }

        Long sourceNodeId = relationship.getSource().getId();
        Long targetNodeId = relationship.getTarget().getId();

        // 查找与此关系相关的其他关系（包含相同的源节点或目标节点）
        List<GraphRelationship> relatedRelationships = graphRelationshipRepository
                .findRelatedRelationships(sourceNodeId, targetNodeId, relationshipId);
        List<GraphRelationship> returnList = new ArrayList<>();
        relatedRelationships.forEach(r -> returnList.add(graphRelationshipRepository.findById(r.getId()).orElse(null)));

        return returnList;
    }

    /**
     * 合并关系规约
     * 将多个相似的关系合并为一个关系
     */
    @Transactional
    public Map<String, Object> mergeRelationships(Long primaryRelationshipId, List<?> relationshipIds) {
        GraphRelationship primaryRelationship = graphRelationshipRepository.findById(primaryRelationshipId).orElse(null);
        if (primaryRelationship == null) {
            throw new IllegalArgumentException("主关系不存在");
        }

        List<GraphRelationship> relationshipsToMerge = new ArrayList<>();
        for (Object relationshipIdObj : relationshipIds) {
            // 安全地转换为Long类型
            Long relationshipId = null;
            if (relationshipIdObj instanceof Integer) {
                relationshipId = ((Integer) relationshipIdObj).longValue();
            } else if (relationshipIdObj instanceof Long) {
                relationshipId = (Long) relationshipIdObj;
            } else if (relationshipIdObj instanceof String) {
                try {
                    relationshipId = Long.valueOf((String) relationshipIdObj);
                } catch (NumberFormatException e) {
                    log.warn("无法转换关系ID: {}", relationshipIdObj);
                    continue;
                }
            } else {
                log.warn("不支持的关系ID类型: {}, 值: {}", relationshipIdObj.getClass(), relationshipIdObj);
                continue;
            }

            GraphRelationship relationship = graphRelationshipRepository.findById(relationshipId).orElse(null);
            if (relationship != null && !relationship.getId().equals(primaryRelationshipId)) {
                relationshipsToMerge.add(relationship);
            }
        }

        if (relationshipsToMerge.isEmpty()) {
            throw new IllegalArgumentException("没有需要合并的关系");
        }

        // 验证关系是否可以合并（相同的源节点和目标节点）
        for (GraphRelationship relationship : relationshipsToMerge) {
            if (!relationship.getSource().getId().equals(primaryRelationship.getSource().getId()) ||
                !relationship.getTarget().getId().equals(primaryRelationship.getTarget().getId())) {
                throw new IllegalArgumentException("只能合并具有相同源节点和目标节点的关系");
            }
        }

        // 合并关系信息
        StringBuilder mergedDescription = new StringBuilder(primaryRelationship.getDescription() != null ?
            primaryRelationship.getDescription() : "");

        for (GraphRelationship relationship : relationshipsToMerge) {
            if (relationship.getDescription() != null && !relationship.getDescription().isEmpty()) {
                if (mergedDescription.length() > 0) {
                    mergedDescription.append("; ");
                }
                mergedDescription.append(relationship.getDescription());
            }
        }

        // 更新主关系的描述
        primaryRelationship.setDescription(mergedDescription.toString());
        graphRelationshipRepository.save(primaryRelationship);

        // 删除被合并的关系
        for (GraphRelationship relationship : relationshipsToMerge) {
            graphRelationshipRepository.deleteById(relationship.getId());
        }

        // 更新图谱统计
        if (primaryRelationship.getGraphId() != null) {
            graphRepository.updateCounts(primaryRelationship.getGraphId());
        }

        Map<String, Object> result = new HashMap<>();
        result.put("mergedRelationship", primaryRelationship);
        result.put("deletedCount", relationshipsToMerge.size());

        log.info("成功合并关系: 主关系ID={}, 删除关系数={}", primaryRelationshipId, relationshipsToMerge.size());
        return result;
    }

    /**
     * 简化关系规约
     * 移除冗余的关系或简化关系结构
     */
    @Transactional
    public Map<String, Object> simplifyRelationships(Long relationshipId, String simplifyRule) {
        GraphRelationship relationship = graphRelationshipRepository.findById(relationshipId).orElse(null);
        if (relationship == null) {
            throw new IllegalArgumentException("关系不存在");
        }

        Map<String, Object> result = new HashMap<>();
        int removedCount = 0;

        switch (simplifyRule) {
            case "remove_duplicate":
                // 移除重复关系
                removedCount = removeDuplicateRelationships(relationship);
                result.put("rule", "移除重复关系");
                break;

            case "remove_transitive":
                // 移除传递关系（如果A->B, B->C, A->C，则移除A->C）
                removedCount = removeTransitiveRelationships(relationship);
                result.put("rule", "移除传递关系");
                break;

            case "merge_bidirectional":
                // 合并双向关系
                removedCount = mergeBidirectionalRelationships(relationship);
                result.put("rule", "合并双向关系");
                break;

            default:
                throw new IllegalArgumentException("不支持的简化规则: " + simplifyRule);
        }

        result.put("removedCount", removedCount);
        result.put("targetRelationship", relationship);

        log.info("关系简化完成: 规则={}, 移除关系数={}", simplifyRule, removedCount);
        return result;
    }

    /**
     * 移除重复关系
     */
    private int removeDuplicateRelationships(GraphRelationship targetRelationship) {
        Long sourceNodeId = targetRelationship.getSource().getId();
        Long targetNodeId = targetRelationship.getTarget().getId();
        Long relationTypeId = targetRelationship.getRelationType().getId();

        // 查找重复的关系
        List<GraphRelationship> duplicateRelationships = graphRelationshipRepository
            .findDuplicateRelationships(sourceNodeId, targetNodeId, relationTypeId, targetRelationship.getId());

        // 删除重复关系
        for (GraphRelationship duplicate : duplicateRelationships) {
            graphRelationshipRepository.deleteById(duplicate.getId());
        }

        return duplicateRelationships.size();
    }

    /**
     * 移除传递关系
     */
    private int removeTransitiveRelationships(GraphRelationship targetRelationship) {
        // 这里实现传递关系的检测和移除逻辑
        // 简化实现：查找是否存在传递路径
        Long sourceNodeId = targetRelationship.getSource().getId();
        Long targetNodeId = targetRelationship.getTarget().getId();
        Long relationTypeId = targetRelationship.getRelationType().getId();

        // 查找中间节点：source -> intermediate -> target
        List<GraphRelationship> transitiveRelationships = graphRelationshipRepository
            .findTransitiveRelationships(sourceNodeId, targetNodeId, relationTypeId, targetRelationship.getId());

        // 如果存在传递路径，删除直接关系（如果不是目标关系）
        int removedCount = 0;
        for (GraphRelationship transitive : transitiveRelationships) {
            if (!transitive.getId().equals(targetRelationship.getId())) {
                graphRelationshipRepository.deleteById(transitive.getId());
                removedCount++;
            }
        }

        return removedCount;
    }

    /**
     * 合并双向关系
     */
    private int mergeBidirectionalRelationships(GraphRelationship targetRelationship) {
        Long sourceNodeId = targetRelationship.getSource().getId();
        Long targetNodeId = targetRelationship.getTarget().getId();

        // 查找反向关系
        List<GraphRelationship> bidirectionalRelationships = graphRelationshipRepository
            .findBidirectionalRelationships(sourceNodeId, targetNodeId, targetRelationship.getId());

        // 合并双向关系为一个无向关系
        if (!bidirectionalRelationships.isEmpty()) {
            // 更新目标关系为双向关系
            targetRelationship.setName(targetRelationship.getName() + " (双向)");
            graphRelationshipRepository.save(targetRelationship);

            // 删除反向关系
            for (GraphRelationship bidirectional : bidirectionalRelationships) {
                graphRelationshipRepository.deleteById(bidirectional.getId());
            }
        }

        return bidirectionalRelationships.size();
    }

    /**
     * 批量关系规约
     * 对指定图谱中的所有关系应用规约规则
     */
    @Transactional
    public Map<String, Object> batchRelationshipContract(Long graphId, String contractRule) {
        List<GraphRelationship> relationships = graphRelationshipRepository.findAllByGraphId(graphId);

        Map<String, Object> result = new HashMap<>();
        int totalProcessed = 0;
        int totalRemoved = 0;

        for (GraphRelationship relationship : relationships) {
            try {
                Map<String, Object> contractResult = simplifyRelationships(relationship.getId(), contractRule);
                totalProcessed++;
                totalRemoved += (Integer) contractResult.get("removedCount");
            } catch (Exception e) {
                log.warn("关系规约失败: relationshipId={}, error={}", relationship.getId(), e.getMessage());
            }
        }

        // 更新图谱统计
        graphRepository.updateCounts(graphId);

        result.put("totalProcessed", totalProcessed);
        result.put("totalRemoved", totalRemoved);
        result.put("contractRule", contractRule);

        log.info("批量关系规约完成: graphId={}, rule={}, processed={}, removed={}",
            graphId, contractRule, totalProcessed, totalRemoved);

        return result;
    }
}
