// pages/index/index.js
const api = require('../../utils/api')
const config = require('../../utils/config')

Page({
  data: {
    warnStats: { totalTrees: 0, speciesCount: 0, firstLevelTrees: 0, todayWarnings: 0 },
    broadcasts: [],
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
      const res = await api.getCaseList({ page: 1, size: 6 })
      this.setData({ latestCases: (res && res.records) ? res.records : [] })
    } catch (e) {
      // 后端未就绪时显示空列表
    }

    // 预警系统概览（新后端）
    try {
      const overview = await api.warningApi.getHomeOverview()
      this.setData({
        warnStats: {
          totalTrees: overview.totalTrees || 0,
          speciesCount: overview.speciesCount || 0,
          firstLevelTrees: overview.firstLevelTrees || 0,
          todayWarnings: overview.todayWarningCount || 0
        }
      })
    } catch (e) {
      // 预警服务未就绪时静默
    }

    try {
      const broadcasts = await api.warningApi.getWarningBroadcast()
      this.setData({
        broadcasts: (broadcasts || []).slice(0, 6).map((b, i) => {
          const levelInfo = config.warningLevels.find(l => l.value === b.warningLevel)
          return { ...b, key: i, levelLabel: levelInfo ? levelInfo.label : (b.warningLevel || '') }
        })
      })
    } catch (e) {
      // 预警播报加载失败不阻塞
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

  onTapTrees() {
    wx.switchTab({ url: '/pages/trees/trees' })
  },

  onTapWarnings() {
    wx.switchTab({ url: '/pages/warnings/warnings' })
  },

  onTapRiskSim() {
    wx.navigateTo({ url: '/pages/risk-sim/risk-sim' })
  }
})
