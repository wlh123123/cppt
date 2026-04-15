package com.airp.model.dto.common;

import com.airp.model.dto.response.evaluate.HomeworkDetailVO;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * HomeworkSnapshot
 *
 * <p>存储到 airp_eval_submission.homework_snapshot 的统一结构，包含题面元数据、学生作答与批阅信息。</p>
 */
@Data
public class HomeworkSnapshot implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 作业结构（题面 + 题目结构）。
     */
    private HomeworkDetailVO meta;

    /**
     * 作答列表，记录每个题目的最新作答。
     */
    private List<HomeworkAnswerItem> answers = new ArrayList<>();

    /**
     * 批阅信息总结。
     */
    private ReviewSection review = new ReviewSection();

    @Data
    public static class ReviewSection implements Serializable {
        private static final long serialVersionUID = 1L;

        private ReviewSummary summary = new ReviewSummary();
        private List<ReviewQuestion> questions = new ArrayList<>();
    }

    @Data
    public static class ReviewSummary implements Serializable {
        private static final long serialVersionUID = 1L;

        private Integer gradedQuestionCount = 0;
        private BigDecimal objectiveScore = BigDecimal.ZERO;
        private BigDecimal subjectiveScore = BigDecimal.ZERO;
        private BigDecimal reviewScore = BigDecimal.ZERO;
        private String reviewComment;
    }

    @Data
    public static class ReviewQuestion implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long questionId;
        private Long subId;
        private BigDecimal reviewScore;
        private String reviewComment;
        private Boolean isCorrect;
        private Integer reviewSource;
        private List<ReviewQuestion> subs;
        private List<ReviewQuestion> blankSubs;
    }
}

