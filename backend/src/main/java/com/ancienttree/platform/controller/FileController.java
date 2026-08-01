package com.ancienttree.platform.controller;

import com.ancienttree.platform.config.UploadProperties;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

@RestController
@RequestMapping("/file")
@Tag(name = "文件管理", description = "文件上传、下载等操作")
@Slf4j
public class FileController {

    private final UploadProperties uploadProperties;

    public FileController(UploadProperties uploadProperties) {
        this.uploadProperties = uploadProperties;
    }

    @GetMapping(value = "/download", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    @Operation(summary = "下载文件")
    public ResponseEntity<Resource> downloadFile(@RequestParam String path) {
        log.info("文件下载请求，path={}", path);

        try {
            if (path.contains("..") || path.contains("../") || path.contains("..\\")) {
                return ResponseEntity.badRequest().build();
            }

            Path baseDir = Paths.get(uploadProperties.getUploadDir())
                    .toAbsolutePath()
                    .normalize();
            Path filePath = baseDir.resolve(path).normalize();

            if (!filePath.startsWith(baseDir)) {
                return ResponseEntity.badRequest().build();
            }

            if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }

            Resource resource = new FileSystemResource(filePath.toFile());
            String fileName = filePath.getFileName().toString();
            String encodedFileName = URLEncoder
                    .encode(fileName, StandardCharsets.UTF_8)
                    .replaceAll("\\+", "%20");

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(resource.contentLength())
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename*=UTF-8''" + encodedFileName)
                    .body(resource);
        } catch (Exception e) {
            log.error("文件下载失败，path={}", path, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/view")
    @Operation(summary = "预览上传文件")
    public ResponseEntity<Resource> viewFile(@RequestParam String path) {
        try {
            Path filePath = resolveSafeFilePath(path);
            if (filePath == null) {
                return ResponseEntity.badRequest().build();
            }
            if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }

            Resource resource = new FileSystemResource(filePath.toFile());
            return ResponseEntity.ok()
                    .contentType(resolveMediaType(filePath))
                    .contentLength(resource.contentLength())
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                    .body(resource);
        } catch (Exception e) {
            log.error("文件预览失败，path={}", path, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    private Path resolveSafeFilePath(String path) {
        if (path == null || path.isBlank() || path.contains("..") || path.contains("../") || path.contains("..\\")) {
            return null;
        }
        Path baseDir = Paths.get(uploadProperties.getUploadDir())
                .toAbsolutePath()
                .normalize();
        Path filePath = baseDir.resolve(path).normalize();
        return filePath.startsWith(baseDir) ? filePath : null;
    }

    private MediaType resolveMediaType(Path filePath) {
        String fileName = filePath.getFileName().toString().toLowerCase(Locale.ROOT);
        if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
            return MediaType.IMAGE_JPEG;
        }
        if (fileName.endsWith(".png")) {
            return MediaType.IMAGE_PNG;
        }
        if (fileName.endsWith(".webp")) {
            return MediaType.parseMediaType("image/webp");
        }
        return MediaType.APPLICATION_OCTET_STREAM;
    }
}
