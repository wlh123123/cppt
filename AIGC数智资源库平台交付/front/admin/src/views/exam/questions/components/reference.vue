<script setup>
import { referenceColumns } from '../constants'
import useQuestion from '../index'

// 组件属性
const props = defineProps({
  question: { type: Object, required: true }
})

// 数据接口
const api = useQuestion()
const load = () => api.references(props.question.id)

const visible = ref(false)
// 初次显示
const onVisibleChange = () => {
  visible.value = true
}

</script>
<template>
  <t-popup
    placement="bottom-right"
    trigger="click"
    :showArrow="false"
    :delay="[300, 100]"
    @visible-change="onVisibleChange"
  >
    <template #content>
      <div id="question-referecne" class="referecne-popup">
        <h4>引用详情</h4>
        <div class="content">
          <s-table
            v-if="visible"
            ref="mtable"
            row-key="homeworkId"
            :api="load"
            :columns="referenceColumns"
            :default-sort="{ field: 'updateTime' }"
            :fixed-header="false" />
        </div>
      </div>
    </template>
    <t-link theme="default" hover="color">{{ question.referenceCount }}</t-link>
  </t-popup>
</template>

<style lang="less" scope>
.referecne-popup {
  padding: 12px;
  
  h4 { margin-bottom: 12px }

  .content {
    max-width: 600px;
    // max-height: 60vh;
    // overflow: auto;
  }
}
</style>