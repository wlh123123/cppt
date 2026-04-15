<script setup>
import { useGlobalStore } from '@/store'
// 判断题
const YesOrNo = [{label: '正确', value: 1}, {label: '错误', value: 0}]
// 题目选项中英文字母
const hans = ['一','二','三','四','五','六','七','八','九','十']
const engs = ['A','B','C','D','E','F','G','H','I','J']
// 习题类型
const types = {
  single_choice: '单选题',
  multiple_choice: '多选题',
  judge: '判断题',
  fill: '填空题',
  essay: '问答题',
  material: '材料题',
}

// 当前组件名称
defineOptions({ name: 'QuestionView' })

// 题目数据
const data = defineModel()
const props = defineProps({
  index: Number,
  total: Number
})

// 题目作答情况
watch(() => data.value, (value) => {
  if (value?.hasOwnProperty('type')) {
    if (value.type == 'fill') {
      const notFill = value.options?.filter(e => (null === e?.answer || '' === e?.answer))
      data.value.hasAnswer = notFill?.length == 0
    } else if (value.type == 'multiple_choice') {
      data.value.hasAnswer = (null !== value.answer && '' !== value.answer && 0 !== value.answer?.length)
    } else {
      data.value.hasAnswer = (null !== value.answer && '' !== value.answer)
    }
  }
}, { deep: true })
</script>

<template>
  <div v-if="data" class="question">
    <a-typography-title :level="5">
      <a-space>
        <span>{{ index }}.</span>
        <span>{{ types[data.type] }}</span>
        <span>（{{ data.score }}分）</span>
      </a-space>
    </a-typography-title>

    <!-- 题目内容 -->
    <div class="question-content" style="white-space: pre-wrap">
      <a-typography-paragraph>
        <blockquote v-if="data.extra">
          <a-typography-title :level="5"><a-space>材料题</a-space></a-typography-title>
          <div v-html="data.extra.content"></div>
        </blockquote>
        <pre v-html="data.content"></pre>
      </a-typography-paragraph>
    </div>

    <div class="question-answer">
      <!-- 填空题 -->
      <div v-if="data.type=='fill'" class="question-fill">
        <div v-for="(option,index) in data.options" class="question-fill-item">
          <a-space>
            <span>第{{ hans[index] }}空.</span>
            <span>({{ option.score }}分)</span>
          </a-space>
          <a-input v-model:value="option.answer" placeholder="请填写答案" />
        </div>
      </div>
      <!-- 问答题 -->
      <template v-else-if="data.type == 'essay'">
        <a-textarea v-model:value="data.answer" :auto-size="{ minRows: 2 }" placeholder="请填写答案" />
      </template>
      <!-- 判断题 -->
      <template v-else-if="data.type=='judge'">
        <a-radio-group v-model:value="data.answer">
          <a-radio :value="true">正确</a-radio>
          <a-radio :value="false">错误</a-radio>
        </a-radio-group>
      </template>
      <!-- 单选题 -->
      <template v-else-if="data.type=='single_choice'">
        <a-radio-group v-model:value="data.answer">
          <a-radio v-for="(option,index) in data.options" :value="index">
            <a-space size="small" align="center">
              <span>{{ engs[index] }}. </span>
              <span v-html="option.text" style="white-space: pre-wrap" />
            </a-space>
          </a-radio>
        </a-radio-group>
      </template>
      <!-- 多选题 -->
      <template v-else-if="data.type=='multiple_choice'">
        <a-checkbox-group v-model:value="data.answer">
          <template v-for="(option,index) in data.options">
            <a-checkbox :value="index">
              <a-space size="small" align="center">
                <span>{{ engs[index] }}. </span>
                <span v-html="option.text" style="white-space: pre-wrap" />
              </a-space>
            </a-checkbox>
          </template>
        </a-checkbox-group>
      </template>
    </div>
  </div>
</template>

<style lang="less" scoped>
.question {
  // flex: 1;
  // position: relative;
  display: flex;
  flex-direction: column;
  // gap: 16px;
  // border-radius: 0 12px 12px 12px;
  // border: 1px solid var(--aigc-border-color);

  .ant-typography blockquote {
    border-color: var(--aigc-border-color);
  }
  .ant-typography pre {
    border-radius: 8px;
    padding: 8px 16px;
    border: 1px solid var(--aigc-border-color);
    background: var(--aigc-background-secondary-color);
    :deep(p) { margin-bottom: 0 }
    :deep(p + p) { margin-top: 1em }
  }

  // &-header {
  //   display: flex;
  //   align-items: center;
  //   gap: 6px;
  //   margin: 0;
  // }

  &-answer {
    margin-top: 12px;
  }
  
  +.question { margin-top: 40px }

  &-fill {
    display: flex;
    flex-direction: column;
    gap: 16px;
    &-item {
      display: flex;
      flex-direction: column;
      gap: 6px;
    }
  }

  &-score {
    position: absolute;
    top: 12px;
    right: 12px;
  }

  .ant-checkbox-group, .ant-radio-group {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }
}
</style>
