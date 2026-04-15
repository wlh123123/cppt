# 资源文件断点续传 API 接口文档

## 接口索引

### 1. 断点续传核心接口（/api/common/upload/task）
- POST   /api/common/upload/task/check              # 检查已上传的分片
- POST   /api/common/upload/task/chunk              # 上传单个分片
- POST   /api/common/upload/task/merge              # 合并分片
- GET    /api/common/upload/task/status/{taskCode}  # 查询上传任务状态

---

## 接口详细说明

### 1. 检查已上传的分片（断点续传）

#### 1.1 接口信息
- **接口**: POST /api/common/upload/task/check
- **接口描述**: 检查已上传的分片，如果任务不存在则自动创建。返回已上传的分片索引列表和任务编码
- **调用位置**: 文件上传前调用，用于断点续传

#### 1.2 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| fileName | String | 是 | 文件名 | "教学课件.pdf" |
| fileSize | Long | 是 | 文件大小（字节），必须大于0 | 10485760 |
| businessType | String | 是 | 业务类型（resource=资源管理，course=课程视频） | "resource" |
| businessId | Long | 否 | 业务ID（资源库ID或课程ID） | 1 |
| folderId | Long | 否 | 文件夹ID | 1001 |

**业务类型说明**：
- `resource`: 资源管理，用于资源库文件上传
- `course`: 课程视频，用于课程宣传视频上传

#### 1.3 请求示例

```json
POST /api/common/upload/task/check
Content-Type: application/json

{
  "fileName": "教学课件.pdf",
  "fileSize": 10485760,
  "businessType": "resource",
  "businessId": 1,
  "folderId": 1001
}
```

#### 1.4 返回参数

| 字段 | 类型 | 说明 | 示例值 |
|------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "查询成功" |
| data | Object | 响应数据 | - |
| data.taskCode | String | 任务编码（用于后续分片上传和合并） | "TASK_20250101120000_ABCD1234" |
| data.uploadedChunks | Array<Integer> | 已上传的分片索引列表（从0开始） | [0, 1, 2] |

**说明**：
- 如果任务不存在，接口会自动创建新任务并返回新的 `taskCode`
- 如果任务已存在且未完成，返回已存在的 `taskCode` 和已上传的分片索引列表
- 分片索引从 0 开始，客户端需要根据已上传的分片索引列表跳过已上传的分片

#### 1.5 响应示例

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "taskCode": "TASK_20250101120000_ABCD1234",
    "uploadedChunks": [0, 1, 2]
  }
}
```

---

### 2. 上传单个分片（断点续传）

#### 2.1 接口信息
- **接口**: POST /api/common/upload/task/chunk
- **接口描述**: 上传单个分片文件，保存到临时目录。如果任务不存在会自动创建
- **调用位置**: 文件上传过程中，循环调用此接口上传各个分片
- **Content-Type**: multipart/form-data

#### 2.2 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| fileName | String | 是 | 文件名 | "教学课件.pdf" |
| fileSize | Long | 是 | 文件大小（字节） | 10485760 |
| businessType | String | 是 | 业务类型（resource=资源管理，course=课程视频） | "resource" |
| businessId | Long | 否 | 业务ID（资源库ID或课程ID） | 1 |
| folderId | Long | 否 | 文件夹ID | 1001 |
| chunkIndex | Integer | 是 | 分片索引（从0开始），必须大于等于0 | 0 |
| file | MultipartFile | 是 | 分片文件 | - |

**分片大小说明**：
- 默认分片大小为 **5MB**（5 * 1024 * 1024 字节）
- 最后一个分片可能小于 5MB
- 客户端需要将文件按照 5MB 大小进行分片

#### 2.3 请求示例

```http
POST /api/common/upload/task/chunk
Content-Type: multipart/form-data

fileName: 教学课件.pdf
fileSize: 10485760
businessType: resource
businessId: 1
folderId: 1001
chunkIndex: 0
file: [分片文件二进制数据]
```

#### 2.4 返回参数

| 字段 | 类型 | 说明 | 示例值 |
|------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "分片上传成功" |
| data | Object | 响应数据 | - |
| data.taskCode | String | 任务编码 | "TASK_20250101120000_ABCD1234" |
| data.message | String | 提示信息 | "分片上传成功" |

#### 2.5 响应示例

```json
{
  "code": 200,
  "message": "分片上传成功",
  "data": {
    "taskCode": "TASK_20250101120000_ABCD1234",
    "message": "分片上传成功"
  }
}
```

**注意事项**：
- 如果同一个分片重复上传，接口会覆盖之前的分片
- 上传成功后，需要调用合并接口将所有分片合并成完整文件

---

### 3. 合并分片（断点续传）

#### 3.1 接口信息
- **接口**: POST /api/common/upload/task/merge
- **接口描述**: 合并所有分片为完整文件
- **调用位置**: 所有分片上传完成后调用
- **业务类型差异**：
  - **资源类型（resource）**：合并成功后创建资源记录，由定时任务异步上传OSS，返回 `taskCode` 和提示信息
  - **非资源类型（course）**：合并成功后立即同步上传OSS，返回 OSS 地址（`FileUploadResult` 格式）

#### 3.2 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| taskCode | String | 是 | 任务编码 | "TASK_20250101120000_ABCD1234" |
| businessType | String | 是 | 业务类型（resource=资源管理，course=课程视频） | "resource" |

**业务类型说明**：
- `resource`: 资源管理，合并后异步上传OSS，返回 `taskCode`
- `course`: 课程视频，合并后同步上传OSS，返回 OSS 地址

#### 3.3 请求示例

**资源类型示例：**
```json
POST /api/common/upload/task/merge
Content-Type: application/json

{
  "taskCode": "TASK_20250101120000_ABCD1234",
  "businessType": "resource"
}
```

**课程视频类型示例：**
```json
POST /api/common/upload/task/merge
Content-Type: application/json

{
  "taskCode": "TASK_20250101120000_ABCD1234",
  "businessType": "course"
}
```

#### 3.4 返回参数

**资源类型（businessType = "resource"）返回格式：**

| 字段 | 类型 | 说明 | 示例值 |
|------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "分片合并成功" |
| data | Object | 响应数据 | - |
| data.taskCode | String | 任务编码 | "TASK_20250101120000_ABCD1234" |
| data.message | String | 提示信息 | "分片合并成功，文件正在后台上传到OSS，请稍后刷新页面查看" |

**课程视频类型（businessType = "course"）返回格式：**

| 字段 | 类型 | 说明 | 示例值 |
|------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "上传成功" |
| data | Object | 响应数据（FileUploadResult格式） | - |
| data.url | String | 文件访问URL | "https://oss.example.com/files/course/video.mp4" |
| data.fileName | String | 文件名 | "video.mp4" |
| data.fileSize | Long | 文件大小（字节） | 10485760 |
| data.storagePath | String | 存储路径（相对路径） | "course/video.mp4" |

#### 3.5 响应示例

**资源类型响应示例：**
```json
{
  "code": 200,
  "message": "分片合并成功",
  "data": {
    "taskCode": "TASK_20250101120000_ABCD1234",
    "message": "分片合并成功，文件正在后台上传到OSS，请稍后刷新页面查看"
  }
}
```

**课程视频类型响应示例：**
```json
{
  "code": 200,
  "message": "上传成功",
  "data": {
    "url": "https://oss.example.com/files/course/video.mp4",
    "fileName": "video.mp4",
    "fileSize": 10485760,
    "storagePath": "course/video.mp4"
  }
}
```

**注意事项**：
- 合并前必须确保所有分片都已上传完成
- 资源类型合并成功后，文件会由定时任务异步上传到OSS，此时资源记录的状态为 `audit_status = 3`（上传中）
- 课程视频类型合并成功后立即上传到OSS，可立即使用返回的URL
- 合并成功后，临时分片文件会被清理

---

### 4. 查询上传任务状态

#### 4.1 接口信息
- **接口**: GET /api/common/upload/task/status/{taskCode}
- **接口描述**: 根据任务编码查询上传任务的状态信息
- **调用位置**: 文件上传后，用于查询资源文件的上传进度和状态

#### 4.2 路径参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| taskCode | String | 是 | 任务编码 | "TASK_20250101120000_ABCD1234" |

#### 4.3 请求示例

```
GET /api/common/upload/task/status/TASK_20250101120000_ABCD1234
```

#### 4.4 返回参数

| 字段 | 类型 | 说明 | 示例值 |
|------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "查询成功" |
| data | Object | 响应数据 | - |
| data.taskCode | String | 任务编码 | "TASK_20250101120000_ABCD1234" |
| data.fileName | String | 文件名 | "教学课件.pdf" |
| data.fileSize | Long | 文件大小（字节） | 10485760 |
| data.taskStatus | String | 任务状态（见下方状态说明） | "5" |
| data.uploadProgress | Decimal | 上传进度（0-100） | 100.0 |
| data.uploadedChunkCount | Integer | 已上传分片数量 | 10 |
| data.chunkCount | Integer | 总分片数量 | 10 |
| data.ossPath | String | OSS存储路径（上传完成后有值） | "resource/2025/01/教学课件.pdf" |
| data.errorMessage | String | 错误信息（失败时有值） | null |
| data.completeTime | String | 完成时间（完成时有值） | "2025-01-01 12:30:00" |
| data.resourceId | Long | 资源ID（资源类型上传完成后有值） | 1001 |

#### 4.5 任务状态说明

| 状态码 | 状态名称 | 说明 |
|--------|----------|------|
| 0 | 分片上传中 | 正在上传分片文件 |
| 1 | 分片上传完成 | 所有分片已上传完成 |
| 2 | 合并中 | 正在合并分片文件 |
| 3 | 合并完成 | 分片合并完成（资源类型此时会创建资源记录，状态为上传中） |
| 4 | 上传OSS中 | 正在上传到OSS（资源类型由定时任务异步上传） |
| 5 | 已完成 | 文件已成功上传到OSS，任务完成 |
| 6 | 已失败 | 任务失败 |
| 7 | 已取消 | 任务已取消 |

#### 4.6 响应示例

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "taskCode": "TASK_20250101120000_ABCD1234",
    "fileName": "教学课件.pdf",
    "fileSize": 10485760,
    "taskStatus": "5",
    "uploadProgress": 100.0,
    "uploadedChunkCount": 10,
    "chunkCount": 10,
    "ossPath": "resource/2025/01/教学课件.pdf",
    "errorMessage": null,
    "completeTime": "2025-01-01 12:30:00",
    "resourceId": 1001
  }
}
```

**注意事项**：
- 资源类型上传完成后，`resourceId` 字段会有值，可用于查询资源详情
- 可以通过 `uploadProgress` 字段显示上传进度条
- 如果 `taskStatus` 为 `6`（已失败），`errorMessage` 字段会包含失败原因

---

## 业务流程说明

### 资源文件上传流程（resource）

1. **检查已上传分片**
   - 调用 `POST /api/common/upload/task/check` 接口
   - 传入文件名、文件大小、业务类型等信息
   - 返回 `taskCode` 和已上传的分片索引列表

2. **上传分片**
   - 根据返回的已上传分片索引列表，跳过已上传的分片
   - 循环调用 `POST /api/common/upload/task/chunk` 接口上传剩余分片
   - 每个分片大小为 5MB，最后一个分片可能小于 5MB

3. **合并分片**
   - 所有分片上传完成后，调用 `POST /api/common/upload/task/merge` 接口
   - 传入 `taskCode` 和 `businessType = "resource"`
   - 接口会合并分片，创建资源记录（`audit_status = 3`，上传中），并返回 `taskCode`

4. **查询上传状态**
   - 合并成功后，定时任务会异步上传文件到OSS
   - 前端可以轮询调用 `GET /api/common/upload/task/status/{taskCode}` 接口查询状态
   - 当 `taskStatus = 5`（已完成）时，文件已成功上传到OSS，资源记录更新为 `audit_status = 0`（待审核）

### 课程视频上传流程（course）

1. **检查已上传分片**
   - 调用 `POST /api/common/upload/task/check` 接口
   - 传入文件名、文件大小、业务类型等信息

2. **上传分片**
   - 循环调用 `POST /api/common/upload/task/chunk` 接口上传所有分片

3. **合并分片**
   - 所有分片上传完成后，调用 `POST /api/common/upload/task/merge` 接口
   - 传入 `taskCode` 和 `businessType = "course"`
   - 接口会合并分片并立即同步上传到OSS，返回 OSS 地址（`FileUploadResult` 格式）

---

## 断点续传说明

### 断点续传机制

1. **任务识别**：系统根据文件名和文件大小生成唯一哈希值，用于识别同一个文件的上传任务
2. **分片记录**：每个分片上传后都会记录到数据库，包括分片索引、文件路径等信息
3. **续传逻辑**：
   - 调用检查接口时，如果发现已存在未完成的任务，会返回已上传的分片索引列表
   - 客户端根据已上传的分片索引列表，跳过已上传的分片，只上传未上传的分片
4. **任务状态**：任务状态分为多个阶段，支持查询当前进度

### 分片大小

- **默认分片大小**: 5MB（5 * 1024 * 1024 字节）
- **最后一个分片**: 可能小于 5MB，为文件总大小对分片大小取余

### 前端实现建议

1. **上传前检查**：调用检查接口，获取已上传的分片列表
2. **分片上传**：使用 `FormData` 上传分片，支持上传进度回调
3. **并发控制**：建议同时上传 3-5 个分片，避免过多并发请求
4. **错误重试**：分片上传失败时，建议重试 3 次
5. **进度显示**：根据已上传分片数量显示上传进度
6. **状态轮询**：资源类型合并后，轮询查询任务状态，直到完成

---

## 错误码说明

| 错误码 | 说明 | 解决方案 |
|--------|------|----------|
| 200 | 成功 | - |
| 400 | 参数错误 | 检查请求参数是否正确 |
| 404 | 任务不存在 | 检查任务编码是否正确 |
| 500 | 服务器内部错误 | 查看错误信息，联系管理员 |

---

## 统一说明

- **返回规范**：统一使用 `ApiResponse` 包装，成功 `code=200`（或 `0`），失败包含 `message`
- **超时设置**：
  - 检查接口：建议超时时间 30 秒
  - 分片上传：建议超时时间 5 分钟
  - 合并接口：建议超时时间 5 分钟
- **文件限制**：根据业务类型和配置，可能有文件大小和类型限制
- **临时文件清理**：合并成功后，临时分片文件会被自动清理

---

## 注意事项

1. **任务编码**：`taskCode` 是后续操作的唯一标识，需要妥善保存
2. **业务类型一致性**：同一任务的所有操作必须使用相同的 `businessType`
3. **资源类型异步上传**：资源类型合并后由定时任务异步上传OSS，需要轮询查询状态
4. **分片顺序**：分片必须按照索引顺序上传，最后一个分片可能小于 5MB
5. **并发安全**：同一分片重复上传会覆盖，需要客户端控制避免重复上传
6. **定时任务**：资源类型的OSS上传由定时任务处理，默认每1分钟执行一次



























































