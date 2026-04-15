<script setup>
import { storeToRefs } from 'pinia'
import { useGlobalStore, useUserStore } from '@/store'
import { oauth } from '@/api/http'
import { useCommentsApi } from '@/api/comments'

// 组件属性
const props = defineProps({
  courseId: [ String, Number ]
})

// 加载数据
const api = useCommentsApi()
const loading = ref(false)
const loadData = (params) => {
  loading.value = true
  return api.getList({ ...props, ...params })
    .finally(() => loading.value = false)
}

const comment = ref('')
const saving = ref(false)
const save = () => {
  let content = comment.value?.trim()

  if (!content) {
    alert('请填写评价内容')
  } else {
    saving.value = true
    api.create({
      ...props,
      content,
    }).then(e => {
      comment.value = ''
      table.value?.setReload()
      useGlobalStore().message.success('已保存')
    }).finally(() => {
      saving.value = false
    })
  }
}

// 列表
const table = useTemplateRef('table')

// 删除
const remove = (row) => {
  useGlobalStore().modal.confirm({
    title: '删除评价',
    content: '确定删除这条评价吗？',
    okButtonProps: { danger: true },
    width: 350,
    onOk: () => {
      return api.remove(row.commentId).then(e => {
        useGlobalStore().message.success('已删除')
        table.value?.setReload()
        return true
      })
    }
  })
}

// 当前登录用户信息
const userStore = useUserStore()
const { userInfo } = storeToRefs(userStore)
</script>

<template>
  <template v-if="userInfo">
    <!-- {{ userInfo }} -->
    <dynamic-table ref="table" :load="loadData" type="list">
      <template #total></template>
      <template #default="{ list, reload }">
        <div v-for="(comment, index) in list" class="comment-item">
          <div class="comment-item-header">
            <a-space :size="8" align="center">
              <a-avatar v-if="comment.createBy?.avatar" :src="comment.createBy.avatar" :size="24" />
              <a-avatar v-else :size="24" style="background-color: var(--aigc-primary-color)">
                <template #icon><ph-student weight="fill" class="anticon" /></template>
              </a-avatar>
              <span>{{ comment.createBy?.userName}}</span>
            </a-space>
            <a-space :size="8" align="center">
              <a v-if="userInfo.id == comment.createBy?.userId" @click="remove(comment)" class="edit-icon">删除</a>
              <a-typography-text type="secondary">{{ comment.createTime }}</a-typography-text>
            </a-space>
          </div>
          <div v-html="comment.content" class="comment-item-content"></div>
        </div>
      </template>
      <template #empty>
        <a-result v-if="!loading">
          <template #icon>
            <img src="@/assets/course/empty.png" width="128" />
          </template>
          <template #subTitle>
            还没有评价
          </template>
        </a-result>
      </template>
    </dynamic-table>
    <div class="comment-area">
      <a-textarea v-model:value="comment" placeholder="请输入评价内容" :auto-size="{ minRows: 2, maxRows: 5 }"></a-textarea>
      <primary-button shape="round" :loading="saving" @click="save">发布</primary-button>
    </div>
  </template>
  <template v-else-if="!loading">
    <!-- 数据为空 -->
    <a-result>
      <template #icon>
        <img src="@/assets/course/empty.png" width="128" />
      </template>
      <template #extra>
        <primary-button shape="round" @click="oauth(true)">
          <ph-user class="anticon" />
          <span>立即登录</span>
        </primary-button>
      </template>
    </a-result>
  </template>
</template>

<style lang="less" scoped>
.comment-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 12px;

  &:hover .edit-icon {
    display: inline-flex;
  }

  &-content {
    // overflow: auto;
    white-space: pre-wrap;
    word-wrap: break-all;
    overflow-wrap: anywhere;
  }

  &-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
}
.comment-area {
  display: flex;
  // flex-direction: column;
  align-items: center;
  gap: 8px;
  margin-top: 16px;
}
</style>