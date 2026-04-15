<script setup>
const props = defineProps({
  data: Object
})
</script>

<template>
  <div v-if="data?.id" class="teacher-card">
    <a-avatar v-if="data?.headUrl" :src="data.headUrl" :size="114" shape="square" />
    <a-avatar v-else :size="114" shape="square" style="background-color: var(--aigc-primary-color)">
      <template #icon><ph-student weight="fill" class="anticon" /></template>
    </a-avatar>
    <div class="teacher-card-content">
      <div class="teacher-card-header">
        <a-typography-title :level="5" :content="data?.teacherName" class="teacher-card-header-name"></a-typography-title>
        <a-tag v-if="1 == data?.isIncharge" :bordered="false" color="cyan">课程负责人</a-tag>
        <a-tag v-if="data?.titles" :bordered="false" color="geekblue">{{ data?.titles?.join('') }}</a-tag>
      </div>
      <div v-if="data?.introduction" class="teacher-card-intro">
        <a-typography-paragraph :ellipsis="{rows: 3, expandable: true, symbol: '更多'}" :content="data?.introduction"></a-typography-paragraph>
      </div>
    </div>
  </div>
</template>

<style lang="less" scoped>
.teacher-card {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 16px;
  border-radius: 16px;
  border: 1px solid #EEF2FF;
  box-shadow: 0px 4px 6px -2px #10182808;
  box-shadow: 0px 12px 16px -4px #BCA3E51A;

  &-content {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 8px;
  }

  // 姓名头衔
  &-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;

    &-name {
      flex: 1;
      margin: 0;
    }
  }
}
</style>