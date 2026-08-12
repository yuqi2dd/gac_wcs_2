package com.worldline.wcs.web.collectionquery.agentcases;

import static java.util.Map.entry;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.web.collectionquery.agentcases.dto.AgentCaseQueryDtos.AgentCaseQueryRequest;
import com.worldline.wcs.web.collectionquery.agentcases.dto.AgentCaseQueryDtos.AgentCaseQueryResponse;
import com.worldline.wcs.web.collectionquery.agentcases.service.AgentCaseQueryService;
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
class AgentCaseQueryServiceTest {

    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;

    @Mock
    private EnumLoader enumLoader;

    @InjectMocks
    private AgentCaseQueryService agentCaseQueryService;

    @Test
    void queryMapsFiltersAndOverdueDd1ToSameColumn() {
        AgentCaseQueryRequest request = new AgentCaseQueryRequest();
        request.setPage(1);
        request.setSize(10);
        request.setContractNo(" CN001 ");
        request.setContractNoOperator("like");
        request.setOverdueDD1("30");
        request.setOverdueDD1Operator("<=");
        request.setAgentName("外包A");
        request.setAgentNameOperator("=");

        when(jdbcTemplate.queryForObject(contains("select count(1) from ("), any(MapSqlParameterSource.class), eq(Long.class)))
                .thenReturn(1L);
        when(jdbcTemplate.queryForList(contains("where rn > :startRow"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.ofEntries(
                        entry("TASKID", "T-1"),
                        entry("CASEID", "CASE-1"),
                        entry("CONTRACTID", "CONTRACT-ID-1"),
                        entry("REGIONNAME", "华东"),
                        entry("CITYNME", "上海"),
                        entry("STATENME", "上海"),
                        entry("BUSINESSPARTNERNAME", "张三"),
                        entry("CONTRACTNO", "CN001"),
                        entry("OVERDUEDD", "30"),
                        entry("TOTALODAMT", "800.00"),
                        entry("AGENTNAME", "外包A"),
                        entry("HAND", "1"),
                        entry("PLACDATE", "2026-01-01"),
                        entry("DUEDATE", "2026-02-01"),
                        entry("PLACAMOUNT", "1000"),
                        entry("LITIGAFLAG", "N"),
                        entry("WRITEOFFFLAG", "N"),
                        entry("STRAWBUYERNAME", ""),
                        entry("TASKCATEGORYNAMECN", "队列1"),
                        entry("RISKLEVEL", "L"),
                        entry("FRAUDCODE", "N"))));

        AgentCaseQueryResponse response = agentCaseQueryService.query(request);

        ArgumentCaptor<MapSqlParameterSource> captor = ArgumentCaptor.forClass(MapSqlParameterSource.class);
        verify(jdbcTemplate).queryForObject(contains("select count(1) from ("), captor.capture(), eq(Long.class));
        assertThat(captor.getValue().getValue("contractNo")).isEqualTo("%CN001%");
        assertThat(captor.getValue().getValue("overdueDD1").toString()).isEqualTo("30");
        assertThat(captor.getValue().getValue("agentName")).isEqualTo("外包A");
        assertThat(response.list()).hasSize(1);
        assertThat(response.list().get(0).caseId()).isEqualTo("CASE-1");
        assertThat(response.list().get(0).agentName()).isEqualTo("外包A");
    }

    @Test
    void queryUsesDefaultOrderWhenOrderByIsMissing() {
        AgentCaseQueryRequest request = new AgentCaseQueryRequest();
        request.setPage(1);
        request.setSize(10);

        when(jdbcTemplate.queryForObject(contains("select count(1) from ("), any(MapSqlParameterSource.class), eq(Long.class)))
                .thenReturn(0L);
        when(jdbcTemplate.queryForList(contains("order by cc.CONTRACT_NO asc"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of());

        AgentCaseQueryResponse response = agentCaseQueryService.query(request);

        assertThat(response.total()).isZero();
        verify(jdbcTemplate).queryForList(contains("order by cc.CONTRACT_NO asc"), any(MapSqlParameterSource.class));
    }

    @Test
    void queryAppliesPhoneExistsSubquery() {
        AgentCaseQueryRequest request = new AgentCaseQueryRequest();
        request.setPage(1);
        request.setSize(10);
        request.setPhoneNbr("13800138000");
        request.setPhoneNbrOperator("=");

        when(jdbcTemplate.queryForObject(contains("select count(1) from ("), any(MapSqlParameterSource.class), eq(Long.class)))
                .thenReturn(0L);
        when(jdbcTemplate.queryForList(any(String.class), any(MapSqlParameterSource.class)))
                .thenReturn(List.of());

        agentCaseQueryService.query(request);

        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        verify(jdbcTemplate).queryForObject(sqlCaptor.capture(), any(MapSqlParameterSource.class), eq(Long.class));
        assertThat(sqlCaptor.getValue()).contains("BP_PHONE");
        assertThat(sqlCaptor.getValue()).contains("ROLE_CDE in ('00003', '00004', '00005')");
    }
}
