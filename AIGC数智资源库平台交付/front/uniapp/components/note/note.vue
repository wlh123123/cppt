<template>
  <view v-if="isEdit" class="note-editor">
    <!-- <view class="note-item "> -->
      <editor
        id="note-editor"
        class="note-item ql-container"
        placeholder="请输入笔记"
        @ready="onEditorReady"></editor>
    <!-- </view> -->
    <view class="note-item-footer">
      <button type="default" :disabled="saving" @click="() => emit('cancel')">取消</button>
      <button type="primary" :loading="saving" @click="() => save()">保存</button>
    </view>
  </view>
  <div v-else-if="note?.noteId" class="note-item">
    <rich :html="note.content" />
    <div class="note-item-footer">
      <text class="note-item-time">{{ note.updateTime }}</text>
      <ph-dots-three-circle-vertical @click="showAction(note)" />
    </div>
  </div>
</template>

<script setup>
  import useNotesApi from '@/core/notes'
  const emit = defineEmits(['edit', 'saved', 'cancel', 'removed', 'restored'])

  const props = defineProps({
    note: Object,
    isTrash: Boolean,
    isEdit: Boolean,
    extra: Object
  })
  const noteId = computed(() => props.note?.noteId || 0)
  
  const api = useNotesApi()
  const saving = ref(false)
  const save = () => {
    editor.value?.getContents({
      success: ({ html }) => {
        const content = html?.trim()
        
        // 提交数据的方法
        const submitFunc = (data) => {
          Object.assign(data, props.extra || {})
          // if (!noteId.value) {
          //   data.noteType = props.type || 1
          // }
          return noteId.value ? api.update(noteId.value, data) : api.create(data)
        }
        
        if (!content) {
          uni.showToast({ title: '笔记不能为空', icon: 'none' })
        } else {
          saving.value = true
          submitFunc({ content }).then(() => {
            emit('saved')
          }).finally(() => saving.value = false)
        }
      }
    })
  }
  
  // 删除或移入回收站
  const remove = (hard = null) => {
    // const content = hard ? `确定彻底删除这条笔记吗?` : '确定删除这条笔记吗'
    uni.showModal({
      title: '温馨提示',
      content: `确定把这条笔记${hard?'彻底删除':'移入回收站'}吗?`,
      success: (res) => {
        if (res.confirm) {
          api.remove(noteId.value, hard).then(() => {
            emit('removed')
          })
        }
      }
    })
  }
  // 恢复笔记
  const restore = () => {
    api.restore(noteId.value).then(() => {
      emit('restored')
    })
  }
  
  // // 取消编辑
  // const cancel = () => {
  //   isEdit.value = false
  //   emit('edit', false)
  // }
  
  // 显示操作菜单
  const showAction = (note) => {
    uni.showActionSheet({
      alertText: '笔记操作',
      itemList: props.isTrash ? 
                ['恢复到原处', '彻底删除'] :
                ['编辑笔记', '移入回收站'],
      success: (res) => {
        if (res.tapIndex == 0) {
          if (props.isTrash) {
            restore()
          } else {
            emit('edit')
          }
        } else if (res.tapIndex == 1) {
          if (props.isTrash) {
            remove(true)
          } else {
            remove()
          }
        }
      }
    })
  }
  
  // 编辑器
  const editor = ref()
  const onEditorReady = () => {
    // #ifdef APP-PLUS || MP-WEIXIN || H5
      uni.createSelectorQuery().select(`#note-editor`).context((res) => {
        editor.value = res.context
        editor.value.setContents({ html: props.note?.content ?? null })
      }).exec()
    // #endif
  }
</script>

<style lang="scss" scoped>
.note-editor {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
  // height: calc(100vh - 20rpx);
  padding-top: 20rpx;
  box-sizing: border-box;
  overflow: hidden;
  .note-item {
    flex: 1;
    // height: 100%;
  }
  // .ql-container {
  //   flex: 1;
  //   overflow: auto;
  //   box-sizing: border-box;
  // }
}
.note-item {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
  padding: 16rpx;
  border-radius: 24rpx;
  background: #FFFFFF99;
  
  // margin-bottom: 16rpx;
  +.note-item {
    margin-top: 16rpx;
  }
  
  
  // &.note-editor {
  //   // min-height: 100%;
  //   // height: 100vh;
  //   // flex: 1;
  //   // display: flex;
  //   // flex-direction: column;
  //   // overflow: hidden;
  //   box-sizing: border-box;
  //   padding-top: 16rpx;
  // }
  // .ql-container {
  //   flex: 1;
  //   overflow: auto;
  //   box-sizing: border-box;
  // }

  &-footer {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12rpx;
    button { flex: 1 }
  }
  &-time {
    font-size: $uni-font-size-sm;
    color: $uni-text-color-grey;
  }
  &-action {
    display: flex;
    align-items: center;
    gap: 12rpx;
  }
}
</style>