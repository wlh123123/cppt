package cn.zhijiaoqiao.cppt.dto.assessment;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;

/**
 * 单条作答记录详情。
 * - responses: 学生提交的原始作答（questionId/value）
 * - markingScores: 主观题阅卷分数字典（qid -> score），若未阅卷则为空对象
 */
@Data
public class AttemptDetailDto {
  private Long attemptId;
  private String assessmentId;
  private String userId;
  private String submittedAt;
  private Double objectiveScore;
  private Double subjectiveScore;
  private Double totalScore;
  private JsonNode responses;
  private JsonNode markingScores;
  private JsonNode jobFit;
  /**
   * 性格测评结果（RIASEC）。
   * 仅当 assessment.type=personality 时返回，用于前端“性格模型配置/统计/报告”页面。
   */
  private JsonNode personality;
}
