const app = getApp()

Page({
  data: {
    workOrderNo: '',
    description: '',
    result: 'accept',
    reason: '',
    note: ''
  },

  onLoad(options) {
    this.workOrderId = options.id
    this.loadWorkOrder()
  },

  async loadWorkOrder() {
    try {
      const detail = await app.request({ url: '/work-orders/' + this.workOrderId })
      this.setData({ workOrderNo: detail.workOrderNo, description: detail.description })
    } catch (e) {}
  },

  onResultChange(e) { this.setData({ result: e.detail.value }) },
  onReasonInput(e) { this.setData({ reason: e.detail.value }) },
  onNoteInput(e) { this.setData({ note: e.detail.value }) },

  async handleSubmit() {
    const userInfo = wx.getStorageSync('userInfo')
    if (!userInfo) { wx.showToast({ title: '请先登录', icon: 'none' }); return }

    if (this.data.result === 'reject' && !this.data.reason.trim()) {
      wx.showToast({ title: '请填写不通过原因', icon: 'none' }); return
    }

    try {
      if (this.data.result === 'accept') {
        await app.request({
          url: '/acceptance/' + this.workOrderId + '/accept',
          method: 'POST',
          data: { userId: userInfo.id, note: this.data.note }
        })
      } else {
        await app.request({
          url: '/acceptance/' + this.workOrderId + '/reject',
          method: 'POST',
          data: { userId: userInfo.id, reason: this.data.reason }
        })
      }
      wx.showToast({ title: '验收提交成功', icon: 'success' })
      setTimeout(() => { wx.navigateBack() }, 1500)
    } catch (e) {
      wx.showToast({ title: '提交失败', icon: 'none' })
    }
  }
})
