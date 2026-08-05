// pages/warnings/warnings.js - 预警中心（预警记录 + 统计）
const api = require('../../utils/api')
const config = require('../../utils/config')

Page({
  data: {
    stats: {
      totalWarnings: 0,
      todayWarnings: 0,
      redWarnings: 0,
      orangeWarnings: 0,
      unsentWarnings: 0
    },
    list: [],
    page: 1,
    total: 0,
    hasMore: false,
    loading: true,
    level: '',
    levels: [
      { value: '', label: '全部' },
      { value: 'RED', label: '红色', color: '#d64541' },
      { value: 'ORANGE', label: '橙色', color: '#e07b39' },
      { value: 'YELLOW', label: '黄色', color: '#d9a13b' },
      { value: 'BLUE', label: '蓝色', color: '#3b82c4' }
    ],
    keyword: ''
  },

  onLoad() {
    this.loadStats()
    this.loadList(true)
  },

  onPullDownRefresh() {
    Promise.all([this.loadStats(), this.loadList(true)]).then(() => wx.stopPullDownRefresh())
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadMore()
    }
  },

  async loadStats() {
    try {
      const stats = await api.warningApi.getWarningStatistics()
      this.setData({
        stats: {
          totalWarnings: stats.totalWarnings || 0,
          todayWarnings: stats.todayWarnings || 0,
          redWarnings: stats.redWarnings || 0,
          orangeWarnings: stats.orangeWarnings || 0,
          unsentWarnings: stats.unsentWarnings || 0
        }
      })
    } catch (e) {
      // 忽略
    }
  },

  async loadList(reset) {
    if (this.data.loading && !reset) return
    const page = reset ? 1 : this.data.page + 1
    this.setData({ loading: true, page })

    try {
      const res = await api.warningApi.getWarningPage({
        pageNum: page,
        pageSize: 20,
        warningLevel: this.data.level,
        treeCode: this.data.keyword
      })
      const records = (res.records || []).map(w => ({
        ...w,
        disasterName: config.disasterNames[w.disasterType] || w.disasterType || '未知',
        levelInfo: config.warningLevels.find(l => l.value === w.warningLevel) ||
          { label: w.warningLevel || '未知', color: '#8a9c90' },
        createTimeText: (w.createTime || '').replace('T', ' ').slice(0, 19)
      }))

      this.setData({
        list: reset ? records : this.data.list.concat(records),
        total: res.total || 0,
        hasMore: page * 20 < (res.total || 0),
        loading: false
      })
    } catch (e) {
      this.setData({ loading: false })
    }
  },

  loadMore() {
    this.loadList(false)
  },

  onLevelTap(e) {
    const value = e.currentTarget.dataset.value
    this.setData({ level: value })
    this.loadList(true)
  },

  onKeywordInput(e) {
    this.setData({ keyword: e.detail.value })
  },

  onSearch() {
    this.loadList(true)
  },

  onTapWarning(e) {
    wx.navigateTo({ url: '/pages/warning-detail/warning-detail?id=' + e.currentTarget.dataset.id })
  }
})
