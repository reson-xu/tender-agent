# 1. Requirement Analysis

- Business objective
  - 面向投标专员、售前工程师、解决方案经理和审核人员，构建“项目驱动型智能写标工作台”，优先打通“创建项目 -> 上传/粘贴招标内容 -> 智能解析 -> 引用知识库 -> 生成标书初稿 -> 章节优化 -> 导出”的最小闭环。
- Core user roles
  - 项目管理员：创建项目、管理成员、配置知识库与项目权限。
  - 编写人员：上传招标文件、校正解析结果、触发生成与重写、编辑章节、导出文档。
  - 审核人员：查看解析证据、复核风险项、确认章节内容与导出版本。
- Key business workflows
  - 创建项目并录入招标文件：支持上传 PDF/DOC/DOCX，也支持手动粘贴文本。
  - 文档解析：抽取项目概况、资格要求、技术参数、评分办法、废标条款、时间节点。
  - 知识库入库：上传产品资料、历史标书、资质文件，切分后向量化并建立检索索引。
  - 智能写标：用户选择文档类型、模型、内容风格、模板、知识库范围，生成初稿。
  - 人机协同编辑：章节重写、扩写、压缩、润色、版本比对。
  - 导出交付：应用版式模板并导出 Word/PDF。
- Functional requirements
  - 项目管理：创建、编辑、归档、搜索、查看项目详情。
  - 文件管理：上传、文本替代录入、文件分类、状态追踪、来源记录、失败提示。
  - 智能读标：解析 PDF/Word/文本，抽取关键字段，支持人工校正与来源追溯。
  - 知识库：创建知识库、上传资料、分片索引、按知识库/文件/标签控制引用范围。
  - 智能写标：技术方案、商务应答、售后服务方案、工程描述、工程附表。
  - 版本管理：章节级编辑、重写、历史版本与差异对比。
  - 导出：Word 优先，PDF 为增强能力。
- Non-functional requirements
  - 上传后异步解析，避免前台阻塞。
  - 生成过程支持任务状态可见。
  - 项目级数据隔离、用户权限可控、关键操作可审计。
  - 可逐步扩展为多 Agent 和更细微服务。
- Risks and unclear points
  - 当前需求未给出前端原型的精确字段清单，项目、知识库和文档导出的字段会存在一次补充梳理。
  - OCR、扫描件质量、复杂表格解析属于准确率高风险点，不建议在 MVP 中承诺高精度。
  - 导出 PDF 的“版式一致性”高度依赖 Word 模板和渲染链路，V1 应先保障 Word。
  - 权限模型尚未明确是单组织、单部门还是多组织共享，影响 RBAC 设计细度。
  - 大模型接入策略未明确，MVP 应采用可插拔 Provider，而不是写死某家模型。
- Assumptions
  - MVP 面向单组织内部使用，不做复杂多租户计费和跨组织隔离。
  - 以 Web 端为主，不建设移动端。
  - 文档导出以 Word 为主，PDF 由 Word 转换链路提供。
  - OCR、复杂规则审核、多人协同批注作为一期增强，不阻塞核心闭环上线。

# 2. Recommended Technology Stack

| Layer | Recommended technology | Why it fits | Alternative options | Trade-offs |
| --- | --- | --- | --- | --- |
| Frontend | Vue 3 + TypeScript + Vite + Element Plus | 国内企业后台场景成熟，开发效率高，适合项目工作台、表单、双栏知识库页面 | React + Ant Design | React 生态灵活但 MVP 交付速度通常略慢；Vue 更适合快速落原型到生产 |
| Backend | Java 21 + Spring Boot 3.x | 适合企业级表单/流程/集成场景，团队维护成本低，生态稳定 | Go + Gin / Node.js + NestJS | Go 更轻，但复杂业务编排与审计模型开发效率未必更优；NestJS 交付快但企业 Java 团队接手成本更高 |
| Service split | 3 个轻量微服务：`tender-project-service` + `knowledge-base-service` + `bid-document-service`，配合共享基础模块 `infra-ai / infra-storage / infra-security` | 业务域边界清晰，同时避免把通用能力过早服务化 | 模块化单体 / 4+ 个微服务 | 单体最省，但后续边界易混杂；4 个以上服务对 MVP 来说运维成本偏高 |
| Relational DB | PostgreSQL 16 | 结构化数据、JSON 字段、全文能力、成本与稳定性平衡好 | MySQL 8 | MySQL 通用性高，但 PostgreSQL 在 JSON、全文和复杂查询上更适合这类知识型系统 |
| Cache / async state | Redis 7 | 做缓存、分布式锁、任务状态、短队列足够轻量 | RabbitMQ / Kafka | MVP 不建议引入 Kafka；RabbitMQ 也偏重，Redis Streams 足够支撑初期任务流 |
| Message queue | V1 不单独引入 MQ，必要时使用 Redis Streams | 避免基础设施膨胀 | RabbitMQ | 当解析/生成任务规模上升时再拆分；V1 优先简单可运维 |
| Vector DB | Milvus | 面向语义检索成熟，适合知识库分片向量检索 | pgvector / Elasticsearch kNN | pgvector 更省，但后续规模化检索和向量能力扩展不如 Milvus 稳定 |
| Object storage / file storage | RustFS | 兼容 S3 协议，适合项目文件、知识文件、导出文件统一存储 | MinIO / OSS / COS | MinIO 更常见，但用户已指定 RustFS，且可通过 S3 SDK 平滑接入 |
| Search | V1 不单独引入全文搜索引擎，依赖 PostgreSQL 条件查询 + Milvus 语义检索 | 够用且更轻 | OpenSearch / Elasticsearch | 全文搜索引擎运维和索引链路较重，不符合 MVP 轻量目标 |
| Authentication / authorization | Spring Security + JWT + RBAC，认证能力先做成 `infra-security` 模块 | 实现快，足够支撑内部系统，避免过早拆 `auth-service` | Keycloak / 企业 SSO / 独立 auth-service | 独立认证服务更完整，但一期接入、运维和权限模型设计成本偏高 |
| Document parsing | Apache Tika + PDFBox + POI | Java 生态成熟，覆盖 PDF/Word/Docx | LibreOffice headless / Python parser | Python 解析效果有时更强，但跨语言运维复杂度更高 |
| LLM / embedding adapter | `infra-ai` 共享模块，采用 Provider 抽象层，默认接 OpenAI 兼容接口或企业私有模型网关 | 保持模型可替换，避免绑定单一厂商，同时不增加独立部署单元 | 写死单一模型 SDK / 独立 ai-gateway-service | 写死接入会让后续国产模型切换成本很高；单独服务化对 MVP 偏重 |
| Shared frameworks | `tender-framework` + `infra-ai` + `infra-storage` + `infra-security` | 统一封装通用能力，避免工具类散落在业务服务内 | 各服务自行封装 | 短期看更快，但长期会导致重复代码和边界失控 |
| Deployment / infra | Docker Compose for MVP, Nginx as ingress，必要时再升级 Spring Cloud Gateway | 适合小团队快速上线和验收 | Kubernetes / 独立 gateway-service | K8s 太重；独立网关服务在 MVP 阶段收益有限 |
| Monitoring / logging | Micrometer + Prometheus + Grafana + Loki | 成本低、可观测性足够 | ELK / SkyWalking | ELK 更完整但更重；SkyWalking 适合更大规模微服务体系 |

## Selection summary

- MVP 最优解不是“更多服务”，而是“更清晰的领域服务边界”。
- 文件统一落 RustFS，结构化业务数据落 PostgreSQL，语义检索落 Milvus，避免一份数据到处散落。
- Redis 只做缓存、锁和任务轻队列，不把它变成主存储。
- 不在一期引入复杂 MQ、服务注册中心和全文搜索引擎。
- `gateway`、`auth`、`ai adapter` 这类能力优先模块化，不强制服务化。

## Service naming convention

- 服务名统一采用 `domain-capability-service` 风格，使用 kebab-case。
- 领域名优先贴近业务对象，而不是技术动作。
- 对外部署、代码仓模块名、Docker 服务名、配置中心服务名保持一致。
- 本期推荐命名：
  - `tender-project-service`
  - `knowledge-base-service`
  - `bid-document-service`
- 共享基础模块推荐命名：
  - `tender-framework`
  - `infra-ai`
  - `infra-storage`
  - `infra-security`

# 3. Basic Architecture Design

## Overall architecture overview

采用“前端 + 三个轻量业务服务 + 共享基础模块 + 四类基础设施”的方案：

1. `tender-project-service`
   - 负责项目、项目文件元数据、解析结果、任务状态、项目级审计。
2. `knowledge-base-service`
   - 负责知识库、知识文件、文档切分、向量化、Milvus 检索。
3. `bid-document-service`
   - 负责投标文档生成、章节重写、版本管理、导出编排。
4. `infra-ai`
   - 作为共享框架封装大模型、Embedding、Rerank、Prompt 模板、超时重试和 Token 统计。
7. `PostgreSQL`
   - 存业务主数据和审计数据。
8. `RustFS`
   - 存原始招标文件、知识文件、导出文件、解析中间产物。
9. `Milvus`
   - 存知识分片向量与检索索引。
10. `Redis`
   - 存任务状态缓存、幂等锁、短生命周期队列。

## Main modules / services

### tender-project-service

- 项目模块
  - 创建项目、维护项目基础信息、列表查询、项目状态管理。
- 文件模块
  - 生成 RustFS 上传凭证、记录文件元数据、标记上传完成、文件分类与版本替换。
- 解析结果模块
  - 保存招标信息抽取结果、来源定位、人工确认状态。
- 任务与审计模块
  - 管理解析/索引/生成/导出任务状态与操作日志。

### knowledge-base-service

- 知识库模块
  - 创建知识库、管理知识文件、标签、入库状态和引用范围。
- 分片与索引模块
  - 文档切分、调用 embedding provider、写入 Milvus。
- 检索增强模块
  - 根据项目上下文和文档类型检索知识片段，返回引用证据。

### bid-document-service

- 文档生成模块
  - 保存生成参数、草稿版本、章节内容、引用来源和导出记录。
- 章节编排模块
  - 按文档类型生成章节结构，支持重写、扩写、压缩、润色。
- 导出模块
  - 应用版式模板，生成 Word/PDF 并写入 RustFS。
- 基础审核模块
  - 检查章节覆盖、空白项、关键条款遗漏，生成风险列表。

### Shared infrastructure modules

#### infra-ai

- Chat 能力
  - 封装文档生成、章节重写、摘要、结构化抽取等模型调用。
- Embedding 能力
  - 封装向量化接口、批量 embedding 和请求限流。
- Rerank 能力
  - 封装检索结果重排和相关度评分。
- Prompt 模板能力
  - 管理解析、生成、重写、审核等模板。
- 调用治理能力
  - 提供超时、重试、熔断、Token 统计和调用日志。

#### infra-storage

- Object Storage Client
  - 统一封装 RustFS 的上传、下载、预签名、对象删除、元数据读取。
- File Validation
  - 统一封装文件类型、大小、扩展名和命名规则校验。

#### infra-security

- Security Starter
  - 统一封装 JWT 解析、鉴权过滤器、RBAC 校验和服务间签名。
- Auth Context
  - 统一封装用户上下文、组织上下文、审计上下文透传。

#### tender-framework

- 一期先承载统一 `Response`、分页模型、错误码契约、异常体系。
- 二期再补充 RequestId、`ApiLogAspect`、Web 自动配置等横切能力。
- 只保留跨域真正通用的基础类，不承载业务逻辑。

## Responsibilities of each module

| Module | Responsibility | Owns data |
| --- | --- | --- |
| 项目模块 | 项目主数据、状态、成员范围 | PostgreSQL |
| 文件模块 | 文件元数据、上传状态、对象 Key | PostgreSQL + RustFS |
| 解析模块 | 抽取结构化字段、来源页码、置信度 | PostgreSQL |
| 知识库模块 | 知识库、文件标签、入库状态 | PostgreSQL |
| 索引模块 | 文本分片、向量与检索 | Milvus |
| 生成模块 | 草稿、版本、参数、引用 | PostgreSQL |
| 导出模块 | 导出产物和导出记录 | RustFS + PostgreSQL |
| AI 基础模块 | 模型调用、Prompt 模板、Token 统计、重试和限流 | 无业务主数据，仅依赖外部模型与缓存 |
| 存储基础模块 | RustFS 访问、预签名 URL、对象元数据处理 | RustFS |
| 安全基础模块 | JWT、RBAC、鉴权上下文透传 | 无业务主数据 |
| 任务模块 | 任务状态、失败原因、重试记录 | PostgreSQL + Redis |

## Orchestration principles

- 不单独引入一个“大而全”的 `orchestrator-service`。
- 每条业务主流程由拥有核心聚合的领域服务主导编排。
- 查询型调用优先同步，耗时任务优先异步。
- 一个状态只归一个服务负责，避免多服务共同修改同一业务状态。

### 1. 创建项目与上传文件

1. 前端调用 `tender-project-service` 创建项目。
2. 前端向 `tender-project-service` 申请上传凭证。
3. `tender-project-service` 通过 `infra-storage` 生成 RustFS 预签名上传地址。
4. 前端直传 RustFS。
5. 上传完成后回调 `tender-project-service` 标记文件完成，并创建解析任务。

### 2. 文档解析

1. `tender-project-service` 创建解析任务。
2. `tender-project-service` 或其内置异步 worker 拉取 RustFS 文件或直接接收文本。
3. 解析器抽取结构化字段和片段定位。
4. 结果写回 `tender-project-service`。
5. 用户在项目工作台确认和修正解析结果。

### 3. 知识库入库

1. 用户创建知识库并上传资料。
2. `knowledge-base-service` 记录知识文件元数据。
3. `knowledge-base-service` 通过 `infra-ai` 获取 embedding，并写入 Milvus。
4. `knowledge-base-service` 更新知识文件入库状态。

### 4. 智能写标

1. 用户在项目中选择文档类型、模型、风格、封面模板、版式模板、知识库范围。
2. `bid-document-service` 读取 `tender-project-service` 的解析结果与历史版本参数。
3. `bid-document-service` 调用 `knowledge-base-service` 从 Milvus 检索相关知识片段。
4. `bid-document-service` 通过 `infra-ai` 生成章节草稿、引用片段和基础风险提示。
5. `bid-document-service` 保存文档与版本。

### 5. 导出

1. 用户选择导出版本和版式模板。
2. `bid-document-service` 组装文档内容和模板参数。
3. `bid-document-service` 通过 `infra-storage` 上传导出文件到 RustFS。
4. 记录导出版本、时间和操作人。

## External dependencies

- RustFS：S3 兼容对象存储，用于上传、下载和导出文件。
- Milvus：语义检索向量存储。
- LLM Provider：OpenAI 兼容接口或企业内部模型网关。
- 可选 OCR Provider：扫描件解析增强。

## Scalability considerations

- `knowledge-base-service` 和 `bid-document-service` 可按负载独立横向扩容。
- Milvus 与 RustFS 作为独立组件，便于后续增加知识规模。
- 若后续模型调用量和跨系统复用明显上升，再将 `infra-ai` 服务化为独立模型网关。
- 若后续规模明显上升，可继续拆出 `document-parse-service`、`retrieval-service`、`review-rule-service`。

## Security considerations

- 项目数据以 `project_id` 做主隔离键，所有接口按项目权限校验。
- RustFS 桶访问不开放公网写权限，采用短时预签名 URL。
- LLM 密钥与外部模型配置由配置中心或环境变量管理，不落库明文。
- 所有关键动作记录 `operator`、`timestamp`、`request snapshot`。

## Reliability considerations

- 解析、索引、生成任务统一状态机：`PENDING / RUNNING / COMPLETED / FAILED / RETRYING`。
- 所有任务支持有限次重试。
- 文件元数据与任务状态落库，避免进程重启导致任务丢失。
- 导出文件写入 RustFS 成功后再更新业务状态，保证结果可追溯。

## Suggested deployment architecture

```text
[Web Frontend]
      |
    Nginx
      |
      |
  +--------------------+--------------------+----------------------+
  |                    |                    |
[tender-project-service]   [knowledge-base-service]   [bid-document-service]
  |                    |                    |
  |                    +------HTTP----------+
  |                           |
  +-----------HTTP------------+
  |                    |                    |
  +--> [PostgreSQL]    +--> [Milvus]        +--> [PostgreSQL]
  +--> [RustFS]        +--> [RustFS]        +--> [RustFS]

Embedded shared modules:
- infra-ai -> [LLM Provider] / [Embedding Provider]
- infra-storage -> [RustFS]
- infra-security -> JWT / RBAC / service token
Shared runtime support:
- [Redis]
```

## Service interaction description

- 前端优先通过 Nginx 路由访问三个业务服务；如后续需要统一限流、聚合和灰度，再升级为独立 `gateway-service`。
- `tender-project-service` 负责项目域主控面。
- `knowledge-base-service` 负责知识域和向量检索能力。
- `bid-document-service` 负责文档产出域。
- `infra-ai` 是内嵌共享能力，不是独立部署服务。
- `auth-service` 在 MVP 阶段不独立部署，由 `infra-security` + JWT + RBAC 实现统一安全能力。
- 文件大对象不经业务服务转发，前端通过预签名直传 RustFS，降低流量与内存压力。

## Platform capability recommendations

- `gateway-service`
  - MVP 阶段不单独建设，先由 Nginx 承担静态资源分发、反向代理、基础跨域和简单路由。
  - 当出现统一限流、统一鉴权增强、接口聚合、灰度发布、API 生命周期治理等需求时，再升级为独立网关层。
- `auth-service`
  - MVP 阶段不单独建设，先以 `infra-security` + JWT + RBAC 满足登录态解析、权限校验和服务间鉴权。
  - 当多个系统开始共用账号、组织、角色、菜单和 SSO 时，再演进为独立 `iam-service` 或接入企业现有认证中心。

## Shared framework and tool encapsulation

### Framework boundary

- 业务服务只编排业务，不直接持有底层模型 SDK、S3 SDK 或安全过滤器的细节。
- 通用能力必须下沉到共享模块，而不是散落在各服务的 `util` 包中。
- 共享模块暴露 `Facade / Client / Template / Support` 四类稳定接口。

### `tender-framework` phase-one boundary

- 模块结构先拆为 `tender-framework-core` 与 `tender-framework-web` 两个子模块。
- `tender-framework-core` 负责 `Response`、`PageResult`、`ErrorCode`、通用异常等最小公共契约。
- `tender-framework-web` 负责后续补充全局异常处理、RequestId 过滤器和 `ApiLogAspect`。
- 业务服务显式返回 `Response<T>`，不在一期引入自动响应包装。

### Recommended `infra-ai` package structure

```text
infra-ai
├── config
├── facade
├── provider
│   ├── openai
│   ├── qwen
│   └── mock
├── chat
├── embedding
├── rerank
├── token
├── model
├── support
└── enums
```

### Tool / helper encapsulation principles

- 不建议保留大而杂的 `util` 包；若存在，也只允许放纯无状态、无领域语义的基础函数。
- RustFS 封装为 `ObjectStorageClient`、`UploadTicketService`、`FileValidator`，不让业务服务直接拼 S3 参数。
- Milvus 封装为 `VectorStoreClient`、`EmbeddingIndexer`、`KnowledgeRetrievalClient`，不让业务服务直接接触 collection 细节。
- 大模型封装为 `ChatFacade`、`EmbeddingFacade`、`RerankFacade`，不让业务服务直接耦合具体 Provider SDK。
- Prompt 封装为 `PromptTemplateRegistry`、`PromptBuilder`，避免字符串模板散落在业务代码里。
- 安全上下文封装为 `AuthContext`、`CurrentUserProvider`、`PermissionEvaluator`，避免各处重复解析 JWT。
- 导出封装为 `DocumentRenderClient`、`TemplateResolver`、`ExportAssembler`，避免 `bid-document-service` 直接处理底层文档引擎细节。

# 4. Database Design

## Entity relationship summary

- 一个 `project` 拥有多个 `project_file`、`parse_result`、`tender_document`、`task_record`。
- 一个 `knowledge_base` 拥有多个 `knowledge_file`。
- 一个 `tender_document` 拥有多个 `document_version`。
- `parse_result` 关联 `project_file`，用于证据追溯。

## Audit fields recommendation

所有核心表统一增加：

- `created_at`
- `updated_at`
- `created_by`
- `updated_by`

## Tables

### 4.1 `project`

用途：投标项目主表。

| field name | type | nullable | default | description |
| --- | --- | --- | --- | --- |
| id | uuid | no |  | 项目 ID |
| name | varchar(200) | no |  | 项目名称 |
| project_type | varchar(32) | no |  | `ENGINEERING / GOODS / SERVICE` |
| bid_no | varchar(100) | yes | null | 招标编号 |
| purchaser | varchar(200) | yes | null | 采购单位 |
| agency | varchar(200) | yes | null | 代理机构 |
| deadline_at | timestamptz | yes | null | 投标截止时间 |
| status | varchar(32) | no | `DRAFT` | 项目状态 |
| source_mode | varchar(32) | no | `FILE` | 创建时主要输入方式 |
| description | text | yes | null | 备注 |
| created_at | timestamptz | no | now() | 创建时间 |
| updated_at | timestamptz | no | now() | 更新时间 |
| created_by | varchar(64) | no |  | 创建人 |
| updated_by | varchar(64) | no |  | 更新人 |

- Primary key
  - `id`
- Unique constraints
  - 无
- Index recommendations
  - `idx_project_name`
  - `idx_project_status`
  - `idx_project_deadline_at`
- Relationships
  - 1:N -> `project_file`
  - 1:N -> `parse_result`
  - 1:N -> `tender_document`
  - 1:N -> `task_record`

### 4.2 `project_file`

用途：项目文件与文本输入源。

| field name | type | nullable | default | description |
| --- | --- | --- | --- | --- |
| id | uuid | no |  | 文件 ID |
| project_id | uuid | no |  | 所属项目 |
| file_type | varchar(32) | no |  | `BID / CLARIFICATION / LIST / ATTACHMENT / EXPORT` |
| source_type | varchar(16) | no |  | `FILE / TEXT` |
| file_name | varchar(255) | no |  | 文件名 |
| content_type | varchar(100) | yes | null | MIME 类型 |
| file_size | bigint | yes | null | 文件大小 |
| rustfs_bucket | varchar(100) | yes | null | RustFS 桶名 |
| rustfs_object_key | varchar(500) | yes | null | 对象 Key |
| text_content | text | yes | null | 文本输入内容 |
| parse_status | varchar(32) | no | `PENDING` | 解析状态 |
| upload_status | varchar(32) | no | `INIT` | 上传状态 |
| version_no | int | no | 1 | 文件版本 |
| uploaded_at | timestamptz | yes | null | 上传完成时间 |
| created_at | timestamptz | no | now() | 创建时间 |
| updated_at | timestamptz | no | now() | 更新时间 |
| created_by | varchar(64) | no |  | 创建人 |
| updated_by | varchar(64) | no |  | 更新人 |

- Primary key
  - `id`
- Index recommendations
  - `idx_project_file_project_id`
  - `idx_project_file_type`
  - `idx_project_file_parse_status`
- Relationships
  - N:1 -> `project`

### 4.3 `parse_result`

用途：招标关键信息抽取结果。

| field name | type | nullable | default | description |
| --- | --- | --- | --- | --- |
| id | uuid | no |  | 结果 ID |
| project_id | uuid | no |  | 所属项目 |
| file_id | uuid | no |  | 来源文件 |
| field_key | varchar(64) | no |  | 字段编码 |
| field_name | varchar(100) | no |  | 字段名称 |
| field_value | text | no |  | 抽取结果 |
| source_page | int | yes | null | 来源页码 |
| source_snippet | text | yes | null | 来源片段 |
| confidence | numeric(5,4) | yes | null | 置信度 |
| review_status | varchar(32) | no | `PENDING` | 人工确认状态 |
| reviewed_by | varchar(64) | yes | null | 确认人 |
| reviewed_at | timestamptz | yes | null | 确认时间 |
| created_at | timestamptz | no | now() | 创建时间 |
| updated_at | timestamptz | no | now() | 更新时间 |
| created_by | varchar(64) | no |  | 创建人 |
| updated_by | varchar(64) | no |  | 更新人 |

- Primary key
  - `id`
- Index recommendations
  - `idx_parse_result_project_id`
  - `idx_parse_result_file_id`
  - `idx_parse_result_field_key`
  - `idx_parse_result_review_status`
- Relationships
  - N:1 -> `project`
  - N:1 -> `project_file`

### 4.4 `knowledge_base`

用途：知识库主表。

| field name | type | nullable | default | description |
| --- | --- | --- | --- | --- |
| id | uuid | no |  | 知识库 ID |
| name | varchar(120) | no |  | 知识库名称 |
| scope_type | varchar(32) | no | `ORG` | 作用域 |
| owner_id | varchar(64) | no |  | 所属用户/组织 |
| description | text | yes | null | 描述 |
| status | varchar(32) | no | `ACTIVE` | 状态 |
| created_at | timestamptz | no | now() | 创建时间 |
| updated_at | timestamptz | no | now() | 更新时间 |
| created_by | varchar(64) | no |  | 创建人 |
| updated_by | varchar(64) | no |  | 更新人 |

- Primary key
  - `id`
- Unique constraints
  - `(owner_id, name)`
- Index recommendations
  - `idx_knowledge_base_owner_id`

### 4.5 `knowledge_file`

用途：知识库文件元数据。

| field name | type | nullable | default | description |
| --- | --- | --- | --- | --- |
| id | uuid | no |  | 文件 ID |
| knowledge_base_id | uuid | no |  | 所属知识库 |
| doc_type | varchar(32) | no |  | 资料类型 |
| file_name | varchar(255) | no |  | 文件名 |
| source_type | varchar(16) | no |  | `FILE / TEXT` |
| rustfs_bucket | varchar(100) | yes | null | 桶名 |
| rustfs_object_key | varchar(500) | yes | null | 对象 Key |
| text_content | text | yes | null | 文本内容 |
| tag_json | jsonb | yes | null | 标签 |
| index_status | varchar(32) | no | `PENDING` | 向量化状态 |
| chunk_count | int | no | 0 | 分片数 |
| indexed_at | timestamptz | yes | null | 入库时间 |
| created_at | timestamptz | no | now() | 创建时间 |
| updated_at | timestamptz | no | now() | 更新时间 |
| created_by | varchar(64) | no |  | 创建人 |
| updated_by | varchar(64) | no |  | 更新人 |

- Primary key
  - `id`
- Index recommendations
  - `idx_knowledge_file_kb_id`
  - `idx_knowledge_file_index_status`
- Relationships
  - N:1 -> `knowledge_base`

### 4.6 `tender_document`

用途：投标文档主表。

| field name | type | nullable | default | description |
| --- | --- | --- | --- | --- |
| id | uuid | no |  | 文档 ID |
| project_id | uuid | no |  | 所属项目 |
| doc_type | varchar(32) | no |  | 技术方案/商务应答等 |
| title | varchar(255) | no |  | 文档标题 |
| status | varchar(32) | no | `DRAFT` | 文档状态 |
| current_version_no | int | no | 1 | 当前版本号 |
| model_code | varchar(64) | yes | null | 生成模型 |
| style_code | varchar(64) | yes | null | 风格 |
| cover_template | varchar(64) | yes | null | 封面模板 |
| layout_template | varchar(64) | yes | null | 正文模板 |
| generation_mode | varchar(32) | no | `SECTIONAL` | 生成模式 |
| created_at | timestamptz | no | now() | 创建时间 |
| updated_at | timestamptz | no | now() | 更新时间 |
| created_by | varchar(64) | no |  | 创建人 |
| updated_by | varchar(64) | no |  | 更新人 |

- Primary key
  - `id`
- Index recommendations
  - `idx_tender_document_project_id`
  - `idx_tender_document_doc_type`

### 4.7 `document_version`

用途：生成文档版本表。

| field name | type | nullable | default | description |
| --- | --- | --- | --- | --- |
| id | uuid | no |  | 版本 ID |
| tender_document_id | uuid | no |  | 所属文档 |
| version_no | int | no |  | 版本号 |
| content_markdown | text | no |  | 主体内容 |
| outline_json | jsonb | yes | null | 章节结构 |
| citation_json | jsonb | yes | null | 引用来源 |
| param_json | jsonb | yes | null | 生成参数快照 |
| diff_from_version | int | yes | null | 对比来源版本 |
| created_at | timestamptz | no | now() | 创建时间 |
| created_by | varchar(64) | no |  | 创建人 |

- Primary key
  - `id`
- Unique constraints
  - `(tender_document_id, version_no)`
- Index recommendations
  - `idx_document_version_doc_id`

### 4.8 `task_record`

用途：解析、索引、生成、导出任务表。

| field name | type | nullable | default | description |
| --- | --- | --- | --- | --- |
| id | uuid | no |  | 任务 ID |
| project_id | uuid | yes | null | 关联项目 |
| target_type | varchar(32) | no |  | `PROJECT_FILE / KNOWLEDGE_FILE / TENDER_DOCUMENT / EXPORT` |
| target_id | uuid | no |  | 关联目标 ID |
| task_type | varchar(32) | no |  | `PARSE / INDEX / GENERATE / EXPORT / REVIEW` |
| status | varchar(32) | no | `PENDING` | 任务状态 |
| request_payload | jsonb | yes | null | 请求快照 |
| result_payload | jsonb | yes | null | 结果快照 |
| error_message | text | yes | null | 错误信息 |
| retry_count | int | no | 0 | 重试次数 |
| started_at | timestamptz | yes | null | 开始时间 |
| finished_at | timestamptz | yes | null | 完成时间 |
| created_at | timestamptz | no | now() | 创建时间 |
| updated_at | timestamptz | no | now() | 更新时间 |
| created_by | varchar(64) | no |  | 创建人 |
| updated_by | varchar(64) | no |  | 更新人 |

- Primary key
  - `id`
- Index recommendations
  - `idx_task_record_project_id`
  - `idx_task_record_status`
  - `idx_task_record_task_type`

## Data consistency considerations

- 文件上传以“先元数据、后对象上传、最后完成确认”三段式，避免脏记录。
- 解析结果和任务状态在同一事务中更新，避免任务已完成但结果未落库。
- 生成版本采用 append-only，不直接覆盖旧版本。
- Milvus 仅作为检索索引，不作为知识文件唯一事实来源；事实来源仍是 PostgreSQL + RustFS。

# 5. API Design

## Authentication approach

- Web 登录成功后获取 JWT。
- JWT 中至少包含 `user_id`、`role_codes`、`org_id`。
- 内部服务之间采用内网访问或 Service Token。

## API naming conventions

- 面向资源命名，使用复数名词。
- 业务动作采用子资源或显式动作名，如 `/generate`、`/complete-upload`。
- 返回统一结构：

```json
{
  "code": "OK",
  "message": "success",
  "data": {}
}
```

## Pagination / filtering / sorting conventions

- 分页参数：`page`, `size`
- 排序参数：`sortBy`, `sortOrder`
- 过滤采用 query string，如 `status`, `projectType`, `docType`

## Idempotency considerations

- 创建项目、创建知识库采用前端防重提交。
- 上传完成接口可按 `file_id` 幂等。
- 导出接口建议加 `Idempotency-Key` 头，避免重复生成大文件。

## Main APIs

### 5.1 创建项目

- API name
  - Create Project
- Method
  - `POST`
- Path
  - `/api/projects`
- Purpose
  - 创建项目并初始化输入源
- Request headers
  - `Authorization: Bearer <token>`
- Request body

```json
{
  "name": "某智慧园区建设项目",
  "projectType": "ENGINEERING",
  "bidNo": "ZB-2026-001",
  "purchaser": "某某建设集团",
  "deadlineAt": "2026-04-20T09:30:00+08:00",
  "bidText": "招标文件正文文本，可选",
  "clarificationText": "澄清内容，可选"
}
```

- Response body

```json
{
  "code": "OK",
  "message": "success",
  "data": {
    "id": "b4f2d8a2-7492-43ec-86f0-4e2d78b3ecf1",
    "name": "某智慧园区建设项目",
    "projectType": "ENGINEERING",
    "status": "DRAFT"
  }
}
```

- Error codes
  - `PROJECT_NAME_REQUIRED`
  - `PROJECT_TYPE_INVALID`
  - `PROJECT_SOURCE_REQUIRED`
- Permission requirements
  - 登录用户

### 5.2 获取项目上传凭证

- API name
  - Create Upload Ticket
- Method
  - `POST`
- Path
  - `/api/projects/{projectId}/files/upload-ticket`
- Purpose
  - 申请 RustFS 直传凭证
- Path parameters
  - `projectId`
- Request body

```json
{
  "fileType": "BID",
  "fileName": "招标文件.pdf",
  "contentType": "application/pdf",
  "fileSize": 4231231
}
```

- Response body

```json
{
  "code": "OK",
  "message": "success",
  "data": {
    "fileId": "a2576b87-6278-41d0-baf0-4b7ef5d6d648",
    "bucket": "tender-files",
    "objectKey": "projects/b4f2d8a2.../a2576b87.../招标文件.pdf",
    "uploadUrl": "https://rustfs.example.com/...",
    "expireAt": "2026-04-04T17:00:00+08:00"
  }
}
```

- Error codes
  - `FILE_TYPE_INVALID`
  - `FILE_SIZE_EXCEEDED`
  - `PROJECT_NOT_FOUND`

### 5.3 标记文件上传完成

- API name
  - Complete Upload
- Method
  - `POST`
- Path
  - `/api/files/{fileId}/complete-upload`
- Purpose
  - 标记 RustFS 上传完成并触发解析任务
- Request body

```json
{
  "etag": "\"8a3f...\""
}
```

- Response body

```json
{
  "code": "OK",
  "message": "success",
  "data": {
    "fileId": "a2576b87-6278-41d0-baf0-4b7ef5d6d648",
    "uploadStatus": "UPLOADED",
    "parseStatus": "PENDING"
  }
}
```

### 5.4 查询项目解析结果

- API name
  - Get Parse Results
- Method
  - `GET`
- Path
  - `/api/projects/{projectId}/parse-results`
- Purpose
  - 查询项目抽取结果
- Response body

```json
{
  "code": "OK",
  "message": "success",
  "data": [
    {
      "id": "1",
      "fieldKey": "qualification_requirement",
      "fieldName": "资格要求",
      "fieldValue": "投标人须具备建筑工程施工总承包一级资质",
      "sourcePage": 12,
      "sourceSnippet": "投标人资格要求如下...",
      "confidence": 0.91,
      "reviewStatus": "PENDING"
    }
  ]
}
```

### 5.5 更新解析结果确认状态

- API name
  - Review Parse Result
- Method
  - `PATCH`
- Path
  - `/api/parse-results/{resultId}`
- Purpose
  - 修正或确认抽取结果
- Request body

```json
{
  "fieldValue": "投标人须具备建筑工程施工总承包一级及以上资质",
  "reviewStatus": "CONFIRMED"
}
```

### 5.6 创建知识库

- API name
  - Create Knowledge Base
- Method
  - `POST`
- Path
  - `/api/knowledge-bases`
- Request body

```json
{
  "name": "工程类标准方案库",
  "description": "沉淀工程类历史方案和资质材料"
}
```

### 5.7 上传知识文件凭证

- API name
  - Create Knowledge Upload Ticket
- Method
  - `POST`
- Path
  - `/api/knowledge-bases/{knowledgeBaseId}/files/upload-ticket`
- Purpose
  - 获取知识文件上传凭证

### 5.8 触发知识文件入库

- API name
  - Index Knowledge File
- Method
  - `POST`
- Path
  - `/api/knowledge-files/{knowledgeFileId}/index`
- Purpose
  - 触发切分、向量化、Milvus 入库

### 5.9 生成投标文档

- API name
  - Generate Tender Document
- Method
  - `POST`
- Path
  - `/api/projects/{projectId}/documents/generate`
- Purpose
  - 生成技术方案/商务应答等文档草稿
- Request body

```json
{
  "docType": "TECHNICAL_PROPOSAL",
  "title": "技术方案",
  "modelCode": "gpt-4.1",
  "styleCode": "FORMAL",
  "coverTemplate": "default-cover-a",
  "layoutTemplate": "default-layout-a",
  "knowledgeBaseIds": [
    "4ed1c30d-1ae5-4d73-bd5b-8dd52eb0b51d"
  ],
  "strictResponse": true,
  "generateCatalog": true
}
```

- Response body

```json
{
  "code": "OK",
  "message": "success",
  "data": {
    "documentId": "1b0e4fcb-e632-4dc8-9f4d-72b415b69e80",
    "status": "GENERATING",
    "versionNo": 1
  }
}
```

- Error codes
  - `DOCUMENT_TYPE_INVALID`
  - `KNOWLEDGE_BASE_NOT_FOUND`
  - `PROJECT_PARSE_RESULT_EMPTY`

### 5.10 查询文档版本

- API name
  - List Document Versions
- Method
  - `GET`
- Path
  - `/api/documents/{documentId}/versions`

### 5.11 章节重写

- API name
  - Rewrite Section
- Method
  - `POST`
- Path
  - `/api/documents/{documentId}/sections/{sectionId}/rewrite`
- Request body

```json
{
  "action": "EXPAND",
  "instruction": "补充实施组织与质量保障措施"
}
```

### 5.12 导出 Word

- API name
  - Export Word
- Method
  - `POST`
- Path
  - `/api/documents/{documentId}/exports`
- Request body

```json
{
  "format": "DOCX",
  "layoutTemplate": "default-layout-a"
}
```

### 5.13 查询任务列表

- API name
  - List Tasks
- Method
  - `GET`
- Path
  - `/api/projects/{projectId}/tasks`
- Query parameters
  - `taskType`
  - `status`

# 6. Architecture Decision Summary

- Why this architecture is appropriate
- 该方案优先保证招标系统 MVP 的交付速度和可维护性，不做过度拆分。
  - 三个轻量微服务已经把“项目域、知识域、文档域”分开，同时没有引入过多运维负担。
  - `infra-ai / infra-storage / infra-security` 作为共享基础层，比过早拆成独立服务更适合当前阶段。
  - RustFS 和 Milvus 分别承担大文件存储和语义检索职责，职责单一清晰。
  - PostgreSQL 作为事实主库，保证业务数据和审计能力的稳定性。
- What assumptions drive the design
  - 当前用户规模和并发规模有限，以单组织内部使用为主。
  - 一期核心目标是“能用、可控、可追溯”，不是“复杂云原生体系”。
  - 文件直传对象存储比经业务服务转发更稳健。
- What can be simplified in V1
  - 不单独引入 MQ，先用 Redis Streams 或应用内任务调度。
  - 不做服务注册中心、配置中心。
  - 对外 API Gateway 可以先由 Nginx 承担简单路由。
  - 不单独建设 `auth-service`，先由 `infra-security` 提供统一安全能力。
  - 不单独建设 `ai-gateway-service`，先由 `infra-ai` 提供统一模型封装能力。
  - 不做复杂多租户与运营后台。
  - 不做复杂 OCR 和规则引擎。
  - PDF 导出先走 Word 转 PDF 链路。
- What should be reserved for future evolution
  - 将当前服务继续细分为 `document-parse-service / retrieval-service / review-rule-service`。
  - 当多系统共用账号体系时，再抽出独立 `auth-service / iam-service`。
  - 当统一入口治理复杂度上升时，再引入独立 `gateway-service`。
  - 当模型调用量和跨系统复用上升时，再将 `infra-ai` 演进为独立模型网关服务。
  - 接入企业 SSO、国产模型、多模型路由。
  - 增加审计中心、规则中心、协同批注和多人编辑。
  - 引入 K8s、消息队列和完整可观测体系。

# 7. Open Questions

1. 一期是否只面向单组织内部使用，还是需要预留多组织隔离与角色继承？
2. 文档导出是否要求完全复刻现有线下模板样式，还是允许 V1 只提供标准模板？
3. OCR 是否属于上线必须项，还是可以先只支持可解析的 PDF/Word？
4. 是否已经确定首批接入的大模型和 embedding 模型供应商？
5. 审核人员的批注、评论、确认流程是否需要在一期实现？
6. 工程附表的结构化字段是否已有固定模板样例？
7. 文件大小 5MB 是硬性上限，还是原型暂定值？这会影响大文件上传策略和分片处理。
