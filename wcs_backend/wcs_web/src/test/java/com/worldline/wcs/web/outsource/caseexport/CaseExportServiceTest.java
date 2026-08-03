package com.worldline.wcs.web.outsource.caseexport;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.outsource.caseexport.CaseExportDtos.CaseExportExportRequest;
import com.worldline.wcs.web.outsource.caseexport.CaseExportDtos.CaseExportQueryRequest;
import com.worldline.wcs.web.outsource.caseexport.CaseExportDtos.InitResponse;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;

/**
 * 外包案件导出 Service 关键规则测试。
 */
@ExtendWith(MockitoExtension.class)
class CaseExportServiceTest {

    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;

    @Mock
    private EnumLoader enumLoader;

    @Mock
    private CurrentRequestContextService currentRequestContextService;

    private CaseExportService service;

    @BeforeEach
    void setUp() {
        service = new CaseExportService(jdbcTemplate, enumLoader, currentRequestContextService);
        when(currentRequestContextService.currentUserId()).thenReturn("u1");
        when(currentRequestContextService.currentPositionId()).thenReturn("p1");
    }

    @Test
    void initFiltersUnmanagedRegions() {
        EnumLoader.EnumData agentData = mock(EnumLoader.EnumData.class);
        when(agentData.getData()).thenReturn(List.of(new EnumLoader.EnumEntry("A01", "外包A")));
        EnumLoader.EnumData taskData = mock(EnumLoader.EnumData.class);
        when(taskData.getData()).thenReturn(List.of(new EnumLoader.EnumEntry("Q01", "队列1")));
        EnumLoader.EnumData regionData = mock(EnumLoader.EnumData.class);
        when(regionData.getData()).thenReturn(List.of(
                new EnumLoader.EnumEntry("1100", "华北"),
                new EnumLoader.EnumEntry("1200", "华南")));

        when(enumLoader.loadByName("agentList")).thenReturn(agentData);
        when(enumLoader.loadByName("taskTypeName")).thenReturn(taskData);
        when(enumLoader.loadByName("cityRegionList")).thenReturn(regionData);
        when(jdbcTemplate.query(anyString(), any(SqlParameterSource.class), any(RowMapper.class)))
                .thenReturn(List.of("1200"));

        InitResponse response = service.init();

        assertThat(response.userId()).isEqualTo("u1");
        assertThat(response.regions()).extracting("value").containsExactly("1100");
    }

    @Test
    void queryRequiresRegion() {
        CaseExportQueryRequest request = new CaseExportQueryRequest();
        assertThatThrownBy(() -> service.query(request))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("区域代码不能为空");
    }

    @Test
    void exportRequiresCaseIdsWhenNotAll() {
        CaseExportExportRequest request = new CaseExportExportRequest();
        request.setSelectMode("selected");
        request.setCaseIds(List.of());

        assertThatThrownBy(() -> service.export(request))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("请先选择需要导出的案件");
    }
}
