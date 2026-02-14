package com.zhou.interview.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * ai简历表
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName(value = "ai_interview_resume")
public class ResumeModel extends BaseDataModel {


    /**
     * 用户主键
     */
    @TableField(value = "user_id")
    private Long userId;

    /**
     * 文件内容的SHA-256哈希值
     */
    @TableField(value = "file_hash")
    private String fileHash;

    /**
     * 原始文件名
     */
    @TableField(value = "original_file_name")
    private String originalFileName;

    /**
     * 文件大小
     */
    @TableField(value = "file_size")
    private String fileSize;

    /**
     * 文件类型
     */
    @TableField(value = "content_type")
    private String contentType;

    /**
     * oss路径
     */
    @TableField(value = "oss_url")
    private String ossUrl;

    /**
     * 解析后的简历文本
     */
    @TableField(value = "resume_text")
    private String resumeText;

    /**
     * 分析状态
     */
    @TableField(value = "analyze_status")
    private Integer analyzeStatus;

    /**
     * 分析错误信息
     */
    @TableField(value = "analyze_error_msg")
    private String analyzeErrorMsg;

}