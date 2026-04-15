package com.airp.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.airp.model.entity.resource.AirpResourceLibrary;
import org.apache.ibatis.annotations.Param;

/**
 * 资源库类型Mapper接口
 * 
 * @author airp
 * @date 2025-08-14
 */
public interface AirpResourceLibraryMapper extends BaseMapper<AirpResourceLibrary>
{
    /**
     * 查询资源库类型
     * 
     * @param libraryId 资源库类型ID
     * @return 资源库类型
     */
    public AirpResourceLibrary selectAirpResourceLibraryByLibraryId(Long libraryId);

    /**
     * 查询资源库类型列表
     * 
     * @param airpResourceLibrary 资源库类型
     * @return 资源库类型集合
     */
    public List<AirpResourceLibrary> selectAirpResourceLibraryList(AirpResourceLibrary airpResourceLibrary);

    /**
     * 新增资源库类型
     * 
     * @param airpResourceLibrary 资源库类型
     * @return 结果
     */
    public int insertAirpResourceLibrary(AirpResourceLibrary airpResourceLibrary);

    /**
     * 修改资源库类型
     * 
     * @param airpResourceLibrary 资源库类型
     * @return 结果
     */
    public int updateAirpResourceLibrary(AirpResourceLibrary airpResourceLibrary);

    /**
     * 删除资源库类型
     * 
     * @param libraryId 资源库类型ID
     * @return 结果
     */
    public int deleteAirpResourceLibraryByLibraryId(Long libraryId);

    /**
     * 批量删除资源库类型
     * 
     * @param libraryIds 需要删除的数据ID
     * @return 结果
     */
    public int deleteAirpResourceLibraryByLibraryIds(Long[] libraryIds);
    
    /**
     * 查询当前最大的排序号
     * 
     * @return 最大的orderNum值
     */
    public Integer selectMaxOrderNum();
    
    /**
     * 检查资源库名称是否唯一
     * 
     * @param libraryName 资源库名称
     * @param libraryId 资源库ID（修改时传入，新增时传null）
     * @return 存在相同名称的资源库数量
     */
    public int checkLibraryNameUnique(@Param("libraryName") String libraryName, @Param("libraryId") Long libraryId);
} 