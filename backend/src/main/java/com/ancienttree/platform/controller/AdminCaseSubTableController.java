package com.ancienttree.platform.controller;

import com.ancienttree.platform.common.Result;
import com.ancienttree.platform.entity.CaseCause;
import com.ancienttree.platform.entity.CaseEffect;
import com.ancienttree.platform.entity.CaseImage;
import com.ancienttree.platform.entity.CaseMeasure;
import com.ancienttree.platform.entity.CaseSymptom;
import com.ancienttree.platform.service.AdminCaseSubTableService;
import com.ancienttree.platform.vo.ImageUploadVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 管理端案例子表维护接口。
 */
@RestController
@RequestMapping("/admin/cases/{caseId}")
@Tag(name = "管理员案例子表管理", description = "管理端症状、原因、措施、效果、图片信息维护接口")
public class AdminCaseSubTableController {

    private final AdminCaseSubTableService adminCaseSubTableService;

    public AdminCaseSubTableController(AdminCaseSubTableService adminCaseSubTableService) {
        this.adminCaseSubTableService = adminCaseSubTableService;
    }

    @GetMapping("/symptoms")
    @Operation(summary = "查询症状列表", description = "按是否主要症状倒序、ID升序返回指定案例的症状信息。")
    public Result<List<CaseSymptom>> listSymptoms(
            @Parameter(description = "案例ID", required = true, example = "1") @PathVariable Long caseId) {
        return Result.success(adminCaseSubTableService.listSymptoms(caseId));
    }

    @PostMapping("/symptoms")
    @Operation(summary = "新增症状", description = "新增指定案例的症状信息，caseId 以路径参数为准。")
    public Result<CaseSymptom> createSymptom(
            @Parameter(description = "案例ID", required = true, example = "1") @PathVariable Long caseId,
            @RequestBody(required = false) CaseSymptom symptom) {
        return Result.success(adminCaseSubTableService.createSymptom(caseId, symptom));
    }

    @PutMapping("/symptoms/{id}")
    @Operation(summary = "编辑症状", description = "编辑指定案例下的症状信息，会校验记录归属。")
    public Result<CaseSymptom> updateSymptom(
            @Parameter(description = "案例ID", required = true, example = "1") @PathVariable Long caseId,
            @Parameter(description = "症状ID", required = true, example = "1") @PathVariable Long id,
            @RequestBody(required = false) CaseSymptom symptom) {
        return Result.success(adminCaseSubTableService.updateSymptom(caseId, id, symptom));
    }

    @DeleteMapping("/symptoms/{id}")
    @Operation(summary = "删除症状", description = "删除指定案例下的症状信息，会校验记录归属。")
    public Result<Void> deleteSymptom(
            @Parameter(description = "案例ID", required = true, example = "1") @PathVariable Long caseId,
            @Parameter(description = "症状ID", required = true, example = "1") @PathVariable Long id) {
        adminCaseSubTableService.deleteSymptom(caseId, id);
        return Result.success();
    }

    @GetMapping("/causes")
    @Operation(summary = "查询原因列表", description = "按是否主要原因倒序、ID升序返回指定案例的衰弱原因。")
    public Result<List<CaseCause>> listCauses(
            @Parameter(description = "案例ID", required = true, example = "1") @PathVariable Long caseId) {
        return Result.success(adminCaseSubTableService.listCauses(caseId));
    }

    @PostMapping("/causes")
    @Operation(summary = "新增原因", description = "新增指定案例的衰弱原因，caseId 以路径参数为准。")
    public Result<CaseCause> createCause(
            @Parameter(description = "案例ID", required = true, example = "1") @PathVariable Long caseId,
            @RequestBody(required = false) CaseCause cause) {
        return Result.success(adminCaseSubTableService.createCause(caseId, cause));
    }

    @PutMapping("/causes/{id}")
    @Operation(summary = "编辑原因", description = "编辑指定案例下的衰弱原因，会校验记录归属。")
    public Result<CaseCause> updateCause(
            @Parameter(description = "案例ID", required = true, example = "1") @PathVariable Long caseId,
            @Parameter(description = "原因ID", required = true, example = "1") @PathVariable Long id,
            @RequestBody(required = false) CaseCause cause) {
        return Result.success(adminCaseSubTableService.updateCause(caseId, id, cause));
    }

    @DeleteMapping("/causes/{id}")
    @Operation(summary = "删除原因", description = "删除指定案例下的衰弱原因，会校验记录归属。")
    public Result<Void> deleteCause(
            @Parameter(description = "案例ID", required = true, example = "1") @PathVariable Long caseId,
            @Parameter(description = "原因ID", required = true, example = "1") @PathVariable Long id) {
        adminCaseSubTableService.deleteCause(caseId, id);
        return Result.success();
    }

    @GetMapping("/measures")
    @Operation(summary = "查询措施列表", description = "按措施顺序升序、ID升序返回指定案例的养护措施。")
    public Result<List<CaseMeasure>> listMeasures(
            @Parameter(description = "案例ID", required = true, example = "1") @PathVariable Long caseId) {
        return Result.success(adminCaseSubTableService.listMeasures(caseId));
    }

    @PostMapping("/measures")
    @Operation(summary = "新增措施", description = "新增指定案例的养护措施，caseId 以路径参数为准。")
    public Result<CaseMeasure> createMeasure(
            @Parameter(description = "案例ID", required = true, example = "1") @PathVariable Long caseId,
            @RequestBody(required = false) CaseMeasure measure) {
        return Result.success(adminCaseSubTableService.createMeasure(caseId, measure));
    }

    @PutMapping("/measures/{id}")
    @Operation(summary = "编辑措施", description = "编辑指定案例下的养护措施，会校验记录归属。")
    public Result<CaseMeasure> updateMeasure(
            @Parameter(description = "案例ID", required = true, example = "1") @PathVariable Long caseId,
            @Parameter(description = "措施ID", required = true, example = "1") @PathVariable Long id,
            @RequestBody(required = false) CaseMeasure measure) {
        return Result.success(adminCaseSubTableService.updateMeasure(caseId, id, measure));
    }

    @DeleteMapping("/measures/{id}")
    @Operation(summary = "删除措施", description = "删除指定案例下的养护措施，会校验记录归属。")
    public Result<Void> deleteMeasure(
            @Parameter(description = "案例ID", required = true, example = "1") @PathVariable Long caseId,
            @Parameter(description = "措施ID", required = true, example = "1") @PathVariable Long id) {
        adminCaseSubTableService.deleteMeasure(caseId, id);
        return Result.success();
    }

    @GetMapping("/effects")
    @Operation(summary = "查询效果列表", description = "按ID升序返回指定案例的效果评估。")
    public Result<List<CaseEffect>> listEffects(
            @Parameter(description = "案例ID", required = true, example = "1") @PathVariable Long caseId) {
        return Result.success(adminCaseSubTableService.listEffects(caseId));
    }

    @PostMapping("/effects")
    @Operation(summary = "新增效果", description = "新增指定案例的效果评估，caseId 以路径参数为准。")
    public Result<CaseEffect> createEffect(
            @Parameter(description = "案例ID", required = true, example = "1") @PathVariable Long caseId,
            @RequestBody(required = false) CaseEffect effect) {
        return Result.success(adminCaseSubTableService.createEffect(caseId, effect));
    }

    @PutMapping("/effects/{id}")
    @Operation(summary = "编辑效果", description = "编辑指定案例下的效果评估，会校验记录归属。")
    public Result<CaseEffect> updateEffect(
            @Parameter(description = "案例ID", required = true, example = "1") @PathVariable Long caseId,
            @Parameter(description = "效果ID", required = true, example = "1") @PathVariable Long id,
            @RequestBody(required = false) CaseEffect effect) {
        return Result.success(adminCaseSubTableService.updateEffect(caseId, id, effect));
    }

    @DeleteMapping("/effects/{id}")
    @Operation(summary = "删除效果", description = "删除指定案例下的效果评估，会校验记录归属。")
    public Result<Void> deleteEffect(
            @Parameter(description = "案例ID", required = true, example = "1") @PathVariable Long caseId,
            @Parameter(description = "效果ID", required = true, example = "1") @PathVariable Long id) {
        adminCaseSubTableService.deleteEffect(caseId, id);
        return Result.success();
    }

    @GetMapping("/images")
    @Operation(summary = "查询图片信息列表", description = "按排序号升序、ID升序返回指定案例的图片信息。")
    public Result<List<CaseImage>> listImages(
            @Parameter(description = "案例ID", required = true, example = "1") @PathVariable Long caseId) {
        return Result.success(adminCaseSubTableService.listImages(caseId));
    }

    @PostMapping("/images/upload-file")
    @Operation(summary = "上传案例图片文件", description = "只上传图片文件并返回 imagePath/imageUrl，不创建 case_image 元数据记录。")
    public Result<ImageUploadVO> uploadImageFile(
            @Parameter(description = "案例ID", required = true, example = "1") @PathVariable Long caseId,
            @Parameter(description = "图片文件", required = true) @RequestParam("file") MultipartFile file,
            @Parameter(description = "图片类型，可选") @RequestParam(required = false) String imageType,
            @Parameter(description = "图片标题，可选") @RequestParam(required = false) String imageTitle,
            HttpServletRequest request) {
        return Result.success(adminCaseSubTableService.uploadImageFile(caseId, file, imageType, imageTitle, request));
    }

    @PostMapping("/images")
    @Operation(summary = "新增图片信息", description = "只新增图片元数据，不处理文件上传，caseId 以路径参数为准。")
    public Result<CaseImage> createImage(
            @Parameter(description = "案例ID", required = true, example = "1") @PathVariable Long caseId,
            @RequestBody(required = false) CaseImage image) {
        return Result.success(adminCaseSubTableService.createImage(caseId, image));
    }

    @PutMapping("/images/{id}")
    @Operation(summary = "编辑图片信息", description = "编辑指定案例下的图片元数据，会校验记录归属。")
    public Result<CaseImage> updateImage(
            @Parameter(description = "案例ID", required = true, example = "1") @PathVariable Long caseId,
            @Parameter(description = "图片ID", required = true, example = "1") @PathVariable Long id,
            @RequestBody(required = false) CaseImage image) {
        return Result.success(adminCaseSubTableService.updateImage(caseId, id, image));
    }

    @DeleteMapping("/images/{id}")
    @Operation(summary = "删除图片信息", description = "只删除图片元数据，不删除实际文件，会校验记录归属。")
    public Result<Void> deleteImage(
            @Parameter(description = "案例ID", required = true, example = "1") @PathVariable Long caseId,
            @Parameter(description = "图片ID", required = true, example = "1") @PathVariable Long id) {
        adminCaseSubTableService.deleteImage(caseId, id);
        return Result.success();
    }
}
