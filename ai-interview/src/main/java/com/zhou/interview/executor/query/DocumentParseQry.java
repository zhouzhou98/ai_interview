package com.zhou.interview.executor.query;

import com.zhou.interview.entity.enums.ResultCodeEnums;
import com.zhou.interview.exception.BizException;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.apache.tika.extractor.EmbeddedDocumentExtractor;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.Parser;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.xml.sax.ContentHandler;
import org.xml.sax.SAXException;
import org.apache.tika.parser.pdf.PDFParserConfig;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.stream.Collectors;
@Slf4j
@Component
public class DocumentParseQry {
    private static final int MAX_TEXT_LENGTH = 5 * 1024 * 1024;

    private static final String HASH_ALGORITHM = "SHA-256";

    /**
     * 清理和规范化文本内容
     *
     * 格式级清理：
     * - 规范化换行符
     * - 去除连续多个空行
     * - 去除行首行尾多余空格
     *
     * 语义级过滤（简历场景化）：
     * - 去除图片文件名（整行匹配，防止误杀）
     * - 去除 Tika PDF 临时文件路径
     * - 去除 HTTP 图片链接
     * - 去除只有符号的分隔线
     *
     * 作为 RAG/AI 分析前的"保险层"，确保文本质量
     *
     * @param text 原始文本
     * @return 清理后的文本
     */
    public String cleanText(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }

        return text
                // ========== 语义过滤层（简历场景化）==========
                // 1. 去除图片文件名（整行匹配，防止误删正文中的字符串）
                .replaceAll("(?m)^image\\d+\\.(png|jpg|jpeg|gif)$", "")

                // 2. 去除 Tika PDF 临时文件路径
                .replaceAll("file:///.*?\\.html\\?query=\\d+", "")

                // 3. 去除 HTTP/HTTPS 图片链接
                .replaceAll("https?://[^\\s]*?\\.(png|jpe?g|gif|bmp|webp)", "")

                // 4. 去除只有符号的分隔线（整行匹配）
                .replaceAll("(?m)^[-_*=]{3,}$", "")

                // ========== 格式清理层 ==========
                // 5. 规范化换行符
                .replaceAll("\\r\\n", "\n")
                .replaceAll("\\r", "\n")

                // 6. 去除连续多个空行，保留最多两个
                .replaceAll("\\n{3,}", "\n\n")

                // 7. 去除行首行尾多余空格
                .lines()
                .map(String::strip)
                .filter(line -> !line.isEmpty()) // 过滤空行（由语义过滤产生的）
                .collect(Collectors.joining("\n"))
                .strip();
    }

    /**
     * 清理文本并限制最大长度
     *
     * @param text      原始文本
     * @param maxLength 最大长度
     * @return 清理后的文本（可能被截断）
     */
    public String cleanTextWithLimit(String text, int maxLength) {
        String cleaned = cleanText(text);
        if (cleaned.length() > maxLength) {
            return cleaned.substring(0, maxLength);
        }
        return cleaned;
    }

    /**
     * 清理文本并移除所有换行符（转为空格）
     * 适用于需要单行显示的场景
     *
     * @param text 原始文本
     * @return 单行文本
     */
    public String cleanToSingleLine(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }

        return text
                .replaceAll("\\r\\n", " ")
                .replaceAll("\\r", " ")
                .replaceAll("\\n", " ")
                .replaceAll("\\s+", " ")
                .strip();
    }

    /**
     * 移除 HTML 标签
     *
     * @param text 可能包含 HTML 的文本
     * @return 纯文本
     */
    public String stripHtml(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }

        return text
                .replaceAll("<[^>]+>", " ")
                .replaceAll("&nbsp;", " ")
                .replaceAll("&amp;", "&")
                .replaceAll("&lt;", "<")
                .replaceAll("&gt;", ">")
                .replaceAll("&quot;", "\"")
                .replaceAll("\\s+", " ")
                .strip();
    }

    /**
     * 解析字节数组形式的文件内容
     *
     * @param fileBytes 文件字节数组
     * @param filename  原始文件名（用于日志）
     * @return 提取的文本内容
     */
    public String parseContent(byte[] fileBytes) {


        try (InputStream inputStream = new ByteArrayInputStream(fileBytes)) {
            var content = parseContent(inputStream);
            var cleanedContent = this.cleanText(content);
            log.info("文件解析成功，提取文本长度: {} 字符", cleanedContent.length());
            return cleanedContent;
        } catch (IOException | TikaException | SAXException e) {
            log.error("文件解析失败: {}", e.getMessage(), e);
            throw new BizException(ResultCodeEnums.SYSTEM_EXECUTION_ERROR.getCode(), "文件解析失败: " + e.getMessage());
        }
    }

    /**
     * 核心解析方法：使用显式 Parser + Context 方式解析文档
     *
     * 优化点：
     * 1. 使用 BodyContentHandler 只提取正文内容
     * 2. 禁用 EmbeddedDocumentExtractor，不解析嵌入资源（图片、附件）
     * 3. 配置 PDFParserConfig，关闭图片和注释提取
     * 4. 显式指定 Parser 到 Context，增强健壮性
     *
     * @param inputStream 文件输入流
     * @return 提取的文本内容
     * @throws IOException     IO 异常
     * @throws TikaException   Tika 解析异常
     * @throws SAXException    SAX 解析异常
     */
    private String parseContent(InputStream inputStream) throws IOException, TikaException, SAXException {
        // 1. 创建自动检测解析器
        var parser = new AutoDetectParser();

        // 2. 创建内容处理器，只接收正文，限制最大长度为 5MB
        var handler = new BodyContentHandler(MAX_TEXT_LENGTH);

        // 3. 创建元数据对象
        var metadata = new Metadata();

        // 4. 创建解析上下文
        var context = new ParseContext();

        // 5. 显式指定 Parser 到 Context（增强健壮性）
        context.set(Parser.class, parser);

        // 6. 禁用嵌入文档解析（适配 Tika 3.2.6，采用匿名类实现）
        context.set(EmbeddedDocumentExtractor.class, new EmbeddedDocumentExtractor() {
            @Override
            public boolean shouldParseEmbedded(Metadata metadata) {
                return false;
            }
            @Override
            public void parseEmbedded(InputStream inputStream, ContentHandler contentHandler, Metadata metadata, boolean outputHtml) {
                // 不做任何处理
            }
        });

        // 7. PDF 专用配置：关闭图片提取
        var pdfConfig = new PDFParserConfig();
        pdfConfig.setExtractInlineImages(false);
        context.set(PDFParserConfig.class, pdfConfig);

        // 8. 执行解析
        parser.parse(inputStream, handler, metadata, context);

        // 9. 返回提取的文本内容
        return handler.toString();
    }

    /**
     * 检测文件的 MIME 类型
     * 使用 Tika 进行基于内容的检测，比 HTTP 头部更准确
     *
     * @param file MultipartFile 文件
     * @return MIME 类型字符串
     */
    public String detectContentType(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            var tika = new Tika();
            return tika.detect(inputStream, file.getOriginalFilename());
        } catch (IOException e) {
            log.warn("无法检测文件类型，使用 Content-Type 头部: {}", e.getMessage());
            return file.getContentType();
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }

    public String calculateHash(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
            byte[] hashBytes = digest.digest(data);
            return bytesToHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            log.error("哈希算法不支持: {}", HASH_ALGORITHM);
            throw new BizException(ResultCodeEnums.SYSTEM_EXECUTION_ERROR.getCode(), "计算文件哈希失败");
        }
    }
}
