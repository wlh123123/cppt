<script setup>
import router from '@/router'
import { useTable } from '@/composables'
import { submissionColumns } from './constants'
import useHomework from './index'
import useHomeworkApi from '@/api/homework'

// 频道：课程/微课
import { getChannel } from '../../channel'
const channel = getChannel()

// 表格参数，{selected:已选择, filter:过滤器, refresh:刷新表格}
const { selected, filter, refresh } = useTable()

// 作业操作对象
const param = useRoute().params
const api = computed(() => useHomework(param?.courseId, param?.categoryId, param?.homeworkId))

// 作业详情
const homework = ref()
watch(() => param.homeworkId, (homeworkId) => {
  if (homeworkId) {
    useHomeworkApi().find(homeworkId).then(e => {
      homework.value = e
    })
  }
}, { immediate: true })

// 查看详情
const review = (row) => {
  const params = { courseId: param?.courseId, submissionId: row.submissionId }
  router.push({name: channel.CourseSubmissionReview, params})
}
</script>

<template>
  <s-page id="course-homworks" v-if="homework" :title="homework?.homeworkTitle" nav-back borderless>
    <template #search>
      <s-page-search v-model="filter.keyword" placeholder="请输入关键词搜索" @change="() => refresh()" />
    </template>
    <!-- 搜索框 -->
    <!-- <template #search>
      <s-page-search v-model="filter.keyword" placeholder="请输入关键词搜索" @change="() => refresh()" />
    </template>
    :page-size="1e3"
    -->

    <s-table
      ref="mtable"
      container="#course-homworks"
      :api="api.loadReviews"
      :columns="submissionColumns"
      :default-sort="{ field: 'updateTime' }"
    >
      <template #action="{ row,rowIndex }">
        <t-space :size="0">
          {{ row.studentId }}
          <s-button label="批阅" theme="primary" size="small" :disabled="row.reviewStatus === null || !Boolean(row?.submissionId)" @click="review(row)" />
        </t-space>
      </template>
    </s-table>
  </s-page>
</template>

<style lang="less" scoped>
.s-page {
}
</style>