package com.worldline.wcs.web.casemanager.collectiontasks.tabs.feewaiveoff;

import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.cases.ContractSum;
import com.worldline.wcs.base.jpa.cases.ContractSumRepository;
import com.worldline.wcs.base.jpa.proc.NodeDef;
import com.worldline.wcs.base.jpa.proc.NodeDefRepository;
import com.worldline.wcs.base.jpa.proc.WfProcInst;
import com.worldline.wcs.base.jpa.proc.WfProcInstRepository;
import com.worldline.wcs.base.jpa.system.Position;
import com.worldline.wcs.base.jpa.system.PositionRepository;
import com.worldline.wcs.base.jpa.system.User;
import com.worldline.wcs.base.jpa.system.UserPosition;
import com.worldline.wcs.base.jpa.system.UserPositionRepository;
import com.worldline.wcs.base.jpa.system.UserRepository;
import com.worldline.wcs.base.jpa.task.RuTask;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategoryRepository;
import com.worldline.wcs.base.jpa.waiveoff.CtWaiveOff;
import com.worldline.wcs.base.jpa.waiveoff.CtWaiveOffRepository;
import com.worldline.wcs.base.jpa.waiveoff.FeeWaiveoff;
import com.worldline.wcs.base.jpa.waiveoff.FeeWaiveoffRepository;
import com.worldline.wcs.base.jpa.waiveoff.WaiveOffCancel;
import com.worldline.wcs.base.jpa.waiveoff.WaiveOffCancelRepository;
import com.worldline.wcs.base.jpa.writeoff.Writeoffs;
import com.worldline.wcs.base.jpa.writeoff.WriteoffsHis;
import com.worldline.wcs.base.jpa.writeoff.WriteoffsHisRepository;
import com.worldline.wcs.base.jpa.writeoff.WriteoffsRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.feewaiveoff.FeeWaiveoffTabDto.ApproverOption;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.feewaiveoff.FeeWaiveoffTabDto.ChargeRow;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.feewaiveoff.FeeWaiveoffTabDto.HistoryGroup;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.feewaiveoff.FeeWaiveoffTabDto.HistoryItem;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.feewaiveoff.FeeWaiveoffTabDto.OverdueRow;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.feewaiveoff.FeeWaiveoffTabDto.RentalInterestRow;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.feewaiveoff.FeeWaiveoffTabDto.WriteoffRow;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.feewaiveoff.FeeWaiveoffTabRequests.ApplyItem;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.feewaiveoff.FeeWaiveoffTabRequests.ApplyRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.feewaiveoff.FeeWaiveoffTabRequests.CancelRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class FeeWaiveoffTabService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final SimpleDateFormat DATE_TIME_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT);
    private static final Set<String> WRITE_OFF_TYPES = Set.of("4", "5", "6", "7", "8");
    private static final String WAIVE_CHECK_USER_TYPE = "Check";

    private final CaseSumNewRepository caseSumNewRepository;
    private final ContractSumRepository contractSumRepository;
    private final FeeWaiveoffRepository feeWaiveoffRepository;
    private final WriteoffsRepository writeoffsRepository;
    private final WriteoffsHisRepository writeoffsHisRepository;
    private final WaiveOffCancelRepository waiveOffCancelRepository;
    private final CtWaiveOffRepository ctWaiveOffRepository;
    private final UserPositionRepository userPositionRepository;
    private final UserRepository userRepository;
    private final PositionRepository positionRepository;
    private final RuTaskRepository ruTaskRepository;
    private final TaskCategoryRepository taskCategoryRepository;
    private final WfProcInstRepository wfProcInstRepository;
    private final NodeDefRepository nodeDefRepository;
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public FeeWaiveoffTabService(
            CaseSumNewRepository caseSumNewRepository,
            ContractSumRepository contractSumRepository,
            FeeWaiveoffRepository feeWaiveoffRepository,
            WriteoffsRepository writeoffsRepository,
            WriteoffsHisRepository writeoffsHisRepository,
            WaiveOffCancelRepository waiveOffCancelRepository,
            CtWaiveOffRepository ctWaiveOffRepository,
            UserPositionRepository userPositionRepository,
            UserRepository userRepository,
            PositionRepository positionRepository,
            RuTaskRepository ruTaskRepository,
            TaskCategoryRepository taskCategoryRepository,
            WfProcInstRepository wfProcInstRepository,
            NodeDefRepository nodeDefRepository,
            NamedParameterJdbcTemplate jdbcTemplate) {
        this.caseSumNewRepository = caseSumNewRepository;
        this.contractSumRepository = contractSumRepository;
        this.feeWaiveoffRepository = feeWaiveoffRepository;
        this.writeoffsRepository = writeoffsRepository;
        this.writeoffsHisRepository = writeoffsHisRepository;
        this.waiveOffCancelRepository = waiveOffCancelRepository;
        this.ctWaiveOffRepository = ctWaiveOffRepository;
        this.userPositionRepository = userPositionRepository;
        this.userRepository = userRepository;
        this.positionRepository = positionRepository;
        this.ruTaskRepository = ruTaskRepository;
        this.taskCategoryRepository = taskCategoryRepository;
        this.wfProcInstRepository = wfProcInstRepository;
        this.nodeDefRepository = nodeDefRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public FeeWaiveoffTabDto detail(String taskId, String caseId, String contractId) {
        String normalizedTaskId = requireText(taskId, "taskId 不能为空");
        String normalizedCaseId = requireText(caseId, "caseId 不能为空");
        String normalizedContractId = requireText(contractId, "contractId 不能为空");
        CaseSumNew caseSum = loadCaseSum(normalizedCaseId);
        ContractSum contractSum = loadContractSum(caseSum.getContractId());
        boolean writeoffCase = "Y".equalsIgnoreCase(blankToNull(caseSum.getWriteOffFlag()));
        List<FeeWaiveoff> feeWaiveoffs = feeWaiveoffRepository.findAll(byCaseId(normalizedCaseId), Sort.by(Sort.Direction.DESC, "createDt", "procInstId", "id"));
        Map<String, WriteoffsHis> writeoffHisByWaiveoffId = writeoffsHisRepository.findAll().stream()
                .filter(item -> Objects.equals(blankToNull(item.getCaseId()), normalizedCaseId))
                .filter(item -> StringUtils.hasText(item.getWaiveoffId()))
                .collect(Collectors.toMap(WriteoffsHis::getWaiveoffId, Function.identity(), (left, right) -> left, LinkedHashMap::new));
        Map<String, WaiveOffCancel> cancelByWaiveoffId = waiveOffCancelRepository.findAll().stream()
                .filter(item -> Objects.equals(blankToNull(item.getCaseId()), normalizedCaseId))
                .filter(item -> StringUtils.hasText(item.getWaiveoffId()))
                .collect(Collectors.toMap(WaiveOffCancel::getWaiveoffId, Function.identity(), (left, right) -> left, LinkedHashMap::new));
        List<ApproverOption> approverOptions = loadApprovers(normalizedTaskId, caseSum);
        List<String> pendingHandles = loadPendingHandleTokens(feeWaiveoffs);
        List<String> sameDaySyncedHandles = loadSameDaySyncedHandleTokens(feeWaiveoffs, caseSum.getContractId());

        return new FeeWaiveoffTabDto(
                normalizedTaskId,
                normalizedCaseId,
                normalizedContractId,
                firstNonBlank(caseSum.getContractNo(), contractSum == null ? null : contractSum.getContractNo()),
                firstNonBlank(caseSum.getBusinessPartnerName(), contractSum == null ? null : contractSum.getBusinessPartnerName()),
                writeoffCase,
                "Y".equalsIgnoreCase(blankToNull(caseSum.getAbsFlag())),
                true,
                approverOptions,
                pendingHandles,
                sameDaySyncedHandles,
                writeoffCase ? List.of() : loadChargeReceivable(caseSum.getContractId(), pendingHandles, sameDaySyncedHandles),
                writeoffCase ? List.of() : loadRentalOverdues(caseSum.getContractId(), pendingHandles),
                writeoffCase ? List.of() : loadRentalInterests(caseSum.getContractId(), pendingHandles),
                writeoffCase ? loadWriteoffRows(normalizedCaseId, pendingHandles) : List.of(),
                buildHistoryGroups(feeWaiveoffs, writeoffHisByWaiveoffId, cancelByWaiveoffId));
    }

    @Transactional
    public void apply(String userId, String positionId, ApplyRequest request) {
        String normalizedUserId = requireText(userId, "X-User-Id 不能为空");
        String normalizedPositionId = requireText(positionId, "X-Position-Id 不能为空");
        String caseId = requireText(request == null ? null : request.caseId(), "caseId 不能为空");
        String taskId = requireText(request == null ? null : request.taskId(), "taskId 不能为空");
        String contractId = requireText(request == null ? null : request.contractId(), "contractId 不能为空");
        String approverUserId = requireText(request == null ? null : request.approverUserId(), "审批人不能为空");
        String approverPositionId = requireText(request == null ? null : request.approverPositionId(), "审批岗位不能为空");
        List<ApplyItem> items = request == null || request.items() == null ? List.of() : request.items();
        if (items.isEmpty()) {
            throw new WcsException("FEE_WAIVEOFF_EMPTY_ITEMS", "请至少选择一条费用记录");
        }
        CaseSumNew caseSum = loadCaseSum(caseId);
        if ("Y".equalsIgnoreCase(blankToNull(caseSum.getAbsFlag())) && !Boolean.TRUE.equals(request.confirmAbs())) {
            throw new WcsException("FEE_WAIVEOFF_ABS_CONFIRM_REQUIRED", "ABS 案件提交前请确认");
        }
        NodeDef startNode = resolveStartNode(items);
        String procInstId = newId();
        Date now = new Date();
        WfProcInst procInst = new WfProcInst();
        procInst.setProcInstId(procInstId);
        procInst.setProcDefKey(startNode.getProcDef());
        procInst.setCurrNodeDefKey(startNode.getNodeDefKey());
        procInst.setTitle(buildProcessTitle(caseSum, items));
        procInst.setCaseId(caseId);
        procInst.setContractNo(firstNonBlank(caseSum.getContractNo(), contractId));
        procInst.setCurrentUser(approverUserId);
        procInst.setStatus("0");
        procInst.setCreateDate(now);
        procInst.setApplyMan(normalizedUserId);
        procInst.setCurrentPosition(approverPositionId);
        procInst.setMemo(blankToNull(request.reason()));
        wfProcInstRepository.save(procInst);

        for (ApplyItem item : items) {
            createWaiveoffRecord(procInstId, normalizedUserId, normalizedPositionId, taskId, caseSum, contractId, blankToNull(request.reason()), item, now);
        }
    }

    @Transactional
    public void cancel(String userId, CancelRequest request) {
        String normalizedUserId = requireText(userId, "X-User-Id 不能为空");
        String procInstId = requireText(request == null ? null : request.procInstId(), "procInstId 不能为空");
        String caseId = requireText(request == null ? null : request.caseId(), "caseId 不能为空");
        String reason = requireText(request == null ? null : request.reason(), "取消原因不能为空");
        List<FeeWaiveoff> waiveoffs = feeWaiveoffRepository.findAll(byProcInstId(procInstId), Sort.by("id"));
        if (waiveoffs.isEmpty()) {
            throw new WcsException("FEE_WAIVEOFF_NOT_FOUND", "未找到减免申请");
        }
        for (FeeWaiveoff waiveoff : waiveoffs) {
            if ("Y".equalsIgnoreCase(blankToNull(waiveoff.getCancelStatus()))) {
                throw new WcsException("FEE_WAIVEOFF_ALREADY_CANCELLED", "该减免申请已取消");
            }
            if ("Y".equalsIgnoreCase(blankToNull(waiveoff.getIsSyn())) || Set.of("0", "1").contains(blankToNull(waiveoff.getIsApprove()))) {
                throw new WcsException("FEE_WAIVEOFF_CANCEL_FORBIDDEN", "费用减免已经审批、拒绝或同步，不能取消申请");
            }
        }
        Date now = new Date();
        for (FeeWaiveoff waiveoff : waiveoffs) {
            waiveoff.setCancelStatus("Y");
            feeWaiveoffRepository.save(waiveoff);
            WaiveOffCancel cancel = new WaiveOffCancel();
            cancel.setId(newId());
            cancel.setWaiveoffId(waiveoff.getId());
            cancel.setProcInstId(procInstId);
            cancel.setCaseId(caseId);
            cancel.setCancelTime(now);
            cancel.setCancelUser(normalizedUserId);
            cancel.setCancelReason(reason);
            waiveOffCancelRepository.save(cancel);
        }
        wfProcInstRepository.findById(procInstId).ifPresent(procInst -> {
            procInst.setStatus("2");
            procInst.setInstResult("1");
            procInst.setLastApproveDate(now);
            wfProcInstRepository.save(procInst);
        });
    }

    @Transactional(readOnly = true)
    public CancelDetailDto cancelDetail(String waiveoffId) {
        String normalizedWaiveoffId = requireText(waiveoffId, "waiveoffId 不能为空");
        WaiveOffCancel cancel = waiveOffCancelRepository.findAll().stream()
                .filter(item -> Objects.equals(blankToNull(item.getWaiveoffId()), normalizedWaiveoffId))
                .max(Comparator.comparing(WaiveOffCancel::getCancelTime, Comparator.nullsLast(Comparator.naturalOrder())))
                .orElseThrow(() -> new WcsException("FEE_WAIVEOFF_CANCEL_NOT_FOUND", "未找到取消申请信息"));
        return new CancelDetailDto(
                blankToNull(cancel.getWaiveoffId()),
                blankToNull(cancel.getProcInstId()),
                blankToNull(cancel.getCancelUser()),
                formatDateTime(cancel.getCancelTime()),
                blankToNull(cancel.getCancelReason()));
    }

    @Transactional
    public void resync(String userId, String waiveoffId) {
        requireText(userId, "X-User-Id 不能为空");
        FeeWaiveoff waiveoff = feeWaiveoffRepository.findById(requireText(waiveoffId, "waiveoffId 不能为空"))
                .orElseThrow(() -> new WcsException("FEE_WAIVEOFF_NOT_FOUND", "减免记录不存在"));
        if ("Y".equalsIgnoreCase(blankToNull(waiveoff.getCancelStatus()))) {
            throw new WcsException("FEE_WAIVEOFF_RESYNC_FORBIDDEN", "已取消记录不能重发同步");
        }
        if (!Set.of("0", "2").contains(blankToNull(waiveoff.getIsApprove()))) {
            throw new WcsException("FEE_WAIVEOFF_RESYNC_FORBIDDEN", "当前状态不允许重发同步");
        }
        waiveoff.setIsSyn("Y");
        waiveoff.setSynSuccessDt(new Date());
        waiveoff.setSynMsg("手工重发同步成功");
        feeWaiveoffRepository.save(waiveoff);
    }

    private List<ChargeRow> loadChargeReceivable(Long contractId, List<String> pendingHandles, List<String> sameDaySyncedHandles) {
        if (contractId == null) {
            return List.of();
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                select CCR.CHARGE_CDE as chargeCode,
                       CTC.CHARGE_DSC as chargeTypeName,
                       CCR.CHARGE_SEQ as chargeSeq,
                       nvl(CCR.CHARGE_AMT, 0) as chargeAmt,
                       nvl(CCR.CHARGE_WAIVE_AMT, 0) as waivedAmt,
                       nvl(CCR.SETTLE_AMT, 0) as settleAmt,
                       nvl(CCR.ADJUSTED_AMT, 0) as adjustedAmt,
                       nvl(CCR.CHARGE_AMT, 0) - nvl(CCR.CHARGE_WAIVE_AMT, 0) - nvl(CCR.SETTLE_AMT, 0) - nvl(CCR.ADJUSTED_AMT, 0) as availableAmt
                  from CTR_CHARGE_RECEIVABLE CCR
                  left join CHARGE_TYPE_CODE CTC
                    on CTC.CHARGE_CDE = CCR.CHARGE_CDE
                 where CCR.CONTRACT_ID = :contractId
                   and nvl(CCR.CHARGE_AMT, 0) - nvl(CCR.CHARGE_WAIVE_AMT, 0) - nvl(CCR.SETTLE_AMT, 0) - nvl(CCR.ADJUSTED_AMT, 0) > 0
                 order by CCR.CHARGE_SEQ
                """, params("contractId", contractId));
        List<ChargeRow> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Integer chargeSeq = integerValue(rawValue(row, "chargeSeq"));
            String pendingKey = "1" + chargeSeq;
            String sameDayKey = "1" + chargeSeq + ",0";
            String disabledReason = null;
            if (pendingHandles.contains(pendingKey)) {
                disabledReason = "当前费用已有减免申请处理中";
            } else if (sameDaySyncedHandles.contains(sameDayKey)) {
                disabledReason = "当前费用今日已成功同步";
            }
            result.add(new ChargeRow(
                    "CHARGE_" + stringValue(rawValue(row, "chargeCode")) + "_" + chargeSeq,
                    stringValue(rawValue(row, "chargeCode")),
                    stringValue(rawValue(row, "chargeTypeName")),
                    chargeSeq,
                    formatDecimal(rawValue(row, "chargeAmt")),
                    formatDecimal(rawValue(row, "waivedAmt")),
                    formatDecimal(rawValue(row, "settleAmt")),
                    formatDecimal(rawValue(row, "adjustedAmt")),
                    formatDecimal(rawValue(row, "availableAmt")),
                    disabledReason != null,
                    disabledReason));
        }
        return result;
    }

    private List<OverdueRow> loadRentalOverdues(Long contractId, List<String> pendingHandles) {
        if (contractId == null) {
            return List.of();
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                select RO.RENTAL_ID as rentalId,
                       RO.RENTAL_OVERDUE_SEQ as overdueSeq,
                       nvl(RO.NET_OVERDUE_AMT, 0) as overdueAmt,
                       to_char(RO.FROM_OVERDUE_DTE, 'YYYY-MM-DD') as fromDate,
                       to_char(RO.TO_OVERDUE_DTE, 'YYYY-MM-DD') as toDate,
                       nvl(RO.CHARGE_WAIVE_AMT, 0) as waivedAmt
                  from RENTAL_OVERDUE RO
                 where RO.CONTRACT_ID = :contractId
                   and nvl(RO.NET_OVERDUE_AMT, 0) > 0
                 order by RO.RENTAL_ID, RO.RENTAL_OVERDUE_SEQ
                """, params("contractId", contractId));
        List<OverdueRow> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Integer rentalId = integerValue(rawValue(row, "rentalId"));
            Integer overdueSeq = integerValue(rawValue(row, "overdueSeq"));
            String pendingKey = "2" + overdueSeq + rentalId;
            String disabledReason = pendingHandles.contains(pendingKey) ? "当前逾期利息已有减免申请处理中" : null;
            result.add(new OverdueRow(
                    "OVERDUE_" + rentalId + "_" + overdueSeq,
                    rentalId,
                    overdueSeq,
                    formatDecimal(rawValue(row, "overdueAmt")),
                    stringValue(rawValue(row, "fromDate")),
                    stringValue(rawValue(row, "toDate")),
                    formatDecimal(rawValue(row, "waivedAmt")),
                    formatDecimal(rawValue(row, "overdueAmt")),
                    disabledReason != null,
                    disabledReason));
        }
        return result;
    }

    private List<RentalInterestRow> loadRentalInterests(Long contractId, List<String> pendingHandles) {
        if (contractId == null) {
            return List.of();
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                select RAS.RENTAL_ID as rentalId,
                       nvl(RAS.INTEREST_AMT, 0) as interestAmt
                  from RENTAL_AMORTIZATION_SCHEDULE RAS
                  left join REPAYMENT_PLAN RP
                    on RP.CONTRACT_ID = RAS.CONTRACT_ID
                   and RP.RENTAL_ID = RAS.RENTAL_ID
                 where RAS.CONTRACT_ID = :contractId
                   and (RP.SETTLE_AMT < RAS.PRINCIPAL_AMT or RP.SETTLE_AMT is null)
                 order by RAS.RENTAL_ID
                """, params("contractId", contractId));
        List<RentalInterestRow> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Integer rentalId = integerValue(rawValue(row, "rentalId"));
            String pendingKey = "3" + rentalId;
            String disabledReason = pendingHandles.contains(pendingKey) ? "当前月供利息已有减免申请处理中" : null;
            result.add(new RentalInterestRow(
                    "RENTAL_" + rentalId,
                    rentalId,
                    formatDecimal(rawValue(row, "interestAmt")),
                    formatDecimal(rawValue(row, "interestAmt")),
                    disabledReason != null,
                    disabledReason));
        }
        return result;
    }

    private List<WriteoffRow> loadWriteoffRows(String caseId, List<String> pendingHandles) {
        Optional<Writeoffs> optional = writeoffsRepository.findFirstByCaseIdAndWriteOffFlag(caseId, "Y");
        if (optional.isEmpty()) {
            return List.of();
        }
        Writeoffs writeoffs = optional.get();
        return List.of(
                buildWriteoffRow("4", "核销后本金", writeoffs.getPackagePrincipal(), pendingHandles),
                buildWriteoffRow("5", "核销后利息", writeoffs.getPackageInterest(), pendingHandles),
                buildWriteoffRow("6", "核销后费用", writeoffs.getPackageCharge(), pendingHandles),
                buildWriteoffRow("7", "WCS 核销后利息", writeoffs.getWcsInterest(), pendingHandles),
                buildWriteoffRow("8", "WCS 核销后费用", writeoffs.getWcsCharge(), pendingHandles))
                .stream()
                .filter(Objects::nonNull)
                .toList();
    }

    private WriteoffRow buildWriteoffRow(String waiveType, String label, Double amount, List<String> pendingHandles) {
        BigDecimal normalized = decimalValue(amount);
        if (normalized == null || normalized.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        String disabledReason = pendingHandles.contains(waiveType) ? "当前核销后费用已有减免申请处理中" : null;
        return new WriteoffRow(
                "WRITEOFF_" + waiveType,
                waiveType,
                label,
                formatDecimal(normalized),
                disabledReason != null,
                disabledReason);
    }

    private List<HistoryGroup> buildHistoryGroups(
            List<FeeWaiveoff> waiveoffs,
            Map<String, WriteoffsHis> writeoffHisByWaiveoffId,
            Map<String, WaiveOffCancel> cancelByWaiveoffId) {
        Map<String, List<FeeWaiveoff>> grouped = waiveoffs.stream()
                .collect(Collectors.groupingBy(
                        item -> firstNonBlank(blankToNull(item.getProcInstId()), item.getId()),
                        LinkedHashMap::new,
                        Collectors.toList()));
        List<HistoryGroup> groups = new ArrayList<>();
        for (Map.Entry<String, List<FeeWaiveoff>> entry : grouped.entrySet()) {
            List<FeeWaiveoff> items = entry.getValue();
            FeeWaiveoff main = items.get(0);
            BigDecimal totalWaiveAmt = items.stream()
                    .map(FeeWaiveoff::getWaiveAmt)
                    .filter(Objects::nonNull)
                    .map(BigDecimal::valueOf)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal approvedWaiveAmt = items.stream()
                    .filter(item -> Objects.equals(blankToNull(item.getIsApprove()), "0"))
                    .map(FeeWaiveoff::getWaiveAmt)
                    .filter(Objects::nonNull)
                    .map(BigDecimal::valueOf)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            List<HistoryItem> detailItems = items.stream()
                    .sorted(Comparator.comparing(FeeWaiveoff::getCreateDt, Comparator.nullsLast(Comparator.reverseOrder()))
                            .thenComparing(FeeWaiveoff::getId, Comparator.nullsLast(String::compareTo)))
                    .map(item -> toHistoryItem(item, writeoffHisByWaiveoffId.get(item.getId()), cancelByWaiveoffId.get(item.getId())))
                    .toList();
            boolean canCancel = items.stream().anyMatch(item ->
                    !"Y".equalsIgnoreCase(blankToNull(item.getIsSyn()))
                            && !"Y".equalsIgnoreCase(blankToNull(item.getCancelStatus()))
                            && !"1".equals(blankToNull(item.getIsApprove())));
            groups.add(new HistoryGroup(
                    entry.getKey(),
                    blankToNull(main.getProposer()),
                    formatDecimal(totalWaiveAmt),
                    formatDecimal(approvedWaiveAmt),
                    formatDateTime(main.getCreateDt()),
                    statusLabel(main),
                    canCancel,
                    detailItems));
        }
        return groups;
    }

    private HistoryItem toHistoryItem(FeeWaiveoff item, WriteoffsHis writeoffsHis, WaiveOffCancel cancel) {
        boolean canResync = Set.of("0", "2").contains(blankToNull(item.getIsApprove()))
                && "N".equalsIgnoreCase(blankToNull(item.getIsSyn()))
                && !"Y".equalsIgnoreCase(blankToNull(item.getCancelStatus()));
        return new HistoryItem(
                item.getId(),
                blankToNull(item.getWaiveType()),
                waiveTypeLabel(item.getWaiveType()),
                formatDecimal(item.getWaiveAmt()),
                formatPercent(item.getWaivePercent()),
                blankToNull(item.getProposer()),
                formatDate(item.getCreateDt()),
                item.getWaiveRental() == null ? null : String.valueOf(item.getWaiveRental()),
                blankToNull(item.getChargeCode()),
                statusLabel(item),
                syncStatusLabel(item),
                blankToNull(item.getSynMsg()),
                canResync,
                cancel != null || "Y".equalsIgnoreCase(blankToNull(item.getCancelStatus())),
                writeoffsHis == null ? null : blankToNull(writeoffsHis.getGobackUser()),
                writeoffsHis == null ? null : formatDateTime(writeoffsHis.getGobackTime()));
    }

    private List<ApproverOption> loadApprovers(String taskId, CaseSumNew caseSum) {
        String effectiveCaseType = firstNonBlank(loadTaskCaseTypeId(taskId), blankToNull(caseSum.getSmeFlag()), "CAR_REPOSSESS");
        List<CtWaiveOff> rules = ctWaiveOffRepository.findAll().stream()
                .filter(item -> "Y".equalsIgnoreCase(blankToNull(item.getIsvalid())))
                .filter(item -> Objects.equals(blankToNull(item.getCaseTypeId()), effectiveCaseType))
                .filter(item -> Objects.equals(blankToNull(item.getUserType()), WAIVE_CHECK_USER_TYPE))
                .sorted(Comparator.comparing(CtWaiveOff::getPositionId, Comparator.nullsLast(String::compareTo)))
                .toList();
        LinkedHashMap<String, ApproverOption> options = new LinkedHashMap<>();
        Map<String, Position> positions = positionRepository.findAllById(
                        rules.stream().map(CtWaiveOff::getPositionId).filter(StringUtils::hasText).toList())
                .stream()
                .collect(Collectors.toMap(Position::getPositionId, Function.identity(), (left, right) -> left));
        for (CtWaiveOff rule : rules) {
            String positionId = blankToNull(rule.getPositionId());
            if (positionId == null) {
                continue;
            }
            Position position = positions.get(positionId);
            for (UserPosition userPosition : userPositionRepository.findByPositionIdOrderByUserId(positionId)) {
                User user = userRepository.findById(userPosition.getUserId()).orElse(null);
                if (user == null) {
                    continue;
                }
                ApproverOption option = new ApproverOption(
                        blankToNull(user.getUserId()),
                        firstNonBlank(user.getUserNameCn(), user.getUserNameEn(), user.getUserId()),
                        positionId,
                        position == null ? positionId : firstNonBlank(position.getPositionName(), position.getPositionNameEn(), positionId));
                options.putIfAbsent(option.userId() + "@" + option.positionId(), option);
            }
        }
        return List.copyOf(options.values());
    }

    private void createWaiveoffRecord(
            String procInstId,
            String currentUserId,
            String currentPositionId,
            String taskId,
            CaseSumNew caseSum,
            String contractId,
            String reason,
            ApplyItem item,
            Date now) {
        String waiveType = resolveWaiveType(item);
        BigDecimal baseAmount = requirePositive(item.baseAmount(), "原始金额必须大于 0");
        BigDecimal waiveAmount = requirePositive(item.waiveAmount(), "减免金额必须大于 0");
        if (waiveAmount.compareTo(baseAmount) > 0) {
            throw new WcsException("FEE_WAIVEOFF_AMOUNT_OVERFLOW", "减免金额不能大于可减免金额");
        }
        enforceDuplicateCheck(caseSum.getCaseId(), item, waiveType);
        FeeWaiveoff record = new FeeWaiveoff();
        record.setId(newId());
        record.setCaseId(caseSum.getCaseId());
        record.setContractId(contractId);
        record.setChargeCode(blankToNull(item.chargeCode()));
        record.setWaiveType(waiveType);
        record.setWaiveAmt(waiveAmount.doubleValue());
        record.setWaivePercent(baseAmount.compareTo(BigDecimal.ZERO) == 0
                ? 0D
                : waiveAmount.multiply(BigDecimal.valueOf(100)).divide(baseAmount, 4, RoundingMode.HALF_UP).doubleValue());
        record.setProcInstId(procInstId);
        record.setProposer(currentUserId);
        record.setWaiveReason(reason);
        record.setOdiFromdte(parseDate(item.fromDate()));
        record.setOdiTodte(parseDate(item.toDate()));
        record.setChargeSeq(item.chargeSeq());
        record.setWaiveRental(item.rentalId());
        record.setIsApprove("3");
        record.setCreateDt(now);
        record.setIsSyn("N");
        record.setTaskId(taskId);
        record.setApproveStage("1");
        record.setProposerPosId(currentPositionId);
        record.setAmtWhenWaive(baseAmount.doubleValue());
        record.setSggstWaivePercent(record.getWaivePercent());
        record.setSynMsg("待同步");
        record.setWaiveReason(firstNonBlank(reason, "费用减免申请"));
        feeWaiveoffRepository.save(record);
    }

    private void enforceDuplicateCheck(String caseId, ApplyItem item, String waiveType) {
        boolean exists = feeWaiveoffRepository.findAll().stream()
                .filter(current -> Objects.equals(blankToNull(current.getCaseId()), caseId))
                .filter(current -> !"Y".equalsIgnoreCase(blankToNull(current.getCancelStatus())))
                .filter(current -> !"Y".equalsIgnoreCase(blankToNull(current.getIsSyn())))
                .filter(current -> Objects.equals(blankToNull(current.getWaiveType()), waiveType))
                .anyMatch(current ->
                        Objects.equals(blankToNull(current.getChargeCode()), blankToNull(item.chargeCode()))
                                && Objects.equals(current.getChargeSeq(), item.chargeSeq())
                                && Objects.equals(current.getWaiveRental(), item.rentalId()));
        if (exists) {
            throw new WcsException("FEE_WAIVEOFF_DUPLICATE", "所选费用已存在处理中减免申请");
        }
    }

    private NodeDef resolveStartNode(List<ApplyItem> items) {
        List<String> procCandidates = new ArrayList<>();
        if (items.size() > 1) {
            procCandidates.add("WAIVE_BATCH");
        }
        boolean allWriteoff = items.stream().allMatch(item -> WRITE_OFF_TYPES.contains(resolveWaiveType(item)));
        boolean allOverdue = items.stream().allMatch(item -> "2".equals(resolveWaiveType(item)));
        boolean allRental = items.stream().allMatch(item -> "3".equals(resolveWaiveType(item)));
        if (allWriteoff) {
            procCandidates.add("WAIVEOFF_AFTER");
        } else if (allOverdue) {
            procCandidates.add("WAIVEOFF_OVDUE");
        } else if (allRental) {
            procCandidates.add("WAIVEOFF_RENT");
        } else {
            procCandidates.add("WAIVEOFF_FEE");
        }
        List<NodeDef> nodes = nodeDefRepository.findByProcDefInOrderByProcDefAscNodeSortAsc(procCandidates);
        if (nodes.isEmpty()) {
            throw new WcsException("FEE_WAIVEOFF_PROC_DEF_MISSING", "未找到费用减免审批节点定义");
        }
        return nodes.get(0);
    }

    private String buildProcessTitle(CaseSumNew caseSum, Collection<ApplyItem> items) {
        String customer = firstNonBlank(caseSum.getBusinessPartnerName(), caseSum.getContractNo(), caseSum.getCaseId());
        String suffix = items.size() > 1 ? "批量费用减免申请" : waiveTypeLabel(resolveWaiveType(items.iterator().next())) + "申请";
        return "案件[" + customer + "]" + suffix;
    }

    private String resolveWaiveType(ApplyItem item) {
        if (StringUtils.hasText(item.waiveType())) {
            return item.waiveType().trim();
        }
        if ("charge".equalsIgnoreCase(blankToNull(item.itemType()))) {
            return "1";
        }
        if ("overdue".equalsIgnoreCase(blankToNull(item.itemType()))) {
            return "2";
        }
        if ("rental".equalsIgnoreCase(blankToNull(item.itemType()))) {
            return "3";
        }
        if ("writeoff".equalsIgnoreCase(blankToNull(item.itemType()))) {
            return requireText(item.waiveType(), "核销后减免类型不能为空");
        }
        throw new WcsException("FEE_WAIVEOFF_BAD_ITEM_TYPE", "不支持的减免类型");
    }

    private CaseSumNew loadCaseSum(String caseId) {
        return caseSumNewRepository.findById(caseId)
                .orElseThrow(() -> new WcsException("FEE_WAIVEOFF_CASE_NOT_FOUND", "案件不存在"));
    }

    private ContractSum loadContractSum(Long contractId) {
        if (contractId == null) {
            return null;
        }
        return contractSumRepository.findFirstByContractId(contractId).orElse(null);
    }

    private String loadTaskCaseTypeId(String taskId) {
        if (!StringUtils.hasText(taskId)) {
            return null;
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                select category.CASE_TYPE_ID as caseTypeId
                  from TH_RU_TASK task
                  join TH_TASK_CATEGORY category
                    on category.TASK_CATEGORY_ID = task.TASK_CATEGORY_ID
                 where task.TASK_ID = :taskId
                """, params("taskId", taskId.trim()));
        return rows.isEmpty() ? null : stringValue(rawValue(rows.get(0), "caseTypeId"));
    }

    private Specification<FeeWaiveoff> byCaseId(String caseId) {
        return (root, query, cb) -> cb.equal(root.get("caseId"), caseId);
    }

    private Specification<FeeWaiveoff> byProcInstId(String procInstId) {
        return (root, query, cb) -> cb.equal(root.get("procInstId"), procInstId);
    }

    private List<String> loadPendingHandleTokens(List<FeeWaiveoff> waiveoffs) {
        return waiveoffs.stream()
                .filter(item -> item.getWaiveAmt() != null && item.getWaiveAmt() > 0)
                .filter(item -> blankToNull(item.getCancelStatus()) == null)
                .filter(item -> !"Y".equalsIgnoreCase(blankToNull(item.getIsSyn())))
                .filter(item -> !"1".equals(blankToNull(item.getIsApprove())))
                .map(this::buildPendingHandleToken)
                .filter(StringUtils::hasText)
                .distinct()
                .toList();
    }

    private List<String> loadSameDaySyncedHandleTokens(List<FeeWaiveoff> waiveoffs, Long contractId) {
        if (contractId == null) {
            return List.of();
        }
        LocalDate today = LocalDate.now();
        return waiveoffs.stream()
                .filter(item -> item.getWaiveAmt() != null && item.getWaiveAmt() > 0)
                .filter(item -> blankToNull(item.getCancelStatus()) == null)
                .filter(item -> "Y".equalsIgnoreCase(blankToNull(item.getIsSyn())))
                .filter(item -> Objects.equals(blankToNull(item.getContractId()), String.valueOf(contractId)))
                .filter(item -> item.getSynSuccessDt() != null)
                .filter(item -> LocalDate.ofInstant(item.getSynSuccessDt().toInstant(), java.time.ZoneId.systemDefault()).isEqual(today))
                .map(this::buildSameDayHandleToken)
                .filter(StringUtils::hasText)
                .distinct()
                .toList();
    }

    private String buildPendingHandleToken(FeeWaiveoff item) {
        String waiveType = blankToNull(item.getWaiveType());
        if (waiveType == null) {
            return null;
        }
        if ("1".equals(waiveType) && item.getChargeSeq() != null) {
            return waiveType + item.getChargeSeq();
        }
        if ("2".equals(waiveType) && item.getChargeSeq() != null && item.getWaiveRental() != null) {
            return waiveType + item.getChargeSeq() + item.getWaiveRental();
        }
        if (item.getWaiveRental() != null) {
            return waiveType + item.getWaiveRental();
        }
        if (WRITE_OFF_TYPES.contains(waiveType)) {
            return waiveType;
        }
        return null;
    }

    private String buildSameDayHandleToken(FeeWaiveoff item) {
        String waiveType = blankToNull(item.getWaiveType());
        if (!"1".equals(waiveType) || item.getChargeSeq() == null) {
            return null;
        }
        return waiveType + item.getChargeSeq() + ",0";
    }

    private String statusLabel(FeeWaiveoff item) {
        if ("Y".equalsIgnoreCase(blankToNull(item.getCancelStatus()))) {
            return "已取消申请";
        }
        return switch (blankToNull(item.getIsApprove())) {
            case "0" -> "已审批";
            case "1" -> "已拒绝";
            case "2" -> "未审批";
            case "3" -> "待审批";
            default -> "待处理";
        };
    }

    private String syncStatusLabel(FeeWaiveoff item) {
        return "Y".equalsIgnoreCase(blankToNull(item.getIsSyn())) ? "已同步" : "未同步";
    }

    private String waiveTypeLabel(String waiveType) {
        return switch (blankToNull(waiveType)) {
            case "1" -> "费用减免";
            case "2" -> "逾期利息减免";
            case "3" -> "月供利息减免";
            case "4" -> "核销后本金";
            case "5" -> "核销后利息";
            case "6" -> "核销后费用";
            case "7" -> "WCS 核销后利息";
            case "8" -> "WCS 核销后费用";
            default -> waiveType;
        };
    }

    private MapSqlParameterSource params(String key, Object value) {
        return new MapSqlParameterSource().addValue(key, value);
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("FEE_WAIVEOFF_BAD_REQUEST", message);
        }
        return value.trim();
    }

    private BigDecimal requirePositive(String value, String message) {
        BigDecimal amount = decimalValue(value);
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new WcsException("FEE_WAIVEOFF_BAD_AMOUNT", message);
        }
        return amount;
    }

    private String newId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private Date parseDate(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return java.sql.Date.valueOf(LocalDate.parse(value.trim(), DATE_FORMATTER));
        } catch (DateTimeParseException ex) {
            throw new WcsException("FEE_WAIVEOFF_BAD_DATE", "日期格式必须为 yyyy-MM-dd");
        }
    }

    private Object rawValue(Map<String, Object> row, String key) {
        if (row == null) {
            return null;
        }
        Object value = row.get(key);
        if (value == null) {
            value = row.get(key.toUpperCase(Locale.ROOT));
        }
        if (value == null) {
            value = row.get(key.toLowerCase(Locale.ROOT));
        }
        return value;
    }

    private String stringValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private Integer integerValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        return Integer.valueOf(String.valueOf(value));
    }

    private BigDecimal decimalValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        if (value instanceof Number number) {
            return BigDecimal.valueOf(number.doubleValue());
        }
        return new BigDecimal(String.valueOf(value).trim());
    }

    private String formatDecimal(Object value) {
        BigDecimal decimal = decimalValue(value);
        return decimal == null ? null : decimal.stripTrailingZeros().toPlainString();
    }

    private String formatPercent(Double value) {
        if (value == null) {
            return null;
        }
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString() + "%";
    }

    private String formatDate(Date value) {
        return value == null ? null : new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(value);
    }

    private String formatDateTime(Date value) {
        return value == null ? null : DATE_TIME_FORMAT.format(value);
    }

    public record CancelDetailDto(
            String waiveoffId,
            String procInstId,
            String cancelUser,
            String cancelTime,
            String cancelReason) {
    }
}
