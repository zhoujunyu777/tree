// pages/admin-case-edit/admin-case-edit.js
const api = require('../../utils/api')
const config = require('../../utils/config')

Page({
  data: {
    isEdit: false,
    caseId: null,
    saving: false,
    // 表单数据
    form: {
      caseCode: '',
      caseName: '',
      treeSpecies: '',
      treeVariety: '',
      treeCategory: '',
      region: '',
      specificLocation: '',
      siteType: '',
      sourceType: '',
      sourceName: '',
      sourcePage: '',
      summary: '',
      healthStatus: '',
      weaknessLevel: null,
      weaknessLevelBasis: '',
      diagnosisDesc: '',
      effectDesc: '',
      effectLevel: '',
      observationPeriod: '',
      rawText: ''
    },
    // 选择器选项
    categoryOptions: config.treeCategories,
    healthStatusOptions: config.healthStatuses,
    weaknessLevelOptions: config.weaknessLevels,
    effectLevelOptions: config.effectLevels,
    // 子表数据（编辑时加载）
    symptoms: [],
    causes: [],
    measures: [],
    effects: [],
    // 图片
    images: [],
    // 显示选择器
    showCategoryPicker: false,
    showHealthPicker: false,
    showWeaknessPicker: false,
    showEffectPicker: false
  },

  onLoad(options) {
    if (!api.checkAdminAuth()) return
    if (options.id) {
      this.setData({ isEdit: true, caseId: options.id })
      this.loadCaseData()
    }
  },

  async loadCaseData() {
    try {
      const res = await api.getAdminCaseDetail(this.data.caseId)
      this.setData({
        form: {
          caseCode: res.caseCode || '',
          caseName: res.caseName || '',
          treeSpecies: res.treeSpecies || '',
          treeVariety: res.treeVariety || '',
          treeCategory: res.treeCategory || '',
          region: res.region || '',
          specificLocation: res.specificLocation || '',
          siteType: res.siteType || '',
          sourceType: res.sourceType || '',
          sourceName: res.sourceName || '',
          sourcePage: res.sourcePage || '',
          summary: res.summary || '',
          healthStatus: res.healthStatus || '',
          weaknessLevel: res.weaknessLevel || null,
          weaknessLevelBasis: res.weaknessLevelBasis || '',
          diagnosisDesc: res.diagnosisDesc || '',
          effectDesc: res.effectDesc || '',
          effectLevel: res.effectLevel || '',
          observationPeriod: res.observationPeriod || '',
          rawText: res.rawText || ''
        },
        symptoms: res.symptoms || [],
        causes: res.causes || [],
        measures: res.measures || [],
        effects: res.effects || [],
        images: res.images || []
      })
    } catch (e) {
      wx.showToast({ title: '加载失败', icon: 'none' })
    }
  },

  // 输入事件
  onFieldInput(e) {
    const field = e.currentTarget.dataset.field
    const value = e.detail.value
    this.setData({ ['form.' + field]: value })
  },

  // 选择器
  onShowPicker(e) {
    const picker = e.currentTarget.dataset.picker
    this.setData({ [picker]: true })
  },

  onHidePicker(e) {
    const picker = e.currentTarget.dataset.picker
    this.setData({ [picker]: false })
  },

  onSelectOption(e) {
    const field = e.currentTarget.dataset.field
    const value = e.currentTarget.dataset.value
    const label = e.currentTarget.dataset.label
    const picker = e.currentTarget.dataset.picker
    this.setData({
      ['form.' + field]: value,
      [picker]: false
    })
  },

  // 图片上传
  onChooseImage() {
    wx.chooseImage({
      count: 5,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: async (res) => {
        for (const path of res.tempFilePaths) {
          try {
            const uploadRes = await api.uploadFile(path)
            if (uploadRes) {
              const images = this.data.images
              images.push({
                imagePath: uploadRes.filePath || uploadRes.path || path,
                imageUrl: uploadRes.filePath || uploadRes.path || path
              })
              this.setData({ images })
            }
          } catch (e) {
            // ignore upload error
          }
        }
        wx.showToast({ title: '上传完成', icon: 'success' })
      }
    })
  },

  onRemoveImage(e) {
    const index = e.currentTarget.dataset.index
    const images = this.data.images
    images.splice(index, 1)
    this.setData({ images })
  },

  // 保存
  async onSave() {
    const form = this.data.form
    if (!form.caseName.trim()) {
      wx.showToast({ title: '请输入案例名称', icon: 'none' })
      return
    }

    this.setData({ saving: true })
    try {
      if (this.data.isEdit) {
        await api.updateCase(this.data.caseId, form)
      } else {
        await api.createCase(form)
      }
      wx.showToast({ title: '保存成功', icon: 'success' })
      setTimeout(() => wx.navigateBack(), 800)
    } catch (e) {
      // error handled
    }
    this.setData({ saving: false })
  }
})
