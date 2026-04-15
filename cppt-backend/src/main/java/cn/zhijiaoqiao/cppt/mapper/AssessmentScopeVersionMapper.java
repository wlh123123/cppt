package cn.zhijiaoqiao.cppt.mapper;

import cn.zhijiaoqiao.cppt.domain.entity.AssessmentScopeVersionEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AssessmentScopeVersionMapper extends BaseMapper<AssessmentScopeVersionEntity> {
  @Select("SELECT MAX(version) FROM assessment_scope_version WHERE assessment_id = #{assessmentId}")
  Integer selectMaxVersion(@Param("assessmentId") String assessmentId);

  @Select("SELECT * FROM assessment_scope_version WHERE assessment_id = #{assessmentId} ORDER BY version DESC")
  List<AssessmentScopeVersionEntity> listByAssessmentId(@Param("assessmentId") String assessmentId);

  @Select("SELECT * FROM assessment_scope_version WHERE assessment_id = #{assessmentId} AND is_current = 1 ORDER BY version DESC LIMIT 1")
  AssessmentScopeVersionEntity getCurrent(@Param("assessmentId") String assessmentId);
}

