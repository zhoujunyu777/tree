package com.ancienttree.platform.controller;

import com.ancienttree.platform.common.Result;
import com.ancienttree.platform.entity.TreeMonitoringRecord;
import com.ancienttree.platform.service.TreeMonitoringService;
import com.ancienttree.platform.vo.MonitoringTrendVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/cases/{caseId}/monitoring")
@Tag(name = "巡查趋势", description = "游客端查看已审核案例的巡查记录和健康趋势")
public class MonitoringController {

    private final TreeMonitoringService monitoringService;

    public MonitoringController(TreeMonitoringService monitoringService) {
        this.monitoringService = monitoringService;
    }

    @GetMapping
    @Operation(summary = "查询巡查健康趋势")
    public Result<MonitoringTrendVO> getTrend(@PathVariable Long caseId) {
        return Result.success(monitoringService.getTrend(caseId, true));
    }

    @GetMapping("/records")
    @Operation(summary = "查询公开巡查记录")
    public Result<List<TreeMonitoringRecord>> listRecords(@PathVariable Long caseId) {
        return Result.success(monitoringService.listRecords(caseId, true));
    }
}
