const app = getApp()

Page({
  data: {
    workOrderNo: '',
    rating: 0,
    timelinessRating: 0,
    qualityRating: 0,
    attitudeRating: 0,
    comment: '',
    anonymous: false
  },

  onLoad(options) {
    this.workOrderId = options.id
    this.loadWorkOrder()
  },

  async loadWorkOrder() {
    try {
      const detail = await app.request({ url: '/work-orders/' + this.workOrderId })
      this.setData({ workOrderNo: detail.workOrderNo })
    } catch (e) {}
  },

  setRating(e) { this.setData({ rating: parseInt(e.currentTarget.dataset.rating) }) },
  setTimeliness(e) { this.setData({ timelinessRating: parseInt(e.currentTarget.dataset.rating) }) },
  setQuality(e) { this.setData({ qualityRating: parseInt(e.currentTarget.dataset.rating) }) },
  setAttitude(e) { this.setData({ attitudeRating: parseInt(e.currentTarget.dataset.rating) }) },
  onCommentInput(e) { this.setData({ comment: e.detail.value }) },
  toggleAnonymous() { this.setData({ anonymous: !this.data.anonymous }) },

  async handleSubmit() {
    if (!this.data.rating) { wx.showToast({ title: '请评分', icon: 'none' }); return }

    const userInfo = wx.getStorageSync('userInfo')
    if (!userInfo) { wx.showToast({ title: '请先登录', icon: 'none' }); return }

    try {
      await app.request({
        url: '/acceptance/evaluation',
        method: 'POST',
        data: {
          workOrderId: this.workOrderId,
          userId: userInfo.id,
          rating: this.data.rating,
          timelinessRating: this.data.timelinessRating,
          qualityRating: this.data.qualityRating,
          attitudeRating: this.data.attitudeRating,
          comment: this.data.comment,
          anonymous: this.data.anonymous
        }
      })
      wx.showToast({ title: '评价提交成功', icon: 'success' })
      setTimeout(() => { wx.navigateBack() }, 1500)
    } catch (e) {
      wx.showToast({ title: '提交失败', icon: 'none' })
    }
  }
})
