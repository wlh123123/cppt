<script setup>
// 使checkbox支持数字类型（0/1）
const model = defineModel({ type: [Number, String], default: 0})
</script>

<template>
  <t-checkbox :checked="model == 1" @change="e => model = e ? 1 : 0">
    <!-- 动态透传所有插槽 -->
    <template v-for="(_, name) in $slots" #[name]="slotData">
      <slot :name="name" v-bind="slotData || {}"></slot>
    </template>
  </t-checkbox>
</template>
