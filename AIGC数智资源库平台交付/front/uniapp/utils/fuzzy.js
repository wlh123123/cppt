import CryptoJS from 'crypto-js'

const key = CryptoJS.enc.Utf8.parse('aigc')
const iv = CryptoJS.enc.Utf8.parse('aigc-student')

// 加密
const encrypt = (value) => {
  value = JSON.stringify(value)
  value = btoa(encodeURIComponent(value))

  const encrypted = CryptoJS.AES.encrypt(value, key, {
    iv: iv,
    mode: CryptoJS.mode.CBC,
    padding: CryptoJS.pad.Pkcs7
  })
  return encodeURIComponent(encrypted.toString())
}

// 解密
const decrypt = (value) => {
  value = decodeURIComponent(value)
  try {
    const decrypted = CryptoJS.AES.decrypt(value, key, {
      iv: iv,
      mode: CryptoJS.mode.CBC,
      padding: CryptoJS.pad.Pkcs7
    })

    value = decrypted.toString(CryptoJS.enc.Utf8)
    return JSON.parse(decodeURIComponent(atob(value)))
  } catch(error) {
    return null
  }
}

export default { encrypt, decrypt }
