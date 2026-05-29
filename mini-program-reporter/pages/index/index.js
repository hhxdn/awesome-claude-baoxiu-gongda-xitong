const app = getApp()

Page({
  data: {
    recentOrders: []
  },

  onShow() {
    this.loadRecentOrders()
  },

  async loadRecentOrders() {
    try {
      const userInfo = wx.getStorageSync('userInfo')
      if (!userInfo) return
      const data = await app.request({
        url: '/work-orders',
        data: { reporterId: userInfo.id, pageNum: 1, pageSize: 5 }
      })
      this.setData({ recentOrders: data.records || [] })
    } catch (e) {
      console.error('加载工单失败', e)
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

  goReport() {
    wx.switchTab({ url: '/pages/report/index' })
  },

  goMyOrders() {
    wx.switchTab({ url: '/pages/my-orders/index' })
  },

  goDetail(e) {
    wx.navigateTo({ url: '/pages/order-detail/index?id=' + e.currentTarget.dataset.id })
  }
})
