<script setup>
import ScoreView from './question-score.vue'
import { types, complexity, renderComplexity, YesOrNo, hans, engs } from '../../questions/constants'

// 当前组件名称
defineOptions({ name: 'QuestionView' })

// 组件属性
const props = defineProps({
  index: [String, Number],
  data: Object
})
</script>

<template>
  <div v-if="data" class="question">
    <h4>
      <t-space :size="4" align="center">
        <span>{{ index }}. </span>
        <span>{{ types[data.type].label }}（{{ data.homeworkScore }}分）</span>
        <component :is="renderComplexity(data.difficulty, 'small')" />
      </t-space>
    </h4>

    <!-- 题目内容 -->
    <div v-html="data.content" class="content" style="white-space: pre-wrap"></div>

    <!-- 材料题 -->
    <div v-if="data.type == 'material'" class="material">
      <template v-for="(question, qindex) in data.questions">
        <question-view
          :data="question"
          :index="`${index}.${qindex+1}`" />
      </template>
    </div>
    <!-- 填空题 -->
    <template v-else-if="data.type=='fill'">
      <!-- <template v-for="(option,index) in data.options">
        <t-space size="small" align="center">
          <h5>填空{{ hans[index] }}</h5>
          <div class="blank"></div>
        </t-space>
      </template> -->
      <div class="blank"></div>
    </template>
    <template v-else>
      <!-- 问答题 -->
      <template v-if="data.type == 'essay'">
        <div class="blank"></div>
      </template>
      <!-- 判断题 -->
      <template v-else-if="data.type=='judge'">
        <!-- <t-radio-group :options="YesOrNo" /> -->
        <div class="blank"></div>
      </template>
      <!-- 单选题 -->
      <div v-else-if="data.type=='single_choice' || data.type=='multiple_choice'" class="choice">
        <div v-for="(option,index) in data.options">
          <t-space size="small" align="center">
            <span>{{ engs[index] }}. </span>
            <span v-html="option.text" style="white-space: pre-wrap" />
          </t-space>
        </div>
      </div>
    </template>
  </div>
</template>

<style lang="less" scoped>
.question {
  display: flex;
  flex-direction: column;
  gap: 8px;

  // 下道题
  +.question { margin-top: 16px}

  .content {
    padding-left: 12px;
  }
  .choice {
    padding-left: 12px;
  }
  .material {
    padding-left: 12px;
    margin-top: 16px;
  }
}
</style>