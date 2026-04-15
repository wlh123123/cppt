package com.airp.service.biz.course;

import com.airp.common.utils.SecurityUtils;
import com.airp.mapper.AirpCourseTeacherMapper;
import com.airp.model.dto.response.course.CourseTeacherVO;
import com.airp.model.entity.course.AirpCourseTeacherRelation;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * AirpCourseTeacherServiceImpl
 * 
 * <p>课程-教师关系服务实现，提供教师列表查询与替换等能力。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/14
 */
@Service
public class AirpCourseTeacherServiceImpl {

    @Autowired
    private AirpCourseTeacherMapper courseTeacherMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 获取课程教师详细信息（关联查询）
     *
     * @param courseId 课程ID
     * @return 教师详细信息列表
     */
    public List<CourseTeacherVO> listByCourseIdWithTeacherInfo(Long courseId) {
        List<CourseTeacherVO> teachers = courseTeacherMapper.selectByCourseIdWithTeacherInfo(courseId);
        for (CourseTeacherVO teacher : teachers) {
            String introduction = teacher.getIntroduction();
            teacher.setIntroduction((introduction != null && !introduction.trim().isEmpty()) ? introduction : null);

            String jobTitle = teacher.getJobTitle();
            if (jobTitle != null && !jobTitle.trim().isEmpty()) {
                teacher.setTitles(java.util.Collections.singletonList(jobTitle));
            } else {
                teacher.setTitles(null);
            }
        }
        return teachers;
    }

    /**
     * 批量设置课程教师团队
     *
     * @param courseId 课程ID
     * @param action 操作类型：add（新增）、del（删除）、over（覆盖）
     * @param teacherIds 教师ID列表
     * @param incharge 负责人ID列表
     */
    public void setCourseTeachers(Long courseId, String action, List<String> teacherIds, List<String> incharge) {
        switch (action) {
            case "add":
                handleAddTeachers(courseId, teacherIds, incharge);
                break;
            case "del":
                handleDeleteTeachers(courseId, teacherIds, incharge);
                break;
            case "over":
                handleOverTeachers(courseId, teacherIds, incharge);
                break;
            default:
                throw new IllegalArgumentException("不支持的操作类型：" + action);
        }
    }

    /**
     * 处理新增操作：批量添加教师关联或设置负责人
     */
    private void handleAddTeachers(Long courseId, List<String> teacherIds, List<String> incharge) {
        // 情况1: 添加教师（有 teacherIds）
        if (teacherIds != null && !teacherIds.isEmpty()) {
            List<String> addTeacherIds = prepareTeacherIds(teacherIds, incharge);
            insertTeachers(courseId, addTeacherIds, incharge);
        }
        // 情况2: 只设置负责人（没有 teacherIds，只有 incharge）
        else if (incharge != null && !incharge.isEmpty()) {
            updateIncharge(courseId, incharge, "1");
        }
    }
    
    /**
     * 准备教师ID列表（合并 teacherIds 和 incharge）
     */
    private List<String> prepareTeacherIds(List<String> teacherIds, List<String> incharge) {
        List<String> result = new ArrayList<>();
        
        if (teacherIds != null && !teacherIds.isEmpty()) {
            result.addAll(teacherIds);
        }
        
        if (incharge != null && !incharge.isEmpty()) {
            // 添加负责人（如果不在教师列表中）
            for (String id : incharge) {
                if (!result.contains(id)) {
                    result.add(id);
                }
            }
        }
        
        return result;
    }
    
    /**
     * 插入教师关联数据
     */
    private void insertTeachers(Long courseId, List<String> teacherIds, List<String> incharge) {
        String userId = String.valueOf(SecurityUtils.getUserId());
        String username = SecurityUtils.getUsername();
        Date now = new Date();
        
        List<AirpCourseTeacherRelation> relations = new ArrayList<>();
        
        for (String teacherId : teacherIds) {
            AirpCourseTeacherRelation relation = new AirpCourseTeacherRelation();
            relation.setCourseId(courseId);
            relation.setTeacherId(teacherId);
            
            // 判断是否是负责人
            if (incharge != null && incharge.contains(teacherId)) {
                relation.setIsIncharge("1");
            } else {
                relation.setIsIncharge("0");
            }
            
            relation.setCreateBy(userId);
            relation.setCreateUser(username);
            relation.setCreateTime(now);
            relation.setUpdateBy(userId);
            relation.setUpdateUser(username);
            relation.setUpdateTime(now);
            
            relations.add(relation);
        }
        
        courseTeacherMapper.insertTeacherRelationBatch(relations);
    }

    /**
     * 处理删除操作：批量删除教师关联或取消负责人
     */
    private void handleDeleteTeachers(Long courseId, List<String> teacherIds, 
                                      List<String> incharge) {
        // 删除教师（仅针对 teacherIds）
        if (teacherIds != null && !teacherIds.isEmpty()) {
            courseTeacherMapper.deleteTeacherRelationBatch(courseId, teacherIds);
        }
        // 取消负责人（仅针对 incharge），不删除记录
        if (incharge != null && !incharge.isEmpty()) {
            updateIncharge(courseId, incharge, "0");
        }
    }

    /**
     * 处理覆盖操作：先删除所有关联，再批量添加
     */
    private void handleOverTeachers(Long courseId, List<String> teacherIds, 
                                    List<String> incharge) {
        // 先清空所有教师关联
        courseTeacherMapper.deleteByCourseId(courseId);
        
        // 重新添加教师关联（包括负责人信息）
        if (teacherIds != null && !teacherIds.isEmpty()) {
            // 覆盖场景：只按 teacherIds 写入；incharge 仅对其中存在的ID标记生效
            insertTeachers(courseId, teacherIds, incharge);
        }
    }
    
    /**
     * 批量更新负责人标记
     */
    private void updateIncharge(Long courseId, List<String> teacherIds, String isIncharge) {
        courseTeacherMapper.updateInchargeBatch(courseId, teacherIds, isIncharge,
                String.valueOf(SecurityUtils.getUserId()), SecurityUtils.getUsername());
    }
}

