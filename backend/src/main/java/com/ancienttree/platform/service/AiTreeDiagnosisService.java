package com.ancienttree.platform.service;

import com.ancienttree.platform.vo.AiDiagnosisVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface AiTreeDiagnosisService {

    AiDiagnosisVO diagnose(MultipartFile image,
                           String treeSpecies,
                           String symptoms,
                           String location,
                           String notes);

    Map<String, Object> status();
}
