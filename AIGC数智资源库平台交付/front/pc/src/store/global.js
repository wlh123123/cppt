import { Modal, message, notification } from 'ant-design-vue'

export const useGlobalStore = defineStore('global', () => {
  return {
    message,
    notification,
    modal: Modal
  }
})
