package com.zhou.interview.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName(value = "ai_interview_app_result")
public class AppResultModel extends BaseDataModel {


    /**
     * 应用id
     */
    @TableField(value = "app_id")
    private Long appId;

    /**
     * 简历id
     */
    @TableField(value = "resume_id")
    private Long resumeId;

    /**
     * 问题总数
     */
    @TableField(value = "total_question")
    private Integer totalQuestion;

    /**
     * 当前问题索引
     */
    @TableField(value = "current_question_idx")
    private Integer currentQuestionIdx;

    /**
     * '0 CREATED 1 IN_PROGRESS 2 COMPLETED 3 EVALUATED'
     */
    @TableField(value = "`status`")
    private Integer status;

    /**
     * 问题列表
     */
    @TableField(value = "question")
    private String question;

    /**
     * 总分
     */
    @TableField(value = "overall_score")
    private BigDecimal overallScore;

    /**
     * 总体评价
     */
    @TableField(value = "overall_feedback")
    private String overallFeedback;

    /**
     * 优势
     */
    @TableField(value = "strength")
    private String strength;

    /**
     * 改进建议
     */
    @TableField(value = "suggetion")
    private String suggetion;

    /**
     * 参考答案
     */
    @TableField(value = "reference_answer")
    private String referenceAnswer;

    /**
     * 评估状态
     */
    @TableField(value = "evaluate_status")
    private Integer evaluateStatus;

    /**
     * 评估错误信息
     */
    @TableField(value = "evaluate_error")
    private String evaluateError;

    @TableField(value = "categroy_score")
    private String categroyScore;

    @TableField(value = "improvement")
    private String improvement;

    /**
     * 完成时间
     */
    @TableField(value = "completed_at")
    private LocalDateTime completedAt;

}