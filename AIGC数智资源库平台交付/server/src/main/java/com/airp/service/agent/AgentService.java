package com.airp.service.agent;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSON;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.airp.config.AgentConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AgentService
 *
 * <p>智能体对接服务类</p>
 * <p>提供与FastGPT智能体平台的对接功能，包括：</p>
 * <ul>
 *     <li>资料检索</li>
 *     <li>题目生成</li>
 *     <li>题目修改</li>
 *     <li>填空题批改</li>
 *     <li>问答题批改</li>
 * </ul>
 *
 * @author Adam_
 * @version 1.0
 * @since 2025/10/21
 */
@Service
public class AgentService {

    private static final Logger logger = LoggerFactory.getLogger(AgentService.class);

    @Autowired
    private AgentConfig config;

    /**
     * 资料检索
     * <p>根据用户问题从知识库中检索相关资料</p>
     *
     * @param question 用户问题，例如：请帮助我找到关于2024年的产品智能体资料
     * @return 检索结果列表，包含文档名称、存储路径、匹配度、匹配关键词等信息
     */
    public List<Map<String, Object>> searchMaterial(String question) {
        if (StrUtil.isBlank(question)) {
            logger.error("资料检索失败：用户问题不能为空");
            return null;
        }

        try {
            logger.info("开始资料检索 - 问题: {}", question);

            // 构建请求参数
            List<Map<String, Object>> messages = new ArrayList<>();
            Map<String, Object> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", question);
            messages.add(message);

            String chatId = String.valueOf(System.currentTimeMillis());
            String jsonBody = JSONUtil.toJsonStr(JSONUtil.createObj()
                    .set("chatId", chatId)
                    .set("stream", false)
                    .set("detail", false)
                    .set("messages", messages)
            );

            // 发送请求
            String output = executeRequest(config.getBaseChatUrl(), jsonBody, config.getMaterialSearchToken());
            if (output == null) {
                return null;
            }

            // 解析响应
            return parseChoices(output);

        } catch (Exception e) {
            logger.error("资料检索失败 - 问题: {}, 错误: {}", question, e.getMessage(), e);
            return null;
        }
    }

    /**
     * 填空题批改
     * <p>根据题目信息和学生作答情况，对填空题进行批改</p>
     *
     * @param topic  题目信息列表，包含题目序号、分数、题干、答案、知识点等
     * @param answer 学生作答情况，包含题目序号和学生答案
     * @return 批改结果列表，包含题目序号、得分、评语等信息
     */
    public List<Map<String, Object>> gradeFillBlankQuestion(List<Map<String, Object>> topic, Map<String, Object> answer) {
        if (CollUtil.isEmpty(topic) || answer == null) {
            logger.error("填空题批改失败：题目信息或作答情况不能为空");
            return null;
        }

        try {
            logger.info("开始填空题批改 - 题目数量: {}", topic.size());

            // 构建请求参数
            List<Map<String, Object>> messages = new ArrayList<>();
            Map<String, Object> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", "请批改以下填空题");
            messages.add(message);

            String chatId = String.valueOf(System.currentTimeMillis());
            Map<String, Object> variables = new HashMap<>();
            variables.put("topic", JSONUtil.toJsonStr(topic));
            variables.put("answer", JSONUtil.toJsonStr(answer));

            String jsonBody = JSONUtil.toJsonStr(JSONUtil.createObj()
                    .set("chatId", chatId)
                    .set("stream", false)
                    .set("detail", false)
                    .set("variables", variables)
                    .set("messages", messages)
            );

            // 发送请求
            String output = executeRequest(config.getBaseChatUrl(), jsonBody, config.getFillBlankGradingToken());
            if (output == null) {
                return null;
            }

            // 解析响应
            return parseChoices(output);

        } catch (Exception e) {
            logger.error("填空题批改失败 - 错误: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 问答题批改
     * <p>根据题目信息和学生作答情况，对问答题进行批改</p>
     *
     * @param topic  题目信息列表，包含题目序号、分数、题干、参考答案、知识点等
     * @param answer 学生作答情况，格式：序号：x，学生答案：xxx
     * @return 批改结果列表，包含题目序号、得分、评语等信息
     */
    public List<Map<String, Object>> gradeQAQuestion(List<Map<String, Object>> topic, String answer) {
        if (CollUtil.isEmpty(topic) || StrUtil.isBlank(answer)) {
            logger.error("问答题批改失败：题目信息或作答情况不能为空");
            return null;
        }

        try {
            logger.info("开始问答题批改 - 题目数量: {}", topic.size());

            // 构建请求参数
            List<Map<String, Object>> messages = new ArrayList<>();
            Map<String, Object> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", "请批改以下问答题");
            messages.add(message);

            String chatId = String.valueOf(System.currentTimeMillis());
            Map<String, Object> variables = new HashMap<>();
            variables.put("topic", JSONUtil.toJsonStr(topic));
            variables.put("answer", answer);

            String jsonBody = JSONUtil.toJsonStr(JSONUtil.createObj()
                    .set("chatId", chatId)
                    .set("stream", false)
                    .set("detail", false)
                    .set("variables", variables)
                    .set("messages", messages)
            );

            // 发送请求
            String output = executeRequest(config.getBaseChatUrl(), jsonBody, config.getQaGradingToken());
            if (output == null) {
                return null;
            }

            // 解析响应
            return parseChoices(output);

        } catch (Exception e) {
            logger.error("问答题批改失败 - 错误: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 题目生成
     * <p>根据参数生成指定类型和数量的题目</p>
     *
     * @param numbers       题目数量
     * @param questionTypes 题目类型：判断题/问答题/单选题/多选题/填空题
     * @param level         难度要求（1-10）
     * @param singleScore   题目分数
     * @param lesson        课程名称
     * @param question      用户问题，例如：根据我提供的数据资料生成题目
     * @param fileName      文件名（可选，用于上传文件）
     * @param fileUrl       文件链接（可选，用于上传文件）
     * @return 生成的题目列表，格式根据题目类型不同而不同
     */
    public List<Map<String, Object>> generateQuestion(Integer numbers, String questionTypes, Integer level,
                                                       Integer singleScore, String lesson, String question,
                                                       String fileName, String fileUrl) {
        if (numbers == null || StrUtil.isBlank(questionTypes) || level == null ||
                singleScore == null || StrUtil.isBlank(lesson) || StrUtil.isBlank(question)) {
            logger.error("题目生成失败：必填参数不能为空");
            return null;
        }

        if (level < 1 || level > 10) {
            logger.error("题目生成失败：难度要求必须在1-10之间");
            return null;
        }

        try {
            logger.info("开始生成题目 - 数量: {}, 类型: {}, 难度: {}, 课程: {}", numbers, questionTypes, level, lesson);

            // 构建消息内容
            List<Map<String, Object>> messages = new ArrayList<>();
            Map<String, Object> message = new HashMap<>();
            List<Map<String, Object>> contents = new ArrayList<>();
            message.put("role", "user");

            // 用户问题
            Map<String, Object> questionMap = new HashMap<>();
            questionMap.put("type", "text");
            questionMap.put("text", question);
            contents.add(questionMap);

            // 附件上传（如果需要）
            if (StrUtil.isNotBlank(fileName) && StrUtil.isNotBlank(fileUrl)) {
                Map<String, Object> fileMap = new HashMap<>();
                fileMap.put("type", "file_url");
                fileMap.put("name", fileName);
                fileMap.put("url", fileUrl);
                contents.add(fileMap);
            }

            message.put("content", contents);
            messages.add(message);

            // 构建全局变量
            String chatId = String.valueOf(System.currentTimeMillis());
            Map<String, Object> variables = new HashMap<>();
            variables.put("numbers", String.valueOf(numbers));
            variables.put("questiontypes", questionTypes);
            variables.put("level", String.valueOf(level));
            variables.put("singleScore", String.valueOf(singleScore));
            variables.put("Lession", lesson);

            String jsonBody = JSONUtil.toJsonStr(JSONUtil.createObj()
                    .set("chatId", chatId)
                    .set("stream", false)
                    .set("detail", false)
                    .set("variables", variables)
                    .set("messages", messages)
            );

            // 发送请求
            String output = executeRequest(config.getBaseChatUrl(), jsonBody, config.getGenerateQuestionToken());
            if (output == null) {
                return null;
            }

            // 解析响应
            return parseChoices(output);

        } catch (Exception e) {
            logger.error("题目生成失败 - 错误: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 题目修改
     * <p>根据修改意见对现有题目进行修改</p>
     *
     * @param type         题目类型：单选题/多选题/问答题/判断题/填空题
     * @param originalText 题目原文（JSON字符串，格式与题目生成的输出一致）
     * @param feedback     修改意见，例如：需要修改当前题目的选项，增加误导性
     * @param lesson       课程名称
     * @return 修改后的题目列表
     */
    public List<Map<String, Object>> modifyQuestion(String type, String originalText, String feedback, String lesson) {
        if (StrUtil.isBlank(type) || StrUtil.isBlank(originalText) || 
                StrUtil.isBlank(feedback) || StrUtil.isBlank(lesson)) {
            logger.error("题目修改失败：必填参数不能为空");
            return null;
        }

        try {
            logger.info("开始修改题目 - 类型: {}, 课程: {}", type, lesson);

            // 构建请求参数
            List<Map<String, Object>> messages = new ArrayList<>();
            Map<String, Object> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", "请根据修改意见修改以下题目");
            messages.add(message);

            String chatId = String.valueOf(System.currentTimeMillis());
            Map<String, Object> variables = new HashMap<>();
            variables.put("type", type);
            variables.put("originaltext", originalText);
            variables.put("feedback", feedback);
            variables.put("Lession", lesson);

            String jsonBody = JSONUtil.toJsonStr(JSONUtil.createObj()
                    .set("chatId", chatId)
                    .set("stream", false)
                    .set("detail", false)
                    .set("variables", variables)
                    .set("messages", messages)
            );

            // 发送请求
            String output = executeRequest(config.getBaseChatUrl(), jsonBody, config.getModifyQuestionToken());
            if (output == null) {
                return null;
            }

            // 解析响应
            return parseChoices(output);

        } catch (Exception e) {
            logger.error("题目修改失败 - 错误: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 执行HTTP请求
     *
     * @param url       请求地址
     * @param jsonBody  请求体（JSON格式）
     * @param authToken 授权令牌
     * @return 响应内容，失败返回null
     */
    private String executeRequest(String url, String jsonBody, String authToken) {
        try {
            HttpRequest request = HttpUtil.createPost(url);
            request.timeout(config.getTimeout());
            request.setReadTimeout(config.getReadTimeout());
            request.setConnectionTimeout(config.getConnectionTimeout());
            request.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
            request.header(HttpHeaders.AUTHORIZATION, "Bearer " + authToken);

            String output = request.body(jsonBody).execute().body();
            
            if (StrUtil.isBlank(output)) {
                logger.error("请求失败：返回内容为空");
                return null;
            }
            
            logger.debug("请求成功 - 响应: {}", output);
            return output;

        } catch (Exception e) {
            logger.error("HTTP请求执行失败 - URL: {}, 错误: {}", url, e.getMessage(), e);
            return null;
        }
    }

    /**
     * 解析响应中的choices字段
     *
     * @param output 响应内容
     * @return choices列表，失败返回null
     */
    private List<Map<String, Object>> parseChoices(String output) {
        try {
            JSON data = JSONUtil.parse(output);
            Object choices = data.getByPath("choices");
            
            if (choices == null) {
                logger.error("响应解析失败：未找到choices字段");
                return null;
            }
            
            // 将choices转换为JSONArray，然后转换为List
            JSONArray jsonArray;
            if (choices instanceof JSONArray) {
                jsonArray = (JSONArray) choices;
            } else {
                // 如果不是JSONArray，尝试解析
                jsonArray = JSONUtil.parseArray(JSONUtil.toJsonStr(choices));
            }
            
            // 转换为List<Map<String, Object>>
            List<Map<String, Object>> list = new ArrayList<>();
            for (int i = 0; i < jsonArray.size(); i++) {
                Object item = jsonArray.get(i);
                if (item instanceof Map) {
                    list.add((Map<String, Object>) item);
                }
            }
            
            if (CollUtil.isEmpty(list)) {
                logger.warn("响应解析成功，但choices列表为空");
                return null;
            }
            
            return list;

        } catch (Exception e) {
            logger.error("响应解析失败 - 错误: {}", e.getMessage(), e);
            return null;
        }
    }
}
