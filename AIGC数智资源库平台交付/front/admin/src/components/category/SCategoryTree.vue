<script setup>
import { storeToRefs } from 'pinia'
import EmptyIcon from '@/assets/svg/undraw_no-data.svg'

// 预设全局静态分类操作对象，含4个方法 { load, create, update, remove }
import {
  useRepositoryStore,    // 资源库
  useLabelStore,         // 标签

  useQuestionCategoryStore, // 习题分组
  useHomeworkCategoryStore, // 作业分组
  
  useCourseCategoryStore, // 课程分组
  useLessonCategoryStore, // 微课分组

  // 这几个是甲方提供数据，不可变更，只有load
  useStudentGroupStore,    // 学生组织架构
  useTeacherGroupStore,    // 教师组织架构
  // useCourseGroupStore,     // 课程分类
  // useClassesStore,         // 班级列表，用处？
} from '@/store'

// 数据类型
const storeTypes = {
  repository: useRepositoryStore,
  label: useLabelStore,
  question: useQuestionCategoryStore,
  homework: useHomeworkCategoryStore,
  course: useCourseCategoryStore,
  lesson: useLessonCategoryStore,
  // course: useCourseGroupStore,
  // lesson: useCourseGroupStore,
  teacher: useTeacherGroupStore,
  student: useStudentGroupStore,
  // classes: useClassesStore,
}

// 数据绑定，数组形式
const model = defineModel()
// 当前选中对象，单个
const active = defineModel('active')
// 展开的节点
const expanded = ref([])

// 组件属性
const props = defineProps({
  type: [String, Function],
  // 外部传入的加载数据的方法，该方法只能有个代表强制刷新的参数
  // load: { type: Function, required: true },
  // 是否严选
  checkStrictly: Boolean,
  // 是否复选框
  checkable: Boolean,
  // 自动选中第一个
  autoSelectFirst: Boolean,
  // 是否显示顶级“全部分类”
  allTitle: String
})

// 数据实例
const store = props.type instanceof Function ? props.type : storeTypes[props.type]
const api = store()
const { data, flatList } = storeToRefs(api)
const allData = computed(() => data.value ? [{ id: 0, name: `${props.allTitle}`}].concat(data.value) : [])

// 强刷新数据
const refresh = () => {
  api.load(true)
}

// 初始化加载数据
onMounted(() => {
  api.load().then(() => {
    if (props.autoSelectFirst && !model.value && data.value?.length > 0) {
      active.value = data.value[0].id
    }
  })
})

// 点击菜单
const onClick = (e) => {
  const value = e.node.value
  expanded.value.push(value)
  active.value = value
}

// ---- 以下是固定表达，无需更改
const validate = async () => {
  if (!props.checkable) {
    if (!active.value) throw 'empty'
    return active.value
  } else {
    if (!model.value) throw 'empty'
    return flatList.value.filter(e => model.value.includes(e.id))
  }
}
defineExpose({ refresh, validate, data, flatList })
</script>

<template>
  <t-tree
    v-model="model"
    v-model:expanded="expanded"
    :data="allTitle ? allData : data"
    :checkable="checkable"
    :check-strictly="checkStrictly"
    :keys="{value: 'id', label: 'name', children: 'child'}"
    :activable="!checkable"
    :actived="[active]"
    @click="onClick"
    :transition="false"
    hover
    expand-on-click-node
    value-mode="all"
  >
    <!-- 动态透传所有插槽 -->
    <template v-for="(_, name) in $slots" #[name]="slotData">
      <slot :name="name" v-bind="slotData || {}"></slot>
    </template>

    <template #empty>
      <div class="empty">
        <!-- <empty-icon /> -->
      </div>
    </template>
  </t-tree>
</template>

<style scoped>
.empty {
  height: 100%;
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
