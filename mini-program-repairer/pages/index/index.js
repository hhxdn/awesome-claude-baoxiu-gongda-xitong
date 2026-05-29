const app = getApp()

Page({
  data: {
    userInfo: {},
    orders: [],
    pendingCount: 0,
    inProgressCount: 0,
    completedCount: 0
  },

  onShow() {
    const userInfo = wx.getStorageSync('userInfo') || {}
    this.setData({ userInfo })
    this.loadOrders()
  },

  async loadOrders() {
    const userInfo = wx.getStorageSync('userInfo')
    if (!userInfo) return

    try {
      const data = await app.request({
        url: '/repair/my-orders',
        data: { repairerId: userInfo.id, pageNum: 1, pageSize: 20 }
      })
      const all = data.records || []
      this.setData({
        orders: all.filter(o => o.status !== 'completed' && o.status !== 'cancelled'),
        pendingCount: all.filter(o => o.status === 'dispatched').length,
        inProgressCount: all.filter(o => o.status === 'accepted' || o.status === 'in_progress').length,
        completedCount: all.filter(o => o.status === 'completed').length
      })
    } catch (e) {}
  },

  statusLabel(s) {
    const map = { dispatched: '待接单', accepted: '已接单', in_progress: '维修中', pending_acceptance: '待验收', completed: '已完成' }
    return map[s] || s
  },

  goDetail(e) {
    wx.navigateTo({ url: '/pages/order-detail/index?id=' + e.currentTarget.dataset.id })
  },

  async handleAccept(e) {
    const id = e.currentTarget.dataset.id
    const userInfo = wx.getStorageSync('userInfo')
    try {
      await app.request({
        url: '/repair/' + id + '/accept',
        method: 'POST',
        data: { repairerId: userInfo.id }
      })
      wx.showToast({ title: '已接单', icon: 'success' })
      this.loadOrders()
    } catch (e) {
      wx.showToast({ title: e.message || '操作失败', icon: 'none' })
    }
  },

  async handleReject(e) {
    const id = e.currentTarget.dataset.id
    const userInfo = wx.getStorageSync('userInfo')
    wx.showModal({
      title: '拒单',
      content: '确定要拒绝此工单吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            await app.request({
              url: '/repair/' + id + '/reject',
              method: 'POST',
              data: { repairerId: userInfo.id, reason: '维修人员拒单' }
            })
            wx.showToast({ title: '已拒单', icon: 'success' })
            this.loadOrders()
          } catch (e) {
            wx.showToast({ title: e.message || '操作失败', icon: 'none' })
          }
        }
      }
    })
  }
})
