<script setup>
const model = defineModel()
const props = defineProps({
  score: { type: [String, Number], default: null }
})
</script>

<template>
  <div class="question-score">
    <t-space :size="8" size="small">
      <span>{{ score !== null ? '得分' : '分值设置' }}</span>
      <t-input-number v-model="model" :min="score !== null ? 0 : 0.1" theme="normal" size="small" align="center" auto-width placeholder="填写" />
      <span class="score-gray">分</span>
      <span v-if="score !== null" class="score-gray">/ {{score}}分</span>
    </t-space>
  </div>
</template>

<style lang="less" scoped>
.question-score {
  // margin: 6px 0;
  padding: 4px 8px;
  border-radius: 6px;
  background: var(--td-brand-color-1);

  // 分值设置灰色文字
  .score-gray { color: var(--td-gray-color-5) }
}
</style>
