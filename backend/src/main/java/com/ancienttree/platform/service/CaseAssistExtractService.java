package com.ancienttree.platform.service;

import com.ancienttree.platform.dto.AssistExtractRequestDTO;
import com.ancienttree.platform.vo.CaseAssistExtractVO;

public interface CaseAssistExtractService {

    CaseAssistExtractVO extractFromText(AssistExtractRequestDTO request);

    CaseAssistExtractVO extractFromText(String text, String sourceName, String sourcePage, String sourceType);
}
