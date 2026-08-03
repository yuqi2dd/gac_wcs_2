package com.worldline.wcs.web.outsource.amounttypemodify;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.jpa.agentcommission.AgentCommissionInfo;
import com.worldline.wcs.base.jpa.agentcommission.AgentCommissionInfoRepository;
import com.worldline.wcs.base.jpa.cases.ContractSum;
import com.worldline.wcs.base.jpa.cases.ContractSumRepository;
import com.worldline.wcs.base.jpa.outsource.OutsourceCase;
import com.worldline.wcs.base.jpa.outsource.OutsourceCaseRepository;
import com.worldline.wcs.base.jpa.writeoff.WriteoffsRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.context.CurrentRequestContextSnapshot;
import com.worldline.wcs.web.outsource.amounttypemodify.dto.AmountTypeModifyDtos.ModifyRequest;
import com.worldline.wcs.web.outsource.amounttypemodify.dto.AmountTypeModifyDtos.QueryRequest;
import com.worldline.wcs.web.outsource.amounttypemodify.dto.AmountTypeModifyDtos.Row;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@ExtendWith(MockitoExtension.class)
class AmountTypeModifyServiceTest {

    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;

    @Mock
    private EnumLoader enumLoader;

    @Mock
    private CurrentRequestContextService currentRequestContextService;

    @Mock
    private OutsourceCaseRepository outsourceCaseRepository;

    @Mock
    private ContractSumRepository contractSumRepository;

    @Mock
    private WriteoffsRepository writeoffsRepository;

    @Mock
    private AgentCommissionInfoRepository agentCommissionInfoRepository;

    @InjectMocks
    private AmountTypeModifyService amountTypeModifyService;

    @BeforeEach
    void setUp() {
        when(currentRequestContextService.current()).thenReturn(new CurrentRequestContextSnapshot("u1", "p1"));
    }

    @Test
    void queryRequiresRegionCode() {
        SearchCommonVO<QueryRequest> request = new SearchCommonVO<>();
        request.setFilters(new QueryRequest(
                null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                null, null, null));

        assertThatThrownBy(() -> amountTypeModifyService.query(request))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("区域代码不能为空");
    }

    @Test
    void queryReturnsMappedRows() {
        EnumLoader.EnumData outTypeData = org.mockito.Mockito.mock(EnumLoader.EnumData.class);
        when(outTypeData.getData()).thenReturn(List.of(
                new EnumLoader.EnumEntry("O", "外包收逾期款"),
                new EnumLoader.EnumEntry("A", "外包收全款"),
                new EnumLoader.EnumEntry("C", "外包收车")));
        when(enumLoader.loadByName("outTypeList")).thenReturn(outTypeData);
        when(jdbcTemplate.queryForObject(contains("select count(1) from ("), any(MapSqlParameterSource.class), eq(Long.class)))
                .thenReturn(1L);
        when(jdbcTemplate.queryForList(contains("where rn > :startRow"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.ofEntries(
                        Map.entry("TASKID", "TASK-1"),
                        Map.entry("CASEID", "CASE-1"),
                        Map.entry("REGIONNAME", "浦东"),
                        Map.entry("CITYNAME", "上海"),
                        Map.entry("STATENAME", "上海"),
                        Map.entry("BUSINESSPARTNERNAME", "张三"),
                        Map.entry("CONTRACTNO", "CN001"),
                        Map.entry("OVERDUEDAYS", 10),
                        Map.entry("TOTALOVERDUEAMOUNT", "100.00"),
                        Map.entry("AGENTNAME", "公司A"),
                        Map.entry("HAND", "1"),
                        Map.entry("PLACDATE", "2026-01-01"),
                        Map.entry("PLACTYPE", "O"),
                        Map.entry("DUEDATE", "2026-02-01"),
                        Map.entry("PLACAMOUNT", "100.00"),
                        Map.entry("TASKCATEGORYNAME", "M1"))));

        SearchCommonVO<QueryRequest> request = new SearchCommonVO<>();
        request.setPageIndex(1);
        request.setPageSize(10);
        request.setFilters(new QueryRequest(
                null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                "R1", null, "ASC"));

        PageInfo<Row> page = amountTypeModifyService.query(request);

        ArgumentCaptor<MapSqlParameterSource> captor = ArgumentCaptor.forClass(MapSqlParameterSource.class);
        verify(jdbcTemplate).queryForObject(contains("select count(1) from ("), captor.capture(), eq(Long.class));
        assertThat(captor.getValue().getValue("regionCode")).isEqualTo("R1");
        assertThat(page.list()).hasSize(1);
        assertThat(page.list().get(0).placTypeLabel()).isEqualTo("外包收逾期款");
    }

    @Test
    void modifyPageUpdatesOutsourceAndCommissionForOverdueType() {
        OutsourceCase outsourceCase = new OutsourceCase();
        outsourceCase.setCaseId("CASE-1");
        outsourceCase.setTaskId("TASK-1");
        outsourceCase.setContractNo("CN001");
        when(outsourceCaseRepository.findFirstByCaseId("CASE-1")).thenReturn(Optional.of(outsourceCase));

        ContractSum contractSum = new ContractSum();
        contractSum.setContractNo("CN001");
        contractSum.setWriteOffFlag("N");
        contractSum.setTotalOdAmt(new BigDecimal("321.50"));
        when(contractSumRepository.findFirstByContractNo("CN001")).thenReturn(Optional.of(contractSum));

        AgentCommissionInfo info = new AgentCommissionInfo();
        info.setCaseId("CASE-1");
        info.setTaskId("TASK-1");
        when(agentCommissionInfoRepository.findFirstByCaseIdAndTaskId("CASE-1", "TASK-1"))
                .thenReturn(Optional.of(info));

        var result = amountTypeModifyService.modify(new ModifyRequest(List.of("CASE-1"), "PAGE", "O", null));

        assertThat(result.updatedCount()).isEqualTo(1);
        assertThat(outsourceCase.getPlacType()).isEqualTo("O");
        assertThat(outsourceCase.getPlacAmount()).isEqualByComparingTo("321.50");
        assertThat(info.getPlacType()).isEqualTo("O");
        assertThat(info.getPlacAmount()).isEqualByComparingTo("321.50");
        verify(outsourceCaseRepository).save(outsourceCase);
        verify(agentCommissionInfoRepository).save(info);
    }
}
