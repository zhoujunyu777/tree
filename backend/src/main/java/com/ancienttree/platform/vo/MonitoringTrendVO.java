package com.ancienttree.platform.vo;

import com.ancienttree.platform.entity.TreeMonitoringRecord;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Schema(description = "树木巡查健康趋势")
public class MonitoringTrendVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long caseId;
    private String caseCode;
    private String caseName;
    private String treeSpecies;
    private Integer recordCount;
    private Double averageHealthScore;
    private Integer firstHealthScore;
    private Integer latestHealthScore;
    private Integer scoreChange;
    private String trend;
    private String latestRiskLevel;
    private LocalDateTime nextInspectionAt;
    private Map<String, Integer> riskDistribution;
    private List<TreeMonitoringRecord> records;
}
