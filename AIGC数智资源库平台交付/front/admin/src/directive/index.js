import hasUserRole, { hasRole } from './permission/hasRole'

export { hasRole }

export default {
  install(app, options) {
    app.directive('HasRole', hasUserRole)

    app.config.globalProperties.$hasRole = hasRole
  }
}
