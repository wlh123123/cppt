package com.airp.service.biz.course;

import com.airp.common.core.domain.ResponseCode;
import com.airp.common.utils.SecurityUtils;
import com.airp.exception.BusinessException;
import com.airp.mapper.AirpCourseFootMapper;
import com.airp.model.dto.request.course.CourseFootRecordRequest;
import com.airp.model.entity.course.AirpCourseFoot;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * AirpCourseFootServiceImpl
 *
 * <p>负责记录学生访问课程/目录/资源/作业的足迹信息。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/11/17
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class AirpCourseFootServiceImpl {

    @Resource
    private AirpCourseFootMapper courseFootMapper;

    /**
     * 写入或更新课程足迹记录
     *
     * @param request 请求体，包含课程及其子对象的标识
     */
    public void recordCourseFoot(CourseFootRecordRequest request) {
        if (request == null || request.getCourseId() == null) {
            throw BusinessException.paramError("courseId不能为空");
        }

        String studentId = String.valueOf(SecurityUtils.getUserId());
        String username = SecurityUtils.getUsername();

        Long courseId = request.getCourseId();
        Long catalogId = normalizeId(request.getCatalogId());
        Long resourceId = normalizeId(request.getResourceId());
        Long homeworkId = normalizeId(request.getHomeworkId());

        AirpCourseFoot existed = courseFootMapper.selectByUniqueKeys(
            studentId, courseId, catalogId, resourceId, homeworkId);

        if (existed == null) {
            AirpCourseFoot entity = new AirpCourseFoot();
            entity.setStudentId(studentId);
            entity.setCourseId(courseId);
            entity.setCatalogId(catalogId);
            entity.setResourceId(resourceId);
            entity.setHomeworkId(homeworkId);
            entity.setStatus("0");
            entity.setDelFlag("0");
            entity.setCreateBy(studentId);
            entity.setCreateUser(username);
            entity.setUpdateBy(studentId);
            entity.setUpdateUser(username);

            int inserted = courseFootMapper.insert(entity);
            if (inserted <= 0) {
                throw new BusinessException(ResponseCode.INTERNAL_ERROR, "写入课程足迹失败");
            }
        } else {
            courseFootMapper.touch(existed.getFootId(), studentId, username);
        }
    }

    private Long normalizeId(Long value) {
        return value == null ? 0L : value;
    }

    /**
     * 检查当前用户是否学习过指定课程
     *
     * @param courseId 课程ID
     * @return 是否学习过（true表示学习过，false表示未学习过）
     */
    public boolean checkCourseLearned(Long courseId) {
        if (courseId == null) {
            return false;
        }

        String studentId = String.valueOf(SecurityUtils.getUserId());

        // 查询是否存在该用户对该课程的学习记录（只要存在任意一条有效记录即可）
        LambdaQueryWrapper<AirpCourseFoot> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AirpCourseFoot::getStudentId, studentId)
                .eq(AirpCourseFoot::getCourseId, courseId)
                .eq(AirpCourseFoot::getDelFlag, "0")  // 未删除
                .eq(AirpCourseFoot::getStatus, "0")    // 正常状态
                .last("LIMIT 1");

        AirpCourseFoot foot = courseFootMapper.selectOne(queryWrapper);
        return foot != null;
    }
}


























