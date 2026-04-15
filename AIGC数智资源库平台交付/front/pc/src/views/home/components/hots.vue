<script setup>
import { getHotCourseList } from '@/api/course'
import card from '../../course/components/card.vue'

const props = defineProps({
  type: [String, Number]
})

const loading = ref(false)
const loadData = () => {
  loading.value = true
  return getHotCourseList(props.type, 4).then(e => {
    return e
  }).finally(() => loading.value = false)
}

// 是否微课
provide('lesson', props.type)
</script>

<template>
  <a-spin :spinning="loading" :delay="500">
    <dynamic-table :load="loadData" type="list" hide-pagination>
      <template #default="{ list }">
        <a-row :gutter="[16, 16]">
          <a-col :span="6" v-for="course in list" :key="course.courseId" class="card">
            <card :data="course" :type="type" reverse />
          </a-col>
        </a-row>
      </template>
    </dynamic-table>
  </a-spin>
</template>

<style lang="less" scoped>

</style>
