package com.worldline.wcs.web.casemanager.parallelrecords;

import static java.util.Map.entry;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.worldline.wcs.web.casemanager.parallelrecords.dto.ParallelRecordQueryRequest;
import com.worldline.wcs.web.casemanager.parallelrecords.dto.ParallelRecordRow;
import com.worldline.wcs.web.casemanager.parallelrecords.service.ParallelRecordService;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@ExtendWith(MockitoExtension.class)
class ParallelRecordServiceTest {

    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;

    @InjectMocks
    private ParallelRecordService parallelRecordService;

    @Test
    void queryTrimsContractNumberAndMapsViewTarget() {
        SearchCommonVO<ParallelRecordQueryRequest> request = new SearchCommonVO<>();
        request.setPageIndex(2);
        request.setPageSize(5);
        ParallelRecordQueryRequest filters = new ParallelRecordQueryRequest();
        filters.setContractNo("  CN001  ");
        request.setFilters(filters);

        when(jdbcTemplate.queryForObject(contains("select count(1) from ("), any(MapSqlParameterSource.class), eq(Long.class)))
                .thenReturn(1L);
        when(jdbcTemplate.queryForList(contains("where rn > :startRow"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.ofEntries(
                        entry("CASEID", "CASE-1"),
                        entry("PROCINSTID", "PROC-1"),
                        entry("CONTRACTNO", "CN001"),
                        entry("OLDCASETYPE", "M1"),
                        entry("NEWCASETYPE", "M2"),
                        entry("NEWCATEGORYID", "CAT-2"),
                        entry("NEWPOSITIONID", "POS-2"),
                        entry("NEWUSERID", "USER-2"),
                        entry("PARALLELUSER", "maker"),
                        entry("PARALLELTIME", "2026-06-18 09:00:00"),
                        entry("MEMO", "note"))));
        when(jdbcTemplate.queryForList(contains("row_number() over"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.of(
                        "CASEID", "CASE-1",
                        "VIEWTASKID", "TASK-9",
                        "VIEWTASKCATEGORYID", "CAT-9",
                        "VIEWTYPE", "USER",
                        "RN", "1")));

        PageInfo<ParallelRecordRow> page = parallelRecordService.query(request);

        assertThat(page.pageIndex()).isEqualTo(2);
        assertThat(page.pageSize()).isEqualTo(5);
        assertThat(page.total()).isEqualTo(1);
        assertThat(page.list()).hasSize(1);
        ParallelRecordRow row = page.list().get(0);
        assertThat(row.contractNo()).isEqualTo("CN001");
        assertThat(row.viewTaskId()).isEqualTo("TASK-9");
        assertThat(row.viewTaskCategoryId()).isEqualTo("CAT-9");
        assertThat(row.viewType()).isEqualTo("USER");
        assertThat(row.viewable()).isTrue();
    }

    @Test
    void queryMarksRowsUnviewableWhenNoOpenTaskExists() {
        SearchCommonVO<ParallelRecordQueryRequest> request = new SearchCommonVO<>();
        request.setPageIndex(1);
        request.setPageSize(10);

        when(jdbcTemplate.queryForObject(contains("select count(1) from ("), any(MapSqlParameterSource.class), eq(Long.class)))
                .thenReturn(1L);
        when(jdbcTemplate.queryForList(contains("where rn > :startRow"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.of(
                        "CASEID", "CASE-2",
                        "CONTRACTNO", "CN002")));
        when(jdbcTemplate.queryForList(contains("row_number() over"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of());

        PageInfo<ParallelRecordRow> page = parallelRecordService.query(request);

        assertThat(page.list()).hasSize(1);
        assertThat(page.list().get(0).viewTaskId()).isNull();
        assertThat(page.list().get(0).viewable()).isFalse();
    }
}
