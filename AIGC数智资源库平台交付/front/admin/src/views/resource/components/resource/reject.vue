<script setup>
import { useConfirmSubmit } from '@/composables'

// 组件属性
const props = defineProps({
  message: String
})

// 表单数据
const data = reactive({
  type: null,
  reason: ''
})

// 表单规则
const rules = computed(() => ({
  type: [{ required: true, message: '请选择拒绝理由' }],
  reason: [{ required: isOther, message: '请填写拒绝理由' }]
}))

// 是否其它
const isOther = computed(() => data.type === 'others')

// 最终拒绝理由
const reason = computed(() => isOther.value ? data.reason : data.type)

// 拒绝理由
const reasons = [
  '内容错误/不准确',
  '涉嫌侵权',
  '格式不符合要求',
  '文件损坏',
  '违反国家法律法规或教育政策',
].map(e => Object.create({label: e, value: e}))
reasons.push({label: '其他', value: 'others'})


// ---- 以下是固定表达，无需更改
const validate = useConfirmSubmit('form', () => reason.value)
defineExpose({ validate })
</script>

<template>
  <t-form ref="form" :data="data" :rules="rules" label-align="top" required-mark-position="right">
    <!-- <t-alert v-if="message" theme="error" class="tips">
      {{ message }}
    </t-alert> -->
    <t-form-item label="拒绝理由" name="type">
      <t-select v-model="data.type" :options="reasons" />
    </t-form-item>
    <t-form-item v-if="isOther" label="描述" name="reason">
      <t-textarea v-model="data.reason" placeholder="请填写具体拒绝理由" />
    </t-form-item>
  </t-form>
</template>

<style lang="less" scoped>
.tips {
  padding: var(--td-comp-paddingTB-s) var(--td-comp-paddingLR-s);
  margin-bottom: var(--td-comp-margin-m);

  :deep(.t-alert__icon) { display: none; }
  :deep(.t-alert__description) {
    color: var(--td-text-color-primary);
  }
}
</style>
