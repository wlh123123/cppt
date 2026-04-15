import { defineStore } from 'pinia'

export const useSettingStore = defineStore('setting', () => {
  // 次级菜单控制变量
  const sider = ref(true)

  return { sider }
})
