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
public class KnowledgeVo {
    private Long id;
    private String fileHash;
    private String filename;
    private String fileSize;
    private String contentType;
    private String ossUrl;
    private Integer vectorStatus;
    private String vectorError;
    private Integer chunkCount;
    private String content;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
