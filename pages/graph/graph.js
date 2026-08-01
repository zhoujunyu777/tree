// pages/graph/graph.js
const api = require('../../utils/api')

Page({
  data: {
    caseId: null,
    graphType: 'global', // 'global' | 'case'
    graphData: null,
    searchKeyword: '',
    searchResults: [],
    loading: false
  },

  onLoad(options) {
    if (options.caseId) {
      this.setData({ caseId: options.caseId, graphType: 'case' })
    }
    this.loadGraph()
  },

  async loadGraph() {
    this.setData({ loading: true })
    try {
      if (this.data.graphType === 'case' && this.data.caseId) {
        const res = await api.getCaseGraph(this.data.caseId)
        this.setData({ graphData: res })
      } else {
        const res = await api.getGlobalGraph()
        this.setData({ graphData: res })
      }
    } catch (e) {
      // 后端未就绪
    }
    this.setData({ loading: false })
  },

  onSwitchGraph(e) {
    const type = e.currentTarget.dataset.type
    this.setData({ graphType: type, caseId: null, graphData: null })
    this.loadGraph()
  },

  onSearchInput(e) {
    this.setData({ searchKeyword: e.detail.value })
  },

  async onSearch() {
    const keyword = this.data.searchKeyword.trim()
    if (!keyword) return
    this.setData({ loading: true })
    try {
      const res = await api.searchCaseKnowledge({ keyword })
      this.setData({ searchResults: res || [] })
    } catch (e) {
      // ignore
    }
    this.setData({ loading: false })
  },

  onTapSearchResult(e) {
    const caseId = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/case-detail/case-detail?id=' + caseId })
  },

  onPullDownRefresh() {
    this.loadGraph().then(() => wx.stopPullDownRefresh())
  }
})
