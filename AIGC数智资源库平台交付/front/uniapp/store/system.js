import { defineStore } from 'pinia'
import { getPage } from '@/core/page'

// 系统公共配置
export const useSystemStore = (name = 'common') => defineStore(`system-config-${name}`, () => {
  // 系统公共配置参数
  const data = ref()

  // 刷新数据
  const init = () => {
    return !data.value?.title && getPage(name).then(e => data.value = e)
  }

  return { data, init }
})
