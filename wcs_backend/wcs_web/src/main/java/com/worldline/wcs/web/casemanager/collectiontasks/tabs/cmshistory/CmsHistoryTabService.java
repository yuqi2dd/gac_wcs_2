package com.worldline.wcs.web.casemanager.collectiontasks.tabs.cmshistory;

import com.worldline.wcs.base.jpa.cmsdatamigra.CollectionFollowupDetail;
import com.worldline.wcs.base.jpa.cmsdatamigra.CollectionFollowupDetailRepository;
import com.worldline.wcs.base.jpa.cmsdatamigra.TransactionDetail;
import com.worldline.wcs.base.jpa.cmsdatamigra.TransactionDetailRepository;
import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.disposal.BdDisposalAssetType;
import com.worldline.wcs.base.jpa.disposal.BdDisposalAssetTypeRepository;
import com.worldline.wcs.base.jpa.disposaldetail.BdDisposalAssetDetail;
import com.worldline.wcs.base.jpa.disposaldetail.BdDisposalAssetDetailRepository;
import com.worldline.wcs.base.jpa.lit.BdLitHis;
import com.worldline.wcs.base.jpa.lit.BdLitHisRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.jpa.outsourcing.BdOutsourcingReceivable;
import com.worldline.wcs.base.jpa.outsourcing.BdOutsourcingReceivableRepository;
import com.worldline.wcs.base.jpa.repossession.BdOutsourcingRepossession;
import com.worldline.wcs.base.jpa.repossession.BdOutsourcingRepossessionRepository;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CmsHistoryTabService {

    private static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    private static final String DATE_FORMAT = "yyyy-MM-dd";

    private final CaseSumNewRepository caseSumNewRepository;
    private final CollectionFollowupDetailRepository collectionFollowupDetailRepository;
    private final TransactionDetailRepository transactionDetailRepository;
    private final BdOutsourcingReceivableRepository bdOutsourcingReceivableRepository;
    private final BdOutsourcingRepossessionRepository bdOutsourcingRepossessionRepository;
    private final BdDisposalAssetTypeRepository bdDisposalAssetTypeRepository;
    private final BdDisposalAssetDetailRepository bdDisposalAssetDetailRepository;
    private final BdLitHisRepository bdLitHisRepository;
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public CmsHistoryTabService(
            CaseSumNewRepository caseSumNewRepository,
            CollectionFollowupDetailRepository collectionFollowupDetailRepository,
            TransactionDetailRepository transactionDetailRepository,
            BdOutsourcingReceivableRepository bdOutsourcingReceivableRepository,
            BdOutsourcingRepossessionRepository bdOutsourcingRepossessionRepository,
            BdDisposalAssetTypeRepository bdDisposalAssetTypeRepository,
            BdDisposalAssetDetailRepository bdDisposalAssetDetailRepository,
            BdLitHisRepository bdLitHisRepository,
            NamedParameterJdbcTemplate jdbcTemplate) {
        this.caseSumNewRepository = caseSumNewRepository;
        this.collectionFollowupDetailRepository = collectionFollowupDetailRepository;
        this.transactionDetailRepository = transactionDetailRepository;
        this.bdOutsourcingReceivableRepository = bdOutsourcingReceivableRepository;
        this.bdOutsourcingRepossessionRepository = bdOutsourcingRepossessionRepository;
        this.bdDisposalAssetTypeRepository = bdDisposalAssetTypeRepository;
        this.bdDisposalAssetDetailRepository = bdDisposalAssetDetailRepository;
        this.bdLitHisRepository = bdLitHisRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public CmsHistoryTabDto detail(String caseId, String contractId, String contractNo) {
        String normalizedCaseId = requireText(caseId, "caseId 不能为空");
        CaseSumNew caseSum = caseSumNewRepository.findById(normalizedCaseId)
                .orElseThrow(() -> new WcsException("CMS_HISTORY_NOT_FOUND", "案件不存在"));

        String resolvedContractId = firstNonBlank(contractId, longToString(caseSum.getContractId()));
        String resolvedContractNo = firstNonBlank(contractNo, blankToNull(caseSum.getContractNo()));
        String disposalContractKey = firstNonBlank(resolvedContractNo, resolvedContractId);

        return new CmsHistoryTabDto(
                normalizedCaseId,
                resolvedContractId,
                resolvedContractNo,
                loadCollectionFollowInfo(resolvedContractId),
                loadTransDetailInfo(resolvedContractId),
                loadRepossInfo(resolvedContractId),
                loadRepossAgentInfo(resolvedContractId),
                loadFieldHisInfo(resolvedContractId),
                loadLitHearHistory(resolvedContractId),
                loadLitHearDetailHistory(resolvedContractId),
                loadAgentReceivable(resolvedContractNo),
                loadAgentResposs(resolvedContractNo),
                loadDisposalVehicleType(disposalContractKey),
                loadDisposalVehicleDetail(disposalContractKey),
                loadLitHisRecordDetail(resolvedContractNo),
                loadCmsMemoHistory(resolvedContractId));
    }

    private CmsHistoryTabDto.CmsHistorySection<CmsHistoryTabDto.CollectionFollowInfoRow> loadCollectionFollowInfo(String contractId) {
        if (!StringUtils.hasText(contractId)) {
            return missingSection("contractId");
        }
        Long contractIdValue = parseLong(contractId);
        if (contractIdValue == null) {
            return visibleSection(List.of());
        }
        List<CollectionFollowupDetail> details = collectionFollowupDetailRepository.findAll(
                (root, query, cb) -> cb.equal(root.get("contractId"), contractIdValue),
                Sort.by(Sort.Direction.DESC, "executionDte"));
        Map<String, String> resultDescriptions = loadCollectionResultDescriptions(details);
        List<CmsHistoryTabDto.CollectionFollowInfoRow> rows = details.stream()
                .map(detail -> new CmsHistoryTabDto.CollectionFollowInfoRow(
                        formatDateTime(detail.getExecutionDte()),
                        resultDescriptions.get(detail.getResultCde()),
                        formatDate(detail.getPromiseDte()),
                        formatDate(detail.getReviewDte()),
                        detail.getInsertedBy(),
                        stringValue(detail.getPromiseAmt()),
                        detail.getFeildVisitInd(),
                        formatDate(detail.getFeildVisitDte()),
                        detail.getSpecialCaseInd(),
                        detail.getStrawBuyerInd(),
                        detail.getStrawBuyerNme(),
                        detail.getStrawBuyerNbr(),
                        detail.getCollectorCommentTxt(),
                        detail.getSpecialNoteTxt()))
                .toList();
        return visibleSection(rows);
    }

    private CmsHistoryTabDto.CmsHistorySection<CmsHistoryTabDto.TransDetailInfoRow> loadTransDetailInfo(String contractId) {
        if (!StringUtils.hasText(contractId)) {
            return missingSection("contractId");
        }
        Long contractIdValue = parseLong(contractId);
        if (contractIdValue == null) {
            return visibleSection(List.of());
        }
        Specification<TransactionDetail> specification = (root, query, cb) -> cb.and(
                cb.equal(root.get("contractId"), contractIdValue),
                cb.equal(root.get("transactionTypeCde"), "00020"));
        List<CmsHistoryTabDto.TransDetailInfoRow> rows = transactionDetailRepository.findAll(
                        specification,
                        Sort.by(Sort.Direction.DESC, "executionDte"))
                .stream()
                .map(detail -> new CmsHistoryTabDto.TransDetailInfoRow(
                        stringValue(detail.getCreditAmt()),
                        stringValue(detail.getRentalId()),
                        formatDate(detail.getExecutionDte()),
                        detail.getTransactionDsc()))
                .toList();
        return visibleSection(rows);
    }

    private CmsHistoryTabDto.CmsHistorySection<CmsHistoryTabDto.RepossInfoRow> loadRepossInfo(String contractId) {
        if (!StringUtils.hasText(contractId)) {
            return missingSection("contractId");
        }
        List<CmsHistoryTabDto.RepossInfoRow> rows = jdbcTemplate.queryForList("""
                select r.asset_id,
                       r.bp_repossession_id,
                       r.repossession_dte,
                       r.repossession_place_nme,
                       r.estimate_value_amt,
                       r.estimate_refund_amt,
                       r.storage_fee_amt
                  from repossession r
                 where r.contract_id = :contractId
                """, params("contractId", contractId)).stream()
                .map(row -> new CmsHistoryTabDto.RepossInfoRow(
                        stringValue(rawValue(row, "ASSET_ID")),
                        stringValue(rawValue(row, "BP_REPOSSESSION_ID")),
                        formatDate(rawValue(row, "REPOSSESSION_DTE")),
                        stringValue(rawValue(row, "REPOSSESSION_PLACE_NME")),
                        stringValue(rawValue(row, "ESTIMATE_VALUE_AMT")),
                        stringValue(rawValue(row, "ESTIMATE_REFUND_AMT")),
                        stringValue(rawValue(row, "STORAGE_FEE_AMT"))))
                .toList();
        return visibleSection(rows);
    }

    private CmsHistoryTabDto.CmsHistorySection<CmsHistoryTabDto.RepossAgentInfoRow> loadRepossAgentInfo(String contractId) {
        if (!StringUtils.hasText(contractId)) {
            return missingSection("contractId");
        }
        List<CmsHistoryTabDto.RepossAgentInfoRow> rows = jdbcTemplate.queryForList("""
                select (select bm.business_partner_nme
                          from bp_main bm
                         where bm.business_partner_id = cra.business_partner_id) as business_partner_nme,
                       (select brc.role_dsc
                          from bp_role_code brc
                         where brc.role_cde = cra.role_cde) as role_dsc,
                       cra.assign_dte,
                       cra.agent_fee
                  from contract_repossession_agent cra
                 where cra.contract_id = :contractId
                """, params("contractId", contractId)).stream()
                .map(row -> new CmsHistoryTabDto.RepossAgentInfoRow(
                        stringValue(rawValue(row, "BUSINESS_PARTNER_NME")),
                        stringValue(rawValue(row, "ROLE_DSC")),
                        formatDate(rawValue(row, "ASSIGN_DTE")),
                        stringValue(rawValue(row, "AGENT_FEE"))))
                .toList();
        return visibleSection(rows);
    }

    private CmsHistoryTabDto.CmsHistorySection<CmsHistoryTabDto.FieldHisInfoRow> loadFieldHisInfo(String contractId) {
        if (!StringUtils.hasText(contractId)) {
            return missingSection("contractId");
        }
        List<CmsHistoryTabDto.FieldHisInfoRow> rows = jdbcTemplate.queryForList("""
                select (select bm.business_partner_nme
                          from bp_main bm
                         where bm.business_partner_id = cfv.business_partner_id) as business_partner_nme,
                       (select brc.role_dsc
                          from bp_role_code brc
                         where brc.role_cde = cfv.role_cde) as role_dsc,
                       cfv.appointment_dte,
                       cfv.priority_ind,
                       cfv.comment_txt
                  from collection_feild_visit cfv
                 where cfv.contract_id = :contractId
                """, params("contractId", contractId)).stream()
                .map(row -> new CmsHistoryTabDto.FieldHisInfoRow(
                        stringValue(rawValue(row, "BUSINESS_PARTNER_NME")),
                        stringValue(rawValue(row, "ROLE_DSC")),
                        formatDate(rawValue(row, "APPOINTMENT_DTE")),
                        stringValue(rawValue(row, "PRIORITY_IND")),
                        stringValue(rawValue(row, "COMMENT_TXT"))))
                .toList();
        return visibleSection(rows);
    }

    private CmsHistoryTabDto.CmsHistorySection<CmsHistoryTabDto.LitHearHistoryRow> loadLitHearHistory(String contractId) {
        if (!StringUtils.hasText(contractId)) {
            return missingSection("contractId");
        }
        List<CmsHistoryTabDto.LitHearHistoryRow> rows = jdbcTemplate.queryForList("""
                select lhd.litigation_id,
                       lhd.hearing_dte,
                       lhd.next_hearing_dte,
                       lhd.hearing_dsc
                  from litigation_hearing_detail lhd
                 where lhd.litigation_id in (
                       select lcs.litigation_id
                         from litigated_contract_section lcs
                        where lcs.contract_id = :contractId
                 )
                """, params("contractId", contractId)).stream()
                .map(row -> new CmsHistoryTabDto.LitHearHistoryRow(
                        stringValue(rawValue(row, "LITIGATION_ID")),
                        formatDateTime(rawValue(row, "HEARING_DTE")),
                        formatDateTime(rawValue(row, "NEXT_HEARING_DTE")),
                        stringValue(rawValue(row, "HEARING_DSC"))))
                .toList();
        return visibleSection(rows);
    }

    private CmsHistoryTabDto.CmsHistorySection<CmsHistoryTabDto.LitHearDetailHistoryRow> loadLitHearDetailHistory(String contractId) {
        if (!StringUtils.hasText(contractId)) {
            return missingSection("contractId");
        }
        List<CmsHistoryTabDto.LitHearDetailHistoryRow> rows = jdbcTemplate.queryForList("""
                select ld.litigation_id,
                       ld.bp_court_id,
                       ld.case_nbr,
                       ld.case_file_dte,
                       ld.petition_amt,
                       ld.case_sts,
                       ld.claim_sent_dte
                  from litigation_detail ld
                 where ld.litigation_id in (
                       select lcs.litigation_id
                         from litigated_contract_section lcs
                        where lcs.contract_id = :contractId
                 )
                """, params("contractId", contractId)).stream()
                .map(row -> new CmsHistoryTabDto.LitHearDetailHistoryRow(
                        stringValue(rawValue(row, "LITIGATION_ID")),
                        stringValue(rawValue(row, "BP_COURT_ID")),
                        stringValue(rawValue(row, "CASE_NBR")),
                        formatDate(rawValue(row, "CASE_FILE_DTE")),
                        stringValue(rawValue(row, "PETITION_AMT")),
                        stringValue(rawValue(row, "CASE_STS")),
                        formatDateTime(rawValue(row, "CLAIM_SENT_DTE"))))
                .toList();
        return visibleSection(rows);
    }

    private CmsHistoryTabDto.CmsHistorySection<CmsHistoryTabDto.AgentReceivableRow> loadAgentReceivable(String contractNo) {
        if (!StringUtils.hasText(contractNo)) {
            return missingSection("contractNo");
        }
        List<CmsHistoryTabDto.AgentReceivableRow> rows = bdOutsourcingReceivableRepository.findAll(
                        (root, query, cb) -> cb.equal(root.get("contractNumber"), contractNo))
                .stream()
                .map(detail -> new CmsHistoryTabDto.AgentReceivableRow(
                        formatDate(detail.getOutsourcingDate()),
                        detail.getContractNumber(),
                        detail.getCustomerName(),
                        detail.getOutsourcingType(),
                        detail.getOutsourcingAmount(),
                        detail.getOcaName(),
                        detail.getOccupation(),
                        detail.getOverdueDays(),
                        detail.getWhichHand(),
                        detail.getVehicleIdentificationNumber(),
                        detail.getCarColorOrContractNumber(),
                        formatDate(detail.getTerDate()),
                        detail.getIsSend(),
                        formatDate(detail.getSevenDayReportDate()),
                        detail.getSevenDayReportComment(),
                        formatDate(detail.getThirtyDayReportDate()),
                        detail.getThirtyDayReportComment(),
                        formatDate(detail.getFourtyfiveDayReportDate()),
                        detail.getFourtyfiveDayReportComment(),
                        detail.getFourtyfiveDayAfterComment(),
                        formatDate(detail.getDueDte()),
                        detail.getAmountCollected(),
                        formatDate(detail.getPaymentCollectedDate()),
                        detail.getHowTimeCollectMoney(),
                        detail.getCommissionRate(),
                        detail.getCommissionPaid(),
                        detail.getFinalOutcome(),
                        detail.getFollowStatus(),
                        detail.getFollowName()))
                .toList();
        return visibleSection(rows);
    }

    private CmsHistoryTabDto.CmsHistorySection<CmsHistoryTabDto.AgentRespossRow> loadAgentResposs(String contractNo) {
        if (!StringUtils.hasText(contractNo)) {
            return missingSection("contractNo");
        }
        List<CmsHistoryTabDto.AgentRespossRow> rows = bdOutsourcingRepossessionRepository.findAll(
                        (root, query, cb) -> cb.equal(root.get("contractNumber"), contractNo))
                .stream()
                .map(detail -> new CmsHistoryTabDto.AgentRespossRow(
                        formatDate(detail.getOutsourcingDate()),
                        detail.getContractNumber(),
                        detail.getCustomerName(),
                        detail.getOutsourcingType(),
                        detail.getOutsourcingAmount(),
                        detail.getOcaName(),
                        detail.getOccupation(),
                        detail.getOverdueDays(),
                        detail.getWhichHand(),
                        detail.getVehicleIdentificationNumber(),
                        detail.getCarColorOrContractNumber(),
                        formatDate(detail.getTerDate()),
                        formatDate(detail.getRepossessionDate()),
                        formatDate(detail.getSevenDayReportDate()),
                        detail.getSevenDayReportComment(),
                        formatDate(detail.getThirtyDayReportDate()),
                        detail.getThirtyDayReportComment(),
                        formatDate(detail.getFourtyfiveDayReportDate()),
                        detail.getFourtyfiveDayReportComment(),
                        detail.getFourtyfiveDayAfterComment(),
                        detail.getAmountCollected(),
                        formatDate(detail.getPaymentCollectedDate()),
                        detail.getHowTimeCollectMoney(),
                        detail.getCommissionRate(),
                        detail.getCommissionPaid(),
                        detail.getFollowStatus(),
                        detail.getFollowName(),
                        formatDate(detail.getPayDate()),
                        detail.getRepossessionTime(),
                        detail.getStorageAddress(),
                        detail.getHandOverContact(),
                        detail.getContactName(),
                        detail.getKey(),
                        detail.getRemark()))
                .toList();
        return visibleSection(rows);
    }

    private CmsHistoryTabDto.CmsHistorySection<CmsHistoryTabDto.DisposalVehicleTypeRow> loadDisposalVehicleType(String contractKey) {
        if (!StringUtils.hasText(contractKey)) {
            return missingSection("contractNo");
        }
        List<CmsHistoryTabDto.DisposalVehicleTypeRow> rows = bdDisposalAssetTypeRepository.findAll(
                        (root, query, cb) -> cb.equal(root.get("contractId"), contractKey))
                .stream()
                .map(detail -> new CmsHistoryTabDto.DisposalVehicleTypeRow(
                        detail.getOrderSeq(),
                        detail.getCustomerName(),
                        detail.getContractId(),
                        detail.getVichicleNo(),
                        detail.getCarType(),
                        formatDate(detail.getAssetRegistDate()),
                        formatDate(detail.getRepossessedDate()),
                        detail.getCurrentStatus(),
                        detail.getExecuteInfo(),
                        detail.getSalesProgress(),
                        formatDate(detail.getExpectedCompleted()),
                        detail.getFollowInfo()))
                .toList();
        return visibleSection(rows);
    }

    private CmsHistoryTabDto.CmsHistorySection<CmsHistoryTabDto.DisposalVehicleDetailRow> loadDisposalVehicleDetail(String contractKey) {
        if (!StringUtils.hasText(contractKey)) {
            return missingSection("contractNo");
        }
        List<CmsHistoryTabDto.DisposalVehicleDetailRow> rows = bdDisposalAssetDetailRepository.findAll(
                        (root, query, cb) -> cb.equal(root.get("contractId"), contractKey))
                .stream()
                .map(detail -> new CmsHistoryTabDto.DisposalVehicleDetailRow(
                        detail.getOrderSeq(),
                        detail.getCustomerName(),
                        detail.getContractId(),
                        detail.getVichicleNo(),
                        detail.getCarType(),
                        formatDate(detail.getAssetRegistDate()),
                        formatDate(detail.getRepossessedDate()),
                        detail.getCarPrice(),
                        detail.getAmountFinanced(),
                        formatDate(detail.getReturnClientDate()),
                        detail.getEstimatePrice(),
                        detail.getThirdpartyEstimatedPrice(),
                        detail.getEstimatingProblem(),
                        detail.getQuptation1(),
                        detail.getQuptation2(),
                        detail.getQuptation3(),
                        detail.getReceivedAmount(),
                        formatDate(detail.getEtDate()),
                        detail.getPricipalAmount(),
                        detail.getPrincipalOutstanding(),
                        detail.getOverdueRentals(),
                        detail.getInterestReceivables(),
                        detail.getEtPct(),
                        detail.getOutstandingOverdueInterest(),
                        detail.getTotalAmount(),
                        detail.getSundryCharges(),
                        detail.getStorageAddress(),
                        detail.getRepossessionAgency(),
                        detail.getHandoverPerson(),
                        detail.getKeyKeeper(),
                        detail.getOverdueReason(),
                        detail.getNextStep(),
                        detail.getStatus(),
                        detail.getNotes(),
                        detail.getRemark()))
                .toList();
        return visibleSection(rows);
    }

    private CmsHistoryTabDto.CmsHistorySection<CmsHistoryTabDto.LitHisRecordDetailRow> loadLitHisRecordDetail(String contractNo) {
        if (!StringUtils.hasText(contractNo)) {
            return missingSection("contractNo");
        }
        List<CmsHistoryTabDto.LitHisRecordDetailRow> rows = bdLitHisRepository.findAll(
                        (root, query, cb) -> cb.equal(root.get("contractNo"), contractNo))
                .stream()
                .map(detail -> new CmsHistoryTabDto.LitHisRecordDetailRow(
                        detail.getOrderSeq(),
                        formatDate(detail.getOutsourcingDate()),
                        detail.getApplicationNo(),
                        detail.getCustomerName(),
                        detail.getCourtInstitution(),
                        detail.getOutsourcingFirms(),
                        detail.getFirmsFollowStatus(),
                        detail.getCaseStatus(),
                        formatDate(detail.getTerDate()),
                        formatDate(detail.getArbitrationTime()),
                        formatDate(detail.getRegistrationDate()),
                        detail.getOneCaseNo(),
                        formatDate(detail.getFirstTimeLitfeesTime()),
                        detail.getPreLitfeesAmt(),
                        formatDate(detail.getPayCourtCostsTime()),
                        detail.getPayCourtCosts(),
                        formatDate(detail.getArbitrationMediationDate()),
                        formatDate(detail.getApplicationDate()),
                        detail.getExecuteCaseNo(),
                        detail.getExecuteCourt(),
                        detail.getRemark()))
                .toList();
        return visibleSection(rows);
    }

    private CmsHistoryTabDto.CmsHistorySection<CmsHistoryTabDto.CmsMemoRow> loadCmsMemoHistory(String contractId) {
        if (!StringUtils.hasText(contractId)) {
            return missingSection("contractId");
        }
        List<CmsHistoryTabDto.CmsMemoRow> rows = jdbcTemplate.queryForList("""
                select dm.diary_comment_txt,
                       dm.inserted_by,
                       dm.execution_dte
                  from diary_manager dm
                  join contract_diary cd
                    on cd.diary_id = dm.diary_id
                 where cd.contract_id = :contractId
                 order by dm.execution_dte desc
                """, params("contractId", contractId)).stream()
                .map(row -> new CmsHistoryTabDto.CmsMemoRow(
                        stringValue(rawValue(row, "DIARY_COMMENT_TXT")),
                        stringValue(rawValue(row, "INSERTED_BY")),
                        formatDate(rawValue(row, "EXECUTION_DTE"))))
                .toList();
        return visibleSection(rows);
    }

    private <T> CmsHistoryTabDto.CmsHistorySection<T> visibleSection(List<T> rows) {
        return new CmsHistoryTabDto.CmsHistorySection<>(true, null, rows);
    }

    private <T> CmsHistoryTabDto.CmsHistorySection<T> missingSection(String dependency) {
        return new CmsHistoryTabDto.CmsHistorySection<>(true, dependency, List.of());
    }

    private Map<String, String> loadCollectionResultDescriptions(List<CollectionFollowupDetail> details) {
        Set<String> resultCodes = details.stream()
                .map(CollectionFollowupDetail::getResultCde)
                .filter(StringUtils::hasText)
                .collect(Collectors.toSet());
        if (resultCodes.isEmpty()) {
            return Map.of();
        }
        return jdbcTemplate.queryForList("""
                select result_cde, result_dsc
                  from collection_result_code
                 where result_cde in (:resultCodes)
                """, new MapSqlParameterSource("resultCodes", resultCodes)).stream()
                .collect(Collectors.toMap(
                        row -> stringValue(rawValue(row, "RESULT_CDE")),
                        row -> stringValue(rawValue(row, "RESULT_DSC")),
                        (left, right) -> left));
    }

    private MapSqlParameterSource params(String key, Object value) {
        return new MapSqlParameterSource().addValue(key, value);
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("CMS_HISTORY_BAD_REQUEST", message);
        }
        return value.trim();
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String longToString(Long value) {
        return value == null ? null : String.valueOf(value);
    }

    private Long parseLong(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException ignored) {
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

    private String stringValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal.stripTrailingZeros().toPlainString();
        }
        return String.valueOf(value);
    }

    private String formatDate(Object value) {
        if (value instanceof Timestamp timestamp) {
            return new SimpleDateFormat(DATE_FORMAT).format(new Date(timestamp.getTime()));
        }
        if (value instanceof Date date) {
            return new SimpleDateFormat(DATE_FORMAT).format(date);
        }
        return value == null ? null : String.valueOf(value);
    }

    private String formatDateTime(Object value) {
        if (value instanceof Timestamp timestamp) {
            return new SimpleDateFormat(DATE_TIME_FORMAT).format(new Date(timestamp.getTime()));
        }
        if (value instanceof Date date) {
            return new SimpleDateFormat(DATE_TIME_FORMAT).format(date);
        }
        return value == null ? null : String.valueOf(value);
    }
}
