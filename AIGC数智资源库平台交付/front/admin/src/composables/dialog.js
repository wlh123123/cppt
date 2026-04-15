const dialogNames = {}

/**
 * 继承 DialogPlugin，支持内嵌表单
 */
export const useConfrimDialog = (options) => {
  const { name } = options
  if (name) {
    if (dialogNames.hasOwnProperty(name)) {
      return true
    } else {
      dialogNames[name] = true
    }
  }

  return new Promise((resolve, reject) => {
    // 确认按钮加载中
    let loading = false

    // 表单模式
    const form = ref(null)
    // 处理表单body
    if (options.form) {
      // 表单属性
      options.formOptions = Object.assign(options.formOptions || {}, { ref: form })
      // 表单对话框有滚动条
      options.dialogClassName = 'dialog-auto-scroll'
      // 插入表单
      options.body = () => h(options.form, options.formOptions)
    }
    
    // 表单验证方法名，默认validate，该函数需要返回数据
    const validate = options.formOptions?.validate || 'validate'

    // 构造对话框
    const dialog = DialogPlugin({
      // closeOnEscKeydown: false,
      closeOnOverlayClick: false,
      destroyOnClose: true,
      width: 500,
      placement: 'center',
      attach: 'body',
      ...options,
      onConfirm: async() => {
        // 确认按钮显示加载中
        loading = true
        dialog.setConfirmLoading(true)

        try {
          const data = await form?.value?.[validate](dialog)
          const result = options?.onConfirm ? await options.onConfirm(data) : data
          // 关闭并返回正常
          dialog?.destroy()
          delete dialogNames[name]
          resolve(result)
        } catch(error) {
          if (options?.onFail instanceof Function) {
            options?.onFail(error, dialog)
          }
          // reject({ error, dialog })
          // 取消确认按钮加载中
          loading = false
          dialog.setConfirmLoading(false)
        }
      },
      onClosed: async () => {
        // 正在加载禁止关闭
        if (!loading) {
          try {
            // 可控关闭
            if (form?.value?.close) {
              await form.value.close(dialog)
            }

            dialog?.destroy()
            delete dialogNames[name]
            // reject()
          } catch(e) {}
        }
      }
    })
  })
}

/**
 * 提交时表单验证并返回数据
 */
export const useConfirmSubmit = (formRef, data) => {
  const form = useTemplateRef(formRef)
  return async () => {
    if (true !== await form.value.validate()) throw undefined
    return (data instanceof Function) ? data() : toValue(data)
  }
}

/**
 * 判断操作
 * @param data 单个或批量数据，单项结构必须是 {id:1, name:'名称'}
 * @param name 项目名称
 * @param type 操作类型
 * @return { single, message, value }
 */
export const useConfirmData = (data, name, type, success) => {
  // 数据有效性
  if (!data) throw '非法操作'

  // 是否审批单个
  const single = !Array.isArray(data)

  // 格式化提示信息
  const message = single ? `确定${type}${name}【${data.name}】吗？` : `确定批量${type}(${data.length})个${name}吗？`
  
  // 操作成功提示
  success = success || type
  success = single ? `${data.name}${success}成功` : `成功${success}${data.length}个${name}`
  
  // 返回ID集
  const value = single ? [data.id] : data.map(e => e.id)

  return { single, value, message, success }
}
