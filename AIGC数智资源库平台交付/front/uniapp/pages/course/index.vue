<template>
	<page>
    <template v-for="item in data">
      <course-card :data="item" />
    </template>
	</page>
</template>

<script setup>
  import { getCourseList } from '@/core/course'
  import CourseCard from './components/card.vue'
  
  // 课程列表
  const data = ref([])

  // 是否微课
  const isLesson = inject('lesson', null)
  const title = computed(() => isLesson ? '微课' : '课程')
  
  // 加载数据
  const controller = { page: 1, next: false }
  const loadData = (page = 1) => {
    const params = { page, size: 10 }
    isLesson && (params.courseType = isLesson)
    getCourseList(params).then((e) => {
      const { items = [], totalPages = 1, page = 1 } = e.data
      controller.page = page
      controller.next = totalPages > page
      if (page > 1) {
        data.value = data.value.concat(items)
      } else {
        data.value = items
      }
    }).finally(() => uni.stopPullDownRefresh())
  }
  
  // 页面加载
  onLoad(() => loadData())
  
  // 下拉刷新
  onPullDownRefresh(() => {
    console.log('onPullDownRefresh')
    loadData()
  })
  
  // 加载更多
  onReachBottom(() => {
    console.log('onReachBottom')
    controller.next && loadData(controller.page + 1)
  })
</script>

<style lang="scss" scoped>
.page {
  padding: 20rpx 28rpx 40rpx;
}
</style>
