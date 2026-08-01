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
  },

  // 演示模式 - 加载示例数据
  onLoadDemo() {
    this.setData({
      textInput: '北京天坛公园内一株古柏（树龄约500年），近期出现枝叶枯黄、树皮开裂脱落、主干有蛀干虫孔等症状。经现场勘查，该树位于回音壁西侧，土壤板结严重，排水不畅。初步诊断为土壤板结导致根系缺氧、虫害侵蛀树干，综合评定衰弱等级为二级（中度）。已采取的措施包括：清理树冠枯枝、树干注药防治蛀干害虫、树冠喷雾营养液、松土透气并铺设有机覆盖物。经过6个月观察，新梢萌发良好，叶色明显转绿，虫孔不再扩大，整体恢复效果良好。',
      result: true
    })
    this.setData({
      extracted: {
        caseName: '天坛古柏衰弱救治案例',
        treeSpecies: '侧柏',
        treeVariety: '',
        region: '北京市',
        specificLocation: '东城区天坛公园回音壁西侧',
        healthStatus: '衰弱',
        weaknessLevel: 2,
        symptoms: ['枝叶枯黄', '树皮开裂脱落', '主干蛀干虫孔'],
        causes: ['土壤板结', '根系缺氧', '蛀干害虫侵袭'],
        measures: ['清理枯枝', '树干注药', '树冠喷雾营养液', '松土透气', '铺设有机覆盖物'],
        effects: ['新梢萌发良好', '叶色转绿', '虫孔停止扩大'],
        summary: '天坛古柏因土壤板结和虫害导致衰弱，经综合救治6个月后恢复良好。'
      }
    })
  }
})
