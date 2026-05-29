const app = getApp()

Page({
  data: { orders: [] },

  onShow() { this.loadHistory() },

  async loadHistory() {
    const userInfo = wx.getStorageSync('userInfo')
    if (!userInfo) return
    try {
      const data = await app.request({
        url: '/repair/my-orders',
        data: { repairerId: userInfo.id, status: 'completed', pageNum: 1, pageSize: 50 }
      })
      this.setData({ orders: data.records || [] })
    } catch (e) {}
  },

  goDetail(e) {
    wx.navigateTo({ url: '/pages/order-detail/index?id=' + e.currentTarget.dataset.id })
  }
})
