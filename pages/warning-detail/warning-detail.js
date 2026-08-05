// pages/warning-detail/warning-detail.js - 预警记录详情
const api = require('../../utils/api')
const config = require('../../utils/config')

Page({
  data: {
    id: null,
    warning: null,
    levelInfo: null,
    rows: [],
    loading: true
  },

  onLoad(options) {
    const id = options.id
    if (!id) {
      wx.showToast({ title: '缺少预警ID', icon: 'none' })
      setTimeout(() => wx.navigateBack(), 800)
      return
    }
    this.setData({ id })
    this.loadDetail()
  },

  async loadDetail() {
    this.setData({ loading: true })
    try {
      const w = await api.warningApi.getWarningDetail(this.data.id)
      const levelInfo = config.warningLevels.find(l => l.value === w.warningLevel) ||
        { label: w.warningLevel || '未知', color: '#8a9c90' }

      this.setData({
        warning: w,
        levelInfo,
        configDisasterName: config.disasterNames[w.disasterType] || w.disasterType || '未知',
        rows: [
          { label: '古树编号', value: w.treeCode },
          { label: '灾害类型', value: config.disasterNames[w.disasterType] || w.disasterType },
          { label: '预警等级', value: levelInfo.label + '预警' },
          { label: '风险评分', value: w.riskScore },
          { label: '通知状态', value: w.isSent === 1 ? '已发送' : '未发送' },
          { label: '发送时间', value: w.sendTime ? String(w.sendTime).replace('T', ' ').slice(0, 19) : '—' },
          { label: '生成时间', value: w.createTime ? String(w.createTime).replace('T', ' ').slice(0, 19) : '—' }
        ],
        loading: false
      })
    } catch (e) {
      this.setData({ loading: false })
    }
  },

  onViewTree() {
    if (!this.data.warning) return
    wx.navigateTo({
      url: '/pages/tree-detail/tree-detail?treeCode=' + encodeURIComponent(this.data.warning.treeCode)
    })
  }
})
