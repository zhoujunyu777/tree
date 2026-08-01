package com.ancienttree.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ancienttree.platform.common.ResultCode;
import com.ancienttree.platform.common.exception.BusinessException;
import com.ancienttree.platform.dto.AdminCaseSaveDTO;
import com.ancienttree.platform.entity.CaseCause;
import com.ancienttree.platform.entity.CaseEffect;
import com.ancienttree.platform.entity.CaseEntityRelation;
import com.ancienttree.platform.entity.CaseEnvironment;
import com.ancienttree.platform.entity.CaseImage;
import com.ancienttree.platform.entity.CaseInfo;
import com.ancienttree.platform.entity.CaseMeasure;
import com.ancienttree.platform.entity.CaseSymptom;
import com.ancienttree.platform.entity.CaseTreeProfile;
import com.ancienttree.platform.mapper.CaseCauseMapper;
import com.ancienttree.platform.mapper.CaseEffectMapper;
import com.ancienttree.platform.mapper.CaseEntityRelationMapper;
import com.ancienttree.platform.mapper.CaseImageMapper;
import com.ancienttree.platform.mapper.CaseMeasureMapper;
import com.ancienttree.platform.mapper.CaseSymptomMapper;
import com.ancienttree.platform.mapper.CaseEnvironmentMapper;
import com.ancienttree.platform.mapper.CaseInfoMapper;
import com.ancienttree.platform.mapper.CaseTreeProfileMapper;
import com.ancienttree.platform.service.AdminCaseService;
import com.ancienttree.platform.vo.AdminCaseDetailVO;
import com.ancienttree.platform.vo.AdminCaseListVO;
import com.ancienttree.platform.vo.CaseImportResultVO;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 管理端案例维护服务实现。
 */
@Service
public class AdminCaseServiceImpl implements AdminCaseService {

    private static final Set<String> SUPPORTED_DATA_STATUS = Set.of("draft", "pending", "reviewed");
    private static final String IMPORT_MODE_SKIP_DUPLICATE = "skipDuplicate";
    private static final String IMPORT_MODE_UPDATE_DUPLICATE = "updateDuplicate";
    private static final String[] IMPORT_HEADERS = {
            "案例编号*", "案例名称*", "树种名称*", "品种/亚种", "树木类别", "所在地区", "具体地点",
            "立地类型", "来源类型*", "来源名称*", "来源页码", "案例摘要", "健康状态描述",
            "衰弱程度等级", "衰弱等级判定依据", "诊断结论", "效果评估描述", "效果等级",
            "观察周期", "原始文本", "数据状态*"
    };
    private static final Map<String, Integer> WEAKNESS_LEVEL_MAP = Map.of(
            "正常", 0,
            "轻度衰弱", 1,
            "中度衰弱", 2,
            "重度衰弱", 3,
            "濒危", 4
    );
    private static final Map<String, String> DATA_STATUS_MAP = Map.of(
            "草稿", "draft",
            "draft", "draft",
            "待审核", "pending",
            "pending", "pending",
            "已审核", "reviewed",
            "reviewed", "reviewed"
    );

    private final CaseInfoMapper caseInfoMapper;
    private final CaseTreeProfileMapper caseTreeProfileMapper;
    private final CaseEnvironmentMapper caseEnvironmentMapper;
    private final CaseSymptomMapper caseSymptomMapper;
    private final CaseCauseMapper caseCauseMapper;
    private final CaseMeasureMapper caseMeasureMapper;
    private final CaseEffectMapper caseEffectMapper;
    private final CaseImageMapper caseImageMapper;
    private final CaseEntityRelationMapper caseEntityRelationMapper;

    public AdminCaseServiceImpl(CaseInfoMapper caseInfoMapper,
                                CaseTreeProfileMapper caseTreeProfileMapper,
                                CaseEnvironmentMapper caseEnvironmentMapper,
                                CaseSymptomMapper caseSymptomMapper,
                                CaseCauseMapper caseCauseMapper,
                                CaseMeasureMapper caseMeasureMapper,
                                CaseEffectMapper caseEffectMapper,
                                CaseImageMapper caseImageMapper,
                                CaseEntityRelationMapper caseEntityRelationMapper) {
        this.caseInfoMapper = caseInfoMapper;
        this.caseTreeProfileMapper = caseTreeProfileMapper;
        this.caseEnvironmentMapper = caseEnvironmentMapper;
        this.caseSymptomMapper = caseSymptomMapper;
        this.caseCauseMapper = caseCauseMapper;
        this.caseMeasureMapper = caseMeasureMapper;
        this.caseEffectMapper = caseEffectMapper;
        this.caseImageMapper = caseImageMapper;
        this.caseEntityRelationMapper = caseEntityRelationMapper;
    }

    @Override
    public IPage<AdminCaseListVO> pageCases(String keyword,
                                            String treeSpecies,
                                            String region,
                                            String siteType,
                                            String dataStatus,
                                            Long current,
                                            Long size) {
        long pageCurrent = current == null || current < 1 ? 1L : current;
        long pageSize = size == null || size < 1 ? 10L : size;

        LambdaQueryWrapper<CaseInfo> wrapper = new LambdaQueryWrapper<CaseInfo>()
                .eq(StringUtils.hasText(treeSpecies), CaseInfo::getTreeSpecies, treeSpecies)
                .eq(StringUtils.hasText(region), CaseInfo::getRegion, region)
                .eq(StringUtils.hasText(siteType), CaseInfo::getSiteType, siteType)
                .eq(StringUtils.hasText(dataStatus), CaseInfo::getDataStatus, dataStatus)
                .orderByDesc(CaseInfo::getUpdatedAt)
                .orderByDesc(CaseInfo::getCreatedAt)
                .orderByDesc(CaseInfo::getCaseId);

        if (StringUtils.hasText(keyword)) {
            wrapper.and(query -> query.like(CaseInfo::getCaseName, keyword)
                    .or()
                    .like(CaseInfo::getCaseCode, keyword)
                    .or()
                    .like(CaseInfo::getSummary, keyword));
        }

        Page<CaseInfo> page = caseInfoMapper.selectPage(new Page<>(pageCurrent, pageSize), wrapper);
        Page<AdminCaseListVO> resultPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        resultPage.setRecords(page.getRecords().stream().map(this::toListVO).toList());
        return resultPage;
    }

    @Override
    public AdminCaseDetailVO getCaseDetail(Long caseId) {
        CaseInfo caseInfo = requireCase(caseId);
        return buildDetail(caseInfo);
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public AdminCaseDetailVO createCase(AdminCaseSaveDTO saveDTO) {
        validateSaveDTO(saveDTO);
        validateDataStatus(defaultDataStatus(saveDTO.getCaseInfo().getDataStatus()));
        ensureCaseCodeUnique(saveDTO.getCaseInfo().getCaseCode(), null);

        LocalDateTime now = LocalDateTime.now();
        CaseInfo caseInfo = toCaseInfo(saveDTO.getCaseInfo());
        caseInfo.setCaseId(null);
        caseInfo.setDataStatus(defaultDataStatus(caseInfo.getDataStatus()));
        caseInfo.setGraphSyncStatus(0);
        caseInfo.setGraphNodeCount(0);
        caseInfo.setGraphRelationCount(0);
        caseInfo.setGraphSyncMessage("未同步");
        caseInfo.setCreatedAt(now);
        caseInfo.setUpdatedAt(now);
        caseInfoMapper.insert(caseInfo);

        if (saveDTO.getTreeProfile() != null) {
            CaseTreeProfile treeProfile = toTreeProfile(saveDTO.getTreeProfile(), caseInfo.getCaseId(), now);
            caseTreeProfileMapper.insert(treeProfile);
        }
        if (saveDTO.getEnvironment() != null) {
            CaseEnvironment environment = toEnvironment(saveDTO.getEnvironment(), caseInfo.getCaseId(), now);
            caseEnvironmentMapper.insert(environment);
        }

        return buildDetail(caseInfoMapper.selectById(caseInfo.getCaseId()));
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public AdminCaseDetailVO updateCase(Long caseId, AdminCaseSaveDTO saveDTO) {
        validateSaveDTO(saveDTO);
        CaseInfo existing = requireCase(caseId);
        validateDataStatus(defaultDataStatus(saveDTO.getCaseInfo().getDataStatus()));
        ensureCaseCodeUnique(saveDTO.getCaseInfo().getCaseCode(), caseId);

        LocalDateTime now = LocalDateTime.now();
        CaseInfo caseInfo = toCaseInfo(saveDTO.getCaseInfo());
        caseInfo.setCaseId(caseId);
        caseInfo.setDataStatus(defaultDataStatus(caseInfo.getDataStatus()));
        caseInfo.setCreatedAt(existing.getCreatedAt());
        caseInfo.setUpdatedAt(now);
        keepGraphSyncPending(caseInfo, existing);
        caseInfoMapper.updateById(caseInfo);

        upsertTreeProfile(caseId, saveDTO.getTreeProfile(), now);
        upsertEnvironment(caseId, saveDTO.getEnvironment(), now);

        return buildDetail(caseInfoMapper.selectById(caseId));
    }

    @Override
    public byte[] buildImportTemplate() {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("案例主信息");
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < IMPORT_HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(IMPORT_HEADERS[i]);
                cell.setCellStyle(headerStyle);
            }

            Row sampleRow = sheet.createRow(1);
            String[] samples = {
                    "ATC_2026_001", "银杏衰弱诊断及复壮案例", "银杏", "", "落叶乔木",
                    "北京市海淀区", "某街道道路侧", "道路", "书籍", "《树木医生手册》",
                    "P12-P14", "古树生长势衰弱，经综合诊断后采取复壮措施。", "生长不良",
                    "2", "枝叶稀疏、长势下降", "根系受限并伴随土壤板结", "复壮后长势改善",
                    "较好", "6个月", "原始调查文本示例", "已审核"
            };
            for (int i = 0; i < samples.length; i++) {
                sampleRow.createCell(i).setCellValue(samples[i]);
            }
            for (int i = 0; i < IMPORT_HEADERS.length; i++) {
                sheet.autoSizeColumn(i);
                sheet.setColumnWidth(i, Math.min(sheet.getColumnWidth(i) + 1024, 12000));
            }
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "生成案例导入模板失败");
        }
    }

    @Override
    public CaseImportResultVO importCases(MultipartFile file, String mode) {
        validateImportFile(file);
        String importMode = StringUtils.hasText(mode) ? mode.trim() : IMPORT_MODE_SKIP_DUPLICATE;
        if (!IMPORT_MODE_SKIP_DUPLICATE.equals(importMode) && !IMPORT_MODE_UPDATE_DUPLICATE.equals(importMode)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "导入模式仅支持 skipDuplicate 或 updateDuplicate");
        }

        CaseImportResultVO result = new CaseImportResultVO();
        result.setMode(importMode);
        DataFormatter formatter = new DataFormatter(Locale.CHINA);
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getNumberOfSheets() > 0 ? workbook.getSheetAt(0) : null;
            if (sheet == null) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "模板表头不匹配，请下载最新模板");
            }
            Map<String, Integer> headerIndex = parseHeader(sheet.getRow(0), formatter);
            Set<String> excelCaseCodes = new HashSet<>();
            int lastRowNum = sheet.getLastRowNum();
            for (int rowIndex = 1; rowIndex <= lastRowNum; rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (isBlankRow(row, formatter)) {
                    continue;
                }
                int rowNumber = rowIndex + 1;
                result.setTotalRows(result.getTotalRows() + 1);
                CaseInfo entity = readImportRow(row, headerIndex, formatter);
                List<String> errors = validateImportRow(entity);
                String caseCode = entity.getCaseCode();
                if (StringUtils.hasText(caseCode) && !excelCaseCodes.add(caseCode)) {
                    errors.add("Excel 内案例编号重复");
                }
                if (!errors.isEmpty()) {
                    result.addFail(rowNumber, caseCode, String.join("；", errors));
                    continue;
                }
                try {
                    saveImportRow(entity, importMode);
                    result.addSuccess();
                } catch (BusinessException e) {
                    result.addFail(rowNumber, caseCode, e.getMessage());
                } catch (RuntimeException e) {
                    result.addFail(rowNumber, caseCode, "数据库保存失败");
                }
            }
            return result;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "读取 Excel 失败，请检查文件格式");
        }
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void updateStatus(Long caseId, String dataStatus) {
        requireCase(caseId);
        validateDataStatus(dataStatus);
        caseInfoMapper.update(null, new LambdaUpdateWrapper<CaseInfo>()
                .eq(CaseInfo::getCaseId, caseId)
                .set(CaseInfo::getDataStatus, dataStatus)
                .set(CaseInfo::getUpdatedAt, LocalDateTime.now()));
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void deleteCase(Long caseId) {
        requireCase(caseId);
        caseTreeProfileMapper.delete(new LambdaQueryWrapper<CaseTreeProfile>().eq(CaseTreeProfile::getCaseId, caseId));
        caseEnvironmentMapper.delete(new LambdaQueryWrapper<CaseEnvironment>().eq(CaseEnvironment::getCaseId, caseId));
        caseSymptomMapper.delete(new LambdaQueryWrapper<CaseSymptom>().eq(CaseSymptom::getCaseId, caseId));
        caseCauseMapper.delete(new LambdaQueryWrapper<CaseCause>().eq(CaseCause::getCaseId, caseId));
        caseMeasureMapper.delete(new LambdaQueryWrapper<CaseMeasure>().eq(CaseMeasure::getCaseId, caseId));
        caseEffectMapper.delete(new LambdaQueryWrapper<CaseEffect>().eq(CaseEffect::getCaseId, caseId));
        caseImageMapper.delete(new LambdaQueryWrapper<CaseImage>().eq(CaseImage::getCaseId, caseId));
        caseEntityRelationMapper.delete(new LambdaQueryWrapper<CaseEntityRelation>().eq(CaseEntityRelation::getCaseId, caseId));
        caseInfoMapper.deleteById(caseId);
    }

    private void validateSaveDTO(AdminCaseSaveDTO saveDTO) {
        if (saveDTO == null || saveDTO.getCaseInfo() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "案例主表信息不能为空");
        }
        AdminCaseSaveDTO.CaseInfoDTO caseInfo = saveDTO.getCaseInfo();
        if (!StringUtils.hasText(caseInfo.getCaseCode())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "案例编号不能为空");
        }
        if (!StringUtils.hasText(caseInfo.getCaseName())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "案例名称不能为空");
        }
        if (!StringUtils.hasText(caseInfo.getTreeSpecies())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "树种名称不能为空");
        }
        if (!StringUtils.hasText(caseInfo.getSourceType())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "来源类型不能为空");
        }
        if (!StringUtils.hasText(caseInfo.getSourceName())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "来源名称不能为空");
        }
    }

    private void validateDataStatus(String dataStatus) {
        if (!StringUtils.hasText(dataStatus) || !SUPPORTED_DATA_STATUS.contains(dataStatus)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "数据状态仅支持 draft、pending、reviewed");
        }
    }

    private String defaultDataStatus(String dataStatus) {
        return StringUtils.hasText(dataStatus) ? dataStatus : "draft";
    }

    private void ensureCaseCodeUnique(String caseCode, Long excludeCaseId) {
        LambdaQueryWrapper<CaseInfo> wrapper = new LambdaQueryWrapper<CaseInfo>()
                .eq(CaseInfo::getCaseCode, caseCode)
                .ne(excludeCaseId != null, CaseInfo::getCaseId, excludeCaseId);
        if (caseInfoMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "案例编号已存在");
        }
    }

    private CaseInfo requireCase(Long caseId) {
        CaseInfo caseInfo = caseInfoMapper.selectById(caseId);
        if (caseInfo == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "案例不存在");
        }
        return caseInfo;
    }

    private void upsertTreeProfile(Long caseId, AdminCaseSaveDTO.TreeProfileDTO profileDTO, LocalDateTime now) {
        if (profileDTO == null) {
            return;
        }
        CaseTreeProfile existing = caseTreeProfileMapper.selectOne(new LambdaQueryWrapper<CaseTreeProfile>()
                .eq(CaseTreeProfile::getCaseId, caseId));
        CaseTreeProfile treeProfile = toTreeProfile(profileDTO, caseId, now);
        if (existing == null) {
            caseTreeProfileMapper.insert(treeProfile);
            return;
        }
        treeProfile.setId(existing.getId());
        treeProfile.setCreatedAt(existing.getCreatedAt());
        caseTreeProfileMapper.updateById(treeProfile);
    }

    private void upsertEnvironment(Long caseId, AdminCaseSaveDTO.EnvironmentDTO environmentDTO, LocalDateTime now) {
        if (environmentDTO == null) {
            return;
        }
        CaseEnvironment existing = caseEnvironmentMapper.selectOne(new LambdaQueryWrapper<CaseEnvironment>()
                .eq(CaseEnvironment::getCaseId, caseId));
        CaseEnvironment environment = toEnvironment(environmentDTO, caseId, now);
        if (existing == null) {
            caseEnvironmentMapper.insert(environment);
            return;
        }
        environment.setId(existing.getId());
        environment.setCreatedAt(existing.getCreatedAt());
        caseEnvironmentMapper.updateById(environment);
    }

    private AdminCaseDetailVO buildDetail(CaseInfo caseInfo) {
        AdminCaseDetailVO detailVO = new AdminCaseDetailVO();
        detailVO.setCaseInfo(caseInfo);
        detailVO.setGraphSyncStatus(defaultGraphSyncStatus(caseInfo.getGraphSyncStatus()));
        detailVO.setGraphSyncStatusDesc(graphSyncStatusDesc(caseInfo.getGraphSyncStatus()));
        detailVO.setGraphSyncTime(caseInfo.getGraphSyncTime());
        detailVO.setGraphNodeCount(defaultCount(caseInfo.getGraphNodeCount()));
        detailVO.setGraphRelationCount(defaultCount(caseInfo.getGraphRelationCount()));
        detailVO.setGraphSyncMessage(caseInfo.getGraphSyncMessage());
        detailVO.setDataStatusDesc(dataStatusDesc(caseInfo.getDataStatus()));
        detailVO.setTreeProfile(caseTreeProfileMapper.selectOne(new LambdaQueryWrapper<CaseTreeProfile>()
                .eq(CaseTreeProfile::getCaseId, caseInfo.getCaseId())));
        detailVO.setEnvironment(caseEnvironmentMapper.selectOne(new LambdaQueryWrapper<CaseEnvironment>()
                .eq(CaseEnvironment::getCaseId, caseInfo.getCaseId())));
        return detailVO;
    }

    private AdminCaseListVO toListVO(CaseInfo caseInfo) {
        AdminCaseListVO vo = new AdminCaseListVO();
        BeanUtils.copyProperties(caseInfo, vo);
        vo.setGraphSyncStatus(defaultGraphSyncStatus(caseInfo.getGraphSyncStatus()));
        vo.setGraphSyncStatusDesc(graphSyncStatusDesc(caseInfo.getGraphSyncStatus()));
        vo.setGraphNodeCount(defaultCount(caseInfo.getGraphNodeCount()));
        vo.setGraphRelationCount(defaultCount(caseInfo.getGraphRelationCount()));
        vo.setDataStatusDesc(dataStatusDesc(caseInfo.getDataStatus()));
        return vo;
    }

    private void keepGraphSyncPending(CaseInfo caseInfo, CaseInfo existing) {
        caseInfo.setGraphSyncStatus(0);
        caseInfo.setGraphSyncTime(existing.getGraphSyncTime());
        caseInfo.setGraphNodeCount(defaultCount(existing.getGraphNodeCount()));
        caseInfo.setGraphRelationCount(defaultCount(existing.getGraphRelationCount()));
        caseInfo.setGraphSyncMessage("数据已更新，待重新同步");
    }

    private Integer defaultGraphSyncStatus(Integer status) {
        return status == null ? 0 : status;
    }

    private Integer defaultCount(Integer count) {
        return count == null ? 0 : count;
    }

    private String graphSyncStatusDesc(Integer status) {
        return switch (defaultGraphSyncStatus(status)) {
            case 1 -> "已同步";
            case 2 -> "同步失败";
            default -> "未同步";
        };
    }

    private String dataStatusDesc(String dataStatus) {
        return switch (dataStatus == null ? "" : dataStatus) {
            case "draft" -> "草稿";
            case "pending" -> "待审核";
            case "reviewed" -> "已审核";
            default -> "未知";
        };
    }

    private CaseInfo toCaseInfo(AdminCaseSaveDTO.CaseInfoDTO dto) {
        CaseInfo entity = new CaseInfo();
        BeanUtils.copyProperties(dto, entity);
        return entity;
    }

    private void validateImportFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择导入文件");
        }
        String filename = file.getOriginalFilename();
        if (!StringUtils.hasText(filename)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择导入文件");
        }
        String lower = filename.toLowerCase(Locale.ROOT);
        if (!lower.endsWith(".xlsx") && !lower.endsWith(".xls")) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "仅支持 xlsx、xls 文件");
        }
    }

    private Map<String, Integer> parseHeader(Row row, DataFormatter formatter) {
        if (row == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "模板表头不匹配，请下载最新模板");
        }
        Map<String, Integer> headerIndex = new HashMap<>();
        for (Cell cell : row) {
            String header = normalizeHeader(formatter.formatCellValue(cell));
            if (StringUtils.hasText(header)) {
                headerIndex.put(header, cell.getColumnIndex());
            }
        }
        List<String> requiredHeaders = List.of("案例编号", "案例名称", "树种名称", "来源类型", "来源名称", "数据状态");
        for (String header : requiredHeaders) {
            if (!headerIndex.containsKey(header)) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "模板表头不匹配，请下载最新模板");
            }
        }
        return headerIndex;
    }

    private String normalizeHeader(String header) {
        return trimToNull(header) == null ? null : header.trim().replace("*", "");
    }

    private boolean isBlankRow(Row row, DataFormatter formatter) {
        if (row == null) {
            return true;
        }
        for (int i = 0; i < IMPORT_HEADERS.length; i++) {
            if (StringUtils.hasText(cell(row, i, formatter))) {
                return false;
            }
        }
        return true;
    }

    private CaseInfo readImportRow(Row row, Map<String, Integer> headerIndex, DataFormatter formatter) {
        CaseInfo entity = new CaseInfo();
        entity.setCaseCode(value(row, headerIndex, formatter, "案例编号"));
        entity.setCaseName(value(row, headerIndex, formatter, "案例名称"));
        entity.setTreeSpecies(value(row, headerIndex, formatter, "树种名称"));
        entity.setTreeVariety(value(row, headerIndex, formatter, "品种/亚种"));
        entity.setTreeCategory(value(row, headerIndex, formatter, "树木类别"));
        entity.setRegion(value(row, headerIndex, formatter, "所在地区"));
        entity.setSpecificLocation(value(row, headerIndex, formatter, "具体地点"));
        entity.setSiteType(value(row, headerIndex, formatter, "立地类型"));
        entity.setSourceType(value(row, headerIndex, formatter, "来源类型"));
        entity.setSourceName(value(row, headerIndex, formatter, "来源名称"));
        entity.setSourcePage(value(row, headerIndex, formatter, "来源页码"));
        entity.setSummary(value(row, headerIndex, formatter, "案例摘要"));
        entity.setHealthStatus(value(row, headerIndex, formatter, "健康状态描述"));
        entity.setWeaknessLevel(parseWeaknessLevel(value(row, headerIndex, formatter, "衰弱程度等级")));
        entity.setWeaknessLevelBasis(value(row, headerIndex, formatter, "衰弱等级判定依据"));
        entity.setDiagnosisDesc(value(row, headerIndex, formatter, "诊断结论"));
        entity.setEffectDesc(value(row, headerIndex, formatter, "效果评估描述"));
        entity.setEffectLevel(value(row, headerIndex, formatter, "效果等级"));
        entity.setObservationPeriod(value(row, headerIndex, formatter, "观察周期"));
        entity.setRawText(value(row, headerIndex, formatter, "原始文本"));
        entity.setDataStatus(parseDataStatus(value(row, headerIndex, formatter, "数据状态")));
        return entity;
    }

    private String value(Row row, Map<String, Integer> headerIndex, DataFormatter formatter, String header) {
        Integer index = headerIndex.get(header);
        return index == null ? null : cell(row, index, formatter);
    }

    private String cell(Row row, int index, DataFormatter formatter) {
        Cell cell = row.getCell(index);
        return cell == null ? null : trimToNull(formatter.formatCellValue(cell));
    }

    private Integer parseWeaknessLevel(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String text = value.trim();
        if (WEAKNESS_LEVEL_MAP.containsKey(text)) {
            return WEAKNESS_LEVEL_MAP.get(text);
        }
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private String parseDataStatus(String value) {
        if (!StringUtils.hasText(value)) {
            return "draft";
        }
        return DATA_STATUS_MAP.getOrDefault(value.trim(), value.trim());
    }

    private List<String> validateImportRow(CaseInfo entity) {
        List<String> errors = new ArrayList<>();
        requireText(entity.getCaseCode(), "案例编号不能为空", errors);
        requireText(entity.getCaseName(), "案例名称不能为空", errors);
        requireText(entity.getTreeSpecies(), "树种名称不能为空", errors);
        requireText(entity.getSourceType(), "来源类型不能为空", errors);
        requireText(entity.getSourceName(), "来源名称不能为空", errors);
        requireText(entity.getDataStatus(), "数据状态不能为空", errors);
        maxLength(entity.getCaseCode(), 50, "案例编号长度不能超过 50", errors);
        maxLength(entity.getCaseName(), 200, "案例名称长度不能超过 200", errors);
        maxLength(entity.getTreeSpecies(), 100, "树种名称长度不能超过 100", errors);
        if (entity.getWeaknessLevel() != null && (entity.getWeaknessLevel() < 0 || entity.getWeaknessLevel() > 4)) {
            errors.add("衰弱程度等级只能为 0-4 或对应中文等级");
        }
        if (StringUtils.hasText(entity.getDataStatus()) && !SUPPORTED_DATA_STATUS.contains(entity.getDataStatus())) {
            errors.add("数据状态仅支持 草稿、待审核、已审核");
        }
        return errors;
    }

    private void requireText(String value, String message, List<String> errors) {
        if (!StringUtils.hasText(value)) {
            errors.add(message);
        }
    }

    private void maxLength(String value, int max, String message, List<String> errors) {
        if (value != null && value.length() > max) {
            errors.add(message);
        }
    }

    private void saveImportRow(CaseInfo importEntity, String mode) {
        CaseInfo existing = caseInfoMapper.selectOne(new LambdaQueryWrapper<CaseInfo>()
                .eq(CaseInfo::getCaseCode, importEntity.getCaseCode())
                .last("LIMIT 1"));
        LocalDateTime now = LocalDateTime.now();
        if (existing != null && IMPORT_MODE_SKIP_DUPLICATE.equals(mode)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "案例编号已存在");
        }
        fillGraphFieldsForImport(importEntity);
        importEntity.setUpdatedAt(now);
        if (existing == null) {
            importEntity.setCaseId(null);
            importEntity.setCreatedAt(now);
            caseInfoMapper.insert(importEntity);
            return;
        }
        importEntity.setCaseId(existing.getCaseId());
        importEntity.setCreatedAt(existing.getCreatedAt());
        importEntity.setGraphSyncMessage("数据已更新，待重新同步");
        caseInfoMapper.updateById(importEntity);
    }

    private void fillGraphFieldsForImport(CaseInfo entity) {
        entity.setGraphSyncStatus(0);
        entity.setGraphSyncTime(null);
        entity.setGraphNodeCount(0);
        entity.setGraphRelationCount(0);
        entity.setGraphSyncMessage("未同步");
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private CaseTreeProfile toTreeProfile(AdminCaseSaveDTO.TreeProfileDTO dto, Long caseId, LocalDateTime now) {
        CaseTreeProfile entity = new CaseTreeProfile();
        BeanUtils.copyProperties(dto, entity);
        entity.setCaseId(caseId);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return entity;
    }

    private CaseEnvironment toEnvironment(AdminCaseSaveDTO.EnvironmentDTO dto, Long caseId, LocalDateTime now) {
        CaseEnvironment entity = new CaseEnvironment();
        BeanUtils.copyProperties(dto, entity);
        entity.setCaseId(caseId);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return entity;
    }
}
