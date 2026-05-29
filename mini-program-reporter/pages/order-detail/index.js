const app = getApp()

Page({
  data: {
    detail: {},
    history: []
  },

  onLoad(options) {
    this.loadDetail(options.id)
  },

  async loadDetail(id) {
    try {
      const [detail, history] = await Promise.all([
        app.request({ url: '/work-orders/' + id }),
        app.request({ url: '/work-orders/' + id + '/history' })
      ])
      // Check if already evaluated
      try {
        const evals = await app.request({ url: '/acceptance/evaluations', data: { workOrderId: id } })
        detail.hasEvaluation = evals?.records?.length > 0
      } catch (e) {}
      this.setData({ detail, history: history || [] })
    } catch (e) {
      wx.showToast({ title: '加载失败', icon: 'none' })
    }
  },

  statusLabel(s) {
    const map = {
      pending_dispatch: '待派单', dispatched: '已派单', accepted: '已接单',
      in_progress: '维修中', pending_acceptance: '待验收',
      completed: '已完成', closed: '已关闭', cancelled: '已取消'
    }
    return map[s] || s
  },

  previewImage(e) {
    wx.previewImage({ current: e.currentTarget.dataset.url, urls: this.data.detail.attachmentUrls })
  },

  goAccept() {
    wx.navigateTo({ url: '/pages/acceptance/index?id=' + this.data.detail.id })
  },

  goEvaluate() {
    wx.navigateTo({ url: '/pages/evaluation/index?id=' + this.data.detail.id })
  }
})
