<script setup>
import { useTable } from '@/composables'
import { columns, options } from './constants'
import useStudent from './index'
import StudentGroup from './group.vue'
import { PhArrowLineRight } from '@phosphor-icons/vue'

// 课程基础数据
const course = inject('course')
const courseId = course.value?.courseId
// const course = toRef({ ...detail.value})

// 全部分组
const groups = ref()

// 表格参数，{selected:已选择, filter:过滤器, refresh:刷新表格}
const { selected, filter, refresh } = useTable()
filter.groupId = 0

// 操作接口
const api = useStudent(courseId, () => refresh())

// 侦听过滤器
watch(() => filter.groupId, () => refresh(true))

// 数据接口
const loadData = params => {
  params = params || {}
  filter.keyword && (params.keyword = filter.keyword)
  params.groupIds = filter?.groupId || 0
  return api.load(params)
}

// 移动分组下拉菜单选项
const moveOptions = computed(() => groups.value?.map(e => ({ id: e.groupId, name: e.groupName, content: e.groupName, value: 'move', disabled: e.groupId == filter.groupId })))
const itemOptions = computed(() => {
  if (moveOptions.value?.length) {
    options[0].children = moveOptions.value
    return [ ...options ]
  } else {
    // delete options[0]
    return [ options[1] ]
  }
})

// 动态控制显示列
const displayColumns = computed(() => {
  return columns.filter(e => {
    return !filter.groupId || (filter.groupId && e.colKey != 'group')
  }).map(e => e.colKey)
})
</script>

<template>
  <s-page id="page-course-student2" class="page-course-student" borderless>
    <!-- 快捷操作 -->
    <template #quick>
      <t-button theme="primary" @click="api.add(filter.groupId)">
        <template #icon><ph-plus weight="bold" class="t-icon" /></template>
        <span>添加学生</span>
      </t-button>
    </template>

    <!-- 更多操作 -->
    <template #more>
      <student-group v-model="filter.groupId" v-model:groups="groups" :courseId="courseId" />
    </template>

    <!-- 批量操作 -->
    <template #batch v-if="selected?.length">
      <s-page-batch-bar :total="selected.length">
        <t-dropdown :options="moveOptions" :min-column-width="100" trigger="click" @click="(e) => api.move(selected, filter.groupId, e)">
          <s-button label="移动到" icon="ph-arrow-u-up-right" />
        </t-dropdown>
        <s-button :label="filter.groupId ? '从当前分组删除' : '从全部分组删除'" icon="ph-trash-simple" danger @click="api.remove(selected, filter.groupId)" />
      </s-page-batch-bar>
    </template>
    
    <!-- 搜索框 -->
    <template #search>
      <s-page-search v-model="filter.keyword" placeholder="请输入关键词搜索" @change="() => refresh()" />
    </template>

    <s-table
      ref="mtable"
      container="#page-course-student2"
      :api="loadData"
      :columns="columns"
      v-model:selected="selected"
      :display-columns="displayColumns"
    >
      <!-- 分组 -->
      <template #group="{ row }">
        <t-space v-if="row.group?.length" :size="4">
          <template v-for="group in row.group">
            <t-tag theme="primary" variant="light">{{ group.name }}</t-tag>
          </template>
        </t-space>
        <t-tag v-else theme="warning" variant="light">未分组</t-tag>
      </template>
      <!-- 姓名 -->
      <template #name="{ row }">
        <s-cell-title :title="row.name" @click="">
          <t-dropdown :options="itemOptions" :min-column-width="100" trigger="click" @click="(e) => api[e.value](row, filter.groupId, e)">
            <s-button icon-tip="更多" icon="ph-dots-three" size="small" />
          </t-dropdown>
        </s-cell-title>
      </template>
    </s-table>
  </s-page>
</template>
