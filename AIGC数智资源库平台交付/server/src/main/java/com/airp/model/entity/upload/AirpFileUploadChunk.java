package com.airp.model.entity.upload;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * AirpFileUploadChunk
 *
 * <p>文件分片实体，映射表 airp_file_upload_chunk。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/18
 */
@Getter
@Setter
@TableName("airp_file_upload_chunk")
public class AirpFileUploadChunk extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 分片ID */
    @TableId(type = IdType.AUTO)
    private Long chunkId;

    /** 任务ID（关联airp_file_upload_task） */
    private Long taskId;

    /** 分片索引（从0开始） */
    private Integer chunkIndex;

    /** 分片大小（字节） */
    private Long chunkSize;

    /** 分片MD5哈希值（用于校验分片完整性） */
    private String chunkHash;

    /** 临时存储路径（本地临时文件路径） */
    private String tempPath;

    /** 临时文件名（如：0.chunk） */
    private String tempFileName;

    /** 分片状态（0=未上传，1=已上传到临时目录，2=上传失败） */
    private String chunkStatus;

    /** 上传重试次数 */
    private Integer uploadRetryCount;

    /** 上传完成时间 */
    private Date uploadTime;

    /** 错误信息 */
    private String errorMessage;

    // 排除BaseEntity中不需要的字段
    /** 搜索值（继承自BaseEntity，此处排除持久化） */
    @TableField(exist = false)
    private String searchValue;

    /** 扩展参数（继承自BaseEntity，此处排除持久化） */
    @TableField(exist = false)
    private String params;

    /** 备注（继承自BaseEntity，此处排除持久化） */
    @TableField(exist = false)
    private String remark;

    /** 创建者（继承自BaseEntity，但此表没有create_by字段，排除持久化） */
    @TableField(exist = false)
    private String createBy;

    /** 创建人（继承自BaseEntity，但此表没有create_user字段，排除持久化） */
    @TableField(exist = false)
    private String createUser;

    /** 更新者（继承自BaseEntity，但此表没有update_by字段，排除持久化） */
    @TableField(exist = false)
    private String updateBy;

    /** 更新人（继承自BaseEntity，但此表没有update_user字段，排除持久化） */
    @TableField(exist = false)
    private String updateUser;

    /** 更新时间（继承自BaseEntity，但此表没有update_time字段，排除持久化） */
    @TableField(exist = false)
    private Date updateTime;
}


