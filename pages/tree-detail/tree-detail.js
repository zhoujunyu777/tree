// pages/tree-detail/tree-detail.js - 古树全量档案 + 实时天气 + 风险评估入口
const api = require('../../utils/api')
const config = require('../../utils/config')

// 0-3 等级转中文
function levelText(v) {
  const map = { 0: '无', 1: '轻度', 2: '中度', 3: '重度' }
  return v === null || v === undefined || v === '' ? '—' : (map[v] !== undefined ? map[v] : v)
}

function fmt(v, suffix) {
  if (v === null || v === undefined || v === '') return '—'
  return v + (suffix || '')
}

// 预警等级样式
function levelStyle(level) {
  const found = config.warningLevels.find(l => l.value === level)
  return found ? found : { label: level || '暂无预警', color: '#8a9c90' }
}

Page({
  data: {
    treeCode: '',
    tree: null,
    weather: null,
    warning: null,
    sections: [],
    hasLocation: false,
    loading: true
  },

  onLoad(options) {
    const treeCode = options.treeCode
    if (!treeCode) {
      wx.showToast({ title: '缺少古树编号', icon: 'none' })
      setTimeout(() => wx.navigateBack(), 800)
      return
    }
    this.setData({ treeCode })
    this.loadDetail()
  },

  async loadDetail() {
    this.setData({ loading: true })
    try {
      const [tree, weather] = await Promise.all([
        api.warningApi.getTreeDetail(this.data.treeCode),
        api.warningApi.getTreeWeatherDetail(this.data.treeCode).catch(() => null)
      ])

      const warning = weather && weather.warningLevel
        ? levelStyle(weather.warningLevel)
        : null

      this.setData({
        tree,
        weather,
        warning,
        hasLocation: !!(tree.longitude && tree.latitude),
        sections: this.buildSections(tree),
        loading: false
      })
    } catch (e) {
      this.setData({ loading: false })
    }
  },

  buildSections(t) {
    const sections = []

    // 基本信息
    sections.push({
      title: '基本信息',
      rows: [
        { label: '编号', value: t.treeCode },
        { label: '树种', value: fmt(t.treeSpecies) },
        { label: '科', value: fmt(t.familyName) },
        { label: '类型', value: fmt(t.treeType) },
        { label: '特点', value: fmt(t.growthFeature) },
        { label: '保护等级', value: fmt(t.protectionLevel) },
        { label: '树龄', value: fmt(t.estimatedAge, ' 年') },
        { label: '树龄依据', value: fmt(t.ageEstimateMethod) },
        { label: '位置', value: fmt(t.locationDetail) }
      ]
    })

    // 测绘数据
    sections.push({
      title: '树体测绘',
      rows: [
        { label: '树高', value: fmt(t.treeHeight, ' m') },
        { label: '胸围', value: fmt(t.bustCircumference, ' cm') },
        { label: '冠幅(平均)', value: fmt(t.crownAvg, ' m') },
        { label: '冠幅(东西)', value: fmt(t.crownEw, ' m') },
        { label: '冠幅(南北)', value: fmt(t.crownNs, ' m') },
        { label: '是否埋干', value: fmt(t.isBuried) },
        { label: '埋干深度', value: fmt(t.buriedDepth, ' m') }
      ]
    })

    // 生长环境
    sections.push({
      title: '生长环境',
      rows: [
        { label: '土壤含水量', value: fmt(t.soilWaterRate, '%') },
        { label: '保护范围(东西南北)', value: fmt(t.protectRangeE) + ' / ' + fmt(t.protectRangeW) + ' / ' + fmt(t.protectRangeS) + ' / ' + fmt(t.protectRangeN) },
        { label: '其他植物', value: fmt(t.otherPlants) },
        { label: '环境总体评价', value: fmt(t.envEvaluation) },
        { label: '环境主要问题', value: fmt(t.envProblems), full: true },
        { label: '土壤营养分析', value: fmt(t.soilNutrientAnalysis), full: true },
        { label: '土壤改良措施', value: fmt(t.soilImproveMeasure), full: true }
      ]
    })

    // 结构风险
    sections.push({
      title: '结构风险',
      rows: [
        { label: '是否存在树洞', value: fmt(t.hasHole) },
        { label: '树洞封堵情况', value: fmt(t.holePluggingStatus), full: true },
        { label: '树基松动', value: levelText(t.rootLooseLevel) },
        { label: '根部腐朽', value: levelText(t.rootDecayLevel) },
        { label: '根部裸露等级', value: levelText(t.rootExposedLevel) },
        { label: '根部裸露长度', value: fmt(t.rootExposedLen, ' m') },
        { label: '主干异常音', value: fmt(t.trunkSoundAbnormal) },
        { label: '主干倾斜', value: levelText(t.trunkSkewLevel) },
        { label: '第一分支点异常', value: levelText(t.firstBranchAbnormal) },
        { label: '偏冠', value: levelText(t.crownSkewLevel) },
        { label: '主干空腐率', value: fmt(t.trunkHollowRate, '%') }
      ]
    })

    // 健康与损伤
    sections.push({
      title: '健康与损伤',
      rows: [
        { label: '新梢生长量', value: fmt(t.newShootGrowth) },
        { label: '枯枝等级', value: levelText(t.deadBranchLevel) },
        { label: '枝条留茬', value: levelText(t.branchStubbleLevel) },
        { label: '基部树皮损伤', value: fmt(t.damageTrunkBaseBark) },
        { label: '基部木质部损伤', value: fmt(t.damageTrunkBaseWood) },
        { label: '树干树皮损伤', value: fmt(t.damageTrunkBark) },
        { label: '树干木质部损伤', value: fmt(t.damageTrunkWood) },
        { label: '骨架枝树皮损伤', value: fmt(t.damageBranchBark) },
        { label: '骨架枝木质部损伤', value: fmt(t.damageBranchWood) },
        { label: '损伤评价', value: fmt(t.damageEval), full: true }
      ]
    })

    // 病虫害
    sections.push({
      title: '病虫害',
      rows: [
        { label: '干基蛀干虫害', value: levelText(t.pestTrunkBaseLevel) },
        { label: '干基病害', value: levelText(t.diseaseTrunkBaseLevel) },
        { label: '树干蛀干虫害', value: levelText(t.pestTrunkLevel) },
        { label: '树干病害', value: levelText(t.diseaseTrunkLevel) },
        { label: '骨架枝虫害', value: levelText(t.pestBranchLevel) },
        { label: '骨架枝病害', value: levelText(t.diseaseBranchLevel) },
        { label: '叶片病害', value: levelText(t.diseaseLeafLevel) },
        { label: '叶片虫害', value: levelText(t.pestLeafLevel) },
        { label: '枝梢虫害', value: levelText(t.pestTwigLevel) }
      ]
    })

    // 管护措施
    sections.push({
      title: '管护措施',
      rows: [
        { label: '是否存在支撑', value: fmt(t.hasSupport) },
        { label: '硬支撑数量', value: fmt(t.supportCount) },
        { label: '拉纤数量', value: fmt(t.supportCableCount) },
        { label: '支撑情况', value: fmt(t.supportStatus), full: true },
        { label: '是否存在复壮沟', value: fmt(t.hasRejuvenationDitch) },
        { label: '复壮沟数量', value: fmt(t.rejuvenationCount) },
        { label: '复壮沟总长度', value: fmt(t.rejuvenationLen, ' m') },
        { label: '通气管数', value: fmt(t.rejuvenationTubeCount) },
        { label: '渗井数', value: fmt(t.rejuvenationWellCount) },
        { label: '复壮措施评价', value: fmt(t.rejuvenationEval), full: true },
        { label: '其他保护措施', value: fmt(t.protectionMeasureOther), full: true }
      ]
    })

    // 综合评价
    sections.push({
      title: '综合评价',
      rows: [
        { label: '倾斜/空腐评价', value: fmt(t.riskOverallEval), full: true },
        { label: '总体评价', value: fmt(t.totalEval), full: true }
      ]
    })

    return sections
  },

  onOpenLocation() {
    const t = this.data.tree
    if (!t || !t.longitude || !t.latitude) return
    wx.openLocation({
      latitude: Number(t.latitude),
      longitude: Number(t.longitude),
      name: t.treeSpecies + '（' + t.treeCode + '）',
      address: t.locationDetail || '',
      scale: 16
    })
  },

  onRiskSim() {
    wx.navigateTo({ url: '/pages/risk-sim/risk-sim?treeCode=' + encodeURIComponent(this.data.treeCode) })
  }
})
