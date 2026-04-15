<template>
  <page @pageLoad="onPageLoad" is-auth>
    <!-- 编辑状态 -->
    <note v-if="edit !== null" :note="edit" :extra="{noteType: tab == 2 ? 3 : 1}" is-edit @saved="saved()" @cancel="edit = null"></note>
    <!-- 列表状态 -->
    <template v-else>
      <uni-segmented-control :current="tab" :values="tabs" style-type="text" active-color="#4F46E5" @clickItem="changeTab" class="sticky-segmented" />
      
      <template v-for="(note,index) in data">
        <note :note="note" :is-trash="tab == 3" @restored="removed(index)" @removed="removed(index)" @edit="edit = data[index]">
        </note>
      </template>
      <view v-if="!data?.length && !loading" class="empty">暂无记录</view>
      
      <uni-fab v-show="[1,2].includes(tab)" horizontal="right" :pop-menu="false" :pattern="pattern" @fabClick="edit = { content: '' }" />
    </template>
  </page>
</template>

<script setup>
  import { useUserStore } from '@/store/user'
  import useNotesApi from '@/core/notes'
  const pattern = {
    // color: '',
    selectedColor: '#FFFFFF',
    buttonColor: '#4F46E5',
    // icon: '', 无法使用phIcon
  }
  const tab = ref(0)
  const tabs = ['课堂笔记', '个人笔记', '公开笔记', '回收站']
  
  const api = useNotesApi()
  const data = ref([])
  
  const edit = ref(null)
  const saved = (e) => {
    edit.value = null
    loadData()
  }
  watch(edit, (isEdit) => {
    isEdit === null ? uni.showTabBar({animation: true}) : uni.hideTabBar()
  })
  
  // 加载数据
  const loading = ref(true)
  const controller = { page: 1, next: false }
  const loadData = (page = 1) => {
    loading.value = true
    const params = { page, size: 20 }
    if (tab.value == 1) {
      params.noteType = 1
    } else if (tab.value == 2) {
      params.noteType = 3
    } else if (tab.value == 0) {
      params.noteType = 2
    }
    return api.getList(params, tab.value == 3).then(e => {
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
  
  // 切换类型
  const changeTab = (e) => {
    tab.value = e.currentIndex
    loadData()
  }
  // 删除或移入移出回收站都要移出当前记录
  const removed = (index) => {
    data.value = data.value.filter((_,idx) => idx != index)
  }
  
  // 当前登录用户信息
  const store = useUserStore()
  
  // 页面加载
  const onPageLoad = () => {
    loadData()
  }
  
  // 下拉刷新
  onPullDownRefresh(() => {
    loadData()
  })
  
  // 加载更多
  onReachBottom(() => {
    controller.next && loadData(controller.page + 1)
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

