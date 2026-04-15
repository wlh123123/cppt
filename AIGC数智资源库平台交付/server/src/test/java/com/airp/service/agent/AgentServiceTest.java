package com.airp.service.agent;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.*;

/**
 * AgentServiceTest
 *
 * <p>智能体服务测试类</p>
 *
 * @author Adam_
 * @version 1.0
 * @since 2025/10/21
 */
@SpringBootTest
public class AgentServiceTest {

    @Autowired
    private AgentService agentService;

    /**
     * 测试资料检索
     */
    @Test
    public void testSearchMaterial() {
        System.out.println("========================================");
        System.out.println("测试：资料检索");
        System.out.println("========================================");
        
        String question = "请帮助我找到关于2024年的产品智能体资料";
        List<Map<String, Object>> result = agentService.searchMaterial(question);
        
        System.out.println("问题：" + question);
        System.out.println("结果：");
        if (result != null && !result.isEmpty()) {
            result.forEach(item -> {
                System.out.println("  " + item);
            });
        } else {
            System.out.println("  未找到结果或请求失败");
        }
        System.out.println();
    }

    /**
     * 测试填空题批改
     */
    @Test
    public void testGradeFillBlankQuestion() {
        System.out.println("========================================");
        System.out.println("测试：填空题批改");
        System.out.println("========================================");
        
        // 准备题目信息
        List<Map<String, Object>> topic = new ArrayList<>();
        Map<String, Object> q1 = new HashMap<>();
        q1.put("index", "1");
        q1.put("singleScore", "10");
        q1.put("questionTopic", "在运营电子商务店铺的过程中，店铺运营经理必须充分了解并运用_______的竞争优势来吸引顾客。");
        q1.put("answer", "京东与淘宝店铺设计");
        q1.put("answerDesc", "京东与淘宝店铺设计的竞争优势说明");
        q1.put("knowledgePoint", "京东店铺设计、淘宝店铺设计");
        topic.add(q1);

        // 准备学生答案
        Map<String, Object> answer = new HashMap<>();
        answer.put("index", "1");
        answer.put("questionTopic", "在运营电子商务店铺的过程中，店铺运营经理必须充分了解并运用___店铺设计____的竞争优势来吸引顾客。");

        List<Map<String, Object>> result = agentService.gradeFillBlankQuestion(topic, answer);
        
        System.out.println("题目数量：" + topic.size());
        System.out.println("批改结果：");
        if (result != null && !result.isEmpty()) {
            result.forEach(item -> {
                System.out.println("  序号：" + item.get("index"));
                System.out.println("  得分：" + item.get("get_score"));
                System.out.println("  评语：" + item.get("comments"));
                System.out.println();
            });
        } else {
            System.out.println("  批改失败");
        }
        System.out.println();
    }

    /**
     * 测试问答题批改
     */
    @Test
    public void testGradeQAQuestion() {
        System.out.println("========================================");
        System.out.println("测试：问答题批改");
        System.out.println("========================================");
        
        // 准备题目信息
        List<Map<String, Object>> topic = new ArrayList<>();
        Map<String, Object> q1 = new HashMap<>();
        q1.put("index", "1");
        q1.put("singleScore", "10");
        q1.put("questionTopic", "假设你正在开发一个需要存储用户数据的后端系统。请描述如何设计一个用户注册功能。");
        q1.put("answer", "用户输入用户名、密码和邮箱，系统验证后存入数据库。");
        q1.put("answerDesc", "题目要求考生设计用户注册功能");
        q1.put("knowledgePoint", "Java编程, 数据库设计");
        topic.add(q1);

        // 准备学生答案
        String answer = "序号：1\n学生答案：用户输入用户名、密码和邮箱，系统验证输入信息的有效性后，将新用户信息存入数据库。包括密码加密、邮箱验证等步骤。";

        List<Map<String, Object>> result = agentService.gradeQAQuestion(topic, answer);
        
        System.out.println("题目数量：" + topic.size());
        System.out.println("批改结果：");
        if (result != null && !result.isEmpty()) {
            result.forEach(item -> {
                System.out.println("  序号：" + item.get("index"));
                System.out.println("  得分：" + item.get("get_score"));
                System.out.println("  评语：" + item.get("comments"));
                System.out.println();
            });
        } else {
            System.out.println("  批改失败");
        }
        System.out.println();
    }

    /**
     * 测试题目生成 - 判断题
     */
    @Test
    public void testGenerateQuestionJudge() {
        System.out.println("========================================");
        System.out.println("测试：题目生成 - 判断题");
        System.out.println("========================================");
        
        List<Map<String, Object>> result = agentService.generateQuestion(
            3,              // 生成3道题
            "判断题",        // 题目类型
            5,              // 难度5
            10,             // 每题10分
            "计算机网络",    // 课程名称
            "根据计算机网络课程内容生成判断题",  // 问题
            null,           // 文件名
            null            // 文件URL
        );
        
        System.out.println("生成结果：");
        if (result != null && !result.isEmpty()) {
            result.forEach(item -> {
                System.out.println("  序号：" + item.get("index"));
                System.out.println("  题目：" + item.get("questionTopic"));
                System.out.println("  答案：" + item.get("answer"));
                System.out.println("  知识点：" + item.get("knowledgePoint"));
                System.out.println();
            });
        } else {
            System.out.println("  生成失败");
        }
        System.out.println();
    }

    /**
     * 测试题目生成 - 单选题
     */
    @Test
    public void testGenerateQuestionChoice() {
        System.out.println("========================================");
        System.out.println("测试：题目生成 - 单选题");
        System.out.println("========================================");
        
        List<Map<String, Object>> result = agentService.generateQuestion(
            2,              // 生成2道题
            "单选题",        // 题目类型
            3,              // 难度3
            10,             // 每题10分
            "Java编程",     // 课程名称
            "根据Java基础知识生成单选题",  // 问题
            null,           // 文件名
            null            // 文件URL
        );
        
        System.out.println("生成结果：");
        if (result != null && !result.isEmpty()) {
            result.forEach(item -> {
                System.out.println("  序号：" + item.get("index"));
                System.out.println("  题目：" + item.get("questionTopic"));
                System.out.println("  答案：" + item.get("answer"));
                System.out.println("  选项：" + item.get("options"));
                System.out.println("  知识点：" + item.get("knowledgePoint"));
                System.out.println();
            });
        } else {
            System.out.println("  生成失败");
        }
        System.out.println();
    }

    /**
     * 测试题目修改
     */
    @Test
    public void testModifyQuestion() {
        System.out.println("========================================");
        System.out.println("测试：题目修改");
        System.out.println("========================================");
        
        String originalText = "[{\"index\":\"1\",\"singleScore\":\"10\",\"questionTopic\":\"以下哪个是Java关键字？\",\"answer\":\"A\",\"options\":{\"A\":[\"class\",\"10\"],\"B\":[\"Class\",\"0\"],\"C\":[\"CLASS\",\"0\"],\"D\":[\"clazz\",\"0\"]}}]";
        
        List<Map<String, Object>> result = agentService.modifyQuestion(
            "单选题",
            originalText,
            "需要修改当前题目的选项，增加误导性",
            "Java编程基础"
        );
        
        System.out.println("原题目：" + originalText);
        System.out.println("修改意见：需要修改当前题目的选项，增加误导性");
        System.out.println("修改结果：");
        if (result != null && !result.isEmpty()) {
            result.forEach(item -> {
                System.out.println("  序号：" + item.get("index"));
                System.out.println("  题目：" + item.get("questionTopic"));
                System.out.println("  答案：" + item.get("answer"));
                System.out.println("  选项：" + item.get("options"));
                System.out.println();
            });
        } else {
            System.out.println("  修改失败");
        }
        System.out.println();
    }
}






