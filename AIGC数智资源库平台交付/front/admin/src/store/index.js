import { createPinia } from 'pinia'
import { createPersistedState } from 'pinia-plugin-persistedstate'

export const store = createPinia()
// store.use(createPersistedState())
// export { store }

export { convertToTree } from './modules/cache'
export * from './modules/system'
export * from './modules/org'
export * from './modules/user'
export * from './modules/vars'
export * from './modules/category'
export * from './modules/setting'
export * from './modules/upload'

export default store
