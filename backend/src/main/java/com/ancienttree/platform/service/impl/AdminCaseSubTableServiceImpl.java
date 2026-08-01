package com.ancienttree.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ancienttree.platform.common.ResultCode;
import com.ancienttree.platform.common.exception.BusinessException;
import com.ancienttree.platform.config.UploadProperties;
import com.ancienttree.platform.entity.CaseCause;
import com.ancienttree.platform.entity.CaseEffect;
import com.ancienttree.platform.entity.CaseImage;
import com.ancienttree.platform.entity.CaseInfo;
import com.ancienttree.platform.entity.CaseMeasure;
import com.ancienttree.platform.entity.CaseSymptom;
import com.ancienttree.platform.mapper.CaseCauseMapper;
import com.ancienttree.platform.mapper.CaseEffectMapper;
import com.ancienttree.platform.mapper.CaseImageMapper;
import com.ancienttree.platform.mapper.CaseInfoMapper;
import com.ancienttree.platform.mapper.CaseMeasureMapper;
import com.ancienttree.platform.mapper.CaseSymptomMapper;
import com.ancienttree.platform.service.AdminCaseSubTableService;
import com.ancienttree.platform.vo.ImageUploadVO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 管理端案例子表维护服务实现。
 */
@Slf4j
@Service
public class AdminCaseSubTableServiceImpl implements AdminCaseSubTableService {

    private static final long MAX_IMAGE_SIZE = 10L * 1024L * 1024L;
    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    private static final DateTimeFormatter IMAGE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final CaseInfoMapper caseInfoMapper;
    private final CaseSymptomMapper caseSymptomMapper;
    private final CaseCauseMapper caseCauseMapper;
    private final CaseMeasureMapper caseMeasureMapper;
    private final CaseEffectMapper caseEffectMapper;
    private final CaseImageMapper caseImageMapper;
    private final UploadProperties uploadProperties;

    public AdminCaseSubTableServiceImpl(CaseInfoMapper caseInfoMapper,
                                        CaseSymptomMapper caseSymptomMapper,
                                        CaseCauseMapper caseCauseMapper,
                                        CaseMeasureMapper caseMeasureMapper,
                                        CaseEffectMapper caseEffectMapper,
                                        CaseImageMapper caseImageMapper,
                                        UploadProperties uploadProperties) {
        this.caseInfoMapper = caseInfoMapper;
        this.caseSymptomMapper = caseSymptomMapper;
        this.caseCauseMapper = caseCauseMapper;
        this.caseMeasureMapper = caseMeasureMapper;
        this.caseEffectMapper = caseEffectMapper;
        this.caseImageMapper = caseImageMapper;
        this.uploadProperties = uploadProperties;
    }

    @Override
    public List<CaseSymptom> listSymptoms(Long caseId) {
        requireCase(caseId);
        return caseSymptomMapper.selectList(new LambdaQueryWrapper<CaseSymptom>()
                .eq(CaseSymptom::getCaseId, caseId)
                .orderByDesc(CaseSymptom::getIsPrimarySymptom)
                .orderByAsc(CaseSymptom::getId));
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public CaseSymptom createSymptom(Long caseId, CaseSymptom symptom) {
        return create(caseId, symptom, CaseSymptom::new, caseSymptomMapper, CaseSymptom::setId,
                CaseSymptom::setCaseId, CaseSymptom::setCreatedAt, CaseSymptom::setUpdatedAt);
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public CaseSymptom updateSymptom(Long caseId, Long id, CaseSymptom symptom) {
        CaseSymptom existing = requireOwned(caseId, id, caseSymptomMapper, CaseSymptom::getCaseId, "症状记录不存在或不属于当前案例");
        return update(caseId, id, symptom, existing, CaseSymptom::new, caseSymptomMapper, CaseSymptom::setId,
                CaseSymptom::setCaseId, CaseSymptom::setCreatedAt, CaseSymptom::setUpdatedAt, CaseSymptom::getCreatedAt);
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void deleteSymptom(Long caseId, Long id) {
        delete(caseId, id, caseSymptomMapper, CaseSymptom::getCaseId, "症状记录不存在或不属于当前案例");
    }

    @Override
    public List<CaseCause> listCauses(Long caseId) {
        requireCase(caseId);
        return caseCauseMapper.selectList(new LambdaQueryWrapper<CaseCause>()
                .eq(CaseCause::getCaseId, caseId)
                .orderByDesc(CaseCause::getIsPrimary)
                .orderByAsc(CaseCause::getId));
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public CaseCause createCause(Long caseId, CaseCause cause) {
        return create(caseId, cause, CaseCause::new, caseCauseMapper, CaseCause::setId,
                CaseCause::setCaseId, CaseCause::setCreatedAt, CaseCause::setUpdatedAt);
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public CaseCause updateCause(Long caseId, Long id, CaseCause cause) {
        CaseCause existing = requireOwned(caseId, id, caseCauseMapper, CaseCause::getCaseId, "原因记录不存在或不属于当前案例");
        return update(caseId, id, cause, existing, CaseCause::new, caseCauseMapper, CaseCause::setId,
                CaseCause::setCaseId, CaseCause::setCreatedAt, CaseCause::setUpdatedAt, CaseCause::getCreatedAt);
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void deleteCause(Long caseId, Long id) {
        delete(caseId, id, caseCauseMapper, CaseCause::getCaseId, "原因记录不存在或不属于当前案例");
    }

    @Override
    public List<CaseMeasure> listMeasures(Long caseId) {
        requireCase(caseId);
        return caseMeasureMapper.selectList(new LambdaQueryWrapper<CaseMeasure>()
                .eq(CaseMeasure::getCaseId, caseId)
                .orderByAsc(CaseMeasure::getMeasureOrder)
                .orderByAsc(CaseMeasure::getId));
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public CaseMeasure createMeasure(Long caseId, CaseMeasure measure) {
        return create(caseId, measure, CaseMeasure::new, caseMeasureMapper, CaseMeasure::setId,
                CaseMeasure::setCaseId, CaseMeasure::setCreatedAt, CaseMeasure::setUpdatedAt);
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public CaseMeasure updateMeasure(Long caseId, Long id, CaseMeasure measure) {
        CaseMeasure existing = requireOwned(caseId, id, caseMeasureMapper, CaseMeasure::getCaseId, "措施记录不存在或不属于当前案例");
        return update(caseId, id, measure, existing, CaseMeasure::new, caseMeasureMapper, CaseMeasure::setId,
                CaseMeasure::setCaseId, CaseMeasure::setCreatedAt, CaseMeasure::setUpdatedAt, CaseMeasure::getCreatedAt);
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void deleteMeasure(Long caseId, Long id) {
        delete(caseId, id, caseMeasureMapper, CaseMeasure::getCaseId, "措施记录不存在或不属于当前案例");
    }

    @Override
    public List<CaseEffect> listEffects(Long caseId) {
        requireCase(caseId);
        return caseEffectMapper.selectList(new LambdaQueryWrapper<CaseEffect>()
                .eq(CaseEffect::getCaseId, caseId)
                .orderByAsc(CaseEffect::getId));
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public CaseEffect createEffect(Long caseId, CaseEffect effect) {
        return create(caseId, effect, CaseEffect::new, caseEffectMapper, CaseEffect::setId,
                CaseEffect::setCaseId, CaseEffect::setCreatedAt, CaseEffect::setUpdatedAt);
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public CaseEffect updateEffect(Long caseId, Long id, CaseEffect effect) {
        CaseEffect existing = requireOwned(caseId, id, caseEffectMapper, CaseEffect::getCaseId, "效果记录不存在或不属于当前案例");
        return update(caseId, id, effect, existing, CaseEffect::new, caseEffectMapper, CaseEffect::setId,
                CaseEffect::setCaseId, CaseEffect::setCreatedAt, CaseEffect::setUpdatedAt, CaseEffect::getCreatedAt);
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void deleteEffect(Long caseId, Long id) {
        delete(caseId, id, caseEffectMapper, CaseEffect::getCaseId, "效果记录不存在或不属于当前案例");
    }

    @Override
    public List<CaseImage> listImages(Long caseId) {
        requireCase(caseId);
        return caseImageMapper.selectList(new LambdaQueryWrapper<CaseImage>()
                .eq(CaseImage::getCaseId, caseId)
                .orderByAsc(CaseImage::getSortOrder)
                .orderByAsc(CaseImage::getId));
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public CaseImage createImage(Long caseId, CaseImage image) {
        return create(caseId, image, CaseImage::new, caseImageMapper, CaseImage::setId,
                CaseImage::setCaseId, CaseImage::setCreatedAt, CaseImage::setUpdatedAt);
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public CaseImage updateImage(Long caseId, Long id, CaseImage image) {
        CaseImage existing = requireOwned(caseId, id, caseImageMapper, CaseImage::getCaseId, "图片记录不存在或不属于当前案例");
        return update(caseId, id, image, existing, CaseImage::new, caseImageMapper, CaseImage::setId,
                CaseImage::setCaseId, CaseImage::setCreatedAt, CaseImage::setUpdatedAt, CaseImage::getCreatedAt);
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void deleteImage(Long caseId, Long id) {
        delete(caseId, id, caseImageMapper, CaseImage::getCaseId, "图片记录不存在或不属于当前案例");
    }

    @Override
    public ImageUploadVO uploadImageFile(Long caseId,
                                         MultipartFile file,
                                         String imageType,
                                         String imageTitle,
                                         HttpServletRequest request) {
        CaseInfo caseInfo = requireCaseAndReturn(caseId);
        validateImageFile(file);

        String originalFilename = Paths.get(file.getOriginalFilename()).getFileName().toString();
        String extension = getExtension(originalFilename);
        String safeCaseCode = safePathSegment(caseInfo.getCaseCode());
        if (!StringUtils.hasText(safeCaseCode)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "案例编号不能为空，无法上传图片");
        }

        Path basePath = Paths.get(uploadProperties.getUploadDir()).toAbsolutePath().normalize();
        Path caseDir = basePath.resolve("cases").resolve(safeCaseCode).normalize();
        if (!caseDir.startsWith(basePath)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "非法上传路径");
        }

        String randomId = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String fileName = safeCaseCode + "_"
                + LocalDateTime.now().format(IMAGE_TIME_FORMATTER)
                + "_" + randomId + "." + extension;
        Path targetPath = caseDir.resolve(fileName).normalize();
        if (!targetPath.startsWith(caseDir)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "非法文件名");
        }

        try {
            Files.createDirectories(caseDir);
            file.transferTo(targetPath.toFile());
        } catch (IOException e) {
            log.error("案例图片上传失败，caseId={}, originalFilename={}", caseId, originalFilename, e);
            throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR, "图片上传失败，请稍后重试");
        }

        String imagePath = "cases/" + safeCaseCode + "/" + fileName;
        ImageUploadVO vo = new ImageUploadVO();
        vo.setImagePath(imagePath);
        vo.setImageUrl(buildImageUrl(request, imagePath));
        vo.setOriginalFilename(originalFilename);
        vo.setFileSize(file.getSize());
        vo.setContentType(file.getContentType());
        vo.setImageType(imageType);
        vo.setImageTitle(imageTitle);
        return vo;
    }

    private void requireCase(Long caseId) {
        requireCaseAndReturn(caseId);
    }

    private CaseInfo requireCaseAndReturn(Long caseId) {
        CaseInfo caseInfo = caseInfoMapper.selectById(caseId);
        if (caseInfo == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "案例不存在");
        }
        return caseInfo;
    }

    private void validateImageFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择图片文件");
        }
        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "图片大小不能超过 10MB");
        }
        String contentType = file.getContentType();
        if (!StringUtils.hasText(contentType) || !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择图片文件");
        }
        String originalFilename = file.getOriginalFilename();
        if (!StringUtils.hasText(originalFilename)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择图片文件");
        }
        String extension = getExtension(originalFilename);
        if (!ALLOWED_IMAGE_EXTENSIONS.contains(extension)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "仅支持 jpg、jpeg、png、webp 格式");
        }
    }

    private String getExtension(String filename) {
        String safeName = Paths.get(filename).getFileName().toString();
        int dotIndex = safeName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == safeName.length() - 1) {
            return "";
        }
        return safeName.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    }

    private String safePathSegment(String value) {
        if (!StringUtils.hasText(value)) {
            return "";
        }
        return value.trim().replaceAll("[^a-zA-Z0-9_-]", "_");
    }

    private String buildImageUrl(HttpServletRequest request, String imagePath) {
        String encodedPath = URLEncoder.encode(imagePath, StandardCharsets.UTF_8).replace("+", "%20");
        return ServletUriComponentsBuilder.fromRequestUri(request)
                .replacePath(request.getContextPath() + "/file/view")
                .replaceQuery("path=" + encodedPath)
                .build(true)
                .toUriString();
    }

    private <T> T create(Long caseId, T request, Supplier<T> supplier, BaseMapper<T> mapper,
                         BiConsumer<T, Long> setId, BiConsumer<T, Long> setCaseId,
                         BiConsumer<T, LocalDateTime> setCreatedAt, BiConsumer<T, LocalDateTime> setUpdatedAt) {
        requireCase(caseId);
        LocalDateTime now = LocalDateTime.now();
        T entity = supplier.get();
        if (request != null) {
            BeanUtils.copyProperties(request, entity);
        }
        setId.accept(entity, null);
        setCaseId.accept(entity, caseId);
        setCreatedAt.accept(entity, now);
        setUpdatedAt.accept(entity, now);
        mapper.insert(entity);
        markGraphSyncPending(caseId);
        return entity;
    }

    private <T> T update(Long caseId, Long id, T request, T existing, Supplier<T> supplier, BaseMapper<T> mapper,
                         BiConsumer<T, Long> setId, BiConsumer<T, Long> setCaseId,
                         BiConsumer<T, LocalDateTime> setCreatedAt, BiConsumer<T, LocalDateTime> setUpdatedAt,
                         Function<T, LocalDateTime> getCreatedAt) {
        T entity = supplier.get();
        if (request != null) {
            BeanUtils.copyProperties(request, entity);
        }
        setId.accept(entity, id);
        setCaseId.accept(entity, caseId);
        setCreatedAt.accept(entity, getCreatedAt.apply(existing));
        setUpdatedAt.accept(entity, LocalDateTime.now());
        mapper.updateById(entity);
        markGraphSyncPending(caseId);
        return mapper.selectById(id);
    }

    private <T> void delete(Long caseId, Long id, BaseMapper<T> mapper, Function<T, Long> getCaseId, String message) {
        requireOwned(caseId, id, mapper, getCaseId, message);
        mapper.deleteById(id);
        markGraphSyncPending(caseId);
    }

    private void markGraphSyncPending(Long caseId) {
        caseInfoMapper.update(null, new LambdaUpdateWrapper<CaseInfo>()
                .eq(CaseInfo::getCaseId, caseId)
                .set(CaseInfo::getGraphSyncStatus, 0)
                .set(CaseInfo::getGraphSyncMessage, "数据已更新，待重新同步")
                .set(CaseInfo::getUpdatedAt, LocalDateTime.now()));
    }

    private <T> T requireOwned(Long caseId, Long id, BaseMapper<T> mapper, Function<T, Long> getCaseId, String message) {
        T entity = mapper.selectById(id);
        if (entity == null || !caseId.equals(getCaseId.apply(entity))) {
            throw new BusinessException(ResultCode.NOT_FOUND, message);
        }
        return entity;
    }
}
