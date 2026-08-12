package com.worldline.wcs.web.collectionquery.litigation;

import static java.util.Map.entry;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.collectionquery.litigation.dto.LitigationQueryDtos.LitigationQueryRequest;
import com.worldline.wcs.web.collectionquery.litigation.dto.LitigationQueryDtos.LitigationQueryResponse;
import com.worldline.wcs.web.collectionquery.litigation.service.LitigationQueryService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@ExtendWith(MockitoExtension.class)
class LitigationQueryServiceTest {

    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;

    @Mock
    private EnumLoader enumLoader;

    @InjectMocks
    private LitigationQueryService litigationQueryService;

    @Test
    void queryMapsFiltersAndLatestCourtConstraint() {
        LitigationQueryRequest request = new LitigationQueryRequest();
        request.setPage(1);
        request.setSize(10);
        request.setContractNo(" CN001 ");
        request.setCourtName("上海");
        request.setCourtNameOperator("like");
        request.setLitigaStatus("A");

        when(jdbcTemplate.queryForObject(contains("select count(1) from ("), any(MapSqlParameterSource.class), eq(Long.class)))
                .thenReturn(1L);
        when(jdbcTemplate.queryForList(contains("where rn > :startRow"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.ofEntries(
                        entry("CASEID", "CASE-1"),
                        entry("CONTRACTID", "CONTRACT-ID-1"),
                        entry("BUSINESSPARTNERNAME", "张三"),
                        entry("OVERDUEDD", "30"),
                        entry("TOTALODAMT", "800.00"),
                        entry("REGIONNAME", "华东"),
                        entry("CITYNME", "上海"),
                        entry("CONTRACTNO", "CN001"),
                        entry("WRITEOFFFLAG", "N"),
                        entry("REPOSSSTATUS", "N"),
                        entry("COURTTYPE", "一审"),
                        entry("COURTNAME", "上海法院"),
                        entry("LAWSTEP", "立案"))));

        LitigationQueryResponse response = litigationQueryService.query(request);

        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<MapSqlParameterSource> paramCaptor = ArgumentCaptor.forClass(MapSqlParameterSource.class);
        verify(jdbcTemplate).queryForObject(sqlCaptor.capture(), paramCaptor.capture(), eq(Long.class));
        assertThat(sqlCaptor.getValue()).contains("max(plc.ENTER_TIME)");
        assertThat(sqlCaptor.getValue()).contains("PM_LITIGA_DETAIL");
        assertThat(paramCaptor.getValue().getValue("contractNo")).isEqualTo("CN001");
        assertThat(paramCaptor.getValue().getValue("courtName")).isEqualTo("%上海%");
        assertThat(paramCaptor.getValue().getValue("litigaStatus")).isEqualTo("A");
        assertThat(response.list()).hasSize(1);
        assertThat(response.list().get(0).caseId()).isEqualTo("CASE-1");
        assertThat(response.list().get(0).courtName()).isEqualTo("上海法院");
    }

    @Test
    void queryUsesDefaultOverdueOrderWhenOrderByIsMissing() {
        LitigationQueryRequest request = new LitigationQueryRequest();
        request.setPage(1);
        request.setSize(10);

        when(jdbcTemplate.queryForObject(contains("select count(1) from ("), any(MapSqlParameterSource.class), eq(Long.class)))
                .thenReturn(0L);
        when(jdbcTemplate.queryForList(contains("order by cc.OVERDUE_DD asc"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of());

        LitigationQueryResponse response = litigationQueryService.query(request);

        assertThat(response.total()).isZero();
        verify(jdbcTemplate).queryForList(contains("order by cc.OVERDUE_DD asc"), any(MapSqlParameterSource.class));
    }

    @Test
    void queryAppliesPropertyTypeExistsAndResidueWriteOffGuard() {
        LitigationQueryRequest request = new LitigationQueryRequest();
        request.setPage(1);
        request.setSize(10);
        request.setPropertyTypeCde("01");
        request.setResidueTotalAmt("100.50");

        when(jdbcTemplate.queryForObject(contains("select count(1) from ("), any(MapSqlParameterSource.class), eq(Long.class)))
                .thenReturn(0L);
        when(jdbcTemplate.queryForList(any(String.class), any(MapSqlParameterSource.class)))
                .thenReturn(List.of());

        litigationQueryService.query(request);

        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<MapSqlParameterSource> paramCaptor = ArgumentCaptor.forClass(MapSqlParameterSource.class);
        verify(jdbcTemplate).queryForObject(sqlCaptor.capture(), paramCaptor.capture(), eq(Long.class));
        assertThat(sqlCaptor.getValue()).contains("ADDRESS_PROPERTY");
        assertThat(sqlCaptor.getValue()).contains("WRITE_OFF_FLAG <> 'Y'");
        assertThat(sqlCaptor.getValue()).contains("RESIDUAL_TOTAL_AMT");
        assertThat(paramCaptor.getValue().getValue("propertyTypeCde")).isEqualTo("01");
        assertThat(paramCaptor.getValue().getValue("residueTotalAmt").toString()).isEqualTo("100.50");
    }

    @Test
    void queryAppliesDateRangeWithoutColumnFunction() {
        LitigationQueryRequest request = new LitigationQueryRequest();
        request.setPage(1);
        request.setSize(10);
        request.setCaseAcceptedTime("2026-01-15");
        request.setCourtOpentimeFst("2026-02-01");

        when(jdbcTemplate.queryForObject(contains("select count(1) from ("), any(MapSqlParameterSource.class), eq(Long.class)))
                .thenReturn(0L);
        when(jdbcTemplate.queryForList(any(String.class), any(MapSqlParameterSource.class)))
                .thenReturn(List.of());

        litigationQueryService.query(request);

        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        verify(jdbcTemplate).queryForObject(sqlCaptor.capture(), any(MapSqlParameterSource.class), eq(Long.class));
        assertThat(sqlCaptor.getValue()).contains("ld.CASE_ACCEPTED_TIME >= to_date(:caseAcceptedTime");
        assertThat(sqlCaptor.getValue()).contains("ld.COURT_OPENTIME_FST >= to_date(:courtOpentimeFst");
        assertThat(sqlCaptor.getValue()).doesNotContain("trunc(ld.CASE_ACCEPTED_TIME");
        assertThat(sqlCaptor.getValue()).doesNotContain("to_char(ld.COURT_OPENTIME_FST");
    }

    @Test
    void queryRejectsInvalidResidueAmount() {
        LitigationQueryRequest request = new LitigationQueryRequest();
        request.setResidueTotalAmt("abc");

        assertThatThrownBy(() -> litigationQueryService.query(request))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("residueTotalAmt");
    }
}
