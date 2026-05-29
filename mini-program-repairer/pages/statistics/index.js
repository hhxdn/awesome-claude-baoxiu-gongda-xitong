const app = getApp()

Page({
  data: { stats: {} },

  onShow() { this.loadStats() },

  async loadStats() {
    const userInfo = wx.getStorageSync('userInfo')
    if (!userInfo) return
    try {
      const stats = await app.request({ url: '/repair/statistics/' + userInfo.id })
      this.setData({ stats })
    } catch (e) {}
  }
})
