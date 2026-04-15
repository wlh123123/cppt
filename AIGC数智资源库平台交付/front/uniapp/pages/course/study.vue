<template>
	<page v-if="data?.courseId">
    <view class="course-cover">
      <video :src="resourceFile" :poster="cover" :title="data.courseName" controls :controlsList="`${data?.resourcePermission != 1 ? 'nodownload ' : ''}`" @contextmenu.prevent></video>
    </view>
    
    <!-- 课程标题 -->
    <view class="course-title">
      <text class="title">{{ resource?.resourceName }}</text>
      <!-- 学科 -->
      <!-- <text v-if="data?.courseCategory" class="course-title-subject">{{ data.courseCategory }}</text> -->
    </view>
    <!-- 学时学分及学习人数 -->
    <view class="course-extra">
      <text class="title">{{ category?.name }}</text>
      <view class="fire">
        <ph-fire />
        <text>{{data?.studentCount ?? 0}} 人已学</text>
      </view>
    </view>
    
    <view v-if="teachers?.length > 0" class="course-teachers">
      <ph-student />
      <text>授课老师：</text>
      <text v-for="teacher in teachers">{{ teacher.teacherName }}</text>
    </view>
    
    <!-- 模块列表 -->
    <view class="course-section">
      <view :class="{active: section == 'toc'}" @click="section = 'toc'">课程结构</view>
      <view :class="{active: section == 'note'}" @click="section = 'note'">课堂笔记</view>
    </view>
    
    <!-- 模块信息 -->
    <s-toc v-if="section == 'toc'" :data="toc" :resource-id="resource?.resourceId" @change="e => resource = e" />
    <s-notes v-if="section == 'note'" :course-id="data.courseId" :resource-id="resource?.resourceId" />

  </page>
</template>

<script setup>
  import config from '@/core/config'
  import { useUserStore } from '@/store/user'
  import { getResourceUrl } from '@/core/common'
  import { getCourseDetail, getCourseTeachers, getCourseToc,  } from '@/core/course'
  // import SIntro from './components/intro.vue'
  // import SSummary from './components/summary.vue'
  // import STeacher from './components/teacher.vue'
  import SToc from './components/toc.vue'
  import SNotes from './components/notes.vue'
  import defaultImage from '@/static/course/default.jpg'
  
  // 课程详情
  const data = ref()
  const toc = ref()
  const teachers = ref()
  
  // 目录
  const category = ref()
  // 资源
  const resource = ref()
  // 资源文件
  const resourceFile = ref()
  // 获取资源文件
  watch(resource, res => {
    res.resourceId && getResourceUrl(res.resourceId).then(file => {
      resourceFile.value = file
    })
  })
  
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
  const section = ref('toc')
  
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
          const found = cate?.resources?.find(res => 
            option.rid ? (res.resourceId == option.rid) : res.isVideo
          )
          if (found?.resourceId) {
            category.value = cate
            resource.value = found
            return true
          } {
            return false
          }
        })
      })
    ])
    
    // 记录足迹
    try {
      useUserStore().track({
        courseId: option?.id || 0,
        catalogId: option?.cid || 0,
        resourceId: option?.rid || 0,
      })
    } catch(e) {}
  })
</script>

<style lang="scss" scoped>
.page {
  position: relative;
  padding: 20rpx 28rpx 40rpx;
  background: #FFFFFF99;
  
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
        white-space: wrap;
        word-break: break-all;
      }
      // .subject {
      //   flex-shrink: 0;
      //   font-size: $uni-font-size-sm;
      // }
    }
    &-extra {
      display: flex;
      align-items: center;
      gap: 16rpx;
      * {
        font-weight: 600;
        font-size: $uni-font-size-base;
      }
      .fire {
        display: flex;
        align-items: center;
        gap: 8rpx;
        color: $uni-color-warning;
      }
    }
    &-teachers {
      margin-top: 16rpx;
      display: flex;
      align-items: center;
      gap: 8rpx;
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
}
</style>