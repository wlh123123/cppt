# 测评中心 API 接口文档

## 接口索引

| 接口名称 | 方法 | URL | 接口编号 |
| --- | --- | --- | --- |
| 课程作业概览 | GET | `/api/course/courses/{courseId}/homeworks/overview` | 1.0 |
| 学习端提交答题 | POST | `/api/course/front/homeworks/{homeworkId}/submissions` | 2.1 |
| 获取学生提交详情 | GET | `/api/course/submissions/{submissionId}` | 2.2 |
| 获取按人批阅列表 | GET | `/api/course/courses/{courseId}/homeworks/{homeworkId}/groups/{groupId}/review/by-student` | 3.1 |
| 获取按题批阅列表 | GET | `/api/course/courses/{courseId}/homeworks/{homeworkId}/groups/{groupId}/review/by-question` | 3.2 |
| 按学生批阅（整份作业） | POST | `/api/course/submissions/{submissionId}/review` | 4.1 |

---

## 1. 课程级别查询接口

### 1.0 课程作业概览

- **接口地址**：`GET /api/course/courses/{courseId}/homeworks/overview`
- **接口描述**：用于课程作业列表页，一次性返回该课程（及可选分组）下所有作业的当前状态、关联目录、提交概况（含 `submittedCount/totalCount`），并附带“未开始 / 进行中 / 已结束”总览统计。**默认不分页**，可通过筛选参数控制范围。
- **数据来源建议**：
  - `airp_homework` + `airp_course_catalog_homework`：作业基础信息、目录快照、起止时间。
  - `airp_eval_submission`：提交数量、最近提交时间、批阅状态。
  - `airp_eval_statistics`：从该表取最新 `stat_date` 的 `submitted_count`、`graded_count`、`avg_score` 等指标，避免实时大表聚合。

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| courseId | Long | 是 | 课程 ID |
| catalogId | Long | 否 | 目录 ID，筛选某一章节 |
| groupId | Long | 否 | 学生分组 ID，缺省表示全量 |
| keyword | String | 否 | 作业标题模糊搜索 |
| status | String | 否 | 作业进度过滤：`not_started`、`in_progress`、`ended` |
| reviewStatus | Integer | 否 | 批阅状态过滤：0 未批、1 批阅中、2 已批 |

#### 响应示例

```json
GET /api/course/courses/888/homeworks/overview?status=in_progress
{
  "code": 200,
  "message": "OK",
  "data": {
    "summary": {
      "notStarted": 2,
      "inProgress": 3,
        "ended": 1
    },
    "items": [
      {
        "homeworkId": 10086,
        "homeworkTitle": "第1章课后作业",
        "catalogId": 20001,
        "catalogPath": "第1章>1.1函数与极限",
        "startTime": "2025-03-01 08:00:00",
        "endTime": "2025-03-07 23:59:59",
        "reviewStatus": 1,
        "reviewTime": "2025-03-06 12:00:00",
        "submittedCount": 45,
        "totalCount": 60,
        "lastSubmitTime": "2025-03-05 21:30:00"
      }
    ]
  }
}
```

#### 字段说明

- `summary.notStarted`：统计当前课程下**有未提交学生**的作业数量（`totalCount > submittedCount`）。指课程把作业分配了学生，但还有学生没有做。
- `summary.inProgress`：统计当前课程下**有已提交但未批阅学生**的作业数量（`submittedCount > 0` 且 `reviewStatus != 2`）。指有学生提交了作业，但整体批阅还没结束。
- `summary.ended`：统计当前课程下**至少有一份提交已批阅完成**的作业数量（`reviewStatus == 2`）。指这份作业已经出现“批阅结束”的提交。

> 注意：上述三个统计项是“可叠加”的，同一份作业可以同时计入多个统计。例如：  
> - 若 `totalCount=2`、`submittedCount=1`、`reviewStatus=2`，则该作业既会计入 `notStarted`（还有1人未交），也会计入 `ended`（已有提交批阅完成）。
- `submittedCount`：优先取 `airp_eval_statistics` 最新记录，如需更实时可补充增量统计。
- `totalCount`：该作业布置范围内的应交人数，可取 `airp_eval_statistics.total_students` 或根据分组范围实时统计。
- `lastSubmitTime`：该作业最新一次提交时间（`MAX(submit_time)`）。
- 枚举说明：
  - `reviewStatus`：0=未批阅、1=批阅中、2=已批阅（取该作业下所有提交记录的最大 `review_status` 值）；
  - `reviewTime`：最近一次人工批阅完成时间（`airp_eval_submission.review_time` 最大值或统计表中的最新批阅时间），若尚未批阅返回 `null`。
- **注意**：`startTime` 和 `endTime` 字段暂时不使用，统计逻辑仅根据学生的提交和批阅状态判断。

> **实现提示**：可以以 `homework_id` 为维度，选取 `airp_eval_statistics` 中 `stat_date` 最大的一条作为概览快照；若统计任务尚未产出，可退化为直接聚合 `airp_eval_submission`。

---

## 2. 学习端提交类接口

### 2.1 学习提交答题

- **接口地址**：`POST /api/course/front/homeworks/{homeworkId}/submissions`
- **接口描述**：学生在某个作业下提交一次作答，可作为“开始作答 / 最终提交”。服务端会维护 `airp_eval_submission`、`airp_eval_answer` 及其明细。
- **调用位置**：学习端作业答题页（`HomeworkPlayer.vue`）点击“去完成”、自动保存和最终提交时调用。
- **幂等策略**：`attemptNumber` 由后端计算；当 `submissionStatus=1` 且 `isFinalSubmit=false` 时视为草稿更新。

#### 调用流程

1. **学生点击“去完成 / 开始作答”**  
   - 立即调用本接口（`isFinalSubmit=false`，`answers` 可为空）。  
   - 服务端创建 `submission`（若不存在），写入 `start_time`、`attempt_number`，并生成作业结构快照。  
   - 响应中返回 `submissionId`、`attemptNumber`，以及最新的 `homeworkStructure`（结构同《作业与题目 API》中的“获取作业详情”），前端据此渲染题面。
2. **学生点击“提交”**  
   - 再次调用并置 `isFinalSubmit=true`，并携带步骤 1 返回的 `submissionId`，后端更新 `submit_time`、`submission_status`，触发自动批阅。
3. **允许重做的场景**  
   - 新尝试重新执行步骤 1，后端会生成新的 `submissionId`、`attemptNumber`。

#### 请求参数

| 参数名 | 类型 | 位置 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| homeworkId | Long | Path | 是 | 作业 ID |
| courseId | Long | Body | 是 | 课程 ID |
| catalogId | Long | Body | 是 | 所属课程目录 ID |
| submissionId | Long | Body | 否 | 提交 ID；开始作答无需传，`isFinalSubmit=true` 时必传 |
| isFinalSubmit | Boolean | Body | 否 | 是否最终提交，默认 false |
| answers | Array | Body | 是 | 答题数组（仅需携带作答内容），结构如下 |

> `studentId` 由后端根据当前登录用户自动解析，无需在请求体中传递。

`answers` 元素说明：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| questionId | Long | 题目 ID |
| timeUsed | Integer | 本题用时（秒），前端可不传 |
| answer | Object | 答题树节点，与作业/题目接口返回的 `questions[].subs/blankSubs` 结构保持一致，详见下文 |

> 题目结构及快照由后端在“开始作答”时生成并维护，前端无需传递 `answerSnapshot` 或题面 JSON，避免出现版本不一致。

#### 作答报文示例

**1）开始作答（首次点击“去完成”）**

> 仅需创建 submission，可不带 `answers`。后端返回 `submissionId`，前端据此记住提交身份标识。

```json
POST /api/course/front/homeworks/10086/submissions
{
  "courseId": 888,
  "catalogId": 20001,
  "isFinalSubmit": false,
  "answers": []
}
```

**开始作答响应示例**

```json
{
  "code": 200,
  "message": "OK",
  "data": {
    "submissionId": 501,
    "attemptNumber": 1,
    "homeworkStructure": {
      "homeworkId": 10086,
      "homeworkTitle": "第1章课后作业",
      "totalScore": 100,
      "questions": [
        {
          "questionId": 9001,
          "questionTitle": "选择题-函数极限",
          "questionType": "single_choice",
          "homeworkOrder": 1,
          "homeworkScore": 10,
          "choiceData": {
            "options": [
              { "optionKey": "A", "optionContent": "导数" },
              { "optionKey": "B", "optionContent": "极限" }
            ]
          }
        },
        {
          "questionId": 5030,
          "questionTitle": "材料题-函数综合",
          "questionType": "material",
          "homeworkOrder": 2,
          "homeworkScore": 30,
          "subs": [
            {
              "subId": 6001,
              "questionType": "single_choice",
              "homeworkScore": 12
            },
            {
              "subId": 6033,
              "questionType": "essay",
              "homeworkScore": 8
            }
          ]
        }
      ]
    }
  }
}
```

**3）最终提交（isFinalSubmit=true）**

> 建议把本次尝试中所有题目的最终答案带上，便于后端一次性合并。

```json
POST /api/course/front/homeworks/10086/submissions
{
  "courseId": 888,
  "catalogId": 20001,
  "submissionId": 501,
  "isFinalSubmit": true,
  "answers": [
    {
      "questionId": 9001,
      "timeUsed": 50,
      "answer": {
        "choiceData": {
          "options": [
            { "optionKey": "A", "value": false },
            { "optionKey": "B", "value": true }
          ]
        }
      }
    },
    {
      "questionId": 9005,
      "timeUsed": 300,
      "answer": {
        "essayData": {
          "value": "导数表示函数在某点的变化率"
        }
      }
    },
    {
      "questionId": 5030,
      "timeUsed": 420,
      "answer": {
        "subs": [
          {
            "subId": 6001,
            "blankSubs": [
              { "subId": 70011, "value": "lim" },
              { "subId": 70012, "value": "x->0" },
              { "subId": 70013, "value": "sin x / x" }
            ]
          },
          {
            "subId": 6033,
            "essayData": {
              "value": "对材料的分析……"
            }
          }
        ]
      }
    }
  ]
}
```

#### `answer` 结构约定

`answer` 与「作业与题目 API」中的题目结构保持同构：根节点对应 `questions[]`，`subs` 对应 `questions[].subs[]`，`fillData` / `choiceData` 等节点与题目里的字段一一对应。由于题型信息可由后端通过 `questionId / subId / blankId` 反查，不需要在报文里重复传 `questionType`。通用 Schema 如下：

```
answer := {
  "choiceData": {                          // 对应题目中的 choiceData
    "options": [
      { "optionKey": "A", "value": false },
      { "optionKey": "B", "value": true }
    ]
  },
  "trueFalseData": {                       // 判断题沿用 trueFalseData
    "value": true
  },
  "fillData": {                            // 对应 questions[].fillData
    "fillBlanks": [
      { "blankId": 3011, "value": "lim" }
    ]
  },
  "essayData": {                           // 对应问答题数据结构
    "value": "主观题作答"
  },
  "subs": [                                // 对应材料题/复合题的子题
    {
      "subId": 6001,
      "choiceData": null,
      "fillData": { ... },
      "essayData": null,
      "blankSubs": [
        { "subId": 70011, "value": "x->0" }
      ],
      "subs": [ ... ]                      // 可继续递归
    }
  ]
}
```

字段说明：

- `choiceData.options[].value`：单选 / 多选题勾选状态，`optionKey` 必须与题目定义一致；可只返回被选中的选项，也可返回完整选项集合。  
- `trueFalseData.value`：判断题所选真假值，布尔含义与题型保持一致。  
- `fillData.fillBlanks[].value`：填空题的作答文本；`blankId` 必须对应题目定义。  
- `blankSubs[].value`：当材料题的子题继续包含填空点时使用，`subId` 对应题库中的 `blankSubs[].subId`。  
- `essayData.value`：主观题正文，可按需存富文本。  
- `subs[].subId`：必须与 `questions[].subs[].subId` 对齐，`subs[]` 内部再次复用同一 schema（包含 `choiceData`、`fillData`、`essayData` 等）。  

常见题型提示：

| 题型 | 关键字段 |
| --- | --- |
| 单选 / 多选 | `choiceData.options[].value=true` 的项对应所选答案 |
| 判断 | `trueFalseData.value` |
| 填空 | `fillData.fillBlanks[].value`（或子题里的 `blankSubs[].value`） |
| 主观题 / 论述 | `essayData.value` |
| 材料 / 复合题 | `subs` 数组中依次填写所有子题的 `answer` |
| 复合 + 填空/编程 | 在对应 `subId` 的节点继续填写 `fillData` / `blankSubs` |

> `timeUsed` 仍位于 `answers[].timeUsed`，不放入 `answer`。所有 ID（`questionId`、`subId`、`blankId`）必须与作业/题目接口返回值保持一致，以便后端精准落库。

#### 响应字段

接口返回最小必要信息，便于前端继续后续流程，详细统计可通过“提交详情”或查询接口获取：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| submissionId | Long | 新建/更新后的提交 ID（保存/提交/批阅均需此 ID） |
| attemptNumber | Integer | 第几次尝试，后端自增 |
| homeworkStructure | Object | 仅“开始作答”调用返回，结构与《作业与题目 API→获取作业详情》一致，用于保证前端拿到最新题面 |

> `homeworkStructure` 仅在 `isFinalSubmit=false` 且创建 / 重开答题时返回；后续草稿/最终提交阶段可直接使用首次返回的结构。  
> 若需要查看总分、起止时间、reviewMode 等信息，可在提交完成后调用“获取提交详情”接口或后台查询接口获取，避免在提交时返回过多数据。

#### 快照结构约定

- 统一 Schema：`{ "meta": { ...题干/结构... }, "answers": { ...学生作答... }, "review": { ...批阅信息... } }`。  
- `homeworkSnapshot.meta` 保存整份作业的目录、题目顺序与分值；`homeworkSnapshot.answers` 以 `questionId` 为 key，记录该题对应的 `answer`、`timeUsed` 等；`homeworkSnapshot.review` 保存整份作业的总分、评语等聚合信息。  
- `questionSnapshot.meta` 是单题题干/选项/材料内容，`questionSnapshot.answers`（可包含 `answer`、`autoReviewData` 等）写入学生作答，`questionSnapshot.review` 则记录该题批阅结果。  
- 后端在“开始作答”时只初始化 `meta`，之后的保存/提交仅 merge `answers`、`review` 区域，确保题面快照不可被前端篡改。

---

### 2.2 获取学生提交详情

- **接口地址**：`GET /api/course/submissions/{submissionId}`
- **接口描述**：批阅入口或学习端查看单次作答详情时调用，返回整份作业结构快照 + 学生作答（参考“作业与题目 API”中的作业详情结构）。供“按人批阅”“按题批阅”“作答回放”共用。

#### 请求参数

| 参数名 | 类型 | 位置 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| submissionId | Long | Path | 是 | 提交 ID（`airp_eval_submission.submission_id`） |

#### 响应结构

```json
GET /api/course/submissions/501
{
  "code": 200,
  "message": "OK",
  "data": {
    "submission": {
      "submissionId": 501,
      "homeworkId": 10086,
      "homeworkTitle": "第1章课后作业",
      "courseId": 888,
      "catalogId": 20001,
      "studentId": "stu_001",
      "studentName": "李同学",
      "attemptNumber": 1,
      "submissionStatus": 2,
      "reviewStatus": 1,
      "startTime": "2025-03-01 09:00:00",
      "submitTime": "2025-03-01 09:30:00",
      "totalScore": 78.5,
      "objectiveScore": 40,
      "subjectiveScore": 38.5,
      "timeUsed": 1800
    },
    "homeworkSnapshot": {
      "meta": {
        "homeworkId": 10086,
        "homeworkTitle": "第1章课后作业",
        "catalogPath": "第1章>1.1函数与极限",
        "totalScore": 100,
        "questions": [
          {
            "questionId": 9001,
            "questionTitle": "选择题-函数极限",
            "questionType": "single_choice",
            "homeworkOrder": 1,
            "homeworkScore": 10,
            "choiceData": {
              "options": [
                { "optionKey": "A", "optionContent": "导数" },
                { "optionKey": "B", "optionContent": "极限" }
              ]
            }
          },
          {
            "questionId": 9005,
            "questionTitle": "简答题-导数意义",
            "questionType": "essay",
            "homeworkOrder": 2,
            "homeworkScore": 20,
            "essayData": {
              "gradingStandards": [
                { "standardContent": "概念描述", "standardScore": 10 },
                { "standardContent": "举例说明", "standardScore": 10 }
              ]
            }
          }
        ]
      },
      "answers": [
        {
          "questionId": 9001,
          "timeUsed": 35,
          "answer": {
            "choiceData": {
              "options": [
                { "optionKey": "A", "value": false },
                { "optionKey": "B", "value": true }
              ]
            }
          }
        },
        {
          "questionId": 9005,
          "timeUsed": 180,
          "answer": {
            "essayData": {
              "value": "导数表示函数在某点的变化率"
            }
          }
        }
      ],
      "review": {
        "summary": {
          "gradedQuestionCount": 5,
          "objectiveScore": 40,
          "subjectiveScore": 38.5,
          "reviewScore": 78.5,
          "reviewComment": "整体表现良好"
        },
        "questions": [
          {
            "questionId": 9001,
            "reviewScore": 10,
            "reviewComment": "选择题正确",
            "reviewSource": 2
          },
          {
            "questionId": 9005,
            "reviewScore": 15,
            "reviewComment": "论述较完整",
            "reviewSource": 1
          },
          {
            "questionId": 5030,
            "reviewScore": 25,
            "subs": [
              {
                "subId": 6001,
                "reviewScore": 12,
                "reviewComment": "材料子题一：选择题批阅完成",
                "reviewSource": 1
              },
              {
                "subId": 6034,
                "reviewScore": 13,
                "blankSubs": [
                  {
                    "subId": 70401,
                    "reviewScore": 7,
                    "reviewComment": "填空1正确",
                    "reviewSource": 2
                  },
                  {
                    "subId": 70402,
                    "reviewScore": 6,
                    "reviewComment": "填空2略有偏差",
                    "reviewSource": 1
                  }
                ]
              }
            ]
          }
        ]
      }
    }
  }
}
```

#### 字段说明

- `submission`：与 `airp_eval_submission` 字段保持一致，建议包含 `homeworkTitle` 便于前端展示。  
- `homeworkSnapshot.meta.questions`：结构同“作业与题目 API”中的作业详情 `questions[]`，包含题目标题、题型、子题结构、分值等。  
- `homeworkSnapshot.answers.{questionId}`：该题的作答数据，沿用前述 `answer` Schema，并额外返回 `timeUsed` 等作答信息（不混入批阅字段）。  
- `homeworkSnapshot.review`：整份作业层面的批阅数据，包含 `summary`（总评、得分、批阅进度）以及 `questions`（结构与批阅接口 `questions[]` / `subs` / `blankSubs` 完全一致，用于记录 `reviewScore`、`reviewComment`、`reviewSource` 等信息，其中 `reviewSource` 采用数值枚举：1=手动批阅，2=AI/自动批阅）。  

---

## 3. 分组维度批阅接口

> 入口流程：先选定作业 `homeworkId`，可再选分组 `groupId`（教学班/学习小组）。随后可切换“按人批阅”或“按题批阅”标签，调用下述两个分页接口。

### 3.1 获取按人批阅列表

- **接口地址**：`GET /api/course/courses/{courseId}/homeworks/{homeworkId}/groups/{groupId}/review/by-student`
- **接口描述**：按分组返回学生批阅列表，列头包含"姓名 / 成绩 / 状态 / 最近提交时间"，并附带统计摘要（全部人数、已提交人数、未提交人数）。

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| courseId | Long | 是 | 课程 ID（用于确定学生分组范围） |
| homeworkId | Long | 是 | 作业 ID |
| groupId | Long | 否 | 分组 ID；`0` 或缺省表示课程下全部学生 |
| submissionStatus | Integer | 否 | 过滤提交状态（1 进行中 / 2 已提交 / 4 已超时等） |
| reviewStatus | Integer | 否 | 过滤批阅状态（0 未批 / 1 批阅中 / 2 已批）。注意：此过滤仅针对已提交的学生，未提交的学生（`reviewStatus` 为 `null`）需要通过其他方式筛选 |
| keyword | String | 否 | 姓名/学号模糊匹配 |
| page | Integer | 否 | 页码，默认 1 |
| size | Integer | 否 | 每页条数，默认 20 |

#### 响应结构

```json
{
  "code": 200,
  "message": "OK",
  "data": {
    "summary": {
      "totalStudents": 60,
      "submittedCount": 48,
      "unsubmittedCount": 12
    },
    "items": [
      {
        "studentId": "stu_001",
        "studentName": "李同学",
        "submissionId": 501,
        "attemptNumber": 1,
        "score": 78.5,
        "reviewStatus": 1,
        "lastSubmitTime": "2025-03-01 09:30:00"
      },
      {
        "studentId": "stu_002",
        "studentName": "王同学",
        "submissionId": null,
        "attemptNumber": null,
        "score": null,
        "reviewStatus": null,
        "lastSubmitTime": null
      }
    ],
    "page": 1,
    "size": 20,
    "total": 60
  }
}
```

#### 字段说明

- `summary.totalStudents`：当前作业 + 分组范围内的学生总人数。  
- `summary.submittedCount`：已提交且未放弃/超时的学生数量。  
- `summary.unsubmittedCount`：尚未提交的人数（=total-submittedCount）。  
- `items[].score`：按总分展示，可映射 `airp_eval_submission.total_score`。  
- `items[].reviewStatus`：批阅状态，可据此组合出"状态"列。取值说明：
  - `null`：未提交（`submissionId` 也为 `null`）
  - `0`：已提交但未批阅
  - `1`：批阅中
  - `2`：已批阅
- `items[].lastSubmitTime`：用于"最近提交时间"，若未提交可返回 `null`。

---

### 3.2 获取按题批阅列表

- **接口地址**：`GET /api/course/courses/{courseId}/homeworks/{homeworkId}/groups/{groupId}/review/by-question`
- **接口描述**：按分组返回题目批阅列表，列头包含"题目名称 / 题目类型 / 平均得分 / 状态 / 提交数量 / 最近提交时间"。适用于按题批阅入口。

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| courseId | Long | 是 | 课程 ID（用于确定学生分组范围） |
| homeworkId | Long | 是 | 作业 ID |
| groupId | Long | 否 | 分组 ID，`0` 或缺省表示全量 |
| questionType | String | 否 | 题型过滤（single_choice、fill、essay 等） |
| reviewStatus | Integer | 否 | 题目维度批阅状态（0 未批 1 批阅中 2 已完成） |
| page | Integer | 否 | 页码，默认 1 |
| size | Integer | 否 | 每页条数，默认 20 |

#### 响应结构

```json
{
  "code": 200,
  "message": "OK",
  "data": {
    "items": [
      {
        "questionId": 9001,
        "questionTitle": "第1题·函数极限",
        "questionType": "single_choice",
        "avgScore": 7.8,
        "submissionCount": 52,
        "reviewStatus": 1,
        "lastSubmitTime": "2025-03-01 09:45:00"
      }
    ],
    "page": 1,
    "size": 20,
    "total": 15
  }
}
```

#### 字段说明

- `avgScore`：该题在所选学生范围内的平均得分。  
- `submissionCount`：提交该题的作答次数（学生 × 尝试），可结合 group 过滤。  
- `reviewStatus`：题目维度批阅状态；用于列表“状态”列。  
- `lastSubmitTime`：该题最近一次提交时间，用于“最近提交”列。  
- 如需更多指标（如正确率、客观题命中率），可扩展字段保持在 `items[]` 中。

---

## 4. 批阅接口

### 4.1 按学生批阅（整份作业）

- **接口地址**：`POST /api/course/submissions/{submissionId}/review`
- **接口描述**：对单个学生的一次提交进行批阅，结构与“学生提交详情”或《作业与题目 API》中的题目结构保持一致。前端通常先调用“获取学生提交详情”获取题面与作答，再根据评分结果构建本接口的请求体一次性提交。写入后需同步更新 `airp_eval_answer`、`airp_eval_submission` 的得分与状态。
- **幂等说明**：以 `submissionId + questionId + subId` 组合作为幂等键，多次提交会覆盖最新评分。

#### 请求参数

| 参数名 | 类型 | 位置 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| submissionId | Long | Path | 是 | 提交 ID |
| reviewComment | String | Body | 否 | 整份作业批阅评语 |
| questions | Array | Body | 是 | 题目批阅结果数组，结构与“作业与题目 API→修改作业”的 `questions[]` / `subs` / `blankSubs` 完全一致 |

`questions` 元素（支持嵌套 `subs` / `blankSubs`，字段命名参考“作业与题目 API”中的 `reviewScore` / `reviewComment` 约定）：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| questionId | Long | 是 | 题目 ID（对应作业中的 `questions[].questionId`） |
| subId | Long | 否 | 子题/空位 ID，若批阅材料题子题或填空空位需填写 |
| reviewScore | Decimal | 是 | 本题/子题得分 |
| reviewComment | String | 否 | 题目/子题批阅评语 |
| isCorrect | Boolean | 否 | 客观题判定（单选、多选、判断等） |
| reviewSource | Integer | 否（1=手动批阅，2=AI/自动批阅，默认 1） | 批阅来源标识 |
| subs | Array | 否 | 材料题子题的批阅数组，结构同 `questions` |
| blankSubs | Array | 否 | 填空子项批阅数组，结构与“修改作业”中的 `blankSubs` 相同（仅包含 `subId`、`reviewScore`、`reviewComment` 等） |

#### 请求示例

**普通题目示例**

```json
POST /api/course/submissions/501/review
{
  "questions": [
    {
      "questionId": 9001,
      "reviewScore": 10,
      "isCorrect": true,
      "reviewSource": 2
    },
    {
      "questionId": 9005,
      "reviewScore": 15,
      "reviewComment": "论述较完整",
      "reviewSource": 1
    }
  ]
}
```

**包含材料题和填空题的示例**

```json
POST /api/course/submissions/501/review
{
  "reviewComment": "整体表现良好，主观题注意举例说明",
  "questions": [
    {
      "questionId": 5030,
      "reviewScore": 28,
      "reviewSource": 1,
      "subs": [
        {
          "subId": 6001,
          "reviewScore": 12,
          "reviewComment": "材料子题一：选择题批阅完成",
          "reviewSource": 1
        },
        {
          "subId": 6032,
          "reviewScore": 6,
          "reviewComment": "材料子题二：判断题作答有误",
          "isCorrect": false,
          "reviewSource": 1
        },
        {
          "subId": 6033,
          "reviewScore": 10,
          "blankSubs": [
            {
              "subId": 70401,
              "reviewScore": 6,
              "reviewComment": "填空1正确",
              "reviewSource": 2
            },
            {
              "subId": 70402,
              "reviewScore": 4,
              "reviewComment": "填空2略有偏差",
              "reviewSource": 1
            }
          ]
        }
      ]
    }
  ]
}
```

**包含材料题（含填空子题）示例**

```json
POST /api/course/submissions/501/review
{
  "questions": [
    {
      "questionId": 5030,
      "reviewScore": 30,
      "reviewSource": 1,
      "subs": [
        {
          "subId": 6031,
          "reviewScore": 12,
          "reviewComment": "材料子题一：选择题作答正确",
          "reviewSource": 1
        },
        {
          "subId": 6033,
          "reviewScore": 8,
          "reviewComment": "材料子题二：问答题建议补充实例",
          "reviewSource": 1
        },
        {
          "subId": 6034,
          "reviewScore": 10,
          "reviewComment": "材料子题三：含填空子题",
          "subs": [
            {
              "subId": 6034_1,
              "reviewScore": 5,
              "reviewComment": "嵌套子题：问答部分",
              "reviewSource": 1
            }
          ],
          "blankSubs": [
            {
              "subId": 70401,
              "reviewScore": 3,
              "reviewComment": "空位A作答精准",
              "reviewSource": 2
            },
            {
              "subId": 70402,
              "reviewScore": 2,
              "reviewComment": "空位B略有偏差",
              "reviewSource": 1
            }
          ]
        }
      ]
    }
  ]
}
```

#### 响应用例

```json
{
  "code": 200,
  "message": "批阅成功",
  "data": {
    "updatedQuestions": 1,
    "submission": {
      "submissionId": 501,
      "reviewStatus": 2,
      "reviewTime": "2025-03-02 10:15:30",
      "totalScore": 88.5,
      "objectiveScore": 40.0,
      "subjectiveScore": 48.5
    }
  }
}
```

---

本接口文档将随需求迭代持续更新，如需新增接口请保持以上格式。***

