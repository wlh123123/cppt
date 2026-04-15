<template>
  <page v-if="data?.college">
    <view v-if="video || cover" class="resource-cover">
      <video v-if="video" :src="video" :poster="cover" :title="data.college"></video>
      <image v-else :src="cover" mode="widthFix"></image>
    </view>
    
    <uni-section title="资源库简介" type="line">
      <rich :html="data.repository" />
    </uni-section>
    
    <uni-section title="专业群简介" type="line">
      <rich :html="data.intro" />
    </uni-section>
  </page>
</template>

<script setup>
  import config from '@/core/config'
  import { getPage } from '@/core/page'
  import defaultImage from '@/static/course/default.jpg'
  
  // 首页数据
  const data = ref()
  
  // 资源库视频及封面
  const video = computed(() => data.value?.video ? (config.baseUrl + data.value?.video) : null)
  const cover = computed(() => data.value?.cover ? (config.baseUrl + data.value?.cover) : null)
  
  // 页面加载
  onLoad(() => {
    getPage('common').then(e => {
      uni.setNavigationBarTitle({ title: e?.title || config.title })
    })
    getPage('homepage').then(e => data.value = e)
  })
</script>

<style lang="scss" scoped>
.page {
  padding: 20rpx 28rpx 40rpx;
  
  .uni-section {
    background-color: transparent;
    :deep(.uni-section-header) {
      padding-left: 0;
      padding-right: 0;
      font-size: 32rpx;
      font-weight: 600;
    }
  }
  .resource-cover {
    border-radius: 16rpx;
    box-shadow: 0px 1.89px 3.77px -1.89px #1717170F;
    box-shadow: 0px 3.77px 7.54px -1.89px #1717171A;
    overflow: hidden;
    
    video, image {
      display: block;
      width: 100%;
    }
  }
}
</style>
