import { useUserStore } from '@/store'

export const hasRole = (value) => {
  value = Array.isArray(value) ? value : [value]

  const { roles, isSuper } = useUserStore()
  return isSuper || roles?.some(role => value.includes(role))
}

export default {
  mounted(el, binding, vnode) {
    if (!hasRole(binding?.value)) {
      el.parentNode && el.parentNode.removeChild(el)
    }
  }
}
