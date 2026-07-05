package com.worldline.wcs.web.tabpage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.cases.ContractSum;
import com.worldline.wcs.base.jpa.cases.ContractSumRepository;
import com.worldline.wcs.base.jpa.cms.GacContract;
import com.worldline.wcs.base.jpa.cms.GacContractRepository;
import com.worldline.wcs.base.jpa.repossessionentry.RepossEntryRepository;
import com.worldline.wcs.base.jpa.strawbuyer.StrawBuyerRepository;
import com.worldline.wcs.base.service.system.SystemParamConstants;
import com.worldline.wcs.base.service.system.SystemParamLookupService;
import com.worldline.wcs.web.tabpage.caseinfo.CaseInfoTabDto;
import com.worldline.wcs.web.tabpage.caseinfo.CaseInfoTabService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@ExtendWith(MockitoExtension.class)
class CaseInfoTabServiceTest {

    @Mock
    private CaseSumNewRepository caseSumNewRepository;
    @Mock
    private ContractSumRepository contractSumRepository;
    @Mock
    private GacContractRepository gacContractRepository;
    @Mock
    private StrawBuyerRepository strawBuyerRepository;
    @Mock
    private RepossEntryRepository repossEntryRepository;
    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;
    @Mock
    private SystemParamLookupService systemParamLookupService;

    private CaseInfoTabService service;

    @BeforeEach
    void setUp() {
        service = new CaseInfoTabService(
                caseSumNewRepository,
                contractSumRepository,
                gacContractRepository,
                strawBuyerRepository,
                repossEntryRepository,
                jdbcTemplate,
                systemParamLookupService);
        when(jdbcTemplate.queryForList(anyString(), any(MapSqlParameterSource.class))).thenReturn(List.of());
        when(jdbcTemplate.queryForObject(anyString(), any(MapSqlParameterSource.class), any(Class.class))).thenReturn(null);
        when(contractSumRepository.findFirstByContractId(any())).thenReturn(Optional.empty());
    }

    @Test
    void detailReturnsHeaderWithLegacyFieldMeanings() {
        CaseSumNew caseSum = baseCase();
        ContractSum contractSum = new ContractSum();
        contractSum.setFpGroupNme("产品组A");
        GacContract contract = new GacContract();
        contract.setProposalNbr("APP-1");
        contract.setExternalContractNbr("CN-FALLBACK");
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(caseSum));
        when(contractSumRepository.findFirstByContractId(100L)).thenReturn(Optional.of(contractSum));
        when(gacContractRepository.findById(100L)).thenReturn(Optional.of(contract));
        when(strawBuyerRepository.findFirstByCaseId("CASE-1")).thenReturn(Optional.empty());
        when(repossEntryRepository.findFirstByCaseId("CASE-1")).thenReturn(Optional.empty());
        when(jdbcTemplate.queryForList(contains("select bm.BUSINESS_PARTNER_NME as jointBank"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.of("JOINTBANK", "合作银行A", "JOINTPERCENT", "40")));

        CaseInfoTabDto dto = service.detail("CASE-1", null, null, "POS-1");

        assertThat(dto.header().contractNo()).isEqualTo("CN001");
        assertThat(dto.header().applicationNo()).isEqualTo("APP-1");
        assertThat(dto.header().productGroup()).isEqualTo("产品组A");
        assertThat(dto.header().jointLoanFlag()).isEqualTo("Y");
        assertThat(dto.header().partnerBank()).isEqualTo("合作银行A");
    }

    @Test
    void detailKeepsOverdueOrderWriteOffTextAndHighlights() {
        CaseSumNew caseSum = baseCase();
        ContractSum contractSum = new ContractSum();
        contractSum.setEtCharge(new BigDecimal("7"));
        contractSum.setEtChargeRefer(new BigDecimal("8"));
        contractSum.setBalloonRestructureStatus("F");
        caseSum.setWriteOffFlag("Y");
        caseSum.setOdChargeAmt(new BigDecimal("10"));
        caseSum.setRespossFeeAmt(new BigDecimal("2"));
        caseSum.setOdCollFeeAmt(new BigDecimal("3"));
        caseSum.setTotalOdAmt(new BigDecimal("100"));
        caseSum.setUnduePrincipalAmt(new BigDecimal("50"));
        caseSum.setOdPricipalAmt(new BigDecimal("22"));
        caseSum.setOdInterestAmt(new BigDecimal("11"));
        caseSum.setOdPenaltyAmt(new BigDecimal("9"));
        caseSum.setRentalTotalOdAmt(new BigDecimal("88"));
        caseSum.setResiduePrincipalAmt(new BigDecimal("77"));
        caseSum.setGapInsuranceFlag("Y");
        caseSum.setAbsFlag("ABS-Y");
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(caseSum));
        when(contractSumRepository.findFirstByContractId(100L)).thenReturn(Optional.of(contractSum));
        when(gacContractRepository.findById(100L)).thenReturn(Optional.empty());
        when(strawBuyerRepository.findFirstByCaseId("CASE-1")).thenReturn(Optional.empty());
        when(repossEntryRepository.findFirstByCaseId("CASE-1")).thenReturn(Optional.empty());
        when(jdbcTemplate.queryForObject(contains("select JNT_FINC_SHRG_PCNT"), any(MapSqlParameterSource.class), any(Class.class)))
                .thenReturn("40");
        when(jdbcTemplate.queryForObject(contains("select ABS_PROJECT from CONTRACT"), any(MapSqlParameterSource.class), any(Class.class)))
                .thenReturn("ABS-PROJECT");

        CaseInfoTabDto dto = service.detail("CASE-1", "TASK-1", "CAT-1", "POS-1");

        assertThat(dto.overdueInfo()).extracting(CaseInfoTabDto.LabelValue::label).containsSequence(
                "逾期日期",
                "本次逾期天数",
                "本期逾期天数",
                "最近一次还款日期",
                "最近一次还款金额",
                "逾期应收款总计",
                "逾期本金总计",
                "到期利息总计",
                "未偿催收工本费",
                "逾期罚息总计");
        assertThat(dto.overdueInfo()).anySatisfy(item -> {
            if ("逾期应收款总计".equals(item.label())) {
                assertThat(item.value()).isEqualTo("100（已核销）");
                assertThat(item.highlight()).isTrue();
            }
        });
        assertThat(dto.overdueInfo()).anySatisfy(item -> {
            if ("次期应收利息".equals(item.label())) {
                assertThat(item.highlight()).isFalse();
            }
        });
        assertThat(dto.contractInfo()).anySatisfy(item -> {
            if ("ABS标识".equals(item.label())) {
                assertThat(item.value()).isEqualTo("ABS-PROJECT");
                assertThat(item.highlight()).isTrue();
            }
        });
        assertThat(dto.contractInfo()).anySatisfy(item -> {
            if ("GAP标识".equals(item.label())) {
                assertThat(item.value()).isEqualTo("Y");
                assertThat(item.highlight()).isTrue();
            }
        });
        assertThat(dto.contractInfo()).extracting(CaseInfoTabDto.LabelValue::label).containsSequence(
                "合同状态",
                "贷款产品",
                "省份",
                "城市",
                "合同起始日期",
                "合同终止日期",
                "合同创建日期",
                "贷款金额",
                "出资比例",
                "贷款期数",
                "首付比例",
                "贷款余额",
                "已偿还本金",
                "付款日",
                "利率",
                "核销状态",
                "百灵尾款",
                "CMS合同欺诈标识",
                "百灵展期状态");
        verify(jdbcTemplate).queryForList(contains("task.TASK_ID <> :taskId"), any(MapSqlParameterSource.class));
    }

    @Test
    void detailMapsContactsAndDeduplicatesOtherPhones() {
        CaseSumNew caseSum = baseCase();
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(caseSum));
        when(gacContractRepository.findById(100L)).thenReturn(Optional.empty());
        when(strawBuyerRepository.findFirstByCaseId("CASE-1")).thenReturn(Optional.empty());
        when(repossEntryRepository.findFirstByCaseId("CASE-1")).thenReturn(Optional.empty());
        when(jdbcTemplate.queryForList(contains("bc.ROLE_CDE as roleCode"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.of(
                        "ROLECODE", "00003",
                        "ROLENAME", "Borrower",
                        "CUSTOMERNAME", "张三",
                        "GENDER", "M",
                        "IDTYPE", "身份证",
                        "IDNO", "ID001",
                        "OCCUPATION", "职员",
                        "UNITNAME", "单位",
                        "FIVELEVEL", "正常",
                        "CBISIDTYPE", "10")));
        when(jdbcTemplate.queryForList(contains("BD_CMS_CUSTOMER_PHONE_INFO"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.of(
                        "ROLECODE", "00003",
                        "ROLENAME", "Borrower",
                        "CUSTOMERNAME", "张三",
                        "PHONETYPE", "手机",
                        "PHONETYPECODE", "00003",
                        "PHONENO", "13800000000")));
        when(jdbcTemplate.queryForList(contains("from CONTRACT_BP cb\n                  join BP_ROLE_CODE brc"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.of("ID", 200L, "ROLE", "亲属")));
        when(jdbcTemplate.queryForList(contains("from BP_RELATIONSHIP br"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.of("ID", 201L, "ROLE", "朋友", "CODE", "00010")));
        when(jdbcTemplate.queryForList(contains("from BP_PHONE bp"), any(MapSqlParameterSource.class)))
                .thenAnswer(invocation -> {
                    MapSqlParameterSource params = invocation.getArgument(1);
                    Object partnerId = params.getValue("partnerId");
                    if (Long.valueOf(200L).equals(partnerId)) {
                        return List.of(Map.of(
                                "ROLE", "亲属",
                                "NAME", "李四",
                                "PHONETYPE", "手机",
                                "AREANO", "021",
                                "PHONENO", "13900000000",
                                "RELATIONCODE", ""));
                    }
                    if (Long.valueOf(201L).equals(partnerId)) {
                        return List.of(Map.of(
                                "ROLE", "朋友",
                                "NAME", "李四",
                                "PHONETYPE", "手机",
                                "AREANO", "021",
                                "PHONENO", "13900000000",
                                "RELATIONCODE", "00010"));
                    }
                    return List.of();
                });
        when(jdbcTemplate.queryForList(contains("select 1 as existing"), any(MapSqlParameterSource.class))).thenReturn(List.of());

        CaseInfoTabDto dto = service.detail("CASE-1", null, null, "POS-1");

        assertThat(dto.customers()).hasSize(1);
        assertThat(dto.contactGroups()).hasSize(1);
        assertThat(dto.contactGroups().get(0).contacts()).hasSize(1);
        assertThat(dto.contactGroups().get(0).contacts().get(0).sensitiveType()).isEqualTo("phone");
        assertThat(dto.otherPhones()).singleElement().satisfies(phone -> {
            assertThat(phone.name()).isEqualTo("李四");
            assertThat(phone.role()).isEqualTo("亲属");
            assertThat(phone.phoneNo()).isEqualTo("13900000000");
        });
    }

    @Test
    void detailOmitsExecuteDateFromBankAccounts() {
        CaseSumNew caseSum = baseCase();
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(caseSum));
        when(gacContractRepository.findById(100L)).thenReturn(Optional.empty());
        when(strawBuyerRepository.findFirstByCaseId("CASE-1")).thenReturn(Optional.empty());
        when(repossEntryRepository.findFirstByCaseId("CASE-1")).thenReturn(Optional.empty());
        when(jdbcTemplate.queryForList(contains("from CM_CASE_SUM ccs"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.of(
                        "CUSTOMERNAME", "张三",
                        "ACCOUNTNO", "62220001",
                        "BANKNAME", "测试银行",
                        "BRANCHNAME", "沈阳支行")));

        CaseInfoTabDto dto = service.detail("CASE-1", null, null, "POS-1");

        assertThat(dto.bankAccounts()).singleElement().satisfies(account -> {
            assertThat(account.accountNo()).isEqualTo("62220001");
            assertThat(account.bankName()).isEqualTo("测试银行");
        });
    }

    @Test
    void detailMarksCbisVisibleWhenPositionMatchesConfiguredRole() {
        CaseSumNew caseSum = baseCase();
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(caseSum));
        when(gacContractRepository.findById(100L)).thenReturn(Optional.empty());
        when(strawBuyerRepository.findFirstByCaseId("CASE-1")).thenReturn(Optional.empty());
        when(repossEntryRepository.findFirstByCaseId("CASE-1")).thenReturn(Optional.empty());
        when(systemParamLookupService.getParamValue(SystemParamConstants.CBIS_ROLE)).thenReturn("ROLE001");
        when(jdbcTemplate.queryForList(contains("SM_ROLE_POSITION"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.of("ROLEID", "ROLE001")));

        CaseInfoTabDto dto = service.detail("CASE-1", null, null, "POS-1");

        assertThat(dto.header().canViewCbis()).isEqualTo("Y");
        assertThat(dto.customers()).singleElement().satisfies(customer ->
                assertThat(customer.canViewCbis()).isEqualTo("Y"));
    }

    private CaseSumNew baseCase() {
        CaseSumNew caseSum = new CaseSumNew();
        caseSum.setCaseId("CASE-1");
        caseSum.setContractId(100L);
        caseSum.setBusinessPartnerId(101L);
        caseSum.setContractNo("CN001");
        caseSum.setFinancialProductNme("贷款产品A");
        caseSum.setJlFlag("Y");
        caseSum.setRequestStatusCde("10");
        caseSum.setRequestStatusDsc("Current");
        caseSum.setWriteOffFlag("N");
        caseSum.setStateNme("辽宁");
        caseSum.setCityNme("沈阳");
        caseSum.setRentalTerms(36);
        caseSum.setPaymentDD("19");
        return caseSum;
    }
}
