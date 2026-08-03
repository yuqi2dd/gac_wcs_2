package com.worldline.wcs.web.outsource.casequit;

import static java.util.Map.entry;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.collectioncode.CollectionCodeRepository;
import com.worldline.wcs.base.jpa.collectioncode.SysCollectionRepository;
import com.worldline.wcs.base.jpa.csuserarea.CsUserAreaRepository;
import com.worldline.wcs.base.jpa.outsource.OutsourceCaseHsRepository;
import com.worldline.wcs.base.jpa.outsource.OutsourceCaseRepository;
import com.worldline.wcs.base.jpa.system.UserPositionRepository;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategoryRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.outsource.casequit.dto.CaseQuitDtos.QueryRequest;
import com.worldline.wcs.web.outsource.casequit.dto.CaseQuitDtos.Row;
import com.worldline.wcs.web.outsource.casequit.service.CaseQuitService;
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
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CaseQuitServiceTest {

    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;
    @Mock
    private CurrentRequestContextService currentRequestContextService;
    @Mock
    private EnumLoader enumLoader;
    @Mock
    private SystemBusinessDateService businessDateService;
    @Mock
    private RuTaskRepository ruTaskRepository;
    @Mock
    private CaseSumNewRepository caseSumNewRepository;
    @Mock
    private TaskCategoryRepository taskCategoryRepository;
    @Mock
    private OutsourceCaseRepository outsourceCaseRepository;
    @Mock
    private OutsourceCaseHsRepository outsourceCaseHsRepository;
    @Mock
    private CollectionCodeRepository collectionCodeRepository;
    @Mock
    private SysCollectionRepository sysCollectionRepository;
    @Mock
    private CsUserAreaRepository csUserAreaRepository;
    @Mock
    private UserPositionRepository userPositionRepository;
    @Mock
    private PlatformTransactionManager transactionManager;

    @InjectMocks
    private CaseQuitService caseQuitService;

    @Test
    void queryRequiresRegionCode() {
        SearchCommonVO<QueryRequest> request = new SearchCommonVO<>();
        request.setPageIndex(1);
        request.setPageSize(10);
        request.setFilters(new QueryRequest(
                null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null));

        assertThatThrownBy(() -> caseQuitService.query(request))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("区域代码不能为空");
    }

    @Test
    void queryUsesCurrentUserPositionAndRegionFilter() {
        when(currentRequestContextService.currentUserId()).thenReturn("u01");
        when(currentRequestContextService.currentPositionId()).thenReturn("p01");

        SearchCommonVO<QueryRequest> request = new SearchCommonVO<>();
        request.setPageIndex(1);
        request.setPageSize(10);
        request.setFilters(new QueryRequest(
                "AG1", "=", "TC1", "=", null, null, null, null,
                null, null, null, null, null, null, "CN001", "=",
                null, null, null, null, "R01", "=", null, "ASC"));

        when(jdbcTemplate.queryForObject(contains("select count(1) from ("), any(MapSqlParameterSource.class), eq(Long.class)))
                .thenReturn(1L);
        when(jdbcTemplate.queryForList(contains("where rn > :startRow"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.ofEntries(
                        entry("TASKID", "T1"),
                        entry("CASEID", "C1"),
                        entry("REGIONNAME", "华东"),
                        entry("CITYNAME", "上海"),
                        entry("STATENAME", "上海"),
                        entry("BUSINESSPARTNERNAME", "张三"),
                        entry("CONTRACTNO", "CN001"),
                        entry("OVERDUEDAYS", 30),
                        entry("TOTALODAMT", "1000"),
                        entry("AGENTNAME", "外包A"),
                        entry("HAND", "1"),
                        entry("PLACDATE", "2026-01-01"),
                        entry("DUEDATE", "2026-03-01"),
                        entry("PLACAMOUNT", "800"),
                        entry("TASKCATEGORYNAME", "外包M1"))));

        PageInfo<Row> page = caseQuitService.query(request);

        ArgumentCaptor<MapSqlParameterSource> captor = ArgumentCaptor.forClass(MapSqlParameterSource.class);
        verify(jdbcTemplate).queryForObject(contains("select count(1) from ("), captor.capture(), eq(Long.class));
        assertThat(captor.getValue().getValue("userId")).isEqualTo("u01");
        assertThat(captor.getValue().getValue("positionId")).isEqualTo("p01");
        assertThat(captor.getValue().getValue("regionCde")).isEqualTo("R01");
        assertThat(page.list()).hasSize(1);
        assertThat(page.list().get(0).taskId()).isEqualTo("T1");
        assertThat(page.list().get(0).contractNo()).isEqualTo("CN001");
    }
}
