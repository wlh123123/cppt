<template>
  <view v-if="data && data.length > 0" class="teachers">
    <view v-for="teacher in data" class="teacher">
      <image v-if="teacher?.headUrl" ::src="teacher.headUrl" mode="aspectFill" class="avatar"></image>
      <view v-else class="avatar">
        <ph-student weight="fill" />
      </view>
      
      <view class="name">{{ teacher.teacherName }}</view>
      
      <view class="titles">
        <uni-tag v-if="1 == teacher?.isIncharge" text="课程负责人" circle></uni-tag>
        <uni-tag v-if="teacher?.titles" :text="teacher?.titles?.join('')" type="primary" circle></uni-tag>
      </view>
      <view v-if="teacher?.introduction" class="intro">
        <text>{{ teacher.introduction }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
const props = defineProps({ data: Array })
</script>

<style lang="scss" scoped>
.teachers {
  width: 100%;
  display: flex;
  flex-wrap: wrap;
  // grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 16rpx;
}
.teacher {
  flex: 1 1 40%;
  display: flex;
  align-items: center;
  flex-direction: column;
  gap: 16rpx;
  border-radius: 24rpx;
  padding: 24rpx 16rpx 16rpx;
  background: $uni-text-color-inverse;
  border: 1px solid $uni-border-color;
  box-shadow: 0px 4px 6px -2px #10182808;
  box-shadow: 0px 12px 16px -4px #BCA3E51A;
  &:last-child:nth-child(odd) { flex: 1 1 100% }
  
  .avatar {
    width: 112rpx;
    height: 112rpx;
    border-radius: 112rpx;
    font-size: 56rpx;
    color: $uni-text-color-inverse;
    background-color: $uni-color-primary;
    display: flex;
    align-items: center;
    justify-content: center;
    overflow: hidden;
  }
  .name {
    font-size: $uni-font-size-xlg;
    font-weight: 600;
  }
  .titles {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 16rpx;
  }
  .intro {}
  
  // .charger {
  //   border: 0;
  //   color: #0891B2;
  //   background-color: #F0FDFA;
  // }
  // :deep(.uni-tag--primary) {
  //   border: 0;
  //   color: $uni-color-primary;
  //   background-color: $uni-border-color;
  // }
}
</style>