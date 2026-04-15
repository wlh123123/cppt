<script setup>
import router from '@/router'
import { useTable } from '@/composables'
import { useCourseTocStore } from '@/store'
import { columns } from './constants'
import useHomework from './index'

// 频道：课程/微课
import { getChannel } from '../../channel'
const channel = getChannel()

// 课程基础数据
const course = inject('course')
const courseId = course.value.courseId
// const categoryId = ref(0)

// 表格参数，{selected:已选择, filter:过滤器, refresh:刷新表格}
const { selected, filter, refresh } = useTable()
// filter.categoryId = 0

// 作业操作对象
const api = computed(() => useHomework(courseId))

// 目录操作对象，含4个方法 { load, create, update, remove }
const categoryStore = useCourseTocStore(courseId)

// 查看详情
const review = (row) => {
  const params = { courseId, categoryId: row.catalogId, homeworkId: row.id }
  router.push({name: channel.CourseSubmission, params})
}
</script>

<template>
  <s-page id="course-homworks" class="page-course-homeworks" borderless>
    <!-- 左侧课程目录 -->
    <!-- <template #aside>
      <s-category v-model:active="filter.categoryId" :type="categoryStore" :title="channel.title" type-name="目录" all-title="全部作业" editable style="background:white" />
    </template> -->
    
    <!-- 搜索框 -->
    <template #search>
      <s-page-search v-model="filter.keyword" placeholder="请输入关键词搜索" @change="() => refresh()" />
    </template>

    <s-table
      v-if="api"
      ref="mtable"
      container="#course-homworks"
      :api="api.load"
      :columns="columns"
      :page-size="1e3"
      :default-sort="{ field: 'updateTime' }"
    >
      <template #action="{ row,rowIndex }">
        <t-space :size="0">
          <s-button label="查看详情" theme="primary" size="small" @click="review(row)" />
        </t-space>
      </template>
    </s-table>
  </s-page>
</template>

<style lang="less" scoped>
.s-page {
}
</style>