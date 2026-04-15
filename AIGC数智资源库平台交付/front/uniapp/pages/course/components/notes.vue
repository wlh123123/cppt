<template>
  <!-- 编辑状态 -->
  <note v-if="edit !== null" :note="edit" :extra="{noteType: 2, courseId, resourceId}" is-edit @saved="saved()" @cancel="edit = null"></note>
  <!-- 列表状态 -->
  <template v-else>      
    <view>
      <button type="primary" size="mini" @click="create()">添加笔记</button>
    </view>
    <template v-for="(note,index) in data">
      <note :note="note" @restored="removed(index)" @removed="removed(index)" @edit="edit = data[index]">
      </note>
    </template>
    <view v-if="!data?.length && !loading" class="empty">暂无记录</view>
  </template>
</template>

<script setup>
  import { useUserStore } from '@/store/user'
  import useNotesApi from '@/core/notes'

  // 组件属性
  const props = defineProps({
    courseId: [ String, Number ],
    resourceId: [ String, Number ]
  })
  
  const api = useNotesApi()
  const data = ref([])
  
  const edit = ref(null)
  const saved = (e) => {
    edit.value = null
    loadData()
  }
  
  // 加载数据
  const loading = ref(true)
  const controller = { page: 1, next: false }
  const loadData = (page = 1) => {
    loading.value = true
    const { courseId, resourceId } = props
    const params = { courseId, resourceId, page, size: 1e6 }

    return api.getList(params).then(e => {
      const { items = [], totalPages = 1, page = 1 } = e.data
      controller.page = page
      controller.next = totalPages > page
      if (page > 1) {
        data.value = data.value.concat(items)
      } else {
        data.value = items
      }
    }).finally(() => {
      loading.value = false
      uni.stopPullDownRefresh()
    })
  }
  
  // 删除或移入移出回收站都要移出当前记录
  const removed = (index) => {
    data.value = data.value.filter((_,idx) => idx != index)
  }
  
  const create = () => {
    useUserStore().checkLogin('当前访问需要先登录账号', () => {
      edit.value = { content: '' }
    })
  }
  
  // 页面加载
  onShow(() => {
    useUserStore().checkLogin('当前访问需要先登录账号', () => {
      loadData()
    })
  })
</script>

<style lang="scss" scoped>
.page {
  padding: 0 28rpx 20rpx;
  
  .sticky-segmented {
    position: sticky;
    top: 0;
    margin-bottom: 16rpx;
    background-color: #E0E7FF;
    z-index: 999;
  }
  
  .empty {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 30vh;
    font-size: $uni-font-size-base;
    color: $uni-text-color-grey;
  }
}
</style>

