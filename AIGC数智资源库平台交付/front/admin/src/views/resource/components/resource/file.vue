<script setup>
import { useConfirmSubmit } from '@/composables'

// 组件属性
const props = defineProps({
  name: String
})

// 表单数据
const data = reactive({
  name: props?.name,
})

// 表单规则
const rules = {
  name: [{ required: true, message: '请填写文件名' }],
}

// ---- 以下是固定表达，无需更改
const validate = useConfirmSubmit('form', () => data.name)
defineExpose({ validate })
</script>

<template>
  <t-form ref="form" :data="data" :rules="rules" label-align="top" required-mark-position="right">
    <t-form-item label="文件名" name="name">
      <t-input v-model="data.name" :maxcharacter="116" placeholder="请输入" autofocus />
    </t-form-item>
  </t-form>
</template>

<style lang="less" scoped>
</style>
