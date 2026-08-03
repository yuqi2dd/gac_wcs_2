package com.worldline.wcs.web.outsource.autoassignlogs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.outautoassign.ExportDownloadLog;
import com.worldline.wcs.base.jpa.outautoassign.ExportDownloadLogRepository;
import com.worldline.wcs.base.jpa.outautoassign.OutAutoAssignLog;
import com.worldline.wcs.base.jpa.outautoassign.OutAutoAssignLogRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import com.worldline.wcs.web.outsource.autoassignlogs.dto.OutAutoAssignLogDefaultsDto;
import com.worldline.wcs.web.outsource.autoassignlogs.dto.OutAutoAssignLogFilterDto;
import com.worldline.wcs.web.outsource.autoassignlogs.dto.OutAutoAssignLogRowDto;
import com.worldline.wcs.web.outsource.autoassignlogs.service.OutAutoAssignLogService;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class OutAutoAssignLogServiceTest {

    @Mock
    private OutAutoAssignLogRepository logRepository;

    @Mock
    private ExportDownloadLogRepository exportDownloadLogRepository;

    @Mock
    private SystemBusinessDateService businessDateService;

    @InjectMocks
    private OutAutoAssignLogService service;

    @BeforeEach
    void setUp() {
        lenient().when(businessDateService.businessDate()).thenReturn(LocalDate.of(2026, 8, 2));
        lenient().when(businessDateService.zoneId()).thenReturn(ZoneId.of("Asia/Shanghai"));
    }

    @Test
    void defaultsUsesBusinessDateMinusOneMonth() {
        OutAutoAssignLogDefaultsDto defaults = service.defaults();

        assertThat(defaults.assignDateStart()).isEqualTo("2026-07-02");
        assertThat(defaults.assignDateEnd()).isEqualTo("2026-08-02");
    }

    @Test
    void queryRejectsInvertedDateRange() {
        SearchCommonVO<OutAutoAssignLogFilterDto> request = new SearchCommonVO<>();
        request.setFilters(new OutAutoAssignLogFilterDto("2026-08-10", "2026-08-01", null, null));

        assertThatThrownBy(() -> service.query(request))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("派案开始日期不能大于结束日期");
    }

    @Test
    void queryMapsEntityAndAppliesSuccessFilter() {
        OutAutoAssignLog entity = sampleEntity();
        when(logRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 1));

        SearchCommonVO<OutAutoAssignLogFilterDto> request = new SearchCommonVO<>();
        request.setPageIndex(1);
        request.setPageSize(10);
        request.setFilters(new OutAutoAssignLogFilterDto("2026-07-01", "2026-08-01", "1", null));

        PageInfo<OutAutoAssignLogRowDto> page = service.query(request);

        assertThat(page.total()).isEqualTo(1);
        assertThat(page.list()).hasSize(1);
        OutAutoAssignLogRowDto row = page.list().get(0);
        assertThat(row.id()).isEqualTo("LOG-1");
        assertThat(row.contractNo()).isEqualTo("C001");
        assertThat(row.placType()).isEqualTo("O");
        assertThat(row.isSuccess()).isEqualTo("1");
        assertThat(row.positionId()).isEqualTo("P001");
        assertThat(row.assignDate()).isEqualTo("2026-07-15 10:20:30");
        assertThat(row.dueDate()).isEqualTo("2026-08-01");
    }

    @Test
    void exportWritesWorkbookAndAuditLog() {
        when(businessDateService.currentInstant()).thenReturn(Instant.parse("2026-08-02T02:00:00Z"));
        when(logRepository.findAll(any(Specification.class), any(Sort.class))).thenReturn(List.of(sampleEntity()));
        when(exportDownloadLogRepository.nextId()).thenReturn("EDL-1");
        when(exportDownloadLogRepository.save(any(ExportDownloadLog.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        byte[] excel = service.export(new OutAutoAssignLogFilterDto("2026-07-01", "2026-08-01", null, null));

        assertThat(excel).isNotEmpty();
        // OLE2/HSSF 魔数 D0 CF 11 E0
        assertThat(excel[0]).isEqualTo((byte) 0xD0);
        assertThat(excel[1]).isEqualTo((byte) 0xCF);

        ArgumentCaptor<ExportDownloadLog> captor = ArgumentCaptor.forClass(ExportDownloadLog.class);
        verify(exportDownloadLogRepository).save(captor.capture());
        ExportDownloadLog saved = captor.getValue();
        assertThat(saved.getId()).isEqualTo("EDL-1");
        assertThat(saved.getFunctionCode()).isEqualTo("AUTO_ASSIGN_LOG_EXPORT");
        assertThat(saved.getFunctionName()).isEqualTo("自动派案记录导出");
    }

    private OutAutoAssignLog sampleEntity() {
        OutAutoAssignLog entity = new OutAutoAssignLog();
        entity.setId("LOG-1");
        entity.setContractNo("C001");
        entity.setOverdueDD(30);
        entity.setProposalNbr("BR001");
        entity.setStateNme("上海");
        entity.setPlacType("O");
        entity.setPlacAmount(new BigDecimal("1234.50"));
        entity.setPositionId("P001");
        entity.setAgentName("测试OCA");
        entity.setHand("一手");
        entity.setHitLevel(1);
        entity.setRemark("命中描述");
        entity.setIsSuccess("1");
        entity.setFailReason(null);
        entity.setAssignPerson("system");
        entity.setAssignDate(Date.from(LocalDateTime.of(2026, 7, 15, 10, 20, 30)
                .atZone(ZoneId.of("Asia/Shanghai"))
                .toInstant()));
        entity.setDueDate(Date.from(LocalDate.of(2026, 8, 1)
                .atStartOfDay(ZoneId.of("Asia/Shanghai"))
                .toInstant()));
        return entity;
    }
}
