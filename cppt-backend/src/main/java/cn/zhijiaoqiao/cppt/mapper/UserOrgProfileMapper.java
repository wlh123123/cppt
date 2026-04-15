package cn.zhijiaoqiao.cppt.mapper;

import cn.zhijiaoqiao.cppt.domain.entity.UserOrgProfileEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserOrgProfileMapper extends BaseMapper<UserOrgProfileEntity> {
  @Select({
      "<script>",
      "SELECT",
      "  u.username AS username,",
      "  u.name AS name,",
      "  u.code AS code,",
      "  c.id AS classId,",
      "  c.name AS className,",
      "  m.id AS majorId,",
      "  m.name AS majorName,",
      "  co.id AS collegeId,",
      "  co.name AS collegeName",
      "FROM user_org_profile u",
      "LEFT JOIN org_class c ON c.id = u.class_id",
      "LEFT JOIN org_major m ON m.id = c.major_id",
      "LEFT JOIN org_college co ON co.id = m.college_id",
      "WHERE u.username = #{username}",
      "LIMIT 1",
      "</script>"
  })
  UserOrgProfileView findViewByUsername(@Param("username") String username);

  @Select({
      "<script>",
      "SELECT",
      "  u.username AS username,",
      "  u.name AS name,",
      "  u.code AS code,",
      "  c.name AS className,",
      "  m.name AS majorName",
      "FROM user_org_profile u",
      "LEFT JOIN org_class c ON c.id = u.class_id",
      "LEFT JOIN org_major m ON m.id = c.major_id",
      "LEFT JOIN user_account a ON a.username = u.username",
      "WHERE a.role = 'student' AND a.enabled = 1",
      "  <choose>",
      "    <when test='matchAll != null and matchAll'>",
      "      AND 1 = 1",
      "    </when>",
      "    <when test='(usernames != null and usernames.size() &gt; 0) or (classIds != null and classIds.size() &gt; 0) or (majorIds != null and majorIds.size() &gt; 0) or (collegeIds != null and collegeIds.size() &gt; 0)'>",
      "      AND (",
      "        1 = 0",
      "        <if test='usernames != null and usernames.size() &gt; 0'>",
      "          OR u.username IN",
      "          <foreach item='x' collection='usernames' open='(' separator=',' close=')'>#{x}</foreach>",
      "        </if>",
      "        <if test='classIds != null and classIds.size() &gt; 0'>",
      "          OR u.class_id IN",
      "          <foreach item='x' collection='classIds' open='(' separator=',' close=')'>#{x}</foreach>",
      "        </if>",
      "        <if test='majorIds != null and majorIds.size() &gt; 0'>",
      "          OR m.id IN",
      "          <foreach item='x' collection='majorIds' open='(' separator=',' close=')'>#{x}</foreach>",
      "        </if>",
      "        <if test='collegeIds != null and collegeIds.size() &gt; 0'>",
      "          OR m.college_id IN",
      "          <foreach item='x' collection='collegeIds' open='(' separator=',' close=')'>#{x}</foreach>",
      "        </if>",
      "      )",
      "    </when>",
      "    <otherwise>",
      "      AND 1 = 0",
      "    </otherwise>",
      "  </choose>",
      "</script>"
  })
  List<StudentRosterRow> listStudentRoster(
      @Param("matchAll") Boolean matchAll,
      @Param("usernames") List<String> usernames,
      @Param("classIds") List<Long> classIds,
      @Param("majorIds") List<Long> majorIds,
      @Param("collegeIds") List<Long> collegeIds);

  interface UserOrgProfileView {
    String getUsername();
    String getName();
    String getCode();
    Long getClassId();
    String getClassName();
    Long getMajorId();
    String getMajorName();
    Long getCollegeId();
    String getCollegeName();
  }

  interface StudentRosterRow {
    String getUsername();
    String getName();
    String getCode();
    String getClassName();
    String getMajorName();
  }
}
