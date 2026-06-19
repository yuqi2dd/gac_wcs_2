package com.worldline.wcs.web.casemanager.collectiontasks;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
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
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.caseinfo.CaseInfoTabDto;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.caseinfo.CaseInfoTabService;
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

    private CaseInfoTabService service;

    @BeforeEach
    void setUp() {
        service = new CaseInfoTabService(
                caseSumNewRepository,
                contractSumRepository,
                gacContractRepository,
                strawBuyerRepository,
                repossEntryRepository,
                jdbcTemplate);
        when(jdbcTemplate.queryForList(anyString(), any(MapSqlParameterSource.class))).thenReturn(List.of());
        when(contractSumRepository.findFirstByContractId(any())).thenReturn(Optional.empty());
    }

    @Test
    void detailReturnsCaseHeaderWhenOptionalSectionsAreEmpty() {
        CaseSumNew caseSum = baseCase();
        GacContract contract = new GacContract();
        contract.setProposalNbr("APP-1");
        contract.setExternalContractNbr("CN-FALLBACK");
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(caseSum));
        when(gacContractRepository.findById(100L)).thenReturn(Optional.of(contract));
        when(strawBuyerRepository.findFirstByCaseId("CASE-1")).thenReturn(Optional.empty());
        when(repossEntryRepository.findFirstByCaseId("CASE-1")).thenReturn(Optional.empty());

        CaseInfoTabDto dto = service.detail("CASE-1", null, null, "POS-1");

        assertThat(dto.header().contractNo()).isEqualTo("CN001");
        assertThat(dto.header().applicationNo()).isEqualTo("APP-1");
        assertThat(dto.contactGroups()).isEmpty();
        assertThat(dto.strawBuyerInfo()).extracting(CaseInfoTabDto.LabelValue::value).containsOnlyNulls();
    }

    @Test
    void detailKeepsWriteOffDisplayAndOtherFeeFormula() {
        CaseSumNew caseSum = baseCase();
        ContractSum contractSum = new ContractSum();
        contractSum.setEtCharge(new BigDecimal("7"));
        contractSum.setEtChargeRefer(new BigDecimal("8"));
        caseSum.setWriteOffFlag("Y");
        caseSum.setOdChargeAmt(new BigDecimal("10"));
        caseSum.setRespossFeeAmt(new BigDecimal("2"));
        caseSum.setOdCollFeeAmt(new BigDecimal("3"));
        caseSum.setTotalOdAmt(new BigDecimal("100"));
        caseSum.setUnduePrincipalAmt(new BigDecimal("50"));
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(caseSum));
        when(contractSumRepository.findFirstByContractId(100L)).thenReturn(Optional.of(contractSum));
        when(gacContractRepository.findById(100L)).thenReturn(Optional.empty());
        when(strawBuyerRepository.findFirstByCaseId("CASE-1")).thenReturn(Optional.empty());
        when(repossEntryRepository.findFirstByCaseId("CASE-1")).thenReturn(Optional.empty());

        CaseInfoTabDto dto = service.detail("CASE-1", "TASK-1", "CAT-1", "POS-1");

        assertThat(dto.overdueInfo()).anySatisfy(item -> {
            if ("逾期应收款总计".equals(item.label())) {
                assertThat(item.value()).isEqualTo("100（已核销）");
            }
        });
        assertThat(dto.overdueInfo()).anySatisfy(item -> {
            if ("其它应收费用".equals(item.label())) {
                assertThat(item.value()).isEqualTo("5（已核销）");
            }
        });
        assertThat(dto.overdueInfo()).anySatisfy(item -> {
            if ("未偿催收工本费".equals(item.label())) {
                assertThat(item.value()).isEqualTo("3（已核销）");
            }
        });
        assertThat(dto.overdueInfo()).anySatisfy(item -> {
            if ("当天E.T结清金额".equals(item.label())) {
                assertThat(item.value()).isEqualTo("157（已核销）");
            }
        });
        verify(jdbcTemplate).queryForList(contains("task.TASK_ID <> :taskId"), any(MapSqlParameterSource.class));
    }

    @Test
    void detailMapsContactsAndCustomerRows() {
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

        CaseInfoTabDto dto = service.detail("CASE-1", null, null, "POS-1");

        assertThat(dto.customers()).hasSize(1);
        assertThat(dto.contactGroups()).hasSize(1);
        assertThat(dto.contactGroups().get(0).contacts()).hasSize(1);
        assertThat(dto.contactGroups().get(0).contacts().get(0).sensitiveType()).isEqualTo("phone");
    }

    private CaseSumNew baseCase() {
        CaseSumNew caseSum = new CaseSumNew();
        caseSum.setCaseId("CASE-1");
        caseSum.setContractId(100L);
        caseSum.setContractNo("CN001");
        caseSum.setFinancialProductNme("产品");
        caseSum.setJlFlag("N");
        caseSum.setRequestStatusCde("10");
        caseSum.setWriteOffFlag("N");
        return caseSum;
    }
}
