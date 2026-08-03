// utils/config.js - 全局配置
// TODO: 部署后端后替换为你的 HTTPS API 地址
const config = {
  // 后端 API 基础地址
  // 本地开发：直接访问本机后端（需在开发者工具中勾选"不校验合法域名"，项目配置已默认关闭校验）
  // 真机调试：改成电脑局域网 IP，如 http://192.168.x.x:8080/api
  // 需要公网临时演示：可改用 ngrok 免费隧道地址
  apiBaseUrl: 'https://aqua-parameter-prelaw.ngrok-free.dev/api',

  // 图片预览基础地址
  imageBaseUrl: 'https://aqua-parameter-prelaw.ngrok-free.dev/api/file/view?path=',

  // 案例图片路径前缀
  caseImagePath: 'cases',

  // 分页默认大小
  pageSize: 10,

  // 树种分类
  treeCategories: [
    '常绿乔木', '落叶乔木', '常绿灌木', '落叶灌木',
    '藤本', '竹类', '棕榈类', '其他'
  ],

  // 健康状况
  healthStatuses: ['健康', '亚健康', '衰弱', '濒危', '已死亡'],

  // 衰弱等级
  weaknessLevels: [
    { value: 1, label: '一级（轻度）' },
    { value: 2, label: '二级（中度）' },
    { value: 3, label: '三级（重度）' },
    { value: 4, label: '四级（极重）' },
    { value: 5, label: '五级（濒死）' }
  ],

  // 案例状态
  dataStatuses: [
    { value: 'draft', label: '草稿', color: '#999' },
    { value: 'pending', label: '待审核', color: '#e6a23c' },
    { value: 'reviewed', label: '已审核', color: '#67c23a' },
    { value: 'rejected', label: '已驳回', color: '#f56c6c' }
  ],

  // 效果评估等级
  effectLevels: ['优', '良', '中', '差', '无效']
}

module.exports = config
