<template>
  <view class="page">
    <slot v-if="isReady && ready" />
  </view>
</template>

<script setup>
import { useUserStore } from '@/store/user'
const userStore = useUserStore()

// 事件回调
const emit = defineEmits(['pageLoad'])

// 属性参数
const props = defineProps({
  isAuth: Boolean,
  isStudent: Boolean,
  isReady: { type: Boolean, default: true }
})

// 是否准备好
const ready = ref(false)

// 开始执行初始化
onShow(() => {
  if (ready.value) return;
  
  Promise.all([
    // 获取用户信息
    userStore.getInfo()
  ]).finally(() => {
    const pages = getCurrentPages()
    if (props.isAuth && !userStore.info) {
      uni.showModal({
        title: '登录账号',
        content: '当前访问需要先登录账号',
        confirmText: '去登录',
        cancelText: pages.length > 1 ? '返回' : '返回首页',
        success: (res) => {
          if (res.confirm) {
            uni.navigateTo({ url: '/pages/user/login' })
          } else {
            if (pages.length > 1) {
              uni.navigateBack()
            } else {
              uni.switchTab({ url: '/pages/index/index' })
            }
          }
        }
      })
    } else if (props.isStudent && !userStore.isStudent) {
      uni.showModal({
        title: '功能受限',
        content: '该功能仅限学生使用',
        confirmText: pages.length > 1 ? '返回' : '返回首页',
        showCancel: false,
        success: (res) => {
          if (pages.length > 1) {
            uni.navigateBack()
          } else {
            uni.switchTab({ url: '/pages/index/index' })
          }
        }
      })
    } else {
      ready.value = true
      emit('pageLoad')
    }
  })
})
</script>

<style>

</style>