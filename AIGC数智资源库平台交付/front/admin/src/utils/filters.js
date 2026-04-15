// 数据格式化方法

// 日期格式化
import dayjs from 'dayjs'
export const formatDate = (date, format = 'YYYY/MM/DD') => {
  if (!date) return '-'
  return dayjs(date).format(format)
}

// 文件大小
export const formatFileSize = (bytes, decimals = 2) => {
  if (isNaN(bytes) || !bytes) return '-'
  if (bytes === 0) return '0 Bytes'
  const k = 1024
  const dm = decimals < 0 ? 0 : decimals
  const sizes = ['Bytes', 'KB', 'MB', 'GB', 'TB', 'PB', 'EB', 'ZB', 'YB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(dm)) + ' ' + sizes[i]
}

// 文件类型
export const formatFileType = (ext, options) => {
  return options.hasOwnProperty(ext) ? options[ext] : '未知文件'
}
export const formatFileType2 = (fileNameOrExtension) => {
  if (!fileNameOrExtension) return '未知文件'
  
  // 获取文件扩展名
  let extension = ''
  if (fileNameOrExtension.includes('.')) {
    extension = fileNameOrExtension.toLowerCase().split('.').pop()
  } else {
    extension = fileNameOrExtension.toLowerCase()
  }
  
  // 文件类型映射
  const typeMap = {
    // 图片文件
    jpg: '图片',
    jpeg: '图片',
    png: '图片',
    gif: '图片',
    bmp: '图片',
    webp: '图片',
    svg: '图片',
    ico: '图标',
    
    // 文档文件
    pdf: 'PDF文档',
    doc: 'Word文档',
    docx: 'Word文档',
    xls: 'Excel文档',
    xlsx: 'Excel文档',
    ppt: 'PPT文档',
    pptx: 'PPT文档',
    txt: 'TEXT文件',
    md: 'Markdown文件',
    
    // 压缩文件
    zip: '压缩文件',
    rar: '压缩文件',
    '7z': '压缩文件',
    tar: '压缩文件',
    gz: '压缩文件',
    
    // 音频文件
    mp3: '音频',
    wav: '音频',
    ogg: '音频',
    flac: '音频',
    aac: '音频',
    
    // 视频文件
    mp4: '视频',
    avi: '视频',
    mov: '视频',
    wmv: '视频',
    flv: '视频',
    mkv: '视频',
    webm: '视频',
    
    // 代码文件
    js: 'JS文件',
    ts: 'TS文件',
    html: 'HTML文件',
    css: 'CSS文件',
    vue: 'Vue文件',
    json: 'JSON文件',
    xml: 'XML文件',
    
    // 可执行文件
    exe: '应用程序',
    dmg: '磁盘映像',
    apk: 'Android应用',
    ipa: 'iOS应用',
    msi: '安装程序'
  }
  
  return typeMap[extension] || `${extension.toUpperCase()}文件`
}
