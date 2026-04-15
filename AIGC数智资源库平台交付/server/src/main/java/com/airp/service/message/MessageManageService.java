package com.airp.service.message;

import com.airp.common.core.domain.ResponseCode;
import com.airp.common.utils.SecurityUtils;
import com.airp.common.utils.VOConverterUtils;
import com.airp.exception.BusinessException;
import com.airp.mapper.AirpMessageMapper;
import com.airp.mapper.AirpMessageReceiveMapper;
import com.airp.mapper.AirpMessageTemplateMapper;
import com.airp.model.dto.request.message.MessageOperationRequest;
import com.airp.model.dto.request.message.MessageQueryRequest;
import com.airp.model.dto.request.message.MessageSendRequest;
import com.airp.model.dto.response.PageResult;
import com.airp.model.dto.response.common.UserInfoVO;
import com.airp.model.dto.response.message.MessageListItemVO;
import com.airp.model.dto.response.message.MessageSendResponseVO;
import com.airp.model.dto.response.message.MessageUnreadCountVO;
import com.airp.model.entity.message.AirpMessage;
import com.airp.model.entity.message.AirpMessageReceive;
import com.airp.model.entity.message.AirpMessageTemplate;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * MessageManageService
 *
 * <p>消息中心服务，提供消息发送、查询与用户操作等能力。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageManageService {

    private static final String DEFAULT_STATUS_SENT = "1";
    private static final String DEL_FLAG_NORMAL = "0";
    private static final String DEL_FLAG_DELETED = "2";

    private final AirpMessageMapper messageMapper;
    private final AirpMessageReceiveMapper messageReceiveMapper;
    private final AirpMessageTemplateMapper messageTemplateMapper;

    /**
     * 发送消息
     *
     * @param request 发送请求
     * @return 发送结果
     */
    @Transactional(rollbackFor = Exception.class)
    public MessageSendResponseVO sendMessage(MessageSendRequest request) {
        if (request.getReceiverIds() == null || request.getReceiverIds().isEmpty()) {
            throw new BusinessException(ResponseCode.VALIDATION_ERROR, "接收者列表不能为空");
        }

        AirpMessageTemplate template = loadTemplate(request.getMessageType());
        Object[] templateArgs = extractTemplateArguments(request);
        Date now = new Date();
        AirpMessage message = buildMessageEntity(request, template, templateArgs, now);
        log.debug("准备发送消息: type={}, title={}, receivers={}",
            message.getMessageType(), message.getMessageTitle(), request.getReceiverIds());

        int rows = messageMapper.insert(message);
        if (rows != 1 || message.getMessageId() == null) {
            throw new BusinessException(ResponseCode.INTERNAL_ERROR, "保存消息失败，请稍后重试");
        }

        List<AirpMessageReceive> receiveList = buildReceiveEntities(request, message.getMessageId(), now);
        int insertCount = messageReceiveMapper.insertBatch(receiveList);
        if (insertCount != receiveList.size()) {
            throw new BusinessException(ResponseCode.INTERNAL_ERROR, "保存消息接收人失败，请稍后重试");
        }

        return new MessageSendResponseVO(message.getMessageId(), receiveList.size());
    }

    /**
     * 查询用户消息列表（分页）
     *
     * @param request 查询请求
     * @return 分页结果
     */
    public PageResult<MessageListItemVO> queryUserMessages(MessageQueryRequest request) {
        String receiverId = String.valueOf(SecurityUtils.getUserId());
        int page = request.getPage() == null ? 1 : request.getPage();
        int pageSize = request.getPageSize() == null ? 20 : request.getPageSize();
        if (page < 1) {
            page = 1;
        }
        if (pageSize <= 0) {
            pageSize = 20;
        }

        PageHelper.startPage(page, pageSize);
        List<AirpMessageReceive> records = messageReceiveMapper.selectUserMessages(receiverId, request.getIsRead());
        PageInfo<AirpMessageReceive> pageInfo = new PageInfo<>(records);

        List<MessageListItemVO> items = records.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());

        return PageResult.of(items, page, pageSize, pageInfo.getTotal());
    }

    /**
     * 获取当前登录用户的未读消息数量。
     *
     * @return 未读消息数量 VO
     */
    public MessageUnreadCountVO getUnreadMessageCount() {
        String receiverId = String.valueOf(SecurityUtils.getUserId());
        long unreadCount = messageReceiveMapper.countUnreadMessages(receiverId);

        MessageUnreadCountVO vo = new MessageUnreadCountVO();
        vo.setUnreadCount(unreadCount);

        String operatorName = null;
        try {
            operatorName = SecurityUtils.getUsername();
        } catch (BusinessException ex) {
            log.warn("获取当前用户名失败: {}", ex.getMessage());
        }

        UserInfoVO creator = new UserInfoVO();
        creator.setUserId(receiverId);
        creator.setUserName(operatorName);
        vo.setCreateBy(creator);

        UserInfoVO updater = new UserInfoVO();
        updater.setUserId(receiverId);
        updater.setUserName(operatorName);
        vo.setUpdateBy(updater);

        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        vo.setCreateTime(now);
        vo.setUpdateTime(now);

        return vo;
    }

    /**
     * 批量删除消息。
     *
     * @param request 操作请求
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteMessages(MessageOperationRequest request, boolean operateAll) {
        int affected;
        if (operateAll) {
            String receiverId = getCurrentUserId();
            affected = messageReceiveMapper.updateDeleteFlagByReceiver(receiverId, DEL_FLAG_DELETED);
        } else {
            validateOperationIds(request.getReceiveIds());
            affected = messageReceiveMapper.updateDeleteFlag(request.getReceiveIds(), DEL_FLAG_DELETED);
        }
        if (affected <= 0) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "未找到可删除的消息");
        }
    }

    // -------------------------------- private helpers --------------------------------

    /**
     * 构建待持久化的消息实体。
     *
     * @param request      发送请求
     * @param template     消息模板
     * @param templateArgs 模板参数
     * @param now          当前时间
     * @return 消息实体
     */
    private AirpMessage buildMessageEntity(MessageSendRequest request, AirpMessageTemplate template,
                                           Object[] templateArgs, Date now) {
        AirpMessage message = new AirpMessage();
        message.setMessageType(request.getMessageType());
        message.setMessageTitle(request.getMessageTitle());
        message.setMessageContent(resolveMessageContent(request, template, templateArgs));
        message.setRelationType(request.getRelationType());
        message.setRelationId(request.getRelationId());
        message.setSenderType(request.getSenderType());
        message.setSenderId(request.getSenderId());
        message.setSenderName(request.getSenderName());
        message.setPriority(request.getPriority() == null ? 1 : request.getPriority());
        message.setExpireTime(request.getExpireTime() == null ? null :
            Date.from(request.getExpireTime().atZone(ZoneId.systemDefault()).toInstant()));
        message.setStatus(DEFAULT_STATUS_SENT);
        message.setDelFlag(DEL_FLAG_NORMAL);
        message.setRemark(request.getRemark());
        message.setCreateBy(request.getSenderId());
        message.setCreateUser(request.getSenderName());
        message.setCreateTime(now);
        message.setUpdateBy(request.getSenderId());
        message.setUpdateUser(request.getSenderName());
        message.setUpdateTime(now);
        return message;
    }

    /**
     * 按消息类型加载有效模板。
     *
     * @param messageType 消息类型
     * @return 消息模板
     */
    private AirpMessageTemplate loadTemplate(String messageType) {
        AirpMessageTemplate template = messageTemplateMapper.selectByMessageType(messageType);
        if (template == null) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "未配置该类型的消息模板");
        }
        return template;
    }


    /**
     * 解析消息内容。
     *
     * @param request      发送请求
     * @param template     消息模板
     * @param templateArgs 模板参数
     * @return 消息内容
     */
    private String resolveMessageContent(MessageSendRequest request, AirpMessageTemplate template, Object[] templateArgs) {
        if (StringUtils.isNotBlank(request.getMessageContent())) {
            return request.getMessageContent();
        }
        if (template != null && StringUtils.isNotBlank(template.getTemplateContent())) {
            String content = formatTemplateString(template.getTemplateContent(), templateArgs);
            if (StringUtils.isNotBlank(content)) {
                return content;
            }
        }
        throw new BusinessException(ResponseCode.INTERNAL_ERROR, "消息模板缺少内容信息");
    }

    /**
     * 使用模板参数格式化文本。
     *
     * @param templateText 模板文本
     * @param templateArgs 模板参数
     * @return 格式化后的文本
     */
    private String formatTemplateString(String templateText, Object[] templateArgs) {
        if (StringUtils.isBlank(templateText) || templateArgs == null || templateArgs.length == 0) {
            return templateText;
        }
        try {
            return MessageFormat.format(templateText, templateArgs);
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException ex) {
            throw new BusinessException(ResponseCode.VALIDATION_ERROR, "模板参数数量与占位符不匹配");
        }
    }

    /**
     * 解析模板参数数组，包含资源审核场景的特殊处理。
     *
     * @param request 发送请求
     * @return 模板参数数组
     */
    /**
     * 提取外部传入的模板参数。
     *
     * @param request 发送请求
     * @return 模板参数数组
     */
    private Object[] extractTemplateArguments(MessageSendRequest request) {
        List<String> args = request.getMessageArgs();
        if (args == null || args.isEmpty()) {
            return null;
        }
        return args.toArray();
    }

    /**
     * 构建消息接收实体列表。
     *
     * @param request   发送请求
     * @param messageId 消息ID
     * @param now       当前时间
     * @return 接收记录列表
     */
    private List<AirpMessageReceive> buildReceiveEntities(MessageSendRequest request, Long messageId, Date now) {
        List<AirpMessageReceive> receiveList = new ArrayList<>(request.getReceiverIds().size());
        for (String receiver : request.getReceiverIds()) {
            AirpMessageReceive receive = new AirpMessageReceive();
            receive.setMessageId(messageId);
            receive.setReceiverId(receiver);
            receive.setIsRead(0);
            receive.setReadTime(null);
            receive.setDelFlag(DEL_FLAG_NORMAL);
            receive.setDeleteTime(null);
            receive.setCreateTime(now);
            receive.setUpdateTime(now);
            receiveList.add(receive);
        }
        return receiveList;
    }

    /**
     * 将接收记录转换为列表展示对象。
     *
     * @param record 接收记录
     * @return 列表项视图对象
     */
    private MessageListItemVO convertToVO(AirpMessageReceive record) {
        MessageListItemVO vo = new MessageListItemVO();
        vo.setReceiveId(record.getReceiveId());
        vo.setMessageId(record.getMessageId());
        vo.setIsRead(record.getIsRead());
        vo.setReadTime(record.getReadTime());
        vo.setDelFlag(record.getDelFlag());

        AirpMessage message = record.getMessage();
        if (message != null) {
            vo.setMessageType(message.getMessageType());
            vo.setMessageTitle(message.getMessageTitle());
            vo.setMessageContent(message.getMessageContent());
            vo.setRelationType(message.getRelationType());
            vo.setRelationId(message.getRelationId());
            vo.setSenderType(message.getSenderType());
            vo.setSenderId(message.getSenderId());
            vo.setSenderName(message.getSenderName());
            vo.setPriority(message.getPriority());
            vo.setExpireTime(message.getExpireTime());
            vo.setStatus(message.getStatus());
            VOConverterUtils.convertAuditFields(
                vo,
                message.getCreateBy(),
                message.getCreateUser(),
                message.getCreateTime(),
                message.getUpdateBy(),
                message.getUpdateUser(),
                message.getUpdateTime()
            );
        }

        return vo;
    }

    /**
     * 校验消息操作ID集合。
     *
     * @param receiveIds 接收记录ID集合
     */
    private void validateOperationIds(List<Long> receiveIds) {
        if (receiveIds == null || receiveIds.isEmpty()) {
            throw new BusinessException(ResponseCode.VALIDATION_ERROR, "消息ID集合不能为空");
        }
    }

    private String getCurrentUserId() {
        return String.valueOf(SecurityUtils.getUserId());
    }

    /**
     * 根据操作类型调用不同的业务方法。
     *
     * @param request 操作请求
     */
    @Transactional(rollbackFor = Exception.class)
    public void handleUserOperation(MessageOperationRequest request) {
        boolean operateAll = request.getReceiveIds() == null || request.getReceiveIds().isEmpty();
        switch (request.getAction()) {
            case READ:
                updateReadStatus(request, 1, operateAll);
                break;
            case DELETE:
                deleteMessages(request, operateAll);
                break;
            default:
                throw new BusinessException(ResponseCode.VALIDATION_ERROR, "不支持的操作类型");
        }
    }

    /**
     * 更新消息的已读状态。
     *
     * @param request      操作请求
     * @param targetStatus 目标状态
     */
    private void updateReadStatus(MessageOperationRequest request, int targetStatus, boolean operateAll) {
        int affected;
        if (operateAll) {
            String receiverId = getCurrentUserId();
            affected = messageReceiveMapper.updateReadStatusByReceiver(receiverId, targetStatus);
        } else {
            validateOperationIds(request.getReceiveIds());
            affected = messageReceiveMapper.updateReadStatus(request.getReceiveIds(), targetStatus);
        }
        if (affected <= 0) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "未找到可更新的消息或消息已被删除");
        }
    }
}