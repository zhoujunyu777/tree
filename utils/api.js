// utils/api.js - API 请求封装
const config = require('./config')

/**
 * 通用请求方法
 */
function request(options) {
  return new Promise((resolve, reject) => {
    wx.request({
      url: config.apiBaseUrl + options.url,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        'Content-Type': 'application/json',
        'ngrok-skip-browser-warning': 'true',
        ...(options.header || {})
      },
      success(res) {
        if (res.statusCode === 200) {
          const data = res.data
          // 兼容 Spring Boot 统一返回格式 { code, data, message }
          if (data && data.code !== undefined) {
            if (data.code === 200 || data.code === 0) {
              resolve(data.data !== undefined ? data.data : data)
            } else {
              wx.showToast({ title: data.message || '请求失败', icon: 'none' })
              reject(data)
            }
          } else {
            resolve(data)
          }
        } else if (res.statusCode === 401) {
          wx.showToast({ title: '登录已过期，请重新登录', icon: 'none' })
          reject(res)
        } else {
          wx.showToast({ title: '服务器异常: ' + res.statusCode, icon: 'none' })
          reject(res)
        }
      },
      fail(err) {
        wx.showToast({ title: '网络连接失败', icon: 'none' })
        reject(err)
      }
    })
  })
}

// ==================== 游客端接口 ====================

/**
 * 获取已审核案例列表
 */
function getCaseList(params = {}) {
  return request({
    url: '/cases',
    data: {
      current: params.page || 1,
      size: params.size || config.pageSize,
      keyword: params.keyword || '',
      treeSpecies: params.treeSpecies || '',
      region: params.region || '',
      treeCategory: params.treeCategory || ''
    }
  })
}

/**
 * 获取案例详情
 */
function getCaseDetail(caseId) {
  return request({ url: '/cases/' + caseId })
}

/**
 * 获取案例统计信息
 */
function getCaseStats() {
  return request({ url: '/cases/stats' })
}

/**
 * 案例知识检索
 */
function searchCaseKnowledge(params) {
  return request({
    url: '/graph/search-cases',
    data: params
  })
}

// ==================== 文件接口 ====================

/**
 * 获取图片预览 URL
 */
function getImageViewUrl(relativePath) {
  if (!relativePath) return '/images/placeholder.png'
  // 如果已经是完整 URL 则直接返回
  if (relativePath.startsWith('http')) return relativePath
  // 数据库里存的路径带前导斜杠，后端 /file/view 需要相对路径，统一去掉
  return config.imageBaseUrl + encodeURIComponent(relativePath.replace(/^\/+/, ''))
}

// ==================== 图谱接口 ====================

/**
 * 获取单案例图谱
 */
function getCaseGraph(caseId) {
  return request({ url: '/graph/case/' + caseId })
}

/**
 * 获取全局图谱概览
 */
function getGlobalGraph() {
  return request({ url: '/graph/global' })
}

module.exports = {
  request,
  getCaseList,
  getCaseDetail,
  getCaseStats,
  searchCaseKnowledge,
  getImageViewUrl,
  getCaseGraph,
  getGlobalGraph
}
