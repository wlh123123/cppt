<script setup>
import { useConfirmSubmit } from '@/composables'

// 组件属性
const props = defineProps({
  row: Object,
  parentId: Number,
  tree: Array,
  title: {
    type: String,
    default: '分组'
  }
})

// 表单数据
const data = reactive({
  parentId: props.parentId,
  name: props.row?.name,
})

// 表单规则
const rules = {
  // parentId: [{ required: true, message: `请选择所属${props.title}` }],
  name: [{ required: true, message: `请填写${props.title}名称` }],
}

// 编辑时过滤掉本级及下级不可选
const filterTreeById = (tree, targetId) => {
  if (!Array.isArray(tree)) return []
  return tree.filter(node => node.id !== targetId)
    .map(node => {
      const newNode = { ...node }
      if (Array.isArray(newNode?.child)) {
        newNode.child = filterTreeById(newNode.child, targetId)
      }
      return newNode
    })
}
const parentOptions = computed(() => {
  if (props.row?.id) {
    return filterTreeById(props.tree, props.row.id)
  } else {
    return props.tree
  }
})

// ---- 以下是固定表达，无需更改
const validate = useConfirmSubmit('form', data)
defineExpose({ validate })
</script>

<template>
  <t-form ref="form" :data="data" :rules="rules" label-align="top" required-mark-position="right">
    <t-form-item :label="`所属${title}`" name="parentId">
      <t-cascader
        v-model="data.parentId"
        :options="parentOptions"
        :keys="{ label: 'name', value: 'id', children: 'child' }"
        :placeholder="`当前是顶级${title}`"
        check-strictly
        clearable />
    </t-form-item>
    <t-form-item :label="`${title}名称`" name="name">
      <t-input v-model="data.name" />
    </t-form-item>
  </t-form>
</template>
