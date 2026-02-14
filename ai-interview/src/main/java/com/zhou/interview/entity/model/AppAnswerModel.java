package com.zhou.interview.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/**
 * 面试回复数据记录
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName(value = "ai_interview_app_answer")
public class AppAnswerModel extends BaseDataModel {


    /**
     * 应用id
     */
    @TableField(value = "app_result_id")
    private Long appResultId;

    /**
     * 问题索引
     */
    @TableField(value = "question_idx")
    private Integer questionIdx;

    /**
     * 问题
     */
    @TableField(value = "question")
    private String question;

    /**
     * 问题类别
     */
    @TableField(value = "category")
    private String category;

    /**
     * 用户回答
     */
    @TableField(value = "answer")
    private String answer;

    /**
     * 评分
     */
    @TableField(value = "score")
    private BigDecimal score;

    /**
     * 反馈
     */
    @TableField(value = "feedback")
    private String feedback;

    /**
     * 参考答案
     */
    @TableField(value = "reference_answer")
    private String referenceAnswer;

    /**
     * 关键点
     */
    @TableField(value = "key_point")
    private String keyPoint;

}