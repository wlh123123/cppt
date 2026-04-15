# 课程管理 API 接口文档-New

## 课程中心全部接口整理

## 接口索引

### 1. 课程基础管理接口

| 接口名称 | 请求方法 | URL | 接口编号 |
|---------|---------|-----|---------|
| 获取课程分类树 | GET | `/api/course/categories` | 1.1 |
| 查询课程列表 | GET | `/api/course/courses` | 1.2 |
| 获取课程详细信息 | GET | `/api/course/courses/{courseId}` | 1.3 |
| 新增课程 | POST | `/api/course/courses` | 1.4 |
| 修改课程 | PUT | `/api/course/courses/{courseId}` | 1.5 |
| 删除课程 | DELETE | `/api/course/courses` | 1.6 |
| 批量移动课程到分类 | POST | `/api/course/courses/move` | 1.7 |
| 创建课程子版本 | POST | `/api/course/courses/{courseId}/versions` | 1.8 |

### 2. 学生分组管理接口

| 接口名称 | 请求方法 | URL | 接口编号 |
|---------|---------|-----|---------|
| 获取学生分组 | GET | `/api/course/courses/{courseId}/groups` | 2.1 |
| 新增学生分组 | POST | `/api/course/courses/{courseId}/groups` | 2.2 |
| 修改学生分组 | PUT | `/api/course/courses/{courseId}/groups/{groupId}` | 2.3 |
| 删除学生分组 | DELETE | `/api/course/courses/{courseId}/groups` | 2.4 |
| 批量添加学生到分组 | PUT | `/api/course/courses/{courseId}/groups/{groupId}/students` | 2.5 |
| 批量添加学生到分组（不指定分组） | PUT | `/api/course/courses/{courseId}/groups/0/students` | 2.5 |
| 批量删除分组下的学生 | DELETE | `/api/course/courses/{courseId}/groups/{groupId}/students` | 2.6 |
| 批量删除分组下的学生（不指定分组） | DELETE | `/api/course/courses/{courseId}/groups/0/students` | 2.6 |
| 批量移动学生到指定分组 | POST | `/api/course/courses/{courseId}/students/move` | 2.7 |
| 获取学生列表 | GET | `/api/course/courses/{courseId}/students` | 2.8 |

### 3. 教学团队管理接口

| 接口名称 | 请求方法 | URL | 接口编号 |
|---------|---------|-----|---------|
| 获取课程已关联的教师团队 | GET | `/api/course/courses/{courseId}/teachers` | 3.1 |
| 获取教师列表（按部门） | GET | `/api/course/teachers` | 3.2 |
| 批量设置课程教师团队 | PUT | `/api/course/courses/{courseId}/teachers` | 3.3 |

### 6. 课程目录管理接口

| 接口名称 | 请求方法 | URL | 接口编号 |
|---------|---------|-----|---------|
| 获取课程目录列表 | GET | `/api/course/courses/{courseId}/categories` | 6.1 |
| 创建目录 | POST | `/api/course/courses/{courseId}/categories` | 6.2 |
| 修改目录 | PUT | `/api/course/courses/{courseId}/categories/{categoryId}` | 6.3 |
| 删除目录 | DELETE | `/api/course/courses/{courseId}/categories` | 6.4 |
| 获取目录作业基础设置 | GET | `/api/course/courses/{courseId}/categories/{categoryId}/settings` | 6.5 |
| 修改目录作业基础设置 | PUT | `/api/course/courses/{courseId}/categories/{categoryId}/settings` | 6.6 |

### 7. 课程目录资源管理接口

| 接口名称 | 请求方法 | URL | 接口编号 |
|---------|---------|-----|---------|
| 查询目录下的资源列表 | GET | `/api/course/courses/{courseId}/categories/{categoryId}/resources` | 7.1 |
| 添加目录资源 | POST | `/api/course/courses/{courseId}/categories/{categoryId}/resources` | 7.2 |
| 修改目录资源设置 | PUT | `/api/course/courses/{courseId}/categories/{categoryId}/resources/{resourceId}` | 7.3 |
| 删除目录资源 | DELETE | `/api/course/courses/{courseId}/categories/{categoryId}/resources` | 7.4 |

### 8. 课程目录作业管理接口

| 接口名称 | 请求方法 | URL | 接口编号 |
|---------|---------|-----|---------|
| 查询目录下的作业列表 | GET | `/api/course/courses/{courseId}/categories/{categoryId}/homeworks` | 8.1 |
| 批量添加作业到目录 | POST | `/api/course/courses/{courseId}/categories/{categoryId}/homeworks` | 8.2 |
| 修改目录作业设置 | PUT | `/api/course/courses/{courseId}/categories/{categoryId}/homeworks/{homeworkId}` | 8.3 |
| 删除目录下的作业 | DELETE | `/api/course/courses/{courseId}/categories/{categoryId}/homeworks` | 8.4 |

### 9. 组织架构管理接口

| 接口名称 | 请求方法 | URL | 接口编号 |
|---------|---------|-----|---------|
| 获取教师学院列表 | GET | `/api/org/teachers/categories` | 9.1 |
| 获取学生学院列表 | GET | `/api/org/students/categories` | 9.2 |
| 根据学院ID获取教师列表 | GET | `/api/org/teachers` | 9.3 |
| 根据学院ID获取学生列表 | GET | `/api/org/students` | 9.4 |
| 获取组织机构下的班级列表 | GET | `/api/org/classes` | 9.5 |
| 获取组织结构下的课程列表 | GET | `/api/org/courses` | 9.6 |

---

## 接口详细说明

## 1. 课程基础管理接口

### 1.1 获取课程分类树

- **接口地址**: `GET /api/course/categories`
- **接口描述**: 获取课程分类树（平铺列表，非树形结构）
- **调用位置**: 课程管理页面 (`CourseManagement.vue`) - 课程分类树组件 (`CourseCategoryTree.vue`) 中的 `loadCategoryTree()` 函数，组件挂载时调用
- **代码位置**: `AirpCourseController.getCategoryTree`

#### 请求参数

无

#### 请求示例

```
GET /api/course/categories
```

#### 响应示例

```json
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "categoryId": 1,
      "categoryName": "机械工程学院",
      "type": "school",
      "parentId": 0
    },
    {
      "categoryId": 2,
      "categoryName": "二级学院",
      "type": "school",
      "parentId": 1
    },
    {
      "categoryId": 3,
      "categoryName": "课程目录",
      "type": "school",
      "parentId": 2
    }
  ]
}
```

### 1.2 查询课程列表

- **接口地址**: `GET /api/course/courses`
- **接口描述**: 查询课程列表，支持基础过滤条件和分页。categoryId 参数逻辑：如果不传，则获取所有课程列表；如果传了，则获取当前课程分类及其下面所有子分类的课程数据
- **调用位置**: 课程管理页面 (`CourseManagement.vue`) - 课程列表组件 (`CourseList.vue`) 中的 `getCourseList()` 函数
- **代码位置**: `AirpCourseController.list`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| categoryId | Long[] | 否 | 分类ID数组 | [1, 2] |
| keyword | String | 否 | 搜索关键词 | "高等数学" |
| page | Integer | 否 | 页码，默认1 | 1 |
| size | Integer | 否 | 每页大小，默认20 | 20 |
| status | String[] | 否 | 课程状态数组 | ["1", "2"] |
| sortField | String | 否 | 排序字段 | "createTime" |
| sortOrder | Integer | 否 | 排序方向：0=升序，1=降序 | 1 |

#### 请求示例

```
GET /api/course/courses?categoryId=1&keyword=数学&status=1&status=2&page=1&size=20
```

#### 返回参数

| 参数名 | 类型 | 说明 | 示例值 |
|--------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "查询成功" |
| data | Object | 响应数据 | - |
| data.items | Array | 课程列表数组 | - |
| data.items[].courseId | Long | 课程ID | 1 |
| data.items[].courseName | String | 课程名称 | "高等数学课" |
| data.items[].courseCategory | Object | 课程分类对象 | - |
| data.items[].courseCategory.categoryId | String | 分类ID | "1" |
| data.items[].courseCategory.categoryName | String | 分类名称 | "数学类" |
| data.items[].subjectCategory | String | 学科分类 | "基础数学" |
| data.items[].courseCover | String | 课程封面存储路径 | "course/1234567890/cover.jpg" |
| data.items[].courseCoverUrl | String | 课程封面预览URL（根据courseCover动态生成） | "http://example.com/course/1234567890/cover.jpg?X-Amz-Algorithm=..." |
| data.items[].promoVideo | String | 宣传视频存储路径 | "course/1234567890/promo.mp4" |
| data.items[].promoVideoUrl | String | 宣传视频预览URL（根据promoVideo动态生成） | "http://example.com/course/1234567890/promo.mp4?X-Amz-Algorithm=..." |
| data.items[].startDate | String | 开始日期 | "2025-02-01" |
| data.items[].endDate | String | 结束日期 | "2025-06-30" |
| data.items[].creditSetting | BigDecimal | 学分设置 | 4.0 |
| data.items[].creditHoursSetting | Integer | 学时设置 | 64 |
| data.items[].publicSetting | String | 公开设置，char(1)枚举值：'0'=不公开, '1'=范围公开, '2'=全网公开 | "2" |
| data.items[].resourcePermission | String | 资源权限，char(1)枚举值：'0'=仅查看, '1'=可查看和下载 | "1" |
| data.items[].allowViewAfterEnd | String | 结束后允许查看 | "1" |
| data.items[].description | String | 课程描述 | "高等数学基础课程" |
| data.items[].courseOverview | String | 课程概述 | "本课程是高等数学的基础课程..." |
| data.items[].courseKeywords | String | 课程关键词 | "微积分,数学,基础" |
| data.items[].teachingObjectives | String | 授课目标 | "通过本课程学习..." |
| data.items[].prerequisiteKnowledge | String | 预备知识 | "需要具备高中数学基础" |
| data.items[].summaryReferences | String | 参考资料 | "《高等数学》同济大学出版社" |
| data.items[].studentCount | Integer | 学生数量 | 100 |
| data.items[].status | Integer | 课程状态 | 0 |
| data.items[].createBy | Object | 创建用户 | - |
| data.items[].createBy.userId | String | 用户ID | "1" |
| data.items[].createBy.userName | String | 用户名 | "张三" |
| data.items[].createBy.avatar | String | 头像 | "/uploads/avatar/zhang.jpg" |
| data.items[].updateBy | Object | 更新用户 | - |
| data.items[].updateBy.userId | String | 用户ID | "1" |
| data.items[].updateBy.userName | String | 用户名 | "张三" |
| data.items[].updateBy.avatar | String | 头像 | "/uploads/avatar/zhang.jpg" |
| data.total | Long | 总记录数 | 20 |
| data.page | Integer | 当前页码 | 1 |
| data.pageSize | Integer | 每页大小 | 20 |
| data.totalPages | Integer | 总页数 | 1 |

#### 响应示例

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "items": [
      {
        "courseId": 1,
        "courseName": "高等数学课",
        "courseCategory": {
          "categoryId": "1",
          "categoryName": "数学类"
        },
        "subjectCategory": "基础数学",
        "courseCover": "course/1234567890/cover.jpg",
        "courseCoverUrl": "http://example.com/course/1234567890/cover.jpg?X-Amz-Algorithm=...",
        "promoVideo": "course/1234567890/promo.mp4",
        "promoVideoUrl": "http://example.com/course/1234567890/promo.mp4?X-Amz-Algorithm=...",
        "startDate": "2025-02-01",
        "endDate": "2025-06-30",
        "creditSetting": 4.0,
        "creditHoursSetting": 64,
        "publicSetting": "2",
        "resourcePermission": "1",
        "allowViewAfterEnd": "1",
        "description": "高等数学基础课程",
        "courseOverview": "本课程是高等数学的基础课程，主要介绍微积分的基本概念和方法",
        "courseKeywords": "微积分,数学,基础",
        "teachingObjectives": "通过本课程学习，学生应掌握微积分的基本概念、方法和应用",
        "prerequisiteKnowledge": "需要具备高中数学基础",
        "summaryReferences": "《高等数学》同济大学出版社",
        "studentCount": 100,
        "status": 0,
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
     "total": 20,
     "page": 1,
     "pageSize": 20,
     "totalPages": 1
   }
 }
```

### 1.3 获取课程详细信息

- **接口地址**: `GET /api/course/courses/{courseId}`
- **接口描述**: 获取课程详细信息
- **调用位置**: 课程详情页面 (`CourseDetail.vue`) 中的 `loadCourseInfo()` 函数，页面初始化时调用
- **代码位置**: `AirpCourseController.getInfo`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |

#### 请求示例

```
GET /api/course/courses/1
```

#### 返回参数

| 参数名 | 类型 | 说明 | 示例值 |
|--------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "获取成功" |
| data | Object | 课程详细信息 | - |
| data.courseId | Long | 课程ID | 1 |
| data.courseName | String | 课程名称 | "高等数学" |
| data.courseCategory | String | 课程分类 | "MATHEMATICS" |
| data.subjectCategory | String | 学科分类 | "基础数学" |
| data.courseCover | String | 课程封面存储路径 | "course/1234567890/cover.jpg" |
| data.courseCoverUrl | String | 课程封面预览URL（根据courseCover动态生成） | "http://example.com/course/1234567890/cover.jpg?X-Amz-Algorithm=..." |
| data.promoVideo | String | 宣传视频存储路径 | "course/1234567890/promo.mp4" |
| data.promoVideoUrl | String | 宣传视频预览URL（根据promoVideo动态生成） | "http://example.com/course/1234567890/promo.mp4?X-Amz-Algorithm=..." |
| data.startDate | String | 开始日期 | "2025-02-01" |
| data.endDate | String | 结束日期 | "2025-06-30" |
| data.creditSetting | BigDecimal | 学分设置 | 4.0 |
| data.creditHoursSetting | Integer | 学时设置 | 64 |
| data.publicSetting | String | 公开设置，char(1)枚举值：'0'=不公开, '1'=范围公开, '2'=全网公开 | "2" |
| data.resourcePermission | String | 资源权限，char(1)枚举值：'0'=仅查看, '1'=可查看和下载 | "1" |
| data.allowViewAfterEnd | String | 结束后允许查看 | "1" |
| data.description | String | 课程描述 | "高等数学基础课程" |
| data.courseOverview | String | 课程概述 | "本课程是高等数学的基础课程..." |
| data.courseKeywords | Array | 课程关键词 | ["微积分", "数学", "基础"] |
| data.teachingObjectives | String | 授课目标 | "通过本课程学习..." |
| data.prerequisiteKnowledge | String | 预备知识 | "需要具备高中数学基础" |
| data.summaryReferences | String | 参考资料 | "《高等数学》同济大学出版社" |
| data.status | String | 课程状态 | "1" |
| data.createBy | Object | 创建用户 | - |
| data.updateBy | Object | 更新用户 | - |

#### 响应示例

```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "courseId": 1,
    "courseName": "高等数学",
    "courseCategory": "MATHEMATICS",
    "subjectCategory": "基础数学",
    "courseCover": "course/1234567890/cover.jpg",
    "courseCoverUrl": "http://example.com/course/1234567890/cover.jpg?X-Amz-Algorithm=...",
    "promoVideo": "course/1234567890/promo.mp4",
    "promoVideoUrl": "http://example.com/course/1234567890/promo.mp4?X-Amz-Algorithm=...",
    "startDate": "2025-02-01",
    "endDate": "2025-06-30",
    "creditSetting": 4.0,
    "creditHoursSetting": 64,
    "publicSetting": "2",
    "resourcePermission": "1",
    "allowViewAfterEnd": "1",
    "description": "高等数学基础课程，包含微积分、线性代数等内容",
    "courseOverview": "本课程是高等数学的基础课程，主要介绍微积分的基本概念和方法",
    "courseKeywords": "微积分,数学,基础",
    "teachingObjectives": "通过本课程学习，学生应掌握微积分的基本概念、方法和应用",
    "prerequisiteKnowledge": "需要具备高中数学基础",
    "summaryReferences": "《高等数学》同济大学出版社",
    "status": "1",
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
}
```

### 1.4 新增课程

- **接口地址**: `POST /api/course/courses`
- **接口描述**: 新增课程
- **调用位置**: 新建课程页面 (`NewCourse.vue`) 中的 `handleConfirm()` 函数，用户点击"确认"按钮时调用
- **代码位置**: `AirpCourseController.add`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseName | String | 是 | 课程名称 | "高等数学" |
| courseCategory | String | 否 | 课程分类 | "MATHEMATICS" |
| subjectCategory | String | 否 | 学科分类 | "基础数学" |
| courseCover | String | 否 | 课程封面图片路径 | "/uploads/course/cover/math.jpg" |
| promoVideo | String | 否 | 宣传视频存储路径 | "course/1234567890/promo.mp4" |
| startDate | Date | 否 | 课程开始日期，格式yyyy-MM-dd | "2025-02-01" |
| endDate | Date | 否 | 课程结束日期，格式yyyy-MM-dd | "2025-06-30" |
| creditSetting | BigDecimal | 否 | 学分设置 | 4.0 |
| creditHoursSetting | Integer | 否 | 学时设置 | 64 |
| publicSetting | String | 否 | 课程公开设置，char(1)枚举值：'0'=不公开, '1'=范围公开, '2'=全网公开 | "2" |
| resourcePermission | String | 否 | 资源权限设置，char(1)枚举值：'0'=仅查看, '1'=可查看和下载 | "1" |
| allowViewAfterEnd | String | 否 | 课程结束后允许查看 | "1" |
| description | String | 否 | 课程描述 | "高等数学基础课程" |
| courseOverview | String | 否 | 课程概述 | "本课程是高等数学的基础课程，主要介绍微积分的基本概念和方法" |
| courseKeywords | String | 否 | 课程关键词，逗号分隔 | "微积分,数学,基础" |
| teachingObjectives | String | 否 | 授课目标 | "通过本课程学习，学生应掌握微积分的基本概念、方法和应用" |
| prerequisiteKnowledge | String | 否 | 预备知识 | "需要具备高中数学基础" |
| summaryReferences | String | 否 | 参考资料 | "《高等数学》同济大学出版社" |

#### 公开设置可选值（char(1)枚举）

| 枚举值 | 说明 |
|--------|------|
| '0' | 不公开 - 仅课程相关人员可访问 |
| '1' | 范围公开 - 指定范围内用户可访问 |
| '2' | 全网公开 - 所有用户都可以访问 |

#### 资源权限设置可选值（char(1)枚举）

| 枚举值 | 说明 |
|--------|------|
| '0' | 仅查看 - 只能查看资源，不能下载 |
| '1' | 可查看和下载 - 可以查看和下载资源 |

#### 请求示例

```json
{
  "courseName": "高等数学",
  "courseCategory": "MATHEMATICS",
  "subjectCategory": "基础数学",
  "courseCover": "/uploads/course/cover/math.jpg",
  "promoVideo": "course/1234567890/promo.mp4",
  "startDate": "2025-02-01",
  "endDate": "2025-06-30",
  "creditSetting": 4.0,
  "creditHoursSetting": 64,
  "publicSetting": "2",
  "resourcePermission": "1",
  "allowViewAfterEnd": "1",
  "description": "高等数学基础课程",
  "courseOverview": "本课程是高等数学的基础课程，主要介绍微积分的基本概念和方法",
  "courseKeywords": "微积分,数学,基础",
  "teachingObjectives": "通过本课程学习，学生应掌握微积分的基本概念、方法和应用",
  "prerequisiteKnowledge": "需要具备高中数学基础",
  "summaryReferences": "《高等数学》同济大学出版社"
}
```

#### 响应示例

```json
{
  "code": 200,
  "message": "课程创建成功",
  "data": {
    "courseId": 1
  }
}
```

### 1.5 修改课程

- **接口地址**: `PUT /api/course/courses/{courseId}`
- **接口描述**: 修改课程信息
- **调用位置**: 课程基本信息组件 (`CourseBasicInfo.vue`) 中的课程编辑功能，用户修改课程信息后保存时调用
- **代码位置**: `AirpCourseController.edit`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |
| courseName | String | 否 | 课程名称 | "高等数学（修订版）" |
| courseCategory | String | 否 | 课程分类 | "MATHEMATICS" |
| subjectCategory | String | 否 | 学科分类 | "基础数学" |
| courseCover | String | 否 | 课程封面图片路径 | "/uploads/course/cover/math.jpg" |
| startDate | Date | 否 | 课程开始日期 | "2025-02-01" |
| endDate | Date | 否 | 课程结束日期 | "2025-06-30" |
| creditSetting | BigDecimal | 否 | 学分设置 | 4.0 |
| creditHoursSetting | Integer | 否 | 学时设置 | 64 |
| publicSetting | String | 否 | 课程公开设置，char(1)枚举值：'0'=不公开, '1'=范围公开, '2'=全网公开 | "2" |
| resourcePermission | String | 否 | 资源权限设置，char(1)枚举值：'0'=仅查看, '1'=可查看和下载 | "1" |
| allowViewAfterEnd | String | 否 | 课程结束后允许查看 | "1" |
| description | String | 否 | 课程描述 | "更新后的课程描述" |
| courseOverview | String | 否 | 课程概述 | "本课程是高等数学的基础课程，主要介绍微积分的基本概念和方法" |
| courseKeywords | String | 否 | 课程关键词，逗号分隔 | "微积分,数学,基础" |
| teachingObjectives | String | 否 | 授课目标 | "通过本课程学习，学生应掌握微积分的基本概念、方法和应用" |
| prerequisiteKnowledge | String | 否 | 预备知识 | "需要具备高中数学基础" |
| summaryReferences | String | 否 | 参考资料 | "《高等数学》同济大学出版社" |

#### 请求示例

```json
{
  "courseId": 1,
  "courseName": "高等数学（修订版）",
  "description": "更新后的课程描述",
  "courseOverview": "本课程是高等数学的基础课程，主要介绍微积分的基本概念和方法",
  "courseKeywords": "微积分,数学,基础",
  "teachingObjectives": "通过本课程学习，学生应掌握微积分的基本概念、方法和应用",
  "prerequisiteKnowledge": "需要具备高中数学基础",
  "summaryReferences": "《高等数学》同济大学出版社"
}
```

#### 响应示例

```json
{
  "code": 200,
  "message": "课程修改成功",
  "data": null
}
```

### 1.6 删除课程

- **接口地址**: `DELETE /api/course/courses`
- **接口描述**: 删除课程，支持批量删除
- **调用位置**: 课程管理页面 (`CourseManagement.vue`) - 课程列表组件 (`CourseList.vue`) 中的 `handleDeleteCourse()` 函数，用户点击删除按钮时调用
- **代码位置**: `AirpCourseController.remove`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseIds | Long[] | 是 | 课程ID数组（请求体中传递） | [1,2,3] |

#### 请求示例

```json
DELETE /api/course/courses
Content-Type: application/json

{
  "courseIds": [1, 2, 3]
}
```

#### 响应示例

```json
{
  "code": 200,
  "message": "课程删除成功",
  "data": null
}
```

### 1.7 批量移动课程到分类

- **接口地址**: `POST /api/course/courses/move`
- **接口描述**: 将多个课程批量移动到指定课程分类下
- **调用位置**: 课程管理页面 (`CourseManagement.vue`) - 批量操作中的"移动到分类"功能
- **代码位置**: `AirpCourseController.moveCourses`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseIds | Long[] | 是 | 课程ID数组（请求体中传递） | [1, 2, 3] |
| targetCategoryId | Long | 是 | 目标课程分类ID | 1001 |
| targetCategoryName | String | 否 | 目标课程分类名 | "数学类" |

#### 请求示例

```json
POST /api/course/courses/move
Content-Type: application/json

{
  "courseIds": [1, 2, 3],
  "targetCategoryId": 1001,
  "targetCategoryName": "数学类"
}
```

#### 返回参数

| 参数名 | 类型 | 说明 | 示例值 |
|--------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "课程移动成功" |
| data | Object | 响应数据 | - |
| data.successCount | Integer | 成功移动的课程数量 | 3 |

#### 响应示例

```json
{
  "code": 200,
  "message": "课程移动成功",
  "data": {
    "successCount": 3
  }
}
```

### 1.8 创建课程子版本

- **接口地址**: `POST /api/course/courses/{courseId}/versions`
- **接口描述**: 创建课程子版本。选中某个课程，填写版本号、版本名称、版本描述等信息后，系统会完整复制当前课程的所有内容（包括课程基本信息、课程目录、课程下关联的资源、课程关联的作业、教学团队等），并创建一条新的课程记录。同时在课程子版本表中写入一条关联记录，用于记录版本关系。
- **调用位置**: 课程管理页面 (`CourseManagement.vue`) - 课程操作菜单中的"创建子版本"功能，用户点击"创建子版本"按钮时调用
- **代码位置**: `AirpCourseController.createVersion`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 原始课程ID（路径参数） | 1 |
| versionCode | String | 是 | 版本号（如：1.0, 1.1, 2.0.1） | "1.1" |
| versionName | String | 否 | 版本名称 | "2025春季修订版" |
| versionDescription | String | 否 | 版本描述 | "针对2025春季学期的教学内容进行了优化和更新" |
| parentVersionId | Long | 否 | 父版本关系ID（用于版本链，不传则自动识别） | 1001 |

#### 版本号格式说明

版本号支持以下格式：
- 主版本号：如 "1.0", "2.0"
- 次版本号：如 "1.1", "1.2"
- 修订版本号：如 "1.1.1", "2.0.1"

#### 复制内容说明

创建子版本时，系统会完整复制以下内容：
1. **课程基本信息**：课程名称、课程分类、学科分类、课程封面、开始/结束日期、学分设置、学时设置、公开设置、资源权限、课程描述、课程概述、课程关键词、授课目标、预备知识、参考资料等
2. **课程目录**：所有目录结构（包括子目录）及其层级关系
3. **目录资源**：所有目录下关联的资源及其设置（是否必学、关联知识点等）
4. **目录作业**：所有目录下关联的作业及其设置（是否必学、关联知识点、学生分组布置等）
5. **教学团队**：课程关联的教师团队信息
6. **学生分组**：课程的学生分组信息（仅分组结构，不包含学生）

**注意**：
- 复制后的课程状态为草稿状态（status=0）
- 复制后的课程名称会自动添加版本号后缀，如："高等数学（1.1）"
- 资源文件不会重复上传，新版本课程会关联到相同的资源文件
- 作业不会重复创建，新版本课程会关联到相同的作业（只复制课程与作业的关联关系，不复制作业本身）

#### 请求示例

```json
POST /api/course/courses/1/versions
Content-Type: application/json

{
  "versionCode": "1.1",
  "versionName": "2025春季修订版",
  "versionDescription": "针对2025春季学期的教学内容进行了优化和更新，增加了新的练习题目和教学资源",
  "parentVersionId": null
}
```

#### 返回参数

| 参数名 | 类型 | 说明 | 示例值 |
|--------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "课程子版本创建成功" |
| data | Object | 响应数据 | - |
| data.versionId | Long | 版本关系ID | 1001 |
| data.originalCourseId | Long | 原始课程ID | 1 |
| data.versionCourseId | Long | 版本课程ID（新创建的课程ID） | 101 |
| data.versionCode | String | 版本号 | "1.1" |
| data.versionName | String | 版本名称 | "2025春季修订版" |
| data.versionDescription | String | 版本描述 | "针对2025春季学期的教学内容进行了优化和更新" |
| data.isCurrent | Integer | 是否为当前版本（0-否，1-是） | 0 |

#### 响应示例

```json
{
  "code": 200,
  "message": "课程子版本创建成功",
  "data": {
    "versionId": 1001,
    "originalCourseId": 1,
    "versionCourseId": 101,
    "versionCode": "1.1",
    "versionName": "2025春季修订版",
    "versionDescription": "针对2025春季学期的教学内容进行了优化和更新，增加了新的练习题目和教学资源",
    "isCurrent": 0
  }
}
```

#### 错误响应示例

**版本号已存在**
```json
{
  "code": 2007,
  "message": "该版本号已存在，请使用其他版本号",
  "data": null
}
```

**课程不存在**
```json
{
  "code": 1005,
  "message": "原始课程不存在",
  "data": null
}
```

---

## 2. 学生分组管理接口

### 2.1 获取学生分组

- **接口地址**: `GET /api/course/courses/{courseId}/groups`
- **接口描述**: 获取课程内的学生分组列表
- **调用位置**: 学生管理页面 (`StudentManagement.vue`) 中的 `loadGroups()` 函数，组件挂载时调用，用于显示分组列表
- **代码位置**: `AirpCourseGroupController.list`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |

#### 请求示例

```
GET /api/course/courses/1/groups
```

#### 响应示例

```json
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "groupId": 1,
      "courseId": 1,
      "groupName": "第一组",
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
      "groupId": 2,
      "courseId": 1,
      "groupName": "第二组",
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

### 2.2 新增学生分组

- **接口地址**: `POST /api/course/courses/{courseId}/groups`
- **接口描述**: 新增学生分组
- **调用位置**: 学生管理页面 (`StudentManagement.vue`) 中的 `handleAddGroup()` 函数，用户点击"新增分组"按钮时调用
- **代码位置**: `AirpCourseGroupController.add`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |
| groupName | String | 是 | 分组名称 | "第一组" |

#### 请求示例

```json
POST /api/course/courses/1/groups
{
  "groupName": "第一组"
}
```

#### 响应示例

```json
{
  "code": 200,
  "message": "分组创建成功",
  "data": {
    "groupId": 1
  }
}
```

### 2.3 修改学生分组

- **接口地址**: `PUT /api/course/courses/{courseId}/groups/{groupId}`
- **接口描述**: 修改学生分组信息
- **调用位置**: 学生管理页面 (`StudentManagement.vue`) 中的 `handleEditGroup()` 函数，用户修改分组名称后保存时调用
- **代码位置**: `AirpCourseGroupController.edit`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |
| groupId | Long | 是 | 分组ID | 1 |
| groupName | String | 是 | 分组名称 | "第一组（修改）" |

#### 请求示例

```json
PUT /api/course/courses/1/groups/1
{
  "groupName": "第一组（修改）"
}
```

#### 响应示例

```json
{
  "code": 200,
  "message": "分组修改成功",
  "data": null
}
```

### 2.4 删除学生分组

- **接口地址**: `DELETE /api/course/courses/{courseId}/groups`
- **接口描述**: 批量删除学生分组
- **调用位置**: 学生管理页面 (`StudentManagement.vue`) 中的 `handleDeleteGroup()` 函数，用户点击删除按钮时调用
- **代码位置**: `AirpCourseGroupController.remove`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |
| groupIds | Long[] | 是 | 分组ID数组（请求体中传递） | [1, 2, 3] |

#### 请求示例

```json
DELETE /api/course/courses/1/groups
Content-Type: application/json

{
  "groupIds": [1, 2, 3]
}
```

#### 响应示例

```json
{
  "code": 200,
  "message": "分组删除成功",
  "data": null
}
```

### 2.5 批量添加学生到分组

- **接口地址**: `PUT /api/course/courses/{courseId}/groups/{groupId}/students`
- **接口描述**: 批量添加学生到分组，可以将多个学生分配到同一个分组
- **调用位置**: 学生管理页面 (`StudentManagement.vue`) 中的学生分组分配功能，用户将选中的学生分配到指定分组时调用
- **代码位置**: `AirpCourseGroupController.setGroupStudents`
- **特殊说明**: 如果 `groupId` 为 `0`，表示不指定分组（将学生设置为未分组状态）

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |
| groupId | Long | 是 | 分组ID（传0表示不指定分组） | 1 或 0 |
| studentIds | Long[] | 是 | 学生ID数组 | [1, 2, 3] |

#### 请求示例

**指定分组**
```json
PUT /api/course/courses/1/groups/1/students
{
  "studentIds": [1, 2, 3, 4, 5]
}
```

**不指定分组（设置为未分组）**
```json
PUT /api/course/courses/1/groups/0/students
{
  "studentIds": [1, 2, 3, 4, 5]
}
```

#### 响应示例

```json
{
  "code": 200,
  "message": "学生分组设置成功",
  "data": null
}
```

### 2.6 批量删除分组下的学生

- **接口地址**: `DELETE /api/course/courses/{courseId}/groups/{groupId}/students`
- **接口描述**: 批量删除分组下的学生，可以从分组中移除多个学生
- **调用位置**: 学生管理页面 (`StudentManagement.vue`) 中的学生分组管理功能，用户将选中的学生从分组中移除时调用
- **代码位置**: `AirpCourseGroupController.removeGroupStudents`
- **特殊说明**: 如果 `groupId` 为 `0`，表示不指定分组（从任意分组中移除学生，学生将变为未分组状态）

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |
| groupId | Long | 是 | 分组ID（传0表示不指定分组，从任意分组移除） | 1 或 0 |
| studentIds | Long[] | 是 | 学生ID数组（请求体中传递） | [1, 2, 3] |

#### 请求示例

**指定分组**
```json
DELETE /api/course/courses/1/groups/1/students
Content-Type: application/json

{
  "studentIds": [1, 2, 3, 4, 5]
}
```

**不指定分组（从任意分组移除）**
```json
DELETE /api/course/courses/1/groups/0/students
Content-Type: application/json

{
  "studentIds": [1, 2, 3, 4, 5]
}
```

#### 响应示例

```json
{
  "code": 200,
  "message": "学生分组删除成功",
  "data": null
}
```

### 2.7 批量移动学生到指定分组

- **接口地址**: `POST /api/course/courses/{courseId}/students/move`
- **接口描述**: 批量移动学生到指定分组，支持批量移动。如果学生已经在目标分组下，后端自动跳过，不返回失败信息
- **调用位置**: 学生管理页面 (`StudentManagement.vue`) 中的学生分组移动功能，用户将选中的学生移动到指定分组时调用
- **代码位置**: `AirpCourseGroupController.moveGroupStudents`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |
| sourceGroupId | Long | 否 | 源分组ID，不传则忽略源分组限制 | 1 |
| targetGroupId | Long | 是 | 目标分组ID | 2 |
| studentIds | Long[] | 是 | 学生ID数组 | [1, 2, 3] |

#### 请求示例

```json
POST /api/course/courses/1/students/move
{
  "sourceGroupId": 1,
  "targetGroupId": 2,
  "studentIds": [1, 2, 3, 4, 5]
}
```

#### 响应示例

```json
{
  "code": 200,
  "message": "学生移动成功",
  "data": null
}
```

### 2.8 获取学生列表 【待再次确认接口文档后再补充返回结构】

- **接口地址**: `GET /api/course/courses/{courseId}/students`
- **接口描述**: 获取课程的学生列表，支持按分组ID过滤。如果不传分组ID，则获取该课程下的所有学生列表
- **调用位置**: 学生管理页面 (`StudentManagement.vue`) 中的组件挂载时调用，用于显示已关联的学生列表
- **代码位置**: `AirpCourseController.getCourseStudents`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |
| groupIds | Long[] | 否 | 分组ID数组，不传则获取所有学生 | [1, 2] |

#### 请求示例

```
GET /api/course/courses/1/students?groupIds=1&groupIds=2
```

#### 响应示例

```json
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "studentId": 1,
      "studentName": "李同学",
      "studentCode": "S001",
      "className": "2023届1班",
      "deptName": "机械工程学院",
      "joinTime": "2025-01-01 10:00:00",
      "groupId": 1,
      "groupName": "第一组"
    }
  ]
}
```

---

## 3. 教学团队管理接口

### 3.1 获取课程已关联的教师团队 【待再次确认接口文档后再补充返回结构】

- **接口地址**: `GET /api/course/courses/{courseId}/teachers`
- **接口描述**: 获取课程已关联的教师团队
- **调用位置**: 课程概述页面 (`CourseOverview.vue`) 中的 `loadCourseSummaryData()` 函数，加载课程概述时同时加载教学团队信息
- **代码位置**: `AirpCourseController.getCourseTeachers`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |

#### 请求示例

```
GET /api/course/courses/1/teachers
```

#### 响应示例

```json
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "teacherId": 1,
      "teacherName": "张教授",
      "username": "zhang_prof",
      "roleName": "主讲教师",
      "deptName": "机械工程学院",
      "headUrl": "/uploads/avatar/zhang.jpg",
      "sortOrder": 1
    }
  ]
}
```

### 3.2 获取教师列表（按部门） 【待再次确认接口文档后再补充返回结构】

- **接口地址**: `GET /api/course/teachers`
- **接口描述**: 获取教师列表（对接外部组织服务，全部列出，非树状）
- **调用位置**: 教师选择器对话框 (`TeacherSelectorDialog.vue`) 中，根据选择的部门获取该部门的教师列表
- **代码位置**: `AirpCourseController.getTeachersByDept`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| deptId | String | 是 | 部门ID | "1" |
| search | String | 否 | 搜索关键词 | "张" |
| page | Integer | 否 | 页码，默认1 | 1 |
| size | Integer | 否 | 页尺寸，默认10 | 10 |

#### 请求示例

```
GET /api/course/teachers?deptId=1&search=张&page=1&size=10
```

#### 响应示例

```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "items": [
      {
        "teacherId": 1,
        "teacherName": "张教授",
        "teacherCode": "T001",
        "deptName": "机械工程学院",
        "title": "教授",
        "email": "zhang@example.com"
      }
    ],
    "total": 20,
    "page": 1,
    "size": 10
  }
}
```

### 3.3 批量设置课程教师团队

- **接口地址**: `PUT /api/course/courses/{courseId}/teachers`
- **接口描述**: 批量设置课程的教师团队，会替换原有的教师关联关系
- **调用位置**: 课程概述页面 (`CourseOverview.vue`) 中的教师团队管理功能，用户设置教师团队时调用
- **代码位置**: `AirpCourseController.setCourseTeachers`
- **接口说明**: 教师数据来源于组织架构服务（`/api/org/teachers`接口），教师对象包含：id、name、username、phone、deptName、roleName 等字段

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID（路径参数） | 1 |
| teacherIds | String[] | 是 | 教师ID数组 | ["1972284642153336835", "1972284642153336834"] |
| incharge | String[] | 否 | 负责人ID数组 | ["1972284642153336835"] |

#### 请求示例

```json
PUT /api/course/courses/1/teachers
{
  "teacherIds": ["1972284642153336835", "1972284642153336834"],
  "incharge": ["1972284642153336835"]
}
```

#### 响应示例

```json
{
  "code": 200,
  "message": "设置教师团队成功",
  "data": null
}
```

---

## 6. 课程目录管理接口

### 6.1 获取课程目录列表

- **接口地址**: `GET /api/course/courses/{courseId}/categories`
- **接口描述**: 获取课程目录列表（平铺返回，非树形结构）
- **调用位置**: 课程目录页面 (`CourseCatalog.vue`) 中的目录树初始化，组件挂载时调用
- **代码位置**: `AirpCourseCatalogController.tree`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |

#### 请求示例

```
GET /api/course/courses/1/categories
```

#### 响应示例

```json
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "categoryId": 1,
      "categoryName": "第一章 函数与极限",
      "type": "catalog",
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
      "categoryName": "第二章 导数与微分",
      "type": "catalog",
      "parentId": 0,
      "sortOrder": 2,
      "createBy": {
        "userId": "2",
        "userName": "李四",
        "avatar": "/uploads/avatar/li.jpg"
      },
      "updateBy": {
        "userId": "2",
        "userName": "李四",
        "avatar": "/uploads/avatar/li.jpg"
      }
    },
    {
      "categoryId": 3,
      "categoryName": "1.1 函数的概念",
      "type": "catalog",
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

### 6.2 创建目录

- **接口地址**: `POST /api/course/courses/{courseId}/categories`
- **接口描述**: 创建目录
- **调用位置**: 课程目录页面 (`CourseCatalog.vue`) 中的 `onConfirmAdd()` 函数，用户确认创建目录时调用
- **代码位置**: `AirpCourseCatalogController.create`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |
| categoryName | String | 是 | 目录名称 | "1.3 极限的运算" |
| parentId | Long | 否 | 父节点ID，不传表示创建根目录 | 1 |

#### 请求示例

```json
POST /api/course/courses/1/categories
{
  "categoryName": "1.3 极限的运算",
  "parentId": 1
}
```

#### 响应示例

```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "categoryId": 5
  }
}
```

### 6.3 修改目录

- **接口地址**: `PUT /api/course/courses/{courseId}/categories/{categoryId}`
- **接口描述**: 修改目录信息
- **调用位置**: 课程目录页面修改目录名称时调用
- **代码位置**: `AirpCourseCatalogController.update`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |
| categoryId | Long | 是 | 目录ID | 1 |
| categoryName | String | 否 | 目录名称 | "1.3 极限的运算（修订版）" |

#### 请求示例

```json
PUT /api/course/courses/1/categories/1
{
  "categoryName": "1.3 极限的运算（修订版）"
}
```

#### 响应示例

```json
{
  "code": 200,
  "message": "修改成功",
  "data": null
}
```

### 6.4 删除目录

- **接口地址**: `DELETE /api/course/courses/{courseId}/categories`
- **接口描述**: 批量删除目录（软删除）
- **调用位置**: 课程目录页面删除目录时调用
- **代码位置**: `AirpCourseCatalogController.remove`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |
| categoryIds | Long[] | 是 | 目录ID数组（请求体中传递） | [1, 2, 3] |

#### 请求示例

```json
DELETE /api/course/courses/1/categories
Content-Type: application/json

{
  "categoryIds": [1, 2, 3]
}
```

#### 响应示例

```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

### 6.5 获取目录作业基础设置

- **接口地址**: `GET /api/course/courses/{courseId}/categories/{categoryId}/settings`
- **接口描述**: 获取指定目录的作业基础设置
- **调用位置**: 课程目录页面查看或编辑作业基础设置时调用
- **代码位置**: `AirpCourseCatalogController.getHomeworkSettings`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |
| categoryId | Long | 是 | 目录ID | 1 |

#### 请求示例

```
GET /api/course/courses/1/categories/1/settings
```

#### 响应示例

```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "categoryId": 1,
    "homeworkDeadline": "2025-03-31",
    "homeworkTaskUnit": "students",
    "homeworkAllowResubmission": 0,
    "homeworkRemindBeforeEndEnabled": 0,
    "homeworkRemindBeforeEndHours": 24,
    "homeworkRemindIntervalEnabled": 0,
    "homeworkRemindIntervalHours": 48,
    "homeworkPassingScore": 60,
    "homeworkAllowRedoBeforeDeadline": 1,
    "homeworkRedoTimes": 0,
    "homeworkBestScoreHighest": 0,
    "homeworkAllowViewAnswersBeforeGrade": 1,
    "homeworkAllowViewScore": 1,
    "homeworkShowCorrectnessOnRedo": 1,
    "homeworkShuffleQuestions": 1
  }
}
```

### 6.6 修改目录作业基础设置

- **接口地址**: `PUT /api/course/courses/{courseId}/categories/{categoryId}/settings`
- **接口描述**: 修改指定目录的作业基础设置
- **调用位置**: 课程目录页面修改作业基础设置时调用
- **代码位置**: `AirpCourseCatalogController.updateHomeworkSettings`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |
| categoryId | Long | 是 | 目录ID | 1 |
| homeworkDeadline | String | 否 | 作业截止时间（格式yyyy-MM-dd） | "2025-03-31" |
| homeworkTaskUnit | String | 否 | 任务对象（students/teachers） | "students" |
| homeworkAllowResubmission | Integer | 否 | 允许补交（0否 1是） | 0 |
| homeworkRemindBeforeEndEnabled | Integer | 否 | 作业结束前提醒是否开启（0否 1是） | 0 |
| homeworkRemindBeforeEndHours | Integer | 否 | 作业结束前提醒小时数 | 24 |
| homeworkRemindIntervalEnabled | Integer | 否 | 期间间隔提醒是否开启（0否 1是） | 0 |
| homeworkRemindIntervalHours | Integer | 否 | 期间间隔提醒小时数 | 48 |
| homeworkPassingScore | Integer | 否 | 及格分数 | 60 |
| homeworkAllowRedoBeforeDeadline | Integer | 否 | 截止前允许重做（0否 1是） | 1 |
| homeworkRedoTimes | Integer | 否 | 允许重做次数 | 0 |
| homeworkBestScoreHighest | Integer | 否 | 取最佳得分（0否 1是） | 0 |
| homeworkAllowViewAnswersBeforeGrade | Integer | 否 | 评分前允许查看答案（0否 1是） | 1 |
| homeworkAllowViewScore | Integer | 否 | 允许查看分数（0否 1是） | 1 |
| homeworkShowCorrectnessOnRedo | Integer | 否 | 重做时显示对错（0否 1是） | 1 |
| homeworkShuffleQuestions | Integer | 否 | 打乱题目顺序（0否 1是） | 1 |

#### 请求示例

```json
PUT /api/course/courses/1/categories/1/settings
{
  "homeworkDeadline": "2025-03-31",
  "homeworkTaskUnit": "students",
  "homeworkAllowResubmission": 0,
  "homeworkPassingScore": 60,
  "homeworkAllowRedoBeforeDeadline": 1
}
```

#### 响应示例

```json
{
  "code": 200,
  "message": "修改成功",
  "data": null
}
```

---

## 7. 课程目录资源管理接口

### 7.1 查询目录下的资源列表

- **接口地址**: `GET /api/course/courses/{courseId}/categories/{categoryId}/resources`
- **接口描述**: 查询目录下的资源列表（分页接口）
- **调用位置**: 课程目录页面选择目录节点时，获取该目录下的资源列表
- **代码位置**: `AirpCourseCatalogResourceController.list`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |
| categoryId | Long | 是 | 目录ID | 1 |
| page | Integer | 否 | 页码，默认1 | 1 |
| size | Integer | 否 | 每页大小，默认20 | 20 |

#### 请求示例

```
GET /api/course/courses/1/categories/1/resources?page=1&size=20
```

#### 返回参数

| 参数名 | 类型 | 说明 | 示例值 |
|--------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "查询成功" |
| data | Object | 响应数据 | - |
| data.items | Array | 资源列表数组 | - |
| data.items[].relationId | Long | 关联关系ID | 1 |
| data.items[].resourceId | Long | 资源ID | 1 |
| data.items[].resourceName | String | 资源名称（文件名） | "高等数学课件.pdf" |
| data.items[].fileType | String | 文件类型 | "pdf" |
| data.items[].fileSize | Long | 文件大小（字节） | 1024000 |
| data.items[].filePath | String | 文件路径 | "/uploads/resources/2025/01/高等数学课件.pdf" |
| data.items[].isRequired | Integer | 是否必学（0否 1是） | 1 |
| data.items[].knowledgePoint | String | 关联知识点 | "函数与极限,导数与微分" |
| data.total | Long | 总记录数 | 10 |
| data.page | Integer | 当前页码 | 1 |
| data.pageSize | Integer | 每页大小 | 20 |
| data.totalPages | Integer | 总页数 | 1 |

#### 响应示例

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "items": [
      {
        "relationId": 1,
        "resourceId": 1,
        "resourceName": "高等数学课件.pdf",
        "fileType": "pdf",
        "fileSize": 1024000,
        "filePath": "/uploads/resources/2025/01/高等数学课件.pdf",
        "isRequired": 1,
        "knowledgePoint": "函数与极限,导数与微分"
      }
    ],
    "total": 10,
    "page": 1,
    "pageSize": 20,
    "totalPages": 1
  }
}
```

### 7.2 添加目录资源

- **接口地址**: `POST /api/course/courses/{courseId}/categories/{categoryId}/resources`
- **接口描述**: 为目录添加资源，支持批量添加
- **调用位置**: 课程目录页面选择目录后添加资源时调用
- **代码位置**: `AirpCourseCatalogResourceController.add`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |
| categoryId | Long | 是 | 目录ID | 1 |
| resourceIds | Long[] | 是 | 资源ID数组 | [1, 2, 3] |

#### 请求示例

```json
POST /api/course/courses/1/categories/1/resources
{
  "resourceIds": [1, 2, 3]
}
```

#### 响应示例

```json
{
  "code": 200,
  "message": "添加资源成功",
  "data": null
}
```

### 7.3 修改目录资源设置

- **接口地址**: `PUT /api/course/courses/{courseId}/categories/{categoryId}/resources/{resourceId}`
- **接口描述**: 修改目录资源的设置（是否必学和关联知识点）
- **调用位置**: 课程目录页面修改目录下的资源设置时调用
- **代码位置**: `AirpCourseCatalogResourceController.update`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |
| categoryId | Long | 是 | 目录ID | 1 |
| resourceId | Long | 是 | 资源ID | 1 |
| isRequired | Integer | 否 | 是否必学（0否 1是） | 1 |
| knowledgePoint | String | 否 | 关联知识点 | "函数与极限,导数与微分" |

#### 请求示例

```json
PUT /api/course/courses/1/categories/1/resources/1
{
  "isRequired": 1,
  "knowledgePoint": "函数与极限,导数与微分"
}
```

#### 响应示例

```json
{
  "code": 200,
  "message": "修改资源设置成功",
  "data": null
}
```

### 7.4 删除目录资源

- **接口地址**: `DELETE /api/course/courses/{courseId}/categories/{categoryId}/resources`
- **接口描述**: 删除目录下的资源，支持批量删除
- **调用位置**: 课程目录页面删除目录下的资源时调用
- **代码位置**: `AirpCourseCatalogResourceController.remove`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |
| categoryId | Long | 是 | 目录ID | 1 |
| resourceIds | Long[] | 是 | 资源ID数组（请求体中传递） | [1, 2, 3] |

#### 请求示例

```json
DELETE /api/course/courses/1/categories/1/resources
Content-Type: application/json

{
  "resourceIds": [1, 2, 3]
}
```

#### 响应示例

```json
{
  "code": 200,
  "message": "删除资源成功",
  "data": null
}
```

---

## 8. 课程目录作业管理接口

### 8.1 查询目录下的作业列表

- **接口地址**: `GET /api/course/courses/{courseId}/categories/{categoryId}/homeworks`
- **接口描述**: 查询目录下的作业列表（分页接口）
- **调用位置**: 课程目录页面选择目录节点时，获取该目录下的作业列表
- **代码位置**: `AirpCourseCatalogHomeworkController.list`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |
| categoryId | Long | 是 | 目录ID | 1 |
| page | Integer | 否 | 页码，默认1 | 1 |
| size | Integer | 否 | 每页大小，默认20 | 20 |

#### 请求示例

```
GET /api/course/courses/1/categories/1/homeworks?page=1&size=20
```

#### 返回参数

| 参数名 | 类型 | 说明 | 示例值 |
|--------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "查询成功" |
| data | Object | 响应数据 | - |
| data.items | Array | 作业列表数组 | - |
| data.items[].homeworkId | Long | 作业ID | 1 |
| data.items[].homeworkTitle | String | 作业标题 | "函数与极限作业" |
| data.items[].homeworkType | String | 作业类型 | "exercise" |
| data.items[].totalQuestions | Integer | 题目总数 | 10 |
| data.items[].totalScore | Integer | 总分 | 100 |
| data.items[].deadline | String | 截止时间 | "2025-03-31 23:59:59" |
| data.items[].status | String | 作业状态 | "published" |
| data.items[].isRequired | Integer | 是否必学（0否 1是） | 1 |
| data.items[].knowledgePoint | String | 关联知识点 | "函数与极限,导数与微分" |
| data.items[].createBy | Object | 创建用户 | - |
| data.items[].createBy.userId | String | 用户ID | "1" |
| data.items[].createBy.userName | String | 用户名 | "张三" |
| data.items[].createBy.avatar | String | 头像 | "/uploads/avatar/zhang.jpg" |
| data.total | Long | 总记录数 | 10 |
| data.page | Integer | 当前页码 | 1 |
| data.pageSize | Integer | 每页大小 | 20 |
| data.totalPages | Integer | 总页数 | 1 |

#### 响应示例

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "items": [
      {
        "homeworkId": 1,
        "homeworkTitle": "函数与极限作业",
        "homeworkType": "exercise",
        "totalQuestions": 10,
        "totalScore": 100,
        "deadline": "2025-03-31 23:59:59",
        "status": "published",
        "isRequired": 1,
        "knowledgePoint": "函数与极限,导数与微分",
        "createBy": {
          "userId": "1",
          "userName": "张三",
          "avatar": "/uploads/avatar/zhang.jpg"
        }
      }
    ],
    "total": 10,
    "page": 1,
    "pageSize": 20,
    "totalPages": 1
  }
}
```

### 8.2 批量添加作业到目录

- **接口地址**: `POST /api/course/courses/{courseId}/categories/{categoryId}/homeworks`
- **接口描述**: 批量添加作业到目录
- **调用位置**: 课程目录页面选择目录后添加作业时调用
- **代码位置**: `AirpCourseCatalogHomeworkController.add`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |
| categoryId | Long | 是 | 目录ID | 1 |
| homeworkIds | Long[] | 是 | 作业ID数组 | [1, 2, 3] |

#### 请求示例

```json
POST /api/course/courses/1/categories/1/homeworks
{
  "homeworkIds": [1, 2, 3]
}
```

#### 响应示例

```json
{
  "code": 200,
  "message": "添加作业成功",
  "data": null
}
```

### 8.3 修改目录作业设置

- **接口地址**: `PUT /api/course/courses/{courseId}/categories/{categoryId}/homeworks/{homeworkId}`
- **接口描述**: 修改目录作业的设置（是否必学、关联知识点、学生分组布置）
- **调用位置**: 课程目录页面修改目录下的作业设置时调用
- **代码位置**: `AirpCourseCatalogHomeworkController.update`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |
| categoryId | Long | 是 | 目录ID | 1 |
| homeworkId | Long | 是 | 作业ID | 1 |
| isRequired | Integer | 否 | 是否必学（0否 1是） | 1 |
| knowledgePoint | String | 否 | 关联知识点 | "函数与极限,导数与微分" |
| groupIds | Long[] | 否 | 学生分组ID数组（可布置到多个分组） | [1, 2, 3] |

#### 请求示例

```json
PUT /api/course/courses/1/categories/1/homeworks/1
{
  "isRequired": 1,
  "knowledgePoint": "函数与极限,导数与微分",
  "groupIds": [1, 2, 3]
}
```

#### 响应示例

```json
{
  "code": 200,
  "message": "修改作业设置成功",
  "data": null
}
```

### 8.4 删除目录下的作业

- **接口地址**: `DELETE /api/course/courses/{courseId}/categories/{categoryId}/homeworks`
- **接口描述**: 批量删除目录下的作业
- **调用位置**: 课程目录页面删除目录下的作业时调用
- **代码位置**: `AirpCourseCatalogHomeworkController.remove`

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| courseId | Long | 是 | 课程ID | 1 |
| categoryId | Long | 是 | 目录ID | 1 |
| homeworkIds | Long[] | 是 | 作业ID数组（请求体中传递） | [1, 2, 3] |

#### 请求示例

```json
DELETE /api/course/courses/1/categories/1/homeworks
Content-Type: application/json

{
  "homeworkIds": [1, 2, 3]
}
```

#### 响应示例

```json
{
  "code": 200,
  "message": "删除作业成功",
  "data": null
}
```

---

## 9. 组织架构管理接口

### 9.1 获取教师学院列表

- **接口地址**: `GET /api/org/teachers/categories`
- **接口描述**: 获取教师组织架构树（平铺列表，非树形结构）
- **调用位置**: 教师选择器组件中，用于显示教师组织架构树

#### 请求参数

无

#### 请求示例

```
GET /api/org/teachers/categories
```

#### 返回参数

| 参数名 | 类型 | 说明 | 示例值 |
|--------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "SUCCESS" |
| data | Array | 组织架构列表 | - |
| data[].id | String | 组织ID | "1972629119760465922" |
| data[].name | String | 组织名称 | "A学院" |
| data[].type | Integer | 组织类型（4=学院，3=专业，6=课程） | 4 |
| data[].parentId | String | 父级组织ID | "0" |
| data[].number | Integer | 数量（可选，某些类型才有） | 2 |

#### 组织类型说明

| type值 | 说明 |
|--------|------|
| 4 | 学院 |
| 3 | 专业 |
| 6 | 课程 |

#### 响应示例

```json
{
  "code": 200,
  "message": "SUCCESS",
  "data": [
    {
      "id": "1972629119760465922",
      "name": "A学院",
      "type": 4,
      "parentId": "0"
    },
    {
      "id": "1972629119705939968",
      "name": "A专业",
      "type": 3,
      "parentId": "1972629119760465922"
    },
    {
      "id": "1972629171602063365",
      "name": "数据结构与算法",
      "type": 6,
      "parentId": "1972629119705939968",
      "number": 2
    },
    {
      "id": "1972629171602063367",
      "name": "语文课",
      "type": 6,
      "parentId": "1972629119705939968",
      "number": 2
    }
  ]
}
```

### 9.2 获取学生学院列表

- **接口地址**: `GET /api/org/students/categories`
- **接口描述**: 获取学生组织架构树（平铺列表，非树形结构）
- **调用位置**: 学生选择器组件中，用于显示学生组织架构树

#### 请求参数

无

#### 请求示例

```
GET /api/org/students/categories
```

#### 返回参数

| 参数名 | 类型 | 说明 | 示例值 |
|--------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "SUCCESS" |
| data | Array | 组织架构列表 | - |
| data[].id | String | 组织ID | "1971487415051108354" |
| data[].name | String | 组织名称 | "A学院" |
| data[].type | Integer | 组织类型（4=学院，3=专业，5=班级） | 4 |
| data[].parentId | String | 父级组织ID | "0" |
| data[].number | Integer | 数量（可选，某些类型才有） | 2 |

#### 组织类型说明

| type值 | 说明 |
|--------|------|
| 4 | 学院 |
| 3 | 专业 |
| 5 | 班级 |

#### 响应示例

```json
{
  "code": 200,
  "message": "SUCCESS",
  "data": [
    {
      "id": "1971487415051108354",
      "name": "A学院",
      "type": 4,
      "parentId": "0"
    },
    {
      "id": "1971487414996582400",
      "name": "A专业",
      "type": 3,
      "parentId": "1971487415051108354"
    },
    {
      "id": "1971487415051108352",
      "name": "计算机1班",
      "type": 5,
      "parentId": "1971487414996582400",
      "number": 0
    },
    {
      "id": "1972629171602063366",
      "name": "计算机2班",
      "type": 5,
      "parentId": "1971487414996582400",
      "number": 2
    }
  ]
}
```

### 9.3 根据学院ID获取教师列表

- **接口地址**: `GET /api/org/teachers`
- **接口描述**: 根据学院ID获取教师列表，支持分页
- **调用位置**: 教师选择器组件中，根据选择的部门获取该部门的教师列表

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| deptId | String | 是 | 部门/学院ID | "1972629171602063365" |
| search | String | 否 | 搜索关键词 | "梁" |
| page | Integer | 否 | 页码，默认1 | 1 |
| size | Integer | 否 | 每页大小，默认10 | 10 |

#### 请求示例

```
GET /api/org/teachers?deptId=1972629171602063365&search=梁&page=1&size=10
```

#### 返回参数

| 参数名 | 类型 | 说明 | 示例值 |
|--------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "查询成功" |
| data | Object | 响应数据 | - |
| data.items | Array | 教师列表数组 | - |
| data.items[].id | String | 教师ID | "1972284642153336835" |
| data.items[].name | String | 教师姓名 | "梁生" |
| data.items[].username | String | 用户名 | "adam222" |
| data.items[].phone | String | 手机号 | "13570920966" |
| data.items[].deptName | String | 所属部门 | "语文课" |
| data.items[].roleName | String | 角色名称 | "老师" |
| data.total | Long | 总记录数 | 2 |
| data.page | Integer | 当前页码 | 1 |
| data.pageSize | Integer | 每页大小 | 10 |
| data.totalPages | Integer | 总页数 | 1 |

#### 响应示例

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "items": [
      {
        "id": "1972284642153336835",
        "name": "梁生",
        "username": "adam222",
        "phone": "13570920966",
        "deptName": "语文课",
        "roleName": "老师"
      },
      {
        "id": "1972284642153336834",
        "name": "爱德蒙",
        "username": "adam111",
        "phone": "13580920966",
        "deptName": "A专业",
        "roleName": "老师"
      }
    ],
    "total": 2,
    "page": 1,
    "pageSize": 10,
    "totalPages": 1
  }
}
```

### 9.4 根据学院ID获取学生列表

- **接口地址**: `GET /api/org/students`
- **接口描述**: 根据学院ID获取学生列表，支持分页
- **调用位置**: 学生选择器组件中，根据选择的部门获取该部门的学生列表

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| deptId | String | 是 | 部门/学院ID | "1971487415051108354" |
| search | String | 否 | 搜索关键词 | "李" |
| page | Integer | 否 | 页码，默认1 | 1 |
| size | Integer | 否 | 每页大小，默认10 | 10 |

#### 请求示例

```
GET /api/org/students?deptId=1971487415051108354&search=李&page=1&size=10
```

#### 返回参数

| 参数名 | 类型 | 说明 | 示例值 |
|--------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "查询成功" |
| data | Object | 响应数据 | - |
| data.items | Array | 学生列表数组 | - |
| data.items[].id | String | 学生ID | "1972284642153336835" |
| data.items[].name | String | 学生姓名 | "梁生" |
| data.items[].username | String | 用户名 | "adam222" |
| data.items[].phone | String | 手机号 | "13570920966" |
| data.items[].deptName | String | 所属部门/班级 | "语文课" |
| data.items[].roleName | String | 角色名称 | "学生" |
| data.total | Long | 总记录数 | 2 |
| data.page | Integer | 当前页码 | 1 |
| data.pageSize | Integer | 每页大小 | 10 |
| data.totalPages | Integer | 总页数 | 1 |

#### 响应示例

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "items": [
      {
        "id": "1972284642153336835",
        "name": "梁生",
        "username": "adam222",
        "phone": "13570920966",
        "deptName": "语文课",
        "roleName": "学生"
      },
      {
        "id": "1972284642153336834",
        "name": "爱德蒙",
        "username": "adam111",
        "phone": "13580920966",
        "deptName": "A专业",
        "roleName": "学生"
      }
    ],
    "total": 2,
    "page": 1,
    "pageSize": 10,
    "totalPages": 1
  }
}
```

### 9.5 获取组织机构下的班级列表

- **接口地址**: `GET /api/org/classes`
- **接口描述**: 获取指定组织机构下的班级列表
- **调用位置**: 班级选择器组件中，用于显示指定组织机构下的班级列表

#### 请求参数

无

#### 请求示例

```
GET /api/org/classes
```

#### 返回参数

| 参数名 | 类型 | 说明 | 示例值 |
|--------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "SUCCESS" |
| data | Array | 班级列表 | - |
| data[].id | String | 班级ID | "1971487415051108352" |
| data[].name | String | 班级名称 | "计算机1班" |
| data[].type | Integer | 组织类型（固定为5，表示班级） | 5 |
| data[].number | Integer | 学生数量 | 0 |

#### 响应示例

```json
{
  "code": 200,
  "message": "SUCCESS",
  "data": [
    {
      "id": "1971487415051108352",
      "name": "计算机1班",
      "type": 5,
      "number": 0
    },
    {
      "id": "1972629171602063366",
      "name": "计算机2班",
      "type": 5,
      "number": 2
    }
  ]
}
```

### 9.6 获取组织结构下的课程列表

- **接口地址**: `GET /api/org/courses`
- **接口描述**: 获取指定组织结构下的课程列表
- **调用位置**: 课程选择器组件中，用于显示指定组织结构下的课程列表

#### 请求参数

无

#### 请求示例

```
GET /api/org/courses
```

#### 返回参数

| 参数名 | 类型 | 说明 | 示例值 |
|--------|------|------|--------|
| code | Integer | 响应状态码，200表示成功 | 200 |
| message | String | 响应消息 | "SUCCESS" |
| data | Array | 课程列表 | - |
| data[].id | String | 课程ID | "1972629171602063365" |
| data[].name | String | 课程名称 | "数据结构与算法" |
| data[].type | Integer | 组织类型（固定为6，表示课程） | 6 |
| data[].number | Integer | 学生/教师数量 | 2 |

#### 组织类型说明

| type值 | 说明 |
|--------|------|
| 6 | 课程 |

#### 响应示例

```json
{
  "code": 200,
  "message": "SUCCESS",
  "data": [
    {
      "id": "1972629171602063365",
      "name": "数据结构与算法",
      "type": 6,
      "number": 2
    },
    {
      "id": "1972629171602063367",
      "name": "语文课",
      "type": 6,
      "number": 2
    }
  ]
}
```

---

## 总结

课程管理模块提供了完整的课程生命周期管理功能，包括：

1. **课程基础管理** - 创建、编辑、删除、查询课程（支持分页）
2. **分类管理** - 课程分类树、班级分类树（平铺返回）
3. **教学团队管理** - 教师团队管理、教师查询
4. **学员管理** - 学生管理、学生查询
5. **课程概述管理** - 课程概述的增删改查（合并基本信息）
6. **课程目录管理** - 课程目录管理（平铺返回，包含作业设置）
7. **课程目录资源管理** - 目录与资源的关联管理（分页）
8. **课程目录作业管理** - 目录与作业的关联管理（分页）
9. **组织架构管理** - 教师/学生组织架构树、按部门查询教师/学生/课程列表、班级列表

所有接口统一使用 `code: 200` 表示成功，且创建用户和修改用户字段统一使用结构体格式。
