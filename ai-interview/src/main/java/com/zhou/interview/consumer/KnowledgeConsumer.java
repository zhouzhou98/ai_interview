package com.zhou.interview.consumer;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.zhou.interview.entity.enums.VectorStatusEnums;
import com.zhou.interview.entity.event.KnowledgeEvent;
import com.zhou.interview.entity.model.KnowledgeModel;
import com.zhou.interview.service.IKnowledgeService;
import com.zhou.interview.service.impl.VectorizeService;
import lombok.extern.slf4j.Slf4j;
import org.apache.pulsar.client.api.Message;
import org.apache.pulsar.common.schema.SchemaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.pulsar.annotation.PulsarListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
public class KnowledgeConsumer {

    @Autowired
    private IKnowledgeService knowledgeService;

    @Autowired
    private VectorizeService vectorizeService;

    @PulsarListener(
            subscriptionName = "knowledge-sub",
            topics = "knowledge-topic",
            schemaType = SchemaType.JSON,
            negativeAckRedeliveryBackoff = "negativeAckRedeliveryBackoff",
            ackTimeoutRedeliveryBackoff = "ackTimeoutRedeliveryBackoff"
    )
    public void consume(Message<KnowledgeEvent>  message) {
        var event = message.getValue();
        if (event == null) {
            log.error("收到无效的消息: {}", message);
            return;
        }
        log.info("收到知识库向量化结果: {}", event.getKnowledgeId());

        // 从数据库获取具体的结果值
        var knowledge = knowledgeService.getById(event.getKnowledgeId());
        if (knowledge == null) {
            log.error("知识库不存在: {}", event.getKnowledgeId());
            return;
        }

        var knowledgeId = knowledge.getId();

        updateVectorStatus(knowledgeId, VectorStatusEnums.PROCESSING.getCode());

        // 数据向量化
        vectorizeService.vectorize(knowledgeId);

//        updateVectorStatus(knowledgeId, VectorStatusEnums.COMPLETED.getCode());

    }

    private void updateVectorStatus(Long knowledgeId, Integer vectorStatus) {
        UpdateWrapper<KnowledgeModel> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda()
                .eq(KnowledgeModel::getId, knowledgeId)
                .set(KnowledgeModel::getVectorStatus, vectorStatus);
        knowledgeService.update(updateWrapper);
    }
}
