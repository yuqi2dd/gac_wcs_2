package com.worldline.wcs.web.casemanager.collectiontasks;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.ddpayment.DdPaymentExportResult;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.ddpayment.DdPaymentTabDto;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.ddpayment.DdPaymentTabService;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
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
class DdPaymentTabServiceTest {

    @Mock
    private CaseSumNewRepository caseSumNewRepository;
    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;

    private DdPaymentTabService service;

    @BeforeEach
    void setUp() {
        service = new DdPaymentTabService(caseSumNewRepository, jdbcTemplate);
    }

    @Test
    void detailThrowsWhenCaseDoesNotExist() {
        when(caseSumNewRepository.findById("CASE-404")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.detail("CASE-404", "success", null, null, null))
                .isInstanceOf(WcsException.class)
                .hasMessage("案件不存在");
    }

    @Test
    void detailDefaultsToSuccessAndMapsRows() {
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(baseCase(100L)));
        when(jdbcTemplate.queryForList(anyString(), any(MapSqlParameterSource.class))).thenReturn(List.of(
                Map.of(
                        "VALUEDATE", Timestamp.valueOf(LocalDateTime.of(2026, 1, 15, 8, 0)),
                        "PAYMENTAMOUNT", new BigDecimal("2000.00"),
                        "PAYERNAME", "张三",
                        "BANKCODE", "BK01",
                        "PAYERACCOUNTNO", "622200012345",
                        "DEDUCTIONRESULT", "DirectDeposit",
                        "BANKMEMO", "",
                        "RECEIPTSTATUS", "C")));

        DdPaymentTabDto dto = service.detail("CASE-1", null, "TASK-1", "CAT-1", "POS-1");

        assertThat(dto.deductionResult()).isEqualTo("success");
        assertThat(dto.exportable()).isTrue();
        assertThat(dto.rows()).hasSize(1);
        assertThat(dto.rows().get(0).valueDate()).isEqualTo("2026-01-15");
        assertThat(dto.rows().get(0).paymentAmount()).isEqualTo("2000");
        assertThat(dto.rows().get(0).receiptStatus()).isEqualTo("C");
    }

    @Test
    void detailLoadsFailureRows() {
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(baseCase(100L)));
        when(jdbcTemplate.queryForList(anyString(), any(MapSqlParameterSource.class))).thenReturn(List.of(
                Map.of(
                        "VALUEDATE", Timestamp.valueOf(LocalDateTime.of(2026, 2, 1, 8, 0)),
                        "PAYMENTAMOUNT", new BigDecimal("500.00"),
                        "PAYERNAME", "李四",
                        "BANKCODE", "BK02",
                        "PAYERACCOUNTNO", "622200099999",
                        "DEDUCTIONRESULT", "00002",
                        "BANKMEMO", "余额不足",
                        "RECEIPTSTATUS", "")));

        DdPaymentTabDto dto = service.detail("CASE-1", "failure", null, null, null);

        assertThat(dto.deductionResult()).isEqualTo("failure");
        assertThat(dto.exportable()).isFalse();
        assertThat(dto.rows()).hasSize(1);
        assertThat(dto.rows().get(0).bankMemo()).isEqualTo("余额不足");
        assertThat(dto.rows().get(0).deductionResult()).isEqualTo("00002");
    }

    @Test
    void exportThrowsWhenFilterIsNotSuccess() {
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(baseCase(100L)));

        assertThatThrownBy(() -> service.export("CASE-1", "failure", null, null, null))
                .isInstanceOf(WcsException.class)
                .hasMessage("当前筛选条件不支持导出");
    }

    @Test
    void exportBuildsExcelFileForSuccessRows() {
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(baseCase(100L)));
        when(jdbcTemplate.queryForList(anyString(), any(MapSqlParameterSource.class))).thenReturn(List.of(
                Map.of(
                        "VALUEDATE", Timestamp.valueOf(LocalDateTime.of(2026, 1, 15, 8, 0)),
                        "PAYMENTAMOUNT", new BigDecimal("2000.00"),
                        "PAYERNAME", "张三",
                        "BANKCODE", "BK01",
                        "PAYERACCOUNTNO", "622200012345",
                        "DEDUCTIONRESULT", "DirectDeposit",
                        "BANKMEMO", "",
                        "RECEIPTSTATUS", "C")));

        DdPaymentExportResult result = service.export("CASE-1", "success", null, null, null);

        assertThat(result.fileName()).contains("CONT-1");
        assertThat(result.content()).isNotEmpty();
    }

    private CaseSumNew baseCase(Long contractId) {
        CaseSumNew caseSum = new CaseSumNew();
        caseSum.setCaseId("CASE-1");
        caseSum.setContractId(contractId);
        caseSum.setContractNo("CONT-1");
        caseSum.setBusinessPartnerName("测试客户");
        return caseSum;
    }
}
