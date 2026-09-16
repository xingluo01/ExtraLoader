# 更新日志

## [2.0.1]

### 修复

- **不再掩盖其它模组的加载错误**：当其它模组在加载阶段失败时，NeoForge 会中止加载流程且不触发 `ModConfigEvent.Loading`。
  此前本模组会在该状态下直接读取配置，抛出
  `IllegalStateException: Cannot get config value before config is loaded`，使崩溃报告显示为初始化崩溃，
  真实原因（mixin 注入失败、依赖版本冲突、注册表初始化失败等）被掩盖。
  现在配置未加载时回退默认值（`enableSystemGlobalPacks` = `true`、禁用资源包列表为空），写操作跳过并记录 debug 日志。
- `Options` 的资源包注入在配置未加载时提前返回、不再读取禁用列表（默认文件夹下的包仍按既有规则注入）；
  该包装始终原样返回原版 `List#equals` 的结果。
- 开发期修正：zip 资源包供应器的 `FilePackResources` 构造参数写法有误（第三个参数是 zip 内部资源前缀，应为空串）。
  该问题存在于尚未发布的开发代码中，不影响 2.0.0 已发布版本。

### 兼容性

- 无存档或配置迁移，`config/extraloader-*.toml` 原样沿用。
- 上述配置容错改动只影响“配置未加载”的异常路径，正常启动路径的行为与 2.0.0 一致。
- 替换升级时请先移除旧的 `extraloader-2.0.0.jar`：两个 jar 的 `modId` 相同，并存会导致 FML 以 `Duplicate mod` 拒绝启动。
