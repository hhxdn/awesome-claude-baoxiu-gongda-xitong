const app = getApp()

Page({
  data: {
    orders: [],
    activeTab: '',
    refreshing: false
  },

  onShow() {
    this.loadOrders()
  },

  async loadOrders() {
    try {
      const userInfo = wx.getStorageSync('userInfo')
      if (!userInfo) return
      const params = { reporterId: userInfo.id, pageNum: 1, pageSize: 50 }
      if (this.data.activeTab) params.status = this.data.activeTab
      const data = await app.request({ url: '/work-orders', data: params })
      this.setData({ orders: data.records || [], refreshing: false })
    } catch (e) {
      this.setData({ refreshing: false })
    }
  },

  switchTab(e) {
    this.setData({ activeTab: e.currentTarget.dataset.tab })
    this.loadOrders()
  },

  onRefresh() {
    this.setData({ refreshing: true })
    this.loadOrders()
  },

  statusLabel(s) {
    const map = {
      pending_dispatch: '待派单', dispatched: '已派单', accepted: '已接单',
      in_progress: '维修中', pending_acceptance: '待验收',
      completed: '已完成', closed: '已关闭', cancelled: '已取消'
    }
    return map[s] || s
  },

  goDetail(e) {
    wx.navigateTo({ url: '/pages/order-detail/index?id=' + e.currentTarget.dataset.id })
  }
})
