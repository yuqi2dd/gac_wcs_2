package com.worldline.wcs.web.casemanager.collectiontasks.tabs.caseinfo;

import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.cases.ContractSum;
import com.worldline.wcs.base.jpa.cases.ContractSumRepository;
import com.worldline.wcs.base.jpa.cms.GacContract;
import com.worldline.wcs.base.jpa.cms.GacContractRepository;
import com.worldline.wcs.base.jpa.repossessionentry.RepossEntry;
import com.worldline.wcs.base.jpa.repossessionentry.RepossEntryRepository;
import com.worldline.wcs.base.jpa.strawbuyer.StrawBuyer;
import com.worldline.wcs.base.jpa.strawbuyer.StrawBuyerRepository;
import com.worldline.wcs.base.model.WcsException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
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
public class CaseInfoTabService {

    private static final String DATE_FORMAT = "yyyy-MM-dd";

    private final CaseSumNewRepository caseSumNewRepository;
    private final ContractSumRepository contractSumRepository;
    private final GacContractRepository gacContractRepository;
    private final StrawBuyerRepository strawBuyerRepository;
    private final RepossEntryRepository repossEntryRepository;
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public CaseInfoTabService(
            CaseSumNewRepository caseSumNewRepository,
            ContractSumRepository contractSumRepository,
            GacContractRepository gacContractRepository,
            StrawBuyerRepository strawBuyerRepository,
            RepossEntryRepository repossEntryRepository,
            NamedParameterJdbcTemplate jdbcTemplate) {
        this.caseSumNewRepository = caseSumNewRepository;
        this.contractSumRepository = contractSumRepository;
        this.gacContractRepository = gacContractRepository;
        this.strawBuyerRepository = strawBuyerRepository;
        this.repossEntryRepository = repossEntryRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public CaseInfoTabDto detail(String caseId, String taskId, String taskCategoryId, String positionId) {
        String normalizedCaseId = requireText(caseId, "caseId 不能为空");
        CaseSumNew caseSum = caseSumNewRepository.findById(normalizedCaseId)
                .orElseThrow(() -> new WcsException("CASE_INFO_NOT_FOUND", "案件不存在"));
        GacContract contract = caseSum.getContractId() == null
                ? null
                : gacContractRepository.findById(caseSum.getContractId()).orElse(null);
        ContractSum contractSum = caseSum.getContractId() == null
                ? null
                : contractSumRepository.findFirstByContractId(caseSum.getContractId()).orElse(null);
        StrawBuyer strawBuyer = strawBuyerRepository.findFirstByCaseId(normalizedCaseId).orElse(null);
        RepossEntry repossEntry = repossEntryRepository.findFirstByCaseId(normalizedCaseId).orElse(null);

        return new CaseInfoTabDto(
                buildHeader(caseSum, contract, contractSum, positionId),
                loadContactGroups(normalizedCaseId, caseSum.getContractId()),
                loadCustomers(normalizedCaseId, isCbisVisible(positionId)),
                loadOtherPhones(caseSum.getBusinessPartnerId(), caseSum.getContractId()),
                buildOverdueInfo(caseSum),
                buildStrawBuyerInfo(strawBuyer),
                buildContractInfo(caseSum, contract, contractSum),
                buildAssetInfo(caseSum, repossEntry),
                loadBankAccounts(normalizedCaseId),
                loadParallelTasks(normalizedCaseId, taskId),
                loadScripts(taskCategoryId),
                disabledActions(caseSum));
    }

    private CaseInfoTabDto.HeaderInfo buildHeader(CaseSumNew caseSum, GacContract contract, ContractSum contractSum, String positionId) {
        Map<String, Object> joint = queryFirst("""
                select bm.BUSINESS_PARTNER_NME as jointBank,
                       ca.JNT_FINC_SHRG_PCNT as jointPercent
                  from CONTRACT c
                  left join CONTRACT_ASSET ca on ca.CONTRACT_ID = c.CONTRACT_ID
                  left join BP_MAIN bm on bm.BUSINESS_PARTNER_ID = c.JNT_FNCR_BP_ID
                 where c.CONTRACT_ID = :contractId
                """, params().addValue("contractId", caseSum.getContractId()));
        return new CaseInfoTabDto.HeaderInfo(
                caseSum.getCaseId(),
                stringValue(caseSum.getContractId()),
                firstNonBlank(caseSum.getContractNo(), contract == null ? null : contract.getExternalContractNbr()),
                contract == null ? null : contract.getProposalNbr(),
                contractSum == null ? null : contractSum.getFpGroupNme(),
                caseSum.getJlFlag(),
                get(joint, "JOINTBANK"),
                boolText(isCbisVisible(positionId)));
    }

    private List<CaseInfoTabDto.ContactGroup> loadContactGroups(String caseId, Long contractId) {
        Map<String, CustomerSeed> seeds = loadCustomerSeeds(caseId);
        Map<String, List<CaseInfoTabDto.ContactItem>> groupedItems = new LinkedHashMap<>();

        // 旧 JSP 将 CMS/WCS 两套联系电话 UNION ALL 后再按角色+姓名合并展示，这里保留同样的过滤条件和排序。
        for (Map<String, Object> row : jdbcTemplate.queryForList("""
                select * from (
                    select t1.BUSINESS_PARTNER_ROLE_CDE as roleCode,
                           t1.BUSINESS_PARTNER_ROLE as roleName,
                           t1.BUSINESS_PARTNER_NAME as customerName,
                           t1.PHONE_TYPE as phoneType,
                           t1.PHONE_TYPE_CDE as phoneTypeCode,
                           t1.PHONE_NBR as phoneNo,
                           t1.AREA_CODE as areaCode,
                           t5.MEMO as memo
                      from BD_CMS_CUSTOMER_PHONE_INFO t1
                      left join BD_CMS_CUSTOMER_VALIDATE t2
                        on t1.CONTRACT_ID = t2.CONTRACT_ID
                       and t1.BUSINESS_PARTNER_ID = t2.BUSINESS_PARTNER_ID
                       and t1.BUSINESS_PARTNER_ROLE_CDE = t2.BUSINESS_PARTNER_ROLE_CDE
                       and t1.PHONE_TYPE_CDE = t2.PHONE_TYPE_CDE
                       and t1.PHONE_SEQ = t2.PHONE_SEQ
                      left join BD_TELNBR_MEMO t5
                        on t1.CONTRACT_ID = t5.CONTRACT_ID
                       and t1.PHONE_NBR = t5.TEL_NBR
                     where t1.CONTRACT_ID = :contractId
                       and (t2.IS_VALIDATE = 'Y' or t2.IS_VALIDATE is null)
                    union all
                    select t3.BUSINESS_PARTNER_ROLE_CDE as roleCode,
                           t3.BUSINESS_PARTNER_ROLE as roleName,
                           t3.BUSINESS_PARTNER_NAME as customerName,
                           t3.PHONE_TYPE as phoneType,
                           t3.PHONE_TYPE_CDE as phoneTypeCode,
                           t3.PHONE_NBR as phoneNo,
                           t3.AREA_CODE as areaCode,
                           t6.MEMO as memo
                      from BD_WCS_CUSTOMER_PHONE_INFO t3
                      left join BD_CMS_CUSTOMER_VALIDATE t4 on t3.ID = t4.ID
                      left join BD_TELNBR_MEMO t6
                        on t3.CONTRACT_ID = t6.CONTRACT_ID
                       and t3.PHONE_NBR = t6.TEL_NBR
                     where t3.CONTRACT_ID = :contractId
                       and t3.BUSINESS_PARTNER_ROLE <> 'others'
                       and (t3.STATUS <> '2' or t3.STATUS is null)
                       and (t4.IS_VALIDATE = 'Y' or t4.IS_VALIDATE is null)
                ) order by roleCode asc
                """, params().addValue("contractId", contractId))) {
            String key = contactKey(get(row, "ROLECODE"), get(row, "CUSTOMERNAME"));
            seeds.putIfAbsent(key, new CustomerSeed(get(row, "ROLENAME"), get(row, "CUSTOMERNAME"), null, null, null, null, null, null, null));
            groupedItems.computeIfAbsent(key, ignored -> new ArrayList<>()).add(new CaseInfoTabDto.ContactItem(
                    get(row, "PHONETYPE"),
                    get(row, "PHONETYPECODE"),
                    get(row, "PHONENO"),
                    get(row, "AREACODE"),
                    "PHONE",
                    get(row, "MEMO"),
                    phoneSensitiveType(get(row, "PHONETYPECODE"))));
        }

        // 地址列表与联系电话合并在同一“客户联系信息”表中，kind 用于前端保持旧页行语义。
        for (Map<String, Object> row : jdbcTemplate.queryForList("""
                select * from (
                    select t1.BUSINESS_PARTNER_ROLE_CDE as roleCode,
                           t1.BUSINESS_PARTNER_ROLE as roleName,
                           t1.BUSINESS_PARTNER_NAME as customerName,
                           t1.ADDRESS_TYPE as addressType,
                           t1.ADDRESS_DETAIL as addressDetail
                      from BD_CMS_CUSTOMER_ADDRESS_INFO t1
                      left join BD_CMS_CUSTOMER_VALIDATE t2
                        on t1.CONTRACT_ID = t2.CONTRACT_ID
                       and t1.BUSINESS_PARTNER_ID = t2.BUSINESS_PARTNER_ID
                       and t1.BUSINESS_PARTNER_ROLE_CDE = t2.BUSINESS_PARTNER_ROLE_CDE
                       and t1.ADDRESS_TYPE_CDE = t2.ADDRESS_TYPE_CDE
                     where t1.CONTRACT_ID = :contractId
                       and (t2.IS_VALIDATE = 'Y' or t2.IS_VALIDATE is null)
                    union all
                    select t3.BUSINESS_PARTNER_ROLE_CDE as roleCode,
                           t3.BUSINESS_PARTNER_ROLE as roleName,
                           t3.BUSINESS_PARTNER_NAME as customerName,
                           t3.ADDRESS_TYPE as addressType,
                           t3.ADDRESS_DETAIL as addressDetail
                      from BD_WCS_CUSTOMER_ADDRESS_INFO t3
                      left join BD_CMS_CUSTOMER_VALIDATE t4 on t3.ID = t4.ID
                     where t3.CONTRACT_ID = :contractId
                       and t3.BUSINESS_PARTNER_ROLE <> 'others'
                       and (t3.STATUS <> '2' or t3.STATUS is null)
                       and (t4.IS_VALIDATE = 'Y' or t4.IS_VALIDATE is null)
                ) order by roleCode asc
                """, params().addValue("contractId", contractId))) {
            String key = contactKey(get(row, "ROLECODE"), get(row, "CUSTOMERNAME"));
            seeds.putIfAbsent(key, new CustomerSeed(get(row, "ROLENAME"), get(row, "CUSTOMERNAME"), null, null, null, null, null, null, null));
            groupedItems.computeIfAbsent(key, ignored -> new ArrayList<>()).add(new CaseInfoTabDto.ContactItem(
                    get(row, "ADDRESSTYPE"),
                    null,
                    get(row, "ADDRESSDETAIL"),
                    null,
                    "ADDRESS",
                    null,
                    "address"));
        }

        List<CaseInfoTabDto.ContactGroup> result = new ArrayList<>();
        for (Map.Entry<String, CustomerSeed> entry : seeds.entrySet()) {
            CustomerSeed seed = entry.getValue();
            result.add(new CaseInfoTabDto.ContactGroup(
                    seed.role(),
                    seed.name(),
                    genderLabel(seed.gender()),
                    groupedItems.getOrDefault(entry.getKey(), List.of())));
        }
        return result;
    }

    private Map<String, CustomerSeed> loadCustomerSeeds(String caseId) {
        Map<String, CustomerSeed> seeds = new LinkedHashMap<>();
        for (Map<String, Object> row : jdbcTemplate.queryForList("""
                select bc.ROLE_CDE as roleCode,
                       bc.ROLE_DSC as roleName,
                       bm.BUSINESS_PARTNER_NME as customerName,
                       bm.BUSINESS_PARTNER_NBR as idNo,
                       bi.GENDER_STS as gender,
                       (select ID_CARD_DSC from ID_CARD_TYPE where ID_CARD_CDE = bi.ID_TYPE_CDE) as idType,
                       oc.OCCUPATION_DSC as occupation,
                       company.BUSINESS_PARTNER_NME as unitName,
                       lc.LOAN_CLASSIFICATION_DSC as fiveLevel,
                       case
                         when bi.ID_TYPE_CDE = '00001' then '10'
                         when bi.ID_TYPE_CDE = '00003' then '2'
                         when bi.ID_TYPE_CDE = '00004' then '3'
                         when bi.ID_TYPE_CDE = '00005' then '5'
                         when bi.ID_TYPE_CDE = '00006' then '7'
                         when bi.ID_TYPE_CDE = '00007' then '6'
                         else ''
                       end as cbisIdType
                  from CM_CASE_SUM cs
                  left join CONTRACT ct on cs.CONTRACT_ID = ct.CONTRACT_ID
                  left join CONTRACT_BP cb on cs.CONTRACT_ID = cb.CONTRACT_ID
                  left join BP_ROLE br on cb.BUSINESS_PARTNER_ID = br.BUSINESS_PARTNER_ID
                  left join BP_ROLE_CODE bc on br.ROLE_CDE = bc.ROLE_CDE
                  left join BP_INDIVIDUAL bi on cb.BUSINESS_PARTNER_ID = bi.BUSINESS_PARTNER_ID
                  left join OCCUPATION_CODE oc on bi.OCCUPATION_CDE = oc.OCCUPATION_CDE
                  left join LOAN_CLASSIFICATION_CODE lc on ct.LOAN_CLASSIFICATION_CDE = lc.LOAN_CLASSIFICATION_CDE
                  left join BP_MAIN bm on cb.BUSINESS_PARTNER_ID = bm.BUSINESS_PARTNER_ID
                  left join BP_RELATIONSHIP relation on bm.BUSINESS_PARTNER_ID = relation.BP_SECONDARY_ID and relation.RELATIONSHIP_CDE = '00001'
                  left join BP_MAIN company on company.BUSINESS_PARTNER_ID = relation.BP_PRIMARY_ID
                 where cs.CASE_ID = :caseId
                   and cb.ROLE_CDE in ('00003','00004','00005')
                """, params().addValue("caseId", caseId))) {
            String key = contactKey(get(row, "ROLECODE"), get(row, "CUSTOMERNAME"));
            seeds.put(key, new CustomerSeed(
                    get(row, "ROLENAME"),
                    get(row, "CUSTOMERNAME"),
                    get(row, "GENDER"),
                    get(row, "IDTYPE"),
                    get(row, "IDNO"),
                    get(row, "OCCUPATION"),
                    get(row, "UNITNAME"),
                    get(row, "FIVELEVEL"),
                    get(row, "CBISIDTYPE")));
        }
        return seeds;
    }

    private List<CaseInfoTabDto.CustomerInfo> loadCustomers(String caseId, boolean cbisVisible) {
        return loadCustomerSeeds(caseId).values().stream()
                .map(seed -> new CaseInfoTabDto.CustomerInfo(
                        seed.name(),
                        seed.idType(),
                        seed.idNo(),
                        seed.occupation(),
                        seed.unit(),
                        seed.fiveLevel(),
                        seed.cbisIdType(),
                        boolText(cbisVisible)))
                .toList();
    }

    private List<CaseInfoTabDto.OtherPhone> loadOtherPhones(Long businessPartnerId, Long contractId) {
        if (businessPartnerId == null || contractId == null) {
            return List.of();
        }
        Map<String, CaseInfoTabDto.OtherPhone> preferred = new LinkedHashMap<>();
        Map<String, CaseInfoTabDto.OtherPhone> relationshipFallback = new LinkedHashMap<>();

        List<Map<String, Object>> contractRoles = jdbcTemplate.queryForList("""
                select cb.BUSINESS_PARTNER_ID as id,
                       brc.ROLE_DSC as role
                  from CONTRACT_BP cb
                  join BP_ROLE_CODE brc on brc.ROLE_CDE = cb.ROLE_CDE
                 where cb.ROLE_CDE not in ('00003','00004','00005')
                   and cb.CONTRACT_ID = :contractId
                """, params().addValue("contractId", contractId));
        addPhonesByPartner(contractRoles, preferred, relationshipFallback);

        List<Map<String, Object>> relationRoles = jdbcTemplate.queryForList("""
                select (case when br.BP_PRIMARY_ID = :businessPartnerId then br.BP_SECONDARY_ID else br.BP_PRIMARY_ID end) as id,
                       rc.RELATIONSHIP_DSC as role,
                       br.RELATIONSHIP_CDE as code
                  from BP_RELATIONSHIP br
                  join RELATIONSHIP_CODE rc on br.RELATIONSHIP_CDE = rc.RELATIONSHIP_CDE
                 where br.BP_PRIMARY_ID = :businessPartnerId
                    or br.BP_SECONDARY_ID = :businessPartnerId
                """, params().addValue("businessPartnerId", businessPartnerId));
        for (Map<String, Object> relation : relationRoles) {
            Object partnerId = rawValue(relation, "id");
            if (partnerId == null || isContractParty(contractId, partnerId)) {
                continue;
            }
            addPhonesByPartner(List.of(relation), preferred, relationshipFallback);
        }

        mergeOtherPhones(preferred, relationshipFallback, jdbcTemplate.queryForList("""
                select wp.BUSINESS_PARTNER_ROLE as role,
                       wp.BUSINESS_PARTNER_NAME as name,
                       wp.PHONE_TYPE as phoneType,
                       wp.AREA_CODE as areaNo,
                       wp.PHONE_NBR as phoneNo
                  from BD_WCS_CUSTOMER_PHONE_INFO wp
                 where wp.BUSINESS_PARTNER_ROLE_CDE not in ('00003','00004','00005')
                   and wp.CONTRACT_ID = :contractId
                """, params().addValue("contractId", contractId)));

        mergeOtherPhones(preferred, relationshipFallback, jdbcTemplate.queryForList("""
                select '雇主Employer' as role,
                       be.NME as name,
                       ptc.PHONE_TYPE_DSC as phoneType,
                       '' as areaNo,
                       be.PHN_NUMB as phoneNo
                  from CONTRACT_BP cb
                  join BP_EMPLOYMENT be on cb.BUSINESS_PARTNER_ID = be.BP_SECONDARY_ID
                  left join PHONE_TYPE_CODE ptc on be.EXTR_CODE = ptc.PHONE_TYPE_CDE
                 where cb.ROLE_CDE = '00003'
                   and cb.CONTRACT_ID = :contractId
                   and be.NME is not null
                """, params().addValue("contractId", contractId)));

        mergeOtherPhones(preferred, relationshipFallback, jdbcTemplate.queryForList("""
                select '--' as role,
                       bc.NAME_CH as name,
                       '手机 Mobile Phone' as phoneType,
                       '--' as areaNo,
                       bc.MOBILE_NBR as phoneNo
                  from CONTRACT c
                  join CONTRACT_BP cba on c.CONTRACT_ID = cba.CONTRACT_ID
                  join BP_OTHR_CNCT_PRSN bc on bc.BUSINESS_PARTNER_ID = cba.BUSINESS_PARTNER_ID
                 where c.CONTRACT_ID = :contractId
                   and cba.ROLE_CDE = '00003'
                   and bc.MOBILE_NBR is not null
                """, params().addValue("contractId", contractId)));

        for (Map.Entry<String, CaseInfoTabDto.OtherPhone> entry : relationshipFallback.entrySet()) {
            preferred.putIfAbsent(entry.getKey(), entry.getValue());
        }
        return new ArrayList<>(preferred.values());
    }

    private List<CaseInfoTabDto.LabelValue> buildOverdueInfo(CaseSumNew caseSum) {
        // 逾期金额口径对应旧 CaseWebAction.actViewCaseInfo 与 TaskHelper：简单 CM_CASE_SUM 字段直接取值，
        // ET 结清、预收利息、待分配金额、诉讼费按旧 SQL/公式集中计算，避免改变展示结果。
        ContractSum contractSum = caseSum.getContractId() == null
                ? null
                : contractSumRepository.findFirstByContractId(caseSum.getContractId()).orElse(null);
        BigDecimal preInterest = loadPreInterest(caseSum);
        BigDecimal etCharge = contractSum == null || contractSum.getEtCharge() == null
                ? BigDecimal.ZERO
                : contractSum.getEtCharge();
        BigDecimal etChargeReference = contractSum == null ? null : contractSum.getEtChargeRefer();
        BigDecimal unallocatedAmt = loadUnallocatedAmt(caseSum.getContractId());
        BigDecimal otherFee = nullToZero(caseSum.getOdChargeAmt())
                .subtract(nullToZero(caseSum.getRespossFeeAmt()))
                .subtract(nullToZero(caseSum.getOdCollFeeAmt()))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal etAmt = etCharge
                .add(nullToZero(preInterest))
                .add(nullToZero(caseSum.getTotalOdAmt()))
                .add(nullToZero(caseSum.getUnduePrincipalAmt()))
                .subtract(nullToZero(unallocatedAmt));
        return List.of(
                item("逾期日期", displayFlagAware(caseSum, loadOverdueDate(caseSum.getContractId()), "")),
                item("本次逾期天数", displayFlagAware(caseSum, stringValue(caseSum.getOverdueDD()), "0")),
                item("本期逾期天数", displayFlagAware(caseSum, stringValue(loadCurrentTermOverdueDays(caseSum)), "0")),
                item("最近一次还款日期", format(caseSum.getLastPaidDate())),
                item("最近一次还款金额", caseSum.getLastPaidAmt()),
                item("逾期应收款总计", writeOffAware(caseSum, caseSum.getTotalOdAmt()), null, true),
                item("逾期本金总计", writeOffAware(caseSum, caseSum.getOdPricipalAmt())),
                item("到期利息总计", writeOffAware(caseSum, caseSum.getOdInterestAmt())),
                item("未偿催收工本费", writeOffAware(caseSum, caseSum.getOdCollFeeAmt())),
                item("逾期罚息总计", writeOffAware(caseSum, caseSum.getOdPenaltyAmt())),
                item("月还款金额", loadCurrentRentalAmount(caseSum)),
                item("逾期月还款总额", writeOffAware(caseSum, caseSum.getRentalTotalOdAmt())),
                item("未到期本金", writeOffAware(caseSum, caseSum.getUnduePrincipalAmt())),
                item("剩余本金总额", writeOffAware(caseSum, caseSum.getResiduePrincipalAmt())),
                item("次期应收利息", writeOffAware(caseSum, preInterest)),
                item("收车费", writeOffSuffix(caseSum, caseSum.getRespossFeeAmt())),
                item("诉讼费", writeOffSuffix(caseSum, loadLitigationFee(caseSum.getCaseId()))),
                item("待分配金额", writeOffAware(caseSum, unallocatedAmt)),
                item("其它应收费用", writeOffAware(caseSum, otherFee)),
                item("当天E.T结清金额", writeOffAware(caseSum, etAmt)),
                item("提前结清补偿金", writeOffAware(caseSum, etCharge)),
                item("补偿金参考", writeOffAware(caseSum, etChargeReference)),
                item("提前结清补偿金", contractSum == null ? null : contractSum.getEtChargeRate()),
                item("补偿金参考", contractSum == null ? null : contractSum.getEtChargeReferRate()));
    }

    private String loadOverdueDate(Long contractId) {
        if (contractId == null) {
            return "";
        }
        return firstNonBlank(loadScalar("""
                select min(to_char(due_dte, 'yyyy-MM-dd')) as overdueDate
                  from REPAYMENT_PLAN t
                 where t.CONTRACT_ID = :contractId
                   and (t.SETTLE_AMT < t.RENTAL_AMT or (t.SETTLE_AMT is null and t.RENTAL_AMT > 0))
                """, contractId), "");
    }

    private BigDecimal loadCurrentRentalAmount(CaseSumNew caseSum) {
        if (caseSum.getContractId() == null || caseSum.getCurrRentalId() == null) {
            return null;
        }
        return loadAmount("""
                select RENTAL_AMT
                  from REPAYMENT_PLAN
                 where CONTRACT_ID = :contractId
                   and RENTAL_ID = :rentalId
                """, params()
                .addValue("contractId", caseSum.getContractId())
                .addValue("rentalId", caseSum.getCurrRentalId()));
    }

    private int loadCurrentTermOverdueDays(CaseSumNew caseSum) {
        if (caseSum.getContractId() == null || caseSum.getCurrRentalId() == null) {
            return 0;
        }
        Map<String, Object> row = queryFirst("""
                select SETTLE_AMT as settleAmt,
                       DUE_DTE as dueDate
                  from REPAYMENT_PLAN
                 where CONTRACT_ID = :contractId
                   and RENTAL_ID = :rentalId
                """, params()
                .addValue("contractId", caseSum.getContractId())
                .addValue("rentalId", caseSum.getCurrRentalId() - 1));
        if (row.isEmpty() || StringUtils.hasText(get(row, "SETTLEAMT"))) {
            return 0;
        }
        Date dueDate = dateValue(rawValue(row, "dueDate"));
        Date businessDate = loadBusinessDate();
        if (dueDate == null || businessDate == null) {
            return 0;
        }
        long diff = (businessDate.getTime() - dueDate.getTime()) / (24L * 60L * 60L * 1000L);
        return (int) Math.max(diff, 0);
    }

    private BigDecimal loadPreInterest(CaseSumNew caseSum) {
        if (caseSum.getContractId() == null || caseSum.getCurrRentalId() == null) {
            return BigDecimal.ZERO;
        }
        Integer rentalId = caseSum.getCurrRentalId();
        String businessDay = loadBusinessDay();
        if (StringUtils.hasText(caseSum.getPaymentDD())
                && StringUtils.hasText(businessDay)
                && intValue(businessDay) == intValue(caseSum.getPaymentDD())) {
            rentalId = rentalId + 1;
        }
        BigDecimal amount = loadAmount("""
                select INTEREST_AMT
                  from RENTAL_AMORTIZATION_SCHEDULE
                 where CONTRACT_ID = :contractId
                   and RENTAL_ID = :rentalId
                """, params()
                .addValue("contractId", caseSum.getContractId())
                .addValue("rentalId", rentalId));
        return amount == null ? BigDecimal.ZERO : amount;
    }

    private BigDecimal loadUnallocatedAmt(Long contractId) {
        if (contractId == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal amount = loadAmount("""
                select sum(rp.UNALLOCATED_AMT) as unallocatedAmt
                  from RECEIVABLE_PAID rp, CM_CASE_SUM c
                 where NVL(rp.RECEIPT_STS, 'XXXXX') <> upper('C')
                   and NVL(rp.RECEIPT_TYP, 'XXXXX') not in ('7')
                   and ((rp.RECEIPT_TYP in ('R','E') and rp.CONTRACT_REFERENCE_ID = c.CONTRACT_ID)
                        or (rp.RECEIPT_TYP not in ('R','E') and rp.CONTRACT_ID = c.CONTRACT_ID))
                   and c.CONTRACT_ID = :contractId
                """, contractId);
        return amount == null ? BigDecimal.ZERO : amount.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal loadLitigationFee(String caseId) {
        if (!StringUtils.hasText(caseId)) {
            return BigDecimal.ZERO;
        }
        BigDecimal amount = loadAmount("""
                select sum(plf.FEE_AMOUNT) as fee
                  from PM_LITIGA_FEE plf
                 where plf.CASE_ID = :caseId
                   and plf.FEE_TYPE in ('F1','F2','F10','F13')
                """, params().addValue("caseId", caseId));
        return amount == null ? BigDecimal.ZERO : amount;
    }

    private Date loadBusinessDate() {
        Object value = queryScalar("select CURR_DATE from SM_CUTOVER where CASE_TYPE_ID = '0001'", null);
        Date date = dateValue(value);
        return date == null ? new Date() : date;
    }

    private String loadBusinessDay() {
        return firstNonBlank(
                loadScalar("select to_char(CURR_DATE, 'DD') from SM_CUTOVER where CASE_TYPE_ID = '0001'", null),
                new SimpleDateFormat("dd").format(new Date()));
    }

    private List<CaseInfoTabDto.LabelValue> buildStrawBuyerInfo(StrawBuyer strawBuyer) {
        return List.of(
                item("代购标识", strawBuyer == null ? null : strawBuyer.getHasStrawbuyer()),
                item("代购人姓名", strawBuyer == null ? null : strawBuyer.getStrawbuyerName(), "name"),
                item("身份证号", strawBuyer == null ? null : strawBuyer.getStrawbuyerIdNumber(), "idCard"),
                item("联系电话", strawBuyer == null ? null : strawBuyer.getStrawbuyerContactPhone(), "phone"),
                item("居住地址", strawBuyer == null ? null : strawBuyer.getStrawbuyerResidentialAddress(), "address"),
                item("工作地址", strawBuyer == null ? null : strawBuyer.getStrawbuyerWorkAddress(), "address"),
                item("单位地址", strawBuyer == null ? null : strawBuyer.getStrawbuyerUnitAddress(), "address"));
    }

    private List<CaseInfoTabDto.LabelValue> buildContractInfo(CaseSumNew caseSum, GacContract contract, ContractSum contractSum) {
        return List.of(
                item("合同状态", caseSum.getRequestStatusDsc()),
                item("贷款产品", caseSum.getFinancialProductNme()),
                item("省份", caseSum.getStateNme()),
                item("城市", caseSum.getCityNme()),
                item("合同起始日期", contract == null ? null : format(contract.getContractStartDte())),
                item("合同终止日期", contract == null ? null : format(contract.getContractEndDte())),
                item("合同创建日期", contract == null ? null : format(contract.getContractCreationDte())),
                item("贷款金额", caseSum.getFinancedAmt()),
                item("出资比例", loadJointPercent(caseSum.getContractId())),
                item("贷款期数", caseSum.getRentalTerms()),
                item("首付比例", caseSum.getCashDepositPct()),
                item("贷款余额", caseSum.getResidueTotalAmt()),
                item("已偿还本金", caseSum.getTotalPaidPrincipal()),
                item("付款日", caseSum.getPaymentDD()),
                item("利率", loadAmount("select ACTUAL_RTE from FINANCIAL_AGREEMENT where CONTRACT_ID = :contractId", caseSum.getContractId())),
                item("核销状态", resolveWriteOff(caseSum.getWriteOffFlag())),
                item("百灵尾款", caseSum.getResidualAmt()),
                item("CMS合同欺诈标识", "wait cms to provide"),
                item("百灵展期状态", firstNonBlank(
                        contractSum == null ? null : contractSum.getBalloonRestructureStatus(),
                        caseSum.getBalloonRestructureStatus())),
                item("ABS标识",
                        firstNonBlank(loadScalar("select ABS_PROJECT from CONTRACT where CONTRACT_ID = :contractId", caseSum.getContractId()), caseSum.getAbsFlag()),
                        null,
                        true),
                item("GAP标识", caseSum.getGapInsuranceFlag(), null, true));
    }

    private List<CaseInfoTabDto.LabelValue> buildAssetInfo(CaseSumNew caseSum, RepossEntry repossEntry) {
        return List.of(
                item("车型", caseSum.getAssetModelDsc()),
                item("车架号", caseSum.getVinNbr()),
                item("车牌号", caseSum.getVehicleRegNbr()),
                item("收车方", repossEntry == null ? null : repossEntry.getCollectionPart()),
                item("收车时间", repossEntry == null ? format(caseSum.getRepossDate()) : format(repossEntry.getRepossDate())),
                item("发动机号", caseSum.getEngineNo()),
                item("收车标识", resolveReposs(caseSum.getRepossStatus())),
                item("牌照类型", loadScalar("select LICENSEPLATE from CONTRACT_CONFIGURATION where CONTRACT_ID = :contractId", caseSum.getContractId())));
    }

    private List<CaseInfoTabDto.BankAccount> loadBankAccounts(String caseId) {
        return jdbcTemplate.queryForList("""
                select bm.BUSINESS_PARTNER_NME as customerName,
                       bb.ACCOUNT_NBR as accountNo,
                       (select bpm.BUSINESS_PARTNER_NME from BP_MAIN bpm where bpm.BUSINESS_PARTNER_ID = bb.BP_PRIMARY_ID) as bankName,
                       (select bpm.BUSINESS_PARTNER_NME from BP_MAIN bpm where bpm.BUSINESS_PARTNER_ID = bb.BP_SECONDARY_ID) as branchName
                  from CM_CASE_SUM ccs
                  join BP_MAIN bm on ccs.BUSINESS_PARTNER_ID = bm.BUSINESS_PARTNER_ID
                  left join BP_BANK bb on ccs.BUSINESS_PARTNER_ID = bb.BUSINESS_PARTNER_ID
                 where ccs.CASE_ID = :caseId
                   and bb.ACCOUNT_NBR is not null
                 order by bb.EXECUTION_DTE
                """, params().addValue("caseId", caseId)).stream()
                .map(row -> new CaseInfoTabDto.BankAccount(
                        get(row, "CUSTOMERNAME"),
                        get(row, "ACCOUNTNO"),
                        get(row, "BANKNAME"),
                        get(row, "BRANCHNAME")))
                .toList();
    }

    private List<CaseInfoTabDto.ParallelTask> loadParallelTasks(String caseId, String taskId) {
        MapSqlParameterSource params = params().addValue("caseId", caseId);
        StringBuilder sql = new StringBuilder("""
                select task.TASK_CATEGORY_NAME as taskCategoryName,
                       p.POSITION_NAME as positionName,
                       task.USER_ID as userId
                  from TH_RU_TASK task
                  join SM_POSITION p on task.POSITION_ID = p.POSITION_ID
                 where task.CASE_ID = :caseId
                   and task.CLOSED_TIME is null
                """);
        if (StringUtils.hasText(taskId)) {
            sql.append(" and task.TASK_ID <> :taskId");
            params.addValue("taskId", taskId.trim());
        }
        return jdbcTemplate.queryForList(sql.toString(), params).stream()
                .map(row -> new CaseInfoTabDto.ParallelTask(
                        get(row, "TASKCATEGORYNAME"),
                        get(row, "POSITIONNAME"),
                        get(row, "USERID")))
                .toList();
    }

    private List<CaseInfoTabDto.ScriptTemplate> loadScripts(String taskCategoryId) {
        if (!StringUtils.hasText(taskCategoryId)) {
            return List.of();
        }
        return jdbcTemplate.queryForList("""
                select t.CONTENT_TEMPLATE_NAME as templateName,
                       t.CONTENT_TEMPLATE_DOCUMENT as content
                  from TM_CONTENT_TEMPLATE t
                  left join TMP_TASK_AUTH t2 on t.CONTENT_TEMPLATE_ID = t2.TEMPLATE_ID
                 where t2.TASK_CATEGORY_ID = :taskCategoryId
                   and t2.CONTENT_TYPE_ID = '1004'
                """, params().addValue("taskCategoryId", taskCategoryId.trim())).stream()
                .map(row -> new CaseInfoTabDto.ScriptTemplate(get(row, "TEMPLATENAME"), get(row, "CONTENT")))
                .toList();
    }

    private List<CaseInfoTabDto.DisabledAction> disabledActions(CaseSumNew caseSum) {
        return List.of(
                new CaseInfoTabDto.DisabledAction("relatedContract", "查看关联合同", "旧弹窗尚未迁移"),
                new CaseInfoTabDto.DisabledAction("softPhone", "拨打", "呼叫中心控件尚未迁移"),
                new CaseInfoTabDto.DisabledAction("cbis", "CBIS信息", "PBC/CBIS旧弹窗尚未迁移"),
                new CaseInfoTabDto.DisabledAction("tbox", "查看车联网", "TBox旧页面尚未迁移"));
    }

    private boolean isCbisVisible(String positionId) {
        if (!StringUtils.hasText(positionId)) {
            return false;
        }
        String cbisRoleIds = loadSystemParam("CBIS_ROLE");
        if (!StringUtils.hasText(cbisRoleIds)) {
            cbisRoleIds = loadSystemParam("SYS_PARAM_CBIS_ROLE");
        }
        if (!StringUtils.hasText(cbisRoleIds)) {
            return false;
        }
        List<Map<String, Object>> roles = jdbcTemplate.queryForList(
                "select ROLE_ID as roleId from SM_ROLE_POSITION where POSITION_ID = :positionId",
                params().addValue("positionId", positionId.trim()));
        for (Map<String, Object> role : roles) {
            String roleId = get(role, "ROLEID");
            if (roleId != null && cbisRoleIds.contains(roleId)) {
                return true;
            }
        }
        return false;
    }

    private String loadSystemParam(String paramId) {
        return loadScalar("select PARAM_VALUE from SM_SYSTEM_PARAM where PARAM_NAME = :value", paramId);
    }

    private String loadVpsShow(CaseSumNew caseSum) {
        if ("F".equals(caseSum.getVpsFlag())) {
            return "";
        }
        if (!"T".equals(caseSum.getVpsFlag())) {
            return null;
        }
        return loadScalar("""
                select bp.BUSINESS_PARTNER_NME
                  from BP_MAIN bp, CM_CASE_SUM cc, INSURANCE_POLICY_DETAIL ipd
                 where bp.BUSINESS_PARTNER_ID = ipd.VPS_BP_ID
                   and cc.CONTRACT_ID = ipd.CONTRACT_ID
                   and cc.CASE_ID = :value
                """, caseSum.getCaseId());
    }

    private String loadOutsourceFlag(String caseId) {
        String flag = loadScalar("""
                select case when sum(case when STATUS = 'A' then 1 else 0 end) > 0 then 'Y' else 'N' end
                  from PM_OUTSOURCE_CASE
                 where CASE_ID = :value
                """, caseId);
        return firstNonBlank(flag, "N");
    }

    private String loadFraudNames(String fraudCode) {
        if (!StringUtils.hasText(fraudCode)) {
            return null;
        }
        List<String> names = jdbcTemplate.queryForList("""
                select FRAUD_NAME as fraudName
                  from CT_FRAUD
                 where ORDER_ID is not null
                   and FRAUD_ID in (select column_value from table(split(:fraudCode)))
                """, params().addValue("fraudCode", fraudCode.trim())).stream()
                .map(row -> get(row, "FRAUDNAME"))
                .filter(Objects::nonNull)
                .toList();
        return String.join(";", names);
    }

    private String loadClientGroupName(String clientGroupCode) {
        if (!StringUtils.hasText(clientGroupCode)) {
            return null;
        }
        return loadScalar("select CLIENT_GROUP_NAME from CT_SENSITIVE_CLIENT_GROUP where CLIENT_GROUP_ID = :value", clientGroupCode);
    }

    private String loadJointPercent(Long contractId) {
        if (contractId == null) {
            return null;
        }
        return loadScalar("""
                select JNT_FINC_SHRG_PCNT
                  from CONTRACT_ASSET
                 where CONTRACT_ID = :contractId
                """, contractId);
    }

    private BigDecimal loadAmount(String sql, Object value) {
        Object result = queryScalar(sql, value);
        return amountValue(result);
    }

    private BigDecimal loadAmount(String sql, MapSqlParameterSource params) {
        Object result = queryScalar(sql, params);
        return amountValue(result);
    }

    private BigDecimal amountValue(Object result) {
        if (result instanceof BigDecimal decimal) {
            return decimal;
        }
        if (result instanceof Number number) {
            return BigDecimal.valueOf(number.doubleValue());
        }
        if (result != null && StringUtils.hasText(result.toString())) {
            return new BigDecimal(result.toString());
        }
        return null;
    }

    private String loadScalar(String sql, Object value) {
        Object result = queryScalar(sql, value);
        return result == null ? null : String.valueOf(result);
    }

    private Object queryScalar(String sql, Object value) {
        String paramName = sql.contains(":contractId") ? "contractId" : sql.contains(":caseId") ? "caseId" : "value";
        return queryScalar(sql, params().addValue(paramName, value));
    }

    private Object queryScalar(String sql, MapSqlParameterSource params) {
        try {
            return jdbcTemplate.queryForObject(sql, params, Object.class);
        } catch (EmptyResultDataAccessException ignored) {
            return null;
        }
    }

    private Map<String, Object> queryFirst(String sql, MapSqlParameterSource params) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, params);
        return rows.isEmpty() ? Map.of() : rows.get(0);
    }

    private CaseInfoTabDto.LabelValue item(String label, Object value) {
        return item(label, value, null, false);
    }

    private CaseInfoTabDto.LabelValue item(String label, Object value, String sensitiveType) {
        return item(label, value, sensitiveType, false);
    }

    private CaseInfoTabDto.LabelValue item(String label, Object value, String sensitiveType, boolean highlight) {
        return new CaseInfoTabDto.LabelValue(label, stringValue(value), sensitiveType, highlight);
    }

    private String writeOffAware(CaseSumNew caseSum, Object value) {
        if ("Y".equals(caseSum.getWriteOffFlag())) {
            return stringValue(value) == null ? null : stringValue(value) + "（已核销）";
        }
        if ("24".equals(caseSum.getRequestStatusCde()) || "25".equals(caseSum.getRequestStatusCde())) {
            return "0";
        }
        return stringValue(value);
    }

    private String writeOffSuffix(CaseSumNew caseSum, Object value) {
        if ("Y".equals(caseSum.getWriteOffFlag())) {
            return stringValue(value) == null ? null : stringValue(value) + "（已核销）";
        }
        return stringValue(value);
    }

    private String displayFlagAware(CaseSumNew caseSum, String value, String hiddenValue) {
        return "Y".equals(caseSum.getDisplayFlag()) ? value : hiddenValue;
    }

    private String resolveWriteOff(String flag) {
        return switch (blank(flag)) {
            case "Y" -> "已核销";
            case "B" -> "待核销审批";
            case "W" -> "核销中";
            case "E" -> "CMS已核销通过";
            default -> "未核销";
        };
    }

    private String resolveReposs(String flag) {
        return switch (blank(flag)) {
            case "Y" -> "已拖车";
            case "P" -> "已放车";
            default -> "未拖车";
        };
    }

    private String phoneSensitiveType(String phoneTypeCode) {
        return "00003".equals(phoneTypeCode) ? "phone" : "landline";
    }

    private String genderLabel(String gender) {
        return "M".equalsIgnoreCase(gender) ? "男" : "女";
    }

    private BigDecimal nullToZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private int intValue(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    private String contactKey(String roleCode, String name) {
        return (blank(roleCode) + blank(name)).toLowerCase(Locale.ROOT);
    }

    private void addPhonesByPartner(
            List<Map<String, Object>> partners,
            Map<String, CaseInfoTabDto.OtherPhone> preferred,
            Map<String, CaseInfoTabDto.OtherPhone> relationshipFallback) {
        for (Map<String, Object> partner : partners) {
            Object partnerId = rawValue(partner, "id");
            if (partnerId == null) {
                continue;
            }
            mergeOtherPhones(preferred, relationshipFallback, jdbcTemplate.queryForList("""
                    select :role as role,
                           bm.BUSINESS_PARTNER_NME as name,
                           ptc.PHONE_TYPE_DSC as phoneType,
                           bp.AREA_CDE as areaNo,
                           bp.PHONE_NBR as phoneNo,
                           :code as relationCode
                      from BP_PHONE bp
                      left join PHONE_TYPE_CODE ptc on bp.PHONE_TYPE_CDE = ptc.PHONE_TYPE_CDE
                      left join BP_MAIN bm on bm.BUSINESS_PARTNER_ID = bp.BUSINESS_PARTNER_ID
                     where bp.BUSINESS_PARTNER_ID = :partnerId
                    """, params()
                    .addValue("role", get(partner, "ROLE"))
                    .addValue("code", get(partner, "CODE"))
                    .addValue("partnerId", partnerId)));
        }
    }

    private void mergeOtherPhones(
            Map<String, CaseInfoTabDto.OtherPhone> preferred,
            Map<String, CaseInfoTabDto.OtherPhone> relationshipFallback,
            List<Map<String, Object>> rows) {
        for (Map<String, Object> row : rows) {
            String phoneNo = get(row, "PHONENO");
            if (!StringUtils.hasText(phoneNo)) {
                continue;
            }
            CaseInfoTabDto.OtherPhone phone = new CaseInfoTabDto.OtherPhone(
                    get(row, "ROLE"),
                    get(row, "NAME"),
                    get(row, "PHONETYPE"),
                    get(row, "AREANO"),
                    phoneNo);
            String key = buildOtherPhoneKey(phone);
            if ("00010".equals(get(row, "RELATIONCODE"))) {
                relationshipFallback.putIfAbsent(key, phone);
            } else {
                preferred.putIfAbsent(key, phone);
            }
        }
    }

    private boolean isContractParty(Long contractId, Object partnerId) {
        return queryFirst("""
                select 1 as existing
                  from CONTRACT_BP
                 where CONTRACT_ID = :contractId
                   and BUSINESS_PARTNER_ID = :partnerId
                """, params()
                .addValue("contractId", contractId)
                .addValue("partnerId", partnerId)).containsKey("EXISTING");
    }

    private String buildOtherPhoneKey(CaseInfoTabDto.OtherPhone phone) {
        return (blank(phone.name()) + "|" + blank(phone.phoneType()) + "|" + blank(phone.phoneNo()))
                .toLowerCase(Locale.ROOT);
    }

    private String boolText(boolean value) {
        return value ? "Y" : "N";
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("CASE_INFO_BAD_REQUEST", message);
        }
        return value.trim();
    }

    private MapSqlParameterSource params() {
        return new MapSqlParameterSource();
    }

    private String get(Map<String, Object> row, String key) {
        return stringValue(rawValue(row, key));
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

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value;
            }
        }
        return null;
    }

    private String format(java.util.Date date) {
        return date == null ? null : new SimpleDateFormat(DATE_FORMAT).format(date);
    }

    private Date dateValue(Object value) {
        return value instanceof Date date ? date : null;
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

    private String blank(String value) {
        return value == null ? "" : value.trim();
    }

    private record CustomerSeed(
            String role,
            String name,
            String gender,
            String idType,
            String idNo,
            String occupation,
            String unit,
            String fiveLevel,
            String cbisIdType) {
    }
}
