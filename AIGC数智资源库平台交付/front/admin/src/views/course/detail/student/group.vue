<script setup>
import { useConfrimDialog, useConfirmData } from '@/composables'
import { MessagePlugin } from 'tdesign-vue-next'
import { groupOptions } from './constants'
import useStudentGroupApi from '@/api/course/student-group'

// 数据引用
const model = defineModel()
const groups = defineModel('groups')

// 属性
const props = defineProps({
  courseId: Number,
})

// 学生分组接口
const studentGroupApi = useStudentGroupApi(props.courseId)

// 加载分组数据
const loadData = (groupId = 0) => {
  model.value = groupId
  studentGroupApi.getList().then(e => {
    groups.value = e.data
  })
}

// 立即加载
onMounted(() => loadData())

// 编辑分组临时变量
const edit = ref()

// 保存，添加或修改
const save = async (groupName) => {
  const { id, title } = edit.value
  if (!title) return;

  if (id) {
    await studentGroupApi.update(id, { groupName: title }).then(e => {
      loadData(id)
    })
  } else {
    await studentGroupApi.create({ groupName: title }).then(e => {
      loadData(e.data?.groupId || 0)
    })
  }
  edit.value = null
}

// 删除，只能删除当前选中的分组
const remove = (group) => {
  const { groupId: id, groupName: name } = group
  const { value, message, success } = useConfirmData({ id, name }, '分组', '删除')
  useConfrimDialog({
    header: '删除分组',
    body: message,
    confirmBtn: { theme: 'danger' },
    width: 400,
    onConfirm: () => {
      return studentGroupApi.remove(model.value).then(e => {
        MessagePlugin.success(e?.message || success)
        loadData()
      })
    }
  })
}

// 点击更多菜单
const clickOption = (type, group) => {
  if (type == 'rename') {
    edit.value = {id: group.groupId, title: group.groupName }
  } else if (type == 'remove') {
    remove(group)
  }
}
</script>

<template>
  <t-space :size="8" align="center" class="student-group">
    <!-- 全部分组 -->
    <div class="student-group-item all" :class="{active: model == 0}" @click="model = 0">全部</div>

    <!-- 分组列表 -->
    <template v-for="group in groups">
      <!-- 编辑分组 -->
      <t-input v-if="edit?.id == group.groupId" v-model="edit.title" :maxcharacter="40" auto-width autofocus size="small" @enter="save()" @blur="edit = null" placeholder="修改分组名称">
        <template #suffix><ph-check-circle weight="fill" class="save-icon" @mousedown.prevent="save()" /></template>
      </t-input>
      <!-- 显示分组 -->
      <div v-else class="student-group-item" :class="{active: model == group.groupId}"
        @click="model = group.groupId">
        <span>{{ group.groupName }}</span>
        <!-- 激活状态有更多操作 -->
        <t-dropdown v-if="model == group.groupId" :options="groupOptions" trigger="click" @click="(e) => clickOption(e.value, group)">
          <s-button icon="ph-dots-three-vertical" size="small" />
        </t-dropdown>
      </div>
    </template>

    <!-- 添加新分组 -->
    <template v-if="!edit?.id">
      <t-input v-if="edit" v-model="edit.title" :maxcharacter="40" auto-width autofocus size="small" @enter="save()" @blur="edit = null" placeholder="新增分组">
        <template #suffix><ph-check-circle weight="fill" class="save-icon" @mousedown.prevent="save()" /></template>
      </t-input>
      <s-button v-else icon-tip="新增分组" icon="ph-plus" size="small" @click="edit = {title:''}" />
    </template>
  </t-space>
</template>

<style lang="less" scoped>
.student-group {
  padding: var(--td-comp-paddingTB-m) var(--td-comp-paddingLR-l) var(--td-comp-paddingTB-s);

  &-item {
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 0 12px;
    line-height: 30px;
    border-radius: 100px;
    color: var(--td-text-color-primary);
    &.active {
      &:not(.all) { padding-right: 0 }
      font-weight: 500;
      background: var(--td-brand-color-1);
    }
  }

  .save-icon {
    cursor: pointer;
    color: var(--td-success-color);
  }

  .t-tag { cursor: pointer; }
}
</style>