// pages/graph/graph.js
const api = require('../../utils/api')

// 节点配色
const COLORS = {
  center: '#1a3a5c',
  case: '#1a3a5c',
  species: '#2d6a4f',
  symptom: '#d4843a',
  cause: '#c9514a',
  measure: '#3a7aac',
  effect: '#5a9a6a',
  environment: '#8a6d3b',
  search: '#c9a96a'
}

const LABELS = {
  case: '案例', species: '树种', symptom: '症状',
  cause: '原因', measure: '措施', effect: '效果', environment: '生境'
}

// 环形布局：把节点均匀分布在一个圆环上，手机上清晰、不重叠
function radialLayout(nodes, cx, cy, radius, startOffset) {
  const n = nodes.length
  if (n === 0) return
  nodes.forEach((node, i) => {
    const angle = -Math.PI / 2 + (startOffset || 0) + (i / n) * Math.PI * 2
    node._x = cx + Math.cos(angle) * radius
    node._y = cy + Math.sin(angle) * radius
  })
}

// 多环布局：节点较多时分为内外两圈。
// 把排在前面的（通常更大的）节点放外圈，剩下的放内圈，并错开角度，避免重叠
function radialLayoutRings(nodes, cx, cy, outerR) {
  const n = nodes.length
  if (n === 0) return
  if (n <= 10) {
    radialLayout(nodes, cx, cy, outerR)
    return
  }
  const outerCount = Math.ceil(n / 2)
  const outer = nodes.slice(0, outerCount)
  const inner = nodes.slice(outerCount)
  const innerR = Math.max(outerR * 0.6, 68)
  radialLayout(outer, cx, cy, outerR, Math.PI / n)
  radialLayout(inner, cx, cy, innerR, 0)
}

// 树种节点大小随案例数递增，最多约 18px
function speciesRadius(count) {
  return Math.round(13 + Math.min(count || 1, 20) * 0.25)
}

const CASE_LEGEND = [
  { type: 'case', label: '案例', color: COLORS.case },
  { type: 'species', label: '树种', color: COLORS.species },
  { type: 'symptom', label: '症状', color: COLORS.symptom },
  { type: 'cause', label: '原因', color: COLORS.cause },
  { type: 'measure', label: '措施', color: COLORS.measure },
  { type: 'effect', label: '效果', color: COLORS.effect },
  { type: 'environment', label: '生境', color: COLORS.environment }
]

const GLOBAL_LEGEND = [
  { type: 'center', label: '案例库', color: COLORS.center },
  { type: 'species', label: '树种（含案例数）', color: COLORS.species }
]

Page({
  data: {
    graphType: 'global',
    cases: [],
    caseNameList: [],
    casePickerIndex: 0,
    searchKeyword: '',
    searchResults: [],
    legend: GLOBAL_LEGEND,
    graphStats: { nodeCount: 0, relationCount: 0 },
    loading: false
  },

  // Canvas 相关
  _canvas: null,
  _ctx: null,
  _dpr: 1,
  _nodes: [],
  _edges: [],
  _offsetX: 0,
  _offsetY: 0,
  _scale: 1,
  _touchStartX: 0,
  _touchStartY: 0,
  _touchOffsetX: 0,
  _touchOffsetY: 0,
  _pinchStartDist: null,
  _pinchStartScale: 1,
  _lastTapTime: 0,
  _animTimer: null,

  onLoad() {
    this.initCanvas()
    this.loadCaseList()
  },

  onUnload() {
    if (this._animTimer) clearTimeout(this._animTimer)
  },

  onShow() {
    if (this._canvas) {
      this.loadGraph()
    }
  },

  // 初始化 Canvas
  initCanvas() {
    const query = wx.createSelectorQuery()
    query.select('#graphCanvas').fields({ node: true, size: true }).exec((res) => {
      if (!res || !res[0]) return
      const canvas = res[0].node
      const width = res[0].width
      const height = res[0].height
      this._dpr = wx.getWindowInfo().pixelRatio
      canvas.width = width * this._dpr
      canvas.height = height * this._dpr
      const ctx = canvas.getContext('2d')
      ctx.scale(this._dpr, this._dpr)
      this._canvas = canvas
      this._ctx = ctx
      this._canvasWidth = width
      this._canvasHeight = height
      this.loadGraph()
    })
  },

  // 根据节点包围盒自动缩放居中，保证整张图都落在可视范围内
  fitGraph() {
    const nodes = this._nodes
    const w = this._canvasWidth
    const h = this._canvasHeight
    if (!nodes.length || !w || !h) return
    let minX = Infinity, minY = Infinity, maxX = -Infinity, maxY = -Infinity
    nodes.forEach(n => {
      if (n._x < minX) minX = n._x
      if (n._y < minY) minY = n._y
      if (n._x > maxX) maxX = n._x
      if (n._y > maxY) maxY = n._y
    })
    const bw = Math.max(maxX - minX, 1)
    const bh = Math.max(maxY - minY, 1)
    const pad = 70
    let scale = Math.min((w - pad * 2) / bw, (h - pad * 2) / bh)
    scale = Math.max(0.35, Math.min(scale, 1.2))
    this._scale = scale
    this._offsetX = (w - (minX + maxX) * scale) / 2
    this._offsetY = (h - (minY + maxY) * scale) / 2
  },

  // 加载案例列表
  async loadCaseList() {
    try {
      const res = await api.getCaseList({ page: 1, size: 200 })
      const cases = res.records || []
      const caseNameList = cases.map(c => c.caseName || c.caseCode || '未命名')
      this.setData({ cases, caseNameList })
    } catch (e) {
      // ignore
    }
  },

  // 切换图谱类型
  onSwitchGraph(e) {
    const type = e.currentTarget.dataset.type
    this.setData({ graphType: type, searchResults: [], legend: type === 'global' ? GLOBAL_LEGEND : CASE_LEGEND })
    this.loadGraph()
  },

  // 选择案例
  onSelectCase(e) {
    const idx = parseInt(e.detail.value)
    this.setData({ casePickerIndex: idx })
    this.loadSingleCaseGraph()
  },

  // 加载图谱
  loadGraph() {
    if (this.data.graphType === 'global') {
      this.loadGlobalGraph()
    } else {
      this.loadSingleCaseGraph()
    }
  },

  // 全局图谱：按树种聚合的辐射图（手机端友好，不再是几百个节点堆在一起）
  async loadGlobalGraph() {
    if (!this._ctx) return
    this.setData({ loading: true })
    try {
      const res = await api.getCaseList({ page: 1, size: 200 })
      const cases = res.records || []

      // 按树种聚合案例
      const speciesMap = new Map()
      cases.forEach(c => {
        const name = (c.treeSpecies || '未知树种').trim()
        if (!speciesMap.has(name)) speciesMap.set(name, { name, count: 0, cases: [] })
        const sp = speciesMap.get(name)
        sp.count += 1
        sp.cases.push({ caseId: c.caseId, caseName: c.caseName || c.caseCode || '未命名' })
      })

      const sorted = Array.from(speciesMap.values()).sort((a, b) => b.count - a.count)
      const top = sorted.slice(0, 14)
      const rest = sorted.slice(14)
      if (rest.length) {
        top.push({ name: '其他', count: rest.reduce((sum, s) => sum + s.count, 0), cases: [] })
      }

      const center = { id: 'center', name: '古树案例库', type: 'center', _x: 0, _y: 0 }
      const nodes = [center]
      const edges = []
      top.forEach(sp => {
        const node = {
          id: 'species:' + sp.name,
          name: sp.name,
          type: 'species',
          count: sp.count,
          cases: sp.cases,
          _x: 0,
          _y: 0
        }
        nodes.push(node)
        edges.push({ source: center, target: node })
      })

      const w = this._canvasWidth
      const h = this._canvasHeight
      const cx = w / 2
      const cy = h / 2
      center._x = cx
      center._y = cy
      radialLayoutRings(nodes.slice(1), cx, cy, Math.max(Math.min(cx, cy) - 45, 80))

      this._nodes = nodes
      this._edges = edges
      this.setData({
        graphStats: { nodeCount: nodes.length - 1, relationCount: edges.length },
        loading: false
      })

      this.fitGraph()
      this.renderGraph()
    } catch (e) {
      this.setData({ loading: false })
    }
  },

  // 单案例图谱：案例在中心，症状/原因/措施/效果环绕排列
  async loadSingleCaseGraph() {
    if (!this._ctx) return
    const cases = this.data.cases
    const idx = this.data.casePickerIndex
    if (!cases.length || idx >= cases.length) {
      this.setData({ graphStats: { nodeCount: 0, relationCount: 0 } })
      this._nodes = []
      this._edges = []
      this.renderGraph()
      return
    }

    this.setData({ loading: true })
    try {
      const caseId = cases[idx].caseId
      const detail = await api.getCaseDetail(caseId)

      const nodeMap = new Map()
      const edges = []

      const caseNode = {
        id: 'case:' + caseId,
        name: detail.caseName || detail.caseCode || '案例',
        type: 'case',
        _x: 0,
        _y: 0
      }
      nodeMap.set(caseNode.id, caseNode)

      function addNodes(items, type) {
        if (!items) return
        const arr = Array.isArray(items) ? items : []
        arr.forEach(item => {
          const name = item.symptomName || item.causeName || item.measureName
            || item.effectDesc || item.environmentDesc || item.name || ''
          if (!name) return
          const id = type + ':' + name + '_' + (item.id || Math.random())
          if (nodeMap.has(id)) return
          const node = { id, name, type, _x: 0, _y: 0 }
          nodeMap.set(id, node)
          edges.push({ source: caseNode, target: node })
        })
      }

      addNodes(detail.symptoms, 'symptom')
      addNodes(detail.causes, 'cause')
      addNodes(detail.measures, 'measure')
      addNodes(detail.effects, 'effect')
      addNodes(detail.environments, 'environment')

      if (detail.treeSpecies) {
        const spNode = {
          id: 'species:' + detail.treeSpecies,
          name: detail.treeSpecies + (detail.treeVariety ? ' (' + detail.treeVariety + ')' : ''),
          type: 'species',
          _x: 0,
          _y: 0
        }
        nodeMap.set(spNode.id, spNode)
        edges.push({ source: caseNode, target: spNode })
      }

      const nodes = Array.from(nodeMap.values())
      const w = this._canvasWidth
      const h = this._canvasHeight
      caseNode._x = w / 2
      caseNode._y = h / 2
      radialLayoutRings(
        nodes.filter(n => n.type !== 'case'),
        w / 2,
        h / 2,
        Math.max(Math.min(w, h) / 2 - 55, 70)
      )

      this._nodes = nodes
      this._edges = edges
      this.setData({
        graphStats: { nodeCount: nodes.length, relationCount: edges.length },
        loading: false
      })

      this.fitGraph()
      this.renderGraph()
    } catch (e) {
      this.setData({ loading: false })
    }
  },

  // 渲染图谱
  renderGraph() {
    const ctx = this._ctx
    const w = this._canvasWidth
    const h = this._canvasHeight
    if (!ctx || !w || !h) return

    const nodes = this._nodes
    const edges = this._edges
    const ox = this._offsetX
    const oy = this._offsetY
    const s = this._scale

    if (nodes.length === 0) {
      ctx.clearRect(0, 0, w, h)
      return
    }

    ctx.clearRect(0, 0, w, h)

    // 边
    ctx.lineWidth = 1
    ctx.strokeStyle = 'rgba(150,165,180,0.45)'
    edges.forEach(e => {
      const x1 = e.source._x * s + ox
      const y1 = e.source._y * s + oy
      const x2 = e.target._x * s + ox
      const y2 = e.target._y * s + oy
      if (x1 < -100 || x1 > w + 100 || y1 < -100 || y1 > h + 100) return
      if (x2 < -100 || x2 > w + 100 || y2 < -100 || y2 > h + 100) return
      ctx.beginPath()
      ctx.moveTo(x1, y1)
      ctx.lineTo(x2, y2)
      ctx.stroke()
    })

    // 节点
    nodes.forEach(n => {
      const x = n._x * s + ox
      const y = n._y * s + oy
      if (x < -80 || x > w + 80 || y < -80 || y > h + 80) return

      let r = 13
      if (n.type === 'center') r = 22
      else if (n.type === 'case') r = 16
      else if (n.type === 'species') r = speciesRadius(n.count)

      const color = COLORS[n.type] || '#999'

      // 阴影
      ctx.beginPath()
      ctx.arc(x + 1, y + 1, r, 0, Math.PI * 2)
      ctx.fillStyle = 'rgba(0,0,0,0.15)'
      ctx.fill()

      // 主体
      ctx.beginPath()
      ctx.arc(x, y, r, 0, Math.PI * 2)
      ctx.fillStyle = color
      ctx.fill()

      // 边框
      ctx.strokeStyle = '#fff'
      ctx.lineWidth = 2
      ctx.stroke()

      // 标签（白色底块 + 文字，确保即使相邻也不会糊成一团）
      const isBig = n.type === 'species' || n.type === 'center'
      ctx.font = isBig ? '11px sans-serif' : '10px sans-serif'
      ctx.textAlign = 'center'
      ctx.textBaseline = 'top'
      const maxLen = isBig ? 5 : 6
      const label = n.name.length > maxLen ? n.name.slice(0, maxLen) + '..' : n.name
      const labelW = ctx.measureText(label).width
      ctx.fillStyle = 'rgba(255,255,255,0.92)'
      ctx.fillRect(x - labelW / 2 - 3, y + r + 3, labelW + 6, isBig ? 15 : 14)
      ctx.fillStyle = '#333'
      ctx.fillText(label, x, y + r + 4)

      // 树种节点显示案例数（放大后才显示，避免小字号时挤在一起）
      if (n.type === 'species' && s >= 0.8) {
        const countText = n.count + ' 个案例'
        ctx.font = '9px sans-serif'
        const cw = ctx.measureText(countText).width
        ctx.fillStyle = 'rgba(255,255,255,0.92)'
        ctx.fillRect(x - cw / 2 - 3, y + r + 17, cw + 6, 13)
        ctx.fillStyle = '#8a9c90'
        ctx.fillText(countText, x, y + r + 18)
      }
    })
  },

  // 触摸交互
  onTouchStart(e) {
    const t = e.touches[0]
    this._touchStartX = t.x
    this._touchStartY = t.y
    this._touchOffsetX = this._offsetX
    this._touchOffsetY = this._offsetY

    if (e.touches.length === 2) {
      const t2 = e.touches[1]
      this._pinchStartDist = Math.hypot(t2.x - t.x, t2.y - t.y)
      this._pinchStartScale = this._scale
    }
  },

  onTouchMove(e) {
    if (e.touches.length === 2) {
      // 双指缩放
      const t1 = e.touches[0], t2 = e.touches[1]
      const dist = Math.hypot(t2.x - t1.x, t2.y - t1.y)
      if (this._pinchStartDist) {
        const newScale = Math.max(0.3, Math.min(3, this._pinchStartScale * (dist / this._pinchStartDist)))
        this._scale = newScale
        this.renderGraph()
      }
      return
    }

    if (e.touches.length === 1) {
      const t = e.touches[0]
      this._offsetX = this._touchOffsetX + (t.x - this._touchStartX)
      this._offsetY = this._touchOffsetY + (t.y - this._touchStartY)
      this.renderGraph()
    }
  },

  onTouchEnd() {
    this._pinchStartDist = null
  },

  // 点击节点
  onCanvasTap(e) {
    const x = e.detail.x
    const y = e.detail.y

    const nodes = this._nodes
    for (let i = nodes.length - 1; i >= 0; i--) {
      const n = nodes[i]
      const nx = n._x * this._scale + this._offsetX
      const ny = n._y * this._scale + this._offsetY
      let r = 13
      if (n.type === 'center') r = 26
      else if (n.type === 'case') r = 20
      else if (n.type === 'species') r = speciesRadius(n.count) + 4
      const dist = Math.hypot(x - nx, y - ny)
      if (dist < r) {
        if (n.type === 'case') {
          const caseId = n.id.replace('case:', '')
          wx.navigateTo({ url: '/pages/case-detail/case-detail?id=' + caseId })
        } else if (n.type === 'species') {
          if (n.cases && n.cases.length) {
            wx.navigateTo({ url: '/pages/case-list/case-list?treeSpecies=' + encodeURIComponent(n.name) })
          } else {
            wx.showToast({ title: '请点击具体树种查看案例', icon: 'none' })
          }
        } else if (n.type !== 'center') {
          // 点击非案例节点 -> 触发知识检索
          this.setData({ searchKeyword: n.name })
          this.onSearch()
        }
        return
      }
    }
  },

  // === 知识检索 ===
  onSearchInput(e) {
    this.setData({ searchKeyword: e.detail.value })
  },

  async onSearch() {
    const keyword = this.data.searchKeyword.trim()
    if (!keyword) return

    this.setData({ loading: true })
    try {
      // 从已有案例数据中检索
      let cases = this.data.cases
      if (cases.length === 0) {
        const res = await api.getCaseList({ page: 1, size: 200 })
        cases = res.records || []
        this.setData({ cases, caseNameList: cases.map(c => c.caseName || c.caseCode) })
      }

      const kw = keyword.toLowerCase()
      const results = []

      cases.forEach(c => {
        let score = 0
        const searchFields = [
          c.caseName, c.caseCode, c.treeSpecies, c.treeVariety,
          c.summary, c.diagnosisDesc, c.healthStatus, c.region,
          c.specificLocation, c.effectDesc
        ]
        searchFields.forEach(f => {
          if (f && f.toLowerCase().includes(kw)) score += 1
        })

        // 子表数据搜索
        const subArrays = [
          { arr: c.symptoms, fields: ['symptomName', 'symptomDesc'] },
          { arr: c.causes, fields: ['causeName', 'causeDesc'] },
          { arr: c.measures, fields: ['measureName', 'measureDesc'] },
          { arr: c.effects, fields: ['effectDesc'] }
        ]
        subArrays.forEach(({ arr, fields }) => {
          if (arr && Array.isArray(arr)) {
            arr.forEach(item => {
              fields.forEach(f => {
                if (item[f] && item[f].toLowerCase().includes(kw)) score += 1.5
              })
            })
          }
        })

        if (score > 0) {
          results.push({ ...c, score: Math.round(score * 10) / 10 })
        }
      })

      results.sort((a, b) => b.score - a.score)
      this.setData({ searchResults: results.slice(0, 20), loading: false })
    } catch (e) {
      this.setData({ loading: false })
    }
  },

  onTapSearchResult(e) {
    const caseId = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/case-detail/case-detail?id=' + caseId })
  },

  onClearSearch() {
    this.setData({ searchResults: [], searchKeyword: '' })
  }
})
