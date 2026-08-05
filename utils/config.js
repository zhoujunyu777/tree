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
  effectLevels: ['优', '良', '中', '差', '无效'],

  // ==================== 预警系统（新项目后端） ====================
  // 新项目 Spring Boot 后端地址（古树档案 / 预警 / 实时天气 / 风险评估）
  // 本地开发：http://localhost:9200（开发者工具已关闭域名校验）
  // 真机 / 公网演示：部署后改为 https 地址
  warningApiBaseUrl: 'http://localhost:9200',

  // 灾害类型中文名
  disasterNames: {
    WIND: '大风',
    RAIN: '暴雨',
    HEAT: '高温',
    THUNDER: '雷电',
    SNOW: '降雪',
    COLD: '低温',
    DRY: '干旱',
    MULTI: '综合预警'
  },

  // 预警等级配置（用于徽标与颜色）
  warningLevels: [
    { value: 'RED', label: '红色', color: '#d64541' },
    { value: 'ORANGE', label: '橙色', color: '#e07b39' },
    { value: 'YELLOW', label: '黄色', color: '#d9a13b' },
    { value: 'BLUE', label: '蓝色', color: '#3b82c4' },
    { value: 'NORMAL', label: '正常', color: '#8a9c90' }
  ],

  // 风险评估（单灾害模拟）类型选项
  disasterOptions: [
    { value: 'WIND', label: '大风', key: '风速', field: 'windSpeed', unit: 'km/h' },
    { value: 'RAIN', label: '暴雨', key: '1小时降雨量', field: 'precip', unit: 'mm' },
    { value: 'HEAT', label: '高温', key: '气温', field: 'temp', unit: '°C' },
    { value: 'COLD', label: '低温', key: '气温', field: 'temp', unit: '°C' },
    { value: 'THUNDER', label: '雷电', key: '天气现象', field: 'thunder' },
    { value: 'SNOW', label: '降雪', key: '天气现象', field: 'snow' }
  ],

  // 雷电 / 降雪快速选项
  thunderOptions: ['无', '雷阵雨', '强雷阵雨', '雷阵雨伴有冰雹'],
  snowOptions: ['无', '小雪', '中雪', '大雪', '暴雪']
}

module.exports = config
