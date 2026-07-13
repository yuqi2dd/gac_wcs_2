package com.worldline.wcs.web.collectionquery.cases;

import static java.util.Map.entry;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.web.collectionquery.cases.dto.CaseQueryDtos.CaseQueryRequest;
import com.worldline.wcs.web.collectionquery.cases.dto.CaseQueryDtos.CaseQueryResponse;
import com.worldline.wcs.web.collectionquery.cases.dto.CaseQueryDtos.CaseRestoreRequest;
import com.worldline.wcs.web.collectionquery.cases.dto.CaseQueryDtos.CaseRestoreResponse;
import com.worldline.wcs.web.collectionquery.cases.service.CaseQueryService;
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
class CaseQueryServiceTest {

    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;

    @InjectMocks
    private CaseQueryService caseQueryService;

    @Test
    void queryMapsFiltersAndOverdueDd1ToSameColumn() {
        CaseQueryRequest request = new CaseQueryRequest();
        request.setPage(1);
        request.setSize(10);
        request.setContractNo(" CN001 ");
        request.setContractNoOperator("like");
        request.setOverdueDD1("30");
        request.setOverdueDD1Operator(">=");

        when(jdbcTemplate.queryForObject(contains("select count(1) from ("), any(MapSqlParameterSource.class), eq(Long.class)))
                .thenReturn(1L);
        when(jdbcTemplate.queryForList(contains("where rn > :startRow"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.ofEntries(
                        entry("CASEID", "CASE-1"),
                        entry("CONTRACTID", "CONTRACT-ID-1"),
                        entry("BUSINESSPARTNERNAME", "张三"),
                        entry("CONTRACTNO", "CN001"),
                        entry("JLFLAG", "N"),
                        entry("OVERDUEDD", "30"),
                        entry("TOTALODAMT", "800.00"),
                        entry("CITYNME", "上海"),
                        entry("LASTCOLLECTIONCODE", "PTP"),
                        entry("PTPRESULT", "KEEP"),
                        entry("REQUESTSTATUSDSC", "Active"),
                        entry("BALLOONRESTRUCTURESTATUS", "N"),
                        entry("OUTSOURCEFLAG", "N"),
                        entry("ABSFLAG", "Y"),
                        entry("WRITEOFFFLAG", "N"))));

        CaseQueryResponse response = caseQueryService.query(request);

        ArgumentCaptor<MapSqlParameterSource> captor = ArgumentCaptor.forClass(MapSqlParameterSource.class);
        verify(jdbcTemplate).queryForObject(contains("select count(1) from ("), captor.capture(), eq(Long.class));
        assertThat(captor.getValue().getValue("contractNo")).isEqualTo("%CN001%");
        assertThat(captor.getValue().getValue("overdueDD1").toString()).isEqualTo("30");
        assertThat(response.list()).hasSize(1);
        assertThat(response.list().get(0).caseId()).isEqualTo("CASE-1");
    }

    @Test
    void queryUsesDefaultOrderWhenOrderByIsMissing() {
        CaseQueryRequest request = new CaseQueryRequest();
        request.setPage(1);
        request.setSize(10);

        when(jdbcTemplate.queryForObject(contains("select count(1) from ("), any(MapSqlParameterSource.class), eq(Long.class)))
                .thenReturn(0L);
        when(jdbcTemplate.queryForList(contains("order by cc.CONTRACT_NO asc"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of());

        CaseQueryResponse response = caseQueryService.query(request);

        assertThat(response.total()).isZero();
        verify(jdbcTemplate).queryForList(contains("order by cc.CONTRACT_NO asc"), any(MapSqlParameterSource.class));
    }

    @Test
    void restoreRecordsPendingRestoreRequest() {
        when(jdbcTemplate.queryForMap(contains("from SM_ARCHIVE_CASE_STATUS"), any(MapSqlParameterSource.class)))
                .thenReturn(Map.of(
                        "CONTRACTNO", "CN001",
                        "CONTRACTID", "CONTRACT-ID-1",
                        "LASTARCHIVERESTOREFLAG", "ARCHIVE"));

        CaseRestoreResponse response = caseQueryService.restore(
                new CaseRestoreRequest("CASE-1", "CN001", "CONTRACT-ID-1"));

        assertThat(response.status()).isEqualTo("PENDING");
        verify(jdbcTemplate).update(contains("update SM_ARCHIVE_CASE_STATUS"), any(MapSqlParameterSource.class));
        verify(jdbcTemplate).update(contains("insert into SM_ARCHIVE_RESTORE_CASE_TEMP"), any(MapSqlParameterSource.class));
    }

}
