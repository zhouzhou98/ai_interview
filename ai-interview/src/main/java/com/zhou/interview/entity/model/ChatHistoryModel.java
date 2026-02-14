package com.zhou.interview.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName(value = "ai_interview_chat_history")
public class ChatHistoryModel extends BaseDataModel {


    /**
     * 会话应用id
     */
    @TableField(value = "app_id")
    private Long appId;

    /**
     * 消息内容
     */
    @TableField(value = "content")
    private String content;

    /**
     * 0 用户 1 ai
     */
    @TableField(value = "chat_type")
    private Integer chatType;

    /**
     * 0 未完成 1 完成
     */
    @TableField(value = "is_completed")
    private Integer isCompleted;

}