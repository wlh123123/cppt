<script setup>
import { useConfirmSubmit } from '@/composables'

// 组件属性
const props = defineProps({
  row: Object,
  parentId: Number,
  labels: Array,
})

// 表单数据
const data = reactive({
  parentId: props.parentId,
  name: props.row?.name,
  color: props.row?.color || 'rgb(67, 56, 202)'
})

// 表单规则
const rules = {
  name: [{ required: true, message: '请填写标签名称' }],
  color: [{ required: true, message: '请选择标签颜色' }],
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
    return filterTreeById(props.labels, props.row.id)
  } else {
    return props.labels
  }
})

// ---- 以下是固定表达，无需更改
const validate = useConfirmSubmit('form', data)
defineExpose({ validate })
</script>

<template>
  <t-form ref="form" :data="data" :rules="rules" label-align="top" required-mark-position="right">
    <t-form-item label="父级标签">
      <t-cascader
        v-model="data.parentId"
        :options="parentOptions"
        :keys="{ label: 'name', value: 'id', children: 'child' }"
        placeholder="当前是顶级标签"
        check-strictly
        clearable />
    </t-form-item>
    <t-form-item label="标签名称" name="name">
      <t-input v-model="data.name" :maxcharacter="40" placeholder="请输入" />
    </t-form-item>
    <t-form-item label="标签样式" name="color">
      <t-color-picker v-model="data.color" :color-modes="['monochrome']" :show-primary-color-preview="false"></t-color-picker>
    </t-form-item>
  </t-form>
</template>
