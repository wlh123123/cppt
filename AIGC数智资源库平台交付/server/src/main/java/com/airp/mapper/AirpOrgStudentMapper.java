package com.airp.mapper;

import com.airp.model.entity.org.AirpOrgStudent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AirpOrgStudentMapper
 *
 * <p>组织架构学生Mapper接口</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/26
 */
@Mapper
public interface AirpOrgStudentMapper {

    /**
     * 根据userId查询学生。
     *
     * @param userId 学生ID（第三方系统）
     * @return 学生信息
     */
    AirpOrgStudent selectByUserId(@Param("userId") String userId);

    /**
     * 新增学生。
     *
     * @param student 学生信息
     * @return 结果
     */
    int insertStudent(AirpOrgStudent student);

    /**
     * 更新学生。
     *
     * @param student 学生信息
     * @return 结果
     */
    int updateStudent(AirpOrgStudent student);

    /**
     * 根据userId查询学生的dept_list字段（JSON格式）。
     *
     * @param userId 学生ID（第三方系统）
     * @return dept_list JSON字符串
     */
    String selectDeptListByUserId(@Param("userId") String userId);

    /**
     * 根据userId列表批量查询学生信息。
     *
     * @param userIds 学生ID列表（第三方系统）
     * @return 学生信息列表
     */
    List<AirpOrgStudent> selectByUserIds(@Param("userIds") List<String> userIds);
}






































































