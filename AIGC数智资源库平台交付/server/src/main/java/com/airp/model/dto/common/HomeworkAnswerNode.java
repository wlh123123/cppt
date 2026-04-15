package com.airp.model.dto.common;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * HomeworkAnswerNode
 *
 * <p>前端学习端提交答题时使用的统一作答结构，兼容单题、材料题子题、填空空位等层级。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/11/28
 */
@Data
@ApiModel("作答节点")
public class HomeworkAnswerNode implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 子题或空位ID，顶层题目不需要。
     */
    @ApiModelProperty("子题或空位ID（顶层题目不需要）")
    private Long subId;

    /**
     * 选择题/多选题作答数据。
     */
    @ApiModelProperty("选择题作答数据")
    private ChoiceAnswer choiceData;

    /**
     * 判断题作答数据。
     */
    @ApiModelProperty("判断题作答数据")
    private TrueFalseAnswer trueFalseData;

    /**
     * 填空题作答数据。
     */
    @ApiModelProperty("填空题作答数据")
    private FillAnswer fillData;

    /**
     * 主观题作答数据。
     */
    @ApiModelProperty("主观题作答数据")
    private EssayAnswer essayData;

    /**
     * 材料题子题作答，递归结构。
     */
    @ApiModelProperty("材料题子题作答数据")
    private List<HomeworkAnswerNode> subs;

    /**
     * 填空子项（材料题内部的空位）作答。
     */
    @ApiModelProperty("材料题子题中的填空作答")
    private List<BlankAnswer> blankSubs;

    // ---------------- 子结构定义 ----------------

    @Data
    @ApiModel("选择题作答数据")
    public static class ChoiceAnswer implements Serializable {
        @ApiModelProperty("选项列表")
        private List<ChoiceOptionValue> options;
    }

    @Data
    @ApiModel("选择题选项作答值")
    public static class ChoiceOptionValue implements Serializable {
        @ApiModelProperty("选项Key（A/B/C...）")
        private String optionKey;

        @ApiModelProperty("是否选中/正确")
        private Boolean value;
    }

    @Data
    @ApiModel("判断题作答数据")
    public static class TrueFalseAnswer implements Serializable {
        @ApiModelProperty("判断题结果，true表示正确")
        private Boolean value;
    }

    @Data
    @ApiModel("填空题作答数据")
    public static class FillAnswer implements Serializable {
        @ApiModelProperty("填空题空位作答列表")
        private List<FillBlankValue> fillBlanks;
    }

    @Data
    @ApiModel("填空题空位作答值")
    public static class FillBlankValue implements Serializable {
        @ApiModelProperty("空位ID")
        private Long blankId;

        @ApiModelProperty("学生答案")
        private String value;
    }

    @Data
    @ApiModel("主观题作答数据")
    public static class EssayAnswer implements Serializable {
        @ApiModelProperty("学生主观题答案")
        private String value;
    }

    @Data
    @ApiModel("材料题子题中的填空作答")
    public static class BlankAnswer implements Serializable {
        @ApiModelProperty("填空子题ID")
        private Long subId;

        @ApiModelProperty("学生答案")
        private String value;
    }
}

