<script setup>
import { storeToRefs } from 'pinia'
import { useHomeworkCategoryStore } from '@/store'
import { useConfirmSubmit } from '@/composables'

// 组件属性
const props = defineProps({
  categoryId: Number,
  row: Object
})

// 表单数据
const data = reactive({
  categoryId: props.categoryId,
  name: '',
  score: 100,
  description: '',
})

// 表单规则
const rules = {
  categoryId: [{ required: true, message: '请填写作业分组' }],
  name: [{ required: true, message: '请填写作业名称' }],
  // score: [{ required: true, message: '请填写作业总分' }],
  // description: [{ required: true, message: '请填写作业说明' }]
}

// 作业分组
const groupStore = useHomeworkCategoryStore()
const { data: groups } = storeToRefs(groupStore)
groupStore.load()

// ---- 以下是固定表达，无需更改
const validate = useConfirmSubmit('form', () => {
  const { categoryId, name, score, description } = data
  return {
    categoryId,
    homeworkTitle: name,
    totalScore: score,
    homeworkContent: description,
  }
})
defineExpose({ validate })
</script>

<template>
  <t-form ref="form" :data="data" :rules="rules" label-align="top" required-mark-position="right">
    <t-form-item label="作业分组" name="categoryId">
      <t-cascader
        v-model="data.categoryId"
        :options="groups"
        :keys="{ label: 'name', value: 'id', children: 'child' }"
        placeholder="请选择作业分组"
        check-strictly
        clearable />
    </t-form-item>
    <t-form-item label="作业名称" name="name">
      <t-input v-model="data.name" :maxcharacter="200" />
    </t-form-item>
    <!-- <t-form-item label="总分" name="score">
      <t-input-number v-model="data.score" :min="0" :max="1000" :allow-input-over-limit="false" theme="normal" />
    </t-form-item> -->
    <t-form-item label="说明" name="description">
      <t-textarea v-model="data.description" autosize />
    </t-form-item>
  </t-form>
</template>

<style lang="less" scoped>
</style>
