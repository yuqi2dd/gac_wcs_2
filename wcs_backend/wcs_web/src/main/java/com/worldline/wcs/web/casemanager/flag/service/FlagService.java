package com.worldline.wcs.web.casemanager.flag.service;

import com.worldline.wcs.base.jpa.caseflag.CaseFlag;
import com.worldline.wcs.base.jpa.caseflag.CaseFlagRepository;
import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.csuserarea.CsUserArea;
import com.worldline.wcs.base.jpa.csuserarea.CsUserAreaRepository;
import com.worldline.wcs.base.jpa.litiga.BDLitigaRecord;
import com.worldline.wcs.base.jpa.litiga.BDLitigaRecordRepository;
import com.worldline.wcs.base.jpa.task.RuTask;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategory;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategoryRepository;
import com.worldline.wcs.base.jpa.writeoff.Writeoffs;
import com.worldline.wcs.base.jpa.writeoff.WriteoffsRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.service.system.SystemParamLookupService;
import com.worldline.wcs.base.service.time.BusinessDateConstants;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import com.worldline.wcs.base.util.WcsStrings;
import com.worldline.wcs.base.util.WcsValidation;
import com.worldline.wcs.web.casemanager.flag.dto.FlagOptionDto;
import com.worldline.wcs.web.casemanager.flag.dto.FlagOptionsResponse;
import com.worldline.wcs.web.casemanager.flag.dto.FlagRequest;
import com.worldline.wcs.web.casemanager.flag.dto.FlagSubmitResponse;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 任务处理详情「标识维护」(FLAG)：
 * 对齐旧 FlagMaintain.PreSetFlag / SetFlag，包括诉讼联动与外包诉讼重分配。
 */
@Service
public class FlagService {

    private static final String OUTSOURCE_TASK_CATEGORY = "PRE_OUTSOC";
    private static final String FLAG_MAINTAIN_PARAM = "FLAG_MAINTAIN";
    /** CM_CASE_SUM.OUTSOURCE_LITIGA_TYPE 列长=1；旧系统常量：人工=M，系统=S。 */
    private static final String OUT_LIT_TYPE_USER = "M";
    private static final String OUT_LIT_TYPE_SYSTEM = "S";
    private static final DateTimeFormatter REQUEST_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter REQUEST_TIME_FMT = DateTimeFormatter.ofPattern("HHmmss");
    private static final Set<String> TRUE_SET = Set.of("Y", "W", "T", "TRUE", "1");

    private final CurrentRequestContextService currentRequestContextService;
    private final RuTaskRepository ruTaskRepository;
    private final CaseFlagRepository caseFlagRepository;
    private final CaseSumNewRepository caseSumNewRepository;
    private final CsUserAreaRepository csUserAreaRepository;
    private final WriteoffsRepository writeoffsRepository;
    private final BDLitigaRecordRepository bdLitigaRecordRepository;
    private final TaskCategoryRepository taskCategoryRepository;
    private final SystemParamLookupService systemParamLookupService;
    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final SystemBusinessDateService businessDateService;

    public FlagService(
            CurrentRequestContextService currentRequestContextService,
            RuTaskRepository ruTaskRepository,
            CaseFlagRepository caseFlagRepository,
            CaseSumNewRepository caseSumNewRepository,
            CsUserAreaRepository csUserAreaRepository,
            WriteoffsRepository writeoffsRepository,
            BDLitigaRecordRepository bdLitigaRecordRepository,
            TaskCategoryRepository taskCategoryRepository,
            SystemParamLookupService systemParamLookupService,
            NamedParameterJdbcTemplate jdbcTemplate,
            SystemBusinessDateService businessDateService) {
        this.currentRequestContextService = currentRequestContextService;
        this.ruTaskRepository = ruTaskRepository;
        this.caseFlagRepository = caseFlagRepository;
        this.caseSumNewRepository = caseSumNewRepository;
        this.csUserAreaRepository = csUserAreaRepository;
        this.writeoffsRepository = writeoffsRepository;
        this.bdLitigaRecordRepository = bdLitigaRecordRepository;
        this.taskCategoryRepository = taskCategoryRepository;
        this.systemParamLookupService = systemParamLookupService;
        this.jdbcTemplate = jdbcTemplate;
        this.businessDateService = businessDateService;
    }

    /**
     * 装载标识维护弹窗：字典 + 当前值 + 权限位。
     */
    @Transactional(readOnly = true)
    public FlagOptionsResponse flagOptions(String taskId) {
        String currentPositionId = currentRequestContextService.currentPositionId();
        RuTask task = requireTask(taskId);
        CaseSumNew caseSum = requireCaseSum(task.getCaseId());
        CaseFlag caseFlag = caseFlagRepository.findFirstByCaseId(task.getCaseId()).orElse(null);
        Writeoffs writeoffs = writeoffsRepository.findFirstByCaseIdAndWriteOffFlag(task.getCaseId(), "Y").orElse(null);

        String odLBFlag = blankToNull(caseSum.getOdLBFlag());
        List<String> fraudCodes = splitCodes(caseSum.getFraudCode());
        boolean editLitigaFlag = canEditLitigaFlag(currentPositionId);

        return new FlagOptionsResponse(
                task.getTaskId(),
                task.getCaseId(),
                blankToNull(caseSum.getContractNo()),
                caseFlag == null ? null : blankToNull(caseFlag.getSeqId()),
                editLitigaFlag,
                "Y".equalsIgnoreCase(odLBFlag),
                writeoffs != null,
                loadCollectionFlagOptions("00011"),
                loadFraudOptions(),
                loadClientGroupOptions(),
                loadCollectionFlagOptions("00030"),
                loadCollectionFlagOptions("00040"),
                loadCollectionFlagOptions("00050"),
                bool(caseFlag == null ? null : caseFlag.getHomeAddr1FlagOn()),
                blankToNull(caseFlag == null ? null : caseFlag.getHomeAddr1Flag()),
                bool(caseFlag == null ? null : caseFlag.getHomeAddr2FlagOn()),
                blankToNull(caseFlag == null ? null : caseFlag.getHomeAddr2Flag()),
                bool(caseFlag == null ? null : caseFlag.getHomeAddr3FlagOn()),
                blankToNull(caseFlag == null ? null : caseFlag.getHomeAddr3Flag()),
                bool(caseFlag == null ? null : caseFlag.getWorkAddr1FlagOn()),
                blankToNull(caseFlag == null ? null : caseFlag.getWorkAddr1Flag()),
                bool(caseFlag == null ? null : caseFlag.getWorkAddr2FlagOn()),
                blankToNull(caseFlag == null ? null : caseFlag.getWorkAddr2Flag()),
                bool(caseFlag == null ? null : caseFlag.getWorkAddr3FlagOn()),
                blankToNull(caseFlag == null ? null : caseFlag.getWorkAddr3Flag()),
                bool(caseFlag == null ? null : caseFlag.getStrawBuyerOn()),
                blankToNull(caseFlag == null ? null : caseFlag.getStrawBuyer()),
                bool(caseFlag == null ? null : caseFlag.getFieldFlagOn()),
                blankToNull(caseFlag == null ? null : caseFlag.getFieldFlag()),
                bool(caseFlag == null ? null : caseFlag.getVehicleFlagOn()),
                blankToNull(caseFlag == null ? null : caseFlag.getVehicleFlag()),
                bool(caseFlag == null ? null : caseFlag.getGpsFlag()),
                !fraudCodes.isEmpty(),
                fraudCodes,
                StringUtils.hasText(caseSum.getClientGroupCode()),
                blankToNull(caseSum.getClientGroupCode()),
                bool(caseSum.getCollectionPauseFlag()),
                bool(writeoffs == null ? null : writeoffs.getNcaWriteoffFlag()),
                bool(caseSum.getManualRiskFlag()),
                bool(caseSum.getSignJurisdictionFlag()),
                bool(caseSum.getLostContactFlag()),
                "W".equalsIgnoreCase(odLBFlag) || "Y".equalsIgnoreCase(odLBFlag),
                bool(caseSum.getOutsourceLitigaFlag()),
                bool(caseSum.getDeathFlag()));
    }

    /**
     * 保存标识维护，返回前端刷新指令。
     */
    @Transactional
    public FlagSubmitResponse saveFlag(String taskId, FlagRequest request) {
        if (request == null) {
            throw new WcsException("FLAG_BAD_REQUEST", "标识维护参数不能为空");
        }
        String operator = currentRequestContextService.currentUserIdOrSystem();
        RuTask task = requireTask(taskId);
        CaseSumNew caseSum = requireCaseSum(task.getCaseId());
        CaseFlag caseFlag = caseFlagRepository.findFirstByCaseId(task.getCaseId()).orElseGet(CaseFlag::new);

        applyCaseFlag(caseFlag, caseSum.getCaseId(), request);
        applyCaseSum(caseSum, request);
        updateOdLBFlag(caseSum, request, operator);

        Writeoffs writeoffs = writeoffsRepository.findFirstByCaseIdAndWriteOffFlag(caseSum.getCaseId(), "Y").orElse(null);
        if (writeoffs != null) {
            String ncaWriteoffFlag = bool(request.getNcaWriteoffFlag()) ? "Y" : "N";
            writeoffs.setNcaWriteoffFlag(ncaWriteoffFlag);
            writeoffs.setNcaWriteoffDate(Date.from(businessDateService.businessDate(BusinessDateConstants.CASE_TYPE_ONE)
                    .atStartOfDay(ZoneId.systemDefault())
                    .toInstant()));
            caseSum.setNcaWriteoffFlag(ncaWriteoffFlag);
            writeoffsRepository.save(writeoffs);
        }

        caseSumNewRepository.save(caseSum);
        caseFlagRepository.save(caseFlag);
        reAssignPosition(caseSum);
        // 新系统 FLAG 维护成功后仅刷新当前详情，不跳转任务列表。
        return new FlagSubmitResponse("detail");
    }

    private RuTask requireTask(String taskId) {
        String normalizedTaskId = WcsValidation.requireText(taskId, "FLAG_BAD_REQUEST", "taskId 不能为空");
        return ruTaskRepository
                .findById(normalizedTaskId)
                .orElseThrow(() -> new WcsException("FLAG_TASK_NOT_FOUND", "任务不存在"));
    }

    private CaseSumNew requireCaseSum(String caseId) {
        String normalizedCaseId = WcsValidation.requireText(caseId, "FLAG_BAD_REQUEST", "caseId 不能为空");
        return caseSumNewRepository
                .findById(normalizedCaseId)
                .orElseThrow(() -> new WcsException("FLAG_CASE_NOT_FOUND", "案件不存在"));
    }

    private void applyCaseFlag(CaseFlag caseFlag, String caseId, FlagRequest request) {
        if (!StringUtils.hasText(caseFlag.getSeqId())) {
            caseFlag.setSeqId(UUID.randomUUID().toString().replace("-", ""));
        }
        caseFlag.setCaseId(caseId);
        caseFlag.setHomeAddr1FlagOn(bool(request.getHomeAddr1Enabled()) ? "Y" : "N");
        caseFlag.setHomeAddr1Flag(blankToNull(request.getHomeAddr1Flag()));
        caseFlag.setHomeAddr2FlagOn(bool(request.getHomeAddr2Enabled()) ? "Y" : "N");
        caseFlag.setHomeAddr2Flag(blankToNull(request.getHomeAddr2Flag()));
        caseFlag.setHomeAddr3FlagOn(bool(request.getHomeAddr3Enabled()) ? "Y" : "N");
        caseFlag.setHomeAddr3Flag(blankToNull(request.getHomeAddr3Flag()));
        caseFlag.setWorkAddr1FlagOn(bool(request.getWorkAddr1Enabled()) ? "Y" : "N");
        caseFlag.setWorkAddr1Flag(blankToNull(request.getWorkAddr1Flag()));
        caseFlag.setWorkAddr2FlagOn(bool(request.getWorkAddr2Enabled()) ? "Y" : "N");
        caseFlag.setWorkAddr2Flag(blankToNull(request.getWorkAddr2Flag()));
        caseFlag.setWorkAddr3FlagOn(bool(request.getWorkAddr3Enabled()) ? "Y" : "N");
        caseFlag.setWorkAddr3Flag(blankToNull(request.getWorkAddr3Flag()));
        caseFlag.setStrawBuyerOn(bool(request.getStrawBuyerEnabled()) ? "Y" : "N");
        caseFlag.setStrawBuyer(blankToNull(request.getStrawBuyerFlag()));
        caseFlag.setFieldFlagOn(bool(request.getFieldEnabled()) ? "Y" : "N");
        caseFlag.setFieldFlag(blankToNull(request.getFieldFlag()));
        caseFlag.setVehicleFlagOn(bool(request.getVehicleEnabled()) ? "Y" : "N");
        caseFlag.setVehicleFlag(blankToNull(request.getVehicleFlag()));
        caseFlag.setGpsFlag(bool(request.getGpsFlag()) ? "Y" : "N");
    }

    private void applyCaseSum(CaseSumNew caseSum, FlagRequest request) {
        caseSum.setFraudCode(bool(request.getFraudEnabled()) ? joinCodes(request.getFraudCodes()) : null);
        caseSum.setClientGroupCode(bool(request.getSensitiveEnabled()) ? blankToNull(request.getClientGroupCode()) : null);
        caseSum.setCollectionPauseFlag(bool(request.getCollectionPauseFlag()) ? "Y" : "N");
        caseSum.setManualRiskFlag(bool(request.getManualRiskFlag()) ? "Y" : "N");
        caseSum.setSignJurisdictionFlag(bool(request.getSignJurisdictionFlag()) ? "Y" : "N");
        caseSum.setLostContactFlag(bool(request.getLostContactFlag()) ? "Y" : "N");
        caseSum.setOutsourceLitigaFlag(bool(request.getOutsourceLitigaFlag()) ? "Y" : "N");
        caseSum.setDeathFlag(bool(request.getDeathFlag()) ? "Y" : "N");
        if (bool(request.getOutsourceLitigaFlag())) {
            caseSum.setOutsourceLitigaType(OUT_LIT_TYPE_USER);
        } else {
            caseSum.setOutsourceLitigaType(OUT_LIT_TYPE_SYSTEM);
        }
    }

    /**
     * 诉讼标识联动（对齐旧 updateOdLBFlag）：
     * 1) 记录维护痕迹；2) W/N 变化时写/删 BD_MIDDLELITEGATION。
     */
    private void updateOdLBFlag(CaseSumNew caseSum, FlagRequest request, String operator) {
        if ("Y".equalsIgnoreCase(yn(caseSum.getOdLBFlag()))) {
            return;
        }
        String targetFlag = bool(request.getOdLBFlag()) ? "W" : "N";
        saveLitigaRecord(caseSum, targetFlag, operator);
        if (Objects.equals(yn(caseSum.getOdLBFlag()), targetFlag)) {
            return;
        }
        caseSum.setOdLBFlag(targetFlag);
        if ("W".equalsIgnoreCase(targetFlag)) {
            insertMiddleLitegation(caseSum);
        } else {
            deleteMiddleLitegation(caseSum);
        }
    }

    private void saveLitigaRecord(CaseSumNew caseSum, String litigaFlag, String operator) {
        BDLitigaRecord record = new BDLitigaRecord();
        record.setId(UUID.randomUUID().toString().replace("-", ""));
        record.setCaseId(caseSum.getCaseId());
        record.setContractId(caseSum.getContractId() == null ? null : String.valueOf(caseSum.getContractId()));
        record.setUserId(blankToNull(operator));
        record.setLitFlag(litigaFlag);
        record.setCreateDate(Date.from(
                businessDateService.businessDate(BusinessDateConstants.CASE_TYPE_ONE)
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant()));
        bdLitigaRecordRepository.save(record);
    }

    private void insertMiddleLitegation(CaseSumNew caseSum) {
        if (!StringUtils.hasText(caseSum.getContractNo())) {
            return;
        }
        Long seqNo = jdbcTemplate.queryForObject("select SEQ_MIDDLELITEGATION.NEXTVAL from dual",
                new MapSqlParameterSource(), Long.class);
        if (seqNo == null) {
            throw new WcsException("FLAG_MIDDLE_SEQ_ERROR", "生成诉讼中间表流水号失败");
        }
        BigDecimal petitionAmount = resolvePetitionAmount(caseSum);
        LocalDate bizDate = businessDateService.businessDate(BusinessDateConstants.CASE_TYPE_ONE);
        LocalDateTime now = LocalDateTime.now();
        jdbcTemplate.update("""
                insert into BD_MIDDLELITEGATION (
                    SEQNO, CONTRACTNO, BPROLE, PETITIONAMOUNT, REQUESTTYPE,
                    REQUESTDATE, REQUESTIME, REQUESTUSERID, REQEUSTUSERNAME,
                    REQUESTSTATUS, MESSAGE, SEND_STATUS
                ) values (
                    :seqNo, :contractNo, :bprole, :petitionAmount, :requestType,
                    :requestDate, :requestTime, :requestUserId, :requestUserName,
                    :requestStatus, :message, :sendStatus
                )
                """, new MapSqlParameterSource()
                .addValue("seqNo", seqNo)
                .addValue("contractNo", caseSum.getContractNo())
                .addValue("bprole", "00003")
                .addValue("petitionAmount", petitionAmount)
                .addValue("requestType", "O")
                .addValue("requestDate", bizDate.format(REQUEST_DATE_FMT))
                .addValue("requestTime", now.format(REQUEST_TIME_FMT))
                .addValue("requestUserId", "WCS")
                .addValue("requestUserName", "WCS")
                .addValue("requestStatus", "2")
                .addValue("message", "")
                .addValue("sendStatus", "N"));
    }

    private void deleteMiddleLitegation(CaseSumNew caseSum) {
        if (!StringUtils.hasText(caseSum.getContractNo())) {
            return;
        }
        LocalDate bizDate = businessDateService.businessDate(BusinessDateConstants.CASE_TYPE_ONE);
        jdbcTemplate.update("""
                delete from BD_MIDDLELITEGATION
                 where CONTRACTNO = :contractNo
                   and REQUESTDATE = :requestDate
                """, new MapSqlParameterSource()
                .addValue("contractNo", caseSum.getContractNo())
                .addValue("requestDate", bizDate.format(REQUEST_DATE_FMT)));
    }

    private BigDecimal resolvePetitionAmount(CaseSumNew caseSum) {
        BigDecimal arbitrationMoney = null;
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                select pld.arbitration_money as arbitrationMoney
                  from pm_litiga_detail pld
                 where pld.case_id = :caseId
                """, new MapSqlParameterSource().addValue("caseId", caseSum.getCaseId()));
        if (!rows.isEmpty()) {
            arbitrationMoney = toBigDecimal(rawValue(rows.get(0), "arbitrationMoney"));
        }
        BigDecimal source = arbitrationMoney != null ? arbitrationMoney : caseSum.getResidueTotalAmt();
        if (source == null) {
            source = BigDecimal.ZERO;
        }
        return source.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 对齐旧 TaskHelper.reAssignPosition：
     * 外包诉讼标识变化后，重置 PRE_OUTSOC 最新未关闭任务的岗位。
     */
    private void reAssignPosition(CaseSumNew caseSum) {
        if (!StringUtils.hasText(caseSum.getCaseId())
                || !StringUtils.hasText(caseSum.getRegionCde())
                || !StringUtils.hasText(caseSum.getOutsourceLitigaFlag())) {
            return;
        }
        RuTask ruTask = ruTaskRepository.findByCaseIdOrderByCreateTimeDesc(caseSum.getCaseId()).stream()
                .filter(item -> OUTSOURCE_TASK_CATEGORY.equals(item.getTaskCategoryId()))
                .filter(item -> item.getClosedTime() == null)
                .findFirst()
                .orElse(null);
        if (ruTask == null) {
            return;
        }
        TaskCategory taskCategory = taskCategoryRepository.findById(OUTSOURCE_TASK_CATEGORY).orElse(null);
        if (taskCategory == null || !StringUtils.hasText(taskCategory.getCaseTypeId())) {
            return;
        }
        List<CsUserArea> mappings = csUserAreaRepository
                .findByIdTypeAndIdOutsourceLitigaFlagAndIdAreaCodeAndIdTaskCategoryOrderByIdPositionId(
                        "N",
                        caseSum.getOutsourceLitigaFlag(),
                        caseSum.getRegionCde(),
                        taskCategory.getCaseTypeId());
        if (mappings.isEmpty()) {
            return;
        }
        String targetPositionId = blankToNull(mappings.get(0).getId().getPositionId());
        String sourcePositionId = blankToNull(ruTask.getPositionId());
        if (!StringUtils.hasText(targetPositionId) || Objects.equals(targetPositionId, sourcePositionId)) {
            return;
        }
        // 对齐旧转派语义：改岗位并清空处理人，由系统接管后续分配。
        ruTask.setPositionId(targetPositionId);
        ruTask.setUserId(null);
        ruTask.setFollowUpPs(null);
        ruTask.setLastUpdateTime(
                Timestamp.valueOf(businessDateService.businessDateTime(BusinessDateConstants.CASE_TYPE_ONE)));
        ruTask.setHandler("SYSTEM");
        ruTaskRepository.save(ruTask);
    }

    private boolean canEditLitigaFlag(String positionId) {
        if (!StringUtils.hasText(positionId)) {
            return false;
        }
        // 统一走系统参数查询服务（含回退与缓存），避免散落 SQL。
        String values = systemParamLookupService.getParamValue(FLAG_MAINTAIN_PARAM);
        if (!StringUtils.hasText(values)) {
            return false;
        }
        for (String item : values.split(",")) {
            if (positionId.equals(item == null ? null : item.trim())) {
                return true;
            }
        }
        return false;
    }

    private List<FlagOptionDto> loadCollectionFlagOptions(String flagType) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                select FLAG_ID as value, FLAG_DESC as label
                  from CT_COLLECTION_FLAG
                 where FLAG_TYPE = :flagType
                """, new MapSqlParameterSource().addValue("flagType", flagType));
        return toOptions(rows, "value", "label");
    }

    private List<FlagOptionDto> loadFraudOptions() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                select FRAUD_ID as value, FRAUD_NAME as label
                  from CT_FRAUD
                 where ORDER_ID is not null
                 order by ORDER_ID asc
                """, new MapSqlParameterSource());
        return toOptions(rows, "value", "label");
    }

    private List<FlagOptionDto> loadClientGroupOptions() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                select CLIENT_GROUP_ID as value, CLIENT_GROUP_NAME as label
                  from CT_SENSITIVE_CLIENT_GROUP
                """, new MapSqlParameterSource());
        return toOptions(rows, "value", "label");
    }

    private List<FlagOptionDto> toOptions(List<Map<String, Object>> rows, String valueKey, String labelKey) {
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        List<FlagOptionDto> options = new ArrayList<>(rows.size());
        for (Map<String, Object> row : rows) {
            String value = asString(rawValue(row, valueKey));
            if (!StringUtils.hasText(value)) {
                continue;
            }
            options.add(new FlagOptionDto(value, asString(rawValue(row, labelKey))));
        }
        return options;
    }

    private List<String> splitCodes(String codes) {
        String normalized = blankToNull(codes);
        if (normalized == null) {
            return List.of();
        }
        List<String> result = new ArrayList<>();
        for (String part : normalized.split(",")) {
            String code = blankToNull(part);
            if (code != null) {
                result.add(code);
            }
        }
        return result;
    }

    private String joinCodes(List<String> codes) {
        if (codes == null || codes.isEmpty()) {
            return null;
        }
        LinkedHashMap<String, String> dedup = new LinkedHashMap<>();
        for (String code : codes) {
            String normalized = blankToNull(code);
            if (normalized != null) {
                dedup.put(normalized, normalized);
            }
        }
        return dedup.isEmpty() ? null : dedup.values().stream().collect(Collectors.joining(","));
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        if (value instanceof Number number) {
            return BigDecimal.valueOf(number.doubleValue());
        }
        String text = blankToNull(String.valueOf(value));
        if (text == null) {
            return null;
        }
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private Object rawValue(Map<String, Object> row, String key) {
        if (row == null || key == null) {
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

    private String blankToNull(String value) {
        return WcsStrings.blankToNull(value);
    }

    private String asString(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value).trim();
        return text.isEmpty() ? null : text;
    }

    private boolean bool(Boolean value) {
        return Boolean.TRUE.equals(value);
    }

    private boolean bool(String ynValue) {
        String normalized = blankToNull(ynValue);
        return normalized != null && TRUE_SET.contains(normalized.toUpperCase(Locale.ROOT));
    }

    private String yn(String value) {
        return bool(value) ? "Y" : "N";
    }
}
