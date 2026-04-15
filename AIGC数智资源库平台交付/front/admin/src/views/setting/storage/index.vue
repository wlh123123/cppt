<script setup>
import { getConfig, setConfig } from '@/api/config'

// 支持的存储类型
const storageTypes = [{label: '华为OBS', value: 'obs'}, {label: 'MinIO', value: 'minio'}]

// 配置数据
const data = ref()
const type = ref()

// 表单验证规则
const rules = computed(() => {
  return {
    endpoint: [{ required: true, message: 'Endpoint不能为空' }],
    bucketName: [{ required: true, message: 'bucketName不能为空' }],
    // OBS
    accessKeyId: [{ required: true, message: 'AccessKey不能为空' }],
    secretAccessKey: [{ required: true, message: 'SecretKey不能为空' }],
    // MINIO
    accessKey: [{ required: true, message: 'AccessKey不能为空' }],
    secretKey: [{ required: true, message: 'SecretKey不能为空' }],
  }
})

// 读取当前配置
const storageKey = 'storage'
const storageValue = ref()
getConfig(storageKey).then(e => {
  type.value = e?.type ?? 'obs'
  storageValue.value = e
})

// 切换类型
watch([type, storageValue], () => {
  data.value = { ...storageValue.value[type.value] }
})

// 保存配置
const form = useTemplateRef('form')
const saving = ref(false)
const save = async () => {
  if (true !== await form.value.validate()) return;

  const formData = Object.assign({}, storageValue.value, {
    type: toValue(type),
    [type.value]: toValue(data)
  })

  saving.value = true
  setConfig(storageKey, formData)
    .then(() => {
      MessagePlugin.success('保存成功')
    })
    .finally(() => {
      saving.value = false
    })
}
</script>

<template>
  <s-page title="存储配置" borderless>
    <t-alert theme="error" close-btn="知道了" style="">
      <span>建议在技术人员的配合下更改，否则可能导致素材无法访问</span>
    </t-alert>
    
    <t-form v-if="data" ref="form" :data="data" :rules="rules" required-mark-position="right">
      <t-form-item label="存储类型" name="correct" help="不允许更改，更改会导致旧的素材无法访问" required-mark>
        <t-radio-group v-model="type" :options="storageTypes" disabled />
      </t-form-item>
      <t-form-item label="Endpoint" name="endpoint">
        <t-input v-model="data.endpoint" />
      </t-form-item>
      <t-form-item label="Bucket" name="bucketName">
        <t-input v-model="data.bucketName" />
      </t-form-item>
      <template v-if="type == 'obs'">
        <t-form-item label="AccessKeyId" name="accessKeyId">
          <t-input v-model="data.accessKeyId" />
        </t-form-item>
        <t-form-item label="SecretAccessKey" name="secretAccessKey">
          <t-input v-model="data.secretAccessKey" />
        </t-form-item>
      </template>
      <template v-else>
        <t-form-item label="AccessKey" name="accessKey">
          <t-input v-model="data.accessKey" />
        </t-form-item>
        <t-form-item label="SecretKey" name="secretKey">
          <t-input v-model="data.secretKey" />
        </t-form-item>
      </template>
    </t-form>

    <template #bottom>
      <div class="page-bottom">
        <t-button theme="primary" :loading="saving" @click="save()">保存配置</t-button>
      </div>
    </template>
  </s-page>
</template>

<style scoped>
.page-bottom {
  display: flex;
  justify-content: center;
  padding: 20px;
  gap: 12px;
  box-shadow: 0px -1px 2px 0px #17171708;
  box-shadow: 0px -1px 3px 0px #1717170D;
}
</style>
