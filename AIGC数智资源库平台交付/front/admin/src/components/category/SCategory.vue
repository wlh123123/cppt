<script setup>
import { useConfrimDialog } from '@/composables'
import { PhPencilSimpleLine, PhPlusCircle, PhTrashSimple, PhMagnifyingGlass } from '@phosphor-icons/vue'
import { MessagePlugin } from 'tdesign-vue-next'

// 预设全局静态分类操作对象，含4个方法 { load, create, update, remove }
import {
  useRepositoryStore,    // 资源库
  useLabelStore,         // 标签

  useQuestionCategoryStore, // 习题分组
  useHomeworkCategoryStore, // 作业分组

  useCourseCategoryStore, // 课程分组
  useLessonCategoryStore, // 微课分组
} from '@/store'

// 树状组件
import SCategoryTree from './SCategoryTree.vue'
// 表单
import SCategoryForm from './SCategoryForm.vue'

// 数据绑定
const model = defineModel()
const active = defineModel('active', { default: 0 })

// 组件属性
const props = defineProps({
  // 分类类型，可以传预设的名称，也可以传组合函数
  // 组合函数应该返回4个方法 { load, create, update, remove }
  type: [String, Function],
  // 标题
  title: String,
  // 分组/分类
  typeName: String,
  // 是否隐藏标题栏
  hideTitle: Boolean,
  // 是否允许过滤
  searchable: { type: Boolean, default: true },
  // 可编辑，右上角有添加，列表可以编辑
  editable: Boolean,
  // 是否可选择
  checkable: Boolean,
  // 是否严选
  checkStrictly: { type: Boolean, default: true },
  // 是否可拖拽
  draggable: Boolean,
  // 宽度
  width: { type: String, default: '200px' },
})
const title = computed(() => props.title + (props?.typeName||''))

// 数据类型
const storeTypes = {
  repository: useRepositoryStore,
  label: useLabelStore,
  question: useQuestionCategoryStore,
  homework: useHomeworkCategoryStore,
  course: useCourseCategoryStore,
  lesson: useLessonCategoryStore,
}

// 数据实例
const store = props.type instanceof Function ? props.type : (storeTypes[props.type] || null)
const api = store ? store() : null

// 当前树
const tree = useTemplateRef('tree')
const refresh = () => tree.value.refresh()

// 是否搜索状态
const searching = ref(false)
const keyword = ref()
const filter = ref(null)
watch(keyword, (kw) => {
  filter.value = kw ? (node) => node.label.indexOf(kw) >= 0 : null
})

// 自定义事件

// 拖拽归属和排序
const handleDrop = (e) => {
  // console.log(e)
}

// 编辑
const edit = (row, isEdit = true) => {
  useConfrimDialog({
    header: (isEdit ? '编辑' : '新建') + title.value,
    form: SCategoryForm,
    formOptions: {
      title: title.value,
      parentId: (isEdit ? (row?.parentId || null) : row?.id),
      row: (isEdit ? row : null),
      tree: tree.value.data
    },
    width: 420,
    onConfirm: (data) => {
      // 接口请求
      if (isEdit) {
        return api.update(row?.id, data).then(() => refresh())
      } else {
        return api.create(data).then(() => refresh())
      }
    }
  })
}

// 菜单操作
const clickMenu = (action, node) => {
  if (action == 'add') {
    edit(node.data, false)
  } else if (action == 'edit') {
    edit(node.data, true)
  } else if (action == 'remove') {
    let next = false
    useConfrimDialog({
      header: `删除${title.value}`,
      body: `删除“${node.data.name}”后，其包含的所有子${props.typeName}及相关${props.title}将被永久删除，且无法恢复。`,
      confirmBtn: { theme: 'danger' },
      width: 350,
      onConfirm: () => {
        return api.remove(node.value).then(() => refresh())
        // 以下是二次确认的代码
        // if (!next && node.data?.child?.length) {
        //   throw 'next'
        // } else {
        //   return api.remove(node.value).then(() => refresh())
        // }
      }
    })
    // .catch((e) => {
    //   if (e?.error == 'next' && e?.dialog) {
    //     next = true
    //     e.dialog.update({
    //       header: `确认删除`,
    //       body: `删除“${node.data.name}”后，其包含的所有子${props.typeName}及相关${props.title}将被永久删除，且无法恢复。`,
    //       confirmBtn: { content: '确认删除', theme: 'danger' }
    //     })
    //   }
    // })
  }
}

// 更多操作：菜单
const options = [
  { content: '重命名', value: 'edit', prefixIcon: () => h(PhPencilSimpleLine) },
  { content: `新建子${props.typeName}`, value: 'add', prefixIcon: () => h(PhPlusCircle) },
  { content: '删除', value: 'remove', theme: 'error', prefixIcon: () => h(PhTrashSimple) }
]

// defineExpose({
//   getAllChildren: () => {
//     const allChild = []
//     // flatList
//   }
// })
</script>

<template>
  <s-page-sider :style="{ width }">
    <template v-if="!hideTitle" #title>
      <t-input v-if="searching" v-model="keyword" borderless autofocus clearable show-clear-icon-on-empty @blur="searching = Boolean(keyword)" :placeholder="`按名称搜索`" class="search-box" />
      <span v-else>{{ title }}</span>
    </template>

    <!-- 是否可编辑 -->
    <template v-if="!hideTitle && (searchable || editable) && !searching" #action>
      <t-space :size="0" align="center">
        <s-button v-if="editable" :icon-tip="`新建`" :icon="PhPlusCircle" size="small" @click="edit(null, false)" />
        <s-button v-if="searchable" icon-tip="搜索" :icon="PhMagnifyingGlass" size="small" @click="searching = true" />
      </t-space>
    </template>

    <!-- 树形列表 -->
    <SCategoryTree
      ref="tree"
      v-model="model"
      v-model:active="active"
      :title="title"
      :type="type"
      :filter="filter"
      :checkable="checkable"
      :check-strictly="checkStrictly"
      :draggable="draggable"
      @drop="handleDrop"
      v-bind="$attrs"
    >
      <!-- 可编辑 -->
      <template v-if="editable" #operations="{ node }">
        <t-dropdown v-if="active && node.value == active" :options="options" trigger="click" :max-column-width="200" @click="e => clickMenu(e.value, node)">
          <s-button icon-tip="操作" icon="ph-dots-three-vertical" />
        </t-dropdown>
      </template>
      <!-- 标题超长截断并提示 -->
      <!-- <template #label="{ node }">
        <t-typography-text :ellipsis="{row: 1, tooltipProps:{showArrow: false,content: node.label}}" :content="node.label"></t-typography-text>
      </template> -->
    </SCategoryTree>
  </s-page-sider>
</template>

<style lang="less" scoped>
:deep(.s-page-sider-header) {
  height: var(--td-comp-size-xl);
}
.search-box {
  :deep(.t-input) {
    background: none !important;
    border: 0 !important;
    padding: 0 !important;
    height: auto !important;
    border-radius: 0 !important;
    box-shadow: none !important;
  }
}
</style>