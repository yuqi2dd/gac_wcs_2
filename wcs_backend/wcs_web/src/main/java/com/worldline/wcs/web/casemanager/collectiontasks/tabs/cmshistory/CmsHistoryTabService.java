package com.worldline.wcs.web.casemanager.collectiontasks.tabs.cmshistory;

import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.model.WcsException;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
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
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public CmsHistoryTabService(
            CaseSumNewRepository caseSumNewRepository,
            NamedParameterJdbcTemplate jdbcTemplate) {
        this.caseSumNewRepository = caseSumNewRepository;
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
        List<CmsHistoryTabDto.CollectionFollowInfoRow> rows = jdbcTemplate.queryForList("""
                select cfd.execution_dte,
                       crc.result_dsc,
                       cfd.promise_dte,
                       cfd.review_dte,
                       cfd.inserted_by,
                       cfd.promise_amt,
                       cfd.feild_visit_ind,
                       cfd.feild_visit_dte,
                       cfd.special_case_ind,
                       cfd.straw_buyer_ind,
                       cfd.straw_buyer_nme,
                       cfd.straw_buyer_nbr,
                       cfd.collector_comment_txt,
                       cfd.special_note_txt
                  from collection_followup_detail cfd
                  join collection_result_code crc
                    on crc.result_cde = cfd.result_cde
                 where cfd.contract_id = :contractId
                 order by cfd.execution_dte desc
                """, params("contractId", contractId)).stream()
                .map(row -> new CmsHistoryTabDto.CollectionFollowInfoRow(
                        formatDateTime(rawValue(row, "EXECUTION_DTE")),
                        stringValue(rawValue(row, "RESULT_DSC")),
                        formatDate(rawValue(row, "PROMISE_DTE")),
                        formatDate(rawValue(row, "REVIEW_DTE")),
                        stringValue(rawValue(row, "INSERTED_BY")),
                        stringValue(rawValue(row, "PROMISE_AMT")),
                        stringValue(rawValue(row, "FEILD_VISIT_IND")),
                        formatDate(rawValue(row, "FEILD_VISIT_DTE")),
                        stringValue(rawValue(row, "SPECIAL_CASE_IND")),
                        stringValue(rawValue(row, "STRAW_BUYER_IND")),
                        stringValue(rawValue(row, "STRAW_BUYER_NME")),
                        stringValue(rawValue(row, "STRAW_BUYER_NBR")),
                        stringValue(rawValue(row, "COLLECTOR_COMMENT_TXT")),
                        stringValue(rawValue(row, "SPECIAL_NOTE_TXT"))))
                .toList();
        return visibleSection(rows);
    }

    private CmsHistoryTabDto.CmsHistorySection<CmsHistoryTabDto.TransDetailInfoRow> loadTransDetailInfo(String contractId) {
        if (!StringUtils.hasText(contractId)) {
            return missingSection("contractId");
        }
        List<CmsHistoryTabDto.TransDetailInfoRow> rows = jdbcTemplate.queryForList("""
                select td.credit_amt,
                       td.rental_id,
                       td.execution_dte,
                       td.transaction_dsc
                  from transaction_detail td
                 where td.transaction_type_cde = '00020'
                   and td.contract_id = :contractId
                """, params("contractId", contractId)).stream()
                .map(row -> new CmsHistoryTabDto.TransDetailInfoRow(
                        stringValue(rawValue(row, "CREDIT_AMT")),
                        stringValue(rawValue(row, "RENTAL_ID")),
                        formatDate(rawValue(row, "EXECUTION_DTE")),
                        stringValue(rawValue(row, "TRANSACTION_DSC"))))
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
        List<CmsHistoryTabDto.AgentReceivableRow> rows = jdbcTemplate.queryForList("""
                select bor.outsourcing_date,
                       bor.contract_number,
                       bor.customer_name,
                       bor.outsourcing_type,
                       bor.outsourcing_amount,
                       bor.oca_name,
                       bor.occupation,
                       bor.overdue_days,
                       bor.which_hand,
                       bor.vehicle_identification_number,
                       bor.car_color_or_contract_number,
                       bor.ter_date,
                       bor.is_send,
                       bor.seven_day_report_date,
                       bor.seven_day_report_comment,
                       bor.thirty_day_report_date,
                       bor.thirty_day_report_comment,
                       bor.fourtyfive_day_report_date,
                       bor.fourtyfive_day_report_comment,
                       bor.fourtyfive_day_after_comment,
                       bor.due_dte,
                       bor.amount_collected,
                       bor.payment_collected_date,
                       bor.how_time_collect_money,
                       bor.commission_rate,
                       bor.commission_paid,
                       bor.final_outcome,
                       bor.follow_status,
                       bor.follow_name
                  from bd_outsourcing_receivable bor
                 where bor.contract_number = :contractNo
                """, params("contractNo", contractNo)).stream()
                .map(row -> new CmsHistoryTabDto.AgentReceivableRow(
                        formatDate(rawValue(row, "OUTSOURCING_DATE")),
                        stringValue(rawValue(row, "CONTRACT_NUMBER")),
                        stringValue(rawValue(row, "CUSTOMER_NAME")),
                        stringValue(rawValue(row, "OUTSOURCING_TYPE")),
                        stringValue(rawValue(row, "OUTSOURCING_AMOUNT")),
                        stringValue(rawValue(row, "OCA_NAME")),
                        stringValue(rawValue(row, "OCCUPATION")),
                        stringValue(rawValue(row, "OVERDUE_DAYS")),
                        stringValue(rawValue(row, "WHICH_HAND")),
                        stringValue(rawValue(row, "VEHICLE_IDENTIFICATION_NUMBER")),
                        stringValue(rawValue(row, "CAR_COLOR_OR_CONTRACT_NUMBER")),
                        formatDate(rawValue(row, "TER_DATE")),
                        stringValue(rawValue(row, "IS_SEND")),
                        formatDate(rawValue(row, "SEVEN_DAY_REPORT_DATE")),
                        stringValue(rawValue(row, "SEVEN_DAY_REPORT_COMMENT")),
                        formatDate(rawValue(row, "THIRTY_DAY_REPORT_DATE")),
                        stringValue(rawValue(row, "THIRTY_DAY_REPORT_COMMENT")),
                        formatDate(rawValue(row, "FOURTYFIVE_DAY_REPORT_DATE")),
                        stringValue(rawValue(row, "FOURTYFIVE_DAY_REPORT_COMMENT")),
                        stringValue(rawValue(row, "FOURTYFIVE_DAY_AFTER_COMMENT")),
                        formatDate(rawValue(row, "DUE_DTE")),
                        stringValue(rawValue(row, "AMOUNT_COLLECTED")),
                        formatDate(rawValue(row, "PAYMENT_COLLECTED_DATE")),
                        stringValue(rawValue(row, "HOW_TIME_COLLECT_MONEY")),
                        stringValue(rawValue(row, "COMMISSION_RATE")),
                        stringValue(rawValue(row, "COMMISSION_PAID")),
                        stringValue(rawValue(row, "FINAL_OUTCOME")),
                        stringValue(rawValue(row, "FOLLOW_STATUS")),
                        stringValue(rawValue(row, "FOLLOW_NAME"))))
                .toList();
        return visibleSection(rows);
    }

    private CmsHistoryTabDto.CmsHistorySection<CmsHistoryTabDto.AgentRespossRow> loadAgentResposs(String contractNo) {
        if (!StringUtils.hasText(contractNo)) {
            return missingSection("contractNo");
        }
        List<CmsHistoryTabDto.AgentRespossRow> rows = jdbcTemplate.queryForList("""
                select bor.outsourcing_date,
                       bor.contract_number,
                       bor.customer_name,
                       bor.outsourcing_type,
                       bor.outsourcing_amount,
                       bor.oca_name,
                       bor.occupation,
                       bor.overdue_days,
                       bor.which_hand,
                       bor.vehicle_identification_number,
                       bor.car_color_or_contract_number,
                       bor.ter_date,
                       bor.repossession_date,
                       bor.seven_day_report_date,
                       bor.seven_day_report_comment,
                       bor.thirty_day_report_date,
                       bor.thirty_day_report_comment,
                       bor.fourtyfive_day_report_date,
                       bor.fourtyfive_day_report_comment,
                       bor.fourtyfive_day_after_comment,
                       bor.amount_collected,
                       bor.payment_collected_date,
                       bor.how_time_collect_money,
                       bor.commission_rate,
                       bor.commission_paid,
                       bor.follow_status,
                       bor.follow_name,
                       bor.pay_date,
                       bor.repossession_time,
                       bor.storage_address,
                       bor.hand_over_contact,
                       bor.contact_name,
                       bor.key,
                       bor.remark
                  from bd_outsourcing_repossession bor
                 where bor.contract_number = :contractNo
                """, params("contractNo", contractNo)).stream()
                .map(row -> new CmsHistoryTabDto.AgentRespossRow(
                        formatDate(rawValue(row, "OUTSOURCING_DATE")),
                        stringValue(rawValue(row, "CONTRACT_NUMBER")),
                        stringValue(rawValue(row, "CUSTOMER_NAME")),
                        stringValue(rawValue(row, "OUTSOURCING_TYPE")),
                        stringValue(rawValue(row, "OUTSOURCING_AMOUNT")),
                        stringValue(rawValue(row, "OCA_NAME")),
                        stringValue(rawValue(row, "OCCUPATION")),
                        stringValue(rawValue(row, "OVERDUE_DAYS")),
                        stringValue(rawValue(row, "WHICH_HAND")),
                        stringValue(rawValue(row, "VEHICLE_IDENTIFICATION_NUMBER")),
                        stringValue(rawValue(row, "CAR_COLOR_OR_CONTRACT_NUMBER")),
                        formatDate(rawValue(row, "TER_DATE")),
                        formatDate(rawValue(row, "REPOSSESSION_DATE")),
                        formatDate(rawValue(row, "SEVEN_DAY_REPORT_DATE")),
                        stringValue(rawValue(row, "SEVEN_DAY_REPORT_COMMENT")),
                        formatDate(rawValue(row, "THIRTY_DAY_REPORT_DATE")),
                        stringValue(rawValue(row, "THIRTY_DAY_REPORT_COMMENT")),
                        formatDate(rawValue(row, "FOURTYFIVE_DAY_REPORT_DATE")),
                        stringValue(rawValue(row, "FOURTYFIVE_DAY_REPORT_COMMENT")),
                        stringValue(rawValue(row, "FOURTYFIVE_DAY_AFTER_COMMENT")),
                        stringValue(rawValue(row, "AMOUNT_COLLECTED")),
                        formatDate(rawValue(row, "PAYMENT_COLLECTED_DATE")),
                        stringValue(rawValue(row, "HOW_TIME_COLLECT_MONEY")),
                        stringValue(rawValue(row, "COMMISSION_RATE")),
                        stringValue(rawValue(row, "COMMISSION_PAID")),
                        stringValue(rawValue(row, "FOLLOW_STATUS")),
                        stringValue(rawValue(row, "FOLLOW_NAME")),
                        formatDate(rawValue(row, "PAY_DATE")),
                        stringValue(rawValue(row, "REPOSSESSION_TIME")),
                        stringValue(rawValue(row, "STORAGE_ADDRESS")),
                        stringValue(rawValue(row, "HAND_OVER_CONTACT")),
                        stringValue(rawValue(row, "CONTACT_NAME")),
                        stringValue(rawValue(row, "KEY")),
                        stringValue(rawValue(row, "REMARK"))))
                .toList();
        return visibleSection(rows);
    }

    private CmsHistoryTabDto.CmsHistorySection<CmsHistoryTabDto.DisposalVehicleTypeRow> loadDisposalVehicleType(String contractKey) {
        if (!StringUtils.hasText(contractKey)) {
            return missingSection("contractNo");
        }
        List<CmsHistoryTabDto.DisposalVehicleTypeRow> rows = jdbcTemplate.queryForList("""
                select bor.order_seq,
                       bor.customer_name,
                       bor.contract_id,
                       bor.vichicle_no,
                       bor.car_type,
                       bor.asset_regist_date,
                       bor.repossessed_date,
                       bor.current_status,
                       bor.execute_info,
                       bor.sales_progress,
                       bor.expected_completed,
                       bor.follow_info
                  from bd_disposal_asset_type bor
                 where bor.contract_id = :contractKey
                """, params("contractKey", contractKey)).stream()
                .map(row -> new CmsHistoryTabDto.DisposalVehicleTypeRow(
                        stringValue(rawValue(row, "ORDER_SEQ")),
                        stringValue(rawValue(row, "CUSTOMER_NAME")),
                        stringValue(rawValue(row, "CONTRACT_ID")),
                        stringValue(rawValue(row, "VICHICLE_NO")),
                        stringValue(rawValue(row, "CAR_TYPE")),
                        formatDate(rawValue(row, "ASSET_REGIST_DATE")),
                        formatDate(rawValue(row, "REPOSSESSED_DATE")),
                        stringValue(rawValue(row, "CURRENT_STATUS")),
                        stringValue(rawValue(row, "EXECUTE_INFO")),
                        stringValue(rawValue(row, "SALES_PROGRESS")),
                        formatDate(rawValue(row, "EXPECTED_COMPLETED")),
                        stringValue(rawValue(row, "FOLLOW_INFO"))))
                .toList();
        return visibleSection(rows);
    }

    private CmsHistoryTabDto.CmsHistorySection<CmsHistoryTabDto.DisposalVehicleDetailRow> loadDisposalVehicleDetail(String contractKey) {
        if (!StringUtils.hasText(contractKey)) {
            return missingSection("contractNo");
        }
        List<CmsHistoryTabDto.DisposalVehicleDetailRow> rows = jdbcTemplate.queryForList("""
                select bor.order_seq,
                       bor.customer_name,
                       bor.contract_id,
                       bor.vichicle_no,
                       bor.car_type,
                       bor.asset_regist_date,
                       bor.repossessed_date,
                       bor.car_price,
                       bor.amount_financed,
                       bor.return_client_date,
                       bor.estimate_price,
                       bor.thirdparty_estimated_price,
                       bor.estimating_problem,
                       bor.quptation1,
                       bor.quptation2,
                       bor.quptation3,
                       bor.received_amount,
                       bor.et_date,
                       bor.pricipal_amount,
                       bor.principal_outstanding,
                       bor.overdue_rentals,
                       bor.interest_receivables,
                       bor.et_pct,
                       bor.outstanding_overdue_interest,
                       bor.total_amount,
                       bor.sundry_charges,
                       bor.storage_address,
                       bor.repossession_agency,
                       bor.handover_person,
                       bor.key_keeper,
                       bor.overdue_reason,
                       bor.next_step,
                       bor.status,
                       bor.notes,
                       bor.remark
                  from bd_disposal_asset_detail bor
                 where bor.contract_id = :contractKey
                """, params("contractKey", contractKey)).stream()
                .map(row -> new CmsHistoryTabDto.DisposalVehicleDetailRow(
                        stringValue(rawValue(row, "ORDER_SEQ")),
                        stringValue(rawValue(row, "CUSTOMER_NAME")),
                        stringValue(rawValue(row, "CONTRACT_ID")),
                        stringValue(rawValue(row, "VICHICLE_NO")),
                        stringValue(rawValue(row, "CAR_TYPE")),
                        formatDate(rawValue(row, "ASSET_REGIST_DATE")),
                        formatDate(rawValue(row, "REPOSSESSED_DATE")),
                        stringValue(rawValue(row, "CAR_PRICE")),
                        stringValue(rawValue(row, "AMOUNT_FINANCED")),
                        formatDate(rawValue(row, "RETURN_CLIENT_DATE")),
                        stringValue(rawValue(row, "ESTIMATE_PRICE")),
                        stringValue(rawValue(row, "THIRDPARTY_ESTIMATED_PRICE")),
                        stringValue(rawValue(row, "ESTIMATING_PROBLEM")),
                        stringValue(rawValue(row, "QUPTATION1")),
                        stringValue(rawValue(row, "QUPTATION2")),
                        stringValue(rawValue(row, "QUPTATION3")),
                        stringValue(rawValue(row, "RECEIVED_AMOUNT")),
                        formatDate(rawValue(row, "ET_DATE")),
                        stringValue(rawValue(row, "PRICIPAL_AMOUNT")),
                        stringValue(rawValue(row, "PRINCIPAL_OUTSTANDING")),
                        stringValue(rawValue(row, "OVERDUE_RENTALS")),
                        stringValue(rawValue(row, "INTEREST_RECEIVABLES")),
                        stringValue(rawValue(row, "ET_PCT")),
                        stringValue(rawValue(row, "OUTSTANDING_OVERDUE_INTEREST")),
                        stringValue(rawValue(row, "TOTAL_AMOUNT")),
                        stringValue(rawValue(row, "SUNDRY_CHARGES")),
                        stringValue(rawValue(row, "STORAGE_ADDRESS")),
                        stringValue(rawValue(row, "REPOSSESSION_AGENCY")),
                        stringValue(rawValue(row, "HANDOVER_PERSON")),
                        stringValue(rawValue(row, "KEY_KEEPER")),
                        stringValue(rawValue(row, "OVERDUE_REASON")),
                        stringValue(rawValue(row, "NEXT_STEP")),
                        stringValue(rawValue(row, "STATUS")),
                        stringValue(rawValue(row, "NOTES")),
                        stringValue(rawValue(row, "REMARK"))))
                .toList();
        return visibleSection(rows);
    }

    private CmsHistoryTabDto.CmsHistorySection<CmsHistoryTabDto.LitHisRecordDetailRow> loadLitHisRecordDetail(String contractNo) {
        if (!StringUtils.hasText(contractNo)) {
            return missingSection("contractNo");
        }
        List<CmsHistoryTabDto.LitHisRecordDetailRow> rows = jdbcTemplate.queryForList("""
                select bor.order_seq,
                       bor.outsourcing_date,
                       bor.contract_id,
                       bor.application_no,
                       bor.customer_name,
                       bor.court_institution,
                       bor.outsourcing_firms,
                       bor.firms_follow_status,
                       bor.case_status,
                       bor.ter_date,
                       bor.arbitration_time,
                       bor.registration_date,
                       bor.one_case_no,
                       bor.first_time_litfees_time,
                       bor.pre_litfees_amt,
                       bor.pay_court_costs_time,
                       bor.pay_court_costs,
                       bor.arbitration_mediation_date,
                       bor.application_date,
                       bor.execute_case_no,
                       bor.execute_court,
                       bor.remark
                  from bd_lit_his bor
                 where bor.contract_no = :contractNo
                """, params("contractNo", contractNo)).stream()
                .map(row -> new CmsHistoryTabDto.LitHisRecordDetailRow(
                        stringValue(rawValue(row, "ORDER_SEQ")),
                        formatDate(rawValue(row, "OUTSOURCING_DATE")),
                        stringValue(rawValue(row, "CONTRACT_ID")),
                        stringValue(rawValue(row, "APPLICATION_NO")),
                        stringValue(rawValue(row, "CUSTOMER_NAME")),
                        stringValue(rawValue(row, "COURT_INSTITUTION")),
                        stringValue(rawValue(row, "OUTSOURCING_FIRMS")),
                        stringValue(rawValue(row, "FIRMS_FOLLOW_STATUS")),
                        stringValue(rawValue(row, "CASE_STATUS")),
                        formatDate(rawValue(row, "TER_DATE")),
                        formatDate(rawValue(row, "ARBITRATION_TIME")),
                        formatDate(rawValue(row, "REGISTRATION_DATE")),
                        stringValue(rawValue(row, "ONE_CASE_NO")),
                        formatDate(rawValue(row, "FIRST_TIME_LITFEES_TIME")),
                        stringValue(rawValue(row, "PRE_LITFEES_AMT")),
                        formatDate(rawValue(row, "PAY_COURT_COSTS_TIME")),
                        stringValue(rawValue(row, "PAY_COURT_COSTS")),
                        formatDate(rawValue(row, "ARBITRATION_MEDIATION_DATE")),
                        formatDate(rawValue(row, "APPLICATION_DATE")),
                        stringValue(rawValue(row, "EXECUTE_CASE_NO")),
                        stringValue(rawValue(row, "EXECUTE_COURT")),
                        stringValue(rawValue(row, "REMARK"))))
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
