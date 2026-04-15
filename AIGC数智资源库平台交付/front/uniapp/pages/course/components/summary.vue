<template>
  <view class="summary">
    <uni-section v-if="data.courseOverview" title="课程概述" type="line">
      <text>{{data.courseOverview}}</text>
    </uni-section>
    <uni-section v-if="data.teachingObjectives" title="授课目标" type="line">
      <text>{{data.teachingObjectives}}</text>
    </uni-section>
    <uni-section v-if="data.prerequisiteKnowledge" title="预备知识" type="line">
      <text>{{data.prerequisiteKnowledge}}</text>
    </uni-section>
    <uni-section v-if="data.summaryReferences" title="参考资料" type="line">
      <text>{{data.summaryReferences}}</text>
    </uni-section>
  </view>
</template>

<script setup>
defineProps({ data: Object })
</script>

<style lang="scss" scoped>
.summary {
  .uni-section {
    background-color: transparent;
    :deep(.uni-section-header) {
      padding-left: 0;
      padding-right: 0;
      font-size: 32rpx;
      font-weight: 600;
    }
  }
  
  // // padding: 0 32rpx;
  // &-header {
  //   font-size: $uni-font-size-xlg;
  //   font-weight: 600;
  //   padding-bottom: 16rpx;
  //   &:not(:first-child) {
  //     margin-top: 40rpx;
  //   }
  // }
  // &-content {
  //   white-space: pre-wrap;
  // }
}
</style>