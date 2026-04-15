<script setup>
import * as echarts from 'echarts'
import 'echarts-wordcloud'

import useDashboardApi from '@/api/dashboard'

const api = useDashboardApi()
const props = defineProps({
  total: { type: Number, default: 30 }
})

const canvas = useTemplateRef('chart')
onMounted(() => {
  const chart = echarts.init(canvas.value)

  api.getLabels(props.total).then(e => {
    const data = e.data.map(e => ({
      name: e.tagName,
      value: e.resourceCount,
      textStyle: {
        color: e.tagColor
      }
    }))

    chart.setOption({
      series: [{
        data,
        type: 'wordCloud',
        shape: 'circle',
        sizeRange: [12, 60],
        rotationRange: [-90, 90],
        rotationStep: 45,
        gridSize: 8,
      }]
    })
  })
})
</script>

<template>
  <div ref="chart"></div>
</template>