package com.zhou.interview.web.controller;

import com.zhou.interview.entity.request.KnowledgeSendMessageRequest;
import com.zhou.interview.entity.resp.Result;
import com.zhou.interview.entity.vo.KnowledgeVo;
import com.zhou.interview.executor.cmd.KnowledgeCmd;
import com.zhou.interview.executor.query.KnowledgeQry;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/knowledge")
public class KnowledgeController {

    @Autowired
    private KnowledgeCmd knowledgeCmd;

    @Autowired
    private KnowledgeQry knowledgeQry;

    /**
     * 上传知识库
     * @param file
     * @param category
     * @return
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<Map<String, Object>> upload(
            @RequestParam(value = "file", required = true) MultipartFile file,
            @RequestParam(value = "category", required = true) String category
    ) {
        var result = knowledgeCmd.upload(file, category);
        return Result.success(result);
    }

    /**
     * 获取所有知识库
     * @return
     */
    @GetMapping("/list")
    public Result<List<KnowledgeVo>> list() {
        var result = knowledgeQry.list();
        return Result.success(result);
    }

    /**
     * 获取知识库详情
     */
    @GetMapping("/getDetail/{id}")
    public Result<KnowledgeVo> getDetail(@PathVariable Long id) {
        var result = knowledgeQry.getDetail(id);
        return Result.success(result);
    }

    @GetMapping("/delete/{id}")
    public Result<String> delete(@PathVariable Long id) {
        knowledgeCmd.delete(id);
        return Result.success();
    }

    @GetMapping("/getAllCategory")
    public Result<List<String>> getAllCategories() {
        var result = knowledgeQry.getAllCategories();
        return Result.success(result);
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<byte[]> downloadKnowledge(@PathVariable Long id) {
        return knowledgeQry.downloadKnowledge(id);
    }

    @GetMapping("/revectorize/{id}")
    public Result<String> revectorize(@PathVariable Long id) {
        knowledgeCmd.revectorize(id);
        return Result.success();
    }

    @PostMapping(value = "/query/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> queryKnowledgeStream(@Valid @RequestBody KnowledgeSendMessageRequest req) {
        return knowledgeQry.queryKnowledgeStream(req.getQuestion(), req.getKnowledgeIds());
    }
}
