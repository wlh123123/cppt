package com.airp.service.biz.resource;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import com.airp.common.utils.SecurityUtils;
import com.airp.mapper.AirpResourceMapper;
import com.airp.mapper.AirpMyUploadsMapper;
import com.airp.model.entity.resource.AirpResource;

/**
 * AirpMyUploadsServiceImpl
 * 
 * <p>我的上传服务实现，提供当前用户上传资源的分页查询、筛选、状态转换与重新提交审核等能力。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/16
 */
@Service
public class AirpMyUploadsServiceImpl {
    
    @Autowired
    private AirpMyUploadsMapper airpMyUploadsMapper;
    
    @Autowired
    private AirpResourceMapper airpResourceMapper;
    
    /**
     * 分页查询当前用户的上传资源（通用入口）。
     *
     * @param params 请求参数（page/pageNum/pageSize 等）
     * @return 分页结果：rows/total/pageNum/pageSize
     */
    public Map<String, Object> selectMyUploads(Map<String, Object> params) {
        try {
            // 获取当前用户
            Long currentUserId = SecurityUtils.getUserId();
            params.put("createBy", currentUserId != null ? String.valueOf(currentUserId) : null);
            
            // 获取分页参数
            Integer pageNum = (Integer) params.get("page");
            Integer pageSize = (Integer) params.get("pageSize");
            if (pageNum == null) {
                pageNum = 1;
            }
            if (pageSize == null) {
                pageSize = 10;
            }
            
            // 使用PageHelper进行分页
            PageHelper.startPage(pageNum, pageSize);
            
            // 查询数据 - 使用通用的查询方法
            List<AirpResource> list = airpMyUploadsMapper.selectMyUploadsList(params);
            
            // 使用PageInfo获取分页信息
            PageInfo<AirpResource> pageInfo = new PageInfo<>(list);
            
            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            // 统一 rows 内文件类型为不带点号
            for (AirpResource r : list) {
                r.setFileType(normalizeFileType(r.getFileType()));
            }
            result.put("rows", list);
            result.put("total", pageInfo.getTotal());
            result.put("pageNum", pageInfo.getPageNum());
            result.put("pageSize", pageInfo.getPageSize());
            
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("查询我的上传文件失败: " + e.getMessage());
        }
    }

    /**
     * 分页查询当前用户的上传资源（带状态筛选）。
     *
     * @param params 请求参数（page/pageNum/pageSize、pendingOnly、approvedOnly 等）
     * @return 分页结果：rows/total/pageNum/pageSize
     */
    public Map<String, Object> selectMyUploadsList(Map<String, Object> params) {
        try {
            // 获取当前用户
            Long currentUserId = SecurityUtils.getUserId();
            params.put("createBy", currentUserId != null ? String.valueOf(currentUserId) : null);
            
            // 获取分页参数 - 兼容前端传的page参数
            Integer pageNum = (Integer) params.get("pageNum");
            Integer page = (Integer) params.get("page");
            Integer pageSize = (Integer) params.get("pageSize");
            
            // 优先使用pageNum，如果没有则使用page
            if (pageNum == null && page != null) {
                pageNum = page;
            }
            if (pageNum == null) {
                pageNum = 1;
            }
            if (pageSize == null) {
                pageSize = 10;
            }
            
            System.out.println("分页参数: pageNum=" + pageNum + ", pageSize=" + pageSize);
            
            // 使用PageHelper进行分页
            PageHelper.startPage(pageNum, pageSize);
            
            // 查询数据
            List<AirpResource> list;
            
            Boolean pendingOnly = (Boolean) params.get("pendingOnly");
            Boolean approvedOnly = (Boolean) params.get("approvedOnly");
            
            if (Boolean.TRUE.equals(pendingOnly)) {
                // 查询待审核文件（包含0-待审核和2-拒绝）
                list = airpMyUploadsMapper.selectPendingUploads(params);
            } else if (Boolean.TRUE.equals(approvedOnly)) {
                // 查询已审批文件（只包含1-通过）
                list = airpMyUploadsMapper.selectApprovedUploads(params);
            } else {
                // 查询全部文件
                list = airpMyUploadsMapper.selectMyUploadsList(params);
            }
            
            // 使用PageInfo获取分页信息
            PageInfo<AirpResource> pageInfo = new PageInfo<>(list);
            long total = pageInfo.getTotal();
            
            // 转换状态值为前端需要的格式
            for (AirpResource resource : list) {
                String status = convertStatusToLabel(resource.getAuditStatus());
                resource.setAuditStatus(status);
                // 透传createBy，不覆写
                // 统一文件类型为不带点号
                resource.setFileType(normalizeFileType(resource.getFileType()));
            }
            
            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("total", total);
            result.put("rows", list);
            result.put("pageNum", pageInfo.getPageNum());
            result.put("pageSize", pageInfo.getPageSize());
            
            return result;
        } catch (Exception e) {
            throw new RuntimeException("查询我的上传列表失败: " + e.getMessage());
        }
    }
    

    
    /**
     * 重新提交审核：将拒绝状态的资源置为待审核。
     *
     * @param resourceId 资源ID
     * @return 是否成功
     */
    @Transactional
    public boolean resubmitForApproval(Long resourceId) {
        try {
            // 检查文件是否属于当前用户且状态为拒绝
            Long currentUserId = SecurityUtils.getUserId();
            AirpResource resource = airpMyUploadsMapper.selectMyUploadById(resourceId, currentUserId != null ? String.valueOf(currentUserId) : null);
            if (resource == null || !"2".equals(resource.getAuditStatus())) {
                return false;
            }
            
            // 更新状态为待审核
            AirpResource updateResource = new AirpResource();
            updateResource.setResourceId(resourceId);
            updateResource.setAuditStatus("0"); // 0-待审核
            updateResource.setAuditRemark(null); // 清空审核备注
            updateResource.setUpdateBy(currentUserId != null ? String.valueOf(currentUserId) : null);
            updateResource.setUpdateTime(new Date());
            
            int result = airpResourceMapper.updateAirpResource(updateResource);
            return result > 0;
        } catch (Exception e) {
            throw new RuntimeException("重新提交审核失败: " + e.getMessage());
        }
    }
    

    
    /**
     * 查询当前用户的单个上传资源详情。
     *
     * @param resourceId 资源ID
     * @return 资源详情，可能为null
     */
    public AirpResource selectMyUploadById(Long resourceId) {
        Long currentUserId = SecurityUtils.getUserId();
        return airpMyUploadsMapper.selectMyUploadById(resourceId, currentUserId != null ? String.valueOf(currentUserId) : null);
    }
    

    
    /**
     * 转换状态值为标签。
     */
    private String convertStatusToLabel(String status) {
        if (status == null) {
            return "未知";
        }
        
        switch (status) {
            case "0":
                return "待审核";
            case "1":
                return "通过";
            case "2":
                return "不通过";
            default:
                return status; // 如果已经是标签格式，直接返回
        }
    }
    
    /**
     * 规范化文件类型：去掉前导点号，统一为不带"."
     */
    private String normalizeFileType(String fileType) {
        if (fileType == null || fileType.isEmpty()) {
            return fileType;
        }
        String t = fileType.trim();
        return t.startsWith(".") ? t.substring(1) : t;
    }
    

}