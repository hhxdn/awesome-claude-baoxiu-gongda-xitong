const app = getApp()

Page({
  data: {
    areas: [],
    categories: [],
    areaColumns: [[], []],
    categoryColumns: [[], []],
    areaIndex: [0, 0],
    categoryIndex: [0, 0],
    selectedAreaText: '',
    selectedCategoryText: '',
    description: '',
    priority: 1,
    images: [],
    submitting: false,
    priorities: [
      { value: 1, label: '普通' },
      { value: 2, label: '一般' },
      { value: 3, label: '紧急' }
    ]
  },

  onShow() {
    this.loadAreas()
    this.loadCategories()
  },

  async loadAreas() {
    try {
      const areas = await app.request({ url: '/areas' })
      this.setData({ areas })
      this.updateAreaColumns()
    } catch (e) {}
  },

  async loadCategories() {
    try {
      const categories = await app.request({ url: '/fault-categories' })
      this.setData({ categories })
      this.updateCategoryColumns()
    } catch (e) {}
  },

  updateAreaColumns() {
    const cols = [[], []]
    const areas = this.data.areas
    cols[0] = areas.filter(a => !a.parentId || a.parentId === 0).map(a => a.name)
    const selected = areas.filter(a => !a.parentId || a.parentId === 0)[0]
    if (selected) {
      cols[1] = areas.filter(a => a.parentId === selected.id).map(a => a.name)
    }
    this.setData({ areaColumns: cols })
  },

  updateCategoryColumns() {
    const cols = [[], []]
    const cats = this.data.categories
    cols[0] = cats.filter(c => !c.parentId || c.parentId === 0).map(c => c.name)
    const selected = cats.filter(c => !c.parentId || c.parentId === 0)[0]
    if (selected) {
      cols[1] = cats.filter(c => c.parentId === selected.id).map(c => c.name)
    }
    this.setData({ categoryColumns: cols })
  },

  onAreaChange(e) {
    const idx = e.detail.value
    const areas = this.data.areas
    const parentName = this.data.areaColumns[0][idx[0]]
    const parent = areas.find(a => a.name === parentName)
    const childName = this.data.areaColumns[1][idx[1]]
    const child = areas.find(a => a.name === childName && a.parentId === parent?.id)
    this.setData({
      areaIndex: idx,
      selectedAreaId: child?.id || parent?.id,
      selectedAreaText: (parentName || '') + ' ' + (childName || '')
    })
  },

  onAreaColumnChange(e) {
    if (e.detail.column === 0) {
      const areas = this.data.areas
      const cols = this.data.areaColumns
      const parentName = cols[0][e.detail.value]
      const parent = areas.find(a => a.name === parentName)
      cols[1] = parent ? areas.filter(a => a.parentId === parent.id).map(a => a.name) : []
      this.setData({ areaColumns: cols, areaIndex: [e.detail.value, 0] })
    }
  },

  onCategoryChange(e) {
    const idx = e.detail.value
    const cats = this.data.categories
    const parentName = this.data.categoryColumns[0][idx[0]]
    const parent = cats.find(c => c.name === parentName)
    const childName = this.data.categoryColumns[1][idx[1]]
    const child = cats.find(c => c.name === childName && c.parentId === parent?.id)
    this.setData({
      categoryIndex: idx,
      selectedCategoryId: child?.id || parent?.id,
      selectedCategoryText: (parentName || '') + ' ' + (childName || '')
    })
  },

  onCategoryColumnChange(e) {
    if (e.detail.column === 0) {
      const cats = this.data.categories
      const cols = this.data.categoryColumns
      const parentName = cols[0][e.detail.value]
      const parent = cats.find(c => c.name === parentName)
      cols[1] = parent ? cats.filter(c => c.parentId === parent.id).map(c => c.name) : []
      this.setData({ categoryColumns: cols, categoryIndex: [e.detail.value, 0] })
    }
  },

  onDescInput(e) {
    this.setData({ description: e.detail.value })
  },

  onPriorityChange(e) {
    this.setData({ priority: parseInt(e.detail.value) })
  },

  chooseImage() {
    wx.chooseImage({
      count: 9 - this.data.images.length,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: (res) => {
        this.setData({ images: [...this.data.images, ...res.tempFilePaths] })
      }
    })
  },

  removeImage(e) {
    const idx = e.currentTarget.dataset.index
    const images = this.data.images.filter((_, i) => i !== idx)
    this.setData({ images })
  },

  async submitReport() {
    if (!this.data.selectedAreaId) { wx.showToast({ title: '请选择区域', icon: 'none' }); return }
    if (!this.data.selectedCategoryId) { wx.showToast({ title: '请选择故障分类', icon: 'none' }); return }
    if (!this.data.description.trim()) { wx.showToast({ title: '请填写问题描述', icon: 'none' }); return }

    const userInfo = wx.getStorageSync('userInfo')
    if (!userInfo) { wx.showToast({ title: '请先登录', icon: 'none' }); return }

    this.setData({ submitting: true })
    try {
      // Upload images
      const attachmentUrls = []
      for (const img of this.data.images) {
        try {
          const res = await new Promise((resolve, reject) => {
            wx.uploadFile({
              url: app.globalData.apiUrl + '/upload',
              filePath: img,
              name: 'file',
              header: { 'Authorization': 'Bearer ' + app.globalData.token },
              success: resolve,
              fail: reject
            })
          })
          const data = JSON.parse(res.data)
          if (data.data?.url) attachmentUrls.push(data.data.url)
        } catch (e) {}
      }

      await app.request({
        url: '/work-orders',
        method: 'POST',
        data: {
          reporterId: userInfo.id,
          areaId: this.data.selectedAreaId,
          faultCategoryId: this.data.selectedCategoryId,
          description: this.data.description,
          priority: this.data.priority,
          attachmentUrls
        }
      })

      wx.showToast({ title: '报修提交成功', icon: 'success' })
      setTimeout(() => {
        this.setData({
          description: '', images: [], priority: 1,
          selectedAreaText: '', selectedCategoryText: ''
        })
        wx.switchTab({ url: '/pages/my-orders/index' })
      }, 1500)
    } catch (e) {
      wx.showToast({ title: '提交失败', icon: 'none' })
    } finally {
      this.setData({ submitting: false })
    }
  }
})
