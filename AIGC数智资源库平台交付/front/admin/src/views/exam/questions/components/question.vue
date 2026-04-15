<script setup>
import { types, complexity, renderComplexity, YesOrNo, hans, engs } from '../constants'

// 当前组件名称
defineOptions({ name: 'QuestionView' })

const props = defineProps({
  data: Object,
  index: Number
})
</script>

<template>
  <div class="question">
    <h4>
      <span v-if="index != null">{{index}}.</span>
      <span>题目（{{ types[data.type].label }}）</span>
      <component :is="renderComplexity(data.difficulty, 'small')" />
    </h4>
    
    <!-- 题目内容 -->
    <div v-html="data.content" style="white-space: pre-wrap"></div>

    <!-- 材料题，循环显示每道题 -->
    <div v-if="data.type == 'material'" class="material">
      <div v-for="(question, index) in data.questions" class="question-material">
        <question-view :data="question" :index="index+1" />
      </div>
    </div>
    <!-- 填空题 -->
    <template v-else-if="data.type=='fill'">
      <h4>正确答案</h4>
      <div v-for="(option,index) in data.options">
        <t-space size="small" align="center">
          <h5>填空{{ hans[index] }}</h5>
          <span v-html="option.answers?.map(e => e.text).join(',')"></span>
        </t-space>
      </div>
    </template>
    <template v-else>
      <!-- 问答题 -->
      <template v-if="data.type == 'essay'">
        <h4>正确答案</h4>
        <div v-html="data.answer" style="white-space: pre-wrap"></div>
      </template>
      <!-- 判断题 -->
      <template v-else-if="data.type=='judge'">
        <h4>正确答案</h4>
        <s-text :theme="data.correct?'success':'error'">{{ data.correct ? '正确' : '错误'}}</s-text>
      </template>
      <!-- 单选题 -->
      <template v-else-if="data.type=='single_choice' || data.type=='multiple_choice'">
        <div v-for="(option,index) in data.options">
          <t-space size="small" align="center">
            <span>{{ engs[index] }}. </span>
            <span v-html="option.text" style="white-space: pre-wrap" />
          </t-space>
        </div>
        <h4>正确答案</h4>
        <div>{{ data.options.map((e,index) => (e.letter = engs[index],e)).filter(e => e.correct).map(e => e.letter).join('') }}</div>
      </template>
    </template>

    <!-- 解析 -->
    <template v-if="data.analysis">
      <h4>解析</h4>
      <div v-html="data.analysis" style="white-space: pre-wrap"></div>
    </template>
  </div>
</template>

<style lang="less" scoped>
.question {
  display: flex;
  flex-direction: column;
  gap: 12px;

  // 下道题
  +.question { margin-top: 16px}

  h4 {
    display: flex;
    gap: 8px;

    &:before {
      content: '';
      width: 3px;
      margin: 6px 0;
      border-radius: 100px;
      overflow: hidden;
      background: var(--td-brand-color-7);
    }
  }

  &-material {
    padding: 8px 12px;
    border-radius: 12px;
    border: 1px solid var(--td-gray-color-3);

    h4:before {
      display: none;
    }
    & + & {
      margin-top: 12px;
    }
  }

  .t-typography { margin: 0 }
}
</style>