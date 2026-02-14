package com.zhou.interview.service.impl;

import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.font.PdfFontFactory.EmbeddingStrategy;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhou.interview.entity.enums.ResultCodeEnums;
import com.zhou.interview.entity.model.ResumeAnalyzeModel;
import com.zhou.interview.entity.model.ResumeModel;
import com.zhou.interview.exception.BizException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
public class PdfService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DeviceRgb HEADER_COLOR = new DeviceRgb(41, 128, 185);
    private static final DeviceRgb SECTION_COLOR = new DeviceRgb(52, 73, 94);

    private Paragraph createSectionTitle(String title) {
        return new Paragraph(title)
                .setFontSize(14)
                .setFontColor(SECTION_COLOR)
                .setMarginTop(10);
    }

    private void addScoreRow(Table table, String dimension, int score, int maxScore) {
        table.addCell(new Cell().add(new Paragraph(dimension)));
        table.addCell(new Cell().add(new Paragraph(score + " / " + maxScore)
                .setFontColor(getScoreColor(score * 100 / maxScore))));
    }

    private DeviceRgb getScoreColor(int score) {
        if (score >= 80) return new DeviceRgb(39, 174, 96);   // 绿色
        if (score >= 60) return new DeviceRgb(241, 196, 15);  // 黄色
        return new DeviceRgb(231, 76, 60);                    // 红色
    }

//    private String getStatusText(InterviewSessionEntity.SessionStatus status) {
//        return switch (status) {
//            case CREATED -> "已创建";
//            case IN_PROGRESS -> "进行中";
//            case COMPLETED -> "已完成";
//            case EVALUATED -> "已评估";
//        };
//    }

    /**
     * 创建支持中文的字体
     */
    private PdfFont createChineseFont() {
        try {
            // 使用项目内嵌字体（保证跨平台一致性）
            var fontStream = getClass().getClassLoader().getResourceAsStream("fonts/ZhuqueFangsong-Regular.ttf");
            if (fontStream != null) {
                byte[] fontBytes = fontStream.readAllBytes();
                fontStream.close();
                log.debug("使用项目内嵌字体: fonts/ZhuqueFangsong-Regular.ttf");
                return PdfFontFactory.createFont(fontBytes, PdfEncodings.IDENTITY_H, EmbeddingStrategy.FORCE_EMBEDDED);
            }

            // 如果字体文件不存在，抛出异常
            log.error("未找到字体文件: fonts/ZhuqueFangsong-Regular.ttf");
            throw new BizException(ResultCodeEnums.EXPORT_PDF_FAILED);

        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("创建中文字体失败: {}", e.getMessage(), e);
            throw new BizException(ResultCodeEnums.EXPORT_PDF_FAILED);
        }
    }

    /**
     * 清理文本中可能导致字体问题的字符
     */
    private String sanitizeText(String text) {
        if (text == null) return "";
        // 移除可能导致问题的特殊字符（如 emoji）
        return text.replaceAll("[\\p{So}\\p{Cs}]", "").trim();
    }

    public byte[] exportResumeAnalysis(ResumeModel resume, ResumeAnalyzeModel analysis) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        var writer = new PdfWriter(baos);
        var pdfDoc = new PdfDocument(writer);
        var document = new Document(pdfDoc);

        // 使用支持中文的字体
        var font = createChineseFont();
        document.setFont(font);

        // 标题
        var title = new Paragraph("简历分析报告")
                .setFontSize(24)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(HEADER_COLOR);
        document.add(title);

        // 基本信息
        document.add(new Paragraph("\n"));
        document.add(createSectionTitle("基本信息"));
        document.add(new Paragraph("文件名: " + resume.getOriginalFileName()));
        document.add(new Paragraph("上传时间: " +
                (resume.getUpdatedAt() != null ? DATE_FORMAT.format(resume.getUpdatedAt()) : "未知")));

        // 总分
        document.add(new Paragraph("\n"));
        document.add(createSectionTitle("综合评分"));
        Paragraph scoreP = new Paragraph("总分: " + analysis.getOverallScore() + " / 100")
                .setFontSize(18)
                .setFontColor(getScoreColor(Integer.parseInt(analysis.getOverallScore().toString())));
        document.add(scoreP);

        // 各维度评分
        document.add(new Paragraph("\n"));
        document.add(createSectionTitle("各维度评分"));

        Table scoreTable = new Table(UnitValue.createPercentArray(new float[]{2, 1}))
                .useAllAvailableWidth();
        addScoreRow(scoreTable, "项目经验", Integer.parseInt(analysis.getProjectScore().toString()) , 40);
        addScoreRow(scoreTable, "技能匹配度", Integer.parseInt(analysis.getSkillMatchScore().toString()), 20);
        addScoreRow(scoreTable, "内容完整性", Integer.parseInt(analysis.getContentScore().toString()), 15);
        addScoreRow(scoreTable, "结构清晰度", Integer.parseInt(analysis.getStructureScore().toString()), 15);
        addScoreRow(scoreTable, "表达专业性", Integer.parseInt(analysis.getExpressionScore().toString()), 10);
        document.add(scoreTable);


        // 简历摘要
        if (analysis.getSummary() != null) {
            document.add(new Paragraph("\n"));
            document.add(createSectionTitle("简历摘要"));
            document.add(new Paragraph(sanitizeText(analysis.getSummary())));
        }

        var strengths = toStringList(analysis.getStrengths());
        if (!strengths.isEmpty()) {
            document.add(new Paragraph("\n"));
            document.add(createSectionTitle("优势亮点"));
            for (String strength : strengths) {
                document.add(new Paragraph("• " + sanitizeText(strength)));
            }
        }

        var suggestions = toStringList(analysis.getSuggetions());
        if (!suggestions.isEmpty()) {
            document.add(new Paragraph("\n"));
            document.add(createSectionTitle("改进建议"));
            for (String suggestion : suggestions) {
                document.add(new Paragraph("• " + sanitizeText(suggestion)));
            }
        }

        document.close();
        return baos.toByteArray();
    }

    private List<String> toStringList(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        var trimmed = raw.trim();
        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            try {
                return OBJECT_MAPPER.readValue(trimmed, new TypeReference<List<String>>() {
                });
            } catch (Exception e) {
                log.warn("解析列表失败，尝试按换行/逗号拆分: {}", trimmed, e);
            }
        }
        return Arrays.stream(trimmed.split("[,;\\r?\\n]+"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
}
