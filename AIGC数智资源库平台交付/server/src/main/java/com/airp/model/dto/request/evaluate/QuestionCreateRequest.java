package com.airp.model.dto.request.evaluate;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

/**
 * 题目创建请求（统一题型结构）
 *
 * @author airp
 * @date 2025-10-26
 */
@ApiModel("题目创建请求")
@Data
public class QuestionCreateRequest {

    /**
     * 题目标题
     */
    @ApiModelProperty("题目标题")
    @NotBlank(message = "题目标题不能为空")
    @Size(max = 500, message = "题目标题长度不能超过500个字符")
    private String questionTitle;

    /**
     * 题目内容
     */
    @ApiModelProperty("题目内容")
    @NotBlank(message = "题目内容不能为空")
    @Size(max = 5000, message = "题目内容长度不能超过5000个字符")
    private String questionContent;

    /**
     * 题目类型
     */
    @ApiModelProperty("题目类型")
    @NotBlank(message = "题目类型不能为空")
    @Size(max = 20, message = "题目类型长度不能超过20个字符")
    private String questionType;

    /**
     * 难度
     */
    @ApiModelProperty("难度")
    private Integer difficulty = 3;

    /**
     * 总分
     */
    @ApiModelProperty("总分")
    @NotNull(message = "总分不能为空")
    private BigDecimal totalScore;

    /**
     * 解析内容
     */
    @ApiModelProperty("解析内容")
    @Size(max = 5000, message = "解析内容长度不能超过5000个字符")
    private String analysisContent;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remark;

    /**
     * 分组ID
     */
    @ApiModelProperty("分组ID")
    private Long categoryId;

    /**
     * 判断题数据
     */
    @ApiModelProperty("判断题数据")
    private TrueFalseData trueFalseData;

    /**
     * 选择题数据
     */
    @ApiModelProperty("选择题数据")
    private ChoiceData choiceData;

    /**
     * 填空题数据
     */
    @ApiModelProperty("填空题数据")
    private FillData fillData;

    /**
     * 问答题数据
     */
    @ApiModelProperty("问答题数据")
    private EssayData essayData;

    /**
     * 材料题数据
     */
    @ApiModelProperty("材料题数据")
    private MaterialData materialData;

    /**
     * 判断题数据
     */
    @ApiModel("判断题数据")
    @Data
    public static class TrueFalseData {

        /**
         * 是否正确
         */
        @ApiModelProperty("是否正确")
        private Boolean isCorrect;
    }

    /**
     * 选择题数据
     */
    @ApiModel("选择题数据")
    @Data
    public static class ChoiceData {

        /**
         * 选项列表
         */
        @ApiModelProperty("选项列表")
        private List<OptionItem> options;

        /**
         * 选择题评分设置
         */
        @ApiModelProperty("选择题评分设置")
        private ChoiceScoring choiceScoring;

        /**
         * 选项项
         */
        @ApiModel("选项项")
        @Data
        public static class OptionItem {

            /**
             * 选项键
             */
            @ApiModelProperty("选项键")
            @Size(max = 10, message = "选项键长度不能超过10个字符")
            private String optionKey;

            /**
             * 选项内容
             */
            @ApiModelProperty("选项内容")
            @Size(max = 500, message = "选项内容长度不能超过500个字符")
            private String optionContent;

            /**
             * 是否正确
             */
            @ApiModelProperty("是否正确")
            private Boolean isCorrect;

            /**
             * 排序
             */
            @ApiModelProperty("排序")
            private Integer sortOrder;
        }

        /**
         * 选择题评分设置
         */
        @ApiModel("选择题评分设置")
        @Data
        public static class ChoiceScoring {

            /**
             * 评分模式
             */
            @ApiModelProperty("评分模式")
            private Integer scoringMode;

            /**
             * 部分得分百分比
             */
            @ApiModelProperty("部分得分百分比")
            private Integer partialCreditPercentage;
        }
    }

    /**
     * 填空题数据
     */
    @ApiModel("填空题数据")
    @Data
    public static class FillData {

        /**
         * 填空项列表
         */
        @ApiModelProperty("填空项列表")
        private List<FillBlankItem> fillBlanks;

        /**
         * 填空题设置
         */
        @ApiModelProperty("填空题设置")
        private FillSettings fillSettings;

        /**
         * 填空项
         */
        @ApiModel("填空项")
        @Data
        public static class FillBlankItem {

            /** 空位ID */
            @ApiModelProperty("空位ID")
            private Long blankId;

            /**
             * 填空名称
             */
            @ApiModelProperty("填空名称")
            @Size(max = 100, message = "填空名称长度不能超过100个字符")
            private String blankName;

            /**
             * 填空分数
             */
            @ApiModelProperty("填空分数")
            private BigDecimal blankScore;

            /**
             * 评分模式
             */
            @ApiModelProperty("评分模式")
            private Integer scoringMode;

            /**
             * 排序
             */
            @ApiModelProperty("排序")
            private Integer sortOrder;

            /** 空位在作业中的顺序（作业详情返回时使用） */
            @ApiModelProperty("空位在作业中的顺序")
            private Integer homeworkOrder;

            /** 空位在作业中的分值（作业详情返回时使用） */
            @ApiModelProperty("空位在作业中的分值")
            private BigDecimal homeworkScore;

            /**
             * 答案列表
             */
            @ApiModelProperty("答案列表")
            private List<AnswerItem> answers;

            /**
             * 答案项
             */
            @ApiModel("答案项")
            @Data
            public static class AnswerItem {

                /**
                 * 参考答案
                 */
                @ApiModelProperty("参考答案")
                @Size(max = 1000, message = "参考答案长度不能超过1000个字符")
                private String referenceAnswer;

                /**
                 * 得分百分比
                 */
                @ApiModelProperty("得分百分比")
                private Integer creditPercentage;

                /**
                 * 排序
                 */
                @ApiModelProperty("排序")
                private Integer sortOrder;
            }
        }

        /**
         * 填空题设置
         */
        @ApiModel("填空题设置")
        @Data
        public static class FillSettings {

            /**
             * 是否忽略大小写
             */
            @ApiModelProperty("是否忽略大小写")
            private Boolean caseInsensitive;

            /**
             * 是否忽略符号
             */
            @ApiModelProperty("是否忽略符号")
            private Boolean ignoreSymbol;

            /**
             * 是否忽略答案顺序
             */
            @ApiModelProperty("是否忽略答案顺序")
            private Boolean ignoreAnswerOrder;
        }
    }

    /**
     * 问答题数据
     */
    @ApiModel("问答题数据")
    @Data
    public static class EssayData {

        /**
         * 参考答案
         */
        @ApiModelProperty("参考答案")
        @Size(max = 5000, message = "参考答案长度不能超过5000个字符")
        private String referenceAnswer;

        /**
         * 评分标准列表
         */
        @ApiModelProperty("评分标准列表")
        private List<GradingStandardItem> gradingStandards;

        /**
         * 评分标准项
         */
        @ApiModel("评分标准项")
        @Data
        public static class GradingStandardItem {

            /**
             * 标准内容
             */
            @ApiModelProperty("标准内容")
            @Size(max = 1000, message = "标准内容长度不能超过1000个字符")
            private String standardContent;

            /**
             * 标准分数
             */
            @ApiModelProperty("标准分数")
            private BigDecimal standardScore;

            /**
             * 排序
             */
            @ApiModelProperty("排序")
            private Integer sortOrder;
        }
    }

    /**
     * 材料题数据
     */
    @ApiModel("材料题数据")
    @Data
    public static class MaterialData {

        /**
         * 子题目ID列表
         */
        @ApiModelProperty("子题目ID列表")
        private List<Long> subQuestionIds;
    }
}


