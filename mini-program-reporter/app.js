App({
  globalData: {
    token: '',
    userInfo: null,
    apiUrl: 'http://localhost:8080/api'
  },

  onLaunch() {
    const token = wx.getStorageSync('token')
    if (token) {
      this.globalData.token = token
    }
  },

  request(options) {
    return new Promise((resolve, reject) => {
      wx.request({
        url: this.globalData.apiUrl + options.url,
        method: options.method || 'GET',
        data: options.data,
        header: {
          'Authorization': 'Bearer ' + this.globalData.token,
          'Content-Type': 'application/json'
        },
        success(res) {
          if (res.data.code === 200) {
            resolve(res.data.data)
          } else if (res.statusCode === 401) {
            wx.removeStorageSync('token')
            wx.redirectTo({ url: '/pages/index/index' })
            reject(res.data)
          } else {
            reject(res.data)
          }
        },
        fail: reject
      })
    })
  }
})
