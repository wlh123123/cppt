package com.airp.mapper;

import com.airp.model.entity.evaluate.AirpEvalAnswer;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Mapper for airp_eval_answer
 */
public interface AirpEvalAnswerMapper extends BaseMapper<AirpEvalAnswer> {

    int deleteBySubmissionId(@Param("submissionId") Long submissionId);

    int insertBatch(@Param("list") List<AirpEvalAnswer> list);

    /**
     * 根据提交ID查询所有答案记录
     */
    List<AirpEvalAnswer> selectBySubmissionId(@Param("submissionId") Long submissionId);
}


