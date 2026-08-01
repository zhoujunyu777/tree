// pages/admin-assist/admin-assist.js
const api = require('../../utils/api')

Page({
  data: {
    inputMode: 'text', // 'text' | 'file'
    textInput: '',
    fileName: '',
    filePath: '',
    extracting: false,
    result: null,
    // 抽取结果
    extracted: {
      caseName: '',
      treeSpecies: '',
      treeVariety: '',
      region: '',
      specificLocation: '',
      healthStatus: '',
      weaknessLevel: null,
      symptoms: [],
      causes: [],
      measures: [],
      effects: [],
      summary: ''
    }
  },

  onLoad() {
    if (!api.checkAdminAuth()) return
  },

  onSwitchMode(e) {
    const mode = e.currentTarget.dataset.mode
    this.setData({ inputMode: mode, result: null })
  },

  onTextInput(e) {
    this.setData({ textInput: e.detail.value })
  },

  // 选择文件
  onChooseFile() {
    wx.chooseMessageFile({
      count: 1,
      type: 'file',
      extension: ['txt', 'doc', 'docx', 'pdf'],
      success: (res) => {
        const file = res.tempFiles[0]
        this.setData({
          fileName: file.name,
          filePath: file.path
        })
      }
    })
  },

  // 开始抽取
  async onExtract() {
    if (this.data.inputMode === 'text' && !this.data.textInput.trim()) {
      wx.showToast({ title: '请输入案例文本', icon: 'none' })
      return
    }
    if (this.data.inputMode === 'file' && !this.data.filePath) {
      wx.showToast({ title: '请选择文件', icon: 'none' })
      return
    }

    this.setData({ extracting: true, result: null })
    try {
      let res
      if (this.data.inputMode === 'text') {
        res = await api.assistExtract(this.data.textInput)
      } else {
        res = await api.assistExtractFile(this.data.filePath)
      }

      // 解析返回结果
      if (res) {
        this.setData({
          result: res,
          extracted: {
            caseName: res.caseName || '',
            treeSpecies: res.treeSpecies || '',
            treeVariety: res.treeVariety || '',
            region: res.region || '',
            specificLocation: res.specificLocation || '',
            healthStatus: res.healthStatus || '',
            weaknessLevel: res.weaknessLevel || null,
            symptoms: res.symptoms || [],
            causes: res.causes || [],
            measures: res.measures || [],
            effects: res.effects || [],
            summary: res.summary || ''
          }
        })
      }
      wx.showToast({ title: '抽取完成，请校核', icon: 'success' })
    } catch (e) {
      // error handled
    }
    this.setData({ extracting: false })
  },

  // 将抽取结果带到新增案例页
  onUseResult() {
    // 将结果存储到全局数据
    const app = getApp()
    app.globalData.assistResult = this.data.extracted
    wx.navigateTo({ url: '/pages/admin-case-edit/admin-case-edit?from=assist' })
  },

  // 清空
  onClear() {
    this.setData({
      textInput: '',
      fileName: '',
      filePath: '',
      result: null,
      extracted: {
        caseName: '',
        treeSpecies: '',
        treeVariety: '',
        region: '',
        specificLocation: '',
        healthStatus: '',
        weaknessLevel: null,
        symptoms: [],
        causes: [],
        measures: [],
        effects: [],
        summary: ''
      }
    })
  }
})
