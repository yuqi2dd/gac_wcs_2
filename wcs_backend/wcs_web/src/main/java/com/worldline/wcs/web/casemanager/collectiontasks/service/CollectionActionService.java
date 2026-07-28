package com.worldline.wcs.web.casemanager.collectiontasks.service;

import com.worldline.wcs.base.enums.DefaultContactPerson;
import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.collectioncode.CollectionCode;
import com.worldline.wcs.base.jpa.collectioncode.CollectionCodeRepository;
import com.worldline.wcs.base.jpa.collectioncode.CustCollection;
import com.worldline.wcs.base.jpa.collectioncode.CustCollectionRepository;
import com.worldline.wcs.base.jpa.collectioncode.LoseCollectionRecord;
import com.worldline.wcs.base.jpa.collectioncode.LoseCollectionRecordRepository;
import com.worldline.wcs.base.jpa.collectioncode.PtpCollection;
import com.worldline.wcs.base.jpa.collectioncode.PtpCollectionRepository;
import com.worldline.wcs.base.jpa.system.Position;
import com.worldline.wcs.base.jpa.system.PositionRepository;
import com.worldline.wcs.base.jpa.system.SystemParam;
import com.worldline.wcs.base.jpa.system.SystemParamRepository;
import com.worldline.wcs.base.jpa.task.RuTask;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategory;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategoryRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.service.time.BusinessDateConstants;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionActionOptionDto;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionActionOptionsResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionActionRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionActionResponse;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 任务处理催收行动：选项装载与保存落库。
 */
@Service
public class CollectionActionService {

    private static final DateTimeFormatter DATE_TIME_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final String PTP_PENDING = "P";
    private static final String PTP_CANCEL = "C";
    private static final String STATUS_HANDLED = "0410";
    private static final String INFO_REVI_CATEGORY = "INFO_REVI";
    private static final String INFO_STOCK_CATEGORY = "INF_STOCK";
    private static final String P_SKIP_TASKCATEGORY = "P_SKIP_TASKCATEGORY";

    private static final Set<String> LOST_CONTACT_CODES = Set.of(
            "NR", "PRCFV-P-N", "PROCA-P-N", "PRORA-P-N", "VF");
    private static final Set<String> CONTACT_CODES = Set.of(
            "RR", "FVBW-Y", "FVCW-Y", "FVGW-Y", "FVBH-Y", "FVCH-Y", "FVGH-Y",
            "PRCFV-P-Y", "PROCA-P-Y", "PRORA-P-Y", "RRI", "RRP", "RRS", "RRC",
            "RRN", "RRF", "RRO", "FVBR-Y", "FVBD-Y", "FVO-Y", "FVCR-Y", "FVCO-Y", "FVGO-Y");
    private static final Set<String> CONTACT_CODES_NO_MSG = Set.of("WLC");
    private static final Set<String> REVIEW_CODES = Set.of(
            "RR", "RRP", "RRC", "RRO", "RRS", "RRI", "RRN", "RRF");
    private static final Set<String> ST_CODES = Set.of("ST1", "ST2", "ST3");
    private static final Set<String> CLOSE_CODES = Set.of("VS-N", "VS-A");

    private static final Map<String, Predicate<CollectionCode>> CASE_TYPE_FILTERS = Map.of(
            "PHONE_COLL", code -> "Y".equals(code.getBlPhoneColl()),
            "FIELD_COLL", code -> "Y".equals(code.getBlFieldColl()),
            "OUTSR_COLL", code -> "Y".equals(code.getBlOutsrColl()),
            "LITIG_COLL", code -> "Y".equals(code.getBlLitigColl()),
            "PRE-WRTOFF", code -> "Y".equals(code.getBlPreWrtoff()),
            "OTHER-BOWL", code -> "Y".equals(code.getBlOtherBowl()),
            "REPOSS_COL", code -> "Y".equals(code.getBlRepossCol()),
            "INF_REPAIR", code -> "Y".equals(code.getBlInfRepair()));

    private final CollectionCodeRepository collectionCodeRepository;
    private final CustCollectionRepository custCollectionRepository;
    private final PtpCollectionRepository ptpCollectionRepository;
    private final LoseCollectionRecordRepository loseCollectionRecordRepository;
    private final CaseSumNewRepository caseSumNewRepository;
    private final PositionRepository positionRepository;
    private final RuTaskRepository ruTaskRepository;
    private final TaskCategoryRepository taskCategoryRepository;
    private final SystemParamRepository systemParamRepository;
    private final SystemBusinessDateService businessDateService;
    private final EnumLoader enumLoader;
    private final CurrentRequestContextService currentRequestContextService;

    public CollectionActionService(
            CollectionCodeRepository collectionCodeRepository,
            CustCollectionRepository custCollectionRepository,
            PtpCollectionRepository ptpCollectionRepository,
            LoseCollectionRecordRepository loseCollectionRecordRepository,
            CaseSumNewRepository caseSumNewRepository,
            PositionRepository positionRepository,
            RuTaskRepository ruTaskRepository,
            TaskCategoryRepository taskCategoryRepository,
            SystemParamRepository systemParamRepository,
            SystemBusinessDateService businessDateService,
            EnumLoader enumLoader,
            CurrentRequestContextService currentRequestContextService) {
        this.collectionCodeRepository = collectionCodeRepository;
        this.custCollectionRepository = custCollectionRepository;
        this.ptpCollectionRepository = ptpCollectionRepository;
        this.loseCollectionRecordRepository = loseCollectionRecordRepository;
        this.caseSumNewRepository = caseSumNewRepository;
        this.positionRepository = positionRepository;
        this.ruTaskRepository = ruTaskRepository;
        this.taskCategoryRepository = taskCategoryRepository;
        this.systemParamRepository = systemParamRepository;
        this.businessDateService = businessDateService;
        this.enumLoader = enumLoader;
        this.currentRequestContextService = currentRequestContextService;
    }

    /**
     * 装载催收行动下拉：按案型过滤行动代码，并返回联系人/联系方式与业务时间。
     */
    @Transactional(readOnly = true)
    public CollectionActionOptionsResponse actionOptions(String taskId) {
        TaskContext task = loadTaskContext(requireText(taskId, "taskId 不能为空"));
        LocalDateTime businessDateTime = businessDateService.businessDateTime(BusinessDateConstants.CASE_TYPE_ONE);
        String businessDateTimeText = DATE_TIME_FMT.format(businessDateTime);

        List<CollectionActionOptionDto> collectionCodes = loadEffectiveCodes(task.caseTypeId()).stream()
                .sorted(Comparator.comparing(
                        code -> blankToEmpty(code.getCollectionCodeComment()),
                        String.CASE_INSENSITIVE_ORDER))
                .map(code -> new CollectionActionOptionDto(
                        code.getCollectionCodeId(),
                        formatCodeLabel(code),
                        blankToEmpty(code.getIsPtpAmount()),
                        code.getAppointmentDay() == null ? 0 : code.getAppointmentDay()))
                .toList();

        List<CollectionActionOptionDto> linkMan = DefaultContactPerson.toOptions().stream()
                .map(item -> new CollectionActionOptionDto(item.value(), item.label(), null, null))
                .toList();

        List<CollectionActionOptionDto> linkMethod = enumLoader.loadByName("DefaultContactType").getData().stream()
                .map(item -> new CollectionActionOptionDto(item.id(), item.value(), null, null))
                .toList();

        return new CollectionActionOptionsResponse(
                collectionCodes, linkMan, linkMethod, businessDateTimeText);
    }

    /**
     * 保存催收行动：写催收记录、更新任务为已处理、回写案件汇总，并按行动码处理失联/关闭分支。
     */
    @Transactional
    public CollectionActionResponse save(String taskId, CollectionActionRequest request) {
        CollectionActionRequest payload = request == null ? new CollectionActionRequest() : request;
        TaskContext task = loadTaskContext(requireText(taskId, "taskId 不能为空"));
        String userId = currentRequestContextService.currentUserId();
        String positionId = currentRequestContextService.currentPositionId();

        String collectionCodeId = requireText(payload.getCollectionCodeId(), "行动代码不能为空");
        CollectionCode collectionCode = collectionCodeRepository.findById(collectionCodeId)
                .orElseThrow(() -> new WcsException("COLLECTION_CODE_NOT_FOUND", "行动代码不存在"));

        String ptpFlag = StringUtils.hasText(payload.getPtpFlag())
                ? payload.getPtpFlag().trim().toUpperCase(Locale.ROOT)
                : blankToEmpty(collectionCode.getIsPtpAmount()).toUpperCase(Locale.ROOT);
        boolean isPtp = "Y".equals(ptpFlag);

        CustCollection custCollection = new CustCollection();
        custCollection.setCollectionId(nextCollectionId());
        custCollection.setCaseId(task.caseId());
        custCollection.setCollectionCodeId(collectionCode.getCollectionCodeId());
        custCollection.setCollectionCodeName(collectionCode.getCollectionCodeName());
        custCollection.setCollectionCodeComment(blankToEmpty(collectionCode.getCollectionCodeComment()));
        custCollection.setPtpFlag(isPtp ? "Y" : "N");
        custCollection.setCollectionComment(blankToEmpty(payload.getMemo()));
        custCollection.setCollectionUser(userId);
        custCollection.setContactPerson(blankToEmpty(payload.getLinkMan()));
        custCollection.setContactType(blankToEmpty(payload.getLinkMethod()));
        custCollection.setContractNo(blankToEmpty(task.contractNo()));
        custCollection.setNotifyTime(parseOptionalDateTime(payload.getNotifyDate(), "NOTIFY_DATE_ERROR", "约会时间格式错误"));
        custCollection.setPositionId(positionId);
        custCollection.setTaskId(task.taskId());
        custCollection.setCreateDatetime(Timestamp.valueOf(businessDateService.currentDateTime()));
        if (StringUtils.hasText(task.contractId())) {
            custCollection.setContractId(Long.valueOf(task.contractId().trim()));
        }

        if (isPtp) {
            String amountText = requireText(trimToNull(payload.getPtpAmount()), "承诺金额不能为空");
            if (!amountText.matches("^\\d+(\\.\\d{1,2})?$")) {
                throw new WcsException("PTP_AMOUNT_ERROR", "承诺金额格式错误");
            }
            Date ptpDate = parseRequiredDateTime(payload.getPtpDate(), "PTP_DATE_ERROR", "承诺日期格式错误");
            try {
                custCollection.setCommitAmount(new BigDecimal(amountText));
            } catch (NumberFormatException ex) {
                throw new WcsException("PTP_AMOUNT_ERROR", "承诺金额格式错误");
            }
            custCollection.setCommitDate(ptpDate);
            custCollection.setIsfinished("N");
            custCollection.setCollectionResult(PTP_PENDING);
        } else {
            custCollection.setIsfinished("Y");
            custCollection.setCloseDatetime(Timestamp.valueOf(
                    businessDateService.businessDateTime(BusinessDateConstants.CASE_TYPE_ONE)));
        }

        saveCustom(custCollection);
        boolean closeReview = applyAfterSave(custCollection, task, positionId, userId);
        return new CollectionActionResponse(custCollection.getCollectionId(), closeReview);
    }

    /**
     * 先落催收记录；PTP 时取消同案其它 pending，并写入 PTP 明细。
     */
    private void saveCustom(CustCollection custCollection) {
        custCollectionRepository.save(custCollection);
        if (!"Y".equals(custCollection.getPtpFlag())) {
            return;
        }

        Specification<CustCollection> pendingSpec = (root, query, cb) -> cb.and(
                cb.equal(root.get("caseId"), custCollection.getCaseId()),
                cb.equal(root.get("ptpFlag"), "Y"),
                cb.equal(root.get("collectionResult"), PTP_PENDING),
                cb.notEqual(root.get("collectionId"), custCollection.getCollectionId()));
        List<CustCollection> pendingList = custCollectionRepository.findAll(pendingSpec);
        for (CustCollection pending : pendingList) {
            pending.setCollectionResult(PTP_CANCEL);
            custCollectionRepository.save(pending);
        }

        PtpCollection ptpCollection = new PtpCollection();
        ptpCollection.setCollectionId(custCollection.getCollectionId());
        ptpCollection.setCollectionCodeName(custCollection.getCollectionCodeName());
        ptpCollection.setCommitAmount(custCollection.getCommitAmount());
        ptpCollection.setCommitDate(custCollection.getCommitDate());
        ptpCollection.setCollectionResult(PTP_PENDING);
        ptpCollectionRepository.save(ptpCollection);
    }

    /**
     * 保存后副作用：失联标识、任务已处理、特殊行动码关闭/转队列、案件汇总回写。
     *
     * @return 是否应回到任务列表
     */
    private boolean applyAfterSave(
            CustCollection custCollection,
            TaskContext task,
            String positionId,
            String currentUserId) {
        CaseSumNew caseSum = caseSumNewRepository.findById(task.caseId())
                .orElseThrow(() -> new WcsException("CASE_NOT_FOUND", "案件不存在"));
        Position position = positionRepository.findById(positionId).orElse(null);
        boolean outsourcePosition = position != null && "Y".equals(position.getIsOutsource());
        String codeName = blankToEmpty(custCollection.getCollectionCodeName());
        boolean closeReview = false;

        if (!outsourcePosition && LOST_CONTACT_CODES.contains(codeName)) {
            saveLoseRecord(caseSum, custCollection, "Y");
        }
        if (!outsourcePosition && CONTACT_CODES_NO_MSG.contains(codeName)) {
            saveLoseRecord(caseSum, custCollection, "N");
        }
        if (!outsourcePosition && CONTACT_CODES.contains(codeName)) {
            saveLoseRecord(caseSum, custCollection, "N");
            // 信息修复站内消息依赖未迁 OutInfRepairHandler，暂缓
        }

        markTaskHandled(task.taskId(), custCollection.getNotifyTime(), currentUserId);

        // 旧逻辑：smeFlag=N 表示非 SME，才走复联/关闭码分支
        boolean nonSme = "N".equals(blankToEmpty(caseSum.getSmeFlag()));
        if (REVIEW_CODES.contains(codeName) && nonSme) {
            // 外包信息修复公司转 INFO_REVI 依赖未迁 TaskHelper.outSourceCaseReasign，暂缓
            if (INFO_STOCK_CATEGORY.equals(task.taskCategoryId())) {
                closeTask(task.taskId(), currentUserId);
                closeReview = true;
            }
        }

        if (CLOSE_CODES.contains(codeName) && nonSme && INFO_REVI_CATEGORY.equals(task.taskCategoryId())) {
            closeTask(task.taskId(), currentUserId);
            closeReview = true;
            saveLoseRecord(caseSum, custCollection, "N");
            // 站内消息暂缓
        }

        if (ST_CODES.contains(codeName) && isSkipTaskCategory(task.taskCategoryId())) {
            transferToInfoStock(task.taskId(), currentUserId);
            closeReview = true;
        }

        caseSum.setLastCollectionCode(codeName);
        caseSum.setLastCollectionTime(Timestamp.valueOf(
                businessDateService.businessDateTime(BusinessDateConstants.CASE_TYPE_ONE)));
        if ("Y".equals(custCollection.getPtpFlag())) {
            caseSum.setPtpStatus("Y");
        }
        if (PTP_PENDING.equals(custCollection.getCollectionResult())) {
            caseSum.setPtpResult(PTP_PENDING);
        }
        caseSumNewRepository.save(caseSum);
        return closeReview;
    }

    private void saveLoseRecord(CaseSumNew caseSum, CustCollection custCollection, String lostContactFlag) {
        caseSum.setLostContactFlag(lostContactFlag);
        LoseCollectionRecord record = new LoseCollectionRecord();
        record.setCollectionId(custCollection.getCollectionId());
        record.setCaseId(custCollection.getCaseId());
        record.setCollectionCodeName(custCollection.getCollectionCodeName());
        record.setCollectionCodeComment(custCollection.getCollectionCodeComment());
        record.setCollectionUser(custCollection.getCollectionUser());
        record.setCreateDatetime(custCollection.getCreateDatetime());
        record.setLostContactFlag(lostContactFlag);
        loseCollectionRecordRepository.save(record);
    }

    /**
     * 等价旧 handleTask：JPQL 直接 update，不先查实体。
     * appointDate 为空时 coalesce 保留原值；无 UPDATE_BY 列。
     */
    private void markTaskHandled(String taskId, Date notifyTime, String operator) {
        int updated = ruTaskRepository.markHandled(
                taskId,
                STATUS_HANDLED,
                Timestamp.valueOf(businessDateService.currentDateTime()),
                operator,
                notifyTime);
        if (updated == 0) {
            throw new WcsException("COLLECTION_TASK_NOT_FOUND", "任务不存在或已关闭");
        }
    }

    private void closeTask(String taskId, String operator) {
        int updated = ruTaskRepository.closeOpenTask(
                taskId,
                Timestamp.valueOf(businessDateService.currentDateTime()),
                operator);
        if (updated == 0) {
            throw new WcsException("COLLECTION_TASK_NOT_FOUND", "任务不存在或已关闭");
        }
    }

    /** ST1/2/3 进入信息修复暂挂队列：JPQL 直接 update。 */
    private void transferToInfoStock(String taskId, String operator) {
        int updated = ruTaskRepository.transferCategory(
                taskId,
                INFO_STOCK_CATEGORY,
                Timestamp.valueOf(businessDateService.currentDateTime()),
                operator);
        if (updated == 0) {
            throw new WcsException("COLLECTION_TASK_NOT_FOUND", "任务不存在或已关闭");
        }
    }

    private boolean isSkipTaskCategory(String taskCategoryId) {
        if (!StringUtils.hasText(taskCategoryId)) {
            return false;
        }
        List<SystemParam> params = systemParamRepository.findValidByNameWithFallback(
                P_SKIP_TASKCATEGORY, "ALL", "ALL", PageRequest.of(0, 1));
        if (params.isEmpty()) {
            return false;
        }
        String value = params.get(0).getParamValue();
        return StringUtils.hasText(value) && value.contains(taskCategoryId);
    }

    private List<CollectionCode> loadEffectiveCodes(String caseTypeId) {
        Specification<CollectionCode> effectSpec =
                (root, query, cb) -> cb.equal(root.get("isEffectable"), "Y");
        List<CollectionCode> codes = collectionCodeRepository.findAll(effectSpec);
        Predicate<CollectionCode> filter = CASE_TYPE_FILTERS.get(blankToEmpty(caseTypeId));
        if (filter == null) {
            return List.of();
        }
        return codes.stream().filter(filter).toList();
    }

    private TaskContext loadTaskContext(String taskId) {
        RuTask task = ruTaskRepository.findById(taskId)
                .orElseThrow(() -> new WcsException("COLLECTION_TASK_NOT_FOUND", "任务不存在"));
        TaskCategory category = taskCategoryRepository.findById(blankToEmpty(task.getTaskCategoryId()))
                .orElseThrow(() -> new WcsException("TASK_CATEGORY_NOT_FOUND", "任务队列不存在"));
        CaseSumNew caseSum = caseSumNewRepository.findById(blankToEmpty(task.getCaseId()))
                .orElseThrow(() -> new WcsException("CASE_NOT_FOUND", "案件不存在"));
        Long contractId = caseSum.getContractId();
        return new TaskContext(
                task.getTaskId(),
                task.getTaskCategoryId(),
                category.getCaseTypeId(),
                caseSum.getCaseId(),
                caseSum.getContractNo(),
                contractId == null ? null : String.valueOf(contractId));
    }

    private String nextCollectionId() {
        String id = custCollectionRepository.nextId();
        if (!StringUtils.hasText(id)) {
            throw new WcsException("COLLECTION_ID_ERROR", "生成催收记录主键失败");
        }
        return id.trim();
    }

    private String formatCodeLabel(CollectionCode code) {
        String name = blankToEmpty(code.getCollectionCodeName());
        String comment = blankToEmpty(code.getCollectionCodeComment());
        if (!StringUtils.hasText(comment)) {
            return name;
        }
        return name + " " + comment;
    }

    private Date parseRequiredDateTime(String text, String code, String message) {
        Date parsed = parseOptionalDateTime(text, code, message);
        if (parsed == null) {
            throw new WcsException(code, message);
        }
        return parsed;
    }

    private Date parseOptionalDateTime(String text, String code, String message) {
        String value = trimToNull(text);
        if (value == null) {
            return null;
        }
        try {
            return Timestamp.valueOf(LocalDateTime.parse(value, DATE_TIME_FMT));
        } catch (DateTimeParseException ex) {
            throw new WcsException(code, message);
        }
    }

    private String requireText(String value, String message) {
        String text = trimToNull(value);
        if (text == null) {
            throw new WcsException("COLLECTION_ACTION_INVALID", message);
        }
        return text;
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    private String blankToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private record TaskContext(
            String taskId,
            String taskCategoryId,
            String caseTypeId,
            String caseId,
            String contractNo,
            String contractId) {
    }
}
