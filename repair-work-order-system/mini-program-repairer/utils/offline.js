// utils/offline.js
const DB_NAME = 'repair_work_order_db'
const STORE_NAME = 'offline_queue'

export class OfflineQueue {
  constructor() {
    this.queue = []
    this.loadQueue()
  }

  add(operation) {
    this.queue.push({
      id: Date.now(),
      operation,
      timestamp: new Date().toISOString(),
      synced: false
    })
    this.saveQueue()
  }

  getUnsynced() {
    return this.queue.filter(item => !item.synced)
  }

  markSynced(id) {
    const item = this.queue.find(q => q.id === id)
    if (item) {
      item.synced = true
      this.saveQueue()
    }
  }

  saveQueue() {
    wx.setStorageSync(STORE_NAME, JSON.stringify(this.queue))
  }

  loadQueue() {
    const data = wx.getStorageSync(STORE_NAME)
    if (data) {
      this.queue = JSON.parse(data)
    }
  }

  clear() {
    this.queue = []
    wx.removeStorageSync(STORE_NAME)
  }
}

export function isNetworkAvailable() {
  return new Promise((resolve) => {
    wx.getNetworkType({
      success: (res) => {
        resolve(res.networkType !== 'none')
      },
      fail: () => resolve(false)
    })
  })
}

export function onNetworkStatusChange(callback) {
  wx.onNetworkStatusChange((res) => {
    callback(res.isConnected)
  })
}
