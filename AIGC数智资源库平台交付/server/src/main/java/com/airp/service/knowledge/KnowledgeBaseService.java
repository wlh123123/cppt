package com.airp.service.knowledge;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.airp.config.KnowledgeBaseConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.HashMap;

/**
 * KnowledgeBaseService
 * 
 * <p>知识库API服务，负责与知识库API进行交互</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/15
 */
@Service
public class KnowledgeBaseService {
    
    private static final Logger logger = LoggerFactory.getLogger(KnowledgeBaseService.class);
    
    @Autowired
    private KnowledgeBaseConfig config;
    
    /**
     * 上传文件到知识库
     * 
     * @param file 要上传的文件
     * @param datasetId 知识库ID
     * @param parentId 父级ID（可选，不填则默认为根目录）
     * @return 知识库返回的JSON对象，失败返回null
     */
    public JSONObject uploadFile(File file, String datasetId, String parentId) {
        try {
            logger.info("开始上传文件到知识库 - 文件: " + file.getName() + ", 知识库ID: " + datasetId);
            
            // 构建请求JSON数据
            JSONObject jsonObject = JSONUtil.createObj();
            jsonObject.set("datasetId", datasetId);  // 知识库ID
            jsonObject.set("parentId", parentId);  // 父级ID，不填则默认为根目录
            jsonObject.set("trainingType", config.getTrainingType());  // 数据处理方式。chunk: 按文本长度进行分割;qa: 问答对提取
            jsonObject.set("chunkSize", config.getChunkSize());  // 分块大小，默认 1500。chunkSettingMode=auto时不生效。
            jsonObject.set("chunkSplitter", "");  // 自定义最高优先分割符号，除非超出文件处理最大上下文，否则不会进行进一步拆分。chunkSettingMode=auto时不生效。
            jsonObject.set("qaPrompt", "");  // qa拆分提示词
            jsonObject.set("metadata", new HashMap<>());
            
            String jsonBody = JSONUtil.toJsonStr(jsonObject);
            
            // 创建HTTP请求
            HttpRequest request = HttpUtil.createPost(config.getUploadUrl());
            request.timeout(config.getConnectionTimeout());
            request.setReadTimeout(config.getReadTimeout());
            request.setConnectionTimeout(config.getConnectionTimeout());
            request.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
            request.header(HttpHeaders.AUTHORIZATION, "Bearer " + config.getAuthToken());
            
            // 防止文件名乱码，进行encode处理
            String encodedFileName = encodeFileName(file.getName());
            request.form("file", file, encodedFileName);
            request.form("data", jsonBody);
            
            // 执行请求
            String responseBody = null;
            try {
                responseBody = request.execute().body();
                logger.info("知识库上传响应: " + responseBody);
            } catch (cn.hutool.http.HttpException e) {
                logger.error("知识库API请求失败 - HTTP错误: " + e.getMessage(), e);
                return null;
            } catch (Exception e) {
                logger.error("知识库API请求执行异常: " + e.getMessage(), e);
                return null;
            }
            
            // 检查响应是否为空
            if (StrUtil.isEmpty(responseBody)) {
                logger.error("知识库API返回空响应");
                return null;
            }
            
            // 解析响应为 JSONObject
            JSONObject result = null;
            try {
                result = JSONUtil.parseObj(responseBody);
            } catch (Exception e) {
                logger.error("解析知识库响应失败 - 响应内容: " + responseBody + ", 错误: " + e.getMessage(), e);
                return null;
            }
            
            // 检查响应结果
            if (result.isEmpty()) {
                logger.error("解析知识库响应为空");
                return null;
            }
            
            // 记录完整响应（用于调试）
            logger.info("知识库API响应: {}", result.toString());
            
            // 第1步：先判断 code 是否为 "200"
            String code = result.getStr("code");
            if (!"200".equals(code)) {
                String message = result.getStr("message");
                logger.error("知识库上传失败 - 响应码: {}, 消息: {}", code, message);
                return result;
            }
            
            // 第2步：code 为 "200" 后，再获取 collectionId
            String collectionId = null;
            JSONObject data = result.getJSONObject("data");
            if (data != null) {
                collectionId = data.getStr("collectionId");
            }
            
            // 验证 collectionId
            if (collectionId == null || collectionId.isEmpty()) {
                logger.error("知识库上传失败 - 响应码为200但未返回collectionId");
                return result;
            }
            
            // 上传成功，记录 collectionId
            logger.info("文件上传成功 - 知识库集合ID: {}", collectionId);

            return result;
            
        } catch (Exception e) {
            logger.error("上传文件到知识库失败 - 文件: " + file.getName() + ", 错误: " + e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 上传文件到知识库（使用默认知识库ID）
     * 
     * @param file 要上传的文件
     * @return 知识库返回的JSON对象，失败返回null
     */
    public JSONObject uploadFile(File file) {
        if (StrUtil.isEmpty(config.getDefaultDatasetId())) {
            logger.error("未配置默认知识库ID，无法上传文件");
            return null;
        }
        return uploadFile(file, config.getDefaultDatasetId(), null);
    }
    
    /**
     * 编码文件名，防止乱码
     * 
     * @param fileName 原始文件名
     * @return 编码后的文件名
     */
    private String encodeFileName(String fileName) {
        try {
            return URLEncoder.encode(fileName, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            logger.warn("文件名编码失败: " + fileName + ", " + e.getMessage(), e);
            return fileName;
        }
    }
}

