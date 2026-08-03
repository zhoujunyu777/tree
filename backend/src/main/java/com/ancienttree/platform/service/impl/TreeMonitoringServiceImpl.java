package com.ancienttree.platform.service.impl;

import com.ancienttree.platform.common.ResultCode;
import com.ancienttree.platform.common.exception.BusinessException;
import com.ancienttree.platform.dto.MonitoringRecordSaveDTO;
import com.ancienttree.platform.entity.CaseInfo;
import com.ancienttree.platform.entity.TreeMonitoringRecord;
import com.ancienttree.platform.mapper.CaseInfoMapper;
import com.ancienttree.platform.mapper.TreeMonitoringRecordMapper;
import com.ancienttree.platform.service.TreeMonitoringService;
import com.ancienttree.platform.vo.MonitoringTrendVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class TreeMonitoringServiceImpl implements TreeMonitoringService {

    private static final String PUBLIC_STATUS = "reviewed";

    private final CaseInfoMapper caseInfoMapper;
    private final TreeMonitoringRecordMapper recordMapper;

    public TreeMonitoringServiceImpl(CaseInfoMapper caseInfoMapper,
                                     TreeMonitoringRecordMapper recordMapper) {
        this.caseInfoMapper = caseInfoMapper;
        this.recordMapper = recordMapper;
    }

    @Override
    public List<TreeMonitoringRecord> listRecords(Long caseId, boolean publicOnly) {
        requireCase(caseId, publicOnly);
        return recordMapper.selectList(new LambdaQueryWrapper<TreeMonitoringRecord>()
                .eq(TreeMonitoringRecord::getCaseId, caseId)
                .orderByAsc(TreeMonitoringRecord::getObservedAt)
                .orderByAsc(TreeMonitoringRecord::getRecordId));
    }

    @Override
    public MonitoringTrendVO getTrend(Long caseId, boolean publicOnly) {
        CaseInfo caseInfo = requireCase(caseId, publicOnly);
        List<TreeMonitoringRecord> records = listRecords(caseId, publicOnly);

        MonitoringTrendVO trend = new MonitoringTrendVO();
        trend.setCaseId(caseId);
        trend.setCaseCode(caseInfo.getCaseCode());
        trend.setCaseName(caseInfo.getCaseName());
        trend.setTreeSpecies(caseInfo.getTreeSpecies());
        trend.setRecordCount(records.size());
        trend.setRecords(records);

        List<Integer> scores = records.stream()
                .map(TreeMonitoringRecord::getHealthScore)
                .filter(score -> score != null)
                .toList();
        if (!scores.isEmpty()) {
            int first = scores.getFirst();
            int latest = scores.getLast();
            int change = latest - first;
            double average = scores.stream().mapToInt(Integer::intValue).average().orElse(0);
            trend.setFirstHealthScore(first);
            trend.setLatestHealthScore(latest);
            trend.setScoreChange(change);
            trend.setAverageHealthScore(BigDecimal.valueOf(average)
                    .setScale(1, RoundingMode.HALF_UP).doubleValue());
            trend.setTrend(change >= 6 ? "持续改善" : change <= -6 ? "有所下降" : "基本稳定");
        } else {
            trend.setTrend("暂无评分");
        }

        Map<String, Integer> riskDistribution = new LinkedHashMap<>();
        for (TreeMonitoringRecord record : records) {
            String risk = record.getRiskLevel() == null || record.getRiskLevel().isBlank()
                    ? "未评估" : record.getRiskLevel();
            riskDistribution.merge(risk, 1, Integer::sum);
        }
        trend.setRiskDistribution(riskDistribution);

        if (!records.isEmpty()) {
            TreeMonitoringRecord latest = records.getLast();
            trend.setLatestRiskLevel(latest.getRiskLevel());
            trend.setNextInspectionAt(latest.getNextInspectionAt());
        }
        return trend;
    }

    @Override
    @Transactional
    public TreeMonitoringRecord createRecord(Long caseId, MonitoringRecordSaveDTO saveDTO) {
        requireCase(caseId, false);
        TreeMonitoringRecord record = new TreeMonitoringRecord();
        BeanUtils.copyProperties(saveDTO, record);
        record.setCaseId(caseId);
        record.setCreatedAt(LocalDateTime.now());
        recordMapper.insert(record);
        return recordMapper.selectById(record.getRecordId());
    }

    @Override
    @Transactional
    public void deleteRecord(Long caseId, Long recordId) {
        requireCase(caseId, false);
        TreeMonitoringRecord record = recordMapper.selectById(recordId);
        if (record == null || !caseId.equals(record.getCaseId())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "巡查记录不存在");
        }
        recordMapper.deleteById(recordId);
    }

    private CaseInfo requireCase(Long caseId, boolean publicOnly) {
        CaseInfo caseInfo = caseInfoMapper.selectById(caseId);
        if (caseInfo == null || (publicOnly && !PUBLIC_STATUS.equals(caseInfo.getDataStatus()))) {
            throw new BusinessException(ResultCode.NOT_FOUND, "案例不存在");
        }
        return caseInfo;
    }
}
