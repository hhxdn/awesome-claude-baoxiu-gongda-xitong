const app = getApp()

Page({
  data: {
    detail: {},
    note: '',
    images: []
  },

  onLoad(options) {
    this.workOrderId = options.id
    this.loadDetail()
  },

  async loadDetail() {
    try {
      const detail = await app.request({ url: '/work-orders/' + this.workOrderId })
      this.setData({ detail })
    } catch (e) {}
  },

  onNoteInput(e) { this.setData({ note: e.detail.value }) },

  chooseImage() {
    wx.chooseImage({
      count: 3 - this.data.images.length,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: (res) => {
        this.setData({ images: [...this.data.images, ...res.tempFilePaths] })
      }
    })
  },

  removeImage(e) {
    const idx = e.currentTarget.dataset.index
    this.setData({ images: this.data.images.filter((_, i) => i !== idx) })
  },

  async submitProgress() {
    if (!this.data.note.trim()) {
      wx.showToast({ title: '请填写进度说明', icon: 'none' }); return
    }
    const userInfo = wx.getStorageSync('userInfo')
    try {
      // Upload photos
      let photoUrl = null
      if (this.data.images.length > 0) {
        const res = await new Promise((resolve, reject) => {
          wx.uploadFile({
            url: app.globalData.apiUrl + '/upload',
            filePath: this.data.images[0],
            name: 'file',
            header: { 'Authorization': 'Bearer ' + app.globalData.token },
            success: resolve, fail: reject
          })
        })
        const data = JSON.parse(res.data)
        photoUrl = data.data?.url
      }

      await app.request({
        url: '/repair/' + this.workOrderId + '/progress',
        method: 'POST',
        data: { repairerId: userInfo.id, note: this.data.note, photoUrl }
      })
      wx.showToast({ title: '提交成功', icon: 'success' })
      setTimeout(() => { wx.navigateBack() }, 1500)
    } catch (e) {
      wx.showToast({ title: '提交失败', icon: 'none' })
    }
  }
})
