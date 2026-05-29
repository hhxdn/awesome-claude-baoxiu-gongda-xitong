// utils/image.js
export function compressImage(filePath, quality = 0.8) {
  return new Promise((resolve, reject) => {
    wx.compressImage({
      src: filePath,
      quality: Math.floor(quality * 100),
   success: (res) => {
        resolve(res.tempFilePath)
      },
      fail: reject
    })
  })
}

export function uploadFile(filePath, fileName) {
  return new Promise((resolve, reject) => {
    wx.uploadFile({
      url: `${getApiUrl()}/upload`,
      filePath: filePath,
      name: 'file',
      formData: {
      fileName: fileName
      },
      header: {
        'Authorization': `Bearer ${wx.getStorageSync('token')}`
      },
      success: (res) => {
        if (res.statusCode === 200) {
          resolve(JSON.parse(res.data))
        } else {
          reject(new Error('Upload failed'))
        }
      },
      fail: reject
    })
  })
}

function getApiUrl() {
  return 'http://localhost:8080/api'
}
