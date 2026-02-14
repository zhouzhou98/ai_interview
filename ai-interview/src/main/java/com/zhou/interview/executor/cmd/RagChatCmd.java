package com.zhou.interview.executor.cmd;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.zhou.interview.entity.enums.ResultCodeEnums;
import com.zhou.interview.entity.model.AppKnowledgeModel;
import com.zhou.interview.entity.model.AppModel;
import com.zhou.interview.entity.model.KnowledgeModel;
import com.zhou.interview.entity.vo.AppVo;
import com.zhou.interview.exception.BizException;
import com.zhou.interview.service.IAppKnowledgeService;
import com.zhou.interview.service.IAppService;
import com.zhou.interview.service.IKnowledgeService;
import com.zhou.interview.utils.IdGenerateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.zhou.interview.interceptor.LoginInterceptor.threadLocal;

@Component
public class RagChatCmd {

    @Autowired
    private IKnowledgeService knowledgeService;

    @Autowired
    private IAppService appService;

    @Autowired
    private IAppKnowledgeService appKnowledgeService;


    /**
     * 创建应用
     * @param knowledgeIds
     * @param title
     * @return
     */
    @Transactional
    public AppVo createApp(List<Long> knowledgeIds, String title) {
        var threadLocalUserDto = threadLocal.get();
        var userId = threadLocalUserDto.getUserId();

        // 验证知识库是否合理
        var knowledgeList = knowledgeIds.stream()
                .map(knowledgeId -> knowledgeService.getById(knowledgeId))
                .toList();
        if (knowledgeList.size() != knowledgeIds.size()) {
            throw new BizException(ResultCodeEnums.KNOWLEDGE_ILLEGAL);
        }

        // 构建app
        var id = IdGenerateUtils.getSnowflakeUtils().nextId();
        var app = AppModel.builder()
                .title(title)
                .userId(userId)
                .build();
        app.setId(id);
        appService.save(app);

        // 构建中间表
        for (var knowledgeId : knowledgeIds) {
            var appKnowledge = AppKnowledgeModel
                    .builder()
                    .appId(id)
                    .knowledgeId(knowledgeId)
                    .build();
            appKnowledgeService.save(appKnowledge);
        }
        Map<Long, String> knowledgeMap = knowledgeList.stream()
                .collect(Collectors.toMap(KnowledgeModel::getId, KnowledgeModel::getFilename));
        return AppVo.builder()
                .id(id)
                .title(title)
                .knowledges(knowledgeMap)
                .userId(userId)
                .build();
    }

    public void updateTitle(Long appId, String title) {
        var threadLocalUserDto = threadLocal.get();
        var userId = threadLocalUserDto.getUserId();
        UpdateWrapper<AppModel> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda()
                .eq(AppModel::getId, appId)
                .eq(AppModel::getUserId, userId)
                .set(AppModel::getTitle, title)
        ;
        appService.update(updateWrapper);
    }
}
