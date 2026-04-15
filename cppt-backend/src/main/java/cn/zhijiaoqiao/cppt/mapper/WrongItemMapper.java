package cn.zhijiaoqiao.cppt.mapper;

import cn.zhijiaoqiao.cppt.domain.entity.WrongItemEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface WrongItemMapper extends BaseMapper<WrongItemEntity> {
  @Select("SELECT question_id AS questionId, MAX(title) AS title, MAX(question_type) AS questionType, MAX(ability_id) AS abilityId, MAX(dim) AS dim, COUNT(DISTINCT user_id) AS wrongCount "
      + "FROM wrong_item WHERE assessment_id=#{assessmentId} GROUP BY question_id ORDER BY wrongCount DESC LIMIT #{limit}")
  List<WrongAggRow> topWrongByAssessment(@Param("assessmentId") String assessmentId, @Param("limit") int limit);

  interface WrongAggRow {
    String getQuestionId();
    String getTitle();
    String getQuestionType();
    String getAbilityId();
    String getDim();
    Long getWrongCount();
  }
}

