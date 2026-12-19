# Backend selected source

这里保留后端最能体现设计思路的源码切片，目录结构保持 Java 项目的常见分层方式：

| 层 | 代表文件 | 关注点 |
| --- | --- | --- |
| Model | `model/entity/Graph*.java` | 图谱、节点和关系的领域建模 |
| Repository | `repository/Graph*Repository.java` | Cypher 查询和持久化边界 |
| Service | `service/EntityGraphService.java` | 图数据写入、查询和关系维护 |
| Service | `service/SearchService.java` | 条件检索与结果组织 |
| Service | `service/*DetectRuleService.java` | 规则校验、冲突识别和结果汇总 |
| Controller | `controller/*.java` | API 边界和请求响应组织 |

源码来自完整项目的精选部分，保留了关键结构和方法，删除了部署环境、内部系统适配和与真实业务数据绑定的代码。因此这里适合阅读架构与实现思路，不作为独立构建工程使用。

## 重点阅读路径

1. 从 `Graph`、`GraphNode` 和 `GraphRelationship` 了解图谱模型。
2. 查看 `GraphRepository` 和 `GraphNodeRepository` 中的 Cypher 查询。
3. 阅读 `EntityGraphService` 中的服务编排和关系维护逻辑。
4. 阅读 `SearchService` 了解查询条件到结果的转换。
5. 阅读规则检测服务，关注规则执行与结果聚合的分离。
