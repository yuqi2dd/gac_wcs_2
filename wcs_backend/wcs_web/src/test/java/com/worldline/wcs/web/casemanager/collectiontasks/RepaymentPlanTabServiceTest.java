package com.worldline.wcs.web.casemanager.collectiontasks;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.repaymentplan.RepaymentPlanTabDto;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.repaymentplan.RepaymentPlanTabService;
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
class RepaymentPlanTabServiceTest {

    @Mock
    private CaseSumNewRepository caseSumNewRepository;
    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;

    private RepaymentPlanTabService service;

    @BeforeEach
    void setUp() {
        service = new RepaymentPlanTabService(caseSumNewRepository, jdbcTemplate);
    }

    @Test
    void detailThrowsWhenCaseDoesNotExist() {
        when(caseSumNewRepository.findById("CASE-404")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.detail("CASE-404", null, null, null))
                .isInstanceOf(WcsException.class)
                .hasMessage("案件不存在");
    }

    @Test
    void detailMapsLegacySqlRowsInOrder() {
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(baseCase(100L)));
        when(jdbcTemplate.queryForList(anyString(), any(MapSqlParameterSource.class))).thenReturn(List.of(
                Map.ofEntries(
                        Map.entry("RENTALID", "1"),
                        Map.entry("PAYMENTDATE", Timestamp.valueOf(LocalDateTime.of(2026, 1, 15, 8, 0))),
                        Map.entry("PRINCIPALSETTLEDAMT", new BigDecimal("1000.00")),
                        Map.entry("INTERESTSETTLEDAMT", new BigDecimal("120.00")),
                        Map.entry("MONTHLYINTERESTAMT", new BigDecimal("30.00")),
                        Map.entry("COMPOUNDINTERESTAMT", new BigDecimal("5.50")),
                        Map.entry("RENTALAMT", new BigDecimal("1120.00")),
                        Map.entry("SETTLEAMT", new BigDecimal("900.00")),
                        Map.entry("PRINCIPALOUTSTANDINGAMT", new BigDecimal("5000.00")),
                        Map.entry("ACTUALPAYMENTDATE", Timestamp.valueOf(LocalDateTime.of(2026, 1, 20, 12, 0))),
                        Map.entry("OVERDUEDAYS", new BigDecimal("3"))),
                Map.ofEntries(
                        Map.entry("RENTALID", "2"),
                        Map.entry("PAYMENTDATE", Timestamp.valueOf(LocalDateTime.of(2026, 2, 15, 8, 0))),
                        Map.entry("PRINCIPALSETTLEDAMT", new BigDecimal("1000.00")),
                        Map.entry("INTERESTSETTLEDAMT", new BigDecimal("110.00")),
                        Map.entry("MONTHLYINTERESTAMT", new BigDecimal("28.00")),
                        Map.entry("COMPOUNDINTERESTAMT", new BigDecimal("0")),
                        Map.entry("RENTALAMT", new BigDecimal("1110.00")),
                        Map.entry("SETTLEAMT", new BigDecimal("0")),
                        Map.entry("PRINCIPALOUTSTANDINGAMT", new BigDecimal("4000.00")),
                        Map.entry("ACTUALPAYMENTDATE", Timestamp.valueOf(LocalDateTime.of(2026, 2, 18, 9, 30))),
                        Map.entry("OVERDUEDAYS", new BigDecimal("0")))));

        RepaymentPlanTabDto dto = service.detail("CASE-1", "TASK-1", "CAT-1", "POS-1");

        assertThat(dto.rows()).hasSize(2);
        assertThat(dto.rows().get(0).rentalId()).isEqualTo("1");
        assertThat(dto.rows().get(0).paymentDate()).isEqualTo("2026-01-15");
        assertThat(dto.rows().get(0).actualPaymentDate()).isEqualTo("2026-01-20");
        assertThat(dto.rows().get(0).principalSettledAmt()).isEqualTo("1000");
        assertThat(dto.rows().get(1).rentalId()).isEqualTo("2");
    }

    @Test
    void detailKeepsNullDatesAsNull() {
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(baseCase(100L)));
        when(jdbcTemplate.queryForList(anyString(), any(MapSqlParameterSource.class))).thenReturn(List.of(
                Map.of(
                        "RENTALID", "1",
                        "PRINCIPALSETTLEDAMT", new BigDecimal("1000.00"),
                        "INTERESTSETTLEDAMT", new BigDecimal("120.00"),
                        "MONTHLYINTERESTAMT", new BigDecimal("30.00"),
                        "COMPOUNDINTERESTAMT", new BigDecimal("5.50"),
                        "RENTALAMT", new BigDecimal("1120.00"),
                        "SETTLEAMT", new BigDecimal("900.00"),
                        "PRINCIPALOUTSTANDINGAMT", new BigDecimal("5000.00"),
                        "OVERDUEDAYS", new BigDecimal("3"))));

        RepaymentPlanTabDto dto = service.detail("CASE-1", null, null, null);

        assertThat(dto.rows()).hasSize(1);
        assertThat(dto.rows().get(0).paymentDate()).isNull();
        assertThat(dto.rows().get(0).actualPaymentDate()).isNull();
    }

    private CaseSumNew baseCase(Long contractId) {
        CaseSumNew caseSum = new CaseSumNew();
        caseSum.setCaseId("CASE-1");
        caseSum.setContractId(contractId);
        return caseSum;
    }
}
