package com.worldline.wcs.web.tabpage.caseinfo;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.tabpage.caseinfo.CaseInfoDetailResponse.CaseInfoAccountDto;
import com.worldline.wcs.web.tabpage.caseinfo.CaseInfoDetailResponse.CaseInfoCollectionScriptDto;
import com.worldline.wcs.web.tabpage.caseinfo.CaseInfoDetailResponse.CaseInfoContactDto;
import com.worldline.wcs.web.tabpage.caseinfo.CaseInfoDetailResponse.CaseInfoCustomerDto;
import com.worldline.wcs.web.tabpage.caseinfo.CaseInfoDetailResponse.CaseInfoKeyValueDto;
import com.worldline.wcs.web.tabpage.caseinfo.CaseInfoDetailResponse.CaseInfoOtherContactDto;
import com.worldline.wcs.web.tabpage.caseinfo.CaseInfoDetailResponse.CaseInfoParallelTaskDto;
import com.worldline.wcs.web.tabpage.caseinfo.CaseInfoDetailResponse.CaseInfoPermissionsDto;
import com.worldline.wcs.web.tabpage.caseinfo.CaseInfoDetailResponse.CaseInfoStrawBuyerDto;
import com.worldline.wcs.web.tabpage.caseinfo.CaseInfoDetailResponse.CaseInfoSummaryDto;
import com.worldline.wcs.web.tabpage.caseinfo.CaseInfoDetailResponse.CaseInfoVirtualAccountDto;
import java.nio.charset.Charset;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CaseInfoService {

    private static final Charset LEGACY_MEMO_CHARSET = Charset.forName("GBK");

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public CaseInfoService(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public CaseInfoDetailResponse detail(
            String userId,
            String positionId,
            String caseId,
            String taskId,
            String taskCategoryId,
            String contractNo,
            String isCaseView) {
        String normalizedCaseId = requireText(caseId, "caseId 不能为空");
        Map<String, Object> summaryRow = loadSummary(normalizedCaseId);
        String contractId = asString(summaryRow, "CONTRACTID");
        boolean canViewCbis = canViewCbis(positionId);
        boolean hideParallelTasks = "Y".equalsIgnoreCase(blankToNull(isCaseView));

        CaseInfoSummaryDto summary = new CaseInfoSummaryDto(
                normalizedCaseId,
                blankToNull(taskId),
                blankToNull(taskCategoryId),
                contractId,
                firstNonBlank(asString(summaryRow, "CONTRACTNO"), contractNo),
                asString(summaryRow, "PROPOSALNO"),
                asString(summaryRow, "BORROWERNAME"),
                asString(summaryRow, "IDTYPE"),
                asString(summaryRow, "IDNUMBER"),
                asString(summaryRow, "GENDER"),
                asString(summaryRow, "UNITNAME"),
                asString(summaryRow, "PRODUCTGROUP"),
                asString(summaryRow, "JOINTLOANFLAG"),
                asString(summaryRow, "JOINTBANK"),
                asString(summaryRow, "JOINTFINANCESHAREPERCENT"),
                asString(summaryRow, "CURRENTRENTALID"));

        return new CaseInfoDetailResponse(
                summary,
                queryContacts(contractId),
                queryCustomers(normalizedCaseId, canViewCbis),
                queryOtherContacts(normalizedCaseId, contractId),
                buildOverdueInfo(summaryRow, contractId),
                buildContractInfo(summaryRow),
                queryStrawBuyer(normalizedCaseId),
                buildAssetInfo(summaryRow),
                queryDealerInfo(contractId),
                buildCaseFlags(summaryRow),
                queryPaymentAccounts(normalizedCaseId),
                hideParallelTasks ? List.of() : queryParallelTasks(normalizedCaseId, taskId),
                queryCollectionScripts(taskCategoryId),
                new CaseInfoVirtualAccountDto(null, null, null, false),
                new CaseInfoPermissionsDto(StringUtils.hasText(userId), true, canViewCbis));
    }

    @Transactional
    public void saveTelMemo(String userId, CaseInfoTelMemoRequest request) {
        String operator = requireText(userId, "X-User-Id 不能为空");
        String contractId = requireText(request == null ? null : request.contractId(), "contractId 不能为空");
        String telNbr = requireText(request == null ? null : request.telNbr(), "telNbr 不能为空");
        String memo = blankToNull(request == null ? null : request.memo());
        if (memo != null && memo.getBytes(LEGACY_MEMO_CHARSET).length > 20) {
            throw new WcsException("CASE_INFO_TEL_MEMO_TOO_LONG", "电话备注不能超过 20 字节");
        }

        jdbcTemplate.update("""
                merge into BD_TELNBR_MEMO target
                using (
                    select :contractId as CONTRACT_ID,
                           :telNbr as TEL_NBR
                      from dual
                ) source
                   on (target.CONTRACT_ID = source.CONTRACT_ID and target.TEL_NBR = source.TEL_NBR)
                 when matched then
                   update set MEMO = :memo,
                              UPDATE_USER = :operator,
                              UPDATE_TIME = :updateTime
                 when not matched then
                   insert (CONTRACT_ID, TEL_NBR, MEMO, UPDATE_USER, UPDATE_TIME)
                   values (:contractId, :telNbr, :memo, :operator, :updateTime)
                """, new MapSqlParameterSource()
                .addValue("contractId", contractId)
                .addValue("telNbr", telNbr)
                .addValue("memo", memo)
                .addValue("operator", operator)
                .addValue("updateTime", Timestamp.valueOf(LocalDateTime.now())));
    }

    @Transactional(readOnly = true)
    public CaseInfoVirtualAccountDto virtualAccount(String caseId) {
        String normalizedCaseId = requireText(caseId, "caseId 不能为空");
        try {
            Map<String, Object> row = jdbcTemplate.queryForMap("""
                    select va.VIRTUAL_ACCOUNT_NO as accountNo,
                           va.BANK_NAME as accountBankName,
                           va.STATUS as status
                      from CM_CASE_SUM cs
                      join CT_VIRTUAL_ACCOUNT va on va.CONTRACT_ID = cs.CONTRACT_ID
                     where cs.CASE_ID = :caseId
                    """, new MapSqlParameterSource().addValue("caseId", normalizedCaseId));
            return new CaseInfoVirtualAccountDto(
                    asString(row, "ACCOUNTNO"),
                    asString(row, "ACCOUNTBANKNAME"),
                    asString(row, "STATUS"),
                    true);
        } catch (EmptyResultDataAccessException ex) {
            return new CaseInfoVirtualAccountDto(null, null, "未查询到虚拟账户", true);
        }
    }

    private Map<String, Object> loadSummary(String caseId) {
        try {
            return jdbcTemplate.queryForMap("""
                    select cs.CASE_ID as caseId,
                           to_char(cs.CONTRACT_ID) as contractId,
                           contract.EXTERNAL_CONTRACT_NBR as contractNo,
                           customer.PROPOSAL_NBR as proposalNo,
                           bp.BUSINESS_PARTNER_NME as borrowerName,
                           customer.ID_TYPE_CDE as idType,
                           customer.NID_NBR as idNumber,
                           customer.GENDER_STS as gender,
                           customer.UNIT_NAME as unitName,
                           contractSum.FP_GROUP_NME as productGroup,
                           cs.JL_FLAG as jointLoanFlag,
                           jointBp.BUSINESS_PARTNER_NME as jointBank,
                           to_char(asset.JNT_FINC_SHRG_PCNT) as jointFinanceSharePercent,
                           to_char(cs.CURR_RENTAL_ID) as currentRentalId,
                           to_char(cs.OVERDUE_DD) as overdueDays,
                           to_char(cs.TOTAL_OD_AMT) as totalOverdueAmount,
                           to_char(cs.OD_PRICIPAL_AMT) as overduePrincipal,
                           to_char(cs.OD_INTEREST_AMT) as overdueInterest,
                           to_char(cs.OD_COLL_FEE_AMT) as overdueCharge,
                           to_char(cs.OD_PENALTY_AMT) as penaltyAmount,
                           to_char(cs.UNDUE_PRINCIPAL_AMT) as outstandingPrincipal,
                           to_char(cs.FINANCED_AMT) as financedAmount,
                           to_char(cs.RENTAL_TERMS) as terms,
                           to_char(cs.PAYMENT_DD) as directDebitDay,
                           cs.FINANCIAL_PRODUCT_NME as financialProduct,
                           cs.STATE_NME as provinceName,
                           cs.CITY_NME as cityName,
                           cs.REQUEST_STATUS_DSC as contractStatus,
                           cs.REQUEST_STATUS_CDE as requestStatusCode,
                           to_char(contract.CONTRACT_START_DTE, 'YYYY-MM-DD') as contractStartDate,
                           to_char(contract.CONTRACT_END_DTE, 'YYYY-MM-DD') as contractEndDate,
                           to_char(contract.CONTRACT_CREATION_DTE, 'YYYY-MM-DD') as contractCreationDate,
                           to_char(cs.CASH_DEPOSIT_PCT) as cashDepositPct,
                           to_char(cs.RESIDUE_TOTAL_AMT) as residueTotalAmt,
                           to_char(cs.TOTAL_PAID_PRINCIPAL) as totalPaidPrincipal,
                           to_char(agreement.ACTUAL_RTE) as creditRate,
                           cs.WRITE_OFF_FLAG as writeOffFlag,
                           to_char(cs.RESIDUAL_AMT) as residualAmt,
                           cs.BALLOON_RESTRUCTURE_STATUS as balloonRestructureStatus,
                           cs.REPOSS_STATUS as repossStatus,
                           to_char(cs.LAST_PAID_DATE, 'YYYY-MM-DD') as lastPaidDate,
                           to_char(cs.LAST_PAID_AMT) as lastPaidAmount,
                           to_char(cs.RENTAL_TOTAL_OD_AMT) as rentalTotalOdAmount,
                           to_char(cs.RESIDE_DUE_PRINCIPAL_AMT) as residuePrincipalAmt,
                           cs.OUTSOURCE_LITIGA_FLAG as outsourcingFlag,
                           cs.OD_LB_FLAG as litigationFlag,
                           contract.ABS_PROJECT as absFlag,
                           null as vpsFlag,
                           cs.COLLECTION_PAUSE_FLAG as pauseCollectionFlag,
                           cs.MORTAGE_FLAG as mortgageFlag,
                           cs.NCA_WRITEOFF_FLAG as ncaWriteoffFlag,
                           cs.GAP_COST_IND as gapInsuranceFlag,
                           cs.REASON_CODE as reasonCode,
                           contract.PAYTO_OTHER_IND as payToOtherInd,
                           cs.DEATH_FLAG as deathFlag,
                           cs.RISK_LEVEL as riskLevel,
                           to_char(cs.SCORE_CARD) as scoreCard,
                           cs.M2_RISK_LEVEL as m2RiskLevel,
                           to_char(cs.M2_SCORE_CARD) as m2ScoreCard,
                           fraud.FRAUD_NAME as fraudName,
                           clientGroup.CLIENT_GROUP_NAME as clientGroupName,
                           cs.ASSET_MODEL_DSC as assetModel,
                           cs.VIN_NBR as vin,
                           cs.VEHICLE_REG_NBR as vehicleRegNo,
                           cs.ENGINE_NO as engineNo,
                           reposs.COLLECTION_PART as collectionPart,
                           to_char(cs.REPOSS_DATE, 'YYYY-MM-DD') as repossDate,
                           config.LICENSEPLATE as licensePlateType,
                           to_char(reposs.PARKING_FEE) as parkingFee,
                           contractSum.ET_CHARGE_RATE as etChargeRate,
                           contractSum.ET_CHARGE_REFER_RATE as etChargeReferRate
                      from CM_CASE_SUM cs
                      left join CONTRACT contract on contract.CONTRACT_ID = cs.CONTRACT_ID
                      left join BP_MAIN bp on bp.BUSINESS_PARTNER_ID = cs.BUSINESS_PARTNER_ID
                      left join CUSTOMER_VIEW customer on customer.CONTRACT_ID = cs.CONTRACT_ID
                      left join BP_MAIN jointBp on jointBp.BUSINESS_PARTNER_ID = contract.JNT_FNCR_BP_ID
                      left join CONTRACT_ASSET asset on asset.CONTRACT_ID = cs.CONTRACT_ID
                      left join FINANCIAL_AGREEMENT agreement on agreement.CONTRACT_ID = cs.CONTRACT_ID
                      left join CM_CONTRACT_SUM contractSum on contractSum.CONTRACT_ID = cs.CONTRACT_ID
                      left join CT_FRAUD fraud on fraud.FRAUD_ID = cs.FRAUD_CODE
                      left join CT_SENSITIVE_CLIENT_GROUP clientGroup on clientGroup.CLIENT_GROUP_ID = cs.CLIENT_GROUP_CODE
                      left join CONTRACT_CONFIGURATION config on config.CONTRACT_ID = cs.CONTRACT_ID
                      left join (
                          select entry.CASE_ID,
                                 entry.COLLECTION_PART,
                                 entry.PARKING_FEE,
                                 entry.ENTRY_DATE
                            from BD_REPOSS_ENTRY entry
                           where entry.ENTRY_DATE = (
                               select max(entry2.ENTRY_DATE)
                                 from BD_REPOSS_ENTRY entry2
                                where entry2.CASE_ID = entry.CASE_ID
                           )
                      ) reposs on reposs.CASE_ID = cs.CASE_ID
                     where cs.CASE_ID = :caseId
                    """, new MapSqlParameterSource().addValue("caseId", caseId));
        } catch (EmptyResultDataAccessException ex) {
            throw new WcsException("CASE_INFO_NOT_FOUND", "案件信息不存在");
        }
    }

    private List<CaseInfoContactDto> queryContacts(String contractId) {
        if (!StringUtils.hasText(contractId)) {
            return List.of();
        }
        List<CaseInfoContactDto> rows = new ArrayList<>();
        rows.addAll(queryRows("""
                select business_partner_role_cde as roleCode,
                       business_partner_role as roleName,
                       business_partner_name as customerName,
                       'PHONE' as contactKind,
                       phone_type as contactType,
                       phone_nbr as contactValue,
                       area_code as areaCode,
                       memo as memo
                  from (
                    select t1.business_partner_role_cde,
                           t1.business_partner_role,
                           t1.business_partner_name,
                           t1.phone_type,
                           t1.phone_nbr,
                           t1.area_code,
                           t5.memo
                      from BD_CMS_CUSTOMER_PHONE_INFO t1
                      left join BD_CMS_CUSTOMER_VALIDATE t2
                        on t1.contract_id = t2.contract_id
                       and t1.business_partner_id = t2.business_partner_id
                       and t1.business_partner_role_cde = t2.business_partner_role_cde
                       and t1.phone_type_cde = t2.phone_type_cde
                       and t1.phone_seq = t2.phone_seq
                      left join BD_TELNBR_MEMO t5
                        on t1.contract_id = t5.contract_id
                       and t1.phone_nbr = t5.tel_nbr
                     where t1.contract_id = :contractId
                       and (t2.is_validate = 'Y' or t2.is_validate is null)
                    union all
                    select t3.business_partner_role_cde,
                           t3.business_partner_role,
                           t3.business_partner_name,
                           t3.phone_type,
                           t3.phone_nbr,
                           t3.area_code,
                           t6.memo
                      from BD_WCS_CUSTOMER_PHONE_INFO t3
                      left join BD_CMS_CUSTOMER_VALIDATE t4 on t3.id = t4.id
                      left join BD_TELNBR_MEMO t6
                        on t3.contract_id = t6.contract_id
                       and t3.phone_nbr = t6.tel_nbr
                     where t3.contract_id = :contractId
                       and t3.business_partner_role != 'others'
                       and (t3.status != '2' or t3.status is null)
                       and (t4.is_validate = 'Y' or t4.is_validate is null)
                  )
                 order by business_partner_role_cde
                """, new MapSqlParameterSource().addValue("contractId", contractId)).stream()
                .map(row -> new CaseInfoContactDto(
                        asString(row, "ROLECODE"),
                        asString(row, "ROLENAME"),
                        asString(row, "CUSTOMERNAME"),
                        null,
                        "PHONE",
                        asString(row, "CONTACTTYPE"),
                        asString(row, "CONTACTVALUE"),
                        asString(row, "AREACODE"),
                        asString(row, "MEMO"),
                        true))
                .toList());

        rows.addAll(queryRows("""
                select business_partner_role_cde as roleCode,
                       business_partner_role as roleName,
                       business_partner_name as customerName,
                       'ADDRESS' as contactKind,
                       address_type as contactType,
                       address_detail as contactValue
                  from (
                    select t1.business_partner_role_cde,
                           t1.business_partner_role,
                           t1.business_partner_name,
                           t1.address_type,
                           t1.address_detail
                      from BD_CMS_CUSTOMER_ADDRESS_INFO t1
                      left join BD_CMS_CUSTOMER_VALIDATE t2
                        on t1.contract_id = t2.contract_id
                       and t1.business_partner_id = t2.business_partner_id
                       and t1.business_partner_role_cde = t2.business_partner_role_cde
                       and t1.address_type_cde = t2.address_type_cde
                     where t1.contract_id = :contractId
                       and (t2.is_validate = 'Y' or t2.is_validate is null)
                    union all
                    select t3.business_partner_role_cde,
                           t3.business_partner_role,
                           t3.business_partner_name,
                           t3.address_type,
                           t3.address_detail
                      from BD_WCS_CUSTOMER_ADDRESS_INFO t3
                      left join BD_CMS_CUSTOMER_VALIDATE t4 on t3.id = t4.id
                     where t3.contract_id = :contractId
                       and t3.business_partner_role != 'others'
                       and (t3.status != '2' or t3.status is null)
                       and (t4.is_validate = 'Y' or t4.is_validate is null)
                  )
                 order by business_partner_role_cde
                """, new MapSqlParameterSource().addValue("contractId", contractId)).stream()
                .map(row -> new CaseInfoContactDto(
                        asString(row, "ROLECODE"),
                        asString(row, "ROLENAME"),
                        asString(row, "CUSTOMERNAME"),
                        null,
                        "ADDRESS",
                        asString(row, "CONTACTTYPE"),
                        asString(row, "CONTACTVALUE"),
                        null,
                        null,
                        false))
                .toList());
        return rows;
    }

    private List<CaseInfoCustomerDto> queryCustomers(String caseId, boolean cbisVisible) {
        return queryRows("""
                select bc.ROLE_CDE as roleCode,
                       bc.ROLE_DSC as roleName,
                       bm.BUSINESS_PARTNER_NME as customerName,
                       bi.GENDER_STS as gender,
                       idType.ID_CARD_DSC as idType,
                       bm.BUSINESS_PARTNER_NBR as idNumber,
                       oc.OCCUPATION_DSC as occupation,
                       company.BUSINESS_PARTNER_NME as unitName,
                       lc.LOAN_CLASSIFICATION_DSC as loanClassification
                  from CM_CASE_SUM cs
                  left join CONTRACT ct on cs.CONTRACT_ID = ct.CONTRACT_ID
                  left join CONTRACT_BP cb on cs.CONTRACT_ID = cb.CONTRACT_ID
                  left join BP_ROLE br on cb.BUSINESS_PARTNER_ID = br.BUSINESS_PARTNER_ID
                  left join BP_ROLE_CODE bc on br.ROLE_CDE = bc.ROLE_CDE
                  left join BP_INDIVIDUAL bi on cb.BUSINESS_PARTNER_ID = bi.BUSINESS_PARTNER_ID
                  left join ID_CARD_TYPE idType on idType.ID_CARD_CDE = bi.ID_TYPE_CDE
                  left join OCCUPATION_CODE oc on bi.OCCUPATION_CDE = oc.OCCUPATION_CDE
                  left join LOAN_CLASSIFICATION_CODE lc on ct.LOAN_CLASSIFICATION_CDE = lc.LOAN_CLASSIFICATION_CDE
                  left join BP_MAIN bm on cb.BUSINESS_PARTNER_ID = bm.BUSINESS_PARTNER_ID
                  left join BP_RELATIONSHIP relation
                    on bm.BUSINESS_PARTNER_ID = relation.BP_SECONDARY_ID
                   and relation.RELATIONSHIP_CDE = '00001'
                  left join BP_MAIN company on company.BUSINESS_PARTNER_ID = relation.BP_PRIMARY_ID
                 where cs.CASE_ID = :caseId
                   and cb.ROLE_CDE in ('00003','00004','00005')
                """, new MapSqlParameterSource().addValue("caseId", caseId)).stream()
                .map(row -> new CaseInfoCustomerDto(
                        asString(row, "ROLECODE"),
                        asString(row, "ROLENAME"),
                        asString(row, "CUSTOMERNAME"),
                        asString(row, "GENDER"),
                        asString(row, "IDTYPE"),
                        asString(row, "IDNUMBER"),
                        asString(row, "OCCUPATION"),
                        asString(row, "UNITNAME"),
                        asString(row, "LOANCLASSIFICATION"),
                        cbisVisible))
                .toList();
    }

    private List<CaseInfoOtherContactDto> queryOtherContacts(String caseId, String contractId) {
        if (!StringUtils.hasText(caseId) || !StringUtils.hasText(contractId)) {
            return List.of();
        }
        return queryRows("""
                select role, name, phoneType, areaCode, phoneNumber
                  from (
                    select roleData.role as role,
                           bm.BUSINESS_PARTNER_NME as name,
                           phoneTypeCode.PHONE_TYPE_DSC as phoneType,
                           phone.AREA_CDE as areaCode,
                           phone.PHONE_NBR as phoneNumber
                      from (
                        select cb.BUSINESS_PARTNER_ID as businessPartnerId,
                               brc.ROLE_DSC as role
                          from CONTRACT_BP cb
                          join BP_ROLE_CODE brc on brc.ROLE_CDE = cb.ROLE_CDE
                         where cb.CONTRACT_ID = :contractId
                           and cb.ROLE_CDE not in ('00003','00004','00005')
                        union
                        select case
                                   when relation.BP_PRIMARY_ID = cs.BUSINESS_PARTNER_ID then relation.BP_SECONDARY_ID
                                   else relation.BP_PRIMARY_ID
                               end as businessPartnerId,
                               relationCode.RELATIONSHIP_DSC as role
                          from CM_CASE_SUM cs
                          join BP_RELATIONSHIP relation
                            on relation.BP_PRIMARY_ID = cs.BUSINESS_PARTNER_ID
                            or relation.BP_SECONDARY_ID = cs.BUSINESS_PARTNER_ID
                          join RELATIONSHIP_CODE relationCode
                            on relationCode.RELATIONSHIP_CDE = relation.RELATIONSHIP_CDE
                         where cs.CASE_ID = :caseId
                      ) roleData
                      join BP_PHONE phone on phone.BUSINESS_PARTNER_ID = roleData.businessPartnerId
                      left join PHONE_TYPE_CODE phoneTypeCode on phoneTypeCode.PHONE_TYPE_CDE = phone.PHONE_TYPE_CDE
                      left join BP_MAIN bm on bm.BUSINESS_PARTNER_ID = roleData.businessPartnerId
                    union all
                    select wp.BUSINESS_PARTNER_ROLE as role,
                           wp.BUSINESS_PARTNER_NAME as name,
                           wp.PHONE_TYPE as phoneType,
                           wp.AREA_CODE as areaCode,
                           wp.PHONE_NBR as phoneNumber
                      from BD_WCS_CUSTOMER_PHONE_INFO wp
                     where wp.CONTRACT_ID = :contractId
                       and wp.BUSINESS_PARTNER_ROLE_CDE not in ('00003','00004','00005')
                    union all
                    select '其他联系电话 Employer' as role,
                           employment.NME as name,
                           phoneTypeCode.PHONE_TYPE_DSC as phoneType,
                           '' as areaCode,
                           employment.PHN_NUMB as phoneNumber
                      from CONTRACT_BP cb
                      join BP_EMPLOYMENT employment on employment.BP_SECONDARY_ID = cb.BUSINESS_PARTNER_ID
                      left join PHONE_TYPE_CODE phoneTypeCode on phoneTypeCode.PHONE_TYPE_CDE = employment.EXTR_CODE
                     where cb.ROLE_CDE = '00003'
                       and cb.CONTRACT_ID = :contractId
                       and employment.NME is not null
                    union all
                    select '--' as role,
                           otherPerson.NAME_CH as name,
                           '手机 Mobile Phone' as phoneType,
                           '--' as areaCode,
                           otherPerson.MOBILE_NBR as phoneNumber
                      from CONTRACT contract
                      join CONTRACT_BP contractBp on contractBp.CONTRACT_ID = contract.CONTRACT_ID
                      join BP_OTHR_CNCT_PRSN otherPerson on otherPerson.BUSINESS_PARTNER_ID = contractBp.BUSINESS_PARTNER_ID
                     where contract.CONTRACT_ID = :contractId
                       and contractBp.ROLE_CDE = '00003'
                  )
                 where phoneNumber is not null
                """, new MapSqlParameterSource()
                .addValue("caseId", caseId)
                .addValue("contractId", contractId)).stream()
                .map(row -> new CaseInfoOtherContactDto(
                        asString(row, "ROLE"),
                        asString(row, "NAME"),
                        asString(row, "PHONETYPE"),
                        asString(row, "AREACODE"),
                        asString(row, "PHONENUMBER")))
                .toList();
    }

    private CaseInfoStrawBuyerDto queryStrawBuyer(String caseId) {
        try {
            Map<String, Object> row = jdbcTemplate.queryForMap("""
                    select HAS_STRAWBUYER as strawBuyerFlag,
                           STRAWBUYER_NAME as strawBuyerName,
                           STRAWBUYER_ID_NUMBER as idNumber,
                           STRAWBUYER_CONTACT_PHONE as contactPhone,
                           STRAWBUYER_RESIDENTIAL_ADDRESS as residentialAddress,
                           STRAWBUYER_WORK_ADDRESS as workAddress,
                           STRAWBUYER_UNIT_ADDRESS as unitAddress
                      from BD_STRAW_BUYER
                     where CASE_ID = :caseId
                    """, new MapSqlParameterSource().addValue("caseId", caseId));
            return new CaseInfoStrawBuyerDto(
                    asString(row, "STRAWBUYERFLAG"),
                    asString(row, "STRAWBUYERNAME"),
                    asString(row, "IDNUMBER"),
                    asString(row, "CONTACTPHONE"),
                    asString(row, "RESIDENTIALADDRESS"),
                    asString(row, "WORKADDRESS"),
                    asString(row, "UNITADDRESS"));
        } catch (EmptyResultDataAccessException ex) {
            return new CaseInfoStrawBuyerDto("无", "无", "无", "无", "无", "无", "无");
        }
    }

    private List<CaseInfoKeyValueDto> buildOverdueInfo(Map<String, Object> row, String contractId) {
        String overdueDate = queryOne("""
                select min(to_char(due_dte, 'YYYY-MM-DD')) as overdueDate
                  from REPAYMENT_PLAN
                 where contract_id = :contractId
                   and (settle_amt < rental_amt or (settle_amt is null and rental_amt > 0))
                """, new MapSqlParameterSource().addValue("contractId", contractId), "OVERDUEDATE");
        String currentTermOverdueDays = queryOne("""
                select case
                           when rp.SETTLE_AMT is null then greatest(trunc(sysdate) - trunc(rp.DUE_DTE), 0)
                           else 0
                       end as currentTermOverdueDays
                  from REPAYMENT_PLAN rp
                 where rp.CONTRACT_ID = :contractId
                   and rp.RENTAL_ID = (
                       select max(CURR_RENTAL_ID - 1)
                         from CM_CASE_SUM
                        where CONTRACT_ID = :contractId
                   )
                """, new MapSqlParameterSource().addValue("contractId", contractId), "CURRENTTERMOVERDUEDAYS");
        String rentalAmount = queryOne("""
                select to_char(RENTAL_AMT) as rentalAmount
                  from REPAYMENT_PLAN
                 where CONTRACT_ID = :contractId
                   and RENTAL_ID = (
                       select max(CURR_RENTAL_ID)
                         from CM_CASE_SUM
                        where CONTRACT_ID = :contractId
                   )
                """, new MapSqlParameterSource().addValue("contractId", contractId), "RENTALAMOUNT");
        return List.of(
                kv("逾期日期", overdueDate),
                kv("本次逾期天数", asString(row, "OVERDUEDAYS")),
                kv("本期逾期天数", currentTermOverdueDays),
                kv("最近一次还款日期", asString(row, "LASTPAIDDATE")),
                kv("最近一次还款金额", asString(row, "LASTPAIDAMOUNT")),
                highlightedKv("逾期应收款总计", asString(row, "TOTALOVERDUEAMOUNT")),
                kv("逾期本金总计", asString(row, "OVERDUEPRINCIPAL")),
                kv("到期利息总计", asString(row, "OVERDUEINTEREST")),
                kv("未偿催收工本费", asString(row, "OVERDUECHARGE")),
                kv("逾期罚息总计", asString(row, "PENALTYAMOUNT")),
                kv("月还款金额", rentalAmount),
                kv("逾期月还款总额", asString(row, "RENTALTOTALODAMOUNT")),
                kv("未到期本金", asString(row, "OUTSTANDINGPRINCIPAL")),
                kv("剩余本金总额", asString(row, "RESIDUEPRINCIPALAMT")),
                kv("次期应收利息", null),
                kv("收车费", asString(row, "PARKINGFEE")),
                kv("诉讼费", null),
                kv("待分配金额", null),
                kv("其它应收费用", null),
                kv("当天E.T结清金额", null),
                kv("提前结清补偿金", null),
                kv("补偿金参考", null),
                kv("提前结清补偿金费率", asString(row, "ETCHARGERATE")),
                kv("补偿金参考费率", asString(row, "ETCHARGEREFERRATE")));
    }

    private List<CaseInfoKeyValueDto> buildContractInfo(Map<String, Object> row) {
        return List.of(
                kv("合同状态", asString(row, "CONTRACTSTATUS")),
                kv("贷款产品", asString(row, "FINANCIALPRODUCT")),
                kv("省份", asString(row, "PROVINCENAME")),
                kv("城市", asString(row, "CITYNAME")),
                kv("合同起始日期", asString(row, "CONTRACTSTARTDATE")),
                kv("合同终止日期", asString(row, "CONTRACTENDDATE")),
                kv("合同创建日期", asString(row, "CONTRACTCREATIONDATE")),
                kv("贷款金额", asString(row, "FINANCEDAMOUNT")),
                kv("出资比例", asString(row, "JOINTFINANCESHAREPERCENT")),
                kv("贷款期数", asString(row, "TERMS")),
                kv("首付比例", asString(row, "CASHDEPOSITPCT")),
                kv("贷款余额", asString(row, "RESIDUETOTALAMT")),
                kv("已偿还本金", asString(row, "TOTALPAIDPRINCIPAL")),
                kv("付款日", asString(row, "DIRECTDEBITDAY")),
                kv("利率", asString(row, "CREDITRATE")),
                kv("核销状态", decodeWriteOff(asString(row, "WRITEOFFFLAG"))),
                kv("百灵尾款", asString(row, "RESIDUALAMT")),
                kv("CMS合同欺诈标识", "wait cms to provide"),
                kv("百灵展期状态", asString(row, "BALLOONRESTRUCTURESTATUS")));
    }

    private List<CaseInfoKeyValueDto> buildAssetInfo(Map<String, Object> row) {
        return List.of(
                kv("车型", asString(row, "ASSETMODEL")),
                kv("车架号", asString(row, "VIN")),
                kv("车牌号", asString(row, "VEHICLEREGNO")),
                kv("收车方", asString(row, "COLLECTIONPART")),
                kv("收车时间", asString(row, "REPOSSDATE")),
                kv("发动机号", asString(row, "ENGINENO")),
                kv("车辆处置状态", decodeReposs(asString(row, "REPOSSTATUS"))),
                kv("牌照类型", decodeLicensePlateType(asString(row, "LICENSEPLATETYPE"))));
    }

    private List<CaseInfoKeyValueDto> queryDealerInfo(String contractId) {
        if (!StringUtils.hasText(contractId)) {
            return List.of();
        }
        try {
            Map<String, Object> row = jdbcTemplate.queryForMap("""
                    select dealer.DEALER_NAME as dealerName,
                           dealer.DEALER_ADDR as dealerAddress,
                           dealer.DEALER_PHONE as dealerPhone,
                           dealer.DEALER_CONTACT_NAME as contactName,
                           dealer.DEALER_CONTACT_PHONE as contactPhone,
                           dealer.IS_HELP_COLLECTION as helpCollection
                      from CONTRACT contract
                      join BD_DEALER dealer on contract.BP_DEALER_ID = dealer.DEALER_ID
                     where contract.CONTRACT_ID = :contractId
                    """, new MapSqlParameterSource().addValue("contractId", contractId));
            return List.of(
                    kv("经销商名称", asString(row, "DEALERNAME")),
                    kv("经销商地址", asString(row, "DEALERADDRESS")),
                    kv("联系电话", asString(row, "DEALERPHONE")),
                    kv("联系人", asString(row, "CONTACTNAME")),
                    kv("联系人电话", asString(row, "CONTACTPHONE")),
                    kv("是否提供停放车辆", asString(row, "HELPCOLLECTION")));
        } catch (EmptyResultDataAccessException ex) {
            return List.of();
        }
    }

    private List<CaseInfoKeyValueDto> buildCaseFlags(Map<String, Object> row) {
        return List.of(
                kv("欺诈标识", asString(row, "FRAUDNAME")),
                kv("诉讼标识", decodeLitigation(asString(row, "LITIGATIONFLAG"))),
                kv("核销标识", decodeWriteOff(asString(row, "WRITEOFFFLAG"))),
                kv("外包标识", asString(row, "OUTSOURCINGFLAG")),
                kv("ABS标识", asString(row, "ABSFLAG")),
                kv("VPS标识", asString(row, "VPSFLAG")),
                kv("敏感客户群标识", asString(row, "CLIENTGROUPNAME")),
                kv("停催标识", asString(row, "PAUSECOLLECTIONFLAG")),
                kv("收车标识", decodeReposs(asString(row, "REPOSSTATUS"))),
                kv("核销不再追偿标识", asString(row, "NCAWRITEOFFFLAG")),
                kv("GAP标识", asString(row, "GAPINSURANCEFLAG")),
                kv("免抵押标识", asString(row, "MORTGAGEFLAG")),
                kv("是否强制入催", "00".equals(asString(row, "REASONCODE")) ? "Y" : null),
                kv("M1风险等级", asString(row, "RISKLEVEL")),
                kv("M1催收评分", asString(row, "SCORECARD")),
                kv("M2风险等级", asString(row, "M2RISKLEVEL")),
                kv("M2催收评分", asString(row, "M2SCORECARD")),
                kv("是否放款给第三方", asString(row, "PAYTOOTHERIND")),
                kv("死亡标识", asString(row, "DEATHFLAG")));
    }

    private List<CaseInfoAccountDto> queryPaymentAccounts(String caseId) {
        return queryRows("""
                select bm.BUSINESS_PARTNER_NME as payerName,
                       bank.ACCOUNT_NBR as accountNumber,
                       primaryBp.BUSINESS_PARTNER_NME as bankName,
                       secondaryBp.BUSINESS_PARTNER_NME as branchName,
                       to_char(bank.EXECUTION_DTE, 'YYYY-MM-DD') as executeDate
                  from CM_CASE_SUM cs
                  join BP_MAIN bm on cs.BUSINESS_PARTNER_ID = bm.BUSINESS_PARTNER_ID
                  left join BP_BANK bank on cs.BUSINESS_PARTNER_ID = bank.BUSINESS_PARTNER_ID
                  left join BP_MAIN primaryBp on primaryBp.BUSINESS_PARTNER_ID = bank.BP_PRIMARY_ID
                  left join BP_MAIN secondaryBp on secondaryBp.BUSINESS_PARTNER_ID = bank.BP_SECONDARY_ID
                 where cs.CASE_ID = :caseId
                   and bank.ACCOUNT_NBR is not null
                 order by bank.EXECUTION_DTE
                """, new MapSqlParameterSource().addValue("caseId", caseId)).stream()
                .map(row -> new CaseInfoAccountDto(
                        asString(row, "PAYERNAME"),
                        asString(row, "ACCOUNTNUMBER"),
                        asString(row, "BANKNAME"),
                        asString(row, "BRANCHNAME"),
                        asString(row, "EXECUTEDATE")))
                .toList();
    }

    private List<CaseInfoParallelTaskDto> queryParallelTasks(String caseId, String taskId) {
        return queryRows("""
                select category.TASK_CATEGORY_NAME_CN as taskCategory,
                       position.POSITION_NAME as positionName,
                       task.USER_ID as userId
                  from TH_RU_TASK task
                  left join TH_TASK_CATEGORY category on category.TASK_CATEGORY_ID = task.TASK_CATEGORY_ID
                  left join SM_POSITION position on position.POSITION_ID = task.POSITION_ID
                 where task.CASE_ID = :caseId
                   and task.CLOSED_TIME is null
                   and (:taskId is null or task.TASK_ID <> :taskId)
                """, new MapSqlParameterSource()
                .addValue("caseId", caseId)
                .addValue("taskId", blankToNull(taskId))).stream()
                .map(row -> new CaseInfoParallelTaskDto(
                        asString(row, "TASKCATEGORY"),
                        asString(row, "POSITIONNAME"),
                        asString(row, "USERID")))
                .toList();
    }

    private List<CaseInfoCollectionScriptDto> queryCollectionScripts(String taskCategoryId) {
        if (!StringUtils.hasText(taskCategoryId)) {
            return List.of();
        }
        return queryRows("""
                select template.CONTENT_TEMPLATE_ID as templateId,
                       template.CONTENT_TEMPLATE_NAME as templateName,
                       template.CONTENT_TEMPLATE_DOCUMENT as content
                  from TM_CONTENT_TEMPLATE template
                 where template.CONTENT_TYPE_ID = '00001'
                   and exists (
                       select 1
                         from TMP_TASK_AUTH auth
                        where auth.TEMPLATE_ID = template.CONTENT_TEMPLATE_ID
                          and auth.TASK_CATEGORY_ID = :taskCategoryId
                   )
                 order by template.CONTENT_TEMPLATE_ID
                """, new MapSqlParameterSource().addValue("taskCategoryId", taskCategoryId)).stream()
                .map(row -> new CaseInfoCollectionScriptDto(
                        asString(row, "TEMPLATEID"),
                        asString(row, "TEMPLATENAME"),
                        asString(row, "CONTENT")))
                .toList();
    }

    private boolean canViewCbis(String positionId) {
        if (!StringUtils.hasText(positionId)) {
            return false;
        }
        Long count = jdbcTemplate.queryForObject("""
                select count(1)
                  from SM_SYSTEM_PARAM param
                  join SM_ROLE_POSITION rolePosition
                    on instr(',' || param.PARAM_VALUE || ',', ',' || rolePosition.ROLE_ID || ',') > 0
                 where param.PARAM_NAME = 'SYS_PARAM_CBIS_ROLE'
                   and rolePosition.POSITION_ID = :positionId
                """, new MapSqlParameterSource().addValue("positionId", positionId), Long.class);
        return count != null && count > 0;
    }

    private List<Map<String, Object>> queryRows(String sql, MapSqlParameterSource params) {
        return jdbcTemplate.queryForList(sql, params);
    }

    private String queryOne(String sql, MapSqlParameterSource params, String key) {
        try {
            return asString(jdbcTemplate.queryForMap(sql, params), key);
        } catch (EmptyResultDataAccessException ex) {
            return null;
        }
    }

    private CaseInfoKeyValueDto kv(String label, String value) {
        return new CaseInfoKeyValueDto(label, blankToNull(value), false);
    }

    private CaseInfoKeyValueDto highlightedKv(String label, String value) {
        return new CaseInfoKeyValueDto(label, blankToNull(value), true);
    }

    private String decodeWriteOff(String value) {
        return switch (String.valueOf(value)) {
            case "Y" -> "已核销";
            case "W" -> "核销中";
            case "B" -> "待核销审批";
            default -> "无";
        };
    }

    private String decodeReposs(String value) {
        return switch (String.valueOf(value)) {
            case "Y" -> "已收车";
            case "P" -> "已放车";
            case "N" -> "未收车";
            default -> blankToNull(value);
        };
    }

    private String decodeLicensePlateType(String value) {
        return "C".equalsIgnoreCase(blankToNull(value)) ? "公司牌" : "个人牌";
    }

    private String decodeLitigation(String value) {
        return switch (String.valueOf(value)) {
            case "Y" -> "Y";
            case "W" -> "等待回传";
            default -> blankToNull(value);
        };
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("CASE_INFO_INVALID_REQUEST", message);
        }
        return value.trim();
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

    private String asString(Map<String, Object> row, String key) {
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
        return Objects.toString(value, null);
    }
}
