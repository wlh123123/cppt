<script setup>
import router from '@/router'
import { useGlobalStore } from '@/store'
import { useRouteParams } from '@vueuse/router'
import { useNotesApi, columns, menus } from '@/api/notes'

const api = useNotesApi()

// 选中的记录
const selected = ref([])

const noteType = useRouteParams('type')
// 左边菜单选择
const onMenuChanged = type => {
  router.replace({ name: 'Notes', params: { type } })
}

// 过滤条件
const filter = reactive({
  keyword: null
})

// 搜索条件
const search = ref('')
const onSearch = () => filter.keyword = search.value

const loadData = (params) => {
  filter.keyword && (params.keyword = filter.keyword)
  if (noteType.value == 'personal') {
    params.noteType = 1
  } else if (noteType.value == 'public') {
    // params.openFlag = 1
    params.noteType = 3
  } else if (noteType.value != 'trash') {
    params.noteType = 2
  }
  return api.getList(params, noteType.value == 'trash')
}

const table = useTemplateRef('table')
// 恢复
const restore = () => {
  api.restore(selected.value).then(() => {
    selected.value = []
    table.value?.setReload()
  })
}
const remove = (hard = null) => {
  useGlobalStore().modal.confirm({
    title: '温馨提示',
    content: `确定把选中的${selected.value.length}条笔记${hard?'彻底删除':'移入回收站'}吗?`,
    okButtonProps: { danger: true },
    onOk: () => {
      return api.remove(selected.value, hard).then(() => {
        selected.value = []
        table.value?.setReload()
        return true
      })
    }
  })
}

// 编辑
const edit = ref(false)
const editing = ref(false)
const save = () => {
  let { noteId, title, content } = edit.value
  title = title?.trim()
  content = content?.trim()
  // 提交数据的方法
  const submitFunc = (data) => {
    if (!noteId) {
      data.noteType = noteType.value == 'public' ? 3 : 1
    }
    return noteId ? api.update(noteId, data) : api.create(data)
  }

  if (!content) {
    alert('请填写内容')
  } else {
    editing.value = true
    submitFunc({ content }).then(e => {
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
</script>

<template>
  <flex :gap="4" fill class="page-notes">
    <aside class="select-none">
      <flex :gap="4" align="stretch" column>
        <a v-for="menu in menus" :key="menu.key" :class="{active: noteType == menu.key}" @click.present="onMenuChanged(menu.key)">{{ menu.title}}</a>
      </flex>
    </aside>

    <main>
      <flex justify="between" align="center" :gap="8" wrap>
        <!-- <flex align="center" :gap="12"> -->
        <div>
          <a-space v-if="edit !== false">
            <a-button shape="round" :disabled="editing" size="large" @click="edit = false">取消</a-button>
            <primary-button shape="round" :loading="editing" size="large" @click="save">保存笔记</primary-button>
          </a-space>
          <a-space v-else :size="4">
            <template v-if="noteType == 'trash'">
              <template v-if="selected.length > 0">
                <a-button type="primary" shape="round" size="large" @click="restore()">恢复到原处</a-button>
                <a-button shape="round" size="large" danger @click="remove(1)">彻底删除</a-button>
              </template>
            </template>
            <template v-else>
              <a-button v-if="noteType != null" type="primary" shape="round" size="large" @click="setEdit()">新建笔记</a-button>
              <a-button v-if="selected.length > 0" shape="round" size="large" @click="remove()">移入回收站</a-button>
            </template>
          </a-space>
        </div>
        <div v-if="edit === false" class="search">
          <search-input v-model="search" @enter="onSearch" placeholder="请输入关键词搜索" allow-clear small />
        </div>
      </flex>

      <flex fill column class="table">
        <div v-if="edit !== false" class="editor">
          <editor v-model="edit.content" tools autofocus></editor>
        </div>
        <template v-else>
          <dynamic-table
            ref="table"
            row-key="noteId"
            v-model="selected"
            :load="loadData"
            :columns="columns"
            selection
            sticky>
            <template #bodyCell="{ column, record }">
              <div v-if="column.dataIndex === 'content'" class="note-item">
                <div v-html="record.content" class="note-content"></div>
                <a @click="setEdit(record)"><ph-pencil-line /></a>
              </div>
            </template>
            <!-- <template #emptyText="">
              <a-result>
                <template #icon>
                  <img src="@/assets/course/empty.png" width="128" />
                </template>
                <template v-if="noteType == 'personal' || noteType == 'public'" #subTitle>
                  <primary-button shape="round" @click="edit = ''">
                    <ph-plus class="anticon" />
                    <span>创建笔记</span>
                  </primary-button>
                </template>
                <template v-else #subTitle>
                  {{ noteType == 'trash' ? '回收站没有笔记' : '你还没有课程笔记' }}
                </template>
              </a-result>
            </template> -->
          </dynamic-table>
        </template>
      </flex>
    </main>
  </flex>
</template>


<style lang="less" scoped>
.page-notes {
  padding: 0 24px 24px;

  aside {
    flex-shrink: 0;
    width: 108px;
    padding: 22px 12px 12px 0;

    a {
      color: #475569;
      font-size: 14px;
      font-weight: 400;
      line-height: 36px;
      border-radius: 36px;
      text-align: center;

      &.active {
        color: #1E293B;
        font-weight: 500;
        background: #E0E7FF;
      }
    }
  }
  
  main {
    flex: 1;
    display: flex;
    flex-direction: column;
    padding: 20px;
    border-radius: 20px;
    background: #FFFFFF;

    .table {
      margin-top: 20px;
    }
  }

  .search {
    width: 250px;
    flex-shrink: 0;
  }

  .note-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
  }
  .note-content {
    flex: 1;
    white-space: pre-wrap;
    word-wrap: break-all;
    overflow-wrap: anywhere;
  }
}
</style>