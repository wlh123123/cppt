# AI 出题后置：素材中心接口清单模板与实施路线（A/B/C）

本文件用于两件事：
1) 给“素材中心”对接方/网关管理员的一份**接口清单模板**（用于快速问清/查清）；  
2) 给 CPPT 的 AI 出题“真 AI 后置”提供 **A/B/C 阶段实施路线**（不绑定大模型厂商，采用 OpenAI-compatible 协议）。

---

## 1. 素材中心接口清单模板（拿去问对方/查网关）

> 目标：采用路线 1（素材上传入口仍在素材中心），CPPT 题库侧只“选择素材”。  
> CPPT 不要求了解素材中心存储实现（MinIO/OSS/本地），只要能：检索素材、拿到可下载内容（或文本）、校验权限。

### 1.1 基本信息（必须）

- **素材中心服务地址（Base URL）**：
- **环境**：dev / test / prod
- **接口文档地址**（Swagger / Postman / APIFox / Wiki）：
- **鉴权方式**（必须明确一种或多种）：
  - Cookie 会话
  - Bearer Token（JWT/自定义）
  - OAuth2
  - 内网免鉴权（需网段/网关配置说明）
- **CPPT 作为调用方的身份**：
  - 是否需要申请 clientId/clientSecret？
  - 是否支持“服务到服务”的固定 token？
- **限流策略**：
  - QPS 限制、并发限制、单文件最大大小、单次批量最大数量

### 1.2 资源标识与字段映射（必须）

请对方确认素材唯一标识字段（CPPT 侧统一叫 refId）：
- refId 在素材中心对应字段名：`__________`（例如 resourceId/materialId/fileId）
- refId 类型：string / number
- 是否全局唯一：是/否（跨课程/跨目录）

素材元信息字段（用于列表展示与缓存失效判断）：
- name（显示名）
- mime（文件类型，如 application/pdf）
- size（字节）
- updatedAt / lastModified（用于判断是否需要重新解析）
- hash / etag（如有优先，用于缓存失效）
- 目录字段（courseId/categoryId/path，可选）

### 1.3 素材列表检索（必须）

**用途**：题库 AI 配置弹窗“按素材出题”选择素材。

要求提供其一（或多个）：

#### A) 搜索接口
- Method：
- Path：
- Query：
  - q（关键词）
  - courseId/categoryId/path（目录过滤，可选）
  - type/mime（类型过滤，可选）
  - page/pageSize（分页）
- Response（最小返回字段）：
  - refId、name、mime、size、updatedAt（或 etag）

#### B) 目录树接口（可选但推荐）
- Method：
- Path：
- Response：课程/目录树（用于级联选择）

### 1.4 批量获取下载链接 / 批量下载（必须二选一）

CPPT 后端需要把素材内容下载回来做解析（PDF/Word/PPT），或者直接拿到素材中心已抽取的文本。

#### 方案 1：批量获取下载链接（推荐）
- Method：
- Path：
- Body：refIds[]
- Response：
  - refId -> downloadUrl（短期有效签名 URL）
  - expireAt / ttlSeconds（必须有其一）
  - headers（若下载需要额外 header，例如鉴权 header）

补充要求：
- downloadUrl 有效期建议 ≥ 2 分钟（用于 CPPT 拉取并解析）
- 是否允许同一 URL 多次下载：是/否

#### 方案 2：素材中心提供“直接下载”接口（更安全）
- Method：
- Path：
- PathParam：refId
- Response：文件流（Content-Disposition / Content-Type / Content-Length）

### 1.5（可选）直接提供“已抽取文本”

如果素材中心已有“文本抽取/知识库”能力，CPPT 可优先用该接口，省去下载与解析成本。

- Method：
- Path：
- Body：refIds[]
- Response：
  - refId
  - text（全文）或 summary/excerpts（推荐）
  - hash/etag/updatedAt（用于缓存）
  - status（ok/failed）
  - errorMsg（失败原因）

### 1.6 权限校验与审计（建议）

至少确认：
- CPPT 调用检索/下载是否受用户权限影响？
  - 若受影响：需要“代用户”token 还是“服务身份”即可？
- 是否需要传 userId/tenantId/schoolId 等租户字段？
- 是否有审计要求（下载日志/访问日志）

### 1.7 错误码约定（必须）

请对方给出典型错误场景与返回：
- 401/403：未登录/无权限
- 404：refId 不存在
- 410：下载链接过期
- 429：触发限流
- 5xx：素材中心内部错误

CPPT 侧处理策略建议：
- 401/403：提示“无权限访问素材”，该素材标记为解析失败并跳过
- 410：重新获取下载链接并重试 1 次
- 429：指数退避重试（最多 1 次）并提示“稍后再试”

---

## 2. A/B/C 阶段实施路线（OpenAI-compatible，不绑定模型厂商）

### 2.1 总原则（A/B/C 共用）

- **前端不持有任何 AI Key**；所有 AI 调用在后端完成。
- **对大模型厂商不做绑定**：只实现 OpenAI-compatible Chat Completions 协议。
- **输出必须结构化**：模型输出 JSON；后端强校验；不合格不入库。
- **素材中心采用路线 1**：素材上传在素材中心，题库只选择素材（refId）。

---

## 3. 阶段 A：同步真 AI（最快可验收闭环）

### 3.1 目标

- 实现“确定生成”走后端真实大模型，返回题目草稿进入预览页。
- 不要求后台任务/进度条；不要求素材解析（可先仅按能力点）。

### 3.2 后端交付物

- 配置项（建议）：
  - cppt.ai.enabled/baseUrl/apiKey/model/timeoutMs/maxRetries
- Provider 接口（稳定）：
  - AiProvider.generateQuestions(req) -> draft
- 默认实现：
  - OpenAiCompatProvider（对接 /v1/chat/completions）
- 业务接口：
  - `POST /api/ai/questions/generate`
- 输出校验（必须）：
  - 题型/难度枚举合法
  - single：答案唯一
  - multi：答案≥1
  - judge：boolean
  - blank：每空答案≥1
  - essay：至少有参考答案或要点
  - 按能力点出题：客观题 tags=1；问答 tags=1-3

### 3.3 前端改造点（最小）

- `aiGeneratePreview()`：由 mock 改为调用 `/api/ai/questions/generate`
- 预览页/编辑/重新生成/删除/确认入库流程保持不变

### 3.4 验收用例（阶段 A）

- 未配置 AI：明确提示“AI 未配置/未开启”，不崩溃
- 配置后：生成 5 题 → 进入预览 → 编辑 1 题 → 确认入库 → 刷新列表存在

---

## 4. 阶段 B：后台生成 + 进度条（异步任务）

### 4.1 目标

- 对齐需求文档 5.1.1.2 的“后台生成 + 浮动任务条 + 进度更新”。

### 4.2 后端交付物

- 任务接口：
  - `POST /api/ai/questions/tasks` -> taskId
  - `GET /api/ai/questions/tasks/{taskId}` -> status/progress/result/error
- 任务执行：
  - 最小可用：内存任务队列 + 线程池
  - 可扩展：Redis/DB 持久化 task（后置）
- 进度定义（建议）：
  - 0-10：校验/准备
  - 10-30：素材解析（若启用阶段 C）
  - 30-90：LLM 生成（可按批次分段更新）
  - 90-100：结构校验/落草稿

### 4.3 前端改造点

- “后台生成”按钮调用 `POST /tasks`
- 浮动任务条轮询 `GET /tasks/{id}` 更新
- 成功后自动进入预览页；失败展示原因

### 4.4 验收用例（阶段 B）

- 后台生成：浮动条显示 0~100% 进度
- 完成后自动进入预览页
- 关闭浮动条不会影响任务执行（可选：是否允许取消）

---

## 5. 阶段 C：素材中心对接（路线 1：题库只选择素材）

### 5.1 目标

- “按素材出题 / 上传材料出题（素材中心上传）”真正使用素材内容生成题目。
- 复用素材中心已有上传资源：题库侧只传 refId，不重复上传文件。

### 5.2 CPPT 侧要先做的“稳定契约”（不依赖素材中心接口先落）

- MaterialRef（refId/name/mime/updatedAt/目录信息）
- MaterialText（summary/excerpts/status/hash）
- CPPT 对前端稳定 API（建议）：
  - `GET /api/materials`（素材检索）
  - `POST /api/materials/resolve-text`（拿 summary/excerpts）
  - `POST /api/materials/prewarm`（预解析，可选）

### 5.3 素材对接适配器（等接口明确后补）

- MaterialCenterAdapter（对接素材中心）：
  - search()
  - getDownloadUrlBatch() 或 downloadStream()
  - （可选）getExtractedTextBatch()
- 未配置时的行为：
  - 列表返回空 + 明确提示“素材中心未配置”
  - resolve-text 返回 failed 并提示

### 5.4 文本抽取与缓存（核心）

- 解析流程：
  1) 对 refId 查 cache（hash/etag 未变则复用）
  2) cache miss：通过素材中心下载文件流
  3) 按文件类型抽取文本（PDF/Office）
  4) 生成 summary + excerpts（控制长度）
  5) 写入 cache，返回给 AI prompt
- 失败策略：
  - 解析失败的素材不计入（需求文档允许“解析失败不计入”）
  - 生成时只用 ok 的素材；同时把失败列表回传给前端提示

### 5.5 AI 生成接口的拼装方式

- `AiGenerateReq.materialRefIds[]`
- 生成前：MaterialTextService.resolve(materialRefIds)
- prompt 注入：将 summary/excerpts 作为“出题依据（素材）”

### 5.6 验收用例（阶段 C）

- 选择 1 个 PDF 素材 → 生成题目能明显引用素材内容点
- 素材解析失败 → UI 提示“已跳过解析失败素材”，仍可生成其它来源题目
- 同一素材二次生成速度明显提升（命中缓存）

