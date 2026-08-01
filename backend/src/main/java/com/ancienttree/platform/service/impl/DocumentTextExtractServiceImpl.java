package com.ancienttree.platform.service.impl;

import com.ancienttree.platform.common.exception.BusinessException;
import com.ancienttree.platform.service.DocumentTextExtractService;
import com.ancienttree.platform.vo.DocumentTextExtractResultVO;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.Locale;

@Service
public class DocumentTextExtractServiceImpl implements DocumentTextExtractService {

    private static final long MAX_FILE_SIZE = 20L * 1024L * 1024L;
    private static final int MIN_PDF_TEXT_LENGTH = 50;

    @Override
    public DocumentTextExtractResultVO extractText(MultipartFile file) {
        validateFile(file);
        String originalFilename = file.getOriginalFilename().trim();
        String safeFilename = Paths.get(originalFilename).getFileName().toString();
        String fileType = getFileType(safeFilename);

        DocumentTextExtractResultVO result = new DocumentTextExtractResultVO();
        result.setFileName(safeFilename);
        result.setFileType(fileType);
        result.setOcrUsed(false);

        try {
            String text = switch (fileType) {
                case "txt" -> extractTxt(file);
                case "docx" -> extractDocx(file, result);
                case "pdf" -> extractPdf(file);
                default -> throw new BusinessException(400, "仅支持 txt、docx、pdf 文件");
            };
            text = text == null ? "" : text.trim();
            result.setText(text);
            result.setExtractedTextLength(text.length());
            return result;
        } catch (BusinessException e) {
            throw e;
        } catch (IOException e) {
            throw new BusinessException(400, fileType + " 文件解析失败，请检查文件内容");
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "请选择上传文件");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException(400, "文件大小不能超过 20MB");
        }
        String filename = file.getOriginalFilename();
        if (!StringUtils.hasText(filename)) {
            throw new BusinessException(400, "文件名不合法");
        }
        String trimmed = filename.trim();
        if (trimmed.contains("..") || trimmed.contains("/") || trimmed.contains("\\")) {
            throw new BusinessException(400, "文件名不合法");
        }
        String fileType = getFileType(trimmed);
        if (!"txt".equals(fileType) && !"docx".equals(fileType) && !"pdf".equals(fileType)) {
            throw new BusinessException(400, "仅支持 txt、docx、pdf 文件");
        }
    }

    private String extractTxt(MultipartFile file) throws IOException {
        byte[] bytes = file.getBytes();
        try {
            return decode(bytes, StandardCharsets.UTF_8);
        } catch (CharacterCodingException e) {
            try {
                return decode(bytes, Charset.forName("GBK"));
            } catch (CharacterCodingException gbkException) {
                throw new BusinessException(400, "txt 编码读取失败，请使用 UTF-8 或 GBK 编码");
            }
        }
    }

    private String extractDocx(MultipartFile file, DocumentTextExtractResultVO result) throws IOException {
        StringBuilder builder = new StringBuilder();
        try (XWPFDocument document = new XWPFDocument(file.getInputStream())) {
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                appendLine(builder, paragraph.getText());
            }
            for (XWPFTable table : document.getTables()) {
                for (XWPFTableRow row : table.getRows()) {
                    StringBuilder rowText = new StringBuilder();
                    for (XWPFTableCell cell : row.getTableCells()) {
                        if (!rowText.isEmpty()) {
                            rowText.append('\t');
                        }
                        rowText.append(cell.getText());
                    }
                    appendLine(builder, rowText.toString());
                }
            }
            if (!document.getAllPictures().isEmpty()) {
                result.getWarnings().add("Word 中的图片内容未进行 OCR 识别");
            }
        } catch (IOException e) {
            throw new BusinessException(400, "docx 解析失败，请检查文件内容");
        }
        return builder.toString();
    }

    private String extractPdf(MultipartFile file) throws IOException {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            String text = new PDFTextStripper().getText(document);
            if (effectiveLength(text) < MIN_PDF_TEXT_LENGTH) {
                throw new BusinessException(400, "未能从 PDF 中提取有效文本，该文件可能为扫描版，请先使用 OCR 工具识别为文本后再抽取，或后续配置 OCR 服务。");
            }
            return text;
        } catch (BusinessException e) {
            throw e;
        } catch (IOException e) {
            throw new BusinessException(400, "pdf 解析失败，请检查文件内容");
        }
    }

    private String decode(byte[] bytes, Charset charset) throws CharacterCodingException {
        return charset.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(bytes))
                .toString();
    }

    private int effectiveLength(String text) {
        if (!StringUtils.hasText(text)) {
            return 0;
        }
        return text.replaceAll("\\s+", "").length();
    }

    private void appendLine(StringBuilder builder, String text) {
        if (StringUtils.hasText(text)) {
            if (!builder.isEmpty()) {
                builder.append('\n');
            }
            builder.append(text.trim());
        }
    }

    private String getFileType(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == filename.length() - 1) {
            return "";
        }
        return filename.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    }
}
