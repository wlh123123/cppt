package com.airp.mapper;

import com.airp.model.entity.org.AirpOrgTeacher;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * AirpOrgTeacherMapper
 *
 * <p>组织架构教师Mapper接口</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/26
 */
@Mapper
public interface AirpOrgTeacherMapper {

    /**
     * 根据userId查询教师。
     *
     * @param userId 教师ID（第三方系统）
     * @return 教师信息
     */
    AirpOrgTeacher selectByUserId(@Param("userId") String userId);

    /**
     * 新增教师。
     *
     * @param teacher 教师信息
     * @return 结果
     */
    int insertTeacher(AirpOrgTeacher teacher);

    /**
     * 更新教师。
     *
     * @param teacher 教师信息
     * @return 结果
     */
    int updateTeacher(AirpOrgTeacher teacher);
}


