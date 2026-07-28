package com.worldline.wcs.web.rulemanager.dataselector;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

@ExtendWith(MockitoExtension.class)
class DataSelectorWhereSqlBuilderTest {

    @Mock private JdbcTemplate jdbcTemplate;
    @Mock private SystemBusinessDateService businessDateService;

    private DataSelectorWhereSqlBuilder builder;

    @BeforeEach
    void setUp() {
        builder = new DataSelectorWhereSqlBuilder(jdbcTemplate, businessDateService);
    }

    @Test
    void stripsTrailingDigitForOverdueColumns() {
        String predicate = builder.toPredicate("OVERDUE_DD1", "Integer", ">=", "30");
        assertThat(predicate).isEqualTo("OVERDUE_DD >= 30");
    }

    @Test
    void buildsStringEquals() {
        String predicate = builder.toPredicate("RISK_LEVEL", "String", "=", "3");
        assertThat(predicate).isEqualTo("RISK_LEVEL = '3'");
    }

    @Test
    void joinAndValidateRunsTestQuery() {
        when(businessDateService.businessDate()).thenReturn(LocalDate.of(2026, 7, 27));
        when(jdbcTemplate.queryForList(anyString())).thenReturn(List.of());

        String where =
                builder.joinAndValidate(
                        List.of("RISK_LEVEL = '1'", "OVERDUE_DD >= 10"));

        assertThat(where).isEqualTo("RISK_LEVEL = '1' and OVERDUE_DD >= 10");
        verify(jdbcTemplate)
                .queryForList(
                        "select 1 from CM_CASE_SUM where RISK_LEVEL = '1' and OVERDUE_DD >= 10 and rownum<2");
    }

    @Test
    void joinAndValidateRejectsEmpty() {
        assertThatThrownBy(() -> builder.joinAndValidate(List.of()))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("有效条件");
        verify(jdbcTemplate, never()).queryForList(anyString());
    }
}
