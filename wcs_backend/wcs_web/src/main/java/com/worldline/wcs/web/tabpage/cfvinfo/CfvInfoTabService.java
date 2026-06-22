package com.worldline.wcs.web.tabpage.cfvinfo;

import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.field.CfvRecord;
import com.worldline.wcs.base.jpa.field.CfvRecordRepository;
import com.worldline.wcs.base.jpa.field.CfvResult;
import com.worldline.wcs.base.jpa.field.CfvResultRepository;
import com.worldline.wcs.base.jpa.system.User;
import com.worldline.wcs.base.jpa.system.UserRepository;
import com.worldline.wcs.base.jpa.task.RuTask;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.util.WcsValidation;
import com.worldline.wcs.base.util.WcsStrings;
import com.worldline.wcs.web.tabpage.cfvinfo.CfvInfoTabDto.CfvInfoFormDto;
import com.worldline.wcs.web.tabpage.cfvinfo.CfvInfoTabDto.CfvInfoOptionItemDto;
import com.worldline.wcs.web.tabpage.cfvinfo.CfvInfoTabDto.CfvInfoRecordDto;
import com.worldline.wcs.web.tabpage.cfvinfo.CfvInfoTabDto.CfvInfoSummaryDto;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CfvInfoTabService {

    private static final String TASK_CATEGORY_CFV_FIELD = "CFV_FIELD";
    private static final String TASK_CATEGORY_SME_CFV_FIELD = "SME_CFV_FI";
    private static final String DUPLICATE_RECORD_MESSAGE = "已经存在相同（时间，地点）的家访记录！";
    private static final String NO_CFV_TASK_MESSAGE = "该案件没有实地任务，没有实地的相关信息。";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final CaseSumNewRepository caseSumNewRepository;
    private final CfvResultRepository cfvResultRepository;
    private final CfvRecordRepository cfvRecordRepository;
    private final RuTaskRepository ruTaskRepository;
    private final UserRepository userRepository;
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public CfvInfoTabService(
            CaseSumNewRepository caseSumNewRepository,
            CfvResultRepository cfvResultRepository,
            CfvRecordRepository cfvRecordRepository,
            RuTaskRepository ruTaskRepository,
            UserRepository userRepository,
            NamedParameterJdbcTemplate jdbcTemplate) {
        this.caseSumNewRepository = caseSumNewRepository;
        this.cfvResultRepository = cfvResultRepository;
        this.cfvRecordRepository = cfvRecordRepository;
        this.ruTaskRepository = ruTaskRepository;
        this.userRepository = userRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public CfvInfoTabDto detail(
            String userId,
            String positionId,
            String caseId,
            String taskId,
            String taskCategoryId) {
        return buildDetail(userId, WcsValidation.requireText(caseId, "CFV_INFO_BAD_REQUEST", "caseId 不能为空"));
    }

    @Transactional
    public CfvInfoTabDto save(
            String userId,
            String positionId,
            String taskId,
            String taskCategoryId,
            CfvInfoSaveRequest request) {
        String operator = WcsValidation.requireText(userId, "CFV_INFO_BAD_REQUEST", "X-User-Id 不能为空");
        String caseId = WcsValidation.requireText(request == null ? null : request.getCaseId(), "CFV_INFO_BAD_REQUEST", "caseId 不能为空");
        CfvContext context = loadContext(caseId);
        ensureEditable(operator, context.result());

        CfvResult result = context.result();
        result.setOdAmountWhenAlloc(request.getOdAmountWhenAlloc());
        result.setOdDaysWhenAlloc(request.getOdDaysWhenAlloc());
        result.setCustMobileVerifyRslt(WcsStrings.blankToNull(request.getCustMobileVerifyRslt()));
        result.setCustHmPhoneVerifyRslt(WcsStrings.blankToNull(request.getCustHmPhoneVerifyRslt()));
        result.setCustWkPhoneVerifyRslt(WcsStrings.blankToNull(request.getCustWkPhoneVerifyRslt()));
        result.setCoAplcMobileVerifyRslt(WcsStrings.blankToNull(request.getCoAplcMobileVerifyRslt()));
        result.setCoAplcHmPhoneVerifyRslt(WcsStrings.blankToNull(request.getCoAplcHmPhoneVerifyRslt()));
        result.setCoAplcWkPhoneVerifyRslt(WcsStrings.blankToNull(request.getCoAplcWkPhoneVerifyRslt()));
        result.setGuarantorMobileVerifyRslt(WcsStrings.blankToNull(request.getGuarantorMobileVerifyRslt()));
        result.setGuarantorHmPhoneVerifyRslt(WcsStrings.blankToNull(request.getGuarantorHmPhoneVerifyRslt()));
        result.setGuarantorWkPhoneVerifyRslt(WcsStrings.blankToNull(request.getGuarantorWkPhoneVerifyRslt()));
        result.setParentMobileVerifyRslt(WcsStrings.blankToNull(request.getParentMobileVerifyRslt()));
        result.setParentHmPhoneVerifyRslt(WcsStrings.blankToNull(request.getParentHmPhoneVerifyRslt()));
        result.setParentWkPhoneVerifyRslt(WcsStrings.blankToNull(request.getParentWkPhoneVerifyRslt()));
        result.setOtherMobilesVerifyRslt(WcsStrings.blankToNull(request.getOtherMobilesVerifyRslt()));
        result.setOtherHmPhoneVerifyRslt(WcsStrings.blankToNull(request.getOtherHmPhoneVerifyRslt()));
        result.setOtherWkPhoneVerifyRslt(WcsStrings.blankToNull(request.getOtherWkPhoneVerifyRslt()));
        result.setAddtnlStatusOnGmap(WcsStrings.blankToNull(request.getAddtnlStatusOnGmap()));
        result.setCustAddrConfirmedOnPhone(WcsStrings.blankToNull(request.getCustAddrConfirmedOnPhone()));
        result.setCustAddrConfirmedOnCfv(WcsStrings.blankToNull(request.getCustAddrConfirmedOnCfv()));
        result.setCustLivesInTheAddr(WcsStrings.blankToNull(request.getCustLivesInTheAddr()));
        result.setMetCustAtTheAddr(WcsStrings.blankToNull(request.getMetCustAtTheAddr()));
        result.setCustLivedInTheAddr(WcsStrings.blankToNull(request.getCustLivedInTheAddr()));
        result.setAplcWkAddrConfirmedOnCfv(WcsStrings.blankToNull(request.getAplcWkAddrConfirmedOnCfv()));
        result.setCoAplcWkAddrCfmOnCfv(WcsStrings.blankToNull(request.getCoAplcWkAddrCfmOnCfv()));
        result.setAplcParentHmAddrCollected(WcsStrings.blankToNull(request.getAplcParentHmAddrCollected()));
        result.setAplcParentWkAddrCollected(WcsStrings.blankToNull(request.getAplcParentWkAddrCollected()));
        result.setCoAplcParentHmAddrClct(WcsStrings.blankToNull(request.getCoAplcParentHmAddrClct()));
        result.setCoAplcParentWkAddrClct(WcsStrings.blankToNull(request.getCoAplcParentWkAddrClct()));
        result.setGuarantorHmAddrConfirmed(WcsStrings.blankToNull(request.getGuarantorHmAddrConfirmed()));
        result.setGuarantorWkAddrConfirmed(WcsStrings.blankToNull(request.getGuarantorWkAddrConfirmed()));
        result.setGuarantorContacted(WcsStrings.blankToNull(request.getGuarantorContacted()));
        result.setOtherContactsHmAddrClct(WcsStrings.blankToNull(request.getOtherContactsHmAddrClct()));
        result.setOtherContactsWkAddrClct(WcsStrings.blankToNull(request.getOtherContactsWkAddrClct()));
        result.setAddrOtherInfo(WcsStrings.blankToNull(request.getAddrOtherInfo()));
        result.setMaritalStatus(WcsStrings.blankToNull(request.getMaritalStatus()));
        result.setPeopleInFamily(request.getPeopleInFamily());
        result.setCustomerSituation(WcsStrings.blankToNull(request.getCustomerSituation()));
        result.setAplcSalary(request.getAplcSalary());
        result.setCoAplcSalary(request.getCoAplcSalary());
        result.setHousingStatus(WcsStrings.blankToNull(request.getHousingStatus()));
        result.setMonthlyOutgo4OtherLoan(request.getMonthlyOutgo4OtherLoan());
        result.setMonthlyAvaiIncome(request.getMonthlyAvaiIncome());
        result.setMonthlyOutgo4Gsafc(request.getMonthlyOutgo4Gsafc());
        result.setCustType4PhPtp(WcsStrings.blankToNull(request.getCustType4PhPtp()));
        result.setCustPtpOnPhone(WcsStrings.blankToNull(request.getCustPtpOnPhone()));
        result.setCustType4CfvPtp(WcsStrings.blankToNull(request.getCustType4CfvPtp()));
        result.setCustPtpOnCfv(WcsStrings.blankToNull(request.getCustPtpOnCfv()));
        result.setCustRefusedToPay(WcsStrings.blankToNull(request.getCustRefusedToPay()));
        result.setPtpDueDate(parseDate(request.getPtpDueDate()));
        result.setPtpAmount(request.getPtpAmount());
        result.setCarAtHmAddr(WcsStrings.blankToNull(request.getCarAtHmAddr()));
        result.setCarAtWkAddr(WcsStrings.blankToNull(request.getCarAtWkAddr()));
        result.setCarIsInHandOfDebtor(WcsStrings.blankToNull(request.getCarIsInHandOfDebtor()));
        result.setCarSituation(WcsStrings.blankToNull(request.getCarSituation()));
        result.setDays3rdPartyCtrlCar(request.getDays3rdPartyCtrlCar());
        result.setCfvLocatedCar(WcsStrings.blankToNull(request.getCfvLocatedCar()));
        result.setCfvCfmStickGps(WcsStrings.blankToNull(request.getCfvCfmStickGps()));
        result.setCfvConfirmedCarLctn(WcsStrings.blankToNull(request.getCfvConfirmedCarLctn()));
        result.setCfvConfirmedCarKcode(WcsStrings.blankToNull(request.getCfvConfirmedCarKcode()));
        result.setTimeLocatedCar(parseDateTime(request.getTimeLocatedCar()));
        result.setCustCarEvaluation(WcsStrings.blankToNull(request.getCustCarEvaluation()));
        result.setCfvCarEvaluation(WcsStrings.blankToNull(request.getCfvCarEvaluation()));
        result.setCustReasonOfNotPay(WcsStrings.blankToNull(request.getCustReasonOfNotPay()));
        result.setCfvReasonOfNotPay(WcsStrings.blankToNull(request.getCfvReasonOfNotPay()));
        result.setDetailOfNotPay(WcsStrings.blankToNull(request.getDetailOfNotPay()));
        result.setSignedAgrChgJrdtn(WcsStrings.blankToNull(request.getSignedAgrChgJrdtn()));
        result.setFraudFlag(WcsStrings.blankToNull(request.getFraudFlag()));
        result.setFraudType(WcsStrings.blankToNull(request.getFraudType()));
        result.setFraudObjects(joinCodes(request.getFraudObjects()));
        result.setBorrowerWkUnitFake(WcsStrings.blankToNull(request.getBorrowerWkUnitFake()));
        result.setFakeAddrInAplcnForm(WcsStrings.blankToNull(request.getFakeAddrInAplcnForm()));
        result.setConfidenceLevel(WcsStrings.blankToNull(request.getConfidenceLevel()));
        result.setEmergencyLevel(WcsStrings.blankToNull(request.getEmergencyLevel()));
        result.setUpdateDate(new Date());
        result.setUpdatePerson(operator);
        cfvResultRepository.save(result);

        return buildDetail(operator, caseId);
    }

    @Transactional
    public CfvInfoRecordDto createRecord(String userId, CfvInfoRecordSaveRequest request) {
        String operator = WcsValidation.requireText(userId, "CFV_INFO_BAD_REQUEST", "X-User-Id 不能为空");
        String caseId = WcsValidation.requireText(request == null ? null : request.getCaseId(), "CFV_INFO_BAD_REQUEST", "caseId 不能为空");
        CfvContext context = loadContext(caseId);
        ensureEditable(operator, context.result());

        Date visitDate = parseRequiredDateTime(request.getVisitDate(), "visitDate 不能为空");
        String visitType = WcsValidation.requireText(request.getVisitType(), "CFV_INFO_BAD_REQUEST", "visitType 不能为空");
        if (cfvRecordRepository.existsByCaseIdAndCfvUserIdAndVisitDateAndVisitType(caseId, operator, visitDate, visitType)) {
            throw new WcsException("CFV_RECORD_DUPLICATE", DUPLICATE_RECORD_MESSAGE);
        }

        CfvRecord record = new CfvRecord();
        record.setCfvRecordId(UUID.randomUUID().toString().replace("-", ""));
        record.setCaseId(caseId);
        record.setCfvUserId(operator);
        applyRecord(record, request, visitDate, visitType);
        cfvRecordRepository.save(record);
        return toRecordDto(record, buildOptions());
    }

    @Transactional
    public CfvInfoRecordDto updateRecord(String userId, String cfvRecordId, CfvInfoRecordSaveRequest request) {
        String operator = WcsValidation.requireText(userId, "CFV_INFO_BAD_REQUEST", "X-User-Id 不能为空");
        String caseId = WcsValidation.requireText(request == null ? null : request.getCaseId(), "CFV_INFO_BAD_REQUEST", "caseId 不能为空");
        CfvContext context = loadContext(caseId);
        ensureEditable(operator, context.result());

        CfvRecord record = cfvRecordRepository.findById(WcsValidation.requireText(cfvRecordId, "CFV_INFO_BAD_REQUEST", "cfvRecordId 不能为空"))
                .orElseThrow(() -> new WcsException("CFV_RECORD_NOT_FOUND", "家访记录不存在"));
        if (!Objects.equals(WcsStrings.blankToNull(record.getCaseId()), caseId)) {
            throw new WcsException("CFV_RECORD_BAD_REQUEST", "家访记录与案件不匹配");
        }

        Date visitDate = parseRequiredDateTime(request.getVisitDate(), "visitDate 不能为空");
        String visitType = WcsValidation.requireText(request.getVisitType(), "CFV_INFO_BAD_REQUEST", "visitType 不能为空");
        if (cfvRecordRepository.existsDuplicateForUpdate(caseId, operator, visitDate, visitType, record.getCfvRecordId())) {
            throw new WcsException("CFV_RECORD_DUPLICATE", DUPLICATE_RECORD_MESSAGE);
        }

        record.setCfvUserId(operator);
        applyRecord(record, request, visitDate, visitType);
        cfvRecordRepository.save(record);
        return toRecordDto(record, buildOptions());
    }

    @Transactional
    public void deleteRecord(String userId, String caseId, String cfvRecordId) {
        String operator = WcsValidation.requireText(userId, "CFV_INFO_BAD_REQUEST", "X-User-Id 不能为空");
        String normalizedCaseId = WcsValidation.requireText(caseId, "CFV_INFO_BAD_REQUEST", "caseId 不能为空");
        CfvContext context = loadContext(normalizedCaseId);
        ensureEditable(operator, context.result());

        CfvRecord record = cfvRecordRepository.findById(WcsValidation.requireText(cfvRecordId, "CFV_INFO_BAD_REQUEST", "cfvRecordId 不能为空"))
                .orElseThrow(() -> new WcsException("CFV_RECORD_NOT_FOUND", "家访记录不存在"));
        if (!Objects.equals(WcsStrings.blankToNull(record.getCaseId()), normalizedCaseId)) {
            throw new WcsException("CFV_RECORD_BAD_REQUEST", "家访记录与案件不匹配");
        }
        cfvRecordRepository.delete(record);
    }

    private void applyRecord(CfvRecord record, CfvInfoRecordSaveRequest request, Date visitDate, String visitType) {
        record.setContactedBfVisit(WcsValidation.requireText(request.getContactedBfVisit(), "CFV_INFO_BAD_REQUEST", "contactedBfVisit 不能为空"));
        record.setVisitDate(visitDate);
        record.setVisitType(visitType);
        record.setOdAmountWhenVisit(request.getOdAmountWhenVisit());
        record.setNextAction(WcsValidation.requireText(request.getNextAction(), "CFV_INFO_BAD_REQUEST", "nextAction 不能为空"));
        record.setDetailOfNextAction(WcsStrings.blankToNull(request.getDetailOfNextAction()));
        record.setNextReviewDate(parseRequiredDate(request.getNextReviewDate(), "nextReviewDate 不能为空"));
    }

    private CfvInfoTabDto buildDetail(String userId, String caseId) {
        CfvContext context = loadContext(caseId);
        Map<String, List<CfvInfoOptionItemDto>> options = buildOptions();
        String normalizedUserId = WcsStrings.blankToNull(userId);
        boolean readonly = !Objects.equals(WcsStrings.blankToNull(context.result().getCfvUserId()), normalizedUserId);
        List<CfvInfoRecordDto> records = loadRecords(context.result(), options);
        return new CfvInfoTabDto(
                readonly,
                context.latestTask() == null ? NO_CFV_TASK_MESSAGE : null,
                new CfvInfoSummaryDto(
                        findUserName(context.result().getCfvUserId()),
                        loadBorrowerName(context.caseSum()),
                        WcsStrings.blankToNull(context.caseSum().getContractNo()),
                        existsRole(context.caseSum().getContractId(), "00004"),
                        existsRole(context.caseSum().getContractId(), "00005"),
                        formatDateTime(context.latestTask() == null ? null : context.latestTask().getCreateTime())),
                toFormDto(context.result()),
                options,
                records);
    }

    private CfvContext loadContext(String caseId) {
        CaseSumNew caseSum = caseSumNewRepository.findById(caseId)
                .orElseThrow(() -> new WcsException("CFV_CASE_NOT_FOUND", "案件不存在"));
        RuTask latestTask = findLatestCfvTask(caseId).orElse(null);
        CfvResult result = prepareResult(caseSum, latestTask);
        return new CfvContext(caseSum, result, latestTask);
    }

    private CfvResult prepareResult(CaseSumNew caseSum, RuTask latestTask) {
        CfvResult result = cfvResultRepository.findById(caseSum.getCaseId()).orElse(null);
        boolean changed = false;
        if (result == null) {
            result = new CfvResult();
            result.setCaseId(caseSum.getCaseId());
            if (caseSum.getTotalOdAmt() != null) {
                result.setOdAmountWhenAlloc(caseSum.getTotalOdAmt().doubleValue());
            }
            if (caseSum.getOverdueDD() != null) {
                result.setOdDaysWhenAlloc(caseSum.getOverdueDD());
            }
            Double rentalAmt = loadCurrentRentalAmount(caseSum.getContractId(), caseSum.getCurrRentalId());
            if (rentalAmt != null) {
                result.setMonthlyOutgo4Gsafc(rentalAmt);
            }
            changed = true;
        }
        String latestUserId = latestTask == null ? null : WcsStrings.blankToNull(latestTask.getUserId());
        if (!Objects.equals(WcsStrings.blankToNull(result.getCfvUserId()), latestUserId)) {
            result.setCfvUserId(latestUserId);
            changed = true;
        }
        if (changed) {
            cfvResultRepository.save(result);
        }
        return result;
    }

    private Optional<RuTask> findLatestCfvTask(String caseId) {
        return ruTaskRepository.findByCaseIdOrderByCreateTimeDesc(caseId).stream()
                .filter(task -> Objects.equals(WcsStrings.blankToNull(task.getTaskCategoryId()), TASK_CATEGORY_CFV_FIELD)
                        || Objects.equals(WcsStrings.blankToNull(task.getTaskCategoryId()), TASK_CATEGORY_SME_CFV_FIELD))
                .findFirst();
    }

    private void ensureEditable(String userId, CfvResult result) {
        if (!Objects.equals(WcsStrings.blankToNull(result.getCfvUserId()), WcsStrings.blankToNull(userId))) {
            throw new WcsException("CFV_INFO_READONLY", "当前用户没有编辑实地信息的权限");
        }
    }

    private CfvInfoFormDto toFormDto(CfvResult result) {
        return new CfvInfoFormDto(
                result.getOdAmountWhenAlloc(),
                result.getOdDaysWhenAlloc(),
                result.getCustMobileVerifyRslt(),
                result.getCustHmPhoneVerifyRslt(),
                result.getCustWkPhoneVerifyRslt(),
                result.getCoAplcMobileVerifyRslt(),
                result.getCoAplcHmPhoneVerifyRslt(),
                result.getCoAplcWkPhoneVerifyRslt(),
                result.getGuarantorMobileVerifyRslt(),
                result.getGuarantorHmPhoneVerifyRslt(),
                result.getGuarantorWkPhoneVerifyRslt(),
                result.getParentMobileVerifyRslt(),
                result.getParentHmPhoneVerifyRslt(),
                result.getParentWkPhoneVerifyRslt(),
                result.getOtherMobilesVerifyRslt(),
                result.getOtherHmPhoneVerifyRslt(),
                result.getOtherWkPhoneVerifyRslt(),
                result.getAddtnlStatusOnGmap(),
                result.getCustAddrConfirmedOnPhone(),
                result.getCustAddrConfirmedOnCfv(),
                result.getCustLivesInTheAddr(),
                result.getMetCustAtTheAddr(),
                result.getCustLivedInTheAddr(),
                result.getAplcWkAddrConfirmedOnCfv(),
                result.getCoAplcWkAddrCfmOnCfv(),
                result.getAplcParentHmAddrCollected(),
                result.getAplcParentWkAddrCollected(),
                result.getCoAplcParentHmAddrClct(),
                result.getCoAplcParentWkAddrClct(),
                result.getGuarantorHmAddrConfirmed(),
                result.getGuarantorWkAddrConfirmed(),
                result.getGuarantorContacted(),
                result.getOtherContactsHmAddrClct(),
                result.getOtherContactsWkAddrClct(),
                result.getAddrOtherInfo(),
                result.getMaritalStatus(),
                result.getPeopleInFamily(),
                result.getCustomerSituation(),
                result.getAplcSalary(),
                result.getCoAplcSalary(),
                result.getHousingStatus(),
                result.getMonthlyOutgo4OtherLoan(),
                result.getMonthlyAvaiIncome(),
                result.getMonthlyOutgo4Gsafc(),
                result.getCustType4PhPtp(),
                result.getCustPtpOnPhone(),
                result.getCustType4CfvPtp(),
                result.getCustPtpOnCfv(),
                result.getCustRefusedToPay(),
                formatDate(result.getPtpDueDate()),
                result.getPtpAmount(),
                result.getCarAtHmAddr(),
                result.getCarAtWkAddr(),
                result.getCarIsInHandOfDebtor(),
                result.getCarSituation(),
                result.getDays3rdPartyCtrlCar(),
                result.getCfvLocatedCar(),
                result.getCfvCfmStickGps(),
                result.getCfvConfirmedCarLctn(),
                result.getCfvConfirmedCarKcode(),
                formatDateTime(result.getTimeLocatedCar()),
                result.getCustCarEvaluation(),
                result.getCfvCarEvaluation(),
                result.getCustReasonOfNotPay(),
                result.getCfvReasonOfNotPay(),
                result.getDetailOfNotPay(),
                result.getSignedAgrChgJrdtn(),
                result.getFraudFlag(),
                result.getFraudType(),
                splitCodes(result.getFraudObjects()),
                result.getBorrowerWkUnitFake(),
                result.getFakeAddrInAplcnForm(),
                result.getConfidenceLevel(),
                result.getEmergencyLevel());
    }

    private List<CfvInfoRecordDto> loadRecords(CfvResult result, Map<String, List<CfvInfoOptionItemDto>> options) {
        String caseId = WcsStrings.blankToNull(result.getCaseId());
        String cfvUserId = WcsStrings.blankToNull(result.getCfvUserId());
        if (caseId == null || cfvUserId == null) {
            return List.of();
        }
        return cfvRecordRepository.findByCaseIdAndCfvUserIdOrderByVisitDateDesc(caseId, cfvUserId).stream()
                .map(record -> toRecordDto(record, options))
                .toList();
    }

    private CfvInfoRecordDto toRecordDto(CfvRecord record, Map<String, List<CfvInfoOptionItemDto>> options) {
        return new CfvInfoRecordDto(
                WcsStrings.blankToNull(record.getCfvRecordId()),
                WcsStrings.blankToNull(record.getContactedBfVisit()),
                resolveLabel(options.get("commonMap0"), record.getContactedBfVisit()),
                formatDateTime(record.getVisitDate()),
                WcsStrings.blankToNull(record.getVisitType()),
                resolveLabel(options.get("visitAddrTypeMap"), record.getVisitType()),
                record.getOdAmountWhenVisit(),
                WcsStrings.blankToNull(record.getNextAction()),
                resolveLabel(options.get("cfvNextActionMap"), record.getNextAction()),
                WcsStrings.blankToNull(record.getDetailOfNextAction()),
                formatDate(record.getNextReviewDate()));
    }

    private Map<String, List<CfvInfoOptionItemDto>> buildOptions() {
        Map<String, List<CfvInfoOptionItemDto>> options = new LinkedHashMap<>();
        List<CfvInfoOptionItemDto> phoneVerifyMap0 = prependEmpty(options(
                "1", "拨打证实电话号码正确",
                "2", "拨打证实电话号码不正确",
                "3", "拨打电话不接",
                "4", "电话被设置拒接",
                "5", "未拨打电话",
                "6", "没有电话号码"));
        List<CfvInfoOptionItemDto> phoneVerifyMap1 = append(phoneVerifyMap0, option("7", "无共申人"));
        List<CfvInfoOptionItemDto> phoneVerifyMap2 = append(phoneVerifyMap0, option("8", "无担保人"));
        List<CfvInfoOptionItemDto> addrVerifyMap0 = prependEmpty(options(
                "1", "确认地址真实有效",
                "2", "地址虚假",
                "3", "地址填写不详细",
                "4", "地址失效",
                "5", "不确定地址真实性"));
        List<CfvInfoOptionItemDto> addrVerifyMap1 = append(addrVerifyMap0, option("6", "已离职"), option("7", "公司已倒闭"));
        List<CfvInfoOptionItemDto> addrVerifyMap2 = append(addrVerifyMap0, option("8", "无共申人"));
        List<CfvInfoOptionItemDto> addrVerifyMap3 = append(addrVerifyMap1, option("8", "无共申人"));
        List<CfvInfoOptionItemDto> addrVerifyMap4 = append(addrVerifyMap0, option("9", "无担保人"));
        List<CfvInfoOptionItemDto> addrVerifyMap5 = append(addrVerifyMap1, option("9", "无担保人"));
        List<CfvInfoOptionItemDto> commonMap0 = prependEmpty(options("Y", "Y", "N", "N"));
        List<CfvInfoOptionItemDto> commonMap1 = append(commonMap0, option("DONT_KNOW", "无法得知"));
        List<CfvInfoOptionItemDto> commonMap2 = append(commonMap0, option("NO_GUARANTOR", "无担保人"));
        List<CfvInfoOptionItemDto> addrSureMap = prependEmpty(options("Y", "Y", "N", "N"));
        List<CfvInfoOptionItemDto> livingAddrMap = prependEmpty(options(
                "1", "住在此地",
                "2", "不住此地",
                "3", "住在新地址",
                "4", "无法确认"));
        List<CfvInfoOptionItemDto> meetingStatusMap = prependEmpty(options(
                "1", "见到借款人",
                "2", "见到所有合同当事人",
                "3", "无法见到任何人",
                "4", "见到借款人父母及家人",
                "5", "见到借款人的同事朋友及邻居",
                "6", "见到共申人",
                "7", "见到担保人"));
        List<CfvInfoOptionItemDto> maritalStatusMap = prependEmpty(options(
                "1", "已婚",
                "2", "未婚",
                "3", "已离异",
                "4", "丧偶"));
        List<CfvInfoOptionItemDto> customerStatusMap = prependEmpty(options(
                "1", "无异常",
                "2", "失联",
                "3", "涉案",
                "4", "逃跑",
                "5", "死亡",
                "6", "其他"));
        List<CfvInfoOptionItemDto> housingStatusMap = prependEmpty(options(
                "1", "自有房（无贷款）",
                "2", "按揭自有房",
                "3", "租房",
                "4", "住父母家",
                "5", "自建房",
                "6", "其他"));
        List<CfvInfoOptionItemDto> customerTypeMap = prependEmpty(options(
                "1", "客户",
                "2", "担保人",
                "3", "共申人",
                "4", "父母",
                "5", "其他"));
        List<CfvInfoOptionItemDto> carStatusMap = prependEmpty(options(
                "1", "无异常",
                "2", "保险事故",
                "3", "第三方控制",
                "4", "失踪",
                "5", "代购"));
        List<CfvInfoOptionItemDto> carEvalMarkMap = prependEmpty(options(
                "1", "1",
                "2", "2",
                "3", "3"));
        List<CfvInfoOptionItemDto> reasonNotPayMap = prependEmpty(options(
                "1", "欺诈",
                "2", "现金流问题",
                "3", "车被第三方控制",
                "4", "涉案",
                "5", "欠高利贷",
                "6", "忘记还款",
                "7", "车辆质量问题",
                "8", "客户失联",
                "9", "车辆事故",
                "10", "其他"));
        List<CfvInfoOptionItemDto> fraudTypeMap = prependEmpty(options(
                "1", "身份盗用",
                "2", "虚假交易",
                "3", "抵押欺诈",
                "4", "虚假抵押",
                "5", "虚假签名",
                "6", "欺诈购买意图",
                "7", "代购",
                "8", "虚假证明材料",
                "9", "其他"));
        List<CfvInfoOptionItemDto> fraudObjMap = options(
                "1", "客户",
                "2", "经销商",
                "3", "FA FC",
                "4", "销售人员",
                "5", "第三方中介");
        List<CfvInfoOptionItemDto> confidenceLvlMap = prependEmpty(options(
                "1", "高",
                "2", "中",
                "3", "低"));
        List<CfvInfoOptionItemDto> emergencyLvlMap = prependEmpty(options(
                "1", "极高",
                "2", "高",
                "3", "中",
                "4", "低"));
        List<CfvInfoOptionItemDto> visitAddrTypeMap = prependEmpty(options(
                "1", "申请人家庭住址",
                "2", "申请人工作单位",
                "3", "共申人家庭住址",
                "4", "共申人工作单位",
                "5", "担保人家庭住址",
                "6", "担保人工作单位",
                "7", "申请人父母家庭住址",
                "8", "申请人父母工作单位",
                "9", "共申人父母家庭住址",
                "10", "共申人父母工作单位"));
        List<CfvInfoOptionItemDto> cfvNextActionMap = prependEmpty(options(
                "1", "转OCA",
                "2", "转ORA",
                "3", "转诉讼或仲裁",
                "4", "继续实地催收",
                "5", "其他"));

        options.put("phoneVerifyMap0", phoneVerifyMap0);
        options.put("phoneVerifyMap1", phoneVerifyMap1);
        options.put("phoneVerifyMap2", phoneVerifyMap2);
        options.put("addrVerifyMap0", addrVerifyMap0);
        options.put("addrVerifyMap1", addrVerifyMap1);
        options.put("addrVerifyMap2", addrVerifyMap2);
        options.put("addrVerifyMap3", addrVerifyMap3);
        options.put("addrVerifyMap4", addrVerifyMap4);
        options.put("addrVerifyMap5", addrVerifyMap5);
        options.put("commonMap0", commonMap0);
        options.put("commonMap1", commonMap1);
        options.put("commonMap2", commonMap2);
        options.put("addrSureMap", addrSureMap);
        options.put("livingAddrMap", livingAddrMap);
        options.put("meetingStatusMap", meetingStatusMap);
        options.put("maritalStatusMap", maritalStatusMap);
        options.put("customerStatusMap", customerStatusMap);
        options.put("housingStatusMap", housingStatusMap);
        options.put("customerTypeMap", customerTypeMap);
        options.put("carStatusMap", carStatusMap);
        options.put("carEvalMarkMap", carEvalMarkMap);
        options.put("reasonNotPayMap", reasonNotPayMap);
        options.put("fraudTypeMap", fraudTypeMap);
        options.put("fraudObjMap", fraudObjMap);
        options.put("confidenceLvlMap", confidenceLvlMap);
        options.put("emergencyLvlMap", emergencyLvlMap);
        options.put("visitAddrTypeMap", visitAddrTypeMap);
        options.put("cfvNextActionMap", cfvNextActionMap);
        return options;
    }

    private List<CfvInfoOptionItemDto> options(String... values) {
        List<CfvInfoOptionItemDto> items = new ArrayList<>();
        for (int index = 0; index + 1 < values.length; index += 2) {
            items.add(option(values[index], values[index + 1]));
        }
        return items;
    }

    private CfvInfoOptionItemDto option(String value, String label) {
        return new CfvInfoOptionItemDto(value, label);
    }

    private List<CfvInfoOptionItemDto> prependEmpty(List<CfvInfoOptionItemDto> items) {
        List<CfvInfoOptionItemDto> result = new ArrayList<>();
        result.add(option("", "请选择..."));
        result.addAll(items);
        return result;
    }

    private List<CfvInfoOptionItemDto> append(List<CfvInfoOptionItemDto> base, CfvInfoOptionItemDto... extra) {
        List<CfvInfoOptionItemDto> result = new ArrayList<>(base);
        for (CfvInfoOptionItemDto item : extra) {
            result.add(item);
        }
        return result;
    }

    private String resolveLabel(List<CfvInfoOptionItemDto> options, String value) {
        String normalized = WcsStrings.blankToNull(value);
        if (normalized == null || options == null) {
            return null;
        }
        return options.stream()
                .filter(item -> Objects.equals(normalized, WcsStrings.blankToNull(item.value())))
                .map(CfvInfoOptionItemDto::label)
                .findFirst()
                .orElse(normalized);
    }

    private boolean existsRole(Long contractId, String roleCode) {
        if (contractId == null) {
            return false;
        }
        Long count = jdbcTemplate.queryForObject("""
                select count(1)
                  from bp_main bp
                  join bp_role br on bp.business_partner_id = br.business_partner_id
                  join contract_bp cb on bp.business_partner_id = cb.business_partner_id
                  join bp_individual bi on bp.business_partner_id = bi.business_partner_id
                 where cb.contract_id = :contractId
                   and br.role_cde = :roleCode
                """, new MapSqlParameterSource()
                .addValue("contractId", contractId)
                .addValue("roleCode", roleCode), Long.class);
        return count != null && count > 0;
    }

    private String loadBorrowerName(CaseSumNew caseSum) {
        String name = querySingleString("""
                select BUSINESS_PARTNER_NME
                  from BP_MAIN
                 where BUSINESS_PARTNER_ID = :businessPartnerId
                """, new MapSqlParameterSource().addValue("businessPartnerId", caseSum.getBusinessPartnerId()));
        if (name != null) {
            return name;
        }
        return WcsStrings.blankToNull(caseSum.getBusinessPartnerName());
    }

    private Double loadCurrentRentalAmount(Long contractId, Integer currRentalId) {
        if (contractId == null || currRentalId == null) {
            return null;
        }
        BigDecimal value = jdbcTemplate.query("""
                select RENTAL_AMT
                  from REPAYMENT_PLAN
                 where CONTRACT_ID = :contractId
                   and RENTAL_ID = :rentalId
                """, new MapSqlParameterSource()
                .addValue("contractId", contractId)
                .addValue("rentalId", currRentalId), rs -> rs.next() ? rs.getBigDecimal(1) : null);
        return value == null ? null : value.doubleValue();
    }

    private String findUserName(String userId) {
        String normalizedUserId = WcsStrings.blankToNull(userId);
        if (normalizedUserId == null) {
            return null;
        }
        return userRepository.findById(normalizedUserId)
                .map(this::displayUserName)
                .orElse(null);
    }

    private String displayUserName(User user) {
        return WcsStrings.firstNonBlank(user.getUserNameCn(), user.getUserNameEn(), user.getUserId());
    }

    private String querySingleString(String sql, MapSqlParameterSource params) {
        try {
            return WcsStrings.blankToNull(jdbcTemplate.queryForObject(sql, params, String.class));
        } catch (EmptyResultDataAccessException ex) {
            return null;
        }
    }

    private Date parseRequiredDate(String value, String message) {
        String normalized = WcsValidation.requireText(value, "CFV_INFO_BAD_REQUEST", message);
        return parseDate(normalized);
    }

    private Date parseRequiredDateTime(String value, String message) {
        String normalized = WcsValidation.requireText(value, "CFV_INFO_BAD_REQUEST", message);
        return parseDateTime(normalized);
    }

    private Date parseDate(String value) {
        String normalized = WcsStrings.blankToNull(value);
        if (normalized == null) {
            return null;
        }
        try {
            LocalDate localDate = LocalDate.parse(normalized, DATE_FORMATTER);
            return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        } catch (DateTimeParseException ex) {
            throw new WcsException("CFV_INFO_BAD_DATE", "日期格式不正确：" + normalized);
        }
    }

    private Date parseDateTime(String value) {
        String normalized = WcsStrings.blankToNull(value);
        if (normalized == null) {
            return null;
        }
        try {
            LocalDateTime localDateTime = LocalDateTime.parse(normalized, DATE_TIME_FORMATTER);
            return Timestamp.valueOf(localDateTime);
        } catch (DateTimeParseException ex) {
            throw new WcsException("CFV_INFO_BAD_DATETIME", "日期时间格式不正确：" + normalized);
        }
    }

    private String formatDate(Date value) {
        if (value == null) {
            return null;
        }
        return DATE_FORMATTER.format(value.toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
    }

    private String formatDateTime(Date value) {
        if (value == null) {
            return null;
        }
        return DATE_TIME_FORMATTER.format(value.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
    }

    private List<String> splitCodes(String raw) {
        String normalized = WcsStrings.blankToNull(raw);
        if (normalized == null) {
            return List.of();
        }
        return List.of(normalized.split(",")).stream()
                .map(WcsStrings::blankToNull)
                .filter(StringUtils::hasText)
                .toList();
    }

    private String joinCodes(List<String> codes) {
        if (codes == null || codes.isEmpty()) {
            return null;
        }
        List<String> values = codes.stream()
                .map(WcsStrings::blankToNull)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
        return values.isEmpty() ? null : String.join(",", values);
    }




    private record CfvContext(
            CaseSumNew caseSum,
            CfvResult result,
            RuTask latestTask) {
    }
}
