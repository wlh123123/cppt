package com.airp.model.dto.request.evaluate;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

/**
 * 作业修改请求
 *
 * @author airp
 * @date 2025-10-26
 */
@ApiModel("作业修改请求")
@Data
public class HomeworkUpdateRequest {

    /**
     * 作业标题
     */
    @ApiModelProperty("作业标题")
    @Size(max = 255, message = "作业标题长度不能超过255个字符")
    private String homeworkTitle;

    /**
     * 分组ID
     */
    @ApiModelProperty("分组ID")
    private Long categoryId;

    /**
     * 作业内容
     */
    @ApiModelProperty("作业内容")
    @Size(max = 5000, message = "作业内容长度不能超过5000个字符")
    private String homeworkContent;

    /**
     * 总分
     */
    @ApiModelProperty("总分")
    private BigDecimal totalScore;

    /**
     * 题目列表
     */
    @ApiModelProperty("题目列表")
    private List<QuestionItem> questions;

    /**
     * 题目项
     */
    @ApiModel("题目项")
    @Data
    public static class QuestionItem {

        /**
         * 题目ID
         */
        @ApiModelProperty("题目ID")
        private Long questionId;

        /**
         * 作业顺序
         */
        @ApiModelProperty("作业顺序")
        private Integer homeworkOrder;

        /**
         * 作业分数
         */
        @ApiModelProperty("作业分数")
        private BigDecimal homeworkScore;

        /**
         * 子项配置（材料题子题、填空题空位等）
         */
        @ApiModelProperty("子项配置（材料题子题、填空题空位等）")
        private List<SubItem> subs;
    }

    /**
     * 作业题目子项配置
     */
    @ApiModel("作业题目子项配置")
    @Data
    public static class SubItem {

        /** 子题或空位对应的题目ID（与 subId 兼容，优先作为subId使用） */
        @ApiModelProperty("子题或空位对应的题目ID（兼容字段）")
        private Long questionId;

        /** 子项ID */
        @ApiModelProperty("子项ID")
        private Long subId;

        /** 子项顺序 */
        @ApiModelProperty("子项顺序")
        private Integer homeworkOrder;

        /** 子项分值 */
        @ApiModelProperty("子项分值")
        private BigDecimal homeworkScore;

        /** 填空题子项（空位）配置 */
        @ApiModelProperty("填空题子项（空位）配置")
        private List<BlankSubItem> blankSubs;
    }

    /**
     * 填空题空位子项配置
     */
    @ApiModel("填空题空位子项配置")
    @Data
    public static class BlankSubItem {

        /** 空位ID */
        @ApiModelProperty("空位ID")
        private Long subId;

        /** 空位顺序 */
        @ApiModelProperty("空位顺序")
        private Integer homeworkOrder;

        /** 空位分值 */
        @ApiModelProperty("空位分值")
        private BigDecimal homeworkScore;

        /** 空位名称（可选，用于前端展示） */
        @ApiModelProperty("空位名称（可选）")
        @Size(max = 100, message = "空位名称长度不能超过100个字符")
        private String blankName;
    }
}


















