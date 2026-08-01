// pages/index/index.js
const api = require('../../utils/api')
const config = require('../../utils/config')

Page({
  data: {
    stats: { totalCases: 0, totalSpecies: 0, totalRegions: 0 },
    latestCases: [],
    categories: config.treeCategories,
    keyword: '',
    loading: true
  },

  onLoad() {
    this.loadData()
  },

  onShow() {
    // 每次显示时刷新
    if (!this.data.loading) {
      this.loadData()
    }
  },

  onPullDownRefresh() {
    this.loadData().then(() => wx.stopPullDownRefresh())
  },

  async loadData() {
    this.setData({ loading: true })
    try {
      const stats = await api.getCaseStats()
      this.setData({
        stats: {
          totalCases: stats.totalCases || 0,
          totalSpecies: stats.totalSpecies || 0,
          totalRegions: stats.totalRegions || 0
        }
      })
    } catch (e) {
      // 后端未就绪时静默使用默认值
    }

    try {
      const res = await api.getCaseList({ page: 1, size: 6 })
      this.setData({ latestCases: (res && res.records) ? res.records : [] })
    } catch (e) {
      // 后端未就绪时显示空列表
    }

    this.setData({ loading: false })
  },

  onSearch() {
    const keyword = this.data.keyword.trim()
    if (!keyword) return
    wx.navigateTo({
      url: '/pages/case-list/case-list?keyword=' + encodeURIComponent(keyword)
    })
  },

  onKeywordInput(e) {
    this.setData({ keyword: e.detail.value })
  },

  onSearchConfirm() {
    this.onSearch()
  },

  onTapCase(e) {
    const caseId = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/case-detail/case-detail?id=' + caseId })
  },

  onTapCategory(e) {
    const category = e.currentTarget.dataset.category
    wx.navigateTo({
      url: '/pages/case-list/case-list?treeCategory=' + encodeURIComponent(category)
    })
  },

  onTapAllCases() {
    wx.switchTab({ url: '/pages/case-list/case-list' })
  },

  // 跳转到管理端
  onGoAdmin() {
    const token = wx.getStorageSync('admin_token')
    if (token) {
      wx.navigateTo({ url: '/pages/admin-case-list/admin-case-list' })
    } else {
      wx.navigateTo({ url: '/pages/admin-login/admin-login' })
    }
  }
})
