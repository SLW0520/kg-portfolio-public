# Knowledge Graph & Intelligent Analysis Platform

一个面向知识图谱管理、关系检索和规则检测的个人练习与复现项目。

这个仓库用于说明系统架构、数据建模和关键实现思路。内容以通用源码、文字说明和人工构造的示例为主，不包含生产配置、真实业务数据、内部接口或部署凭据。仓库中的代码片段以阅读和设计交流为目标，未承诺可以直接独立运行。

## 主要内容

- 使用 Neo4j 表达图谱、节点、关系和关系类型
- 通过 Repository 封装图查询和常用的图数据操作
- 将图谱管理、检索、规则检测拆分为独立服务
- 通过 REST Controller 暴露结构清晰的接口
- 前端按 API、路由和状态模块组织业务页面
- 用规则服务统一处理字段校验、冲突判断和结果汇总

## 仓库结构

```text
.
├── backend/        # 精选的 Java / Spring 关键源码
├── frontend/       # 精选的前端接口、路由和状态组织代码
├── docs/           # 架构说明和贡献边界
└── examples/       # 人工构造的图谱与查询示例
```

## 架构概览

```mermaid
flowchart LR
    UI[Web UI\nVue + TypeScript] --> API[REST API]
    API --> S1[Graph Service]
    API --> S2[Search Service]
    API --> S3[Rule Detection Service]
    S1 --> N[(Neo4j)]
    S2 --> N
    S3 --> D[Domain Records]
```

详细说明见 [架构设计](docs/architecture.md)。

## 个人贡献边界

公开仓库只收录作者实际参与、能够解释设计取舍的通用模块。业务系统名称、真实数据和生产适配逻辑不在仓库中。个人参与范围和表述方式见 [贡献说明](docs/contribution.md)。

## 目录说明

- [后端精选源码](backend/README.md)
- [前端精选源码](frontend/README.md)
- [架构说明](docs/architecture.md)
- [第三方来源说明](THIRD_PARTY_NOTICES.md)

## 许可证

本仓库不对整套精选源码声明统一开源许可证。前端模板和其他第三方组件遵循各自的许可证，相关版权说明见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。
