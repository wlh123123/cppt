package com.airp.model.entity.upload;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpAttachment
 *
 * <p>附件实体，映射表 airp_attachment。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/20
 */
@Getter
@Setter
@TableName("airp_attachment")
public class AirpAttachment extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 附件ID */
    @TableId(type = IdType.AUTO)
    private Long attachmentId;

    /** 原始文件名 */
    private String fileName;

    /** 文件大小（字节） */
    private Long fileSize;

    /** 文件类型（扩展名，如pdf、mp4） */
    private String fileType;

    /** Content-Type（如application/pdf） */
    private String contentType;

    /** 文件MD5哈希值（用于唯一标识文件） */
    private String fileHash;

    /** OSS存储路径（上传到OSS后的完整路径，异步上传完成后填充） */
    private String ossPath;

    /** OSS存储桶名称 */
    private String ossBucket;

    /** OSS对象键 */
    private String ossKey;

    /** 存储类型（obs=华为云OBS，minio=MinIO，local=本地存储） */
    private String storageType;

    /** 业务类型（如：message=消息附件，course=课程附件等） */
    private String businessType;

    /** 业务ID（关联的业务记录ID） */
    private Long businessId;

    /** 上传任务ID（关联airp_file_upload_task） */
    private Long uploadTaskId;

    /** 状态（0=正常，1=停用） */
    private String status;

    /** 删除标志（0=存在，2=删除） */
    private String delFlag;

    @Override
    public String toString() {
        return "AirpAttachment{" +
                "attachmentId=" + attachmentId +
                ", fileName='" + fileName + '\'' +
                ", fileSize=" + fileSize +
                ", fileType='" + fileType + '\'' +
                ", contentType='" + contentType + '\'' +
                ", fileHash='" + fileHash + '\'' +
                ", ossPath='" + ossPath + '\'' +
                ", ossBucket='" + ossBucket + '\'' +
                ", ossKey='" + ossKey + '\'' +
                ", storageType='" + storageType + '\'' +
                ", businessType='" + businessType + '\'' +
                ", businessId=" + businessId +
                ", uploadTaskId=" + uploadTaskId +
                ", status='" + status + '\'' +
                ", delFlag='" + delFlag + '\'' +
                '}';
    }
}


































