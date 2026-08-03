package com.ancienttree.platform.service;

import com.ancienttree.platform.dto.KnowledgeQuestionDTO;
import com.ancienttree.platform.vo.KnowledgeAnswerVO;

public interface KnowledgeAssistantService {

    KnowledgeAnswerVO ask(KnowledgeQuestionDTO request);
}
