const app = getApp()

Page({
  data: { list: [] },

  onShow() { this.loadNotifications() },

  async loadNotifications() {
    try {
      const userInfo = wx.getStorageSync('userInfo')
      if (!userInfo) return
      const data = await app.request({
        url: '/notifications',
        data: { userId: userInfo.id, pageNum: 1, pageSize: 50 }
      })
      this.setData({ list: data.records || [] })
    } catch (e) {}
  }
})
