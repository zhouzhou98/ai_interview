package com.zhou.interview.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 知识库
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName(value = "ai_interview_knowledge")
public class KnowledgeModel extends BaseDataModel {


    /**
     * 文件哈希
     */
    @TableField(value = "file_hash")
    private String fileHash;

    /**
     * 文件名
     */
    @TableField(value = "filename")
    private String filename;

    /**
     * 分类 / 分组
     */
    @TableField(value = "category")
    private String category;

    /**
     * 原始文件名
     */
    @TableField(value = "original_filename")
    private String originalFilename;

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
     * 向量化状态
     */
    @TableField(value = "vector_status")
    private Integer vectorStatus;

    /**
     * 向量化错误信息
     */
    @TableField(value = "vector_error")
    private String vectorError;

    /**
     * 分块数量
     */
    @TableField(value = "chunk_count")
    private Integer chunkCount;

    @TableField(value = "content")
    private String content;

}