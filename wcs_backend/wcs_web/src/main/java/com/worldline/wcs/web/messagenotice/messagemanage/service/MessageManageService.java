package com.worldline.wcs.web.messagenotice.messagemanage.service;

import com.worldline.wcs.base.jpa.legacyframe.Message;
import com.worldline.wcs.base.jpa.legacyframe.MessageReceiver;
import com.worldline.wcs.base.jpa.legacyframe.MessageReceiverRepository;
import com.worldline.wcs.base.jpa.legacyframe.MessageReply;
import com.worldline.wcs.base.jpa.legacyframe.MessageReplyRepository;
import com.worldline.wcs.base.jpa.legacyframe.MessageRepository;
import com.worldline.wcs.base.jpa.system.Position;
import com.worldline.wcs.base.jpa.system.PositionRepository;
import com.worldline.wcs.base.jpa.system.User;
import com.worldline.wcs.base.jpa.system.UserPosition;
import com.worldline.wcs.base.jpa.system.UserPositionRepository;
import com.worldline.wcs.base.jpa.system.UserRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.service.system.SystemParamLookupService;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.messagenotice.messagemanage.dto.MessageDeleteRequest;
import com.worldline.wcs.web.messagenotice.messagemanage.dto.MessageDetailDto;
import com.worldline.wcs.web.messagenotice.messagemanage.dto.MessageListItem;
import com.worldline.wcs.web.messagenotice.messagemanage.dto.MessagePreAddResponse;
import com.worldline.wcs.web.messagenotice.messagemanage.dto.MessageQueryResponse;
import com.worldline.wcs.web.messagenotice.messagemanage.dto.MessageReplyDeleteRequest;
import com.worldline.wcs.web.messagenotice.messagemanage.dto.MessageReplyItem;
import com.worldline.wcs.web.messagenotice.messagemanage.dto.MessageReplyRequest;
import com.worldline.wcs.web.messagenotice.messagemanage.dto.MessageSelectOption;
import com.worldline.wcs.web.messagenotice.messagemanage.dto.MessageSendDeleteRequest;
import com.worldline.wcs.web.messagenotice.messagemanage.dto.MessageSendRequest;
import com.worldline.wcs.web.messagenotice.messagemanage.dto.UnreadCountResponse;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

/**
 * 消息管理业务：收件/发件列表、发送、详情标已读、回复、删除与未读计数。
 * 当前用户通过 CurrentRequestContextService 获取；数据访问优先 JPA。
 */
@Service
public class MessageManageService {

    private static final String SHIELD_MEG_POS = "SHIELD_MEG_POS";
    private static final String CONSUMER_POSITION = "position";
    private static final SimpleDateFormat TIME_FMT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    private final CurrentRequestContextService currentRequestContextService;
    private final MessageRepository messageRepository;
    private final MessageReceiverRepository messageReceiverRepository;
    private final MessageReplyRepository messageReplyRepository;
    private final PositionRepository positionRepository;
    private final UserPositionRepository userPositionRepository;
    private final UserRepository userRepository;
    private final SystemParamLookupService systemParamLookupService;

    public MessageManageService(
            CurrentRequestContextService currentRequestContextService,
            MessageRepository messageRepository,
            MessageReceiverRepository messageReceiverRepository,
            MessageReplyRepository messageReplyRepository,
            PositionRepository positionRepository,
            UserPositionRepository userPositionRepository,
            UserRepository userRepository,
            SystemParamLookupService systemParamLookupService) {
        this.currentRequestContextService = currentRequestContextService;
        this.messageRepository = messageRepository;
        this.messageReceiverRepository = messageReceiverRepository;
        this.messageReplyRepository = messageReplyRepository;
        this.positionRepository = positionRepository;
        this.userPositionRepository = userPositionRepository;
        this.userRepository = userRepository;
        this.systemParamLookupService = systemParamLookupService;
    }

    /** 顶栏未读数：当前用户收件且未读（is_sender is null, mread='N'）。 */
    @Transactional(readOnly = true)
    public UnreadCountResponse unreadCount() {
        String userId = currentRequestContextService.currentUserId();
        long count = messageReceiverRepository.countByReceiverAndIsSenderIsNullAndMsgRead(userId, "N");
        return new UnreadCountResponse((int) count);
    }

    /** 收件列表分页。 */
    @Transactional(readOnly = true)
    public MessageQueryResponse queryReceive(int page, int size) {
        return queryBySenderFlag(currentRequestContextService.currentUserId(), false, page, size);
    }

    /** 发件列表分页（is_sender='Y'）。 */
    @Transactional(readOnly = true)
    public MessageQueryResponse querySend(int page, int size) {
        return queryBySenderFlag(currentRequestContextService.currentUserId(), true, page, size);
    }

    /** 发消息候选岗位/用户，规则对齐旧 getManagedPositions。 */
    @Transactional(readOnly = true)
    public MessagePreAddResponse preAdd() {
        String userId = currentRequestContextService.currentUserId();
        Set<String> positionIds = resolveManagedPositionIds(userId);
        List<MessageSelectOption> positions = positionIds.stream()
                .map(id -> positionRepository.findById(id).orElse(null))
                .filter(Objects::nonNull)
                .sorted((a, b) -> String.valueOf(a.getPositionName()).compareTo(String.valueOf(b.getPositionName())))
                .map(p -> new MessageSelectOption(p.getPositionId(), displayPositionName(p)))
                .toList();
        Map<String, String> users = new LinkedHashMap<>();
        for (String positionId : positionIds) {
            for (UserPosition up : userPositionRepository.findByPositionIdOrderByUserId(positionId)) {
                users.putIfAbsent(up.getUserId(), up.getUserId());
            }
        }
        List<MessageSelectOption> userOptions = users.keySet().stream()
                .map(uid -> new MessageSelectOption(uid, resolveUserDisplayName(uid)))
                .toList();
        return new MessagePreAddResponse(positions, userOptions);
    }

    /** 发送消息：写 SM_MESSAGE + 收件人记录 + 发件人 is_sender='Y' 记录。 */
    @Transactional
    public void send(MessageSendRequest request) {
        String senderId = currentRequestContextService.currentUserId();
        if (request == null) {
            throw new WcsException("MESSAGE_INVALID_REQUEST", "请求体不能为空");
        }
        String title = requireText(request.title(), "消息标题不能为空");
        String body = requireText(request.body(), "消息内容不能为空");
        if (body.length() > 150) {
            throw new WcsException("MESSAGE_INVALID_REQUEST", "消息内容过长");
        }
        String consumerType = trimToNull(request.consumerType());
        if (consumerType == null) {
            consumerType = CONSUMER_POSITION;
        }
        Set<String> receiverIds = new LinkedHashSet<>();
        if (CONSUMER_POSITION.equalsIgnoreCase(consumerType)) {
            List<String> positionIds = normalizeIds(request.positions());
            if (positionIds.isEmpty()) {
                throw new WcsException("MESSAGE_INVALID_REQUEST", "请选择接收岗位");
            }
            Set<String> managed = resolveManagedPositionIds(senderId);
            for (String positionId : positionIds) {
                if (!managed.contains(positionId)) {
                    throw new WcsException("MESSAGE_ACCESS_DENIED", "无权向该岗位发送消息");
                }
                for (UserPosition up : userPositionRepository.findByPositionIdOrderByUserId(positionId)) {
                    receiverIds.add(up.getUserId());
                }
            }
        } else {
            receiverIds.addAll(normalizeIds(request.users()));
            if (receiverIds.isEmpty()) {
                throw new WcsException("MESSAGE_INVALID_REQUEST", "请选择接收人");
            }
        }

        Integer messageId = nextIntId();
        Message message = new Message();
        message.setMessageId(messageId);
        message.setMessageTitle(title);
        message.setMessageBody(body);
        message.setSender(senderId);
        message.setCreateTime(new Date());
        message.setIsPush(StringUtils.hasText(request.isPushMessage()) ? request.isPushMessage().trim() : "N");
        messageRepository.save(message);

        for (String receiverId : receiverIds) {
            MessageReceiver receiver = new MessageReceiver();
            receiver.setMrId(nextIntId());
            receiver.setReceiver(receiverId);
            receiver.setMsg(messageId);
            receiver.setMsgRead("N");
            receiver.setIsSender(null);
            messageReceiverRepository.save(receiver);
        }
        MessageReceiver self = new MessageReceiver();
        self.setMrId(nextIntId());
        self.setReceiver(senderId);
        self.setMsg(messageId);
        self.setIsSender("Y");
        self.setMsgRead(null);
        messageReceiverRepository.save(self);
    }

    /**
     * 查看详情：校验当前用户是收件人或发件人；带 receiId 时标已读；发件人打开时回复标已读。
     */
    @Transactional
    public MessageDetailDto detail(Integer messageId, Integer receiId) {
        String userId = currentRequestContextService.currentUserId();
        if (messageId == null) {
            throw new WcsException("MESSAGE_INVALID_REQUEST", "messageId 不能为空");
        }
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new WcsException("MESSAGE_NOT_FOUND", "消息不存在"));
        assertCanAccessMessage(userId, messageId);

        String msgRead = null;
        if (receiId != null) {
            MessageReceiver receive = messageReceiverRepository.findById(receiId)
                    .orElseThrow(() -> new WcsException("MESSAGE_NOT_FOUND", "收件记录不存在"));
            if (!userId.equals(receive.getReceiver())) {
                throw new WcsException("MESSAGE_ACCESS_DENIED", "禁止越权访问[消息]");
            }
            if ("N".equals(receive.getMsgRead())) {
                receive.setMsgRead("Y");
                messageReceiverRepository.save(receive);
            }
            msgRead = receive.getMsgRead();
        }

        // 发件人查看详情时，将该消息下回复标为已读
        if (userId.equals(message.getSender())) {
            messageReplyRepository.markReadByMessageId(messageId);
        }

        List<String> receiverIds = messageReceiverRepository.findByMsgAndIsSenderIsNullOrderByMrIdAsc(messageId)
                .stream()
                .map(MessageReceiver::getReceiver)
                .toList();

        List<MessageReplyItem> replies = messageReplyRepository.findByMessageOrderByReplyTimeAsc(messageId).stream()
                .map(r -> new MessageReplyItem(
                        r.getMrId(),
                        r.getReplier(),
                        r.getReplyBody(),
                        formatDate(r.getReplyTime())))
                .toList();

        return new MessageDetailDto(
                message.getMessageId(),
                receiId,
                message.getSender(),
                message.getMessageTitle(),
                message.getMessageBody(),
                formatDate(message.getCreateTime()),
                msgRead,
                receiverIds,
                replies);
    }

    /** 回复消息。 */
    @Transactional
    public MessageDetailDto reply(MessageReplyRequest request) {
        String userId = currentRequestContextService.currentUserId();
        if (request == null || request.messageId() == null) {
            throw new WcsException("MESSAGE_INVALID_REQUEST", "messageId 不能为空");
        }
        String replyBody = requireText(request.replyBody(), "回复内容不能为空");
        assertCanAccessMessage(userId, request.messageId());

        MessageReply reply = new MessageReply();
        reply.setMrId(nextIntId());
        reply.setMessage(request.messageId());
        reply.setReplier(userId);
        reply.setReplyBody(replyBody);
        reply.setReplyTime(new Timestamp(System.currentTimeMillis()));
        reply.setMsgRead("N");
        messageReplyRepository.save(reply);

        return detail(request.messageId(), request.receiId());
    }

    /**
     * 删除回复，对齐旧 RemoveReply：当前用户须为回复人或消息发件人。
     */
    @Transactional
    public MessageDetailDto deleteReply(MessageReplyDeleteRequest request) {
        String userId = currentRequestContextService.currentUserId();
        if (request == null || request.replyId() == null || request.messageId() == null) {
            throw new WcsException("MESSAGE_INVALID_REQUEST", "replyId/messageId 不能为空");
        }
        Message message = messageRepository.findById(request.messageId())
                .orElseThrow(() -> new WcsException("MESSAGE_NOT_FOUND", "消息不存在"));
        MessageReply reply = messageReplyRepository.findById(request.replyId())
                .orElseThrow(() -> new WcsException("MESSAGE_NOT_FOUND", "回复不存在"));
        if (!Objects.equals(reply.getMessage(), request.messageId())) {
            throw new WcsException("MESSAGE_INVALID_REQUEST", "回复与消息不匹配");
        }
        if (!userId.equals(reply.getReplier()) && !userId.equals(message.getSender())) {
            throw new WcsException("MESSAGE_ACCESS_DENIED", "禁止越权访问[消息]");
        }
        messageReplyRepository.delete(reply);
        return detail(request.messageId(), request.receiId());
    }

    /** 删除收件记录（单条或批量）。 */
    @Transactional
    public void deleteReceive(MessageDeleteRequest request) {
        String userId = currentRequestContextService.currentUserId();
        List<Integer> mrIds = new ArrayList<>();
        if (request != null && !CollectionUtils.isEmpty(request.mrIds())) {
            mrIds.addAll(request.mrIds().stream().filter(Objects::nonNull).distinct().toList());
        } else if (request != null && request.receiveId() != null) {
            mrIds.add(request.receiveId());
        }
        if (mrIds.isEmpty()) {
            throw new WcsException("MESSAGE_INVALID_REQUEST", "请选择要删除的消息");
        }
        for (Integer mrId : mrIds) {
            MessageReceiver receive = messageReceiverRepository.findById(mrId)
                    .orElseThrow(() -> new WcsException("MESSAGE_NOT_FOUND", "收件记录不存在"));
            if (!userId.equals(receive.getReceiver())) {
                throw new WcsException("MESSAGE_ACCESS_DENIED", "禁止越权访问[消息]");
            }
            Integer messageId = receive.getMsg();
            messageReceiverRepository.delete(receive);
            cleanupOrphanMessage(messageId);
        }
    }

    /** 删除发件侧 is_sender='Y' 记录；无其他收件人时级联删消息与回复。 */
    @Transactional
    public void deleteSend(MessageSendDeleteRequest request) {
        String userId = currentRequestContextService.currentUserId();
        if (request == null || request.messageId() == null) {
            throw new WcsException("MESSAGE_INVALID_REQUEST", "messageId 不能为空");
        }
        Message message = messageRepository.findById(request.messageId())
                .orElseThrow(() -> new WcsException("MESSAGE_NOT_FOUND", "消息不存在"));
        if (!userId.equals(message.getSender())) {
            throw new WcsException("MESSAGE_ACCESS_DENIED", "禁止越权访问[消息]");
        }
        MessageReceiver senderRow = messageReceiverRepository
                .findFirstByMsgAndReceiverAndIsSender(request.messageId(), userId, "Y")
                .orElseThrow(() -> new WcsException("MESSAGE_NOT_FOUND", "发件记录不存在"));
        messageReceiverRepository.delete(senderRow);
        cleanupOrphanMessage(request.messageId());
    }

    private MessageQueryResponse queryBySenderFlag(String userId, boolean sendSide, int page, int size) {
        int normalizedPage = page < 1 ? 1 : page;
        int normalizedSize = size < 1 ? 10 : size;
        PageRequest pageable = PageRequest.of(normalizedPage - 1, normalizedSize);
        Page<MessageReceiver> result = sendSide
                ? messageReceiverRepository.findByReceiverAndIsSenderOrderByMsgDescMrIdDesc(
                        userId, "Y", pageable)
                : messageReceiverRepository.findByReceiverAndIsSenderIsNullOrderByMsgDescMrIdDesc(
                        userId, pageable);

        List<MessageListItem> items = result.getContent().stream()
                .map(this::toListItem)
                .toList();
        return new MessageQueryResponse(items, result.getTotalElements(), normalizedPage, normalizedSize);
    }

    private MessageListItem toListItem(MessageReceiver receiver) {
        Message message = messageRepository.findById(receiver.getMsg()).orElse(null);
        return new MessageListItem(
                receiver.getMrId(),
                receiver.getMsg(),
                receiver.getMsgRead(),
                message == null ? null : message.getSender(),
                message == null ? null : message.getMessageTitle(),
                message == null ? null : message.getMessageBody(),
                message == null ? null : formatDate(message.getCreateTime()));
    }

    private void assertCanAccessMessage(String userId, Integer messageId) {
        if (!messageReceiverRepository.existsByMsgAndReceiver(messageId, userId)) {
            throw new WcsException("MESSAGE_ACCESS_DENIED", "禁止越权访问[消息]");
        }
    }

    private void cleanupOrphanMessage(Integer messageId) {
        if (messageReceiverRepository.countByMsg(messageId) == 0) {
            messageReplyRepository.deleteByMessage(messageId);
            messageRepository.deleteById(messageId);
        }
    }

    /** 解析当前用户可发送的岗位集合（同级+下级；屏蔽父岗下的外包岗仅下级）。 */
    private Set<String> resolveManagedPositionIds(String userId) {
        List<UserPosition> myPositions = userPositionRepository.findByUserIdOrderByPositionId(userId);
        Set<String> result = new LinkedHashSet<>();
        String shieldRaw = systemParamLookupService.getParamValueWithDefault(SHIELD_MEG_POS, "");
        Set<String> shieldParents = new HashSet<>();
        if (StringUtils.hasText(shieldRaw)) {
            for (String part : shieldRaw.split(",")) {
                String trimmed = trimToNull(part);
                if (trimmed != null) {
                    shieldParents.add(trimmed);
                }
            }
        }
        for (UserPosition up : myPositions) {
            Position position = positionRepository.findById(up.getPositionId()).orElse(null);
            if (position == null) {
                continue;
            }
            String parentId = position.getParentPositionId();
            boolean blocked = parentId != null && shieldParents.contains(parentId);
            List<Position> iterPositions;
            if (blocked && "Y".equals(position.getIsOutsource())) {
                iterPositions = positionRepository.findByParentPositionId(position.getPositionId());
            } else if (parentId != null) {
                iterPositions = positionRepository.findByParentPositionId(parentId);
            } else {
                iterPositions = List.of();
            }
            for (Position sibling : iterPositions) {
                result.add(sibling.getPositionId());
                addChildPositions(result, sibling.getPositionId());
            }
        }
        return result;
    }

    private void addChildPositions(Set<String> set, String positionId) {
        List<Position> children = positionRepository.findByParentPositionId(positionId);
        for (Position child : children) {
            if (child.getPositionId().equals(child.getParentPositionId())) {
                continue;
            }
            if (set.add(child.getPositionId())) {
                addChildPositions(set, child.getPositionId());
            }
        }
    }

    private Integer nextIntId() {
        Integer id = messageReceiverRepository.nextSequenceId();
        if (id == null) {
            throw new WcsException("MESSAGE_ID_ERROR", "生成消息主键失败");
        }
        return id;
    }

    private String resolveUserDisplayName(String userId) {
        return userRepository.findById(userId)
                .map(User::getUserNameCn)
                .filter(StringUtils::hasText)
                .orElse(userId);
    }

    private String displayPositionName(Position position) {
        return StringUtils.hasText(position.getPositionName())
                ? position.getPositionName()
                : position.getPositionId();
    }

    private List<String> normalizeIds(List<String> values) {
        if (values == null) {
            return List.of();
        }
        return values.stream().map(this::trimToNull).filter(Objects::nonNull).distinct().toList();
    }

    private String requireText(String value, String message) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            throw new WcsException("MESSAGE_INVALID_REQUEST", message);
        }
        return normalized;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String formatDate(Date date) {
        if (date == null) {
            return null;
        }
        synchronized (TIME_FMT) {
            return TIME_FMT.format(date);
        }
    }
}
