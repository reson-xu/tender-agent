# 知识库服务设计文档

## 1. 设计目标

- 本文档只描述 MVP 阶段的 `knowledge-base-service`。
- 不使用 DDD，不拆 `application / domain / infrastructure`。
- 采用简单分层：`controller -> service -> repository / client`。
- 目标是先把“知识库管理 + 文件入库 + 检索”做通，不提前引入复杂抽象。

## 2. 设计结论

### 2.1 服务职责

`knowledge-base-service` 负责三件事：

- 管理知识库和知识文件元数据
- 处理文件入库、切分、向量化、索引状态
- 对外提供知识检索能力，返回引用片段和来源信息

不负责：

- 项目主数据管理
- 标书生成
- 统一认证中心
- 通用框架能力实现

### 2.2 架构选择

- 框架：Spring Boot 3.x
- 架构：普通分层架构，不上 DDD
- 存储：PostgreSQL + RustFS + Milvus
- 基础能力复用：`tender-framework-core`、`tender-framework-web`

### 2.3 分层说明

| 层 | 职责 |
| --- | --- |
| `controller` | 接口入参、参数校验、调用 service、返回 `Response<T>` |
| `service` | 编排业务流程，如创建知识库、完成上传、触发入库、执行检索 |
| `repository` | 数据库读写 |
| `client` | 调用 Milvus、对象存储、Embedding 能力 |
| `job` | 异步入库、重试、清理任务 |
| `model` | `entity`、`dto`、`query`、`request`、`response` 等简单数据对象 |

## 3. 项目结构

建议目录如下：

```text
knowledge-base-service/
├── pom.xml
└── src/main/java/com/tender/agent/knowledgebase/
    ├── KnowledgeBaseServiceApplication.java
    ├── controller/
    ├── service/
    ├── repository/
    ├── client/
    ├── job/
    ├── model/
    │   ├── entity/
    │   ├── dto/
    │   ├── request/
    │   ├── response/
    │   └── query/
    ├── mapper/
    ├── config/
    ├── constant/
    └── enums/
```

说明：

- 不再引入 `domain`、`aggregate`、`repository interface` 这类额外概念
- `service` 直接依赖 `repository` 和 `client`
- 表结构和 Java 对象尽量一一对应，减少转换层

## 4. 核心功能

### 4.1 知识库管理

- 创建知识库
- 查询知识库列表
- 修改知识库名称、描述、状态
- 删除知识库

### 4.2 知识文件管理

- 申请上传凭证
- 记录文件元数据
- 标记上传完成
- 查看文件列表
- 触发重新入库

### 4.3 入库流程

1. 用户上传文件到 RustFS
2. 服务记录文件元数据，状态设为 `PENDING`
3. 后台任务读取文件内容并解析文本
4. 按规则切分文本
5. 调用 embedding 能力生成向量
6. 写入 Milvus
7. 更新文件状态为 `SUCCESS` 或 `FAILED`

### 4.4 检索流程

1. 接收查询文本和过滤条件
2. 调用 embedding 生成查询向量
3. 在 Milvus 中召回候选片段
4. 按知识库、文件、标签做过滤
5. 返回片段内容、来源文件、页码、分数

## 5. 数据对象

建议先控制在 4 张核心表：

### 5.1 `knowledge_base`

- `id`
- `name`
- `description`
- `status`
- `created_at`
- `updated_at`

### 5.2 `knowledge_file`

- `id`
- `knowledge_base_id`
- `file_name`
- `content_type`
- `file_size`
- `storage_bucket`
- `storage_key`
- `index_status`
- `error_message`
- `created_at`
- `updated_at`

### 5.3 `knowledge_chunk`

- `id`
- `knowledge_file_id`
- `chunk_no`
- `content`
- `page_no`
- `token_count`

说明：

- 片段正文建议保留在 PostgreSQL，方便问题排查和结果展示
- 向量本身放 Milvus，不放数据库

### 5.4 `knowledge_index_task`

- `id`
- `knowledge_file_id`
- `task_status`
- `retry_count`
- `error_message`
- `started_at`
- `finished_at`

## 6. 接口范围

一期先保留这些接口：

- `POST /api/knowledge-bases`
- `GET /api/knowledge-bases`
- `POST /api/knowledge-bases/{id}/files/upload-ticket`
- `POST /api/knowledge-files/{id}/complete-upload`
- `POST /api/knowledge-files/{id}/index`
- `GET /api/knowledge-bases/{id}/files`
- `POST /api/knowledge/retrieval/search`

统一要求：

- 返回 `Response<T>`
- 分页返回 `Response<PageResult<T>>`
- 参数错误走统一异常处理，不在 controller 手写失败响应

## 7. 与 Framework 的关系

`knowledge-base-service` 只依赖以下基础模块：

- `tender-framework-core`
  - `Response`
  - `PageResult`
  - `ErrorCode`
  - 通用异常
- `tender-framework-web`
  - 全局异常处理
  - `RequestIdFilter`
  - `ApiLogAspect`

约束：

- 业务错误码在知识库服务内部定义，不放到 framework
- 业务服务只写业务逻辑，不重复写通用响应和日志逻辑

## 8. 实现建议

- 先做同步接口 + 异步入库任务的最小闭环
- 先保证文件状态流转清晰，再逐步补检索精度
- 先用简单分层把代码跑起来，后续确实复杂了再考虑重构

当前推荐顺序：

1. 建表和基础实体
2. 知识库管理接口
3. 文件上传元数据接口
4. 文件入库任务
5. 检索接口

## 9. 最终原则

- 先简单可用，不先追求“设计感”
- 先统一基础框架，再写业务服务
- 先跑通主流程，再补复杂抽象
