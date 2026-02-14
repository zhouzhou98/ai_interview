package com.zhou.interview.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 简历评测结果表
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName(value = "ai_interview_resume_analyze")
public class ResumeAnalyzeModel extends BaseEntityDataModel {
    /**
     * 简历id
     */
    @TableId(value = "resume_id", type = IdType.INPUT)
    private Long resumeId;

    /**
     * 总分
     */
    @TableField(value = "overall_score")
    private BigDecimal overallScore;

    /**
     * 内容完整性
     */
    @TableField(value = "content_score")
    private BigDecimal contentScore;

    /**
     * 结构清晰度
     */
    @TableField(value = "structure_score")
    private BigDecimal structureScore;

    /**
     * 技能匹配度
     */
    @TableField(value = "skill_match_score")
    private BigDecimal skillMatchScore;

    /**
     * 表达专业性
     */
    @TableField(value = "expression_score")
    private BigDecimal expressionScore;

    /**
     * 项目经验
     */
    @TableField(value = "project_score")
    private BigDecimal projectScore;

    /**
     * 简历摘要
     */
    @TableField(value = "summary")
    private String summary;

    /**
     * 有点列表
     */
    @TableField(value = "strengths")
    private String strengths;

    /**
     * 改进建议
     */
    @TableField(value = "suggetions")
    private String suggetions;

}