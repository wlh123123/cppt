<script setup>
import fuzzy from '@/utils/fuzzy'
import { useRouteParams } from '@vueuse/router'
import { useUserStore } from '@/store'
import { getResourceUrl, getFileViewUrl } from '@/api/common'
import { getCourseToc, getCourseDetail, getCourseTeachers } from '@/api/course'

import TocInline from './components/toc-inline.vue'
import Notes from './components/notes.vue'
import Comments from './components/comments.vue'

// 是否微课
const isLesson = useRoute().name == 'LessonStudy' ? 1 : null
provide('lesson', isLesson)

const { userInfo, checkUser } = useUserStore()

// 课程信息
const course = ref()
// 教师团队
const teachers = ref()
// 课程负责人<span v-for="man in leader" class="leader-name">{{ man.teacherName }}</span>
const leader = computed(() => teachers.value?.filter(e => 1 == e.isIncharge))

// 课程ID
const courseId = ref()
// 目录ID
const categoryId = ref()
// 资源ID
const resourceId = ref()
// 资源文件
const resourceFile = ref()
// 资源预览网址
const resourcePreviewUrl = ref()
// 课程目录
const toc = ref()

// 当前分类的资源
const resources = computed(() => toc.value?.map[categoryId.value]?.resources || null)
const resource = computed(() => resources.value?.find(e => e.resourceId == resourceId.value))

// 当前分类的作业
const homeworks = computed(() => toc.value?.map[categoryId.value]?.homeworks || null)

// 右侧笔记区显示控制
const sidebar = ref(true)

// 初始化加载
onMounted(() => {
  // 当前路径参数
  const path = useRouteParams('path')
  // 路径解密，包含 { courseId, categoryId, resourceId }
  const params = fuzzy.decrypt(toValue(path))
  courseId.value = params.courseId
  categoryId.value = params.categoryId
  resourceId.value = params.resourceId

  // 浏览资源才能看到左侧笔记区
  sidebar.value = Boolean(params.resourceId)

  // 记录足迹
  useUserStore().track({
    courseId: courseId.value,
    catalogId: categoryId.value,
    resourceId: resourceId.value || 0,
  })

  // 获取课程详情
  getCourseDetail(params.courseId).then(e => course.value = e.data)
  // 获取教师团队
  getCourseTeachers(params.courseId).then(e => teachers.value = e)
  // 获取课程目录
  getCourseToc(params.courseId).then(e => {
    toc.value = e
    if (!categoryId.value) {
      categoryId.value = e?.tree[0]?.id
    }
    if (!resourceId.value) {
      resourceId.value = e?.tree[0]?.resources[0]?.resourceId ?? null
      // 去学习也要有笔记功能
      // sidebar.value = Boolean(resourceId.value)
    }
  })
})

// 侦听资源ID
watch(resourceId, (value) => {
  if (value && courseId.value) {
    // 获取资源详情
    getResourceUrl(value).then(file => {
      resourceFile.value = file
      getFileViewUrl(file, false).then(url => {
        resourcePreviewUrl.value = url
      })
    })
  }
}, { immediate: true })

// 下载课件
const download = () => {
  //
}

// 笔记与讨论区
const segment = ref('笔记')
</script>

<template>
  <div class="page-study">
    <div class="page-study-header">
      <a-space :size="16" align="center">
        <a-button type="primary" shape="circle" size="small" @click="$router.back()">
          <template #icon><ph-arrow-left class="anticon" /></template>
        </a-button>
        <a-typography-title :level="5" :content="course?.courseName"></a-typography-title>
        <a-typography-text v-if="leader && leader?.length > 0" type="secondary">
          <a-space :size="4" align="center">
            <ph-student class="anticon" />
            <span>课程负责人</span>
            <span v-for="man in leader" class="leader-name">{{ man.teacherName }}</span>
          </a-space>
        </a-typography-text>
        <a-typography-text type="warning">
          <a-space :size="4" align="center">
            <ph-fire class="anticon" />
            <span>{{course?.studentCount ?? 0}}</span>
            <span>人已学</span>
          </a-space>
        </a-typography-text>
      </a-space>

      <div>
        <toc-inline :toc="toc" :data="toc?.tree" v-model="categoryId" />
      </div>
    </div>

    <page-content v-if="resourceFile || resources?.length > 0 || homeworks?.length > 0" width="340px" tight reverse>
      <div class="file-viewer">
        <!-- 当前素材列表 -->
        <div class="resources">
          <a-tabs v-if="resources?.length > 0" v-model:activeKey="resourceId">
            <a-tab-pane v-for="resource in resources" :key="resource.resourceId">
              <template #tab>
                <a-space :size="4">
                  <a-typography-text style="max-width: 240px" :ellipsis="{ tooltip: resource.resourceName }" :content="resource.resourceName"></a-typography-text>
                  <a-tag v-if="resource.isRequired" :bordered="false" color="blue">必学</a-tag>
                  <a-tag v-else :bordered="false" color="default">选学</a-tag>
                </a-space>
              </template>
            </a-tab-pane>
            <!-- <a-tab-pane v-for="homework in homeworks" :key="homework.homeworkId">
              <template #tab>
                <a-space :size="4">
                  <a-typography-text style="max-width: 240px" :ellipsis="{ tooltip: homework.homeworkTitle }" :content="homework.homeworkTitle"></a-typography-text>
                  <a-tag v-if="homework.isRequired" :bordered="false" color="blue">必学</a-tag>
                  <a-tag v-else :bordered="false" color="default">选学</a-tag>
                </a-space>
              </template>
            </a-tab-pane> -->
            <template #moreIcon>
              <a-button v-if="course?.resourcePermission == 1" shape="circle" size2="small">
                <template #icon><ph-caret-down class="anticon" /></template>
              </a-button>
            </template>
            <template #rightExtra>
              <a-space :size="4">
                <!-- 下载按钮 -->
                <download-button v-if="course?.resourcePermission == 1" type="primary" :resource-id="resource.resourceId" :name="resource.resourceName" />
                <div id="courseTabs"></div>
              </a-space>
            </template>
          </a-tabs>
        </div>

        <!-- 文件预览 -->
        <div v-if="resourceFile" class="file-viewer-content">
          <fileview :url="resourcePreviewUrl" />
        </div>
      </div>

      <!-- 右侧笔记和评论区 -->
      <template v-if="resourceFile && sidebar" #sider>
        <div class="sider">
          <div class="sider-header">
            <!-- <div id="courseSider">
              <a-button type="text" shape="circle" @click.prevent class="sider-btn" :class="{ 'sider-hide': !sidebar }">
                <template #icon><ph-sidebar class="anticon" /></template>
              </a-button>
            </div> -->
            <a-segmented v-model:value="segment" :options="['笔记']" size="small" />
          </div>
          <div v-show="segment == '笔记'" class="sider-content">
            <notes :course-id="courseId" :resource-id="resourceId" />
          </div>
          <div v-show="segment == '讨论'" class="sider-content">
            <comments :course-id="courseId" :resource-id="resourceId" />
          </div>
        </div>
      </template>

      <!-- 侧边栏控制按钮 -->
      <!-- <Teleport v-if="resourceFile" defer :to="sidebar ? '#courseSider' : '#courseTabs'">
        <a-button type="text" shape="circle" @click.prevent="sidebar = !sidebar" class="sider-btn" :class="{ 'sider-hide': !sidebar }">
          <template #icon><ph-sidebar class="anticon" /></template>
        </a-button>
      </Teleport> -->
    </page-content>
  </div>
</template>

<style lang="less" scoped>
.page-study {
  padding: 0 24px 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  // max-height: 100vh;
  // overflow: hidden;

  &-header {
    display: flex;
    flex-direction: column;
    gap: 16px;
    border-radius: 16px;
    padding: 10px 16px;
    background: #FFFFFF;
    box-shadow: 2px 2px 2px -2px #818CF81A;
    box-shadow: 0px 4px 16px -4px #D1B5FF30;

    .ant-typography { margin: 0 }
  }

  .file-viewer {
    // flex: 1;
    position: relative;
    display: flex;
    flex-direction: column;
    width: 100%;
    aspect-ratio: 16/9;
    &-content {
      flex: 1;
      width: 100%;
      height: 100%;
      // aspect-ratio: 1/1;
      // height: 100%;
      // aspect-ratio: 16/9;
    }
  }

  // 右侧笔记和评论区
  .sider {
    display: flex;
    flex-direction: column;
    gap: 12px;
    // height: 100%;
    // max-heigth: 100%;
    // aspect-ratio: 16/9;
    height: calc(56vw - 200px);
    overflow: hidden;

    &-header {
      flex-shrink: 0;
      display: flex;
      align-items: center;
      justify-content: space-between;
    }
    &-content {
      flex: 1;
      padding: 12px 16px;
      border-radius: 20px;
      background-color: var(--aigc-background-color);
      overflow: auto;
      // overflow: hidden;
    }
    .ant-segmented {
      border-radius: 50px;
      font-size: 12px;
      :deep(.ant-segmented-group) {
        gap: 4px;
        // padding: 4px;
      }
      :deep(.ant-segmented-item-label) { padding: 4px 8px; }
      :deep(.ant-segmented-item), :deep(.ant-segmented-thumb) {
        border-radius: 50px;
      }
      :deep(.ant-segmented-item-selected) {
        font-weight: 500
      }
    }
  }

  .resources {
    // margin-bottom: 16px;
    .ant-tag { margin: 0 }
    .download-button {
      margin-left: 2px;
    }
    :deep(.ant-tabs-nav) {
      margin: 0 0 16px;
    }
    :deep(.ant-tabs-nav:before) {
      display: none;
    }
    :deep(.ant-tabs-ink-bar) {
      display: none;
      top: 0;
      height: 100%;
      background-color: transparent;
      box-shadow: 0px 2px 4px -2px #1717170F;
      box-shadow: 0px 4px 8px -2px #1717171A;
    }
    :deep(.ant-tabs-nav .ant-tabs-nav-wrap::before) {
      display: none;
    }
    :deep(.ant-tabs-nav .ant-tabs-nav-wrap::after) {
      display: none;
    }
    :deep(.ant-tabs-nav-more) {
      cursor: pointer;
      padding: 8px;
    }
    :deep(.ant-tabs-tab) {
      margin: 8px 0;
      padding: 8px 12px;
      border-radius: 100px;
      font-weight: 500;
    }
    :deep(.ant-tabs-tab+.ant-tabs-tab) {
      margin-left: 12px;
    }
    :deep(.ant-tabs-tab:not(.ant-tabs-tab-active):hover) {
      color: inherit;
      background-color: var(--aigc-background-color);
    }
    :deep(.ant-tabs-tab-active) {
      box-shadow: 0px 2px 4px -2px #1717170F;
      box-shadow: 0px 4px 8px -2px #1717171A;
    }
    :deep(.ant-tabs-tab-active .ant-tabs-tab-btn) {
      color: var(--aigc-header-color);
    }
  }
}
</style>
