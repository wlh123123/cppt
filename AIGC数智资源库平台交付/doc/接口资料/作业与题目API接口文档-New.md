# 作业与题目 API 接口文档

## 接口索引

### 1. 作业管理（/api/evaluate/homeworks）
- GET    /api/evaluate/homeworks                    # 查询作业列表（分页）
- GET    /api/evaluate/homeworks/{homeworkId}       # 获取作业详情
- GET    /api/evaluate/homeworks/{homeworkId}/references  # 获取作业引用详情
- POST   /api/evaluate/homeworks                    # 新增作业
- PUT    /api/evaluate/homeworks/{homeworkId}       # 修改作业
- DELETE /api/evaluate/homeworks          # 批量删除作业
- POST   /api/evaluate/homeworks/copy     # 批量移动/复制作业到分组

### 2. 作业分组管理（/api/evaluate/homeworks/categories）
- GET    /api/evaluate/homeworks/categories                  获取分组数据
- POST   /api/evaluate/homeworks/categories                  创建分组
- PUT    /api/evaluate/homeworks/categories/{categoryId}        修改分组
- DELETE /api/evaluate/homeworks/categories                  删除分组（批量）

### 3. 题目管理（/api/evaluate/questions）
- GET    /api/evaluate/questions                    # 获取题目列表（分页）
- POST   /api/evaluate/questions                    # 创建题目
- PUT    /api/evaluate/questions/{questionId}       # 更新题目(不支持改题型)
- GET    /api/evaluate/questions/{questionId}       # 获取题目详情
- GET    /api/evaluate/questions/{questionId}/references  # 获取题目引用详情
- DELETE /api/evaluate/questions          # 批量删除题目
- POST   /api/evaluate/questions/copy     # 批量移动/复制题目到分组
- POST   /api/evaluate/questions/statistics  根据分组获取各题型数量
- POST   /api/evaluate/questions/random              # 根据条件抽题

### 4. 题目分组管理（/api/evaluate/questions/categories）
- GET    /api/evaluate/questions/categories                获取分组数据
- POST   /api/evaluate/questions/categories                创建分组
- PUT    /api/evaluate/questions/categories/{categoryId}      修改分组
- DELETE /api/evaluate/questions/categories               删除分组（批量）

---

## 接口详细说明

### 1. 作业管理

#### 1.1 查询作业列表
- 接口: GET /api/evaluate/homeworks

请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| categoryId | Long | 否 | 分组ID | 1001 |
| child | Boolean | 否 | 是否包含子分组，默认true。true=递归查询当前分组及其所有子分组的作业，false=只查询当前分组的作业 | true |
| page | Integer | 否 | 页码，默认1 | 1 |
| size | Integer | 否 | 每页大小，默认20 | 20 |
| keyword | String | 否 | 关键词 | "函数" |
| sortField | String | 否 | 排序字段 | "createTime" |
| sortOrder | Integer | 否 | 排序方向：0=升序，1=降序 | 1 |

**child 参数说明**：
- 当 `categoryId` 不为空时生效
- 默认值为 `true`（不传该参数时等同于 `child=true`）
- `child=true`：递归查询指定分组及其所有子分组下的作业
- `child=false`：只查询指定分组下的作业（不包含子分组）

请求示例

```
# 默认包含子分组（递归查询）
GET /api/evaluate/homeworks?categoryId=1001&keyword=函数&page=1&size=20&sortField=createTime&sortOrder=1

# 显式指定包含子分组
GET /api/evaluate/homeworks?categoryId=1001&child=true&keyword=函数&page=1&size=20&sortField=createTime&sortOrder=1

# 只查询当前分组（不包含子分组）
GET /api/evaluate/homeworks?categoryId=1001&child=false&keyword=函数&page=1&size=20&sortField=createTime&sortOrder=1
```

返回参数

| 字段 | 类型 | 说明 | 示例值 |
|------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "查询成功" |
| data | Object | 响应数据 | - |
| data.items | Array | 作业列表数组 | - |
| data.items[].homeworkId | Long | 作业ID | 1 |
| data.items[].homeworkTitle | String | 作业名称 | "函数与极限作业" |
| data.items[].questionCount | Integer | 题目数量 | 10 |
| data.items[].totalScore | Decimal | 总分 | 100.0 |
| data.items[].referenceStatus | Integer | 引用状态（0=未引用，1=已引用） | 1 |
| data.items[].referenceCount | Integer | 引用数量 | 3 |
| data.items[].categoryId | Long | 分组ID | 1001 |
| data.items[].categoryName | String | 分组名称 | "第一章" |
| data.items[].createBy | Object | 创建人信息 | - |
| data.items[].createBy.userId | String | 用户ID | "1" |
| data.items[].createBy.userName | String | 用户名 | "张三" |
| data.items[].createBy.avatar | String | 头像 | "/uploads/avatar/zhang.jpg" |
| data.items[].updateBy | Object | 修改人信息 | - |
| data.items[].updateBy.userId | String | 用户ID | "1" |
| data.items[].updateBy.userName | String | 用户名 | "李四" |
| data.items[].updateBy.avatar | String | 头像 | "/uploads/avatar/li.jpg" |
| data.total | Long | 总记录数 | 100 |
| data.page | Integer | 当前页码 | 1 |
| data.pageSize | Integer | 每页大小 | 20 |
| data.totalPages | Integer | 总页数 | 5 |

响应示例

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "items": [
    {
      "homeworkId": 1,
      "homeworkTitle": "函数与极限作业",
      "questionCount": 10,
        "totalScore": 100.0,
        "referenceStatus": 1,
        "referenceCount": 3,
        "categoryId": 1001,
        "categoryName": "第一章",
        "createBy": {
          "userId": "1",
          "userName": "张三",
          "avatar": "/uploads/avatar/zhang.jpg"
        },
        "updateBy": {
          "userId": "2",
          "userName": "李四",
          "avatar": "/uploads/avatar/li.jpg"
        }
      }
    ],
    "total": 100,
    "page": 1,
    "pageSize": 20,
    "totalPages": 5
  }
}
```

#### 1.2 获取作业详情
- 接口: GET /api/evaluate/homeworks/{homeworkId}

请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| homeworkId | Long | 是 | 作业ID | 1 |

返回参数

**说明**：返回作业关联的题目列表，包含题目基本信息和题目详细信息。对于材料题和填空题，除了题目本身在作业中的分值和排序外，还包含子项（材料题的子题、填空题的空位）在作业中的分值和排序。

| 字段 | 类型 | 说明 | 示例值 |
|------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "获取成功" |
| data | Object | 响应数据 | - |
| data.homeworkId | Long | 作业ID | 1 |
| data.homeworkTitle | String | 作业名称 | "函数与极限作业" |
| data.homeworkContent | String | 作业描述 | "第1章练习" |
| data.totalScore | Decimal | 作业总分 | 100.0 |
| data.questions | Array | 题目列表（按顺序） | - |
| data.questions[].questionId | Long | 题目ID | 101 |
| data.questions[].questionTitle | String | 题目标题 | "极限的概念" |
| data.questions[].questionContent | String | 题目内容（富文本） | "以下关于极限的说法正确的是？" |
| data.questions[].questionType | String | 题型 | "single_choice" |
| data.questions[].difficulty | Integer | 难度（0=简单，1=适中，2=难，3=不限） | 1 |
| data.questions[].totalScore | Decimal | 题目总分 | 10.0 |
| data.questions[].analysisContent | String | 解析内容（富文本） | "选A，因为……" |
| data.questions[].homeworkOrder | Integer | 题目在作业中的顺序 | 1 |
| data.questions[].homeworkScore | Decimal | 题目在作业中的分值 | 10.0 |
| data.questions[].isRequired | Boolean | 是否必答题 | true |
| data.questions[].trueFalseData | Object | 判断题数据 | - |
| data.questions[].choiceData | Object | 选择题数据 | - |
| data.questions[].fillData | Object | 填空题数据（包含空位在作业中的分值和排序） | - |
| data.questions[].fillData.fillBlanks | Array | 填空题空位列表 | - |
| data.questions[].fillData.fillBlanks[].blankId | Long | 空位ID | 3011 |
| data.questions[].fillData.fillBlanks[].blankName | String | 空位名称 | "空位1" |
| data.questions[].fillData.fillBlanks[].blankScore | Decimal | 空位默认分值 | 5.0 |
| data.questions[].fillData.fillBlanks[].scoringMode | Integer | 空位评分模式（0=完全匹配，1=酌情给分） | 0 |
| data.questions[].fillData.fillBlanks[].sortOrder | Integer | 空位在题目中的顺序 | 0 |
| data.questions[].fillData.fillBlanks[].homeworkOrder | Integer | 空位在作业中的顺序 | 1 |
| data.questions[].fillData.fillBlanks[].homeworkScore | Decimal | 空位在作业中的分值 | 10.0 |
| data.questions[].essayData | Object | 问答题数据 | - |
| data.questions[].materialData | Object | 材料题数据（包含材料题下子题在作业中的详细信息） | - |
| data.questions[].materialData.subQuestions | Array | 材料题子题列表（同顶层 questions[] 的题目结构） | - |

**题型数据对象说明**：
- 基础题型（判断题、选择题、问答题）：与"创建题目"接口结构相同，根据 `questionType` 返回对应的数据对象，其他对象为 `null`。
- **材料题（material）**：`materialData` 中的 `subQuestions` 数组返回与顶层 `questions[]` 相同结构的子题信息（包含题目基本信息、题型数据、子题在作业中的顺序与分值）。
- **填空题（fill）**：`fillData` 中的 `fillBlanks` 数组，除了题目本身的空位信息，还包含每个空位在作业中的分值和排序信息。

响应示例

```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "homeworkId": 1,
    "homeworkTitle": "函数与极限作业",
    "homeworkContent": "第1章练习",
    "totalScore": 100.0,
    "questions": [
      {
        "questionId": 101,
        "questionTitle": "极限的概念",
        "questionType": "single_choice",
        "difficulty": 1,
        "homeworkOrder": 1,
        "homeworkScore": 10.0,
        "isRequired": true,
        "trueFalseData": null,
        "choiceData": {
          "options": [
            {
              "optionKey": "A",
              "optionContent": "导数",
              "isCorrect": true,
              "sortOrder": 0
            },
            {
              "optionKey": "B",
              "optionContent": "积分",
              "isCorrect": false,
              "sortOrder": 1
            }
          ]
        },
        "fillData": {
          "fillBlanks": [
            {
              "blankId": 3011,
              "blankName": "空位1",
              "blankScore": 5.0,
              "scoringMode": 0,
              "sortOrder": 0,
              "homeworkOrder": 1,
              "homeworkScore": 10.0,
              "answers": [
                {
                  "referenceAnswer": "1",
                  "creditPercentage": 100,
                  "sortOrder": 0
                }
              ]
            },
            {
              "blankId": 3012,
              "blankName": "空位2",
              "blankScore": 5.0,
              "scoringMode": 0,
              "sortOrder": 1,
              "homeworkOrder": 2,
              "homeworkScore": 10.0,
              "answers": [
                {
                  "referenceAnswer": "1",
                  "creditPercentage": 100,
                  "sortOrder": 0
                }
              ]
            }
          ],
          "fillSettings": {
            "caseInsensitive": true,
            "ignoreSymbol": false,
            "ignoreAnswerOrder": false
          }
        },
        "essayData": null,
        "materialData": {
          "subQuestions": [
            {
              "questionId": 201,
              "questionTitle": "材料题子题一：函数极限判断",
              "questionType": "single_choice",
              "difficulty": 1,
              "homeworkOrder": 1,
              "homeworkScore": 10.0,
              "isRequired": true,
              "trueFalseData": null,
              "choiceData": {
                "options": [
                  {
                    "optionKey": "A",
                    "optionContent": "极限存在且为0",
                    "isCorrect": true,
                    "sortOrder": 0
                  },
                  {
                    "optionKey": "B",
                    "optionContent": "极限不存在",
                    "isCorrect": false,
                    "sortOrder": 1
                  }
                ]
              },
              "fillData": null,
              "essayData": null,
              "materialData": null
            },
            {
              "questionId": 202,
              "questionTitle": "材料题子题二：函数连续性分析",
              "questionType": "judge",
              "difficulty": 1,
              "homeworkOrder": 2,
              "homeworkScore": 10.0,
              "isRequired": true,
              "trueFalseData": {
                "isCorrect": true
              },
              "choiceData": null,
              "fillData": null,
              "essayData": null,
              "materialData": null
            },
            {
              "questionId": 203,
              "questionTitle": "材料题子题三：求导与应用",
              "questionType": "essay",
              "difficulty": 2,
              "homeworkOrder": 3,
              "homeworkScore": 10.0,
              "isRequired": true,
              "trueFalseData": null,
              "choiceData": null,
              "fillData": null,
              "essayData": {
                "referenceAnswer": "先求导，再代入临界点求值...",
                "gradingStandards": [
                  {
                    "standardContent": "步骤完整",
                    "standardScore": 5.0,
                    "sortOrder": 0
                  },
                  {
                    "standardContent": "结果正确",
                    "standardScore": 5.0,
                    "sortOrder": 1
                  }
                ]
              },
              "materialData": null
            },
            {
              "questionId": 204,
              "questionTitle": "材料题子题四：极限填空",
              "questionType": "fill",
              "difficulty": 2,
              "homeworkOrder": 4,
              "homeworkScore": 5.0,
              "isRequired": true,
              "trueFalseData": null,
              "choiceData": null,
              "blankSubs": [
                {
                  "subId": 4011,
                  "homeworkOrder": 1,
                  "homeworkScore": 3.0,
                  "blankName": "空位A"
                },
                {
                  "subId": 4012,
                  "homeworkOrder": 2,
                  "homeworkScore": 2.0,
                  "blankName": "空位B"
                }
              ],
              "essayData": null,
              "materialData": null
            }
          ]
        }
      },
      {
        "questionId": 102,
        "questionTitle": "论述微积分的发展历史",
        "questionType": "essay",
        "difficulty": 2,
        "homeworkOrder": 2,
        "homeworkScore": 20.0,
        "isRequired": true,
        "trueFalseData": null,
        "choiceData": null,
        "fillData": null,
        "essayData": {
          "referenceAnswer": "微积分起源于17世纪...",
          "gradingStandards": [
            {
              "standardContent": "论述完整性",
              "standardScore": 10.0,
              "sortOrder": 0
            },
            {
              "standardContent": "论述准确性",
              "standardScore": 10.0,
              "sortOrder": 1
            }
          ]
        },
        "materialData": null
      },
      {
        "questionId": 103,
        "questionTitle": "微积分综合题",
        "questionType": "material",
        "difficulty": 2,
        "homeworkOrder": 3,
        "homeworkScore": 30.0,
        "isRequired": true,
        "trueFalseData": null,
        "choiceData": null,
        "fillData": null,
        "essayData": null,
        "materialData": {
          "subQuestionIds": [201, 202, 203],
          "subQuestions": [
            {
              "subQuestionId": 201,
              "questionTitle": "材料题子题一：函数极限判断",
              "questionType": "single_choice",
              "homeworkOrder": 1,
              "homeworkScore": 10.0
            },
            {
              "subQuestionId": 202,
              "questionTitle": "材料题子题二：函数连续性分析",
              "questionType": "judge",
              "homeworkOrder": 2,
              "homeworkScore": 10.0
            },
            {
              "subQuestionId": 203,
              "questionTitle": "材料题子题三：求导与应用",
              "questionType": "essay",
              "homeworkOrder": 3,
              "homeworkScore": 10.0
            }
          ]
        }
      },
      {
        "questionId": 104,
        "questionTitle": "极限的计算",
        "questionType": "fill",
        "difficulty": 2,
        "homeworkOrder": 4,
        "homeworkScore": 20.0,
        "isRequired": true,
        "trueFalseData": null,
        "choiceData": null,
        "fillData": {
          "fillBlanks": [
            {
              "blankName": "空位1",
              "blankScore": 5.0,
              "scoringMode": 0,
              "sortOrder": 0,
              "homeworkOrder": 1,
              "homeworkScore": 10.0,
              "answers": [
                {
                  "referenceAnswer": "1",
                  "creditPercentage": 100,
                  "sortOrder": 0
                }
              ]
            },
            {
              "blankName": "空位2",
              "blankScore": 5.0,
              "scoringMode": 0,
              "sortOrder": 1,
              "homeworkOrder": 2,
              "homeworkScore": 10.0,
              "answers": [
                {
                  "referenceAnswer": "1",
                  "creditPercentage": 100,
                  "sortOrder": 0
                }
              ]
            }
          ],
          "fillSettings": {
            "caseInsensitive": true,
            "ignoreSymbol": false,
            "ignoreAnswerOrder": false
          }
        },
        "essayData": null,
        "materialData": null
      }
    ]
  }
}
```

#### 1.3 获取作业引用详情
- 接口: GET /api/evaluate/homeworks/{homeworkId}/references

请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| homeworkId | Long | 是 | 作业ID | 1 |

返回参数

| 字段 | 类型 | 说明 | 示例值 |
|------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "获取成功" |
| data | Array | 引用该作业的课程列表 | - |
| data[].courseId | Long | 课程ID | 1 |
| data[].courseName | String | 课程名称 | "高等数学" |
| data[].createBy | Object | 创建人信息 | - |
| data[].createBy.userId | String | 用户ID | "1" |
| data[].createBy.userName | String | 用户名 | "张三" |
| data[].createBy.avatar | String | 头像 | "/uploads/avatar/zhang.jpg" |
| data[].updateBy | Object | 修改人信息 | - |
| data[].updateBy.userId | String | 用户ID | "1" |
| data[].updateBy.userName | String | 用户名 | "李四" |
| data[].updateBy.avatar | String | 头像 | "/uploads/avatar/li.jpg" |

响应示例

```json
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "courseId": 1,
      "courseName": "高等数学",
      "createBy": {
        "userId": "1",
        "userName": "张三",
        "avatar": "/uploads/avatar/zhang.jpg"
      },
      "updateBy": {
        "userId": "2",
        "userName": "李四",
        "avatar": "/uploads/avatar/li.jpg"
      }
    }
  ]
}
```

#### 1.4 新增作业
- 接口: POST /api/evaluate/homeworks

请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| homeworkTitle | String | 是 | 作业名称 | "函数与极限作业" |
| categoryId | Long | 是 | 分组ID | 1001 |
| homeworkContent | String | 否 | 作业说明 | "第1章练习" |
| totalScore | Decimal | 是 | 总分 | 100.0 |

请求示例

```json
POST /api/evaluate/homeworks
Content-Type: application/json

{
  "homeworkTitle": "函数与极限作业",
  "categoryId": 1001,
  "homeworkContent": "第1章练习",
  "totalScore": 100.0
}
```

响应示例

```json
{
  "code": 200,
  "message": "新增作业成功",
  "data": {
    "homeworkId": 1
  }
}
```

#### 1.5 修改作业
- 接口: PUT /api/evaluate/homeworks/{homeworkId}

**说明**：修改作业信息并设置作业包含的题目列表。提交后会替换原有题目列表。对于材料题和填空题，除了设置题目本身在作业中的分值和排序外，还可以设置子项（材料题的子题、填空题的空位）在作业中的分值和排序。

路径参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| homeworkId | Long | 是 | 作业ID | 1 |

请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| homeworkTitle | String | 否 | 作业名称 | "函数与极限作业" |
| categoryId | Long | 否 | 分组ID | 1001 |
| homeworkContent | String | 否 | 作业说明 | "第1章练习" |
| totalScore | Decimal | 否 | 总分 | 100.0 |
| questions | Array | 否 | 题目列表 | - |
| questions[].questionId | Long | 是 | 题目ID | 101 |
| questions[].homeworkOrder | Integer | 是 | 题目在作业中的顺序 | 1 |
| questions[].homeworkScore | Decimal | 是 | 题目在作业中的分值 | 10.0 |
| questions[].subs | Array | 否 | 子项列表（材料题的子题、填空题的空位等） | - |
| questions[].subs[].subId | Long | 是 | 子项ID（可以是材料题子题ID或填空题空位ID；若子项自身还有填空空位，可通过 `blankSubs` 进一步配置） | 201 |
| questions[].subs[].homeworkOrder | Integer | 是 | 子项在作业中的顺序 | 1 |
| questions[].subs[].homeworkScore | Decimal | 是 | 子项在作业中的分值 | 10.0 |

**注意**：
- `questions` 数组中元素的顺序即为题目在作业中的顺序
- 如果不传 `questions`，则只更新作业基本信息，不修改题目列表
- **对于存在子项的题型（如材料题、填空题等）**：通过 `subs` 数组设置每个子项在作业中的分值和排序；当未传 `subs` 时，默认沿用题目本身的子项顺序与分值。如果材料题下还有填空题等多级结构，可在子项对象中继续嵌套 `subs` 或针对空位使用 `blankSubs` 字段递归配置，从而实现子题与其空位的分值设置。

请求示例

**普通题目示例：**
```json
PUT /api/evaluate/homeworks/1
Content-Type: application/json

{
  "homeworkTitle": "函数与极限作业（修改）",
  "categoryId": 1001,
  "homeworkContent": "第1章综合练习",
  "totalScore": 100.0,
  "questions": [
    {
      "questionId": 101,
      "homeworkOrder": 1,
      "homeworkScore": 10.0
    },
    {
      "questionId": 102,
      "homeworkOrder": 2,
      "homeworkScore": 20.0
    }
  ]
}
```

**包含材料题和填空题的示例：**
```json
PUT /api/evaluate/homeworks/1
Content-Type: application/json

{
  "homeworkTitle": "函数与极限作业（修改）",
  "categoryId": 1001,
  "homeworkContent": "第1章综合练习",
  "totalScore": 100.0,
  "questions": [
    {
      "questionId": 101,
      "homeworkOrder": 1,
      "homeworkScore": 10.0
    },
    {
      "questionId": 103,
      "homeworkOrder": 2,
      "homeworkScore": 30.0,
      "subs": [
        {
        "subId": 3013,
        "homeworkOrder": 3,
        "homeworkScore": 5.0
        },
        {
        "subId": 3014,
        "homeworkOrder": 4,
        "homeworkScore": 5.0
        }
      ]
    },
    {
      "questionId": 104,
      "homeworkOrder": 3,
      "homeworkScore": 20.0,
      "subs": [
        { "subId": 201, "homeworkOrder": 1, "homeworkScore": 10.0 }
      ]
    }
  ]
}
```

**包含材料题（含填空子题）示例：**
```json
PUT /api/evaluate/homeworks/1
Content-Type: application/json

{
  "homeworkTitle": "函数与极限作业（修改）",
  "categoryId": 1001,
  "homeworkContent": "第1章综合练习",
  "totalScore": 100.0,
  "questions": [
    {
      "questionId": 101,
      "homeworkOrder": 1,
      "homeworkScore": 10.0
    },
    {
      "questionId": 5030,
      "homeworkOrder": 2,
      "homeworkScore": 30.0,
      "subs": [
        {
          "subId": 6001,
          "homeworkOrder": 1,
          "homeworkScore": 12.0,
          "blankSubs": [
            { "subId": 70011, "homeworkOrder": 1, "homeworkScore": 6.0 },
            { "subId": 70012, "homeworkOrder": 2, "homeworkScore": 6.0 }
          ]
        },
        {
          "subId": 6032,
          "homeworkOrder": 2,
          "homeworkScore": 8.0
        },
        {
          "subId": 6033,
          "homeworkOrder": 3,
          "homeworkScore": 5.0
        },
        {
          "subId": 6034,
          "homeworkOrder": 4,
          "homeworkScore": 5.0,
          "blankSubs": [
            { "subId": 70401, "homeworkOrder": 1, "homeworkScore": 3.0 },
            { "subId": 70402, "homeworkOrder": 2, "homeworkScore": 2.0 }
          ]
        }
      ]
    }
  ]
}
```

响应示例

```json
{
  "code": 200,
  "message": "修改作业成功",
  "data": null
}
```

#### 1.6 批量删除作业
- 接口: DELETE /api/evaluate/homeworks（Body: { homeworkIds: [] }）

请求示例

```json
DELETE /api/evaluate/homeworks
Content-Type: application/json

{
  "homeworkIds": [1, 2, 3, 4, 5]
}
```

#### 1.7 批量移动/复制作业到分组
- 接口: POST /api/evaluate/homeworks/copy

**说明**：将多个作业批量移动或复制到指定的目标分组。通过 `action` 参数区分操作类型。如果不传 `action` 参数，默认执行复制操作。

请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| homeworkIds | Long[] | 是 | 作业ID数组 | [1, 2, 3] |
| targetCategoryId | Long | 是 | 目标分组ID | 1001 |
| action | String | 否 | 操作类型：move=移动，copy=复制。不传默认为copy | "move" |

**action 说明**：
- `move`：移动操作，作业将从原分组移除，添加到目标分组
- `copy`：复制操作，作业在原分组和目标分组中都存在。复制包括作业基本信息以及作业和题目的关联关系
- **不传 `action` 参数时，默认执行复制操作**

请求示例

**移动操作：**
```json
POST /api/evaluate/homeworks/copy
Content-Type: application/json

{
  "homeworkIds": [1, 2, 3],
  "targetCategoryId": 1001,
  "action": "move"
}
```

**复制操作（默认，不传action参数）：**
```json
POST /api/evaluate/homeworks/copy
Content-Type: application/json

{
  "homeworkIds": [1, 2, 3],
  "targetCategoryId": 1001
}
```

**复制操作（显式指定）：**
```json
POST /api/evaluate/homeworks/copy
Content-Type: application/json

{
  "homeworkIds": [1, 2, 3],
  "targetCategoryId": 1001,
  "action": "copy"
}
```

返回参数

| 字段 | 类型 | 说明 | 示例值 |
|------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "作业移动成功" 或 "作业复制成功" |
| data | Object | 响应数据 | - |
| data.successCount | Integer | 成功操作的作业数量 | 3 |

响应示例

```json
{
  "code": 200,
  "message": "作业移动成功",
  "data": {
    "successCount": 3
  }
}
```

---

### 2. 作业分组管理

#### 2.1 获取分组数据
- 接口: GET /api/evaluate/homeworks/categories

请求参数：无

返回参数

| 参数名 | 类型 | 说明 | 示例值 |
|--------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "获取成功" |
| data | Array | 分组列表数组 | - |
| data[].categoryId | Long | 分组ID | 1 |
| data[].categoryName | String | 分组名称 | "第一章" |
| data[].parentId | Long | 父分组ID | 0 |
| data[].sortOrder | Integer | 排序 | 1 |
| data[].createBy | Object | 创建用户 | - |
| data[].createBy.userId | String | 用户ID | "1" |
| data[].createBy.userName | String | 用户名 | "张三" |
| data[].createBy.avatar | String | 头像 | "/uploads/avatar/zhang.jpg" |
| data[].updateBy | Object | 更新用户 | - |
| data[].updateBy.userId | String | 用户ID | "1" |
| data[].updateBy.userName | String | 用户名 | "张三" |
| data[].updateBy.avatar | String | 头像 | "/uploads/avatar/zhang.jpg" |

响应示例

```json
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "categoryId": 1,
      "categoryName": "第一章",
      "parentId": 0,
      "sortOrder": 1,
      "createBy": {
        "userId": "1",
        "userName": "张三",
        "avatar": "/uploads/avatar/zhang.jpg"
      },
      "updateBy": {
        "userId": "1",
        "userName": "张三",
        "avatar": "/uploads/avatar/zhang.jpg"
      }
    },
    {
      "categoryId": 2,
      "categoryName": "第二章",
      "parentId": 0,
      "sortOrder": 2,
      "createBy": {
        "userId": "1",
        "userName": "张三",
        "avatar": "/uploads/avatar/zhang.jpg"
      },
      "updateBy": {
        "userId": "1",
        "userName": "张三",
        "avatar": "/uploads/avatar/zhang.jpg"
      }
    },
    {
      "categoryId": 3,
      "categoryName": "1.1 函数的概念",
      "parentId": 1,
      "sortOrder": 1,
      "createBy": {
        "userId": "1",
        "userName": "张三",
        "avatar": "/uploads/avatar/zhang.jpg"
      },
      "updateBy": {
        "userId": "1",
        "userName": "张三",
        "avatar": "/uploads/avatar/zhang.jpg"
      }
    }
  ]
}
```

#### 2.2 创建分组
- 接口: POST /api/evaluate/homeworks/categories

请求参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| categoryName | String | 是 | 分组名称 |
| parentId | Long | 否 | 父分组ID，不传表示创建根分组 |

请求示例

```json
POST /api/evaluate/homeworks/categories
{
  "categoryName": "第一章",
  "parentId": 1
}
```

响应示例

```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "categoryId": 5
  }
}
```

#### 2.3 修改分组
- 接口: PUT /api/evaluate/homeworks/categories/{categoryId}

请求参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| categoryName | String | 是 | 分组名称 |
| parentId | Long | 否 | 父分组ID，不传表示创建根分组 |

请求示例

```json
PUT /api/evaluate/homeworks/categories/5
{
  "categoryName": "第一章（修改）",
  "parentId": 1
}
```

响应示例

```json
{
  "code": 200,
  "message": "修改成功",
  "data": null
}
```

#### 2.4 删除分组
- 接口: DELETE /api/evaluate/homeworks/categories
- 请求参数: Body: { categoryIds: [] }

---

### 3. 题目管理

#### 3.1 获取题目列表（分页）
- 接口: GET /api/evaluate/questions

请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| categoryId | Long | 否 | 分组ID | 1001 |
| child | Boolean | 否 | 是否包含子分组，默认true。true=递归查询当前分组及其所有子分组的题目，false=只查询当前分组的题目 | true |
| page | Integer | 否 | 页码，默认1 | 1 |
| size | Integer | 否 | 每页大小，默认20 | 20 |
| keyword | String | 否 | 关键词 | "极限" |
| questionType | String[] | 否 | 题型数组 | ["single_choice", "judge"] |
| difficulty | Integer[] | 否 | 难度数组 | [0, 1] |
| sortField | String | 否 | 排序字段 | "createTime" |
| sortOrder | Integer | 否 | 排序方向：0=升序，1=降序 | 1 |

**child 参数说明**：
- 当 `categoryId` 不为空时生效
- 默认值为 `true`（不传该参数时等同于 `child=true`）
- `child=true`：递归查询指定分组及其所有子分组下的题目
- `child=false`：只查询指定分组下的题目（不包含子分组）

请求示例

```
# 默认包含子分组（递归查询）
GET /api/evaluate/questions?categoryId=1001&keyword=极限&questionType=single_choice&questionType=judge&difficulty=0&difficulty=1&page=1&size=20&sortField=createTime&sortOrder=1

# 显式指定包含子分组
GET /api/evaluate/questions?categoryId=1001&child=true&keyword=极限&questionType=single_choice&questionType=judge&difficulty=0&difficulty=1&page=1&size=20&sortField=createTime&sortOrder=1

# 只查询当前分组（不包含子分组）
GET /api/evaluate/questions?categoryId=1001&child=false&keyword=极限&questionType=single_choice&questionType=judge&difficulty=0&difficulty=1&page=1&size=20&sortField=createTime&sortOrder=1
```

#### 难度枚举说明

| 值 | 说明 |
|----|------|
| 0 | 简单 |
| 1 | 适中 |
| 2 | 难 |
| 3 | 不限 |

返回参数

| 参数名 | 类型 | 说明 | 示例值 |
|--------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "查询成功" |
| data | Object | 响应数据 | - |
| data.items | Array | 题目列表数组 | - |
| data.items[].questionId | Long | 题目ID | 1 |
| data.items[].questionTitle | String | 题目标题 | "极限的概念" |
| data.items[].difficulty | Integer | 难度（0=简单，1=适中，2=难，3=不限） | 1 |
| data.items[].questionType | String | 题型 | "single_choice" |
| data.items[].totalScore | Decimal | 题目总分 | 10.0 |
| data.items[].referenceCount | Integer | 被引用次数 | 3 |
| data.items[].categoryId | Long | 分组ID | 1001 |
| data.items[].categoryName | String | 分组名称 | "第一章" |
| data.items[].createBy | Object | 创建用户 | - |
| data.items[].createBy.userId | String | 用户ID | "1" |
| data.items[].createBy.userName | String | 用户名 | "张三" |
| data.items[].createBy.avatar | String | 头像 | "/uploads/avatar/zhang.jpg" |
| data.items[].updateBy | Object | 更新用户 | - |
| data.items[].updateBy.userId | String | 用户ID | "1" |
| data.items[].updateBy.userName | String | 用户名 | "张三" |
| data.items[].updateBy.avatar | String | 头像 | "/uploads/avatar/zhang.jpg" |
| data.total | Long | 总记录数 | 100 |
| data.page | Integer | 当前页码 | 1 |
| data.pageSize | Integer | 每页大小 | 20 |
| data.totalPages | Integer | 总页数 | 5 |

响应示例

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "items": [
      {
        "questionId": 1,
        "questionTitle": "极限的概念",
        "difficulty": 1,
        "questionType": "single_choice",
        "totalScore": 10.0,
        "referenceCount": 3,
        "categoryId": 1001,
        "categoryName": "第一章",
        "createBy": {
          "userId": "1",
          "userName": "张三",
          "avatar": "/uploads/avatar/zhang.jpg"
        },
        "updateBy": {
          "userId": "1",
          "userName": "张三",
          "avatar": "/uploads/avatar/zhang.jpg"
        }
      }
    ],
    "total": 100,
    "page": 1,
    "pageSize": 20,
    "totalPages": 5
  }
}
```

#### 3.2 创建题目
- 接口: POST /api/evaluate/questions

请求参数（Body: QuestionCreateRequest）

**说明**：所有题型的数据对象都定义在请求参数中，根据 `questionType` 的值，只填写对应的题型数据对象，其他对象为 `null`。

**基础字段（所有题型通用）**

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| questionTitle | String | 是 | 题目标题 |
| questionContent | String | 是 | 题目内容（富文本） |
| questionType | String | 是 | 题型（essay=问答、judge=判断、single_choice=单选、multiple_choice=多选、fill=填空、material=材料） |
| difficulty | Integer | 否 | 难度（0=简单，1=适中，2=难，3=不限），默认 3 |
| totalScore | Integer | 是 | 总分 |
| analysisContent | String | 否 | 解析内容（富文本） |
| remark | String | 否 | 备注 |
| categoryId | Long | 否 | 分组ID |

**题型数据对象（所有对象都定义，根据 questionType 只填写对应对象）**

**1. trueFalseData（判断题数据）**
- 当 `questionType = "judge"` 时必填，其他情况为 `null`

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| trueFalseData | Object | 否 | 判断题数据 |
| trueFalseData.isCorrect | Boolean | 是 | 正确答案 |

**2. choiceData（选择题数据）**
- 当 `questionType = "single_choice"` 或 `"multiple_choice"` 时必填，其他情况为 `null`

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| choiceData | Object | 否 | 选择题数据 |
| choiceData.options | Array | 是 | 选项列表 |
| choiceData.options[].optionKey | String | 否 | 选项标识（A、B、C、D等） |
| choiceData.options[].optionContent | String | 是 | 选项内容（富文本） |
| choiceData.options[].isCorrect | Boolean | 是 | 是否正确答案 |
| choiceData.options[].sortOrder | Integer | 否 | 排序序号 |
| choiceData.choiceScoring | Object | 否 | 多选题评分设置（仅multiple_choice时可选） |
| choiceData.choiceScoring.scoringMode | Integer | 否 | 评分模式（0=漏选不得分，1=漏选得分） |
| choiceData.choiceScoring.partialCreditPercentage | Integer | 否 | 漏选得分百分比（0-100） |

**3. fillData（填空题数据）**
- 当 `questionType = "fill"` 时必填，其他情况为 `null`

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| fillData | Object | 否 | 填空题数据 |
| fillData.fillBlanks | Array | 是 | 空位列表 |
| fillData.fillBlanks[].blankName | String | 否 | 空位标识（空位1、空位2等） |
| fillData.fillBlanks[].blankScore | Decimal | 是 | 该空分值 |
| fillData.fillBlanks[].scoringMode | Integer | 是 | 评分模式（0=完全匹配才给分，1=酌情给分） |
| fillData.fillBlanks[].sortOrder | Integer | 否 | 排序序号 |
| fillData.fillBlanks[].answers | Array | 是 | 该空位的参考答案列表 |
| fillData.fillBlanks[].answers[].referenceAnswer | String | 是 | 参考答案 |
| fillData.fillBlanks[].answers[].creditPercentage | Integer | 否 | 得分权重百分比（默认100） |
| fillData.fillBlanks[].answers[].sortOrder | Integer | 否 | 排序序号 |
| fillData.fillSettings | Object | 否 | 填空题全局评分设置 |
| fillData.fillSettings.caseInsensitive | Boolean | 否 | 不区分大小写（默认false） |
| fillData.fillSettings.ignoreSymbol | Boolean | 否 | 忽略符号（默认false） |
| fillData.fillSettings.ignoreAnswerOrder | Boolean | 否 | 答案顺序不作要求（默认false） |

**4. essayData（问答题数据）**
- 当 `questionType = "essay"` 时必填，其他情况为 `null`

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| essayData | Object | 否 | 问答题数据 |
| essayData.referenceAnswer | String | 否 | 参考答案（富文本） |
| essayData.gradingStandards | Array | 否 | 评分标准列表 |
| essayData.gradingStandards[].standardContent | String | 是 | 评分标准内容 |
| essayData.gradingStandards[].standardScore | Decimal | 是 | 评分标准分值 |
| essayData.gradingStandards[].sortOrder | Integer | 否 | 排序序号 |

**5. materialData（材料题数据）**
- 当 `questionType = "material"` 时必填，其他情况为 `null`

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| materialData | Object | 否 | 材料题数据 |
| materialData.subQuestionIds | Long[] | 是 | 子题目ID列表（按数组顺序作为排序） |

**请求示例**

**单选题示例：**
```json
{
  "questionTitle": "极限的概念",
  "questionContent": "以下关于极限的说法正确的是？",
  "questionType": "single_choice",
  "difficulty": 1,
  "totalScore": 10,
  "analysisContent": "选A，因为……",
  "remark": "基础题",
  "categoryId": 1001,
  "trueFalseData": null,
  "choiceData": {
    "options": [
      {
        "optionKey": "A",
        "optionContent": "导数",
        "isCorrect": true,
        "sortOrder": 0
      },
      {
        "optionKey": "B",
        "optionContent": "积分",
        "isCorrect": false,
        "sortOrder": 1
      }
    ]
  },
  "fillData": null,
  "essayData": null,
  "materialData": null
}
```

**多选题示例：**
```json
{
  "questionTitle": "以下哪些是微积分的基本概念？",
  "questionContent": "请选择所有正确答案",
  "questionType": "multiple_choice",
  "difficulty": 1,
  "totalScore": 10,
  "analysisContent": "微积分的基本概念包括...",
  "categoryId": 1001,
  "trueFalseData": null,
  "choiceData": {
    "options": [
      {
        "optionKey": "A",
        "optionContent": "导数",
        "isCorrect": true,
        "sortOrder": 0
      },
      {
        "optionKey": "B",
        "optionContent": "积分",
        "isCorrect": true,
        "sortOrder": 1
      },
      {
        "optionKey": "C",
        "optionContent": "极限",
        "isCorrect": false,
        "sortOrder": 2
      }
    ],
    "choiceScoring": {
      "scoringMode": 1,
      "partialCreditPercentage": 50
    }
  },
  "fillData": null,
  "essayData": null,
  "materialData": null
}
```

**判断题示例：**
```json
{
  "questionTitle": "极限存在的前提是函数连续",
  "questionContent": "判断下列说法是否正确",
  "questionType": "judge",
  "difficulty": 1,
  "totalScore": 10,
  "analysisContent": "函数连续不是极限存在的必要条件",
  "categoryId": 1001,
  "trueFalseData": {
    "isCorrect": false
  },
  "choiceData": null,
  "fillData": null,
  "essayData": null,
  "materialData": null
}
```

**填空题示例：**
```json
{
  "questionTitle": "极限的计算",
  "questionContent": "当x趋近于0时，sin(x)/x的极限值为____，e^x-1/x的极限值为____",
  "questionType": "fill",
  "difficulty": 2,
  "totalScore": 10,
  "analysisContent": "利用洛必达法则...",
  "categoryId": 1001,
  "trueFalseData": null,
  "choiceData": null,
  "fillData": {
    "fillBlanks": [
      {
        "blankName": "空位1",
        "blankScore": 5.0,
        "scoringMode": 0,
        "sortOrder": 0,
        "answers": [
          {
            "referenceAnswer": "1",
            "creditPercentage": 100,
            "sortOrder": 0
          }
        ]
      },
      {
        "blankName": "空位2",
        "blankScore": 5.0,
        "scoringMode": 0,
        "sortOrder": 1,
        "answers": [
          {
            "referenceAnswer": "1",
            "creditPercentage": 100,
            "sortOrder": 0
          }
        ]
      }
    ],
    "fillSettings": {
      "caseInsensitive": true,
      "ignoreSymbol": false,
      "ignoreAnswerOrder": false
    }
  },
  "essayData": null,
  "materialData": null
}
```

**问答题示例：**
```json
{
  "questionTitle": "论述微积分的发展历史",
  "questionContent": "请详细论述微积分的发展历程及其对数学的影响",
  "questionType": "essay",
  "difficulty": 2,
  "totalScore": 20,
  "analysisContent": "可以从牛顿、莱布尼茨等角度论述",
  "categoryId": 1001,
  "trueFalseData": null,
  "choiceData": null,
  "fillData": null,
  "essayData": {
    "referenceAnswer": "微积分起源于17世纪...",
    "gradingStandards": [
      {
        "standardContent": "论述完整性",
        "standardScore": 10.0,
        "sortOrder": 0
      },
      {
        "standardContent": "论述准确性",
        "standardScore": 10.0,
        "sortOrder": 1
      }
    ]
  },
  "materialData": null
}
```

**材料题示例：**
```json
{
  "questionTitle": "微积分综合题",
  "questionContent": "阅读以下材料，回答相关问题",
  "questionType": "material",
  "difficulty": 2,
  "totalScore": 30,
  "analysisContent": "综合考查微积分相关知识",
  "categoryId": 1001,
  "trueFalseData": null,
  "choiceData": null,
  "fillData": null,
  "essayData": null,
  "materialData": {
    "subQuestionIds": [101, 102, 103]
  }
}
```

#### 3.3 更新题目(不支持改题型)
- 接口: PUT /api/evaluate/questions/{questionId}

说明：与"创建题目"相同的统一报文结构。请求体中同时包含六类题型对象，根据 `questionType` 仅填写对应对象，其余对象置为 `null`。未传的字段视为不修改。

路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| questionId | Long | 是 | 题目ID |

请求参数（Body: QuestionUpdateRequest）

基础字段（均为可选）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| questionTitle | String | 否 | 题目标题 |
| questionContent | String | 否 | 题目内容（富文本） |
| difficulty | Integer | 否 | 难度（0=简单，1=适中，2=难，3=不限） |
| totalScore | Integer | 否 | 总分 |
| analysisContent | String | 否 | 解析内容（富文本） |
| remark | String | 否 | 备注 |

**注意**：`questionType` 字段不可修改，更新时不需要传递该字段。后端会根据题目ID获取当前题型，只更新对应题型的数据对象。

题型数据对象（同创建接口定义，均为可选；仅当对应题型需要变更时填写，否则传 `null`）

- trueFalseData（判断题数据）：同 3.2 定义
- choiceData（单/多选数据，含 options、choiceScoring）：同 3.2 定义
- fillData（填空题数据，含 fillBlanks、fillSettings）：同 3.2 定义
- essayData（问答题数据，含 referenceAnswer、gradingStandards）：同 3.2 定义
- materialData（材料题数据，subQuestionIds）：同 3.2 定义

请求示例（将题目ID为 101 的单选题标题与选项修改）

```json
PUT /api/evaluate/questions/101
Content-Type: application/json

{
  "questionTitle": "极限的概念（修订版）",
  "difficulty": 1,
  "totalScore": 10,
  "analysisContent": "修订解析...",
  "trueFalseData": null,
  "choiceData": {
    "options": [
      { "optionKey": "A", "optionContent": "导数（修订）", "isCorrect": true, "sortOrder": 0 },
      { "optionKey": "B", "optionContent": "积分", "isCorrect": false, "sortOrder": 1 }
    ]
  },
  "fillData": null,
  "essayData": null,
  "materialData": null
}
```

#### 3.4 获取题目详情
- 接口: GET /api/evaluate/questions/{questionId}

路径参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| questionId | Long | 是 | 题目ID | 101 |

返回参数

**说明**：返回结构与"创建题目"接口一致，所有题型的数据对象都包含在返回中，根据 `questionType` 的值，只返回对应的题型数据对象，其他对象为 `null`。

**基础字段（所有题型通用）**

| 参数名 | 类型 | 说明 | 示例值 |
|--------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "获取成功" |
| data | Object | 响应数据 | - |
| data.questionId | Long | 题目ID | 101 |
| data.questionTitle | String | 题目标题 | "极限的概念" |
| data.questionContent | String | 题目内容（富文本） | "以下关于极限的说法正确的是？" |
| data.questionType | String | 题型（essay=问答、judge=判断、single_choice=单选、multiple_choice=多选、fill=填空、material=材料） | "single_choice" |
| data.difficulty | Integer | 难度（0=简单，1=适中，2=难，3=不限） | 1 |
| data.totalScore | Integer | 总分 | 10 |
| data.analysisContent | String | 解析内容（富文本） | "选A，因为……" |
| data.referenceCount | Integer | 被引用次数 | 3 |
| data.status | String | 状态（0正常/1停用） | "0" |
| data.remark | String | 备注 | "基础题" |
| data.createBy | Object | 创建用户 | - |
| data.createBy.userId | String | 用户ID | "1" |
| data.createBy.userName | String | 用户名 | "张三" |
| data.createBy.avatar | String | 头像 | "/uploads/avatar/zhang.jpg" |
| data.createTime | String | 创建时间 | "2025-02-01 10:00:00" |
| data.updateBy | Object | 更新用户 | - |
| data.updateBy.userId | String | 用户ID | "1" |
| data.updateBy.userName | String | 用户名 | "张三" |
| data.updateBy.avatar | String | 头像 | "/uploads/avatar/zhang.jpg" |
| data.updateTime | String | 更新时间 | "2025-02-01 11:00:00" |

**题型数据对象（所有对象都返回，根据 questionType 只返回对应对象）**

**1. trueFalseData（判断题数据）**
- 当 `questionType = "judge"` 时有数据，其他情况为 `null`

| 字段 | 类型 | 说明 |
|------|------|------|
| data.trueFalseData | Object | 判断题数据 |
| data.trueFalseData.isCorrect | Boolean | 正确答案 |

**2. choiceData（选择题数据）**
- 当 `questionType = "single_choice"` 或 `"multiple_choice"` 时有数据，其他情况为 `null`

| 字段 | 类型 | 说明 |
|------|------|------|
| data.choiceData | Object | 选择题数据 |
| data.choiceData.options | Array | 选项列表 |
| data.choiceData.options[].optionKey | String | 选项标识（A、B、C、D等） |
| data.choiceData.options[].optionContent | String | 选项内容（富文本） |
| data.choiceData.options[].isCorrect | Boolean | 是否正确答案 |
| data.choiceData.options[].sortOrder | Integer | 排序序号 |
| data.choiceData.choiceScoring | Object | 多选题评分设置（仅multiple_choice时存在） |
| data.choiceData.choiceScoring.scoringMode | Integer | 评分模式（0=漏选不得分，1=漏选得分） |
| data.choiceData.choiceScoring.partialCreditPercentage | Integer | 漏选得分百分比（0-100） |

**3. fillData（填空题数据）**
- 当 `questionType = "fill"` 时有数据，其他情况为 `null`

| 字段 | 类型 | 说明 |
|------|------|------|
| data.fillData | Object | 填空题数据 |
| data.fillData.fillBlanks | Array | 空位列表 |
| data.fillData.fillBlanks[].blankName | String | 空位标识（空位1、空位2等） |
| data.fillData.fillBlanks[].blankScore | Decimal | 该空分值 |
| data.fillData.fillBlanks[].scoringMode | Integer | 评分模式（0=完全匹配才给分，1=酌情给分） |
| data.fillData.fillBlanks[].sortOrder | Integer | 排序序号 |
| data.fillData.fillBlanks[].answers | Array | 该空位的参考答案列表 |
| data.fillData.fillBlanks[].answers[].referenceAnswer | String | 参考答案 |
| data.fillData.fillBlanks[].answers[].creditPercentage | Integer | 得分权重百分比 |
| data.fillData.fillBlanks[].answers[].sortOrder | Integer | 排序序号 |
| data.fillData.fillSettings | Object | 填空题全局评分设置 |
| data.fillData.fillSettings.caseInsensitive | Boolean | 不区分大小写 |
| data.fillData.fillSettings.ignoreSymbol | Boolean | 忽略符号 |
| data.fillData.fillSettings.ignoreAnswerOrder | Boolean | 答案顺序不作要求 |

**4. essayData（问答题数据）**
- 当 `questionType = "essay"` 时有数据，其他情况为 `null`

| 字段 | 类型 | 说明 |
|------|------|------|
| data.essayData | Object | 问答题数据 |
| data.essayData.referenceAnswer | String | 参考答案（富文本） |
| data.essayData.gradingStandards | Array | 评分标准列表 |
| data.essayData.gradingStandards[].standardContent | String | 评分标准内容 |
| data.essayData.gradingStandards[].standardScore | Decimal | 评分标准分值 |
| data.essayData.gradingStandards[].sortOrder | Integer | 排序序号 |

**5. materialData（材料题数据）**
- 当 `questionType = "material"` 时有数据，其他情况为 `null`

| 字段 | 类型 | 说明 |
|------|------|------|
| data.materialData | Object | 材料题数据 |
| data.materialData.subQuestionIds | Long[] | 子题目ID列表（按数组顺序作为排序） |
| data.materialData.subQuestions | Array | 材料题子题列表（同顶层 questions[] 的题目结构） | - |

**响应示例**

**单选题详情示例：**
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "questionId": 101,
    "questionTitle": "极限的概念",
    "questionContent": "以下关于极限的说法正确的是？",
    "questionType": "single_choice",
    "difficulty": 1,
    "totalScore": 10,
    "analysisContent": "选A，因为……",
    "referenceCount": 3,
    "status": "0",
    "remark": "基础题",
    "createBy": {
      "userId": "1",
      "userName": "张三",
      "avatar": "/uploads/avatar/zhang.jpg"
    },
    "createTime": "2025-02-01 10:00:00",
    "updateBy": {
      "userId": "1",
      "userName": "张三",
      "avatar": "/uploads/avatar/zhang.jpg"
    },
    "updateTime": "2025-02-01 11:00:00",
    "trueFalseData": null,
    "choiceData": {
      "options": [
        {
          "optionKey": "A",
          "optionContent": "导数",
          "isCorrect": true,
          "sortOrder": 0
        },
        {
          "optionKey": "B",
          "optionContent": "积分",
          "isCorrect": false,
          "sortOrder": 1
        }
      ]
    },
    "fillData": {
      "fillBlanks": [
        {
          "blankId": 3011,
          "blankName": "空位1",
          "blankScore": 5.0,
          "scoringMode": 0,
          "sortOrder": 0,
          "homeworkOrder": 1,
          "homeworkScore": 10.0,
          "answers": [
            {
              "referenceAnswer": "1",
              "creditPercentage": 100,
              "sortOrder": 0
            }
          ]
        },
        {
          "blankId": 3012,
          "blankName": "空位2",
          "blankScore": 5.0,
          "scoringMode": 0,
          "sortOrder": 1,
          "homeworkOrder": 2,
          "homeworkScore": 10.0,
          "answers": [
            {
              "referenceAnswer": "1",
              "creditPercentage": 100,
              "sortOrder": 0
            }
          ]
        }
      ],
      "fillSettings": {
        "caseInsensitive": true,
        "ignoreSymbol": false,
        "ignoreAnswerOrder": false
      }
    },
    "essayData": null,
    "materialData": {
      "subQuestionIds": [201, 202, 203],
      "subQuestions": [
        {
          "subQuestionId": 201,
          "questionTitle": "材料题子题一：函数极限判断",
          "questionType": "single_choice",
          "homeworkOrder": 1,
          "homeworkScore": 10.0,
          "isRequired": true,
          "trueFalseData": null,
          "choiceData": {
            "options": [
              {
                "optionKey": "A",
                "optionContent": "极限存在且为0",
                "isCorrect": true,
                "sortOrder": 0
              },
              {
                "optionKey": "B",
                "optionContent": "极限不存在",
                "isCorrect": false,
                "sortOrder": 1
              }
            ]
          },
          "fillData": null,
          "essayData": null,
          "materialData": null
        },
        {
          "subQuestionId": 202,
          "questionTitle": "材料题子题二：函数连续性分析",
          "questionType": "judge",
          "homeworkOrder": 2,
          "homeworkScore": 10.0,
          "isRequired": true,
          "trueFalseData": {
            "isCorrect": true
          },
          "choiceData": null,
          "fillData": null,
          "essayData": null,
          "materialData": null
        },
        {
          "subQuestionId": 203,
          "questionTitle": "材料题子题三：求导与应用",
          "questionType": "essay",
          "homeworkOrder": 3,
          "homeworkScore": 10.0,
          "isRequired": true,
          "trueFalseData": null,
          "choiceData": null,
          "fillData": null,
          "essayData": {
            "referenceAnswer": "先求导，再代入临界点求值...",
            "gradingStandards": [
              {
                "standardContent": "步骤完整",
                "standardScore": 5.0,
                "sortOrder": 0
              },
              {
                "standardContent": "结果正确",
                "standardScore": 5.0,
                "sortOrder": 1
              }
            ]
          },
          "materialData": null
        },
        {
          "questionId": 204,
          "questionTitle": "材料题子题四：极限填空",
          "questionType": "fill",
          "difficulty": 2,
          "homeworkOrder": 4,
          "homeworkScore": 5.0,
          "isRequired": true,
          "trueFalseData": null,
          "choiceData": null,
          "blankSubs": [
            {
              "subId": 4011,
              "homeworkOrder": 1,
              "homeworkScore": 3.0,
              "blankName": "空位A"
            },
            {
              "subId": 4012,
              "homeworkOrder": 2,
              "homeworkScore": 2.0,
              "blankName": "空位B"
            }
          ],
          "essayData": null,
          "materialData": null
        }
      ]
    }
  }
}
```

**多选题详情示例：**
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "questionId": 102,
    "questionTitle": "以下哪些是微积分的基本概念？",
    "questionContent": "请选择所有正确答案",
    "questionType": "multiple_choice",
    "difficulty": 1,
    "totalScore": 10,
    "analysisContent": "微积分的基本概念包括...",
    "referenceCount": 5,
    "status": "0",
    "remark": null,
    "createBy": {
      "userId": "1",
      "userName": "张三",
      "avatar": "/uploads/avatar/zhang.jpg"
    },
    "createTime": "2025-02-01 10:00:00",
    "updateBy": {
      "userId": "1",
      "userName": "张三",
      "avatar": "/uploads/avatar/zhang.jpg"
    },
    "updateTime": "2025-02-01 11:00:00",
    "trueFalseData": null,
    "choiceData": {
      "options": [
        {
          "optionKey": "A",
          "optionContent": "导数",
          "isCorrect": true,
          "sortOrder": 0
        },
        {
          "optionKey": "B",
          "optionContent": "积分",
          "isCorrect": true,
          "sortOrder": 1
        },
        {
          "optionKey": "C",
          "optionContent": "极限",
          "isCorrect": false,
          "sortOrder": 2
        }
      ],
      "choiceScoring": {
        "scoringMode": 1,
        "partialCreditPercentage": 50
      }
    },
    "fillData": null,
    "essayData": null,
    "materialData": {
      "subQuestionIds": [201, 202, 203],
      "subQuestions": [
        {
          "subQuestionId": 201,
          "questionTitle": "材料题子题一：函数极限判断",
          "questionType": "single_choice",
          "homeworkOrder": 1,
          "homeworkScore": 10.0,
          "isRequired": true,
          "trueFalseData": null,
          "choiceData": {
            "options": [
              {
                "optionKey": "A",
                "optionContent": "极限存在且为0",
                "isCorrect": true,
                "sortOrder": 0
              },
              {
                "optionKey": "B",
                "optionContent": "极限不存在",
                "isCorrect": false,
                "sortOrder": 1
              }
            ]
          },
          "fillData": null,
          "essayData": null,
          "materialData": null
        },
        {
          "subQuestionId": 202,
          "questionTitle": "材料题子题二：函数连续性分析",
          "questionType": "judge",
          "homeworkOrder": 2,
          "homeworkScore": 10.0,
          "isRequired": true,
          "trueFalseData": {
            "isCorrect": true
          },
          "choiceData": null,
          "fillData": null,
          "essayData": null,
          "materialData": null
        },
        {
          "subQuestionId": 203,
          "questionTitle": "材料题子题三：求导与应用",
          "questionType": "essay",
          "homeworkOrder": 3,
          "homeworkScore": 10.0,
          "isRequired": true,
          "trueFalseData": null,
          "choiceData": null,
          "fillData": null,
          "essayData": {
            "referenceAnswer": "先求导，再代入临界点求值...",
            "gradingStandards": [
              {
                "standardContent": "步骤完整",
                "standardScore": 5.0,
                "sortOrder": 0
              },
              {
                "standardContent": "结果正确",
                "standardScore": 5.0,
                "sortOrder": 1
              }
            ]
          },
          "materialData": null
        },
        {
          "questionId": 204,
          "questionTitle": "材料题子题四：极限填空",
          "questionType": "fill",
          "difficulty": 2,
          "homeworkOrder": 4,
          "homeworkScore": 5.0,
          "isRequired": true,
          "trueFalseData": null,
          "choiceData": null,
          "blankSubs": [
            {
              "subId": 4011,
              "homeworkOrder": 1,
              "homeworkScore": 3.0,
              "blankName": "空位A"
            },
            {
              "subId": 4012,
              "homeworkOrder": 2,
              "homeworkScore": 2.0,
              "blankName": "空位B"
            }
          ],
          "essayData": null,
          "materialData": null
        }
      ]
    }
  }
}
```

**判断题详情示例：**
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "questionId": 103,
    "questionTitle": "极限存在的前提是函数连续",
    "questionContent": "判断下列说法是否正确",
    "questionType": "judge",
    "difficulty": 1,
    "totalScore": 10,
    "analysisContent": "函数连续不是极限存在的必要条件",
    "referenceCount": 2,
    "status": "0",
    "remark": null,
    "createBy": {
      "userId": "1",
      "userName": "张三",
      "avatar": "/uploads/avatar/zhang.jpg"
    },
    "createTime": "2025-02-01 10:00:00",
    "updateBy": {
      "userId": "1",
      "userName": "张三",
      "avatar": "/uploads/avatar/zhang.jpg"
    },
    "updateTime": "2025-02-01 11:00:00",
    "trueFalseData": {
      "isCorrect": false
    },
    "choiceData": null,
    "fillData": null,
    "essayData": null,
    "materialData": null
  }
}
```

#### 3.5 获取题目引用详情
- 接口: GET /api/evaluate/questions/{questionId}/references

请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| questionId | Long | 是 | 题目ID | 101 |

返回参数

| 字段 | 类型 | 说明 | 示例值 |
|------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "获取成功" |
| data | Array | 引用该题目的作业列表 | - |
| data[].homeworkId | Long | 作业ID | 1 |
| data[].homeworkTitle | String | 作业名称 | "函数与极限作业" |
| data[].totalScore | Decimal | 总分 | 100.0 |
| data[].createBy | Object | 创建人信息 | - |
| data[].createBy.userId | String | 用户ID | "1" |
| data[].createBy.userName | String | 用户名 | "张三" |
| data[].createBy.avatar | String | 头像 | "/uploads/avatar/zhang.jpg" |
| data[].updateBy | Object | 修改人信息 | - |
| data[].updateBy.userId | String | 用户ID | "1" |
| data[].updateBy.userName | String | 用户名 | "李四" |
| data[].updateBy.avatar | String | 头像 | "/uploads/avatar/li.jpg" |

响应示例

```json
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "homeworkId": 1,
      "homeworkTitle": "函数与极限作业",
      "totalScore": 100.0,
      "createBy": {
        "userId": "1",
        "userName": "张三",
        "avatar": "/uploads/avatar/zhang.jpg"
      },
      "updateBy": {
        "userId": "2",
        "userName": "李四",
        "avatar": "/uploads/avatar/li.jpg"
      }
    }
  ]
}
```

#### 3.6 批量删除题目
- 接口: DELETE /api/evaluate/questions（Body: { questionIds: [] }）

请求示例

```json
DELETE /api/evaluate/questions
Content-Type: application/json

{
  "questionIds": [1, 2, 3, 4, 5]
}
```

#### 3.7 批量移动/复制题目到分组
- 接口: POST /api/evaluate/questions/copy

**说明**：将多个题目批量移动或复制到指定的目标分组。通过 `action` 参数区分操作类型。如果不传 `action` 参数，默认执行复制操作。

请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| questionIds | Long[] | 是 | 题目ID数组 | [1, 2, 3] |
| targetCategoryId | Long | 是 | 目标分组ID | 1001 |
| action | String | 否 | 操作类型：move=移动，copy=复制。不传默认为copy | "move" |

**action 说明**：
- `move`：移动操作，题目将从原分组移除，添加到目标分组
- `copy`：复制操作，题目在原分组和目标分组中都存在。复制的是题目的完整信息（包括所有题型数据）
- **不传 `action` 参数时，默认执行复制操作**

请求示例

**移动操作：**
```json
POST /api/evaluate/questions/copy
Content-Type: application/json

{
  "questionIds": [1, 2, 3],
  "targetCategoryId": 1001,
  "action": "move"
}
```

**复制操作（默认，不传action参数）：**
```json
POST /api/evaluate/questions/copy
Content-Type: application/json

{
  "questionIds": [1, 2, 3],
  "targetCategoryId": 1001
}
```

**复制操作（显式指定）：**
```json
POST /api/evaluate/questions/copy
Content-Type: application/json

{
  "questionIds": [1, 2, 3],
  "targetCategoryId": 1001,
  "action": "copy"
}
```

返回参数

| 字段 | 类型 | 说明 | 示例值 |
|------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "题目移动成功" 或 "题目复制成功" |
| data | Object | 响应数据 | - |
| data.successCount | Integer | 成功操作的题目数量 | 3 |

响应示例

```json
{
  "code": 200,
  "message": "题目移动成功",
  "data": {
    "successCount": 3
  }
}
```

#### 3.9 根据分组获取各题型数量
- 接口: POST /api/evaluate/questions/statistics

请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| categoryIds | Long[] | 是 | 分组ID数组（请求体中传递） | [1, 2, 3] |

请求示例

```json
POST /api/evaluate/questions/statistics
Content-Type: application/json

{
  "categoryIds": [1, 2, 3]
}
```

返回参数

| 参数名 | 类型 | 说明 | 示例值 |
|--------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "获取成功" |
| data | Object | 统计结果 | - |
| data.statistics | Array | 各题型数量统计数组 | - |
| data.statistics[].questionType | String | 题型（essay问答/judge判断/single_choice单选/multiple_choice多选/fill填空/material材料） | "essay" |
| data.statistics[].count | Integer | 题目数量 | 10 |

响应示例

```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "statistics": [
      {
        "questionType": "essay",
        "count": 10
      },
      {
        "questionType": "judge",
        "count": 12
      },
      {
        "questionType": "single_choice",
        "count": 20
      },
      {
        "questionType": "multiple_choice",
        "count": 15
      },
      {
        "questionType": "fill",
        "count": 18
      },
      {
        "questionType": "material",
        "count": 10
      }
    ]
  }
}
```

#### 3.10 根据条件抽题
- 接口: POST /api/evaluate/questions/random

**说明**：根据分组和题型要求进行随机抽题，返回题目详情列表。

请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| categoryIds | Long[] | 是 | 分组ID数组 | [1, 2, 3] |
| questionCounts | Object | 是 | 各题型数量要求 | - |
| questionCounts.essay | Integer | 否 | 问答题数量 | 2 |
| questionCounts.judge | Integer | 否 | 判断题数量 | 3 |
| questionCounts.single_choice | Integer | 否 | 单选题数量 | 5 |
| questionCounts.multiple_choice | Integer | 否 | 多选题数量 | 3 |
| questionCounts.fill | Integer | 否 | 填空题数量 | 3 |
| questionCounts.material | Integer | 否 | 材料题数量 | 1 |

**注意**：
- 至少指定一种题型的数量
- 从指定的分组中随机抽取题目
- 如果某个题型的题目不足，返回实际可用的题目数量

请求示例

```json
POST /api/evaluate/questions/random
Content-Type: application/json

{
  "categoryIds": [1, 2, 3],
  "questionCounts": {
    "essay": 2,
    "judge": 3,
    "single_choice": 5,
    "multiple_choice": 3,
    "fill": 3,
    "material": 1
  }
}
```

返回参数

| 字段 | 类型 | 说明 | 示例值 |
|------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "获取成功" |
| data | Array | 题目详情列表 | - |
| data[].questionId | Long | 题目ID | 101 |
| data[].questionTitle | String | 题目标题 | "极限的概念" |
| data[].questionType | String | 题型 | "single_choice" |
| data[].difficulty | Integer | 难度（0=简单，1=适中，2=难，3=不限） | 1 |
| data[].totalScore | Decimal | 总分 | 10.0 |
| data[].categoryId | Long | 所属分组ID | 1 |
| data[].categoryName | String | 所属分组名称 | "第一章" |
| data[].trueFalseData | Object | 判断题数据 | - |
| data[].choiceData | Object | 选择题数据 | - |
| data[].fillData | Object | 填空题数据 | - |
| data[].essayData | Object | 问答题数据 | - |
| data[].materialData | Object | 材料题数据 | - |

**题型数据对象说明**：与"获取题目详情"接口结构相同，根据 `questionType` 返回对应的数据对象，其他对象为 `null`。

响应示例

```json
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "questionId": 101,
      "questionTitle": "极限的概念",
      "questionType": "single_choice",
      "difficulty": 1,
      "totalScore": 10.0,
      "categoryId": 1,
      "categoryName": "第一章",
      "trueFalseData": null,
      "choiceData": {
        "options": [
          {
            "optionKey": "A",
            "optionContent": "导数",
            "isCorrect": true,
            "sortOrder": 0
          },
          {
            "optionKey": "B",
            "optionContent": "积分",
            "isCorrect": false,
            "sortOrder": 1
          }
        ]
      },
      "fillData": {
        "fillBlanks": [
          {
            "blankId": 3011,
            "blankName": "空位1",
            "blankScore": 5.0,
            "scoringMode": 0,
            "sortOrder": 0,
            "homeworkOrder": 1,
            "homeworkScore": 10.0,
            "answers": [
              {
                "referenceAnswer": "1",
                "creditPercentage": 100,
                "sortOrder": 0
              }
            ]
          },
          {
            "blankId": 3012,
            "blankName": "空位2",
            "blankScore": 5.0,
            "scoringMode": 0,
            "sortOrder": 1,
            "homeworkOrder": 2,
            "homeworkScore": 10.0,
            "answers": [
              {
                "referenceAnswer": "1",
                "creditPercentage": 100,
                "sortOrder": 0
              }
            ]
          }
        ],
        "fillSettings": {
          "caseInsensitive": true,
          "ignoreSymbol": false,
          "ignoreAnswerOrder": false
        }
      },
      "essayData": null,
      "materialData": {
        "subQuestionIds": [201, 202, 203],
        "subQuestions": [
          {
            "subQuestionId": 201,
            "questionTitle": "材料题子题一：函数极限判断",
            "questionType": "single_choice",
            "homeworkOrder": 1,
            "homeworkScore": 10.0,
            "isRequired": true,
            "trueFalseData": null,
            "choiceData": {
              "options": [
                {
                  "optionKey": "A",
                  "optionContent": "极限存在且为0",
                  "isCorrect": true,
                  "sortOrder": 0
                },
                {
                  "optionKey": "B",
                  "optionContent": "极限不存在",
                  "isCorrect": false,
                  "sortOrder": 1
                }
              ]
            },
            "fillData": null,
            "essayData": null,
            "materialData": null
          },
          {
            "subQuestionId": 202,
            "questionTitle": "材料题子题二：函数连续性分析",
            "questionType": "judge",
            "homeworkOrder": 2,
            "homeworkScore": 10.0,
            "isRequired": true,
            "trueFalseData": {
              "isCorrect": true
            },
            "choiceData": null,
            "fillData": null,
            "essayData": null,
            "materialData": null
          },
          {
            "subQuestionId": 203,
            "questionTitle": "材料题子题三：求导与应用",
            "questionType": "essay",
            "homeworkOrder": 3,
            "homeworkScore": 10.0,
            "isRequired": true,
            "trueFalseData": null,
            "choiceData": null,
            "fillData": null,
            "essayData": {
              "referenceAnswer": "先求导，再代入临界点求值...",
              "gradingStandards": [
                {
                  "standardContent": "步骤完整",
                  "standardScore": 5.0,
                  "sortOrder": 0
                },
                {
                  "standardContent": "结果正确",
                  "standardScore": 5.0,
                  "sortOrder": 1
                }
              ]
            },
            "materialData": null
          },
          {
            "questionId": 204,
            "questionTitle": "材料题子题四：极限填空",
            "questionType": "fill",
            "difficulty": 2,
            "homeworkOrder": 4,
            "homeworkScore": 5.0,
            "isRequired": true,
            "trueFalseData": null,
            "choiceData": null,
            "blankSubs": [
              {
                "subId": 4011,
                "homeworkOrder": 1,
                "homeworkScore": 3.0,
                "blankName": "空位A"
              },
              {
                "subId": 4012,
                "homeworkOrder": 2,
                "homeworkScore": 2.0,
                "blankName": "空位B"
              }
            ],
            "essayData": null,
            "materialData": null
          }
        ]
      }
    },
    {
      "questionId": 102,
      "questionTitle": "论述微积分的发展历史",
      "questionType": "essay",
      "difficulty": 2,
      "totalScore": 20.0,
      "categoryId": 1,
      "categoryName": "第一章",
      "trueFalseData": null,
      "choiceData": null,
      "fillData": null,
      "essayData": {
        "referenceAnswer": "微积分起源于17世纪...",
        "gradingStandards": [
          {
            "standardContent": "论述完整性",
            "standardScore": 10.0,
            "sortOrder": 0
          }
        ]
      },
      "materialData": null
    }
  ]
}
```

---

### 4. 题目分组管理

#### 4.1 获取分组数据
- 接口: GET /api/evaluate/questions/categories

请求参数：无

返回参数

| 参数名 | 类型 | 说明 | 示例值 |
|--------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "获取成功" |
| data | Array | 分组列表数组 | - |
| data[].categoryId | Long | 分组ID | 1 |
| data[].categoryName | String | 分组名称 | "第一章" |
| data[].parentId | Long | 父分组ID | 0 |
| data[].sortOrder | Integer | 排序 | 1 |
| data[].createBy | Object | 创建用户 | - |
| data[].createBy.userId | String | 用户ID | "1" |
| data[].createBy.userName | String | 用户名 | "张三" |
| data[].createBy.avatar | String | 头像 | "/uploads/avatar/zhang.jpg" |
| data[].updateBy | Object | 更新用户 | - |
| data[].updateBy.userId | String | 用户ID | "1" |
| data[].updateBy.userName | String | 用户名 | "张三" |
| data[].updateBy.avatar | String | 头像 | "/uploads/avatar/zhang.jpg" |

响应示例

```json
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "categoryId": 1,
      "categoryName": "第一章",
      "parentId": 0,
      "sortOrder": 1,
      "createBy": {
        "userId": "1",
        "userName": "张三",
        "avatar": "/uploads/avatar/zhang.jpg"
      },
      "updateBy": {
        "userId": "1",
        "userName": "张三",
        "avatar": "/uploads/avatar/zhang.jpg"
      }
    },
    {
      "categoryId": 2,
      "categoryName": "第二章",
      "parentId": 0,
      "sortOrder": 2,
      "createBy": {
        "userId": "1",
        "userName": "张三",
        "avatar": "/uploads/avatar/zhang.jpg"
      },
      "updateBy": {
        "userId": "1",
        "userName": "张三",
        "avatar": "/uploads/avatar/zhang.jpg"
      }
    },
    {
      "categoryId": 3,
      "categoryName": "1.1 函数的概念",
      "parentId": 1,
      "sortOrder": 1,
      "createBy": {
        "userId": "1",
        "userName": "张三",
        "avatar": "/uploads/avatar/zhang.jpg"
      },
      "updateBy": {
        "userId": "1",
        "userName": "张三",
        "avatar": "/uploads/avatar/zhang.jpg"
      }
    }
  ]
}
```

#### 4.2 创建分组
- 接口: POST /api/evaluate/questions/categories

请求参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| categoryName | String | 是 | 分组名称 |
| parentId | Long | 否 | 父分组ID，不传表示创建根分组 |

请求示例

```json
POST /api/evaluate/questions/categories
{
  "categoryName": "第一章",
  "parentId": 1
}
```

响应示例

```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "categoryId": 5
  }
}
```

#### 4.3 修改分组
- 接口: PUT /api/evaluate/questions/categories/{categoryId}

请求参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| categoryName | String | 是 | 分组名称 |
| parentId | Long | 否 | 父分组ID，不传表示创建根分组 |

请求示例

```json
PUT /api/evaluate/questions/categories/5
{
  "categoryName": "第一章（修改）",
  "parentId": 1
}
```

响应示例

```json
{
  "code": 200,
  "message": "修改成功",
  "data": null
}
```

#### 4.4 删除分组
- 接口: DELETE /api/evaluate/questions/categories
- 请求参数: Body: { categoryIds: [] }

---

## 统一说明
- 返回规范：统一 ApiResponse 包装，成功 code=200（或 0），失败包含 message。
- 身份信息：createBy/updateBy 字段按项目规范在 VO 中组装（如适用）。
- 枚举/布尔：按各表字段定义，0/1 表示否/是；如需具体枚举取值参见相应模块文档。

### 难度枚举
题目难度字段（difficulty）使用整数枚举值：

| 值 | 说明 |
|----|------|
| 0 | 简单 |
| 1 | 适中 |
| 2 | 难 |
| 3 | 不限 |

示意：
```json
{
  "questionId": 5001,
  "subs": [
    {
      "subId": 6001,
      "homeworkOrder": 1,
      "homeworkScore": 12.0,
      "blankSubs": [
        { "subId": 70011, "homeworkOrder": 1, "homeworkScore": 6.0 },
        { "subId": 70012, "homeworkOrder": 2, "homeworkScore": 6.0 }
      ]
    },
    {
      "subId": 6002,
      "homeworkOrder": 2,
      "homeworkScore": 8.0
    }
  ]
}
```
