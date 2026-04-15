<script setup>
import { getCourseList, getRecommendCourseList } from '@/api/course'
import Category from './components/category.vue'
import Card from './components/card.vue'
// import Recommend from './components/recommend.vue'

const values = ref([])

// 过滤条件
const filter = reactive({
  keyword: null,
  categoryId: null,
})

// 搜索条件
const keyword = ref('')
const onSearch = () => filter.keyword = (keyword.value || null)

// 加载数据
const loadData = (params) => {
  params = params || {}
  isLesson && (params.courseType = isLesson)
  if (params.categoryId == 'recommend') {
    delete params.categoryId
    params.size = 12
    return getRecommendCourseList(params)
  } else {
    return getCourseList(params)
  }
}

// 是否微课
const isLesson = useRoute().name == 'Lessons' ? 1 : null
const lessonTitle = isLesson ? '微课' : '课程'
provide('lesson', isLesson)
</script>

<template>
  <div class="page-course">
    <search-box v-model="keyword" @enter="onSearch" placeholder="请输入关键词搜索" allow-clear />

    <page-content width="100px">
      <template #sider>
        <aside class="category select-none">
          <div class="category-title">
            <a-typography-text type="secondary">{{ lessonTitle }}分类</a-typography-text>
          </div>
          <category @select="e => filter.categoryId = e[0] || null" />
          <!-- <div class="category-title">
            <a-typography-text type="secondary">推荐{{ lessonTitle }}</a-typography-text>
          </div>
          <recommend /> -->
        </aside>
      </template>

      <dynamic-table
        v-model:filter="filter"
        :load="loadData"
        type="list"
        :hide-pagination="filter.categoryId == 'recommend'">
        <template #default="{ list }">
          <a-row :gutter="[16, 16]">
            <a-col :span="6" v-for="course in list" :key="course.id">
              <card :data="course" />
            </a-col>
          </a-row>
        </template>
        <template #total="{ total }">
          <a-typography-text>共有{{ total }}个{{ lessonTitle }}</a-typography-text>
        </template>
      </dynamic-table>
    </page-content>
  </div>
</template>

<style lang="less" scoped>
.page-course {
  flex: 1;
  padding: 0 24px 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;

  .category {
    // width: 200px;
    // overflow: hidden;
    &-title {
      margin-bottom: 12px;
      &:not(:first-child) {
        margin-top: 12px;
      }
    }
  }

  .category {
    :deep(.ant-tree-treenode) {
      display: flex;
      align-items: center;
    }
    :deep(.ant-tree-indent-unit) {
      // width: 16px;
    }
    :deep(.ant-tree-node-selected) {
      font-weight: 500;
      color: inherit !important;
    }
    :deep(.ant-tree-treenode:not(.ant-tree-treenode-selected):hover::before) {
      border-radius: 100px;
      background: var(--aigc-background-color);
    }
    :deep(.ant-tree-treenode-selected:before), :deep(.ant-tree-treenode-selected:hover::before) {
      border-radius: 100px;
      background: var(--aigc-background-primary-color);
    }

    :deep(.ant-tree-node-content-wrapper) {
      padding: 4px 0 !important;
      text-overflow: ellipsis;
      white-space: nowrap;
      overflow: hidden;
    }

    :deep(.ant-tree-switcher) {
      align-self: initial;
      color: inherit !important;
    }
  }
}
</style>
