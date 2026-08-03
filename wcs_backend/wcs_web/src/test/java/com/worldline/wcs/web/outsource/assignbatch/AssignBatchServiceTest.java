package com.worldline.wcs.web.outsource.assignbatch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.jpa.agent.AgentInfomationRepository;
import com.worldline.wcs.base.jpa.agentcommission.AgentCommissionInfoRepository;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.cases.ContractSumRepository;
import com.worldline.wcs.base.jpa.fieldcity.CityCodeRepository;
import com.worldline.wcs.base.jpa.fieldcity.StateCodeRepository;
import com.worldline.wcs.base.jpa.outsource.OutsourceCaseRepository;
import com.worldline.wcs.base.jpa.outsource.OutsourceCityRepository;
import com.worldline.wcs.base.jpa.systementity.cityregion.CityRegionRepository;
import com.worldline.wcs.base.jpa.system.PositionRepository;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategoryRepository;
import com.worldline.wcs.base.jpa.writeoff.WriteoffsRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.messagenotice.messagemanage.service.MessageManageService;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.CancelAssignRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.CheckAssignRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.PreAssignRequest;
import com.worldline.wcs.web.outsource.assignbatch.AssignBatchDtos.UpdatePositionRequest;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;

@ExtendWith(MockitoExtension.class)
class AssignBatchServiceTest {

    @Mock
    private CurrentRequestContextService currentRequestContextService;
    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;
    @Mock
    private EnumLoader enumLoader;
    @Mock
    private SystemBusinessDateService businessDateService;
    @Mock
    private OutsourceCaseRepository outsourceCaseRepository;
    @Mock
    private CaseSumNewRepository caseSumNewRepository;
    @Mock
    private ContractSumRepository contractSumRepository;
    @Mock
    private AgentInfomationRepository agentInfomationRepository;
    @Mock
    private AgentCommissionInfoRepository agentCommissionInfoRepository;
    @Mock
    private TaskCategoryRepository taskCategoryRepository;
    @Mock
    private RuTaskRepository ruTaskRepository;
    @Mock
    private PositionRepository positionRepository;
    @Mock
    private CityRegionRepository cityRegionRepository;
    @Mock
    private StateCodeRepository stateCodeRepository;
    @Mock
    private CityCodeRepository cityCodeRepository;
    @Mock
    private OutsourceCityRepository outsourceCityRepository;
    @Mock
    private WriteoffsRepository writeoffsRepository;
    @Mock
    private MessageManageService messageManageService;

    private AssignBatchService service;

    @BeforeEach
    void setUp() {
        service = new AssignBatchService(
                currentRequestContextService,
                jdbcTemplate,
                enumLoader,
                businessDateService,
                outsourceCaseRepository,
                caseSumNewRepository,
                contractSumRepository,
                agentInfomationRepository,
                agentCommissionInfoRepository,
                taskCategoryRepository,
                ruTaskRepository,
                positionRepository,
                cityRegionRepository,
                stateCodeRepository,
                cityCodeRepository,
                outsourceCityRepository,
                writeoffsRepository,
                messageManageService);
        when(currentRequestContextService.currentUserId()).thenReturn("U1");
        when(currentRequestContextService.currentPositionId()).thenReturn("P1");
    }

    @Test
    void queryRegionsReturnsRowsAndCount() {
        when(jdbcTemplate.query(anyString(), any(SqlParameterSource.class), any(RowMapper.class)))
                .thenReturn(List.of(new AssignBatchDtos.RegionRow("R1", 2L, null)));
        when(jdbcTemplate.queryForObject(anyString(), any(SqlParameterSource.class), eq(Integer.class)))
                .thenReturn(3);

        var response = service.queryRegions();

        assertThat(response.regions()).hasSize(1);
        assertThat(response.regions().get(0).regionCode()).isEqualTo("R1");
        assertThat(response.preAssignedCount()).isEqualTo(3);
    }

    @Test
    void preAssignRejectsMissingRegion() {
        assertThatThrownBy(() -> service.preAssign(new PreAssignRequest(null, "2026-08-02")))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("区域");
    }

    @Test
    void checkAssignRequiresCaseIdsForPart() {
        assertThatThrownBy(() -> service.checkAssign(new CheckAssignRequest("PART", List.of())))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("选择");
    }

    @Test
    void updatePositionRequiresAgentBinding() {
        when(agentInfomationRepository.findFirstByPositionId("PX")).thenReturn(java.util.Optional.empty());

        assertThatThrownBy(() -> service.updatePosition(new UpdatePositionRequest("C1", "PX")))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("外包公司");
    }

    @Test
    void cancelAssignRequiresCaseIds() {
        assertThatThrownBy(() -> service.cancelAssign(new CancelAssignRequest(null)))
                .isInstanceOf(WcsException.class);
    }
}
