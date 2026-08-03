package com.worldline.wcs.web.outsource.casetransmit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.jpa.agent.AgentInfomation;
import com.worldline.wcs.base.jpa.agent.AgentInfomationRepository;
import com.worldline.wcs.base.jpa.agentcommission.AgentCommissionInfoRepository;
import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.cases.ContractSumRepository;
import com.worldline.wcs.base.jpa.outsource.OutsourceCase;
import com.worldline.wcs.base.jpa.outsource.OutsourceCaseHsRepository;
import com.worldline.wcs.base.jpa.outsource.OutsourceCaseRepository;
import com.worldline.wcs.base.jpa.task.RuTask;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategory;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategoryRepository;
import com.worldline.wcs.base.jpa.writeoff.WriteoffsRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.context.CurrentRequestContextSnapshot;
import com.worldline.wcs.web.outsource.casetransmit.dto.CaseTransmitDtos.CheckResponse;
import com.worldline.wcs.web.outsource.casetransmit.dto.CaseTransmitDtos.QueryRequest;
import com.worldline.wcs.web.outsource.casetransmit.dto.CaseTransmitDtos.TransmitRequest;
import com.worldline.wcs.web.outsource.casetransmit.service.CaseTransmitService;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;

@ExtendWith(MockitoExtension.class)
class CaseTransmitServiceTest {

    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;
    @Mock
    private EnumLoader enumLoader;
    @Mock
    private CurrentRequestContextService currentRequestContextService;
    @Mock
    private SystemBusinessDateService businessDateService;
    @Mock
    private RuTaskRepository ruTaskRepository;
    @Mock
    private TaskCategoryRepository taskCategoryRepository;
    @Mock
    private OutsourceCaseRepository outsourceCaseRepository;
    @Mock
    private OutsourceCaseHsRepository outsourceCaseHsRepository;
    @Mock
    private CaseSumNewRepository caseSumNewRepository;
    @Mock
    private ContractSumRepository contractSumRepository;
    @Mock
    private AgentInfomationRepository agentInfomationRepository;
    @Mock
    private AgentCommissionInfoRepository agentCommissionInfoRepository;
    @Mock
    private WriteoffsRepository writeoffsRepository;

    @InjectMocks
    private CaseTransmitService caseTransmitService;

    @BeforeEach
    void setUp() {
        lenient().when(currentRequestContextService.current())
                .thenReturn(new CurrentRequestContextSnapshot("U1", "P1"));
        EnumLoader.EnumData empty = mock(EnumLoader.EnumData.class);
        lenient().when(empty.getData()).thenReturn(List.of());
        lenient().when(enumLoader.loadByName(anyString())).thenReturn(empty);
    }

    @Test
    void queryRequiresRegion() {
        SearchCommonVO<QueryRequest> request = new SearchCommonVO<>();
        request.setFilters(new QueryRequest(
                null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null));

        assertThatThrownBy(() -> caseTransmitService.query(request))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("区域代码不能为空");
    }

    @Test
    void checkTransmitRejectsDueDateOutsidePartnerRange() {
        AgentInfomation agent = new AgentInfomation();
        agent.setAgentId("A1");
        agent.setPartnerStartDate(date(2026, 1, 1));
        agent.setPartnerEndDate(date(2026, 6, 30));
        when(agentInfomationRepository.findById("A1")).thenReturn(Optional.of(agent));

        RuTask task = new RuTask();
        task.setTaskId("T1");
        task.setCaseId("C1");
        when(ruTaskRepository.findById("T1")).thenReturn(Optional.of(task));

        OutsourceCase outCase = new OutsourceCase();
        outCase.setCaseId("C1");
        outCase.setDueDate(date(2026, 12, 1));
        when(outsourceCaseRepository.findFirstByCaseIdAndStatus("C1", "A"))
                .thenReturn(Optional.of(outCase));

        CaseSumNew caseSum = new CaseSumNew();
        caseSum.setCaseId("C1");
        caseSum.setContractNo("HT001");
        when(caseSumNewRepository.findById("C1")).thenReturn(Optional.of(caseSum));

        CheckResponse response = caseTransmitService.checkTransmit(new TransmitRequest(
                List.of("T1"), "PAGE", null, "OUT_Q1", "POS1:A1"));

        assertThat(response.passed()).isFalse();
        assertThat(response.message()).contains("HT001");
    }

    @Test
    void transmitCreatesNewTaskAndArchivesOutsourceCase() {
        when(currentRequestContextService.currentUserId()).thenReturn("U1");
        when(businessDateService.businessDateTime(any())).thenReturn(LocalDateTime.of(2026, 8, 2, 10, 0));
        when(businessDateService.businessDate(any())).thenReturn(LocalDate.of(2026, 8, 2));

        TaskCategory category = new TaskCategory();
        category.setTaskCategoryId("OUT_Q1");
        category.setTaskCategoryNameCn("外包队列1");
        category.setHand("2");
        when(taskCategoryRepository.findById("OUT_Q1")).thenReturn(Optional.of(category));

        AgentInfomation agent = new AgentInfomation();
        agent.setAgentId("A1");
        agent.setPartnerStartDate(date(2020, 1, 1));
        agent.setPartnerEndDate(date(2030, 1, 1));
        when(agentInfomationRepository.findById("A1")).thenReturn(Optional.of(agent));

        RuTask source = new RuTask();
        source.setTaskId("T1");
        source.setCaseId("C1");
        when(ruTaskRepository.findById("T1")).thenReturn(Optional.of(source));

        OutsourceCase outCase = new OutsourceCase();
        outCase.setId("OC1");
        outCase.setCaseId("C1");
        outCase.setContractNo("HT001");
        outCase.setTaskId("T1");
        outCase.setTaskCategoryId("OLD_Q");
        outCase.setHand("1");
        outCase.setStatus("A");
        outCase.setDueDate(date(2026, 9, 1));
        outCase.setPlacType("O");
        when(outsourceCaseRepository.findFirstByCaseIdAndStatus("C1", "A"))
                .thenReturn(Optional.of(outCase));

        CaseSumNew caseSum = new CaseSumNew();
        caseSum.setCaseId("C1");
        caseSum.setContractNo("HT001");
        caseSum.setOverdueDD(30);
        when(caseSumNewRepository.findById("C1")).thenReturn(Optional.of(caseSum));
        when(contractSumRepository.findFirstByContractNo("HT001")).thenReturn(Optional.empty());
        when(agentCommissionInfoRepository.findFirstByCaseIdAndTaskId("C1", "T1"))
                .thenReturn(Optional.empty());
        when(jdbcTemplate.update(anyString(), any(SqlParameterSource.class))).thenReturn(1);

        var result = caseTransmitService.transmit(new TransmitRequest(
                List.of("T1"), "PAGE", null, "OUT_Q1", "POS1:A1"));

        assertThat(result.transmitCount()).isEqualTo(1);
        verify(ruTaskRepository).save(any(RuTask.class));
        verify(outsourceCaseHsRepository).save(any());
        verify(outsourceCaseRepository).save(any(OutsourceCase.class));
        verify(agentCommissionInfoRepository).save(any());
    }

    @Test
    void optionsLoadsTransmitTaskTypes() {
        when(jdbcTemplate.queryForList(anyString(), any(SqlParameterSource.class), eq(String.class)))
                .thenReturn(List.of("R99"));
        when(jdbcTemplate.queryForList(anyString(), any(SqlParameterSource.class)))
                .thenReturn(List.of(Map.of("TASKTYPEID", "OUT_Q1", "TASKTYPENAME", "外包队列1")));

        var options = caseTransmitService.options();

        assertThat(options.userId()).isEqualTo("U1");
        assertThat(options.positionId()).isEqualTo("P1");
        assertThat(options.excludedRegionCodes()).containsExactly("R99");
        assertThat(options.transmitTaskTypes()).hasSize(1);
        assertThat(options.transmitTaskTypes().get(0).value()).isEqualTo("OUT_Q1");
    }

    private static Date date(int year, int month, int day) {
        return Date.from(LocalDate.of(year, month, day).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
