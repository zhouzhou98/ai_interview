package com.zhou.interview.manager;

import com.zhou.interview.config.OssConfig;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.ByteArrayInputStream;

@Component
public class OssManager {
    @Autowired
    private OssConfig ossConfig;

    /**
     * 上传PDF文件至OSS
     * @param file 需要上传的PDF文件字节内容
     * @return OSS访问URL
     */
    public String uploadPdf(byte[] file, String objectName) {
        var ossClient = ossConfig.getOssClient();
        String bucketName = ossConfig.getBucketName();
        // 构造OSS对象路径，可以根据业务自定义前缀
        try {
            ossClient.putObject(bucketName, objectName, new ByteArrayInputStream(file));

            // 拼接OSS公网访问地址
            String endpoint = ossConfig.getEndpoint();
            return String.format("https://%s.%s/%s", bucketName, endpoint, objectName);

        } finally {
            ossClient.shutdown();
        }
    }

    public byte[] getFileContent(String objName) {
        var ossClient = ossConfig.getOssClient();
        String bucketName = ossConfig.getBucketName();
        try {
            var ossObject = ossClient.getObject(bucketName, objName);
            return ossObject.getObjectContent().readAllBytes();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            ossClient.shutdown();
        }
    }
}
