<template>
  <view class="course" @click="uni.navigateTo({ url: `/pages/course/detail?id=${data.courseId}` })">
    <view class="course-cover">
      <image :src="data?.courseCover ? (config.site + data?.courseCover) : defaultImage" mode="aspectFill"></image>
      <course-status :status="data?.courseStatus" class="course-status"></course-status>
    </view>
    <view class="course-content">
      <!-- 学科 -->
      <view v-if="data?.courseCategory" class="course-content-subject">
        <text>{{ data.courseCategory }}</text>
      </view>
      <!-- 课程名称 -->
      <view class="course-content-name">
        <text>{{ data.courseName }}</text>
      </view>
      <!-- 创建者与浏览量 -->
      <view class="course-content-author">
        <template v-if="data?.createBy">
          <!-- <ph-student /> -->
          <text>{{ data.createBy.userName }}</text>
        </template>
        <ph-eye />
        <text>{{ data?.studentCount || 0 }}</text>
      </view>
      <view class="course-content-tags">
        <uni-tag v-if="data?.creditHoursSetting" :text="`${data.creditHoursSetting} 学时`" inverted circle></uni-tag>
        <uni-tag v-if="data?.creditSetting" :text="`${data.creditSetting} 学分`" inverted circle></uni-tag>
      </view>
    </view>
  </view>
</template>

<script setup>
import config from '@/core/config'
import CourseStatus from './status.vue'
import defaultImage from '@/static/course/default.jpg'

const props = defineProps({
  data: Object
})
</script>

<style lang="scss" scoped>
.course {
  display: flex;
  gap: 24rpx;
  padding: 16rpx;
  border-radius: 24rpx;
  background: $uni-bg-color-grey;

  +.course {
    margin-top: 16rpx;
  }
  &-cover {
    width: 30%;
    flex-shrink: 0;
    position: relative;
    border-radius: 20rpx;
    overflow: hidden;
    background: linear-gradient(180deg, rgba(0, 0, 0, 0) 50%, rgba(0, 0, 0, 0.32) 100%);
    image {
      display: block;
      width: 100%;
      height: 100%;
    }
  }
  &-status {
    position: absolute;
    top: 12rpx;
    left: 12rpx;
  }
  &-content {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 8rpx;
    &-subject {
      font-size: $uni-font-size-sm;
      color: $uni-color-primary;
    }
    &-name {
      font-size: $uni-font-size-lg;
      font-weight: 600;
    }
    &-author, &-tags {
      display: flex;
      align-items: center;
      gap: 8rpx;
    }
    &-author {
      font-size: $uni-font-size-sm;
      color: $uni-text-color-grey;
    }
  }
}
</style>