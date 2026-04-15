<script setup>
import { getCourseCategories } from '@/api/course'

// 是否微课
const isLesson = inject('lesson')

const categoryId = ref([0])

// 全部分类
const allCate = { groupId: 0, groupName: `全部${isLesson ? '微课' : '课程'}分类` }
const recommendCate = { groupId: 'recommend', groupName: `推荐${isLesson ? '微课' : '课程'}` }

// 获取课程分类
const data = ref([ allCate, recommendCate ])
getCourseCategories(isLesson).then(e => data.value = [allCate, recommendCate].concat(e))

// treeNode 字段定义
const fields = { title:'groupName', key:'groupId', children: 'children' }
</script>

<template>
  <a-directory-tree
    block-node
    selectable
    v-model:selectedKeys="categoryId"
    :show-icon="false"
    :tree-data="data"
    :field-names="fields"
  >
    <template #switcherIcon="{ switcherCls }">
      <span :class="switcherCls">
        <ph-caret-down weight="bold" class="anticon" />
      </span>
    </template>
  </a-directory-tree>
</template>
