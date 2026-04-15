package com.airp.mapper;

import com.airp.model.entity.evaluate.AirpQuestionBase;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 题目基础信息Mapper接口
 * 
 * @author airp
 * @date 2025-10-26
 */
@Mapper
public interface AirpQuestionBaseMapper extends BaseMapper<AirpQuestionBase> {
    
    /**
     * 查询题目列表
     * 
     * @param categoryIds 分组ID列表（用于IN查询，null表示查询所有）
     * @param keyword 关键词
     * @param questionTypes 题型数组
     * @param difficulties 难度数组
     * @param sortField 排序字段
     * @param sortOrder 排序方向
     * @return 题目列表
     */
    List<AirpQuestionBase> selectQuestionList(@Param("categoryIds") List<Long> categoryIds,
                                                    @Param("keyword") String keyword,
                                                    @Param("questionTypes") String[] questionTypes,
                                                    @Param("difficulties") Integer[] difficulties,
                                                    @Param("sortField") String sortField,
                                                    @Param("sortOrder") Integer sortOrder);

    /**
     * 根据ID查询题目
     * 
     * @param questionId 题目ID
     * @return 题目信息
     */
    AirpQuestionBase selectQuestionById(Long questionId);

    /**
     * 根据ID查询题目（包含被逻辑删除的题目）
     */
    AirpQuestionBase selectQuestionByIdAll(Long questionId);

    /**
     * 新增题目
     * 
     * @param question 题目信息
     * @return 结果
     */
    int insertQuestion(AirpQuestionBase question);

    /**
     * 修改题目
     * 
     * @param question 题目信息
     * @return 结果
     */
    int updateQuestion(AirpQuestionBase question);

    /**
     * 删除题目
     * 
     * @param questionId 题目ID
     * @return 结果
     */
    int deleteQuestionById(Long questionId);

    /**
     * 批量删除题目
     * 
     * @param questionIds 需要删除的数据ID
     * @return 结果
     */
    int deleteQuestionByIds(@Param("questionIds") List<Long> questionIds);

    /**
     * 随机查询题目
     * 
     * @param categoryIds 分组ID数组
     * @param questionType 题型
     * @param count 数量
     * @return 题目列表
     */
    List<AirpQuestionBase> selectRandomQuestions(@Param("categoryIds") List<Long> categoryIds,
                                                        @Param("questionType") String questionType,
                                                        @Param("count") Integer count);

    /**
     * 统计各题型数量
     * 
     * @param categoryIds 分组ID数组
     * @return 统计结果列表
     */
    List<QuestionTypeCount> countQuestionsByType(@Param("categoryIds") List<Long> categoryIds);

    /**
     * 题型数量统计结果
     */
    class QuestionTypeCount {
        private String questionType;
        private Integer count;
        
        public String getQuestionType() {
            return questionType;
        }
        public void setQuestionType(String questionType) {
            this.questionType = questionType;
        }
        public Integer getCount() {
            return count;
        }
        public void setCount(Integer count) {
            this.count = count;
        }
    }
}

