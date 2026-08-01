// pages/admin-case-list/admin-case-list.js
const api = require('../../utils/api')

Page({
  data: {
    cases: [],
    page: 1,
    size: 10,
    total: 0,
    hasMore: true,
    loading: false,
    keyword: '',
    filterStatus: '',
    showStatusFilter: false,
    statusOptions: [
      { value: '', label: '全部状态' },
      { value: 'draft', label: '草稿' },
      { value: 'pending', label: '待审核' },
      { value: 'reviewed', label: '已审核' },
      { value: 'rejected', label: '已驳回' }
    ]
  },

  onLoad() {
    if (!api.checkAdminAuth()) return
  },

  onShow() {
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
      const res = await api.getAdminCaseList({
        page,
        size: this.data.size,
        keyword: this.data.keyword,
        dataStatus: this.data.filterStatus
      })
      const records = res.records || []
      const total = res.total || 0
      this.setData({
        cases: reset ? records : [...this.data.cases, ...records],
        page,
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

  onToggleFilter() {
    this.setData({ showStatusFilter: !this.data.showStatusFilter })
  },

  onSelectStatus(e) {
    const val = e.currentTarget.dataset.value
    this.setData({ filterStatus: val, showStatusFilter: false })
    this.loadCases(true)
  },

  // 新增案例
  onAdd() {
    wx.navigateTo({ url: '/pages/admin-case-edit/admin-case-edit' })
  },

  // 编辑案例
  onEdit(e) {
    const caseId = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/admin-case-edit/admin-case-edit?id=' + caseId })
  },

  // 删除案例
  onDelete(e) {
    const caseId = e.currentTarget.dataset.id
    const caseName = e.currentTarget.dataset.name
    wx.showModal({
      title: '确认删除',
      content: '确定要删除案例 "' + caseName + '" 吗？此操作不可恢复。',
      success: async (res) => {
        if (res.confirm) {
          try {
            await api.deleteCase(caseId)
            wx.showToast({ title: '已删除', icon: 'success' })
            this.loadCases(true)
          } catch (e) {
            // error handled in api
          }
        }
      }
    })
  },

  // 改变状态
  async onChangeStatus(e) {
    const caseId = e.currentTarget.dataset.id
    const newStatus = e.currentTarget.dataset.status
    try {
      await api.updateCaseStatus(caseId, newStatus)
      wx.showToast({ title: '状态已更新', icon: 'success' })
      this.loadCases(true)
    } catch (e) {
      // error handled in api
    }
  },

  // 同步图谱
  async onSyncGraph(e) {
    const caseId = e.currentTarget.dataset.id
    try {
      await api.syncCaseToGraph(caseId)
      wx.showToast({ title: '图谱同步成功', icon: 'success' })
      this.loadCases(true)
    } catch (e) {
      // error handled in api
    }
  },

  // AI辅助抽取
  onAssist() {
    wx.navigateTo({ url: '/pages/admin-assist/admin-assist' })
  },

  // 退出登录
  onLogout() {
    wx.showModal({
      title: '退出确认',
      content: '确定要退出管理后台吗？',
      success: (res) => {
        if (res.confirm) {
          api.adminLogout().catch(() => {})
          wx.removeStorageSync('admin_token')
          wx.removeStorageSync('admin_info')
          wx.redirectTo({ url: '/pages/index/index' })
        }
      }
    })
  },

  // 下载Excel模板
  async onDownloadTemplate() {
    wx.showLoading({ title: '下载中...' })
    try {
      const tempPath = await api.downloadImportTemplate()
      wx.hideLoading()
      // 打开文件预览
      wx.openDocument({
        filePath: tempPath,
        fileType: 'xlsx',
        showMenu: true,
        success: () => {},
        fail: () => {
          wx.showToast({ title: '请安装WPS或Office查看', icon: 'none' })
        }
      })
    } catch (e) {
      wx.hideLoading()
    }
  },

  // 导入Excel案例
  onImportExcel() {
    wx.showActionSheet({
      itemList: ['跳过重复案例', '覆盖重复案例'],
      success: (res) => {
        const mode = res.tapIndex === 0 ? 'skipDuplicate' : 'updateDuplicate'
        wx.chooseMessageFile({
          count: 1,
          type: 'file',
          extension: ['xlsx', 'xls'],
          success: async (chooseRes) => {
            const file = chooseRes.tempFiles[0]
            wx.showLoading({ title: '导入中...' })
            try {
              const result = await api.importCases(file.path, mode)
              wx.hideLoading()
              
              let msg = '导入完成'
              if (result) {
                const parts = []
                if (result.successCount !== undefined) parts.push('成功: ' + result.successCount)
                if (result.failCount !== undefined && result.failCount > 0) parts.push('失败: ' + result.failCount)
                if (result.skipCount !== undefined && result.skipCount > 0) parts.push('跳过: ' + result.skipCount)
                if (parts.length > 0) msg = parts.join(', ')
              }
              
              wx.showModal({
                title: '导入结果',
                content: msg,
                showCancel: false,
                success: () => this.loadCases(true)
              })
            } catch (e) {
              wx.hideLoading()
            }
          }
        })
      }
    })
  }
})
