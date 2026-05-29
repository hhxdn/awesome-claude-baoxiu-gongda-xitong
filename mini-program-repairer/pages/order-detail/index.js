const app = getApp()

Page({
  data: {
    detail: {},
    history: []
  },

  onLoad(options) {
    this.workOrderId = options.id
    this.loadDetail()
  },

  async loadDetail() {
    try {
      const [detail, history] = await Promise.all([
        app.request({ url: '/work-orders/' + this.workOrderId }),
        app.request({ url: '/work-orders/' + this.workOrderId + '/history' })
      ])
      this.setData({ detail, history: history || [] })
    } catch (e) {}
  },

  statusLabel(s) {
    const map = {
      dispatched: '待接单', accepted: '已接单', in_progress: '维修中',
      pending_acceptance: '待验收', completed: '已完成'
    }
    return map[s] || s
  },

  async startRepair() {
    const userInfo = wx.getStorageSync('userInfo')
    try {
      await app.request({
        url: '/repair/' + this.workOrderId + '/start',
        method: 'POST',
        data: { repairerId: userInfo.id }
      })
      wx.showToast({ title: '维修已开始', icon: 'success' })
      this.loadDetail()
    } catch (e) {
      wx.showToast({ title: e.message || '操作失败', icon: 'none' })
    }
  },

  goRepair() {
    wx.navigateTo({ url: '/pages/repair/index?id=' + this.workOrderId })
  },

  async completeRepair() {
    wx.showModal({
      title: '确认完成',
      content: '确定此工单已维修完成吗？',
      success: async (res) => {
        if (res.confirm) {
          const userInfo = wx.getStorageSync('userInfo')
          try {
            await app.request({
              url: '/repair/' + this.workOrderId + '/complete',
              method: 'POST',
              data: { repairerId: userInfo.id, note: '维修完成' }
            })
            wx.showToast({ title: '已提交完工', icon: 'success' })
            this.loadDetail()
          } catch (e) {
            wx.showToast({ title: e.message || '操作失败', icon: 'none' })
          }
        }
      }
    })
  },

  requestSupport() {
    wx.showModal({
      title: '请求支援',
      editable: true,
      placeholderText: '请输入支援原因',
      success: async (res) => {
        if (res.confirm && res.content) {
          const userInfo = wx.getStorageSync('userInfo')
          try {
            await app.request({
              url: '/repair/' + this.workOrderId + '/support',
              method: 'POST',
              data: { repairerId: userInfo.id, reason: res.content }
            })
            wx.showToast({ title: '已发送支援请求', icon: 'success' })
          } catch (e) {}
        }
      }
    })
  }
})
