package com.airp.model.entity.evaluate;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * AirpEvalAnswer
 *
 * <p>题目作答详情实体，对应表 airp_eval_answer。</p>
 */
@Getter
@Setter
@TableName("airp_eval_answer")
public class AirpEvalAnswer extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long answerId;

    private Long submissionId;

    private Long homeworkId;

    private Long catalogId;

    private Long questionId;

    private Long parentQuestionId;

    private String questionType;

    private Integer isObjective;

    private BigDecimal questionScore;

    private BigDecimal studentScore;

    private Integer isCorrect;

    private Integer timeUsed;

    /**
     * 学生作答 JSON
     */
    private String studentAnswer;

    /**
     * 完整题目快照（包含题干、答案、批阅信息）
     */
    private String questionSnapshot;

    private String autoReviewData;

    private String manualReviewData;

    private Integer reviewMode;

    private Integer reviewStatus;

    private Date reviewTime;

    private String reviewBy;

    private String reviewUser;

    private String teacherComment;
}













