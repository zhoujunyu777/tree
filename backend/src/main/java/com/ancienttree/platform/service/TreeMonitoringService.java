package com.ancienttree.platform.service;

import com.ancienttree.platform.dto.MonitoringRecordSaveDTO;
import com.ancienttree.platform.entity.TreeMonitoringRecord;
import com.ancienttree.platform.vo.MonitoringTrendVO;

import java.util.List;

public interface TreeMonitoringService {

    List<TreeMonitoringRecord> listRecords(Long caseId, boolean publicOnly);

    MonitoringTrendVO getTrend(Long caseId, boolean publicOnly);

    TreeMonitoringRecord createRecord(Long caseId, MonitoringRecordSaveDTO saveDTO);

    void deleteRecord(Long caseId, Long recordId);
}
