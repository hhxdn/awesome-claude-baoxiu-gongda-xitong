const app = getApp()

Page({
  data: {
    prefs: {
      newWorkOrderNotify: true,
      statusChangeNotify: true,
      quietHoursEnabled: false,
      quietHoursStart: '22:00',
      quietHoursEnd: '08:00'
    }
  },

  onShow() {
    this.loadPreferences()
  },

  async loadPreferences() {
    const userInfo = wx.getStorageSync('userInfo')
    if (!userInfo) return
    try {
      const prefs = await app.request({ url: '/notifications/preferences', data: { userId: userInfo.id } })
      this.setData({ prefs: { ...this.data.prefs, ...prefs } })
    } catch (e) {}
  },

  toggleSwitch(e) {
    const key = e.currentTarget.dataset.key
    const prefs = { ...this.data.prefs, [key]: e.detail.value }
    this.setData({ prefs })
  },

  handleLogout() {
    wx.removeStorageSync('token')
    wx.removeStorageSync('userInfo')
    wx.switchTab({ url: '/pages/index/index' })
  }
})
