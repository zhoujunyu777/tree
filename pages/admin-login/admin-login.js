// pages/admin-login/admin-login.js
const api = require('../../utils/api')

Page({
  data: {
    username: '',
    password: '',
    loading: false
  },

  onUsernameInput(e) {
    this.setData({ username: e.detail.value })
  },

  onPasswordInput(e) {
    this.setData({ password: e.detail.value })
  },

  async onLogin() {
    const { username, password } = this.data
    if (!username.trim()) {
      wx.showToast({ title: '请输入用户名', icon: 'none' })
      return
    }
    if (!password.trim()) {
      wx.showToast({ title: '请输入密码', icon: 'none' })
      return
    }

    this.setData({ loading: true })
    try {
      const res = await api.adminLogin(username.trim(), password.trim())
      // 保存 token
      const token = res.token || res.accessToken
      if (token) {
        wx.setStorageSync('admin_token', token)
        wx.setStorageSync('admin_info', res.user || res)
        wx.showToast({ title: '登录成功', icon: 'success' })
        setTimeout(() => {
          wx.redirectTo({ url: '/pages/admin-case-list/admin-case-list' })
        }, 800)
      } else {
        wx.showToast({ title: '登录失败: 未获取到凭证', icon: 'none' })
      }
    } catch (e) {
      // 错误已在 api 层处理
    }
    this.setData({ loading: false })
  },

  // 退出登录（从其他页面跳转过来时）
  onLogout() {
    wx.removeStorageSync('admin_token')
    wx.removeStorageSync('admin_info')
    wx.showToast({ title: '已退出', icon: 'none' })
  }
})
