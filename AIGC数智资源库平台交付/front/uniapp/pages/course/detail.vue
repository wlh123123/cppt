<template>
	<page v-if="data?.courseId" :class="{ 'has-video': resource?.resourceId}">
    <view class="course-cover">
      <video v-if="video" :src="video" :poster="cover" :title="data.courseName" controls :controlsList="`${data?.resourcePermission != 1 ? 'nodownload ' : ''}`" @contextmenu.prevent></video>
      <image v-else :src="cover || defaultImage" mode="widthFix"></image>
    </view>
    
    <!-- 课程标题 -->
    <view class="course-title">
      <text class="title">{{ data.courseName }}</text>
      <!-- 学科 -->
      <text v-if="data?.courseCategory" class="subject">{{ data.courseCategory }}</text>
    </view>
    <!-- 学时学分及学习人数 -->
    <view class="course-extra">
      <uni-tag v-if="data?.creditHoursSetting" :text="`${data.creditHoursSetting} 学时`" inverted circle></uni-tag>
      <uni-tag v-if="data?.creditSetting" :text="`${data.creditSetting} 学分`" inverted circle></uni-tag>
      <view class="fire">
        <ph-fire />
        <text>{{data?.studentCount ?? 0}} 人已学</text>
      </view>
    </view>
    
    <!-- 模块列表 -->
    <view class="course-section">
      <view v-if="hasIntro" :class="{active: section == 'intro'}" @click="section = 'intro'">课程简介</view>
      <view v-if="hasSummary" :class="{active: section == 'summary'}" @click="section = 'summary'">课程概述</view>
      <view v-if="teachers?.length > 0" :class="{active: section == 'teacher'}" @click="section = 'teacher'">教学团队</view>
      <view :class="{active: section == 'toc'}" @click="section = 'toc'">课程结构</view>
    </view>
    
    <!-- 模块信息 -->
    <s-intro v-if="section == 'intro'" :content="data?.courseOverview" :leader="leader" />
    <s-summary v-else-if="section == 'summary'" :data="data" />
    <s-teacher v-else-if="section == 'teacher'" :data="teachers" />
    <s-toc v-else-if="section == 'toc'" :data="toc" />
    
    <view v-if="resource?.resourceId" class="footer">
      <button type="primary" @click="uni.navigateTo({url: `/pages/course/study?id=${data.courseId}&rid=${resource?.resourceId}`})">
        <ph-book-open />
        <text>去学习</text>
      </button>
    </view>
  </page>
</template>

<script setup>
  import config from '@/core/config'
  import { useUserStore } from '@/store/user'
  import { getCourseDetail, getCourseTeachers, getCourseToc,  } from '@/core/course'
  import SIntro from './components/intro.vue'
  import SSummary from './components/summary.vue'
  import STeacher from './components/teacher.vue'
  import SToc from './components/toc.vue'
  import defaultImage from '@/static/course/default.jpg'
  
  // 课程详情
  const data = ref()
  const toc = ref()
  const teachers = ref()
  const resource = ref()
  
  // 课程负责人
  const leader = computed(() => teachers.value?.filter(e => 1 == e.isIncharge))
  // 宣传视频及封面
  const video = computed(() => data.value?.promoVideo ? (config.site + data.value?.promoVideo) : null)
  const cover = computed(() => data.value?.courseCover ? (config.site + data.value?.courseCover) : defaultImage)
  // 是否显示简介
  const hasIntro = computed(() => data.value?.courseOverview?.trim())
  // 是否显示概述
  const hasSummary = computed(() => {
    if (data.value) {
      const { courseOverview, teachingObjectives, prerequisiteKnowledge, summaryReferences } = data.value
      return teachingObjectives?.trim() && prerequisiteKnowledge?.trim() && summaryReferences?.trim()
    }
  })
  
  // 显示的模块
  const section = ref('intro')
  
  // 加载课程信息
  onLoad(option => {
    Promise.all([
      // 加载课程详情
      getCourseDetail(option.id).then(e => {
        data.value = e?.data
        uni.setNavigationBarTitle({ title: e?.data?.courseName })
      }),
      // 获取教师团队
      getCourseTeachers(option.id).then(e => teachers.value = e),
      // 获取课程目录
      getCourseToc(option.id).then(e => {
        // 结构树
        toc.value = e.tree
        // 查找第一个可以观看的视频
        e?.list?.find(cate => {
          const found = cate?.resources?.find(res => res.isVideo)
          if (found?.resourceId) {
            resource.value = found
            return true
          } {
            return false
          }
        })
      }),
    ]).finally(() => {
      if (!hasIntro.value) {
        if (hasSummary.value) {
          section.value = 'summary'
        } else if (teachers.value?.length > 0) {
          section.value = 'teacher'
        } else {
          section.value = 'toc'
        }
      }
    })
    
    // 记录足迹
    try {
      useUserStore().track({ courseId: option.id })
    } catch(e) {}
  })
</script>

<style lang="scss" scoped>
.page {
  // background: #FFFFFF99;
  padding: 20rpx 28rpx 40rpx;
  &.has-video { padding-bottom: 160rpx;}
  
  .course {
    &-cover {
      border-radius: 16rpx;
      // border: 4rpx solid #818CF8;
      box-shadow: 0px 1.89px 3.77px -1.89px #1717170F;
      box-shadow: 0px 3.77px 7.54px -1.89px #1717171A;
      overflow: hidden;

      video, image {
        display: block;
        width: 100%;
      }
    }
    &-title {
      display: flex;
      align-items: center;
      gap: 20rpx;
      padding: 16rpx 0;
      font-size: $uni-font-size-xlg;
      font-weight: 600;
      .title {
        flex: 1;
        text-overflow: ellipsis;
        white-space: nowrap;
        overflow: hidden;
      }
      .subject {
        flex-shrink: 0;
        font-size: $uni-font-size-sm;
      }
    }
    &-extra {
      display: flex;
      align-items: center;
      gap: 16rpx;
      * {
        font-weight: 600;
        font-size: $uni-font-size-sm;
      }
      .fire {
        display: flex;
        align-items: center;
        gap: 8rpx;
        color: $uni-color-warning;
      }
    }
    
    // 模块导航
    &-section {
      display: flex;
      align-items: center;
      gap: 8rpx;
      margin: 24rpx 0;
      padding: 16rpx 0;
      overflow-x: auto;
      view {
        flex-shrink: 0;
        border-radius: 100rpx;
        padding: 8rpx 24rpx;
        font-weight: 500;
      }
      .active {
        font-weight: 600;
        background-color: $uni-bg-color;
        box-shadow: 0px 2px 4px -2px #1717170F;
        box-shadow: 0px 4px 8px -2px #1717171A;
      }
    }
  }
  
  // 去学习按钮
  .footer {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    background: #F3F2FD99;
    padding: 28rpx 64rpx;
    backdrop-filter: blur(12px);
    // backdrop-filter: blur(0px);
    display: flex;
    align-items: center;
    justify-content: stretch;
    button {
      flex: 1;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 12rpx;
    }
  }
}
</style>