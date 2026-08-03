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
              wx.showToast({ title: data.message || data.msg || '请求失败', icon: 'none' })
              reject(data)
            }
          } else {
            resolve(data)
          }
        } else if (res.statusCode === 401) {
          wx.showToast({ title: '登录已过期，请重新登录', icon: 'none' })
          wx.removeStorageSync('admin_token')
          wx.removeStorageSync('admin_info')
          wx.navigateTo({ url: '/pages/admin-login/admin-login' })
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
      current: params.page || params.current || 1,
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
    url: '/graph/knowledge-search',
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
  return config.imageBaseUrl + encodeURIComponent(relativePath)
}

/**
 * 上传文件
 */
function uploadFile(filePath) {
  return new Promise((resolve, reject) => {
    const token = wx.getStorageSync('admin_token')
    wx.uploadFile({
      url: config.apiBaseUrl + '/file/upload',
      filePath: filePath,
      name: 'file',
      header: {
        'Authorization': 'Bearer ' + token
      },
      success(res) {
        try {
          const data = JSON.parse(res.data)
          if (data.code === 200 || data.code === 0) {
            resolve(data.data !== undefined ? data.data : data)
          } else {
            wx.showToast({ title: data.message || '上传失败', icon: 'none' })
            reject(data)
          }
        } catch (e) {
          resolve(res.data)
        }
      },
      fail(err) {
        wx.showToast({ title: '上传失败', icon: 'none' })
        reject(err)
      }
    })
  })
}

// ==================== 管理端接口 ====================

/**
 * 管理员登录
 */
function adminLogin(username, password) {
  return request({
    url: '/admin/auth/login',
    method: 'POST',
    data: { username, password }
  })
}

/**
 * 获取当前管理员信息
 */
function getAdminInfo() {
  return request({
    url: '/admin/auth/me',
    header: getAuthHeader()
  })
}

/**
 * 管理员退出
 */
function adminLogout() {
  return request({
    url: '/admin/auth/logout',
    method: 'POST',
    header: getAuthHeader()
  })
}

/**
 * 获取管理端案例列表
 */
function getAdminCaseList(params = {}) {
  return request({
    url: '/admin/cases',
    data: {
      page: params.page || 1,
      size: params.size || config.pageSize,
      keyword: params.keyword || '',
      dataStatus: params.dataStatus || '',
      treeSpecies: params.treeSpecies || ''
    },
    header: getAuthHeader()
  })
}

/**
 * 获取管理端案例详情
 */
function getAdminCaseDetail(caseId) {
  return request({
    url: '/admin/cases/' + caseId,
    header: getAuthHeader()
  })
}

/**
 * 新增案例
 */
function createCase(data) {
  return request({
    url: '/admin/cases',
    method: 'POST',
    data: data,
    header: getAuthHeader()
  })
}

/**
 * 更新案例
 */
function updateCase(caseId, data) {
  return request({
    url: '/admin/cases/' + caseId,
    method: 'PUT',
    data: data,
    header: getAuthHeader()
  })
}

/**
 * 删除案例
 */
function deleteCase(caseId) {
  return request({
    url: '/admin/cases/' + caseId,
    method: 'DELETE',
    header: getAuthHeader()
  })
}

/**
 * 更新案例状态
 */
function updateCaseStatus(caseId, status) {
  return request({
    url: '/admin/cases/' + caseId + '/status',
    method: 'PUT',
    data: { dataStatus: status },
    header: getAuthHeader()
  })
}

/**
 * 获取案例子表数据
 */
function getCaseSubTables(caseId) {
  return request({
    url: '/admin/cases/' + caseId + '/sub-tables',
    header: getAuthHeader()
  })
}

/**
 * 更新子表数据（症状/原因/措施/效果等）
 */
function updateSubTable(caseId, tableType, data) {
  return request({
    url: '/admin/cases/' + caseId + '/' + tableType,
    method: 'PUT',
    data: data,
    header: getAuthHeader()
  })
}

/**
 * 同步案例到知识图谱
 */
function syncCaseToGraph(caseId) {
  return request({
    url: '/admin/cases/' + caseId + '/sync-graph',
    method: 'POST',
    header: getAuthHeader()
  })
}

/**
 * 批量同步到知识图谱
 */
function batchSyncToGraph(caseIds) {
  return request({
    url: '/admin/cases/batch-sync-graph',
    method: 'POST',
    data: { caseIds },
    header: getAuthHeader()
  })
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

// ==================== AI诊断与养护跟踪 ====================

function getAiStatus() {
  return request({ url: '/ai/status' })
}

function diagnoseTreeText(data) {
  return request({
    url: '/ai/diagnosis/text',
    method: 'POST',
    data: data
  })
}

function diagnoseTreeImage(filePath, fields = {}) {
  return new Promise((resolve, reject) => {
    wx.uploadFile({
      url: config.apiBaseUrl + '/ai/diagnosis',
      filePath: filePath,
      name: 'image',
      formData: fields,
      success(res) {
        try {
          const body = JSON.parse(res.data)
          if (res.statusCode === 200 && (body.code === 200 || body.code === 0)) {
            resolve(body.data)
          } else {
            wx.showToast({ title: body.message || body.msg || '诊断失败', icon: 'none' })
            reject(body)
          }
        } catch (e) {
          reject(e)
        }
      },
      fail(err) {
        wx.showToast({ title: '图片上传失败', icon: 'none' })
        reject(err)
      }
    })
  })
}

function askKnowledge(question, treeSpecies = '', limit = 3) {
  return request({
    url: '/assistant/ask',
    method: 'POST',
    data: { question, treeSpecies, limit }
  })
}

function getMonitoringTrend(caseId) {
  return request({ url: '/cases/' + caseId + '/monitoring' })
}

function getAdminMonitoringRecords(caseId) {
  return request({
    url: '/admin/cases/' + caseId + '/monitoring-records',
    header: getAuthHeader()
  })
}

function createMonitoringRecord(caseId, data) {
  return request({
    url: '/admin/cases/' + caseId + '/monitoring-records',
    method: 'POST',
    data: data,
    header: getAuthHeader()
  })
}

// ==================== AI 辅助抽取 ====================

/**
 * 文本辅助抽取
 */
function assistExtract(text) {
  return request({
    url: '/admin/cases/assist-extract',
    method: 'POST',
    data: { text },
    header: getAuthHeader()
  })
}

/**
 * 文件辅助抽取
 */
function assistExtractFile(filePath) {
  return new Promise((resolve, reject) => {
    const token = wx.getStorageSync('admin_token')
    wx.uploadFile({
      url: config.apiBaseUrl + '/admin/cases/assist-extract-file',
      filePath: filePath,
      name: 'file',
      header: {
        'Authorization': 'Bearer ' + token
      },
      success(res) {
        try {
          const data = JSON.parse(res.data)
          if (data.code === 200 || data.code === 0) {
            resolve(data.data !== undefined ? data.data : data)
          } else {
            wx.showToast({ title: data.message || '抽取失败', icon: 'none' })
            reject(data)
          }
        } catch (e) {
          resolve(res.data)
        }
      },
      fail(err) {
        wx.showToast({ title: '上传失败', icon: 'none' })
        reject(err)
      }
    })
  })
}

// ==================== Excel 导入导出 ====================

/**
 * 下载案例导入模板
 */
function downloadImportTemplate() {
  return new Promise((resolve, reject) => {
    const token = wx.getStorageSync('admin_token')
    wx.downloadFile({
      url: config.apiBaseUrl + '/admin/cases/import-template',
      header: {
        'Authorization': 'Bearer ' + token
      },
      success(res) {
        if (res.statusCode === 200) {
          resolve(res.tempFilePath)
        } else {
          wx.showToast({ title: '下载模板失败', icon: 'none' })
          reject(res)
        }
      },
      fail(err) {
        wx.showToast({ title: '下载失败', icon: 'none' })
        reject(err)
      }
    })
  })
}

/**
 * 导入 Excel 案例数据
 */
function importCases(filePath, mode = 'skipDuplicate') {
  return new Promise((resolve, reject) => {
    const token = wx.getStorageSync('admin_token')
    wx.uploadFile({
      url: config.apiBaseUrl + '/admin/cases/import?mode=' + mode,
      filePath: filePath,
      name: 'file',
      header: {
        'Authorization': 'Bearer ' + token
      },
      success(res) {
        try {
          const data = JSON.parse(res.data)
          if (data.code === 200 || data.code === 0) {
            resolve(data.data !== undefined ? data.data : data)
          } else {
            wx.showToast({ title: data.message || '导入失败', icon: 'none' })
            reject(data)
          }
        } catch (e) {
          resolve(res.data)
        }
      },
      fail(err) {
        wx.showToast({ title: '导入失败', icon: 'none' })
        reject(err)
      }
    })
  })
}

// ==================== 工具函数 ====================

function getAuthHeader() {
  const token = wx.getStorageSync('admin_token')
  return token ? { 'Authorization': 'Bearer ' + token } : {}
}

/**
 * 检查管理员登录状态
 */
function checkAdminAuth() {
  const token = wx.getStorageSync('admin_token')
  if (!token) {
    wx.navigateTo({ url: '/pages/admin-login/admin-login' })
    return false
  }
  return true
}

module.exports = {
  request,
  getCaseList,
  getCaseDetail,
  getCaseStats,
  searchCaseKnowledge,
  getImageViewUrl,
  uploadFile,
  adminLogin,
  getAdminInfo,
  adminLogout,
  getAdminCaseList,
  getAdminCaseDetail,
  createCase,
  updateCase,
  deleteCase,
  updateCaseStatus,
  getCaseSubTables,
  updateSubTable,
  syncCaseToGraph,
  batchSyncToGraph,
  getCaseGraph,
  getGlobalGraph,
  getAiStatus,
  diagnoseTreeText,
  diagnoseTreeImage,
  askKnowledge,
  getMonitoringTrend,
  getAdminMonitoringRecords,
  createMonitoringRecord,
  assistExtract,
  assistExtractFile,
  downloadImportTemplate,
  importCases,
  checkAdminAuth
}
