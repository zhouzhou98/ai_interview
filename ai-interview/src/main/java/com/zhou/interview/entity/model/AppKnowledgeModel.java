package com.zhou.interview.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.github.jeffreyning.mybatisplus.anno.MppMultiId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName(value = "ai_interview_app_knowledge")
public class AppKnowledgeModel extends BaseEntityDataModel {
    /**
     * 应用id
     */
    @MppMultiId
    @TableField(value = "app_id")
    private Long appId;

    /**
     * 知识库id
     */
    @MppMultiId
    @TableField(value = "knowledge_id")
    private Long knowledgeId;

}