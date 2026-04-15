package com.airp.model.entity.approve;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * AirpApprovalRelation
 *
 * <p>资源审批关联表实体，用于记录资源ID和流程任务ID的关联关系</p>
 *
 * @author Adam_
 * @version 1.0
 * @since 2025/12/22
 */
@Getter
@Setter
@TableName("airp_approval_relation")
public class AirpApprovalRelation extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 审批关联ID */
    @TableId(type = IdType.AUTO)
    private Long approvalId;

    // === 资源库侧信息（与airp_resource表对应） ===
    /** 资源ID（关联airp_resource.resource_id） */
    private Long resourceId;

    /** 资源名称（冗余存储） */
    private String resourceName;

    /** 文件类型（冗余，关联airp_resource.file_type） */
    private String fileType;

    /** 文件大小（冗余） */
    private Long fileSize;

    /** 所属文件夹ID（关联airp_resource.folder_id） */
    private Long folderId;

    // === 发起人信息 ===
    /** 发起人ID（用户ID，关联airp_org_student.user_id或airp_org_teacher.user_id） */
    private String createBy;

    /** 发起人用户名（冗余） */
    private String createUser;

    /** 发起人部门ID（冗余，关联airp_org_structure.dept_id） */
    private String deptId;

    /** 发起人部门名称（冗余） */
    private String deptName;

    /** 发起审批时间 */
    private Date initiateTime;

    // === 流程引擎侧信息（与接口文档字段对应） ===
    /** 流程定义ID（审批模板ID，对应接口中的deployId） */
    private String deployId;

    /** 流程引擎的任务ID（唯一，对应接口中的deployTaskId） */
    private String deployTaskId;

    /** 流程实例ID（对应接口中的processInstanceId） */
    private String processInstanceId;

    /** 流程定义ID（对应接口中的processDefinitionId） */
    private String processDefinitionId;

    /** 节点任务ID（对应接口中的taskId） */
    private String taskId;

    // === 审批状态（同步自流程引擎，与airp_resource.audit_status对应） ===
    /** 审批状态: PENDING(待发起)/APPROVING(审批中)/APPROVED(已通过)/REJECTED(已驳回)/RETURNED(已退回)/CANCELLED(已取消) */
    private String approvalStatus;

    /** 当前审批节点key（对应接口中的taskDefinitionKey） */
    private String currentNodeKey;

    /** 当前审批节点名称（对应接口中的taskName） */
    private String currentNodeName;

    // === 审批人信息（JSON存储，与接口格式一致） ===
    /** 当前审批人ID列表（对应接口中的userId数组） */
    private String currentApproverIds; // JSON字符串，存储时转换为JSON

    /** 当前审批人姓名列表 */
    private String currentApproverNames; // JSON字符串，存储时转换为JSON

    // === 时间信息 ===
    /** 审批开始时间（第一个审批人接收时间） */
    private Date approvalStartTime;

    /** 审批结束时间 */
    private Date approvalEndTime;

    /** 最后同步时间 */
    private Date lastSyncTime;

    // === 统计信息 ===
    /** 总审批节点数 */
    private Integer totalApprovalNodes;

    /** 已完成节点数 */
    private Integer completedNodes;

    /** 驳回次数 */
    private Integer rejectCount;

    /** 提交时间（对应接口中的submitTime） */
    private Date submitTime;

    // === 扩展信息（JSON格式） ===
    /** 扩展信息（优先级、紧急程度等） */
    private String extendInfo; // JSON字符串

    // === 系统字段（与现有表结构一致） ===
    /** 状态（0正常 1停用） */
    private String status;

    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;
}



















