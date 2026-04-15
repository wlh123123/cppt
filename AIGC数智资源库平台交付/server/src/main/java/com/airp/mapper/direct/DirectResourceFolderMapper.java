package com.airp.mapper.direct;

import com.airp.model.entity.resource.AirpResourceFolder;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DirectResourceFolderMapper extends BaseMapper<AirpResourceFolder> {
    
    /**
     * 根据文件夹ID查询文件夹（自定义方法，只查询数据库表中存在的字段）
     * @param folderId 文件夹ID
     * @return 文件夹信息
     */
    AirpResourceFolder selectById(@Param("folderId") Long folderId);
    
    /**
     * 根据资源库ID查询根目录文件夹
     * @param resourceLibraryId 资源库ID
     * @return 根目录文件夹列表
     */
    List<AirpResourceFolder> selectRootFolderByLibraryId(@Param("resourceLibraryId") Long resourceLibraryId);
}


