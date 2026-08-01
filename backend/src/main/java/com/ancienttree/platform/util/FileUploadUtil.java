package com.ancienttree.platform.util;

import com.ancienttree.platform.common.dto.FileUploadResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 文件上传工具类（与具体业务表解耦，按「存储分类 + 日期」落盘）。
 */
public class FileUploadUtil {

    private static final Pattern SAFE_CATEGORY = Pattern.compile("^[a-zA-Z0-9_-]{1,64}$");

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
            ".jpg", ".jpeg", ".png", ".gif", ".webp", ".pdf",
            ".doc", ".docx", ".xls", ".xlsx", ".txt", ".zip"
    );

    private static String uploadDir;

    public static void setUploadDir(String dir) {
        uploadDir = dir;
    }

    public static String getUploadDir() {
        if (uploadDir == null) {
            throw new IllegalStateException("上传目录未初始化");
        }
        return uploadDir;
    }

    /**
     * 上传文件到「根目录 / 分类 / 日期」子目录下。
     *
     * @param file     上传文件
     * @param category 存储分类（仅字母数字下划线短横线，如 cases、attachments）；非法时退化为 {@code misc}
     */
    public static FileUploadResponse uploadFile(MultipartFile file, String category) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        String extension = getFileExtension(originalFilename).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("不支持的文件类型: " + extension);
        }

        String safeCategory = (category != null && SAFE_CATEGORY.matcher(category).matches())
                ? category
                : "misc";

        Path basePath = Paths.get(uploadDir).toAbsolutePath().normalize();
        String dateFolder = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        Path uploadPath = basePath.resolve(safeCategory).resolve(dateFolder).normalize();

        if (!uploadPath.startsWith(basePath)) {
            throw new SecurityException("非法路径访问");
        }

        Files.createDirectories(uploadPath);

        String safeFileName = System.currentTimeMillis() + "_" + Paths.get(originalFilename).getFileName();
        Path filePath = uploadPath.resolve(safeFileName).normalize();

        if (!filePath.startsWith(basePath)) {
            throw new SecurityException("非法文件名");
        }

        file.transferTo(filePath.toFile());

        String relative = safeCategory + "/" + dateFolder + "/" + safeFileName;
        FileUploadResponse response = new FileUploadResponse();
        response.setFilePath(relative);
        response.setFileName(originalFilename);
        response.setFileSize(file.getSize());
        response.setFileType(extension);
        response.setUploadTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        return response;
    }

    private static String getFileExtension(String fileName) {
        int lastDotIndex = fileName.lastIndexOf('.');
        return (lastDotIndex > 0) ? fileName.substring(lastDotIndex) : "";
    }

    public static void deleteFile(String filePath) {
        try {
            File file = new File(filePath);
            if (file.exists()) {
                file.delete();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
