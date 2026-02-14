package com.zhou.interview.consumer;


import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.zhou.interview.entity.enums.VectorStatusEnums;
import com.zhou.interview.entity.event.AppResultEvent;
import com.zhou.interview.entity.model.AppResultModel;
import com.zhou.interview.service.IAppResultService;
import com.zhou.interview.service.impl.EvaluateService;
import lombok.extern.slf4j.Slf4j;
import org.apache.pulsar.client.api.Message;
import org.apache.pulsar.common.schema.SchemaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.pulsar.annotation.PulsarListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
public class AppResultConsumer {

    @Autowired
    private IAppResultService appResultService;

    @Autowired
    private EvaluateService evaluateService;


    @PulsarListener(
        subscriptionName = "interview-sub",
        topics = "interview-topic",
        schemaType = SchemaType.JSON,
        negativeAckRedeliveryBackoff = "negativeAckRedeliveryBackoff",
        ackTimeoutRedeliveryBackoff = "ackTimeoutRedeliveryBackoff"
    )
    public void consume(Message<AppResultEvent>  message) {
        var event = message.getValue();
        if (event == null) {
            log.error("收到无效的消息: {}", message);
            return;
        }
        log.info("收到面试评估结果: {}", event);
        var appResultId = event.getAppResultId();
        log.info("开始处理面试评估任务: {}", appResultId);

        // 更新面试状态
        UpdateWrapper<AppResultModel> updateWrapper = new UpdateWrapper<>();
        updateWrapper
            .lambda()
            .eq(AppResultModel::getId, appResultId)
            .set(AppResultModel::getStatus, VectorStatusEnums.PROCESSING.getCode());
        appResultService.update(updateWrapper);

        // 提交评估
        evaluateService.commitEvaluate(appResultId);
    }
}
