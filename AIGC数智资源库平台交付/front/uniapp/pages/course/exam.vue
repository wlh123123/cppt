<template>
  <page @pageLoad="onPageLoad" :is-ready="!!homework?.homeworkTitle" is-auth is-student>
    <view v-if="index == 0" class="start">
      <view class="homework-title">{{ homework.homeworkTitle }}</view>
      <view class="homework-total">共 {{ questions.length }} 道题，满分 {{ homework.totalScore }} 分</view>
      <view class="homework-content">{{ homework.homeworkContent }}</view>
      
      <view class="footer">
        <button type="primary" @click="start()">
          <ph-book-open-text weight="fill" />
          <text>开始本次作业</text>
        </button>
      </view>
    </view>
    <template v-else>
      <question-view v-model="questions[index-1]" :index="index" :total="questions.length" />
      <view class="footer">
        <view class="progress">{{ index }}/{{ total }}</view>
        <button type="default" v-if="index > 1" @click="index = index - 1">
          <ph-arrow-fat-lines-left weight="fill" />
          <text>上一题</text>
        </button>
        <button v-if="index < questions.length" type="primary" @click="index = index + 1">
          <text>下一题</text>
          <ph-arrow-fat-lines-right weight="fill" />
        </button>
        <button v-else type="primary" @click="submit()">
          <text>提交作业</text>
          <ph-paper-plane-tilt weight="fill" />
        </button>
      </view>
    </template>
  </page>
</template>

<script setup>
  import config from '@/core/config'
  import { useUserStore } from '@/store/user'
  import useHomeworkApi from '@/core/homework'
  import QuestionView from './components/question.vue'
  
  let api = null
  // 课程Id
  const courseId = ref()
  // 目录ID
  const categoryId = ref()
  // 作业ID
  const homeworkId = ref()
  // 作业详情
  const homework = ref()
  // 作业题目
  const questions = computed(() => homework.value?.questions || [])
  // 总题目数量
  const total = computed(() => questions.value?.length || 0)
  // 当前答题序号
  const index = ref(0)
  
  // 开始作业
  const start = () => {
    api.get().then(e => {
      index.value = 1
      homework.value = e
    })
  }
  
  // 提交作业
  const submit = () => {
    const data = toValue(questions)
    // 作答的题目统计
    const total = data.length
    const answerd = data.filter(e => e.hasAnswer)?.length || 0
    const notAnswerd = total - answerd
  
    uni.showModal({
      title: '提交作业',
      content: `你确定提交作业吗？${notAnswerd>0?`\n\n注意：你还有${notAnswerd}个题目未作答。`:''}`,
      confirmText: '确定提交',
      success: (res) => {
        if (res.confirm) {
          return api.submit(homework.value.submissionId, data).then(() => {
            uni.showModal({
              title: '提交成功',
              content: `恭喜，你的作业已保存！请返回课程继续学习`,
              confirmText: '返回课程',
              showCancel: false,
              success: (res) => {
                const pages = getCurrentPages()
                if (pages.length > 1) {
                  uni.navigateBack()
                } else {
                  uni.switchTab({ url: '/pages/index/index' })
                }
              }
            })
          }).catch(() => {
            uni.showToast({ title: '抱歉，提交失败', icon: 'none' })
          })
        }
      }
    })
  }
  
  // 加载课程信息
  onLoad(option => {
    courseId.value = option.id
    categoryId.value = option.cid
    homeworkId.value = option.hid
    
    // 记录足迹
    try {
      useUserStore().track({
        courseId: courseId.value,
        catalogId: categoryId.value,
        homeworkId: homeworkId.value,
      })
    } catch(e) {}
  })
  // 加载课程信息
  const onPageLoad = () => {
    api = useHomeworkApi(homeworkId.value, courseId.value, categoryId.value)
    api.get().then(e => homework.value = e).catch(e => {
      if (e?.code === 1008) {
        const pages = getCurrentPages()
        uni.showModal({
          title: '功能受限',
          content: e?.message || '你不是测验对象，无需参加！',
          confirmText: '好的',
          showCancel: false,
          success: (res) => {
            if (pages.length > 1) {
              uni.navigateBack()
            } else {
              uni.navigateTo({ url: `/pages/course/detail?id=${courseId.value}` })
            }
          }
        })
      }
    })
  }
</script>

<style lang="scss" scoped>
.page {
  position: relative;
  padding: 20rpx 28rpx 160rpx;
  // background: #FFFFFF99;
  
  .start {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 20rpx;
    margin-top: 40rpx;
    .homework {
      &-title {
        font-size: $uni-font-size-xlg;
        font-weight: 600;
      }
    }
  }
  
  // 底部按钮
  .footer {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    background: #F3F2FD99;
    padding: 28rpx 28rpx;
    backdrop-filter: blur(12px);
    display: flex;
    align-items: center;
    justify-content: stretch;
    gap: 20rpx;
    button {
      flex: 1;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8rpx;
    }
    .progress {
      flex-shrink: 0;
    }
  }
}
</style>
