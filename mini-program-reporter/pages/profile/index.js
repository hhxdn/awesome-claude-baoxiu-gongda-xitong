const app = getApp()

Page({
  data: {
    userInfo: {},
    stats: {}
  },

  onShow() {
    const userInfo = wx.getStorageSync('userInfo') || {}
    this.setData({ userInfo })
  },

  goMyOrders() { wx.switchTab({ url: '/pages/my-orders/index' }) },
  goNotifications() { wx.navigateTo({ url: '/pages/notifications/index' }) },
  goSettings() { wx.navigateTo({ url: '/pages/settings/index' }) }
})
