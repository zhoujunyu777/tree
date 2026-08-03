// pages/case-detail/case-detail.js
const api = require('../../utils/api')

Page({
  data: {
    caseId: null,
    caseInfo: null,
    treeProfile: null,
    symptoms: [],
    causes: [],
    measures: [],
    effects: [],
    environments: [],
    images: [],
    // 图谱数据
    graphReady: false,
    // Tab
    activeTab: 'basic',
    tabs: [
      { key: 'basic', label: '基本信息' },
      { key: 'tree', label: '树体档案' },
      { key: 'diagnosis', label: '诊断与救治' },
      { key: 'images', label: '图片资料' }
    ],
    loading: true
  },

  onLoad(options) {
    const caseId = options.id
    if (!caseId) {
      wx.showToast({ title: '案例ID缺失', icon: 'none' })
      wx.navigateBack()
      return
    }
    this.setData({ caseId })
    this.loadDetail()
  },

  async loadDetail() {
    this.setData({ loading: true })
    try {
      const res = await api.getCaseDetail(this.data.caseId)
      // 后端 CaseDetailVO 为嵌套结构：{ caseInfo, treeProfile, environment, symptoms, ... }
      const vo = res.caseInfo || res
      const images = (res.images || []).map(img => ({
        ...img,
        imageId: img.id,
        imagePath: img.imagePath || '',
        imageUrl: api.getImageViewUrl(img.imagePath)
      }))

      this.setData({
        caseInfo: {
          caseId: vo.caseId,
          caseCode: vo.caseCode,
          caseName: vo.caseName,
          treeSpecies: vo.treeSpecies,
          treeVariety: vo.treeVariety,
          treeCategory: vo.treeCategory,
          region: vo.region,
          specificLocation: vo.specificLocation,
          siteType: vo.siteType,
          sourceType: vo.sourceType,
          sourceName: vo.sourceName,
          sourcePage: vo.sourcePage,
          summary: vo.summary,
          healthStatus: vo.healthStatus,
          weaknessLevel: vo.weaknessLevel,
          weaknessLevelBasis: vo.weaknessLevelBasis,
          diagnosisDesc: vo.diagnosisDesc,
          effectDesc: vo.effectDesc,
          effectLevel: vo.effectLevel,
          observationPeriod: vo.observationPeriod,
          dataStatus: vo.dataStatus,
          graphSyncStatus: vo.graphSyncStatus,
          graphNodeCount: vo.graphNodeCount,
          graphRelationCount: vo.graphRelationCount
        },
        treeProfile: res.treeProfile || null,
        symptoms: res.symptoms || [],
        causes: res.causes || [],
        measures: res.measures || [],
        effects: res.effects || [],
        environments: res.environments || [],
        images: images,
        loading: false
      })
    } catch (e) {
      this.setData({ loading: false })
    }
  },

  onTabChange(e) {
    const tab = e.currentTarget.dataset.tab
    this.setData({ activeTab: tab })
  },

  onPreviewImage(e) {
    const url = e.currentTarget.dataset.url
    const urls = this.data.images.map(img => img.imageUrl || api.getImageViewUrl(img.imagePath))
    wx.previewImage({ current: url, urls })
  },

  // 查看知识图谱
  onViewGraph() {
    wx.navigateTo({
      url: '/pages/graph/graph?caseId=' + this.data.caseId
    })
  },

  // 分享
  onShareAppMessage() {
    return {
      title: this.data.caseInfo ? this.data.caseInfo.caseName : '名木古树案例',
      path: '/pages/case-detail/case-detail?id=' + this.data.caseId
    }
  }
})
