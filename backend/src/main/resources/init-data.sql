-- ============================================================
-- H2 初始化脚本（MySQL兼容模式）
-- 名木古树养护救治案例库平台
-- ============================================================

-- case_info: 案例主表
CREATE TABLE IF NOT EXISTS case_info (
  case_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  case_code VARCHAR(100),
  case_name VARCHAR(500) NOT NULL,
  tree_species VARCHAR(200),
  tree_variety VARCHAR(200),
  tree_category VARCHAR(200),
  region VARCHAR(200),
  specific_location VARCHAR(500),
  site_type VARCHAR(100),
  source_type VARCHAR(100),
  source_name VARCHAR(500),
  source_page VARCHAR(500),
  summary TEXT,
  health_status VARCHAR(100),
  weakness_level INT DEFAULT 1,
  weakness_level_basis TEXT,
  diagnosis_desc TEXT,
  effect_desc TEXT,
  effect_level VARCHAR(100),
  observation_period VARCHAR(200),
  raw_text TEXT,
  data_status VARCHAR(50) DEFAULT 'pending',
  graph_sync_status INT DEFAULT 0,
  graph_sync_time TIMESTAMP NULL,
  graph_node_count INT DEFAULT 0,
  graph_relation_count INT DEFAULT 0,
  graph_sync_message VARCHAR(500),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- case_tree_profile: 树体档案表
CREATE TABLE IF NOT EXISTS case_tree_profile (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  case_id BIGINT NOT NULL,
  tree_age VARCHAR(100),
  planting_time VARCHAR(100),
  tree_height VARCHAR(100),
  dbh VARCHAR(100),
  ground_diameter VARCHAR(100),
  crown_width VARCHAR(100),
  growth_status VARCHAR(100),
  growth_status_basis TEXT,
  preservation_grade VARCHAR(100),
  remark TEXT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- case_symptom: 症状表
CREATE TABLE IF NOT EXISTS case_symptom (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  case_id BIGINT NOT NULL,
  symptom_part VARCHAR(200),
  symptom_type VARCHAR(200),
  symptom_desc TEXT,
  severity_level VARCHAR(100),
  symptom_stage VARCHAR(100),
  is_primary_symptom BOOLEAN DEFAULT FALSE,
  normalized_name VARCHAR(200),
  symptom_basis TEXT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- case_cause: 衰弱原因表
CREATE TABLE IF NOT EXISTS case_cause (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  case_id BIGINT NOT NULL,
  cause_type VARCHAR(200),
  cause_name VARCHAR(500),
  cause_desc TEXT,
  is_primary BOOLEAN DEFAULT FALSE,
  evidence_desc TEXT,
  normalized_name VARCHAR(200),
  cause_basis TEXT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- case_measure: 养护措施表
CREATE TABLE IF NOT EXISTS case_measure (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  case_id BIGINT NOT NULL,
  measure_type VARCHAR(200),
  measure_name VARCHAR(500),
  target_part VARCHAR(200),
  measure_desc TEXT,
  measure_purpose TEXT,
  execution_time VARCHAR(200),
  execution_cycle VARCHAR(200),
  measure_order INT DEFAULT 0,
  normalized_name VARCHAR(200),
  measure_basis TEXT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- case_effect: 效果评估表
CREATE TABLE IF NOT EXISTS case_effect (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  case_id BIGINT NOT NULL,
  effect_type VARCHAR(200),
  effect_desc TEXT,
  effect_level VARCHAR(100),
  observation_time VARCHAR(200),
  evaluation_basis TEXT,
  normalized_name VARCHAR(200),
  effect_basis TEXT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- case_environment: 生境信息表
CREATE TABLE IF NOT EXISTS case_environment (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  case_id BIGINT NOT NULL,
  site_condition TEXT,
  soil_condition TEXT,
  moisture_condition TEXT,
  light_condition TEXT,
  ventilation_condition TEXT,
  temperature_condition TEXT,
  human_disturbance TEXT,
  surrounding_desc TEXT,
  environment_diagnosis TEXT,
  environment_tags VARCHAR(500),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- case_image: 图片表
CREATE TABLE IF NOT EXISTS case_image (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  case_id BIGINT NOT NULL,
  image_path VARCHAR(500),
  image_title VARCHAR(200),
  image_desc TEXT,
  image_type VARCHAR(100),
  image_source_type VARCHAR(100),
  related_part VARCHAR(200),
  related_stage VARCHAR(200),
  related_entity_type VARCHAR(200),
  related_entity_name VARCHAR(500),
  source_page VARCHAR(500),
  sort_order INT DEFAULT 0,
  image_basis TEXT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- case_entity_relation: 图谱映射表
CREATE TABLE IF NOT EXISTS case_entity_relation (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  case_id BIGINT NOT NULL,
  source_entity_type VARCHAR(200),
  source_entity_name VARCHAR(500),
  relation_type VARCHAR(200),
  target_entity_type VARCHAR(200),
  target_entity_name VARCHAR(500),
  source_text TEXT,
  relation_basis TEXT,
  is_verified BOOLEAN DEFAULT FALSE,
  confidence_level VARCHAR(100),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- tree_monitoring_record: 古树巡查与养护跟踪记录
CREATE TABLE IF NOT EXISTS tree_monitoring_record (
  record_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  case_id BIGINT NOT NULL,
  observed_at TIMESTAMP NOT NULL,
  health_score INT,
  growth_status VARCHAR(100),
  crown_condition VARCHAR(500),
  soil_condition VARCHAR(500),
  pest_condition VARCHAR(500),
  moisture_level VARCHAR(100),
  risk_level VARCHAR(50),
  action_taken TEXT,
  next_inspection_at TIMESTAMP NULL,
  operator_name VARCHAR(100),
  image_paths TEXT,
  notes TEXT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_monitoring_case_time
ON tree_monitoring_record(case_id, observed_at);

-- 插入示例数据：一棵古树的养护案例
INSERT INTO case_info (case_code, case_name, tree_species, tree_variety, tree_category, region, specific_location, site_type, source_type, summary, health_status, weakness_level, weakness_level_basis, diagnosis_desc, effect_desc, effect_level, data_status)
SELECT 'CASE-2025-001', '北京中山公园千年古柏复壮案例', '侧柏', '古侧柏', '古树名木', '华北地区', '北京市东城区中山公园', '城市公园', '养护档案', '该古柏树龄约1000年，因土壤板结、根系受损、病虫害等原因出现枝叶稀疏、顶梢枯萎等症状。通过土壤改良、根系复壮、病虫害防治等综合措施，树木健康状况明显改善。', '已恢复', 3, '枝叶稀疏、顶梢枯萎、土壤板结严重', '土壤板结导致根系呼吸受阻，白蚁危害加速衰弱', '经过两年综合养护，新梢生长量增加40%，叶色恢复正常', '显著改善', 'reviewed'
WHERE NOT EXISTS (SELECT 1 FROM case_info WHERE case_code = 'CASE-2025-001');

-- 插入第二条例数据
INSERT INTO case_info (case_code, case_name, tree_species, tree_variety, tree_category, region, specific_location, site_type, source_type, summary, health_status, weakness_level, weakness_level_basis, diagnosis_desc, effect_desc, effect_level, data_status)
SELECT 'CASE-2025-002', '杭州西湖古樟树救治案例', '香樟', '古樟树', '古树名木', '华东地区', '浙江省杭州市西湖景区', '景区', '养护档案', '树龄约800年的古樟树因台风导致主枝劈裂，同时遭受樟巢螟危害。通过伤口处理、支撑加固和虫害防治，古树成功存活。', '已恢复', 4, '主枝劈裂严重，虫害面积广', '台风机械损伤合并病虫害导致树木濒危', '加固支撑后树体稳定，伤口愈合良好，虫害已控制', '显著改善', 'reviewed'
WHERE NOT EXISTS (SELECT 1 FROM case_info WHERE case_code = 'CASE-2025-002');

-- 插入第三条例数据
INSERT INTO case_info (case_code, case_name, tree_species, tree_variety, tree_category, region, specific_location, site_type, source_type, summary, health_status, weakness_level, effect_desc, effect_level, data_status)
SELECT 'CASE-2025-003', '成都杜甫草堂古银杏养护', '银杏', '古银杏', '古树名木', '西南地区', '四川省成都市青羊区', '文化景区', '养护日志', '树龄约500年古银杏，因路面硬化导致根系生长空间受限，树势逐年衰退。通过破除硬化和扩大树池等措施改善生长环境。', '待恢复', 3, '破除硬化后树势有所恢复，需持续观察', '部分改善', 'reviewed'
WHERE NOT EXISTS (SELECT 1 FROM case_info WHERE case_code = 'CASE-2025-003');

-- 示例树体档案
INSERT INTO case_tree_profile (case_id, tree_age, planting_time, tree_height, dbh, ground_diameter, crown_width, growth_status, preservation_grade, remark)
SELECT c.case_id, '约1000年', '宋代', '18.5m', '1.2m', '1.5m', '12m×10m', '复壮后恢复良好', '一级保护', '北京中山公园镇园之宝'
FROM case_info c WHERE c.case_code = 'CASE-2025-001'
AND NOT EXISTS (SELECT 1 FROM case_tree_profile WHERE case_id = (SELECT case_id FROM case_info WHERE case_code = 'CASE-2025-001'));

INSERT INTO case_tree_profile (case_id, tree_age, planting_time, tree_height, dbh, crown_width, growth_status, preservation_grade, remark)
SELECT c.case_id, '约800年', '南宋', '22m', '1.8m', '18m×16m', '已完成加固', '一级保护', '西湖十景之一'
FROM case_info c WHERE c.case_code = 'CASE-2025-002'
AND NOT EXISTS (SELECT 1 FROM case_tree_profile WHERE case_id = (SELECT case_id FROM case_info WHERE case_code = 'CASE-2025-002'));

-- 示例症状数据
INSERT INTO case_symptom (case_id, symptom_part, symptom_type, symptom_desc, severity_level, symptom_stage, is_primary_symptom, normalized_name)
SELECT c.case_id, '树冠', '枝叶稀疏', '顶部枝条大量枯死，叶片密度仅为正常状态的30%', '重度', '晚期', TRUE, '枝叶稀疏'
FROM case_info c WHERE c.case_code = 'CASE-2025-001'
AND NOT EXISTS (SELECT 1 FROM case_symptom WHERE case_id = (SELECT case_id FROM case_info WHERE case_code = 'CASE-2025-001') AND symptom_desc LIKE '%顶%');

INSERT INTO case_symptom (case_id, symptom_part, symptom_type, symptom_desc, severity_level, symptom_stage, is_primary_symptom, normalized_name)
SELECT c.case_id, '主干', '树皮开裂', '主干基部树皮纵向开裂，长度约80cm', '中度', '中期', FALSE, '树皮开裂'
FROM case_info c WHERE c.case_code = 'CASE-2025-001'
AND NOT EXISTS (SELECT 1 FROM case_symptom WHERE case_id = (SELECT case_id FROM case_info WHERE case_code = 'CASE-2025-001') AND symptom_desc LIKE '%树皮%');

-- 示例衰弱原因
INSERT INTO case_cause (case_id, cause_type, cause_name, cause_desc, is_primary, normalized_name)
SELECT c.case_id, '土壤问题', '土壤板结', '游客长期踩踏导致根系分布区土壤严重板结，容重达1.6g/cm³', TRUE, '土壤板结'
FROM case_info c WHERE c.case_code = 'CASE-2025-001'
AND NOT EXISTS (SELECT 1 FROM case_cause WHERE case_id = (SELECT case_id FROM case_info WHERE case_code = 'CASE-2025-001'));

INSERT INTO case_cause (case_id, cause_type, cause_name, cause_desc, is_primary, normalized_name)
SELECT c.case_id, '病虫害', '白蚁危害', '树干基部发现白蚁活动痕迹，木质部局部蛀空', FALSE, '白蚁危害'
FROM case_info c WHERE c.case_code = 'CASE-2025-001'
AND NOT EXISTS (SELECT 1 FROM case_cause WHERE case_id = (SELECT case_id FROM case_info WHERE case_code = 'CASE-2025-001') AND cause_name = '白蚁危害');

-- 示例养护措施
INSERT INTO case_measure (case_id, measure_type, measure_name, target_part, measure_desc, measure_purpose, execution_time, execution_cycle, measure_order, normalized_name)
SELECT c.case_id, '土壤改良', '根系区松土换土', '根系分布区', '以树干为中心半径3m范围内去除表层板结土壤20cm，回填腐殖土与有机肥混合物', '改善根系呼吸环境', '2024年3月', '一次性', 1, '松土换土'
FROM case_info c WHERE c.case_code = 'CASE-2025-001'
AND NOT EXISTS (SELECT 1 FROM case_measure WHERE case_id = (SELECT case_id FROM case_info WHERE case_code = 'CASE-2025-001') AND measure_name = '根系区松土换土');

INSERT INTO case_measure (case_id, measure_type, measure_name, target_part, measure_desc, measure_purpose, execution_time, execution_cycle, measure_order, normalized_name)
SELECT c.case_id, '病虫害防治', '白蚁诱杀处理', '树干基部', '在树干周围设置白蚁监测诱杀装置，每月检查更换诱饵', '控制白蚁危害', '2024年4月', '每月', 2, '白蚁诱杀'
FROM case_info c WHERE c.case_code = 'CASE-2025-001'
AND NOT EXISTS (SELECT 1 FROM case_measure WHERE case_id = (SELECT case_id FROM case_info WHERE case_code = 'CASE-2025-001') AND measure_name = '白蚁诱杀处理');

-- 示例效果评估
INSERT INTO case_effect (case_id, effect_type, effect_desc, effect_level, observation_time, normalized_name)
SELECT c.case_id, '生长恢复', '新梢年生长量从养护前的15cm增至25cm，叶色由黄转绿', '显著改善', '养护后18个月', '生长恢复'
FROM case_info c WHERE c.case_code = 'CASE-2025-001'
AND NOT EXISTS (SELECT 1 FROM case_effect WHERE case_id = (SELECT case_id FROM case_info WHERE case_code = 'CASE-2025-001'));

-- 示例巡查记录：用于演示健康分数趋势与养护闭环
INSERT INTO tree_monitoring_record
  (case_id, observed_at, health_score, growth_status, crown_condition, soil_condition,
   pest_condition, moisture_level, risk_level, action_taken, next_inspection_at, operator_name, notes)
SELECT c.case_id, TIMESTAMP '2024-03-15 09:30:00', 52, '树势衰弱', '枝叶稀疏，顶部存在枯梢',
       '根系区土壤板结', '树干基部发现白蚁活动痕迹', '偏低', '高',
       '完成根系区松土换土，布设白蚁监测诱杀装置', TIMESTAMP '2024-04-15 09:30:00', '示范巡查员',
       '首次综合巡查，建立健康基线'
FROM case_info c WHERE c.case_code = 'CASE-2025-001'
AND NOT EXISTS (
  SELECT 1 FROM tree_monitoring_record r
  WHERE r.case_id = c.case_id AND r.observed_at = TIMESTAMP '2024-03-15 09:30:00'
);

INSERT INTO tree_monitoring_record
  (case_id, observed_at, health_score, growth_status, crown_condition, soil_condition,
   pest_condition, moisture_level, risk_level, action_taken, next_inspection_at, operator_name, notes)
SELECT c.case_id, TIMESTAMP '2024-09-15 09:30:00', 68, '缓慢恢复', '新梢数量增加，枯梢未继续扩展',
       '表层土壤疏松，透气性改善', '诱杀装置有少量白蚁活动', '适宜', '中',
       '更换诱饵并补充有机覆盖物', TIMESTAMP '2025-03-15 09:30:00', '示范巡查员',
       '养护半年复查'
FROM case_info c WHERE c.case_code = 'CASE-2025-001'
AND NOT EXISTS (
  SELECT 1 FROM tree_monitoring_record r
  WHERE r.case_id = c.case_id AND r.observed_at = TIMESTAMP '2024-09-15 09:30:00'
);

INSERT INTO tree_monitoring_record
  (case_id, observed_at, health_score, growth_status, crown_condition, soil_condition,
   pest_condition, moisture_level, risk_level, action_taken, next_inspection_at, operator_name, notes)
SELECT c.case_id, TIMESTAMP '2025-03-15 09:30:00', 82, '恢复良好', '新梢生长稳定，叶色恢复正常',
       '土壤结构稳定', '未发现新的白蚁危害', '适宜', '低',
       '转入季度常规监测', TIMESTAMP '2025-06-15 09:30:00', '示范巡查员',
       '养护一年复查，健康分数持续提升'
FROM case_info c WHERE c.case_code = 'CASE-2025-001'
AND NOT EXISTS (
  SELECT 1 FROM tree_monitoring_record r
  WHERE r.case_id = c.case_id AND r.observed_at = TIMESTAMP '2025-03-15 09:30:00'
);
