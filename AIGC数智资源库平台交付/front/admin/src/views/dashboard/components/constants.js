/**
 * 生成 ECharts 半环形图参数
 */
export const getPadAnglePieOptions = (name, data) => {
  return {
    tooltip: {
      trigger: 'item'
    },
    legend: {
      show: false,
      top: '5%',
      left: 'bottom'
    },
    series: [
      {
        name, data,

        type: 'pie',
        radius: ['40%', '90%'],
        // 半圆
        // center: ['50%', '70%'],
        // adjust the start and end angle
        // startAngle: 180,
        // endAngle: 360,

        avoidLabelOverlap: false,
        stillShowZeroSum: false,
        // padAngle: 5,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: false,
            fontSize: 40,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        }
      }
    ]
  }
}
