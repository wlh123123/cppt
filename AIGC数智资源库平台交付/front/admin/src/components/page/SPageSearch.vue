<script setup>
const emit = defineEmits(['change', 'typing'])
</script>

<template>
  <t-input
    style="width: 260px"
    @enter="emit('change')"
    @clear="emit('change')"
    @change="emit('typing')"
    clearable>
    <template #prefix-icon>
      <ph-magnifying-glass />
    </template>
  </t-input>
</template>
