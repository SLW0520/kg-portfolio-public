# Frontend selected source

这里保留前端的接口、路由和状态组织方式，用来说明前后端边界和页面模块化思路。状态模块的基础结构来自 Geeker-Admin 模板，公开仓库保留其许可证说明：

- `src/api/index.ts`：统一请求入口和错误处理边界
- `src/api/config/servicePort.ts`：接口模块与请求路径的集中管理
- `src/routers/index.ts`：路由模式、权限和页面入口组织
- `src/stores/modules/auth.ts`：权限状态与菜单状态管理
- `src/stores/modules/user.ts`：用户会话状态管理

真实页面、生产接口地址和业务数据没有放入公开版。页面展示可以使用 `docs/assets` 中的架构图说明，不依赖内部服务。
