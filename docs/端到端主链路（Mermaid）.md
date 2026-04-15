# 端到端主链路（岗位模型 → 组卷/发布测评 → 学生作答 → 教师阅卷 → 发布成绩/下发报告 → 学生端查看）

本文档基于当前原型仓库实现梳理：用一张 Mermaid 流程图把“端到端”链路串起来，并在每一步标注：

- 页面/入口（HTML）
- 关键按钮（UI 文案）
- 关键 sessionStorage key（原型数据落点）

## 1. 端到端流程图（Mermaid）

```mermaid
flowchart TD
  %% ========== 岗位模型 ==========
  JM[岗位模型管理<br/>入口：index.html（管理端）<br/>模块：岗位模型管理（moduleId=job-model）<br/>按钮：新建/编辑/保存]:::mod
  JM_KEYS[[sessionStorage<br/>modelManagementModels<br/>modelManagementModelRows]]:::store

  %% ========== 题库/试卷库 ==========
  QB[题库管理<br/>入口：index.html（管理端）<br/>subModuleId=question-bank<br/>按钮：新建题目/保存]:::mod
  PM[试卷库/组卷<br/>入口：index.html（管理端）<br/>subModuleId=paper-mgmt<br/>按钮：新建试卷/编辑/发布试卷]:::mod
  PM_AI[AI 出题（试卷编辑内）<br/>按钮：AI出题/生成题目/确认写入试卷]:::step
  PM_KEYS[[sessionStorage<br/>paperLibraryPapers<br/>paperLibraryPaperMap<br/>paperAiTaskSettingsMap<br/>paperAiEditorPayload:{{paperId}}<br/>paperManualDraft:{{paperId}}<br/>paperTimeConfig:{{paperId}}]]:::store

  %% ========== 管理端测评管理 ==========
  AM[测评管理（管理端测评中心）<br/>入口：index.html（管理端）<br/>subModuleId=assessment-mgmt<br/>按钮：新建测评/发布/结束测评/发布成绩]:::mod
  AM_WIZ[新建测评向导<br/>按钮：下一步/上一步/发布]:::step
  AM_ORG[选人（组织架构）<br/>按钮：确认/取消]:::step
  AM_KEYS[[sessionStorage<br/>amDemoAssessments<br/>mcAssessmentReleaseState]]:::store

  %% ========== 学生端测评中心 ==========
  STU_CENTER[学生端测评中心<br/>入口：microcourse-home.html?tab=diagnosis<br/>Tab：我的测评/我的测评结果/我的报告<br/>按钮：开始测评/查看报告]:::mod
  STU_RUN[学生作答页<br/>入口：mc-assessment-run.html<br/>按钮：提交]:::mod
  STU_KEYS[[sessionStorage<br/>mcAssessmentResult:{{testType}}:{{testId}}<br/>mcAssessmentReleaseState]]:::store

  %% ========== 教师阅卷 ==========
  TM[教师阅卷<br/>入口：index.html（管理端）<br/>模块：教师阅卷（view-teacher-marking）<br/>按钮：查看/查看阅卷/阅卷/完成批阅]:::mod
  TM_KEYS[[sessionStorage<br/>amDemoAssessments（测评阅卷任务）<br/>hwTeacherMarkingTasks:v1（作业阅卷任务）<br/>homeworkLibraryItems:v1<br/>paperLibraryPaperMap]]:::store

  %% ========== 报告中心 ==========
  RC[报告中心（管理端）<br/>入口：index.html → iframe(report-reports.html)<br/>按钮：创建报告/生成/下发报告/下载]:::mod
  RC_KEYS[[sessionStorage<br/>rcDemoReports<br/>reportTemplates:v1 / reportCenterTemplates:v1（模板）]]:::store

  %% ========== 节点连接 ==========
  JM --> JM_KEYS
  JM_KEYS --> PM_AI
  QB --> PM
  PM --> PM_AI --> PM_KEYS

  PM_KEYS --> AM
  AM --> AM_WIZ --> AM_ORG --> AM_KEYS

  AM_KEYS -->|发布后产生“学生端闸门”| STU_CENTER
  STU_CENTER -->|开始测评| STU_RUN --> STU_KEYS

  STU_KEYS -->|需要主观题则进入阅卷链路| TM
  AM_KEYS --> TM
  TM --> TM_KEYS

  TM -->|批阅完成| AM
  AM -->|发布成绩 scorePublished=true| AM_KEYS
  AM_KEYS -->|学生端“我的测评结果”可见| STU_CENTER

  AM -->|选择数据范围（测评项目）| RC
  RC -->|下发报告 reportIssued=true| RC_KEYS
  RC_KEYS -->|学生端“我的报告”可见| STU_CENTER

  %% ========== 样式 ==========
  classDef mod fill:#eef6ff,stroke:#4b7cff,stroke-width:1px,color:#132;
  classDef step fill:#f6f7ff,stroke:#6c5dd3,stroke-width:1px,color:#132;
  classDef store fill:#f7fff4,stroke:#22c55e,stroke-width:1px,color:#132;
```

## 2. 步骤清单（页面 / 关键按钮 / sessionStorage key）

### 2.1 岗位模型管理

- 页面/入口：`index.html`（管理端）→ 岗位模型管理（moduleId=job-model）
- 关键按钮：新建、编辑、保存
- 关键存储：
  - `modelManagementModels`
  - `modelManagementModelRows`

### 2.2 题库管理

- 页面/入口：`index.html`（管理端）→ 题库管理（subModuleId=question-bank）
- 关键按钮：新建题目、保存
- 关键存储（与岗位模型联动）：
  - `modelManagementModels`
  - `modelManagementModelRows`

### 2.3 试卷库 / 组卷（含 AI 出题）

- 页面/入口：`index.html`（管理端）→ 试卷库（subModuleId=paper-mgmt）
- 关键按钮：
  - 新建题目（试卷编辑器内）
  - AI出题 → 生成题目 → 确认写入试卷
  - 发布试卷（被测评管理引用）
- 关键存储：
  - `paperLibraryPapers`
  - `paperLibraryPaperMap`
  - `paperAiTaskSettingsMap`
  - `paperAiEditorPayload:{paperId}`
  - `paperManualDraft:{paperId}`
  - `paperTimeConfig:{paperId}`

### 2.4 测评管理（管理端测评中心）

- 页面/入口：`index.html`（管理端）→ 测评管理（subModuleId=assessment-mgmt）
- 关键按钮：
  - 新建测评（进入向导）
  - 发布（生成测评链接/二维码）
  - 结束测评
  - 发布成绩（影响学生端“我的测评结果”可见）
- 关键存储：
  - `amDemoAssessments`
  - `mcAssessmentReleaseState`（学生端可见性闸门）

### 2.5 学生端测评中心（作答/结果/报告入口）

- 页面/入口：`microcourse-home.html?tab=diagnosis`
- 关键按钮：
  - 我的测评：开始测评/重新测评
  - 我的测评结果：查看（需发布成绩闸门）
  - 我的报告：查看（需下发报告闸门）
- 关键存储：
  - `mcAssessmentResult:{testType}:{testId}`
  - `mcAssessmentReleaseState`

### 2.6 学生端作答页

- 页面/入口：`mc-assessment-run.html`
- 关键按钮：提交
- 关键存储：
  - `mcAssessmentResult:{testType}:{testId}`（含 `submittedAt`）

### 2.7 教师阅卷

- 页面/入口：`index.html`（管理端）→ 教师阅卷（view-teacher-marking）
- 关键按钮：
  - 任务列表：查看
  - 学生作答数据列表：查看阅卷 / 阅卷
  - 阅卷工作台：完成批阅 / 完成并批阅下一个
- 关键存储：
  - `amDemoAssessments`（测评阅卷任务）
  - `hwTeacherMarkingTasks:v1`（作业阅卷任务）
  - `homeworkLibraryItems:v1`（作业列表，用于生成作业阅卷任务）
  - `paperLibraryPaperMap`（通过 paperId 获取试卷，判断是否需要阅卷）

### 2.8 报告中心

- 页面/入口：`index.html`（管理端）→ 报告中心 iframe（`report-reports.html`）
- 关键按钮：创建报告、生成、下发报告、下载
- 关键存储：
  - `rcDemoReports`
  - `reportTemplates:v1` / `reportCenterTemplates:v1`（模板配置）

## 3. 说明：发布成绩 vs 下发报告（术语口径）

- 发布成绩：影响学生端“我的测评结果”可见（scorePublished gate）
- 下发报告：影响学生端“我的报告”可见（reportIssued gate）

建议术语统一参考：[测评管理&报告中心-术语统一.md](file:///e:/职教桥/1.资源库/cppt/测评管理&报告中心-术语统一.md)

