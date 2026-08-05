// pages/trees/trees.js - 古树资源（海淀区 300 株古树全量档案）
const api = require('../../utils/api')

const PAGE_SIZE = 12

Page({
  data: {
    allTrees: [],
    list: [],
    page: 1,
    total: 0,
    hasMore: false,
    loading: true,
    keyword: '',
    level: '全部',
    levels: ['全部', '一级', '二级', '三级', '名木'],
    speciesOptions: ['全部'],
    speciesIndex: 0,
    stats: { totalTrees: 0, firstLevelTrees: 0, speciesCount: 0 }
  },

  onLoad() {
    this.loadAll()
  },

  onShow() {
    if (!this.data.loading && !this.data.allTrees.length) {
      this.loadAll()
    }
  },

  onPullDownRefresh() {
    this.loadAll().then(() => wx.stopPullDownRefresh())
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadMore()
    }
  },

  // 后端单页上限 200，共 300 株，拉两页全量后本地筛选
  async loadAll() {
    this.setData({ loading: true })
    try {
      const page1 = await api.warningApi.getTreePage({ pageNum: 1, pageSize: 200 })
      const records = page1.records || []
      const total = page1.total || records.length
      let all = records
      if (total > records.length) {
        const page2 = await api.warningApi.getTreePage({ pageNum: 2, pageSize: 200 })
        all = records.concat(page2.records || [])
      }
      const speciesOptions = ['全部'].concat(
        Array.from(new Set(all.map(t => t.treeSpecies).filter(Boolean))).sort()
      )
      this.setData({ allTrees: all, speciesOptions })
      this.applyFilter()
    } catch (e) {
      this.setData({ loading: false, list: [], total: 0 })
    }

    try {
      const stats = await api.warningApi.getTreeStatistics()
      this.setData({
        stats: {
          totalTrees: stats.totalTrees || 0,
          firstLevelTrees: stats.firstLevelTrees || 0,
          speciesCount: stats.speciesCount || 0
        }
      })
    } catch (e) {
      // 统计加载失败不阻塞列表
    }
  },

  applyFilter() {
    const { allTrees, keyword, level, speciesOptions, speciesIndex } = this.data
    const kw = keyword.trim().toLowerCase()
    const sp = speciesIndex > 0 ? speciesOptions[speciesIndex] : ''

    const filtered = allTrees.filter(t => {
      if (level !== '全部' && t.protectionLevel !== level) return false
      if (sp && t.treeSpecies !== sp) return false
      if (kw) {
        const hay = [t.treeCode, t.treeSpecies, t.familyName, t.locationDetail, t.totalEval]
          .filter(Boolean).join(' ').toLowerCase()
        if (!hay.includes(kw)) return false
      }
      return true
    })

    this._filtered = filtered
    this.setData({ total: filtered.length, page: 1 })
    this.setList(true)
  },

  setList(reset) {
    const filtered = this._filtered || []
    const page = reset ? 1 : this.data.page
    const slice = filtered.slice(0, page * PAGE_SIZE)
    this.setData({
      list: this.decorateList(slice),
      page,
      hasMore: page * PAGE_SIZE < filtered.length,
      loading: false
    })
  },

  loadMore() {
    this.setData({ page: this.data.page + 1 })
    this.setList(false)
  },

  onKeywordInput(e) {
    this.setData({ keyword: e.detail.value })
  },

  onSearch() {
    this.applyFilter()
  },

  onLevelTap(e) {
    this.setData({ level: e.currentTarget.dataset.value })
    this.applyFilter()
  },

  onSpeciesChange(e) {
    this.setData({ speciesIndex: Number(e.detail.value) })
    this.applyFilter()
  },

  onTapTree(e) {
    const treeCode = e.currentTarget.dataset.code
    wx.navigateTo({ url: '/pages/tree-detail/tree-detail?treeCode=' + encodeURIComponent(treeCode) })
  },

  // 保护等级 -> 英文样式类名（WXSS 不支持中文选择器）
  levelClass(level) {
    const map = { '一级': '1', '二级': '2', '三级': '3', '名木': '4' }
    return map[level] || '0'
  },

  decorateList(list) {
    return list.map(t => ({ ...t, levelClass: this.levelClass(t.protectionLevel) }))
  }
})
