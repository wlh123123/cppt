package com.airp.mapper.upload;

import com.airp.model.entity.upload.AirpAttachment;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 附件Mapper接口
 * 
 * @author airp
 * @date 2025-01-20
 */
@Mapper
public interface AirpAttachmentMapper extends BaseMapper<AirpAttachment> {
    
    /**
     * 根据上传任务ID查询附件
     * 
     * @param uploadTaskId 上传任务ID
     * @return 附件信息
     */
    AirpAttachment selectByUploadTaskId(@Param("uploadTaskId") Long uploadTaskId);
    
    /**
     * 根据业务类型和业务ID查询附件列表
     * 
     * @param businessType 业务类型
     * @param businessId 业务ID
     * @return 附件列表
     */
    List<AirpAttachment> selectByBusinessTypeAndId(@Param("businessType") String businessType, 
                                                    @Param("businessId") Long businessId);
}


































