<template>
  <!-- 顶级 -->
  <template v-if="level == 0">
    <uni-collapse v-for="item in data" :key="item.id" class="top-level">
      <uni-collapse-item :title="item.name" :border="false" title-border="none" open>
        <uni-list v-if="item?.resources?.length > 0 || item?.homeworks?.length > 0" :border="false">
          <uni-list-item v-for="resource in item?.resources" :title="resource.resourceName" :ellipsis="1">
            <template #footer>
              <button v-if="resource.isVideo" type="primary" size="mini" @click="() => study(resource, item)">观看</button>
              <button v-else type="default" size="mini" @click="() => download(resource, item)">查看</button>
            </template>
          </uni-list-item>
          <!-- 作业列表 -->
          <uni-list-item v-for="homework in item?.homeworks" :title="homework.homeworkTitle" :ellipsis="1">
            <template #footer>
              <button type="primary" size="mini" @click="() => exam(homework, item)">前往测验</button>
            </template>
          </uni-list-item>
        </uni-list>
        
        <!-- 子级目录 -->
        <toc v-if="item?.children?.length > 0" :data="item.children" :level="level+1" />
      </uni-collapse-item>
    </uni-collapse>
  </template>
  
  <!-- 子孙目录 -->
  <template v-else>
    <uni-section v-for="item in data" :title="item.name" :type="type" :class="{ deep: level > 1 }">
      <uni-list v-if="item?.resources?.length > 0 || item?.homeworks?.length > 0" :border="false" title-border="none">
        <uni-list-item v-for="resource in item?.resources" :title="resource.resourceName" :ellipsis="1">
          <template #footer>
            <button v-if="resource.isVideo" type="primary" size="mini" @click="() => study(resource, item)">观看</button>
            <button v-else type="default" size="mini" @click="() => download(resource, item)">查看</button>
          </template>
        </uni-list-item>
        <!-- 作业列表 -->
        <uni-list-item v-for="homework in item?.homeworks" :title="homework.homeworkTitle" :ellipsis="1">
          <template #footer>
            <button type="primary" size="mini" @click="() => exam(homework, item)">前往测验</button>
          </template>
        </uni-list-item>
      </uni-list>
      <!-- 孙级目录 -->
      <toc v-if="item?.children?.length > 0" :data="item.children" :level="level+1" />
    </uni-section>
  </template>
</template>

<script setup>
import { useUserStore } from '@/store/user'
import { getResourceUrl } from '@/core/common'

// 当前组件名称，循环嵌套使用
defineOptions({ name: 'Toc' })

const emit = defineEmits(['change'])
// 当前观看的课程
// const model = defineModel()

// 课程目录
const props = defineProps({
  data: Array,
  child: Boolean,
  level: { type: Number, default: 0 },
  study: { type: String, default: '去学习' },
  resourceId: [String, Number]
})

// 目录等级类型，线条还是点
const type = computed(() => props.level == 1 ? 'line' : 'circle')
// 目录样式，level-N
const cls = computed(() => `level-${props.level}`)

// 当前登录用户信息
const store = useUserStore()
store.init()

// 前往测验
const exam = (homework, item) => {
  store.checkLogin('当前访问需要先登录账号', () => {
    // 记录足迹
    try {
      useUserStore().track({
        courseId: item.courseId,
        catalogId: item.id,
        homeworkId: homework.homeworkId
      })
    } catch(e) {}
    
    // 前往测验
    uni.navigateTo({url: `/pages/course/exam?id=${item.courseId}&cid=${item.id}&hid=${homework.homeworkId}`})
  }, /*true 仅限学生*/)
}

// 开始学习
const study = (resource, item) => {
  // 记录足迹
  try {
    useUserStore().track({
      courseId: item.courseId,
      catalogId: item.id,
      resourceId: resource.resourceId
    })
  } catch(e) {}
  
  // 去学习：看视频或下载资源
  if (resource.isVideo) {
    uni.navigateTo({url: `/pages/course/study?id=${item.courseId}&cid=${item.id}&rid=${resource.resourceId}`})
  } else {
    download(resource, item)
  }
}

// 下载文件
const download = async (resource, item) => {
  // 记录足迹
  try {
    useUserStore().track({
      courseId: item.courseId,
      catalogId: item.id,
      resourceId: resource.resourceId
    })
  } catch(e) {}
  
  // store.checkLogin('当前访问需要先登录账号', () => {
    getResourceUrl(resource.resourceId).then(url => {
      if (url && store?.viewer) {
        url = toValue(store.viewer) + encodeURIComponent(btoa(url))
        // iOS Safari 浏览器严格的安全策略
        // 使用setTimeout包裹，让跳转与异步调用栈脱离
        setTimeout(() => {
          window.open(url, 'fileviewer')
        }, 0)
      } else {
        uni.showToast({ title: '暂时无法下载', icon: 'none' })
      }
    })
  // })
}
</script>

<style lang="scss" scoped>
// :deep(.uni-collapse-item__wrap) {
//   height: auto !important;
// }
// :deep(.uni-collapse-item__title:not(.is-open) + .uni-collapse-item__wrap) {
//   height: 0 !important;
// }
.top-level {
  border-radius: 12rpx;
  overflow: hidden;
  +.top-level { margin-top: 30rpx;}
}
:deep(.uni-collapse-item__title) {
  flex-direction: row-reverse;
  background-color: $uni-bg-color-hover;
}
:deep(.uni-list-item__content) {
  justify-content: center;
}
:deep(.uni-collapse-item__title-arrow) {
  margin: 0 0 0 20rpx;
}
:deep(.uni-collapse-item__title-box) {
  background-color: transparent;
  padding: 0 30rpx 0 10rpx;
}
</style>