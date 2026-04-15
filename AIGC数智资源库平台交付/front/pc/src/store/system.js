import { defineStore } from 'pinia'
import { getPage } from '@/api/page'

const storageKey = 'common'

// 系统公共配置
export const useSystemStore = defineStore('system-config', () => {
  // 系统公共配置参数
  const data = ref()

  // 刷新数据
  const init = () => {
    return !data.value?.title && getPage(storageKey).then(e => data.value = e)
  }

  return { data, init }
})
