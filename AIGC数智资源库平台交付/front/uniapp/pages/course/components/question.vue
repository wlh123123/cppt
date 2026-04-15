<template>
  <view v-if="data" class="question">
    <!-- 参考材料 -->
    <uni-section v-if="data?.extra" title="材料题" type="line">
      <rich :html="data.extra.content" />
    </uni-section>
    
    <!-- 题目 -->
    <uni-section :title="`${index}. ${ types[data.type] }（${ data.score }分）`">
      <view class="question-content">
        <rich :html="data.content" />
      </view>
    </uni-section>
    
    <!-- 答题区 -->
    <view class="question-answer">
      <view v-if="data.type=='fill'" class="question-fill">
        <view v-for="(option,index) in data.options" class="question-fill-item">
          <view>
            <text>第{{ hans[index] }}空.</text>
            <text>({{ option.score }}分)</text>
          </view>
          <uni-easyinput v-model="option.answer" placeholder="请填写答案" :clearable="false" trim></uni-easyinput>
        </view>
      </view>
      <template v-else-if="data.type == 'essay'">
        <uni-easyinput type="textarea" v-model="data.answer" placeholder="请填写答案"></uni-easyinput>
      </template>
      <template v-else-if="data.type == 'judge'">
        <uni-data-checkbox v-model="data.answer" :localdata="YesOrNo" selectedColor="#4F46E5" mode="list"></uni-data-checkbox>
      </template>
      <template v-else-if="data.type=='single_choice'">
          <!-- <uni-data-checkbox v-model="data.answer" :localdata="options" selectedColor="#4F46E5" mode="list"></uni-data-checkbox> -->
        <radio-group @change="e => data.answer = e.detail.value">
          <view v-for="option in data.options" class="question-choice-group">
            <label class="question-choice">
              <radio :value="option.key" :checked="data.answer == option.key" activeBackgroundColor="#4F46E5" />
              <rich :html="option.text" class="question-choice-content" />
            </label>
          </view>
        </radio-group>
      </template>
      <template v-else-if="data.type=='multiple_choice'">
        <checkbox-group @change="e => data.answer = e.detail.value">
          <view v-for="option in data.options" class="question-choice-group">
            <label class="question-choice">
              <checkbox :value="option.key" :checked="data.answer?.includes(option.key)" activeBackgroundColor="#4F46E5" iconColor="#fff" />
              <rich :html="option.text" class="question-choice-content" />
            </label>
          </view>
        </checkbox-group>
        <!-- <uni-data-checkbox multiple v-model="data.answer" :localdata="options" selectedColor="#4F46E5" mode="list"></uni-data-checkbox> -->
      </template>
    </view>
  </view>
</template>

<script setup>
  // 判断题
  const YesOrNo = [{text: '正确', value: 1}, {text: '错误', value: 0}]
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

  // 题目数据
  const data = defineModel()
  const props = defineProps({
    index: Number,
    total: Number
  })
  const options = computed(() => 
    data.value.options.map((e,index) => ({ text: e.text, value: String(index)}))
  )
  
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

<style lang="scss" scoped>
.question {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
  
  .uni-section {
    background-color: transparent;
    :deep(.uni-section-header) {
      padding-left: 0;
      padding-right: 0;
      font-size: 32rpx;
      font-weight: 600;
    }
  }
  
  &-header {
    display: flex;
    align-items: center;
    gap: 12rpx;
    font-size: 32rpx;
    font-weight: 600;
  }
  &-extra {
    border-radius: 16rpx;
    padding: 24rpx 32rpx;
    font-size: $uni-font-size-lg;
    border-left: 12rpx solid $uni-bg-color;
    background: #FFFFFF99;
    &-title {
      font-weight: 600;
      padding-bottom: 32rpx;
    }
  }
  &-content {
    border-radius: 16rpx;
    padding: 24rpx 32rpx;
    font-size: $uni-font-size-lg;
    // border: 1px solid $uni-border-color;
    background: #FFFFFF99;
  }
  
  &-answer {
    margin-top: 12px;
  }
  
  &-fill {
    display: flex;
    flex-direction: column;
    gap: 32rpx;
    &-item {
      display: flex;
      flex-direction: column;
      gap: 12rpx;
    }
  }
  
  &-choice-group + &-choice-group { margin-top: 12rpx }
  &-choice {
    display: flex;
    align-items: flex-start;
    gap: 0px;
    radio, checkbox {
      transform:scale(0.7) !important
    }
    &-content {
      flex: 1;
    }
    .uni-data-checklist {
      flex: 0;
      .checklist-box {
        margin: 0;
      }
    }
  }
}
</style>