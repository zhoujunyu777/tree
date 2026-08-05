// pages/case-list/case-list.js
const api = require('../../utils/api')
const config = require('../../utils/config')

Page({
  data: {
    cases: [],
    page: 1,
    size: config.pageSize,
    total: 0,
    hasMore: true,
    loading: false,
    // 筛选
    keyword: '',
    treeCategory: '',
    treeSpecies: '',
    region: '',
    // 选项
    categoryOptions: config.treeCategories
  },

  onLoad(options) {
    if (options.keyword) this.setData({ keyword: options.keyword })
    if (options.treeCategory) this.setData({ treeCategory: options.treeCategory })
    if (options.treeSpecies) this.setData({ treeSpecies: options.treeSpecies })
    this.loadCases(true)
  },

  onPullDownRefresh() {
    this.loadCases(true).then(() => wx.stopPullDownRefresh())
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadMore()
    }
  },

  async loadCases(reset = false) {
    if (this.data.loading) return
    const page = reset ? 1 : this.data.page
    this.setData({ loading: true })

    try {
      const res = await api.getCaseList({
        page,
        size: this.data.size,
        keyword: this.data.keyword,
        treeCategory: this.data.treeCategory,
        treeSpecies: this.data.treeSpecies,
        region: this.data.region
      })
      const records = res.records || []
      const total = res.total || 0
      this.setData({
        cases: reset ? records : [...this.data.cases, ...records],
        page: page,
        total,
        hasMore: page * this.data.size < total,
        loading: false
      })
    } catch (e) {
      this.setData({ loading: false })
    }
  },

  async loadMore() {
    this.setData({ page: this.data.page + 1 })
    await this.loadCases(false)
  },

  onSearchInput(e) {
    this.setData({ keyword: e.detail.value })
  },

  onSearch() {
    this.loadCases(true)
  },

  onTapCase(e) {
    const caseId = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/case-detail/case-detail?id=' + caseId })
  },

  onFilterCategory(e) {
    const val = e.currentTarget.dataset.value
    this.setData({ treeCategory: this.data.treeCategory === val ? '' : val })
    this.loadCases(true)
  },

  onClearSpecies() {
    this.setData({ treeSpecies: '' })
    this.loadCases(true)
  }
})
