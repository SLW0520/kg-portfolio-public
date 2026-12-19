# Architecture notes

## 1. 分层关系

前端只负责页面交互、筛选条件和结果呈现；后端负责领域规则、图查询和数据一致性；Neo4j 负责图结构的存储和路径查询。

```text
Vue pages
   ↓
API modules / state modules
   ↓
REST controllers
   ↓
Domain services
   ↓
Repositories + Cypher
   ↓
Neo4j graph
```

## 2. 图谱模型

核心模型由四类对象组成：

- `Graph`：一个可管理的图谱边界
- `GraphNode`：带有类型和属性的实体节点
- `GraphRelationship`：连接两个节点的有向关系
- `RelationType`：关系的语义定义

节点属性单独建模，便于支持动态字段和图谱管理页面。关系和节点的创建、更新、删除都通过服务层完成，避免 Controller 直接操作持久化细节。

## 3. 查询与规则检测

查询服务接收结构化条件，负责将筛选、排序和分页参数转换为图查询或组合查询结果。规则检测服务把“规则定义”“字段读取”“冲突判断”“结果汇总”分开，后续可以替换规则来源而不改变接口层。

## 4. 设计取舍

- 将 Cypher 查询放在 Repository 层，减少业务服务中的数据库细节。
- 将图谱管理和规则检测拆成独立服务，便于分别演进。
- 通过 DTO / VO 隔离接口输入与持久化对象，降低字段耦合。
- 对外公开结构和通用方法，隐藏生产系统连接方式和真实业务样本。

## 5. 阅读建议

本仓库不包含业务截图或外部项目文档，只根据精选源码总结架构关系。建议按“模型 → Repository → Service → Controller → 前端 API”顺序阅读。
