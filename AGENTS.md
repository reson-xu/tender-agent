# AGENTS

## 基本要求

- 技术栈以 `Spring Boot 3 + Java 21` 为准。
- Spring 可注入类优先使用 `@Component`、`@Service`、`@Repository`，依赖注入统一使用 `@RequiredArgsConstructor`。
- 允许并鼓励使用 `Lombok` 简化样板代码，尤其是 `DO`、简单门面类和构造注入类。
- `model/dataobject` 只放持久化对象，`model/dto` 只放接口和服务传输对象，不再额外拆 `request/response/query`。
- `core` 只放解析、分片、入库这类内部处理能力，不承载 Spring MVC 业务编排。

## 注释与排版

- 新增或修改的 public 类、public 方法保留简洁 Javadoc。
- `DO` 字段使用字段级 Javadoc，风格示例：

```java
/**
 * 扩展元数据（用于传递策略特定参数）
 */
private String metadata;
```

- 代码中需要适当打空行分隔不同逻辑块，例如：
  - 参数检查
  - 主流程编排
  - 异常处理
  - 对象映射

## 当前仓库约束

- `knowledge-base-service` 当前优先实现最小可运行闭环。
- 在真实 `PostgreSQL / RustFS / Milvus` 接入前，可以使用内存实现占位，但包结构和职责边界要保持稳定。
- 变更后默认运行最小有效验证，当前优先使用：

```bash
mvn -pl knowledge-base-service -am test
```
