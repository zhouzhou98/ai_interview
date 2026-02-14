package com.zhou.interview.entity.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ResumeDetailVo {
    /**
     * 简历id
     */
    private Long resumeId;

    /**
     * 总分
     */
    private BigDecimal overallScore;

    /**
     * 内容完整性
     */
    private BigDecimal contentScore;

    /**
     * 结构清晰度
     */
    private BigDecimal structureScore;

    /**
     * 技能匹配度
     */
    private BigDecimal skillMatchScore;

    /**
     * 表达专业性
     */
    private BigDecimal expressionScore;

    /**
     * 项目经验
     */
    private BigDecimal projectScore;

    /**
     * 简历摘要
     */
    private String summary;

    /**
     * 有点列表
     */
    private String strengths;

    /**
     * 改进建议
     */
    private String suggetions;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
