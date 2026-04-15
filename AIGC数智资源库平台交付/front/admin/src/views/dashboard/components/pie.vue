<script setup>
import * as echarts from 'echarts'
import { getPadAnglePieOptions } from './constants'

const props = defineProps({
  data: Array
})

const canvas = useTemplateRef('chart')
onMounted(() => {
  const chart = echarts.init(canvas.value)
  chart.setOption(getPadAnglePieOptions('资源数量', props.data))
})
</script>
<template>
  <div ref="chart"></div>
</template>