import { defineStore } from 'pinia'
import { getConfig, setConfig } from '@/api/config'

const storageKey = 'common'

// 系统公共配置
export const useSystemStore = defineStore('system-config', () => {
  // 系统公共配置参数
  const data = ref()

  // 刷新数据
  const init = () => {
    return !data.value?.title && getConfig(storageKey).then(e => data.value = e)
  }

  // 保存数据
  const save = (value) => {
    return setConfig(storageKey, value).then(e => {
      data.value = value
    })
  }

  return { data, init, save }
})
