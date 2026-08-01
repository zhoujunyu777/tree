// pages/logs/logs.js
Page({
  data: {
    logs: []
  },

  onLoad() {
    this.setData({
      logs: (wx.getStorageSync('logs') || []).map(log => {
        const date = new Date(log)
        return {
          time: date.getFullYear() + '/' + (date.getMonth() + 1) + '/' + date.getDate() + ' ' +
                date.getHours() + ':' + date.getMinutes() + ':' + date.getSeconds()
        }
      })
    })
  }
})
