// app.js
App({
  onLaunch() {
    // 检查登录状态
    const token = wx.getStorageSync('admin_token')
    if (token) {
      this.globalData.isAdmin = true
      this.globalData.token = token
    }
  },

  globalData: {
    isAdmin: false,
    token: '',
    adminInfo: null,
    // 后端 API 地址 - 部署后修改 utils/config.js
    apiBaseUrl: 'https://your-server.com/api'
  }
})
