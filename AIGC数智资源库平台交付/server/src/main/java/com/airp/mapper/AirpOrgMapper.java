package com.airp.mapper;

import com.airp.model.entity.org.AirpOrgCollege;
import com.airp.model.entity.org.AirpOrgMajor;
import com.airp.model.entity.org.AirpOrgClass;
import com.airp.model.entity.org.AirpOrgCourse;
import com.airp.model.entity.org.AirpOrgCourseDept;
import com.airp.model.entity.org.AirpOrgStructure;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

/**
 * AirpOrgMapper
 *
 * <p>组织架构公共 Mapper：学院、专业群、专业、年级、班级、课程、教师、学生等
 * 的清表与插入操作。与 XML 映射文件配合（mapper/AirpOrgMapper.xml）。</p>
 *
 * <p>说明：为减少方法签名膨胀，插入操作统一采用 Map<String, Object> 传参，
 * XML 中使用同名占位符取值（如 #{collegeId}、#{createTime}）。</p>
 *
 * @author airp
 * @since 2025/01/26
 */
@Mapper
public interface AirpOrgMapper {

	// teacher
	/** 删除全部教师 */
	int deleteAllTeachers();
	/** 插入教师 */
	int insertTeacher(Map<String, Object> params);
	/** 查询有效教师（deleted=1） */
	List<Map<String, Object>> selectActiveTeachers();
	/** 根据部门ID列表查询有效教师（使用JSON函数在数据库层面过滤，支持分页） */
	List<Map<String, Object>> selectActiveTeachersByDeptIds(
		@org.apache.ibatis.annotations.Param("deptIds") List<String> deptIds,
		@org.apache.ibatis.annotations.Param("offset") int offset,
		@org.apache.ibatis.annotations.Param("limit") int limit);
	/** 统计根据部门ID列表查询的有效教师总数 */
	int countActiveTeachersByDeptIds(@org.apache.ibatis.annotations.Param("deptIds") List<String> deptIds);

	// student
	/** 删除全部学生 */
	int deleteAllStudents();
	/** 插入学生 */
	int insertStudent(Map<String, Object> params);
	/** 查询有效学生（deleted=1） */
	List<Map<String, Object>> selectActiveStudents();
	/** 根据部门ID列表查询有效学生（使用JSON函数在数据库层面过滤，支持分页） */
	List<Map<String, Object>> selectActiveStudentsByDeptIds(
		@org.apache.ibatis.annotations.Param("deptIds") List<String> deptIds,
		@org.apache.ibatis.annotations.Param("offset") int offset,
		@org.apache.ibatis.annotations.Param("limit") int limit);
	/** 统计根据部门ID列表查询的有效学生总数 */
	int countActiveStudentsByDeptIds(@org.apache.ibatis.annotations.Param("deptIds") List<String> deptIds);

	// org structure
	int deleteOrgStructureByType(@org.apache.ibatis.annotations.Param("tenantCode") String tenantCode,
								 @org.apache.ibatis.annotations.Param("deptType") String deptType,
								 @org.apache.ibatis.annotations.Param("latitude") String latitude);

	int insertOrgStructure(AirpOrgStructure record);
	
	/** 查询有效组织架构（deleted=1，可按租户、部门类型、纬度过滤） */
	java.util.List<AirpOrgStructure> selectActiveOrgStructures(
		@org.apache.ibatis.annotations.Param("tenantCode") String tenantCode,
		@org.apache.ibatis.annotations.Param("deptType") String deptType,
		@org.apache.ibatis.annotations.Param("latitude") String latitude);
	
	/** 根据组织ID查询组织信息 */
	AirpOrgStructure selectOrgStructureByDeptId(@org.apache.ibatis.annotations.Param("deptId") String deptId);
	
	/** 根据组织ID列表批量查询组织信息 */
	java.util.List<AirpOrgStructure> selectOrgStructuresByDeptIds(
		@org.apache.ibatis.annotations.Param("deptIds") java.util.List<String> deptIds);
}



