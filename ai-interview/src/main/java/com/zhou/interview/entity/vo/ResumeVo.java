package com.zhou.interview.entity.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ResumeVo {

    private Long id;

    /**
     * 用户主键
     */
    private Long userId;

    /**
     * 文件内容的SHA-256哈希值
     */
    private String fileHash;

    /**
     * 原始文件名
     */
    private String originalFileName;

    /**
     * 文件大小
     */
    private String fileSize;

    /**
     * 文件类型
     */
    private String contentType;

    /**
     * oss路径
     */
    private String ossUrl;

    /**
     * 解析后的简历文本
     */
    private String resumeText;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
