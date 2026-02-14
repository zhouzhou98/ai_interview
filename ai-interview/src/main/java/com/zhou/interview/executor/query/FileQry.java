package com.zhou.interview.executor.query;

import com.zhou.interview.entity.enums.ResultCodeEnums;
import com.zhou.interview.exception.BizException;
import com.zhou.interview.manager.OssManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Slf4j
@Component
public class FileQry {

    @Autowired
    private DocumentParseQry documentParseQry;

    @Autowired
    private OssManager ossManager;

    public byte[] readFileBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            log.error("读取文件字节失败", e);
            throw new BizException(ResultCodeEnums.SYSTEM_EXECUTION_ERROR.getCode(), "计算文件哈希失败");
        }
    }

    public String calculateFileHash(byte[] fileBytes) {
        try {
            return documentParseQry.calculateHash(fileBytes);
        } catch (Exception e) {
            log.error("计算文件哈希失败", e);
            throw new BizException(ResultCodeEnums.SYSTEM_EXECUTION_ERROR.getCode(), "计算文件哈希失败");
        }
    }

    public String uploadFileToOss(byte[] fileBytes, String objectName) {
        try {
            log.info("开始上传文件到OSS: {}", objectName);
            return ossManager.uploadPdf(fileBytes, objectName);
        } catch (Exception e) {
            log.error("上传oss内容失败", e);
            throw new BizException(ResultCodeEnums.SYSTEM_EXECUTION_ERROR.getCode(), "上传oss内容失败");
        }
    }

    public String parseContent(byte[] fileBytes) {
        try {
            return documentParseQry.parseContent(fileBytes);
        } catch (Exception e) {
            log.error("解析文件内容失败", e);
            throw new BizException(ResultCodeEnums.SYSTEM_EXECUTION_ERROR.getCode(), "解析文件内容失败");
        }
    }
}
