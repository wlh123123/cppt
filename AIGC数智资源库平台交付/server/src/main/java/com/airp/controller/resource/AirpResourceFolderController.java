package com.airp.controller.resource;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.common.utils.SecurityUtils;
import com.airp.model.entity.resource.AirpResourceFolder;
import com.airp.model.dto.request.resource.RenameFolderRequest;
import com.airp.model.dto.request.resource.DeleteFolderRequest;
import com.airp.service.biz.resource.AirpResourceFolderServiceImpl;
import com.airp.mapper.AirpResourceFolderMapper;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

/**
 * AirpResourceFolderController
 * 
 * <p>资源文件夹：文件夹的增删改查、树形结构、重命名等接口。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Api(tags = "资源文件夹管理")
@RestController
@RequestMapping("/api/resource/folder")
@Validated
public class AirpResourceFolderController
{
    @Autowired
    private AirpResourceFolderServiceImpl airpResourceFolderService;
    
    @Autowired
    private AirpResourceFolderMapper airpResourceFolderMapper;

    /**
     * 查询资源文件夹列表。
     * @param airpResourceFolder 查询条件
     * @return 文件夹列表
     */
    @ApiOperation("查询资源文件夹列表")
    @GetMapping("/list")
    public ApiResponse<List<AirpResourceFolder>> list(AirpResourceFolder airpResourceFolder)
    {
        try {
            List<AirpResourceFolder> list = airpResourceFolderService.selectAirpResourceFolderList(airpResourceFolder);
            return ApiResponse.success(list, "查询资源文件夹列表成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询资源文件夹列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取资源文件夹详细信息。
     * @param folderId 文件夹ID
     * @return 文件夹详情
     */
    @ApiOperation("获取资源文件夹详细信息")
    @GetMapping(value = "/{folderId}")
    public ApiResponse<AirpResourceFolder> getInfo(@PathVariable("folderId") @NotNull(message = "文件夹ID不能为空") Long folderId)
    {
        try {
            AirpResourceFolder airpResourceFolder = airpResourceFolderService.selectAirpResourceFolderByFolderId(folderId);
            if (airpResourceFolder == null) {
                return ApiResponse.error(ResponseCode.NOT_FOUND, "资源文件夹不存在");
            }
            return ApiResponse.success(airpResourceFolder, "获取资源文件夹详细信息成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取资源文件夹详细信息失败：" + e.getMessage());
        }
    }

    /**
     * 新增资源文件夹。
     * @param airpResourceFolder 文件夹实体
     * @return 新增后的信息
     */
    @ApiOperation("新增资源文件夹")
    @PostMapping
    public ApiResponse<Object> add(@RequestBody AirpResourceFolder airpResourceFolder)
    {
        try {
            // 从Token中获取当前用户信息（安全）
            Long currentUserId = SecurityUtils.getUserId();
            String currentUsername = SecurityUtils.getUsername();
            
            // 如果parentFolderId为空，则根据resourceLibraryId获取根目录ID
            if (airpResourceFolder.getParentFolderId() == null && airpResourceFolder.getResourceLibraryId() != null) {
                List<AirpResourceFolder> rootFolders = airpResourceFolderMapper.selectRootFolderByLibraryId(
                    airpResourceFolder.getResourceLibraryId());
                
                if (rootFolders != null && !rootFolders.isEmpty()) {
                    // 获取第一个根目录的ID并赋值给parentFolderId
                    airpResourceFolder.setParentFolderId(rootFolders.get(0).getFolderId());
                }
            }
            
            // 设置创建者和更新者信息
            airpResourceFolder.setCreateBy(String.valueOf(currentUserId));
            airpResourceFolder.setCreateUser(currentUsername);
            airpResourceFolder.setUpdateBy(String.valueOf(currentUserId));
            airpResourceFolder.setUpdateUser(currentUsername);
            
            int result = airpResourceFolderService.insertAirpResourceFolder(airpResourceFolder);
            if (result > 0) {
                // 返回新增的文件夹信息
                return ApiResponse.success(airpResourceFolder, "新增资源文件夹成功");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "新增资源文件夹失败");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "新增资源文件夹失败：" + e.getMessage());
        }
    }

    /**
     * 修改资源文件夹。
     * @param airpResourceFolder 文件夹实体
     * @return 操作结果
     */
    @ApiOperation("修改资源文件夹")
    @PutMapping
    public ApiResponse<Void> edit(@RequestBody AirpResourceFolder airpResourceFolder)
    {
        try {
            int result = airpResourceFolderService.updateAirpResourceFolder(airpResourceFolder);
            return result > 0 ? ApiResponse.success("修改资源文件夹成功") : 
                   ApiResponse.error(ResponseCode.INTERNAL_ERROR, "修改资源文件夹失败");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "修改资源文件夹失败：" + e.getMessage());
        }
    }

    /**
     * 删除文件夹（新版，支持单个和批量）
     * @deprecated 已废弃，请使用统一资源操作接口 POST /api/resource/operate?action=delete
     */
    @Deprecated
    @ApiOperation(value = "删除文件夹（支持单个和批量）", notes = "⚠️已废弃，请使用统一资源操作接口 POST /api/resource/operate?action=delete")
    @DeleteMapping("/folders")
    public ApiResponse<Void> deleteFolders(@RequestBody @Valid DeleteFolderRequest request)
    {
        try {
            Long[] folderIds = request.getFolderIds().toArray(new Long[0]);
            int result = airpResourceFolderService.deleteAirpResourceFolderByFolderIds(folderIds);
            return result > 0 ? ApiResponse.success("删除文件夹成功") : 
                   ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除文件夹失败");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除文件夹失败：" + e.getMessage());
        }
    }
    

    /**
     * 根据资源库类型查询文件夹树。
     * @param libraryId 资源库Id
     * @return 文件夹树
     */
    @ApiOperation("根据资源库ID查询文件夹树")
    @GetMapping("/tree/{libraryId}")
    public ApiResponse<List<AirpResourceFolder>> getFolderTree(@PathVariable("libraryId") @NotNull(message = "资源库ID不能为空") Long libraryId)
    {
        try {
            List<AirpResourceFolder> tree = airpResourceFolderService.selectAirpResourceFolderTreeByLibraryId(libraryId);
            return ApiResponse.success(tree, "查询文件夹树成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询文件夹树失败：" + e.getMessage());
        }
    }

    /**
     * 重命名文件夹（新版，简化参数）
     */
    @ApiOperation("重命名文件夹")
    @PutMapping("/folders/{folderId}/name")
    public ApiResponse<Void> renameFolderNew(
            @ApiParam("文件夹ID") @PathVariable @NotNull(message = "文件夹ID不能为空") Long folderId,
            @RequestBody @Valid RenameFolderRequest request) {
        try {
            // 查询文件夹以获取必要信息
            AirpResourceFolder folder = airpResourceFolderService.selectAirpResourceFolderByFolderId(folderId);
            if (folder == null) {
                return ApiResponse.error(ResponseCode.NOT_FOUND, "文件夹不存在");
            }
            
            // 调用服务层重命名文件夹
            int result = airpResourceFolderService.renameFolder(
                folderId, 
                folder.getFolderName(),  // 从数据库查询的旧名称
                request.getName(),       // 新名称
                folder.getResourceLibraryId()  // 从数据库查询的资源库类型
            );
            
            if (result > 0) {
                return ApiResponse.success("重命名成功");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "重命名失败");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "重命名失败：" + e.getMessage());
        }
    }
    
} 