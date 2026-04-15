package com.airp.controller.org;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.config.OrgApiConfig;
import com.airp.model.dto.response.PageResult;
import com.airp.model.external.org.OrgDeptVO;
import com.airp.model.external.org.OrgUserVO;
import com.airp.model.external.org.Result;
import com.airp.model.external.org.service.DeptNode;
import com.airp.service.org.OrgManageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * OrgController
 * 
 * <p>组织架构管理接口：提供教师/学生组织架构树、按部门查询教师/学生/课程列表、班级列表等接口。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/26
 */
@Api(tags = "组织架构管理接口")
@RestController
@RequestMapping("/api/org")
public class OrgController {

    @Resource
    private OrgManageService orgManageService;

    @Resource
    private OrgApiConfig orgApiConfig;

    /**
     * 获取教师学院列表。
     *
     * @return 教师组织架构（平铺列表）
     */
    @ApiOperation("获取教师学院列表")
    @GetMapping("/teachers/categories")
    public ApiResponse<List<OrgDeptVO>> getTeacherCategories() {
        String tenantCode = orgApiConfig.getXTenantKey();
        Result<List<DeptNode>> result = 
            orgManageService.getTeacherTree(tenantCode);
        if (result.getCode() == 200) {
            List<DeptNode> flatData = result.getData();
            List<OrgDeptVO> voList = flatData.stream()
                    .map(OrgDeptVO::new)
                    .collect(Collectors.toList());
            return ApiResponse.success(voList);
        }
        return ApiResponse.error(ResponseCode.INTERNAL_ERROR, result.getMessage());
    }

    /**
     * 获取学生学院列表。
     *
     * @return 学生组织架构（平铺列表）
     */
    @ApiOperation("获取学生学院列表")
    @GetMapping("/students/categories")
    public ApiResponse<List<OrgDeptVO>> getStudentCategories() {
        String tenantCode = orgApiConfig.getXTenantKey();
        Result<List<DeptNode>> result = 
            orgManageService.getStudentTree(tenantCode);
        if (result.getCode() == 200) {
            List<DeptNode> flatData = result.getData();
            List<OrgDeptVO> voList = flatData.stream()
                    .map(OrgDeptVO::new)
                    .collect(Collectors.toList());
            return ApiResponse.success(voList);
        }
        return ApiResponse.error(ResponseCode.INTERNAL_ERROR, result.getMessage());
    }

    /**
     * 根据学院ID获取教师列表。
     *
     * @param deptId 部门/学院ID（可选）
     * @param page 页码
     * @param size 每页大小
     * @return 教师列表（分页）
     */
    @ApiOperation("根据学院ID获取教师列表")
    @GetMapping("/teachers")
    public ApiResponse<PageResult<OrgUserVO>> getTeachers(
            @ApiParam(value = "部门/学院ID（可选）") @RequestParam(required = false) String deptId,
            @ApiParam(value = "页码") @RequestParam(defaultValue = "1") Integer page,
            @ApiParam(value = "每页大小") @RequestParam(defaultValue = "10") Integer size
    ) {
        try {
            PageResult<OrgUserVO> result;
            if (deptId != null && !deptId.isEmpty()) {
                result = orgManageService.getTeachers(deptId, page, size);
            } else {
                result = orgManageService.getTeachers(page, size);
            }
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取教师列表失败: " + e.getMessage());
        }
    }

    /**
     * 根据学院ID获取学生列表。
     *
     * @param deptId 部门/学院ID（可选）
     * @param page 页码
     * @param size 每页大小
     * @return 学生列表（分页）
     */
    @ApiOperation("根据学院ID获取学生列表")
    @GetMapping("/students")
    public ApiResponse<PageResult<OrgUserVO>> getStudents(
            @ApiParam(value = "部门/学院ID（可选）") @RequestParam(required = false) String deptId,
            @ApiParam(value = "页码") @RequestParam(defaultValue = "1") Integer page,
            @ApiParam(value = "每页大小") @RequestParam(defaultValue = "10") Integer size
    ) {
        try {
            PageResult<OrgUserVO> result;
            if (deptId != null && !deptId.isEmpty()) {
                result = orgManageService.getStudents(deptId, page, size);
            } else {
                result = orgManageService.getStudents(page, size);
            }
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取学生列表失败: " + e.getMessage());
        }
    }

    /**
     * 更新学生组织架构树。
     * 从外部API同步学生组织架构树数据到本地数据库。
     *
     * @return 更新结果
     */
    @ApiOperation("更新学生组织架构树")
    @PostMapping("/update/students/structure")
    public ApiResponse<Boolean> updateStudentOrgStructure() {
        try {
            boolean success = orgManageService.updateStudentOrgStructureFromApi();
            if (success) {
                return ApiResponse.success(true, "更新学生组织架构树成功");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "更新学生组织架构树失败");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "更新学生组织架构树异常: " + e.getMessage());
        }
    }

    /**
     * 更新教师组织架构树。
     * 从外部API同步教师组织架构树数据到本地数据库。
     *
     * @return 更新结果
     */
    @ApiOperation("更新教师组织架构树")
    @PostMapping("/update/teachers/structure")
    public ApiResponse<Boolean> updateTeacherOrgStructure() {
        try {
            boolean success = orgManageService.updateTeacherOrgStructureFromApi();
            if (success) {
                return ApiResponse.success(true, "更新教师组织架构树成功");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "更新教师组织架构树失败");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "更新教师组织架构树异常: " + e.getMessage());
        }
    }

    /**
     * 更新学生列表。
     * 从外部API同步学生列表数据到本地数据库。
     *
     * @return 更新结果
     */
    @ApiOperation("更新学生列表")
    @PostMapping("/update/students")
    public ApiResponse<Boolean> updateStudents() {
        try {
            boolean success = orgManageService.updateStudentsFromApi();
            if (success) {
                return ApiResponse.success(true, "更新学生列表成功");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "更新学生列表失败");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "更新学生列表异常: " + e.getMessage());
        }
    }

    /**
     * 更新教师列表。
     * 从外部API同步教师列表数据到本地数据库。
     *
     * @return 更新结果
     */
    @ApiOperation("更新教师列表")
    @PostMapping("/update/teachers")
    public ApiResponse<Boolean> updateTeachers() {
        try {
            boolean success = orgManageService.updateTeachersFromApi();
            if (success) {
                return ApiResponse.success(true, "更新教师列表成功");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "更新教师列表失败");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "更新教师列表异常: " + e.getMessage());
        }
    }

    /**
     * 更新组织数据（总接口）。
     * 一次性更新学生组织架构树、教师组织架构树、学生列表、教师列表。
     *
     * @return 更新结果，包含各项更新的成功状态
     */
    @ApiOperation("更新组织数据（总接口）")
    @PostMapping("/update/all")
    public ApiResponse<Map<String, Boolean>> updateAllOrgData() {
        Map<String, Boolean> results = new HashMap<>();
        boolean allSuccess = true;

        // 更新学生组织架构树
        try {
            boolean success = orgManageService.updateStudentOrgStructureFromApi();
            results.put("学生组织架构树", success);
            if (!success) {
                allSuccess = false;
            }
        } catch (Exception e) {
            results.put("学生组织架构树", false);
            allSuccess = false;
        }

        // 更新教师组织架构树
        try {
            boolean success = orgManageService.updateTeacherOrgStructureFromApi();
            results.put("教师组织架构树", success);
            if (!success) {
                allSuccess = false;
            }
        } catch (Exception e) {
            results.put("教师组织架构树", false);
            allSuccess = false;
        }

        // 更新学生列表
        try {
            boolean success = orgManageService.updateStudentsFromApi();
            results.put("学生列表", success);
            if (!success) {
                allSuccess = false;
            }
        } catch (Exception e) {
            results.put("学生列表", false);
            allSuccess = false;
        }

        // 更新教师列表
        try {
            boolean success = orgManageService.updateTeachersFromApi();
            results.put("教师列表", success);
            if (!success) {
                allSuccess = false;
            }
        } catch (Exception e) {
            results.put("教师列表", false);
            allSuccess = false;
        }

        if (allSuccess) {
            return ApiResponse.success(results, "更新组织数据成功");
        } else {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "更新组织数据失败");
        }
    }

}

