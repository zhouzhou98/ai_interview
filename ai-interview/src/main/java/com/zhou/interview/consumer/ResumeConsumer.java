package com.zhou.interview.consumer;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhou.interview.entity.event.ResumeEvent;
import com.zhou.interview.entity.model.ResumeModel;
import com.zhou.interview.service.IResumeService;
import com.zhou.interview.service.impl.AnalyzeService;
import lombok.extern.slf4j.Slf4j;
import org.apache.pulsar.client.api.Message;
import org.apache.pulsar.common.schema.SchemaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.pulsar.annotation.PulsarListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
public class ResumeConsumer {

    @Autowired
    private IResumeService resumeService;

    @Autowired
    private AnalyzeService analyzeService;



    @PulsarListener(
            subscriptionName = "resume-sub",
            topics = "resume-topic",
            schemaType = SchemaType.JSON,
            negativeAckRedeliveryBackoff = "negativeAckRedeliveryBackoff",
            ackTimeoutRedeliveryBackoff = "ackTimeoutRedeliveryBackoff"
    )
    public void consume(Message<ResumeEvent>  message) {
        var event = message.getValue();
        if (event == null) {
            log.error("收到无效的消息: {}", message);
            return;
        }

        var resumeId = event.getResumeId();
        var resume = resumeService.getById(resumeId);
        if (resume == null) {
            log.warn("未找到简历: resumeId={}", resumeId);
            return;
        }

        var content = resume.getResumeText();

        if (resumeId == null || content == null) {
            log.warn("消息格式错误，跳过: messageId={}", resumeId);
            return;
        }
        analyzeService.analyze(resumeId);

    }

}
