// pages/graph/graph.js
const api = require('../../utils/api')

// 节点配色
const COLORS = {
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

// 简单力导向布局
function forceLayout(nodes, edges, width, height, iterations) {
  const area = width * height
  const k = Math.sqrt(area / nodes.length) * 0.35
  const maxIter = iterations || 100
  const temp0 = Math.min(width, height) * 0.1

  // 初始化随机位置
  nodes.forEach(n => {
    if (!n._x) { n._x = width / 2 + (Math.random() - 0.5) * width * 0.6 }
    if (!n._y) { n._y = height / 2 + (Math.random() - 0.5) * height * 0.6 }
    n._vx = 0
    n._vy = 0
  })

  for (let iter = 0; iter < maxIter; iter++) {
    const temp = temp0 * (1 - iter / maxIter)
    
    // 斥力：每对节点
    for (let i = 0; i < nodes.length; i++) {
      for (let j = i + 1; j < nodes.length; j++) {
        const dx = nodes[i]._x - nodes[j]._x
        const dy = nodes[i]._y - nodes[j]._y
        let dist = Math.sqrt(dx * dx + dy * dy)
        if (dist < 1) dist = 1
        const force = (k * k) / dist
        const fx = (dx / dist) * force
        const fy = (dy / dist) * force
        nodes[i]._vx += fx
        nodes[i]._vy += fy
        nodes[j]._vx -= fx
        nodes[j]._vy -= fy
      }
    }

    // 引力：每条边
    edges.forEach(e => {
      const dx = e.source._x - e.target._x
      const dy = e.source._y - e.target._y
      let dist = Math.sqrt(dx * dx + dy * dy)
      if (dist < 1) dist = 1
      const force = (dist * dist) / k
      const fx = (dx / dist) * force * 0.3
      const fy = (dy / dist) * force * 0.3
      e.source._vx -= fx
      e.source._vy -= fy
      e.target._vx += fx
      e.target._vy += fy
    })

    // 应用速度
    nodes.forEach(n => {
      const speed = Math.sqrt(n._vx * n._vx + n._vy * n._vy)
      if (speed > temp) {
        n._vx = (n._vx / speed) * temp
        n._vy = (n._vy / speed) * temp
      }
      n._x += n._vx
      n._y += n._vy
      // 边界限制
      n._x = Math.max(30, Math.min(width - 30, n._x))
      n._y = Math.max(30, Math.min(height - 30, n._y))
      n._vx *= 0.85
      n._vy *= 0.85
    })
  }
}

Page({
  data: {
    graphType: 'global',
    cases: [],
    caseNameList: [],
    casePickerIndex: 0,
    searchKeyword: '',
    searchResults: [],
    legend: [
      { type: 'case', label: '案例', color: COLORS.case },
      { type: 'species', label: '树种', color: COLORS.species },
      { type: 'symptom', label: '症状', color: COLORS.symptom },
      { type: 'cause', label: '原因', color: COLORS.cause },
      { type: 'measure', label: '措施', color: COLORS.measure },
      { type: 'effect', label: '效果', color: COLORS.effect }
    ],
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
    this.setData({ graphType: type, searchResults: [] })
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

  // 全局图谱
  async loadGlobalGraph() {
    if (!this._ctx) return
    this.setData({ loading: true })
    try {
      const res = await api.getCaseList({ page: 1, size: 200 })
      const cases = res.records || []
      
      const nodeMap = new Map()
      const edges = []

      function getOrCreateNode(id, name, type) {
        const key = type + ':' + name
        if (nodeMap.has(key)) return nodeMap.get(key)
        const node = { id: key, name: name, type: type, _x: 0, _y: 0 }
        nodeMap.set(key, node)
        return node
      }

      // 为每个案例创建节点和关系
      cases.forEach(c => {
        const caseNode = getOrCreateNode(c.caseId, c.caseName || c.caseCode, 'case')
        
        if (c.treeSpecies) {
          const spNode = getOrCreateNode(null, c.treeSpecies, 'species')
          edges.push({ source: caseNode, target: spNode })
        }
        
        // 如果有详情数据，构建更多关系
        if (c.symptoms) {
          (Array.isArray(c.symptoms) ? c.symptoms : []).forEach(s => {
            const sNode = getOrCreateNode(null, s.symptomName || s.name, 'symptom')
            edges.push({ source: caseNode, target: sNode })
          })
        }
        if (c.causes) {
          (Array.isArray(c.causes) ? c.causes : []).forEach(ca => {
            const caNode = getOrCreateNode(null, ca.causeName || ca.name, 'cause')
            edges.push({ source: caseNode, target: caNode })
          })
        }
        if (c.measures) {
          (Array.isArray(c.measures) ? c.measures : []).forEach(m => {
            const mNode = getOrCreateNode(null, m.measureName || m.name, 'measure')
            edges.push({ source: caseNode, target: mNode })
          })
        }
        if (c.effects) {
          (Array.isArray(c.effects) ? c.effects : []).forEach(ef => {
            const efNode = getOrCreateNode(null, ef.effectDesc || ef.name || '效果', 'effect')
            edges.push({ source: caseNode, target: efNode })
          })
        }
      })

      const nodes = Array.from(nodeMap.values())
      this._nodes = nodes
      this._edges = edges
      this._offsetX = 0
      this._offsetY = 0
      this._scale = 1

      this.setData({
        graphStats: { nodeCount: nodes.length, relationCount: edges.length },
        loading: false
      })

      this.renderGraph()
    } catch (e) {
      this.setData({ loading: false })
    }
  },

  // 单案例图谱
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
        _x: 0, _y: 0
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
          _x: 0, _y: 0
        }
        nodeMap.set(spNode.id, spNode)
        edges.push({ source: caseNode, target: spNode })
      }

      const nodes = Array.from(nodeMap.values())
      this._nodes = nodes
      this._edges = edges
      this._offsetX = 0
      this._offsetY = 0
      this._scale = 1

      this.setData({
        graphStats: { nodeCount: nodes.length, relationCount: edges.length },
        loading: false
      })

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

    // 力布局
    forceLayout(nodes, edges, w * 1.5, h * 1.5, 80)

    // 绘制
    ctx.clearRect(0, 0, w, h)

    // 边
    ctx.lineWidth = 1.2
    ctx.strokeStyle = 'rgba(180,190,200,0.5)'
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
      if (x < -60 || x > w + 60 || y < -60 || y > h + 60) return

      const color = COLORS[n.type] || '#999'
      const r = n.type === 'case' ? 16 : 11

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

      // 标签
      ctx.fillStyle = '#333'
      ctx.font = '10px sans-serif'
      ctx.textAlign = 'center'
      ctx.textBaseline = 'top'
      const label = n.name.length > 5 ? n.name.slice(0, 5) + '..' : n.name
      ctx.fillText(label, x, y + r + 4)
    })

    // 动画循环（让布局继续收敛）
    if (this._animTimer) clearTimeout(this._animTimer)
    this._animTimer = setTimeout(() => this.renderGraph(), 300)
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
      const r = n.type === 'case' ? 18 : 13
      const dist = Math.hypot(x - nx, y - ny)
      if (dist < r) {
        if (n.type === 'case') {
          const caseId = n.id.replace('case:', '')
          wx.navigateTo({ url: '/pages/case-detail/case-detail?id=' + caseId })
        } else {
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
