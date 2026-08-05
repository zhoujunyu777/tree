// pages/risk-sim/risk-sim.js - 单灾害风险评估模拟（对接新后端 /api/simulation/warning）
const api = require('../../utils/api')
const config = require('../../utils/config')

Page({
  data: {
    treeOptions: [],
    treeIndex: 0,
    treeCode: '',
    tree: null,
    disasterOptions: config.disasterOptions,
    disasterIndex: 0,
    disaster: null,
    thunderOptions: config.thunderOptions,
    snowOptions: config.snowOptions,
    inputs: { windSpeed: '', precip: '', temp: '', thunder: '无', snow: '无' },
    enableBv: true,
    result: null,
    resultRows: [],
    loading: false,
    configReady: false,
    hasRealWeather: false,
    showTreeModal: false,
    treeSearch: '',
    filteredTreeOptions: []
  },

  // 内部状态
  _disasterConfigs: {},
  _bvConfigs: [],
  _realWeather: null,
  _treeOptionsWithIndex: [],

  onLoad(options) {
    this.loadBundle()
    this.loadTrees().then(() => {
      if (options.treeCode) {
        const idx = this.data.treeOptions.findIndex(o => o.code === options.treeCode)
        if (idx >= 0) {
          this.setData({ treeIndex: idx })
          this.loadTreeDetail(idx)
        }
      }
    })
    this.setData({ disaster: config.disasterOptions[0] })
  },

  async loadBundle() {
    try {
      const bundle = await api.warningApi.getConfigBundle()
      const map = {}
      ;(bundle.disasterRules || []).forEach(r => { map[r.disasterType] = r })
      this._disasterConfigs = map
      this._bvConfigs = bundle.bvModels || []
      this.setData({ configReady: true })
    } catch (e) {
      wx.showToast({ title: '预警配置加载失败', icon: 'none' })
    }
  },

  async loadTrees() {
    try {
      const page1 = await api.warningApi.getTreePage({ pageNum: 1, pageSize: 200 })
      const records = page1.records || []
      const total = page1.total || records.length
      let all = records
      if (total > records.length) {
        const page2 = await api.warningApi.getTreePage({ pageNum: 2, pageSize: 200 })
        all = records.concat(page2.records || [])
      }
      const treeOptions = all.map(t => ({ code: t.treeCode, label: t.treeSpecies + ' · ' + t.treeCode }))
      this._allTrees = all
      this._treeOptionsWithIndex = treeOptions.map((o, i) => ({ ...o, index: i }))
      this.setData({ treeOptions, filteredTreeOptions: this._treeOptionsWithIndex })
    } catch (e) {
      wx.showToast({ title: '古树列表加载失败', icon: 'none' })
    }
  },

  async loadTreeDetail(index) {
    const opt = this.data.treeOptions[index]
    if (!opt) return
    this.setData({ loading: true })
    try {
      const tree = await api.warningApi.getTreeDetail(opt.code)
      this._realWeather = await api.warningApi.getTreeWeatherDetail(opt.code).catch(() => null)
      this.setData({ tree, treeCode: opt.code, hasRealWeather: !!this._realWeather })
      this.prefillFromWeather()
    } catch (e) {
      wx.showToast({ title: '古树详情加载失败', icon: 'none' })
    }
    this.setData({ loading: false })
  },

  prefillFromWeather() {
    const w = this._realWeather
    if (!w) return
    const inputs = { ...this.data.inputs }
    if (w.temperature) inputs.temp = w.temperature
    if (w.windSpeed) inputs.windSpeed = w.windSpeed
    if (w.precip) inputs.precip = w.precip
    if (w.weatherText) {
      if (w.weatherText.includes('雷')) inputs.thunder = w.weatherText
      if (w.weatherText.includes('雪')) inputs.snow = w.weatherText
    }
    this.setData({ inputs })
  },

  onOpenTreePicker() {
    this.setData({
      showTreeModal: true,
      treeSearch: '',
      filteredTreeOptions: this._treeOptionsWithIndex
    })
  },

  onCloseTreePicker() {
    this.setData({ showTreeModal: false })
  },

  onTreeSearchInput(e) {
    const kw = e.detail.value.trim().toLowerCase()
    const filtered = this._treeOptionsWithIndex.filter(o =>
      !kw || o.code.toLowerCase().includes(kw) || o.label.toLowerCase().includes(kw)
    )
    this.setData({ treeSearch: e.detail.value, filteredTreeOptions: filtered })
  },

  onSelectTreeFromModal(e) {
    const index = Number(e.currentTarget.dataset.index)
    this.setData({ treeIndex: index, showTreeModal: false, result: null, resultRows: [] })
    this.loadTreeDetail(index)
  },

  onDisasterChange(e) {
    const index = Number(e.detail.value)
    this.setData({ disasterIndex: index, disaster: config.disasterOptions[index], result: null, resultRows: [] })
  },

  onInput(e) {
    const field = e.currentTarget.dataset.field
    this.setData({ [`inputs.${field}`]: e.detail.value })
  },

  onThunderTap(e) {
    this.setData({ 'inputs.thunder': e.currentTarget.dataset.value })
  },

  onSnowTap(e) {
    this.setData({ 'inputs.snow': e.currentTarget.dataset.value })
  },

  onToggleBv(e) {
    this.setData({ enableBv: e.detail.value })
  },

  onUseRealWeather() {
    this.prefillFromWeather()
    wx.showToast({ title: '已填入实时天气', icon: 'none' })
  },

  onRun() {
    const { tree, disaster, inputs, enableBv } = this.data
    if (!tree) {
      wx.showToast({ title: '请先选择古树', icon: 'none' })
      return
    }
    const rule = this._disasterConfigs[disaster.value]
    if (!rule) {
      wx.showToast({ title: '该灾害暂无规则配置', icon: 'none' })
      return
    }

    const weather = {
      temp: inputs.temp || '0',
      windSpeed: inputs.windSpeed || '0',
      precip: inputs.precip || '0'
    }
    if (disaster.value === 'THUNDER') {
      weather.text = inputs.thunder
      weather.thunder = inputs.thunder
    } else if (disaster.value === 'SNOW') {
      weather.text = inputs.snow
      weather.snow = inputs.snow
    } else {
      weather.text = ''
    }

    this.setData({ loading: true })
    api.warningApi.runSimulation({
      tree,
      weather,
      disasterConfig: rule,
      bvConfigs: this._bvConfigs,
      enableBv
    }).then(res => {
      const levelInfo = config.warningLevels.find(l => l.value === res.level) ||
        { label: res.level || '未知', color: '#8a9c90' }
      const details = res.formattedDetails || {}
      const resultRows = [
        { label: 'BV 基础脆弱度', value: details.bv !== undefined ? details.bv : '—' },
        { label: 'HZ 气象危害强度', value: details.hz !== undefined ? details.hz : '—' },
        { label: 'Alpha 易损调整', value: details.alpha !== undefined ? details.alpha : '—' },
        { label: '综合风险 R', value: details.rawRisk !== undefined ? details.rawRisk : '—' }
      ]
      this.setData({
        result: { ...res, levelInfo },
        resultRows,
        loading: false
      })
    }).catch(() => {
      this.setData({ loading: false })
    })
  }
})
