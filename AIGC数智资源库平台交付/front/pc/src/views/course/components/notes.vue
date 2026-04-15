<script setup>
import { storeToRefs } from 'pinia'
import { useGlobalStore, useUserStore } from '@/store'
import { oauth } from '@/api/http'
import { useNotesApi } from '@/api/notes'

// 组件属性
const props = defineProps({
  courseId: [ String, Number ],
  resourceId: [ String, Number ]
})

// 加载数据
const api = useNotesApi()
const loading = ref(false)
const loadData = (params) => {
  loading.value = true
  return api.getList({ ...props, ...params, size: 1e6 })
    .finally(() => loading.value = false)
}

// 笔记列表
const table = useTemplateRef('table')

// 编辑
const edit = ref(false)
const editing = ref(false)
const save = () => {
  let { noteId, title, content } = edit.value
  title = title?.trim()
  content = content?.trim()
  // 提交数据的方法
  const submitFunc = (data) => {
    return noteId ? api.update(noteId, data) : api.create(data)
  }

  if (!content) {
    alert('请填写内容')
  } else {
    editing.value = true
    submitFunc({
      ...props,
      content,
      noteType: 2,
      // openFlag: 0
    }).then(e => {
      edit.value = false
      useGlobalStore().message.success('已保存')
    }).finally(() => {
      editing.value = false
    })
  }
}
// 设置编辑状态，新增或修改
const setEdit = (note = {content: ''}) => {
  edit.value = note
}

// 删除
const remove = (note) => {
  useGlobalStore().modal.confirm({
    title: '删除笔记',
    content: '确定删除这条笔记吗？',
    okButtonProps: { danger: true },
    width: 350,
    onOk: () => {
      return api.remove(note.noteId).then(e => {
        useGlobalStore().message.success('已删除')
        table.value?.setReload()
        return true
      })
    }
  })
}

// 切换资源
watch(() => props.resourceId, (changed) => {
  changed && table.value?.setReload()
})

// 当前登录用户信息
const userStore = useUserStore()
const { userInfo } = storeToRefs(userStore)

// 准备就绪
const ready = computed(() => props.courseId && props.resourceId)
</script>

<template>
  <div v-if="edit !== false" class="editor">
    <a-space style="margin-bottom: 16px;">
      <a-button shape="round" :disabled="editing" @click="edit = false">取消</a-button>
      <primary-button shape="round" :loading="editing" @click="save">发布</primary-button>
    </a-space>
    <editor v-model="edit.content" tools simple autofocus></editor>
  </div>
  <template v-else-if="ready">
    <dynamic-table v-if="userInfo" ref="table" :load="loadData" type="list" hide-pagination>
      <template #default="{ list, reload }">
        <primary-button shape="round" @click="setEdit()">
          <ph-plus class="anticon" />
          <span>添加笔记</span>
        </primary-button>

        <!-- 笔记列表 -->
        <div v-for="(note,index) in list" class="note-item">
          <div v-html="note.content" class="note-item-content"></div>
          <div class="note-item-footer">
            <a-typography-text type="secondary">{{ note.createTime }}</a-typography-text>
            <a-space :size="8" align="center" class="edit-icon">
              <a @click="setEdit(note)"><ph-pencil-line /></a>
              <a @click="remove(note)"><ph-trash /></a>
            </a-space>
          </div>
        </div>
      </template>
      <template #empty>
        <a-result v-if="!loading">
          <template #icon>
            <img src="@/assets/course/empty.png" width="128" />
          </template>
          <!-- 已登录未做笔记 -->
          <template #subTitle>
            <primary-button shape="round" @click="setEdit()">
              <ph-plus class="anticon" />
              <span>添加笔记</span>
            </primary-button>
          </template>
        </a-result>
      </template>
    </dynamic-table>
    <template v-else-if="!loading">
      <!-- 数据为空 -->
      <a-result>
        <template #icon>
          <img src="@/assets/course/empty.png" width="128" />
        </template>
        <!-- 已登录未做笔记 -->
        <!-- <template #subTitle>
          <primary-button v-if="userInfo" shape="round" @click="edit = ''">
            <ph-plus class="anticon" />
            <span>添加笔记</span>
          </primary-button>
          <template v-else>需要登录才能做笔记</template>
        </template> -->
        <!-- 未登录 -->
        <template #extra>
          <primary-button shape="round" @click="oauth(true)">
            <ph-user class="anticon" />
            <span>立即登录</span>
          </primary-button>
        </template>
      </a-result>
    </template>
  </template>
</template>

<style lang="less" scoped>
// .editor {}
.note-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 12px;
  border-radius: 20px;
  background: white;

  margin-top: 16px;

  .edit-icon { display: none }
  &:hover .edit-icon {
    display: inline-flex;
  }

  &-content {
    // overflow: auto;
    white-space: pre-wrap;
    word-wrap: break-all;
    overflow-wrap: anywhere;
  }

  &-footer {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
}
</style>