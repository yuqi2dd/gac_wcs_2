package com.worldline.wcs.web.casemanager.sensitiveinfoapproval.service;

import com.worldline.wcs.base.jpa.desensitization.DesensitizationApproval;
import com.worldline.wcs.base.jpa.desensitization.DesensitizationApprovalRepository;
import com.worldline.wcs.base.jpa.system.Position;
import com.worldline.wcs.base.jpa.system.PositionRepository;
import com.worldline.wcs.base.jpa.system.User;
import com.worldline.wcs.base.jpa.system.UserPosition;
import com.worldline.wcs.base.jpa.system.UserPositionRepository;
import com.worldline.wcs.base.jpa.system.UserRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.casemanager.sensitiveinfoapproval.dto.SensitiveInfoApprovalDecisionRequest;
import com.worldline.wcs.web.casemanager.sensitiveinfoapproval.dto.SensitiveInfoApprovalDecisionResult;
import com.worldline.wcs.web.casemanager.sensitiveinfoapproval.dto.SensitiveInfoApprovalHistoryFilter;
import com.worldline.wcs.web.casemanager.sensitiveinfoapproval.dto.SensitiveInfoApprovalPendingFilter;
import com.worldline.wcs.web.casemanager.sensitiveinfoapproval.dto.SensitiveInfoApprovalRow;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import jakarta.persistence.criteria.Predicate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 敏感信息审批服务，负责审批列表可见性、历史查询和审批状态推进。
 */
@Service
public class SensitiveInfoApprovalService {

    static final String SPECIAL_APPROVER_POSITION_ID = "GAC1040005";
    static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final DesensitizationApprovalRepository approvalRepository;
    private final PositionRepository positionRepository;
    private final UserPositionRepository userPositionRepository;
    private final UserRepository userRepository;
    private final CurrentRequestContextService currentRequestContextService;

    public SensitiveInfoApprovalService(
            DesensitizationApprovalRepository approvalRepository,
            PositionRepository positionRepository,
            UserPositionRepository userPositionRepository,
            UserRepository userRepository,
            CurrentRequestContextService currentRequestContextService) {
        this.approvalRepository = approvalRepository;
        this.positionRepository = positionRepository;
        this.userPositionRepository = userPositionRepository;
        this.userRepository = userRepository;
        this.currentRequestContextService = currentRequestContextService;
    }

    /**
     * 查询当前用户可处理的待审批申请；普通岗位只能看到岗位树下属用户提交的数据。
     *
     * @param request 分页和筛选条件
     * @return 待审批分页结果
     */
    @Transactional(readOnly = true)
    public PageInfo<SensitiveInfoApprovalRow> queryPending(SearchCommonVO<SensitiveInfoApprovalPendingFilter> request) {
        RequestScope scope = currentScope();
        Set<String> visibleUserIds = visibleApplyUserIds(scope);
        if (!scope.specialApprover() && visibleUserIds.isEmpty()) {
            return emptyPage(request);
        }

        Page<DesensitizationApproval> page = approvalRepository.findAll(
                pendingSpec(request == null ? null : request.getFilters(), scope, visibleUserIds),
                pageRequest(request, Sort.by(Sort.Order.desc("applyTime"), Sort.Order.desc("id"))));
        return toPageInfo(request, page);
    }

    /**
     * 查询审批历史；普通岗位只能看到自己审批过的历史记录。
     *
     * @param request 分页和筛选条件
     * @return 审批历史分页结果
     */
    @Transactional(readOnly = true)
    public PageInfo<SensitiveInfoApprovalRow> queryHistory(SearchCommonVO<SensitiveInfoApprovalHistoryFilter> request) {
        RequestScope scope = currentScope();
        Page<DesensitizationApproval> page = approvalRepository.findAll(
                historySpec(request == null ? null : request.getFilters(), scope),
                pageRequest(request, Sort.by(Sort.Order.desc("approvalTime"), Sort.Order.desc("id"))));
        return toPageInfo(request, page);
    }

    /**
     * 执行通过或拒绝操作；仅待审批且当前用户有权看到的记录会被更新。
     *
     * @param request 审批 ID 集合、动作和审批意见
     * @return 成功、失败数量和失败原因
     */
    @Transactional
    public SensitiveInfoApprovalDecisionResult approve(SensitiveInfoApprovalDecisionRequest request) {
        List<String> approvalIds = normalizeIds(request == null ? null : request.getApprovalIds());
        if (approvalIds.isEmpty()) {
            throw new WcsException("SENSITIVE_INFO_APPROVAL_BAD_REQUEST", "请选择要审批的记录");
        }

        SensitiveInfoApprovalStatus action = SensitiveInfoApprovalStatus.fromCode(
                trimToNull(request == null ? null : request.getApprovalAction()));
        if (action != SensitiveInfoApprovalStatus.APPROVED && action != SensitiveInfoApprovalStatus.REJECTED) {
            throw new WcsException("SENSITIVE_INFO_APPROVAL_BAD_REQUEST", "审批动作无效");
        }

        RequestScope scope = currentScope();
        Set<String> visibleUserIds = visibleApplyUserIds(scope);
        String approverName = resolveUserName(scope.userId());
        String reason = trimToNull(request.getApprovalReason());
        Date now = new Date();
        int successCount = 0;
        List<String> failMessages = new ArrayList<>();

        for (String approvalId : approvalIds) {
            Optional<DesensitizationApproval> approval = approvalRepository.findById(approvalId);
            if (approval.isEmpty()) {
                failMessages.add(approvalId + ": 记录不存在");
                continue;
            }

            DesensitizationApproval entity = approval.get();
            if (!isPending(entity)) {
                failMessages.add(approvalId + ": 记录不是待审批状态");
                continue;
            }
            if (!scope.specialApprover() && !visibleUserIds.contains(entity.getUserId())) {
                failMessages.add(approvalId + ": 当前岗位不可审批该记录");
                continue;
            }

            // 审批动作只推进审批字段，查看有效期由查看流程单独写入，避免提前开放敏感数据。
            entity.setApprovalStatus(action.getCode());
            entity.setApproverId(scope.userId());
            entity.setApproverName(approverName);
            entity.setApprovalReason(reason);
            entity.setApprovalTime(now);
            entity.setUpdateTime(now);
            approvalRepository.save(entity);
            successCount++;
        }

        return new SensitiveInfoApprovalDecisionResult(
                successCount,
                approvalIds.size() - successCount,
                List.copyOf(failMessages));
    }

    Specification<DesensitizationApproval> pendingSpec(
            SensitiveInfoApprovalPendingFilter filters,
            RequestScope scope,
            Set<String> visibleUserIds) {
        String applyUserId = trimToNull(filters == null ? null : filters.getApplyUserId());
        String applyUserName = trimToNull(filters == null ? null : filters.getApplyUserName());
        String contractNo = trimToNull(filters == null ? null : filters.getContractNo());

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("approvalStatus"), SensitiveInfoApprovalStatus.PENDING.getCode()));
            if (!scope.specialApprover()) {
                predicates.add(root.get("userId").in(visibleUserIds));
            }
            if (StringUtils.hasText(applyUserId)) {
                predicates.add(cb.like(root.get("userId"), "%" + applyUserId + "%"));
            }
            if (StringUtils.hasText(applyUserName)) {
                predicates.add(cb.like(root.get("userName"), "%" + applyUserName + "%"));
            }
            if (StringUtils.hasText(contractNo)) {
                predicates.add(cb.like(root.get("contractNo"), "%" + contractNo + "%"));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    Specification<DesensitizationApproval> historySpec(
            SensitiveInfoApprovalHistoryFilter filters,
            RequestScope scope) {
        String applyUserName = trimToNull(filters == null ? null : filters.getApplyUserName());
        String contractNo = trimToNull(filters == null ? null : filters.getContractNo());
        String approvalStatus = trimToNull(filters == null ? null : filters.getApprovalStatus());
        SensitiveInfoApprovalStatus requestedStatus = SensitiveInfoApprovalStatus.fromCode(approvalStatus);

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (requestedStatus == SensitiveInfoApprovalStatus.APPROVED
                    || requestedStatus == SensitiveInfoApprovalStatus.REJECTED) {
                predicates.add(cb.equal(root.get("approvalStatus"), requestedStatus.getCode()));
            } else {
                predicates.add(root.get("approvalStatus").in(
                        SensitiveInfoApprovalStatus.APPROVED.getCode(),
                        SensitiveInfoApprovalStatus.REJECTED.getCode()));
            }
            if (!scope.specialApprover()) {
                predicates.add(cb.equal(root.get("approverId"), scope.userId()));
            }
            if (StringUtils.hasText(applyUserName)) {
                predicates.add(cb.like(root.get("userName"), "%" + applyUserName + "%"));
            }
            if (StringUtils.hasText(contractNo)) {
                predicates.add(cb.like(root.get("contractNo"), "%" + contractNo + "%"));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private RequestScope currentScope() {
        String userId = currentRequestContextService.currentUserId();
        String positionId = currentRequestContextService.currentPositionId();
        return new RequestScope(userId, positionId, SPECIAL_APPROVER_POSITION_ID.equals(positionId));
    }

    private Set<String> visibleApplyUserIds(RequestScope scope) {
        if (scope.specialApprover()) {
            return Set.of();
        }

        Set<String> childPositionIds = new LinkedHashSet<>();
        for (UserPosition assignment : userPositionRepository.findByUserIdOrderByPositionId(scope.userId())) {
            childPositionIds.addAll(childPositionIds(assignment.getPositionId()));
        }

        Set<String> userIds = new LinkedHashSet<>();
        for (String positionId : childPositionIds) {
            for (UserPosition assignment : userPositionRepository.findByPositionIdOrderByUserId(positionId)) {
                if (StringUtils.hasText(assignment.getUserId())) {
                    userIds.add(assignment.getUserId());
                }
            }
        }
        return userIds;
    }

    private Set<String> childPositionIds(String rootPositionId) {
        Set<String> result = new LinkedHashSet<>();
        if (!StringUtils.hasText(rootPositionId)) {
            return result;
        }

        ArrayDeque<String> queue = new ArrayDeque<>();
        queue.add(rootPositionId);
        while (!queue.isEmpty()) {
            String parentPositionId = queue.removeFirst();
            for (Position child : positionRepository.findByParentPositionIdAndPositionIdNot(parentPositionId, parentPositionId)) {
                String childId = trimToNull(child.getPositionId());
                // 岗位树可能存在脏数据或环，去重后再继续向下遍历，避免递归死循环。
                if (childId != null && result.add(childId)) {
                    queue.addLast(childId);
                }
            }
        }
        return result;
    }

    private PageRequest pageRequest(SearchCommonVO<?> request, Sort sort) {
        int pageIndex = Math.max(1, request == null ? 1 : request.getPageIndex());
        int pageSize = Math.max(0, request == null ? 10 : request.getPageSize());
        if (pageSize == 0) {
            pageSize = 1000;
        }
        return PageRequest.of(pageIndex - 1, pageSize, sort);
    }

    private PageInfo<SensitiveInfoApprovalRow> emptyPage(SearchCommonVO<?> request) {
        PageRequest pageable = pageRequest(request, Sort.by(Sort.Order.desc("applyTime"), Sort.Order.desc("id")));
        return toPageInfo(request, new PageImpl<>(List.of(), pageable, 0));
    }

    private PageInfo<SensitiveInfoApprovalRow> toPageInfo(SearchCommonVO<?> request, Page<DesensitizationApproval> page) {
        PageRequest pageable = pageRequest(request, page.getSort());
        return PageInfo.of(
                pageable.getPageNumber() + 1,
                pageable.getPageSize(),
                page.getTotalElements(),
                page.getContent().stream().map(this::toRow).toList());
    }

    private SensitiveInfoApprovalRow toRow(DesensitizationApproval entity) {
        return new SensitiveInfoApprovalRow(
                entity.getId(),
                trimToNull(entity.getUserId()),
                trimToNull(entity.getUserName()),
                trimToNull(entity.getContractNo()),
                trimToNull(entity.getCustomerName()),
                trimToNull(entity.getApprovalStatus()),
                SensitiveInfoApprovalStatus.resolveLabel(entity.getApprovalStatus()),
                trimToNull(entity.getApproverId()),
                trimToNull(entity.getApproverName()),
                formatDateTime(entity.getApplyTime()),
                formatDateTime(entity.getApprovalTime()),
                trimToNull(entity.getApprovalReason()),
                formatDateTime(entity.getValidStartTime()),
                formatDateTime(entity.getValidEndTime()));
    }

    private String resolveUserName(String userId) {
        return userRepository.findFirstByUserId(userId)
                .map(user -> firstNonBlank(user.getUserNameCn(), user.getUserNameEn(), user.getUserId()))
                .orElse(userId);
    }

    private boolean isPending(DesensitizationApproval entity) {
        return SensitiveInfoApprovalStatus.PENDING.getCode().equals(entity.getApprovalStatus());
    }

    private List<String> normalizeIds(List<String> approvalIds) {
        if (approvalIds == null) {
            return List.of();
        }
        return approvalIds.stream()
                .map(this::trimToNull)
                .filter(StringUtils::hasText)
                .distinct()
                .toList();
    }

    private String formatDateTime(Date value) {
        if (value == null) {
            return null;
        }
        return DATE_TIME_FORMAT.format(value.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            String normalized = trimToNull(value);
            if (normalized != null) {
                return normalized;
            }
        }
        return null;
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    record RequestScope(String userId, String positionId, boolean specialApprover) {
    }
}
