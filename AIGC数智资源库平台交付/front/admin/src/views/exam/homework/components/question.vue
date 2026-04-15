<script setup>
import ScoreView from './question-score.vue'
import { types, complexity, renderComplexity, YesOrNo, hans, engs } from '../../questions/constants'

// 组件事件：删除、向上和向下移动
const emit = defineEmits(['remove', 'moveup', 'movedown'])

// 当前组件名称
defineOptions({ name: 'QuestionView' })

// 题目数据
const data = defineModel()
const props = defineProps({
  // 是否披阅模式
  answered: Boolean,
  // 学生答案
  answer: {
    type: [String, Number, Array, Boolean, Object],
    default: () => null
  },
  // 老师批阅
  review: {
    type: [String, Number, Array, Boolean, Object],
    default: () => null
  },
  index: [String, Number], // 当前选中
  focus: Boolean, // 选中状态
  last: Boolean, // 是否最后一个题目
  dragging: Boolean, // 是否正在拖拽排序
})

// 已批阅使用老师批改的分数
watch(() => props.answered, (value) => {
  if (value) {
    if (data.value.type=='fill') {
      data.value.options.forEach((option) => {
        if (props.review?.hasOwnProperty(option.id)) {
          option.reviewScore = props.review[option.id]
        }
      })
    } else {
      data.value.reviewScore = props.review
    }
  }
}, { immediate: true })

// 统计填空题和材料题的总分数
watch(data, (value) => {
  if (value) {
    if (value.type=='fill') {
      data.value.reviewScore = value.options?.reduce((total, e) => total + e.reviewScore, 0)
    } else if (value.type=='material') {
      data.value.reviewScore = value.questions?.reduce((total, e) => total + e.reviewScore, 0)
    }
  }
}, { deep: true, immediate: true })
</script>

<template>
  <div v-if="data" class="question" :class="{ focus, dragging }">
    <h5 class="question-header" :class="{ drag: !answered }">
      <t-space :size="4" align="center">
        <span>{{ index }}. </span>
        <span>{{ types[data.type].label }}</span>
        <component :is="renderComplexity(data.difficulty, 'small')" />
      </t-space>

      <div v-if="focus && !answered" class="action">
        <s-button v-if="index > 1" icon-tip="上移" icon="ph-arrow-up" size="small" @click.stop="emit('moveup')" />
        <s-button v-if="!last" icon-tip="下移" icon="ph-arrow-down" size="small" @click.stop="emit('movedown')" />
        <s-button icon-tip="删除" icon="ph-trash-simple" size="small" @click="emit('remove')" />
      </div>
    </h5>

    <!-- 题目内容 -->
    <div v-html="data.content" style="white-space: pre-wrap"></div>

    <div class="question-detail">
      <!-- 材料题 -->
      <template v-if="data.type == 'material'">
        <template v-for="(question, qindex) in data.questions">
          <question-view
            v-model="data.questions[qindex]"
            :index="`${index}.${qindex+1}`"
            :review="review !== null ? review[question.id] : null"
            :answer="answer !== null ? answer[question.id] : null"
            :answered="answered" />
        </template>
      </template>
      <!-- 填空题 -->
      <template v-else-if="data.type=='fill'">
        <template v-for="(option,index) in data.options">
          <h5 class="title">填空{{ hans[index] }}</h5>
          <t-space size="small" align="center">
            <h5>参考答案</h5>
            <span v-html="option.answers.map(e => e.text).join(',')"></span>
          </t-space>
          <t-space size="small" align="center" v-if="answer !== null && answer[option.id]">
            <h5>学生答案</h5>
            <span v-html="answer[option.id]" />
          </t-space>
          <!-- 分值设置 -->
          <score-view v-if="answered" v-model="option.reviewScore" :score="option.homeworkScore" class="score" />
          <score-view v-else v-model="option.homeworkScore" class="score" />
        </template>
      </template>
      <template v-else>
        <!-- 问答题 -->
        <template v-if="data.type == 'essay'">
          <h5 class="title">参考答案</h5>
          <span v-html="data.answer" style="white-space: pre-wrap" />

          <template v-if="answer !== null">
            <h5 class="title">学生答案</h5>
            <span v-html="answer" style="white-space: pre-wrap" />
          </template>
        </template>
        <!-- 判断题 -->
        <template v-else-if="data.type=='judge'">
          <h5 class="title">参考答案</h5>
          <s-text :theme="data.correct ? 'success' : 'error'">{{ data.correct ? '正确' : '错误'}}</s-text>

          <template v-if="answer !== null">
            <h5 class="title">学生答案</h5>
            <s-text :theme="answer ? 'success' : 'error'">{{ answer ? '正确' : '错误'}}</s-text>
          </template>
        </template>
        <!-- 单选题 -->
        <template v-else-if="data.type=='single_choice' || data.type=='multiple_choice'">
          <div v-for="(option,index) in data.options">
            <t-space size="small" align="center">
              <span>{{ engs[index] }}. </span>
              <span v-html="option.text" style="white-space: pre-wrap" />
            </t-space>
          </div>
          <h5 class="title">正确答案</h5>
          <div>{{ data.options.map((e,index) => (e.letter = engs[index],e)).filter(e => e.correct).map(e => e.letter).join(' ') }}</div>

          <template v-if="answer !== null">
            <h5 class="title">学生答案</h5>
            <t-space size="small" align="center">
              <template v-for="(value, key) in answer">
              <span v-if="value">{{ engs[key] }}</span>
              </template>
            </t-space>
          </template>
        </template>
        <!-- 分值设置 -->
        <score-view v-if="answered" v-model="data.reviewScore" :score="data.homeworkScore" class="score" />
        <score-view v-else v-model="data.homeworkScore" class="score" />
      </template>
    </div>
  </div>
</template>

<style lang="less" scoped>
.question {
  display: flex;
  flex-direction: column;
  gap: 8px;

  padding: 8px 12px;
  border-radius: 12px;
  border: 1px solid var(--td-gray-color-3);
  background: white;

  // 下道题
  +.question { margin-top: 16px}

  // 选中时样式
  &.focus {
    padding: 7px 11px;
    border: 2px dashed var(--td-brand-color-7);
  }

  // 题目栏
  &-header {
    position: relative;
    &.drag { cursor: move }
    .action {
      position: absolute;
      top: 0;
      right: 0;
    }
  }

  // 题目详情
  &-detail {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }

  // 题目详情和操作区在拖拽时会隐藏
  &.dragging &-detail, &.dragging .action {
    display: none;
  }

  // 标题
  .title {
    display: flex;
    align-items: column;
    gap: 8px;
    margin-top: 8px;

    &:before {
      content: '';
      width: 3px;
      margin: 6px 0;
      border-radius: 100px;
      overflow: hidden;
      background: var(--td-brand-color-7);
    }
  }

  .t-typography { margin: 0 }
}
</style>