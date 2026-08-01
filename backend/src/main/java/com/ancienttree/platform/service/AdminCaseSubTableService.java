package com.ancienttree.platform.service;

import com.ancienttree.platform.entity.CaseCause;
import com.ancienttree.platform.entity.CaseEffect;
import com.ancienttree.platform.entity.CaseImage;
import com.ancienttree.platform.entity.CaseMeasure;
import com.ancienttree.platform.entity.CaseSymptom;
import com.ancienttree.platform.vo.ImageUploadVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 管理端案例子表维护服务。
 */
public interface AdminCaseSubTableService {

    List<CaseSymptom> listSymptoms(Long caseId);

    CaseSymptom createSymptom(Long caseId, CaseSymptom symptom);

    CaseSymptom updateSymptom(Long caseId, Long id, CaseSymptom symptom);

    void deleteSymptom(Long caseId, Long id);

    List<CaseCause> listCauses(Long caseId);

    CaseCause createCause(Long caseId, CaseCause cause);

    CaseCause updateCause(Long caseId, Long id, CaseCause cause);

    void deleteCause(Long caseId, Long id);

    List<CaseMeasure> listMeasures(Long caseId);

    CaseMeasure createMeasure(Long caseId, CaseMeasure measure);

    CaseMeasure updateMeasure(Long caseId, Long id, CaseMeasure measure);

    void deleteMeasure(Long caseId, Long id);

    List<CaseEffect> listEffects(Long caseId);

    CaseEffect createEffect(Long caseId, CaseEffect effect);

    CaseEffect updateEffect(Long caseId, Long id, CaseEffect effect);

    void deleteEffect(Long caseId, Long id);

    List<CaseImage> listImages(Long caseId);

    CaseImage createImage(Long caseId, CaseImage image);

    CaseImage updateImage(Long caseId, Long id, CaseImage image);

    void deleteImage(Long caseId, Long id);

    ImageUploadVO uploadImageFile(Long caseId, MultipartFile file, String imageType, String imageTitle, HttpServletRequest request);
}
