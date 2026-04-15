<script setup>
import { useConfirmSubmit } from '@/composables'

// 组件属性
const props = defineProps({
  row: Object
})

// 表单数据
const data = reactive({
  code: '',
  description: '',
})

// 表单规则
const rules = {
  code: [{ required: true, message: '请填写版本名称' }],
}

// ---- 以下是固定表达，无需更改
const validate = useConfirmSubmit('form', () => {
  const { code, description } = data
  return {
    versionCode: code,
    versionName: `${props.row.name} ${code}`,
    versionDescription: description,
  }
})
defineExpose({ validate })
</script>

<template>
  <t-form ref="form" :data="data" :rules="rules" label-align="top" required-mark-position="right">
    <t-form-item label="版本名称" name="code">
        <t-input v-model="data.code" :label="row.name" placeholder="版本号" />
    </t-form-item>
    <t-form-item label="版本说明" name="description">
      <t-textarea v-model="data.description" autosize />
    </t-form-item>
  </t-form>
</template>

<style lang="less" scoped>
</style>
