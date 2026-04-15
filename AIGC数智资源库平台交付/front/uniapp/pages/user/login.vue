<template>
  <view class="page">
    <image src="@/static/login/vivid.png" mode="widthFix"></image>
    <view class="inputs">
      <uni-easyinput  v-model="username" placeholder="请输入登录用户" confirm-type="next" trim="all" :inputBorder="false" :clearable="false" focus>
        <template #left>
          <ph-user-circle style="margin-left: 16rpx" />
        </template>
      </uni-easyinput>
      <uni-easyinput v-model="password" :clearable="false" placeholder="请输入登录密码" type="password" :inputBorder="false">
        <template #left>
          <ph-lock-simple style="margin-left: 16rpx" />
        </template>
      </uni-easyinput>
    </view>
    <button :disabled="!username || !password" :loading="loading" type="primary" @click="login()">登录</button>
  </view>
</template>

<script setup>
import { useUserStore } from '@/store/user'
import user from '@/core/user'

// 账号密码输入框
const username = ref()
const password = ref()

const userStore = useUserStore()
watch(() => userStore.info, (value) => {
  if (value) {
    // 登录成功
    const pages = getCurrentPages()
    if (pages.length > 1) {
      uni.navigateBack()
    } else {
      uni.switchTab({ url: '/pages/index/index' })
    }
  }
})

// 点击登录
const loading = ref(false)
const login = async() => {
  loading.value = true
  try {
    const res = await user.login(username.value, password.value)
    const token = res?.data?.token
    if (token) {
      await userStore.login(token)
    } else {
      throw '账号或密码错误，请重新输入'
      // uni.showToast({ title: '账号或密码错误，请重新输入', icon: 'none' })
    }
  } catch(error) {
    // 登录失败
    uni.showToast({ title: '账号或密码错误，请重新输入', icon: 'none' })
  }
  loading.value = false
}
</script>

<style lang="scss" scoped>
.page {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: stretch;
  width: 70vw;
  padding-top: 15vh;
  margin: 0 auto;
  gap: 60rpx;
  
  image {
    display: block;
    max-width: 100%;
    margin: 0 auto;
  }
  button {
    width: 100%;
  }
  
  .inputs {
    width: 100%;
    margin-top: -120rpx;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 16rpx;
    
    .uni-easyinput {
      border-radius: 100px;
      overflow: hidden;
    }
  }
}
</style>