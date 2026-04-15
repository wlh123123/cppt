<script setup>
import fuzzy from '@/utils/fuzzy'
import router from '@/router'
import { useRouteParams, useRouteQuery, useRouteHash } from '@vueuse/router'
import { useDateFormat } from '@vueuse/core'
import { useUserStore } from '@/store'
import { getCourseDetail, getCourseTeachers, getCourseToc } from '@/api/course'
import defaultImage from '@/assets/course/default.jpg'
import TeacherCard from './components/teacher.vue'
import CourseToc from './components/toc.vue'
import Comments from './components/comments.vue'

// 是否微课
const isLesson = useRoute().name == 'LessonDetail' ? 1 : null
provide('lesson', isLesson)

// 课程详情
const data = ref()
const toc = ref()
const teachers = ref()
const leader = computed(() => teachers.value?.filter(e => 1 == e.isIncharge))

// 是否显示概述
const hasSummary = computed(() => {
  if (data.value) {
    const { courseOverview, teachingObjectives, prerequisiteKnowledge, summaryReferences } = data.value
    return courseOverview?.trim() && teachingObjectives?.trim() && prerequisiteKnowledge?.trim() && summaryReferences?.trim()
  }
})

// 当前页面#值
// const channel = useRouteQuery('type', 'summary')
// const setHash = (type) => {
//   router.replace({ query: {type} })
// }
const channel = ref('summary')

// 初始化加载
onMounted(() => {
  // 当前路径参数
  const path = useRouteParams('path')

  // 真实的课程ID
  const courseId = fuzzy.decrypt(toValue(path))
  // 记录足迹
  useUserStore().track({ courseId })

  Promise.all([
    // 获取课程详情
    getCourseDetail(courseId).then(e => data.value = e.data),
    // 获取教师团队
    getCourseTeachers(courseId).then(e => teachers.value = e),
    // 获取课程目录
    getCourseToc(courseId).then(e => toc.value = e.tree),
  ]).finally(() => {
    if (!hasSummary.value) {
      if (teachers.value?.length > 0) {
        channel.value = 'teacher'
      } else {
        channel.value = 'toc'
      }
    }
  })
})

// 视频播放器
const playing = ref(false)
const video = useTemplateRef('video')
const clickVideo = () => {
  if (video.value) {
    playing.value ? video.value.play() : video.value.pause()
    playing.value = !playing.value
  }
}
</script>

<template>
  <div v-if="data?.courseId" class="page-course-detail">
    <div class="course-detail-bg"></div>

    <!-- 头部内容区 -->
    <div class="course-detail">
      <!-- 返回按钮 -->
      <div class="course-detail-back">
        <a-button type="primary" shape="circle" size="small" @click="$router.back()">
          <template #icon><ph-arrow-left class="anticon" /></template>
        </a-button>
      </div>
      <!-- 左边卡片 -->
      <div class="course-detail-content">
        <div class="course-detail-header">
          <a-typography-title :level="3" :content="data?.courseName" ellipsis></a-typography-title>
          <primary-button v-if="toc?.length > 0" shape="round" @click="$router.push({ name: isLesson ? 'LessonStudy' : 'CourseStudy', params: {path: fuzzy.encrypt({courseId: data.courseId})}})">
            <ph-book-open class="anticon" />
            <span>去学习</span>
          </primary-button>
        </div>
        <a-space :size="6" direction="vertical">
          <div class="header-detail-number">
            <a-tag v-if="data?.creditHoursSetting">{{data.creditHoursSetting}} 学时</a-tag>
            <a-tag v-if="data?.creditSetting">{{data.creditSetting}} 学分</a-tag>
            <a-typography-text type="warning">
              <a-space :size="4" align="center">
                <ph-fire class="anticon" />
                <span>{{data?.studentCount ?? 0}}</span>
                <span>人已学</span>
              </a-space>
            </a-typography-text>
          </div>
          <a-space align="center">
            <a-typography-text type="secondary">起止时间</a-typography-text>
            <a-typography-text>{{ useDateFormat(data.startDate,'YYYY年MM月DD日') }} ~ {{ useDateFormat(data.endDate ,'YYYY年MM月DD日')}}</a-typography-text>
          </a-space>
        </a-space>
        <div v-if="data.courseOverview?.trim()" class="course-detail-intro">
          <div class="course-detail-intro-title">
            <h3>课程简介</h3>
            <a-space v-if="leader && leader?.length > 0" align="center">
              <ph-student class="anticon" />
              <span>课程负责人</span>
              <span v-for="man in leader" class="leader-name">{{ man.teacherName }}</span>
            </a-space>
          </div>
          <div class="course-detail-intro-content">
            <div>
              <a-typography-paragraph :ellipsis="{rows: 4}" :content="data.courseOverview"></a-typography-paragraph>
            </div>
          </div>
        </div>
      </div>
      <!-- 右边宣传视频/课程封面 -->
      <div class="course-detail-cover">
        <div class="cover">
          <div class="holder" @click2="clickVideo()">
            <video ref="video" v-if="data?.promoVideo" :poster="$formatFile(data?.courseCover)" controls :controlsList="`${data?.resourcePermission != 1 ? 'nodownload ' : ''}`" @contextmenu.prevent>
              <source :src="$formatFile(data.promoVideo)" />
            </video>
            <img v-else :src="data?.courseCover ? $formatFile(data.courseCover) : defaultImage" />
          </div>
        </div>
        <!-- 卡通教学图 -->
        <div class="man-pointer"></div>
        <!-- 课程关键字 -->
        <div class="course-detail-keyword">
          <span v-for="keyword in data?.courseKeywords" class="course-detail-keyword-item">
            <a-typography-text :ellipsis="{ tooltip: keyword }" :content="keyword"></a-typography-text>
          </span>
        </div>
      </div>
    </div>

    <!-- 主要内容区 -->
    <page-content id="summary">
      <div class="course-menu">
        <a v-if="hasSummary" :class="{ active: channel == 'summary' }" @click="channel = 'summary'">课程概述</a>
        <a v-if="teachers?.length > 0" :class="{ active: channel == 'teacher' }" @click="channel = 'teacher'">教学团队</a>
        <a :class="{ active: channel == 'toc' }" @click="channel = 'toc'">课程结构</a>
        <a :class="{ active: channel == 'comment' }" @click="channel = 'comment'">课程评价</a>
      </div>

      <!-- 根据当前类型显示不同的内容 -->
      <div v-if="channel == 'teacher'">
        <!-- 教师团队 -->
        <a-row :gutter="[16, 16]">
          <a-col :span="12" v-for="teacher in teachers">
            <teacher-card :data="teacher" />
          </a-col>
        </a-row>
      </div>
      <div v-else-if="channel == 'toc'">
        <!-- 课程目录 -->
        <course-toc :data="toc" />
      </div>
      <div v-else-if="channel == 'comment'">
        <comments :course-id="data.courseId" />
      </div>
      <!-- 课程概述 -->
      <div v-else class="course-summary">
        <template v-if="data.courseOverview">
          <a-typography-title :level="5" class="course-summary-header">课程概述</a-typography-title>
          <div class="course-summary-content" v-html="data.courseOverview"></div>
        </template>
        <template v-if="data.teachingObjectives">
          <a-typography-title :level="5" class="course-summary-header">授课目标</a-typography-title>
          <div class="course-summary-content" v-html="data.teachingObjectives"></div>
        </template>
        <template v-if="data.prerequisiteKnowledge">
          <a-typography-title :level="5" class="course-summary-header">预备知识</a-typography-title>
          <div class="course-summary-content" v-html="data.prerequisiteKnowledge"></div>
        </template>
        <template v-if="data.summaryReferences">
          <a-typography-title :level="5" class="course-summary-header">参考资料</a-typography-title>
          <div class="course-summary-content" v-html="data.summaryReferences"></div>
        </template>
      </div>
    </page-content>
  </div>
</template>

<style lang="less" scoped>
.page-course-detail {
  padding: 0 80px 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;

  // 头部介绍
  .course-detail {
    display: flex;
    gap: 12px;
    padding: 20px 16px;
    border-radius: 16px;
    background: white;
    border: 12px solid linear-gradient(90deg, #818CF8 0%, #9B81F8 100%);
    // box-shadow: 2px 2px 2px -2px #818CF81A;
    box-shadow: 0px 4px 16px -4px #D1B5FF30;
    background: white url('@/assets/course/bg.png') right bottom no-repeat;

    // 返回按钮
    &-back {
      padding-top: 4px;
    }
    // 课程简介和课程封面/宣传
    &-content, &-cover {
      flex: 1;
    }
    // 课程简介
    &-content {
      display: flex;
      flex-direction: column;
      // justify-content: space-between;
      gap: 20px;
      // min-height: 280px;
    }

    // 课程名称和去学习
    &-header {
      display: flex;
      align-items: center;
      gap: 12px;
      .ant-typography { margin: 0 }
      .primary-button { flex-shrink: 0 }
    }

    // 课程简介
    &-intro {
      border-radius: 12px;
      background: linear-gradient(90deg, #818CF8 0%, #9B81F8 100%);
      &-title {
        display: flex;
        align-items: center;
        justify-content: space-between;
        color: white;
        padding: 12px 24px;
        .leader-name { font-weight: 500 }
      }
      &-content {
        border-radius: 12px;
        padding: 12px;
        background: #FFFFFF99;
        border: 1px solid;
        border-image-source: linear-gradient(180deg, #FFFFFF 0%, #73A2FF 100%);
        backdrop-filter: blur(100px);
        div {
          padding: 6px 8px 0;
          border-radius: 12px;
          backdrop-filter: blur(54px);
          border: 1px solid #FFFFFF29;
          overflow: hidden;
        }
      }
    }

    // 课程封面/宣传视频
    &-cover {
      display: flex;
      align-items: center;
      justify-content: flex-end;
      .cover {
        background: url('@/assets/course/video.png') right bottom no-repeat;
        background-size: contain;
        // padding: 12px;
        padding: 16px 6px 0;
        width: 300px;
        height: 200px;
        overflow: hidden;
        .holder {
          width: calc(100% - 6px);
          height: calc(100% - 30px);
          border-radius: 12px;
          background: white;
          overflow: hidden;
          video, img {
            display: block;
            width: 100%;
            height: 100%;
            object-fit: cover;
            background: white;
          }
        }
      }
      .man-pointer {
        width: 100px;
        height: 160px;
        background: url('@/assets/course/man.png') right bottom no-repeat;
        background-size: contain;
        margin-left: -46px;
        margin-top: 40px;
      }
    }
    // 课程关键词
    &-keyword {
      display: flex;
      align-items: flex-start;
      flex-direction: column;
      gap: 10px;
      margin-left: -36px;
      min-width: 100px;
      &-item {
        border-radius: 32px;
        padding: 4px 10px;
        background: #FFFFFF99;
        backdrop-filter: blur(24px);
      }
    }
  }

  // 左侧菜单
  .course-menu {
    display: flex;
    gap: 8px;
    margin-bottom: 16px;

    a {
      display: block;
      padding: 8px 32px;
      border-radius: 100px;
      &:hover {
        background: var(--aigc-background-color);
      }
      &.active {
        font-weight: 500;
        background: var(--aigc-background-primary-color);
      }
    }
  }

  // 课程概述
  .course-summary {
    padding: 0 16px;
    &-header {
      &:not(:first-child) {
        margin-top: 20px;
      }
    }
    &-content {
      white-space: pre-wrap;
    }
  }

  .course-detail-bg {
    position: fixed;
    top: 0;
    left: 0;
    z-index: -1;
    width: 100%;
    height: 275px;
    border-bottom: 1px solid #E2E8F0;
    background: linear-gradient(270.22deg, rgba(13, 0, 226, 0.56) -0.06%, rgba(145, 155, 228, 0.6) 49.04%, rgba(53, 91, 230, 0.8) 98.13%), radial-gradient(92.26% 92.26% at 50% 37.64%, rgba(239, 231, 255, 0.3) 0%, rgba(229, 244, 255, 0.3) 100%) /* warning: gradient uses a rotation that is not supported by CSS and may not behave as expected */;
  }
}
</style>