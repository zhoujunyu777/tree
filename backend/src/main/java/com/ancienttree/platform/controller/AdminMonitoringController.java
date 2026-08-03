package com.ancienttree.platform.controller;

import com.ancienttree.platform.common.Result;
import com.ancienttree.platform.dto.MonitoringRecordSaveDTO;
import com.ancienttree.platform.entity.TreeMonitoringRecord;
import com.ancienttree.platform.service.TreeMonitoringService;
import com.ancienttree.platform.vo.MonitoringTrendVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/cases/{caseId}/monitoring-records")
@Tag(name = "后台巡查管理", description = "巡查记录录入、查询、删除与趋势分析")
public class AdminMonitoringController {

    private final TreeMonitoringService monitoringService;

    public AdminMonitoringController(TreeMonitoringService monitoringService) {
        this.monitoringService = monitoringService;
    }

    @GetMapping
    @Operation(summary = "查询案例全部巡查记录")
    public Result<List<TreeMonitoringRecord>> listRecords(@PathVariable Long caseId) {
        return Result.success(monitoringService.listRecords(caseId, false));
    }

    @GetMapping("/trend")
    @Operation(summary = "查询案例巡查趋势")
    public Result<MonitoringTrendVO> getTrend(@PathVariable Long caseId) {
        return Result.success(monitoringService.getTrend(caseId, false));
    }

    @PostMapping
    @Operation(summary = "新增巡查记录")
    public Result<TreeMonitoringRecord> createRecord(@PathVariable Long caseId,
                                                     @Valid @RequestBody MonitoringRecordSaveDTO saveDTO) {
        return Result.success(monitoringService.createRecord(caseId, saveDTO));
    }

    @DeleteMapping("/{recordId}")
    @Operation(summary = "删除巡查记录")
    public Result<Void> deleteRecord(@PathVariable Long caseId, @PathVariable Long recordId) {
        monitoringService.deleteRecord(caseId, recordId);
        return Result.success();
    }
}
