<script setup>
// defineProps({
//   title: Boolean
// })
</script>
<template>
  <t-typography-title v-if="$attrs.level"><slot /></t-typography-title>
  <t-typography-text v-else><slot /></t-typography-text>
</template>