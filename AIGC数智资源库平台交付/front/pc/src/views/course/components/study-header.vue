<script setup>
import fuzzy from '@/utils/fuzzy'
import { useRouteParams } from '@vueuse/router'
import { useUserStore } from '@/store'
import { getResourceUrl, getFileViewUrl } from '@/api/common'
import { getCourseToc, getCourseDetail, getCourseTeachers } from '@/api/course'

import TocInline from './components/toc-inline.vue'
import Notes from './components/notes.vue'
import Comments from './components/comments.vue'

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
// 课程目录
const toc = ref()
// 当前分类的资源列表
const resources = computed(() => toc.value?.map[categoryId.value]?.resources || null)

// 初始化加载
onMounted(() => {
  // 当前路径参数
  const path = useRouteParams('path')
  // 路径解密，包含 { courseId, categoryId, resourceId }
  const params = fuzzy.decrypt(toValue(path))
  courseId.value = params.courseId
  categoryId.value = params.categoryId
  resourceId.value = params.resourceId

  // 记录足迹
  useUserStore().track({
    courseId: courseId.value,
    catalogId: categoryId.value,
    resourceId: resourceId.value,
    // homeworkId: homeworkId.value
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
    }
  })
})
</script>
<template>
  <div class="study-header">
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
</template>

<style lang="less" scoped>
.study-header {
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
</style>
