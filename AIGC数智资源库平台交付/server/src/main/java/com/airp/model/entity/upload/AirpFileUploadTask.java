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
 * AirpFileUploadTask
 *
 * <p>文件上传任务实体，映射表 airp_file_upload_task。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/18
 */
@Getter
@Setter
@TableName("airp_file_upload_task")
public class AirpFileUploadTask extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 任务ID */
    @TableId(type = IdType.AUTO)
    private Long taskId;

    /** 任务编码（唯一标识，用于前端查询） */
    private String taskCode;

    /** 原始文件名 */
    private String fileName;

    /** 文件总大小（字节） */
    private Long fileSize;

    /** 文件MD5哈希值（用于唯一标识文件） */
    private String fileHash;

    /** 文件类型（扩展名，如pdf、mp4） */
    private String fileType;

    /** Content-Type（如application/pdf） */
    private String contentType;

    /** 分片大小（字节，默认5MB） */
    private Integer chunkSize;

    /** 总分片数量 */
    private Integer chunkCount;

    /** 已上传分片数量 */
    private Integer uploadedChunkCount;

    /** 上传进度（百分比，0-100） */
    private java.math.BigDecimal uploadProgress;

    /** 业务类型（resource=资源管理，course=课程视频） */
    private String businessType;

    /** 业务ID（资源库ID或课程ID） */
    private Long businessId;

    /** 文件夹ID（资源管理的文件夹ID） */
    private Long folderId;

    /** 临时存储路径（本地临时目录） */
    private String tempPath;

    /** 合并后的临时文件路径 */
    private String tempFilePath;

    /** OSS存储路径（上传到OSS后的路径） */
    private String ossPath;

    /** OSS存储桶名称 */
    private String ossBucket;

    /** OSS对象键 */
    private String ossKey;

    /** OSS文件的ETag（用于完整性校验） */
    private String ossEtag;

    /** 资源ID（创建资源记录后的ID） */
    private Long resourceId;

    /** 任务状态（0=分片上传中，1=分片上传完成，2=合并中，3=合并完成，4=上传OSS中，5=已完成，6=已失败，7=已取消） */
    private String taskStatus;

    /** 错误信息 */
    private String errorMessage;

    /** 错误代码 */
    private String errorCode;

    /** 开始上传时间 */
    private Date startTime;

    /** 完成时间 */
    private Date completeTime;

    /** 过期时间（用于清理过期任务） */
    private Date expireTime;

    /** 扩展数据（JSON格式） */
    private String extraData;

    // 排除BaseEntity中不需要的字段
    /** 搜索值（继承自BaseEntity，此处排除持久化） */
    @TableField(exist = false)
    private String searchValue;

    /** 扩展参数（继承自BaseEntity，此处排除持久化） */
    @TableField(exist = false)
    private String params;
}





























































