package com.worldline.wcs.web.casemanager.stageTransfer.service;

import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.entrustment.CaseEntrustment;
import com.worldline.wcs.base.jpa.entrustment.CaseEntrustmentRepository;
import com.worldline.wcs.base.jpa.proc.NodeDef;
import com.worldline.wcs.base.jpa.proc.NodeDefRepository;
import com.worldline.wcs.base.jpa.proc.WfProcInst;
import com.worldline.wcs.base.jpa.proc.WfProcInstRepository;
import com.worldline.wcs.base.jpa.proc.WfTrace;
import com.worldline.wcs.base.jpa.proc.WfTraceRepository;
import com.worldline.wcs.base.jpa.stageapply.StageApplication;
import com.worldline.wcs.base.jpa.stageapply.StageApplicationRepository;
import com.worldline.wcs.base.jpa.system.Position;
import com.worldline.wcs.base.jpa.system.PositionRepository;
import com.worldline.wcs.base.jpa.system.User;
import com.worldline.wcs.base.jpa.system.UserPosition;
import com.worldline.wcs.base.jpa.system.UserPositionRepository;
import com.worldline.wcs.base.jpa.system.UserRepository;
import com.worldline.wcs.base.jpa.task.RuTask;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.jpa.taskcategory.TaskCaseType;
import com.worldline.wcs.base.jpa.taskcategory.TaskCaseTypeRepository;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategory;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategoryRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.service.time.BusinessDateConstants;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import com.worldline.wcs.base.util.WcsIds;
import com.worldline.wcs.base.util.WcsStrings;
import com.worldline.wcs.base.util.WcsValidation;
import com.worldline.wcs.web.casemanager.stageTransfer.dto.StageTransferOptionDto;
import com.worldline.wcs.web.casemanager.stageTransfer.dto.StageTransferOptionsResponse;
import com.worldline.wcs.web.casemanager.stageTransfer.dto.StageTransferRequest;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.context.CurrentRequestContextSnapshot;
import java.time.ZoneId;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 任务处理详情「转阶段申请」(STAG_TRANS)：装载申请表单并发起 STAGE_TRAN 审批流。
 * 对齐旧 StageTransfer.PreStageTransfer / Check / StageTransfer；不改任务状态。
 * 审批通过后的真正转队列（Approve/Reject）延期，不在本服务实现。
 */
@Service
public class StageTransferService {

    /** 流程定义键，对齐 ProcConstraint.PROC_STAGE */
    private static final String PROC_STAGE = "STAGE_TRAN";
    /** 流程存活状态 */
    private static final String PROC_ALIVE = "0";
    /** 痕迹「通过」结果码 */
    private static final String HANDLE_APPROVED = "0";
    private static final int TITLE_MAX_LEN = 90;
    private static final int COMMENT_MAX_LEN = 500;

    /** 申请侧目标阶段码（核销保留连字符 PRE-WRTOFF） */
    private static final String STAGE_FIELD = "FIELD_COLL";
    private static final String STAGE_OUTSRC = "OUTSR_COLL";
    private static final String STAGE_LITIG = "LITIG_COLL";
    private static final String STAGE_WRITEOFF = "PRE-WRTOFF";
    private static final String STAGE_REPAIR = "INF_REPAIR";
    private static final String STAGE_PHONE = "PHONE_COLL";

    private static final Set<String> ALLOWED_STAGES =
            Set.of(STAGE_FIELD, STAGE_OUTSRC, STAGE_LITIG, STAGE_WRITEOFF, STAGE_REPAIR);

    private static final List<StageTransferOptionDto> STAGE_OPTIONS = List.of(
            new StageTransferOptionDto(STAGE_FIELD, "实地"),
            new StageTransferOptionDto(STAGE_OUTSRC, "外包"),
            new StageTransferOptionDto(STAGE_LITIG, "待诉讼"),
            new StageTransferOptionDto(STAGE_WRITEOFF, "待核销"),
            new StageTransferOptionDto(STAGE_REPAIR, "信息修复"));

    private final CurrentRequestContextService currentRequestContextService;
    private final RuTaskRepository ruTaskRepository;
    private final TaskCategoryRepository taskCategoryRepository;
    private final TaskCaseTypeRepository taskCaseTypeRepository;
    private final CaseSumNewRepository caseSumNewRepository;
    private final PositionRepository positionRepository;
    private final UserPositionRepository userPositionRepository;
    private final UserRepository userRepository;
    private final CaseEntrustmentRepository caseEntrustmentRepository;
    private final StageApplicationRepository stageApplicationRepository;
    private final NodeDefRepository nodeDefRepository;
    private final WfProcInstRepository wfProcInstRepository;
    private final WfTraceRepository wfTraceRepository;
    private final SystemBusinessDateService businessDateService;

    public StageTransferService(
            CurrentRequestContextService currentRequestContextService,
            RuTaskRepository ruTaskRepository,
            TaskCategoryRepository taskCategoryRepository,
            TaskCaseTypeRepository taskCaseTypeRepository,
            CaseSumNewRepository caseSumNewRepository,
            PositionRepository positionRepository,
            UserPositionRepository userPositionRepository,
            UserRepository userRepository,
            CaseEntrustmentRepository caseEntrustmentRepository,
            StageApplicationRepository stageApplicationRepository,
            NodeDefRepository nodeDefRepository,
            WfProcInstRepository wfProcInstRepository,
            WfTraceRepository wfTraceRepository,
            SystemBusinessDateService businessDateService) {
        this.currentRequestContextService = currentRequestContextService;
        this.ruTaskRepository = ruTaskRepository;
        this.taskCategoryRepository = taskCategoryRepository;
        this.taskCaseTypeRepository = taskCaseTypeRepository;
        this.caseSumNewRepository = caseSumNewRepository;
        this.positionRepository = positionRepository;
        this.userPositionRepository = userPositionRepository;
        this.userRepository = userRepository;
        this.caseEntrustmentRepository = caseEntrustmentRepository;
        this.stageApplicationRepository = stageApplicationRepository;
        this.nodeDefRepository = nodeDefRepository;
        this.wfProcInstRepository = wfProcInstRepository;
        this.wfTraceRepository = wfTraceRepository;
        this.businessDateService = businessDateService;
    }

    /**
     * 装载转阶段申请弹窗：当前阶段/处理人、上级岗位审批人、固定目标阶段列表。
     */
    @Transactional(readOnly = true)
    public StageTransferOptionsResponse stageTransferOptions(String taskId) {
        CurrentRequestContextSnapshot ctx = currentRequestContextService.current();
        RuTask task = requireTask(taskId);
        TaskCategory category = requireCategory(task.getTaskCategoryId());
        TaskCaseType caseType = requireCaseType(category.getCaseTypeId());
        CaseSumNew caseSum = requireCaseSum(task.getCaseId());

        String parentPositionId = resolveParentPositionId(ctx.positionId());
        List<StageTransferOptionDto> approvers = loadApprovers(parentPositionId);
        String currStage = WcsStrings.firstNonBlank(caseType.getCaseTypeNameCn(), caseType.getCaseTypeId());
        String categoryName = WcsStrings.firstNonBlank(category.getTaskCategoryNameCn(), category.getTaskCategoryId());
        String currentStageLabel = currStage + "/" + categoryName;

        return new StageTransferOptionsResponse(
                task.getTaskId(),
                task.getCaseId(),
                WcsStrings.blankToNull(caseSum.getContractNo()),
                currentStageLabel,
                currStage,
                resolveTaskAssignee(task),
                WcsStrings.blankToNull(caseSum.getAbsFlag()),
                parentPositionId,
                STAGE_OPTIONS,
                approvers);
    }

    /**
     * 提交转阶段申请：防重、ABS 禁核销、写 WF_PROC_INST / WF_TRACE / BD_STAGE_APPLICATION。
     * 不修改 TH_RU_TASK。
     */
    @Transactional
    public void stageTransfer(String taskId, StageTransferRequest request) {
        CurrentRequestContextSnapshot ctx = currentRequestContextService.current();
        RuTask task = requireTask(taskId);
        TaskCategory category = requireCategory(task.getTaskCategoryId());
        TaskCaseType caseType = requireCaseType(category.getCaseTypeId());
        CaseSumNew caseSum = requireCaseSum(task.getCaseId());

        String expectedTo = WcsValidation.requireText(
                request == null ? null : request.getExpectedTo(),
                "STAGE_TRANSFER_BAD_REQUEST",
                "请选择转入阶段！");
        if (!ALLOWED_STAGES.contains(expectedTo)) {
            throw new WcsException("STAGE_TRANSFER_BAD_REQUEST", "请选择转入阶段！");
        }
        String approver = WcsValidation.requireText(
                request == null ? null : request.getApprover(),
                "STAGE_TRANSFER_BAD_REQUEST",
                "请选择审批人！");
        String comment = request == null ? null : WcsStrings.blankToNull(request.getComment());
        if (comment != null && comment.length() > COMMENT_MAX_LEN) {
            throw new WcsException("STAGE_TRANSFER_BAD_REQUEST", "备注不能超过500个字符");
        }

        // ABS=Y 禁止申请转核销（对齐旧 stagetransfer.jsp 硬编码校验）
        if (STAGE_WRITEOFF.equals(expectedTo) && "Y".equalsIgnoreCase(WcsStrings.blankToNull(caseSum.getAbsFlag()))) {
            throw new WcsException("STAGE_TRANSFER_ABS_FORBIDDEN", "ABS标识为“Y”,该案件不能申请转核销");
        }
        // 同案只能有一条在途申请
        if (stageApplicationRepository.existsByCaseId(task.getCaseId())) {
            throw new WcsException("STAGE_TRANSFER_DUPLICATE", "请勿重复提交申请！");
        }

        String parentPositionId = resolveParentPositionId(ctx.positionId());
        List<StageTransferOptionDto> approvers = loadApprovers(parentPositionId);
        boolean approverAllowed = approvers.stream().anyMatch(item -> approver.equals(item.value()));
        if (!approverAllowed) {
            throw new WcsException("STAGE_TRANSFER_BAD_REQUEST", "请选择审批人！");
        }

        // 对齐旧 ProcessRuntimeService.startProcess：实例落到首节点的下一节点，痕迹记在首节点
        List<NodeDef> nodes = nodeDefRepository.findByProcDefInOrderByProcDefAscNodeSortAsc(List.of(PROC_STAGE));
        if (nodes.size() < 2) {
            throw new WcsException("STAGE_TRANSFER_PROC_DEF_MISSING", "未找到转阶段审批流程节点定义");
        }
        NodeDef firstNode = nodes.get(0);
        NodeDef nextNode = nodes.get(1);

        String currStage = WcsStrings.firstNonBlank(caseType.getCaseTypeNameCn(), caseType.getCaseTypeId());
        String expectStageCn = approveStageLabel(expectedTo);
        String customer = WcsStrings.firstNonBlank(
                caseSum.getBusinessPartnerName(), caseSum.getContractNo(), caseSum.getCaseId());
        String title = truncateTitle("关于[" + customer + "]从[" + currStage + "]转入[" + expectStageCn + "]的申请");

        Date businessTime = Date.from(
                businessDateService
                        .businessDateTime(BusinessDateConstants.CASE_TYPE_ONE)
                        .atZone(ZoneId.systemDefault())
                        .toInstant());

        String procInstId = WcsIds.newUuidHex();
        WfProcInst procInst = new WfProcInst();
        procInst.setProcInstId(procInstId);
        procInst.setProcDefKey(PROC_STAGE);
        procInst.setCurrNodeDefKey(nextNode.getNodeDefKey());
        procInst.setTitle(title);
        procInst.setCaseId(caseSum.getCaseId());
        procInst.setContractNo(WcsStrings.firstNonBlank(caseSum.getContractNo(), ""));
        procInst.setCurrentUser(approver);
        procInst.setCurrentPosition(parentPositionId);
        procInst.setStatus(PROC_ALIVE);
        procInst.setApplyMan(ctx.userId());
        procInst.setCreateDate(businessTime);
        procInst.setLastApproveDate(businessTime);
        wfProcInstRepository.save(procInst);

        WfTrace trace = new WfTrace();
        trace.setTraceId(WcsIds.newUuidHex());
        trace.setProcInstId(procInstId);
        trace.setNodeDefKey(firstNode.getNodeDefKey());
        trace.setNodeDefName(WcsStrings.firstNonBlank(firstNode.getNodeDefNameCn(), firstNode.getNodeDefKey()));
        trace.setHandleUser(ctx.userId());
        trace.setHandleTime(businessTime);
        trace.setHandleResult(HANDLE_APPROVED);
        trace.setCaseId(caseSum.getCaseId());
        trace.setComments(comment);
        wfTraceRepository.save(trace);

        StageApplication stageApply = new StageApplication();
        stageApply.setProcInstId(procInstId);
        stageApply.setCaseId(caseSum.getCaseId());
        stageApply.setContractNo(WcsStrings.blankToNull(caseSum.getContractNo()));
        stageApply.setTaskId(task.getTaskId());
        stageApply.setCurrentStage(currStage);
        stageApply.setTargetStage(expectedTo);
        stageApplicationRepository.save(stageApply);
    }

    private RuTask requireTask(String taskId) {
        String normalized = WcsValidation.requireText(taskId, "STAGE_TRANSFER_BAD_REQUEST", "taskId 不能为空");
        return ruTaskRepository
                .findById(normalized)
                .orElseThrow(() -> new WcsException("TASK_NOT_FOUND", "任务不存在"));
    }

    private TaskCategory requireCategory(String taskCategoryId) {
        return taskCategoryRepository
                .findById(WcsValidation.requireText(taskCategoryId, "STAGE_TRANSFER_BAD_REQUEST", "任务队列不能为空"))
                .orElseThrow(() -> new WcsException("TASK_CATEGORY_NOT_FOUND", "任务队列不存在"));
    }

    private TaskCaseType requireCaseType(String caseTypeId) {
        return taskCaseTypeRepository
                .findById(WcsValidation.requireText(caseTypeId, "STAGE_TRANSFER_BAD_REQUEST", "案型不能为空"))
                .orElseThrow(() -> new WcsException("CASE_TYPE_NOT_FOUND", "案型不存在"));
    }

    private CaseSumNew requireCaseSum(String caseId) {
        return caseSumNewRepository
                .findById(WcsValidation.requireText(caseId, "STAGE_TRANSFER_BAD_REQUEST", "caseId 不能为空"))
                .orElseThrow(() -> new WcsException("CASE_NOT_FOUND", "案件不存在"));
    }

    /** 当前登录岗位的上级岗位；无上级则无法选审批人。 */
    private String resolveParentPositionId(String positionId) {
        Position position = positionRepository
                .findById(positionId)
                .orElseThrow(() -> new WcsException("POSITION_NOT_FOUND", "当前岗位不存在"));
        String parentPositionId = WcsStrings.blankToNull(position.getParentPositionId());
        if (parentPositionId == null) {
            throw new WcsException("STAGE_TRANSFER_NO_PARENT_POSITION", "当前岗位无上级岗位，无法选择审批人");
        }
        return parentPositionId;
    }

    private List<StageTransferOptionDto> loadApprovers(String parentPositionId) {
        Map<String, StageTransferOptionDto> options = new LinkedHashMap<>();
        for (UserPosition userPosition : userPositionRepository.findByPositionIdOrderByUserId(parentPositionId)) {
            String userId = WcsStrings.blankToNull(userPosition.getUserId());
            if (userId == null || options.containsKey(userId)) {
                continue;
            }
            User user = userRepository.findById(userId).orElse(null);
            if (user == null) {
                continue;
            }
            String label = WcsStrings.firstNonBlank(user.getUserNameCn(), user.getUserNameEn(), userId);
            options.put(userId, new StageTransferOptionDto(userId, label));
        }
        return List.copyOf(options.values());
    }

    /**
     * 委托任务展示受托人，否则展示任务处理人（对齐旧 actPreStageTransfer）。
     */
    private String resolveTaskAssignee(RuTask task) {
        if ("Y".equalsIgnoreCase(WcsStrings.blankToNull(task.getIsentrustment()))) {
            List<CaseEntrustment> list =
                    caseEntrustmentRepository.findByRuTaskInAndValidOrderByEntrustmentDateDesc(
                            List.of(task.getTaskId()), "Y");
            if (!list.isEmpty() && StringUtils.hasText(list.get(0).getNewuserId())) {
                return list.get(0).getNewuserId();
            }
        }
        return WcsStrings.blankToNull(task.getUserId());
    }

    /** 对齐旧 approveStage：标题中的目标阶段中文名。 */
    private String approveStageLabel(String stageCode) {
        return switch (stageCode) {
            case STAGE_FIELD -> "实地阶段";
            case STAGE_OUTSRC -> "外包阶段";
            case STAGE_LITIG -> "诉讼阶段";
            case STAGE_PHONE -> "电话阶段";
            case STAGE_WRITEOFF -> "核销阶段";
            case STAGE_REPAIR -> "信息修复阶段";
            default -> "不匹配";
        };
    }

    private String truncateTitle(String title) {
        if (title == null) {
            return "";
        }
        return title.length() <= TITLE_MAX_LEN ? title : title.substring(0, TITLE_MAX_LEN);
    }
}
