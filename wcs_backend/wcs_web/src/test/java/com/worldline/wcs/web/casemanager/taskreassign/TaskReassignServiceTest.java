package com.worldline.wcs.web.casemanager.taskreassign;

import static java.util.Map.entry;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.reassignps.PsReasignHistory;
import com.worldline.wcs.base.jpa.reassignps.PsReasignHistoryRepository;
import com.worldline.wcs.base.jpa.task.RuTask;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.web.casemanager.taskreassign.dto.TaskReassignBatchRequest;
import com.worldline.wcs.web.casemanager.taskreassign.dto.TaskReassignQueryRequest;
import com.worldline.wcs.web.casemanager.taskreassign.dto.TaskReassignRow;
import com.worldline.wcs.web.casemanager.taskreassign.service.TaskReassignService;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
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
class TaskReassignServiceTest {

    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;

    @Mock
    private RuTaskRepository ruTaskRepository;

    @Mock
    private CaseSumNewRepository caseSumNewRepository;

    @Mock
    private PsReasignHistoryRepository psReasignHistoryRepository;

    @InjectMocks
    private TaskReassignService taskReassignService;

    @Test
    void queryDefaultsCaseTypeToOutsource() {
        SearchCommonVO<TaskReassignQueryRequest> request = new SearchCommonVO<>();
        request.setPageIndex(1);
        request.setPageSize(10);
        request.setFilters(new TaskReassignQueryRequest(
                null, " 张三 ", null, null, null, null, null,
                null, null, null, null, null, null));

        when(jdbcTemplate.queryForObject(contains("select count(1) from ("), any(MapSqlParameterSource.class), eq(Long.class)))
                .thenReturn(1L);
        when(jdbcTemplate.queryForList(contains("where rn > :startRow"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.ofEntries(
                        entry("TASKID", "TASK-1"),
                        entry("BUSINESSPARTNERNAME", "张三"),
                        entry("OVERDUEDAYS", 12),
                        entry("TOTALOVERDUEAMOUNT", "800.00"),
                        entry("CONTRACTNO", "CN001"),
                        entry("TASKCATEGORYNAME", "M1"),
                        entry("STATENAME", "上海"),
                        entry("CITYNAME", "上海"),
                        entry("REGIONNAME", "浦东"),
                        entry("TASKUSERORPOSITIONNAME", "王敏"),
                        entry("LASTCOLLECTIONCODE", "PTP"),
                        entry("FOLLOWUPPSNAME", "专员A"))));

        PageInfo<TaskReassignRow> page = taskReassignService.query(request);

        ArgumentCaptor<MapSqlParameterSource> captor = ArgumentCaptor.forClass(MapSqlParameterSource.class);
        verify(jdbcTemplate).queryForObject(contains("select count(1) from ("), captor.capture(), eq(Long.class));
        assertThat(captor.getValue().getValue("caseType")).isEqualTo("OUTSR_COLL");
        assertThat(page.list()).hasSize(1);
        assertThat(page.list().get(0).taskId()).isEqualTo("TASK-1");
    }

    @Test
    void reassignAllUsesFilterMatchedTasksAndPersistsHistory() {
        TaskReassignQueryRequest filters = new TaskReassignQueryRequest(
                "LITIG_COLL", null, null, null, null, null, null,
                null, null, null, null, null, null);
        TaskReassignBatchRequest request = new TaskReassignBatchRequest(null, "ALL", filters, "PS-02");

        when(jdbcTemplate.queryForList(contains("select taskId from ("), any(MapSqlParameterSource.class), eq(String.class)))
                .thenReturn(List.of("TASK-1", "TASK-2"));

        RuTask task1 = new RuTask();
        task1.setTaskId("TASK-1");
        task1.setCaseId("CASE-1");
        task1.setFollowUpPs("OLD-1");
        RuTask task2 = new RuTask();
        task2.setTaskId("TASK-2");
        task2.setCaseId("CASE-2");
        task2.setFollowUpPs("OLD-2");
        when(ruTaskRepository.findAllById(List.of("TASK-1", "TASK-2"))).thenReturn(List.of(task1, task2));

        CaseSumNew case1 = new CaseSumNew();
        case1.setCaseId("CASE-1");
        case1.setOverdueDD(10);
        CaseSumNew case2 = new CaseSumNew();
        case2.setCaseId("CASE-2");
        case2.setOverdueDD(20);
        when(caseSumNewRepository.findAllById(List.of("CASE-1", "CASE-2"))).thenReturn(List.of(case1, case2));

        taskReassignService.reassign("maker", request);

        assertThat(task1.getFollowUpPs()).isEqualTo("PS-02");
        assertThat(task2.getFollowUpPs()).isEqualTo("PS-02");
        verify(ruTaskRepository).saveAll(List.of(task1, task2));

        ArgumentCaptor<List<PsReasignHistory>> historyCaptor = ArgumentCaptor.forClass(List.class);
        verify(psReasignHistoryRepository).saveAll(historyCaptor.capture());
        assertThat(historyCaptor.getValue()).hasSize(2);
        assertThat(historyCaptor.getValue().get(0).getOperationType()).isEqualTo("R");
    }
}
