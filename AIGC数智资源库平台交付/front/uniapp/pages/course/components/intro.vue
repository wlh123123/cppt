<template>
  <view class="intro">
    <view class="intro-title">
      <h3>课程简介</h3>
      <view class="intro-title-extra">
        <ph-student />
        <text>课程负责人</text>
        <text v-for="man in leader" class="leader-name">{{ man.teacherName }}</text>
      </view>
    </view>
    <view class="intro-content">
      <view><text>{{content}}</text></view>
    </view>
  </view>
</template>

<script setup>
defineProps({ content: String, leader: Array })
</script>

<style lang="scss" scoped>
.intro {
  border-radius: 24rpx;
  background: linear-gradient(90deg, #818CF8 0%, #9B81F8 100%);
  &-title {
    display: flex;
    align-items: center;
    justify-content: space-between;
    color: white;
    padding: 24rpx 48rpx;
    &-extra {
      display: flex;
      align-items: center;
      gap: 8rpx;
    }
    .leader-name { font-weight: 500 }
  }
  &-content {
    border-radius: 24rpx;
    padding: 24rpx;
    background: #FFFFFF99;
    border: 2rpx solid;
    border-image-source: linear-gradient(180deg, #FFFFFF 0%, #73A2FF 100%);
    backdrop-filter: blur(100px);
    view {
      padding: 16rpx 32rpx;
      border-radius: 16rpx;
      backdrop-filter: blur(108rpx);
      border: 2rpx solid #FFFFFF29;
      overflow: hidden;
    }
  }
}
</style>