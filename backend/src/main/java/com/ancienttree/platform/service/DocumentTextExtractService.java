package com.ancienttree.platform.service;

import com.ancienttree.platform.vo.DocumentTextExtractResultVO;
import org.springframework.web.multipart.MultipartFile;

public interface DocumentTextExtractService {

    DocumentTextExtractResultVO extractText(MultipartFile file);
}
