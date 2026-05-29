const app = getApp()

Page({
  data: {
    userInfo: {},
    available: true
  },

  onShow() {
    const userInfo = wx.getStorageSync('userInfo') || {}
    this.setData({ userInfo, available: userInfo.status !== 0 })
  },

  async toggleAvailability(e) {
    const available = e.detail.value
    const userInfo = wx.getStorageSync('userInfo')
    try {
      await app.request({
        url: '/repair/availability',
        method: 'POST',
        data: { repairerId: userInfo.id, available }
      })
      this.setData({ available })
      wx.showToast({ title: available ? '已开启接单' : '已关闭接单', icon: 'success' })
    } catch (e) {
      wx.showToast({ title: '操作失败', icon: 'none' })
    }
  },

  handleLogout() {
    wx.removeStorageSync('token')
    wx.removeStorageSync('userInfo')
    wx.switchTab({ url: '/pages/index/index' })
  }
})
