package com.airp.controller;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.service.agent.AgentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * AgentController
 *
 * <p>智能体API控制器</p>
 *
 * @author Adam_
 * @version 1.0
 * @since 2025/10/21
 */
@Api(tags = "智能体服务")
@RestController
@RequestMapping("/api/agent")
public class AgentController {

    @Autowired
    private AgentService agentService;

    /**
     * 资料检索
     */
    @ApiOperation("资料检索")
    @PostMapping("/search")
    public ApiResponse<List<Map<String, Object>>> searchMaterial(
            @ApiParam(value = "用户问题", required = true)
            @RequestParam String question) {
        
        try {
            List<Map<String, Object>> result = agentService.searchMaterial(question);
            
            if (result == null) {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "资料检索失败");
            }
            
            return ApiResponse.success(result, "资料检索成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "资料检索失败：" + e.getMessage());
        }
    }

    /**
     * 填空题批改
     */
    @ApiOperation("填空题批改")
    @PostMapping("/grade/fill-blank")
    public ApiResponse<List<Map<String, Object>>> gradeFillBlankQuestion(
            @ApiParam(value = "题目信息", required = true)
            @RequestBody Map<String, Object> request) {
        
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> topic = (List<Map<String, Object>>) request.get("topic");
            @SuppressWarnings("unchecked")
            Map<String, Object> answer = (Map<String, Object>) request.get("answer");
            
            List<Map<String, Object>> result = agentService.gradeFillBlankQuestion(topic, answer);
            
            if (result == null) {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "填空题批改失败");
            }
            
            return ApiResponse.success(result, "填空题批改成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "填空题批改失败：" + e.getMessage());
        }
    }

    /**
     * 问答题批改
     */
    @ApiOperation("问答题批改")
    @PostMapping("/grade/qa")
    public ApiResponse<List<Map<String, Object>>> gradeQAQuestion(
            @ApiParam(value = "批改请求", required = true)
            @RequestBody Map<String, Object> request) {
        
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> topic = (List<Map<String, Object>>) request.get("topic");
            String answer = (String) request.get("answer");
            
            List<Map<String, Object>> result = agentService.gradeQAQuestion(topic, answer);
            
            if (result == null) {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "问答题批改失败");
            }
            
            return ApiResponse.success(result, "问答题批改成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "问答题批改失败：" + e.getMessage());
        }
    }

    /**
     * 题目生成
     */
    @ApiOperation("题目生成")
    @PostMapping("/question/generate")
    public ApiResponse<List<Map<String, Object>>> generateQuestion(
            @ApiParam(value = "生成请求", required = true)
            @RequestBody Map<String, Object> request) {
        
        try {
            Integer numbers = (Integer) request.get("numbers");
            String questionTypes = (String) request.get("questionTypes");
            Integer level = (Integer) request.get("level");
            Integer singleScore = (Integer) request.get("singleScore");
            String lesson = (String) request.get("lesson");
            String question = (String) request.get("question");
            String fileName = (String) request.get("fileName");
            String fileUrl = (String) request.get("fileUrl");
            
            List<Map<String, Object>> result = agentService.generateQuestion(
                    numbers, questionTypes, level, singleScore, lesson, question, fileName, fileUrl);
            
            if (result == null) {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "题目生成失败");
            }
            
            return ApiResponse.success(result, "题目生成成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "题目生成失败：" + e.getMessage());
        }
    }

    /**
     * 题目修改
     */
    @ApiOperation("题目修改")
    @PostMapping("/question/modify")
    public ApiResponse<List<Map<String, Object>>> modifyQuestion(
            @ApiParam(value = "修改请求", required = true)
            @RequestBody Map<String, Object> request) {
        
        try {
            String type = (String) request.get("type");
            String originalText = (String) request.get("originalText");
            String feedback = (String) request.get("feedback");
            String lesson = (String) request.get("lesson");
            
            List<Map<String, Object>> result = agentService.modifyQuestion(type, originalText, feedback, lesson);
            
            if (result == null) {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "题目修改失败");
            }
            
            return ApiResponse.success(result, "题目修改成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "题目修改失败：" + e.getMessage());
        }
    }
}

