package com.worldline.wcs.web.outsource.agentcommissioninfo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.agentcommission.PmAgentCommission;
import com.worldline.wcs.base.jpa.agentcommission.PmAgentCommissionRepository;
import com.worldline.wcs.base.jpa.agentrate.AgentInfo;
import com.worldline.wcs.base.jpa.agentrate.AgentInfoRepository;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class AgentCommissionInfoServiceTest {

    @Mock
    private PmAgentCommissionRepository pmAgentCommissionRepository;

    @Mock
    private AgentInfoRepository agentInfoRepository;

    @InjectMocks
    private AgentCommissionInfoService agentCommissionInfoService;

    @Test
    void queryReturnsPagedRowsWithAgentName() {
        PmAgentCommission row = buildRow("S1", "A01", "202401", 100.5, 200.0);
        when(pmAgentCommissionRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(row)));
        AgentInfo info = new AgentInfo();
        info.setAgentId("A01");
        info.setAgentName("外包公司A");
        when(agentInfoRepository.findAllById(Set.of("A01"))).thenReturn(List.of(info));

        AgentCommissionInfoQueryResponse response =
                agentCommissionInfoService.query(new AgentCommissionInfoQueryRequest(1, 10, null, null, null));

        assertThat(response.total()).isEqualTo(1);
        assertThat(response.items()).hasSize(1);
        assertThat(response.items().get(0).agentName()).isEqualTo("外包公司A");
        assertThat(response.items().get(0).commission()).isEqualTo(100.5);
        assertThat(response.items().get(0).collectionAmt()).isEqualTo(200.0);
    }

    @Test
    void queryFallsBackToAgentIdWhenNameMissing() {
        PmAgentCommission row = buildRow("S2", "A02", "202402", 10.0, 20.0);
        when(pmAgentCommissionRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(row)));
        when(agentInfoRepository.findAllById(Set.of("A02"))).thenReturn(List.of());

        AgentCommissionInfoQueryResponse response =
                agentCommissionInfoService.query(new AgentCommissionInfoQueryRequest(1, 10, null, "外包", "2024"));

        assertThat(response.items().get(0).agentName()).isEqualTo("A02");

        ArgumentCaptor<Specification<PmAgentCommission>> specCaptor = ArgumentCaptor.forClass(Specification.class);
        verify(pmAgentCommissionRepository).findAll(specCaptor.capture(), any(Pageable.class));
        assertThat(specCaptor.getValue()).isNotNull();
    }

    private PmAgentCommission buildRow(
            String seq, String agentId, String month, Double commission, Double collectionAmt) {
        PmAgentCommission row = new PmAgentCommission();
        row.setSeq(seq);
        row.setAgentId(agentId);
        row.setCommissionMonth(month);
        row.setCommission(commission);
        row.setCollectionAmt(collectionAmt);
        return row;
    }
}
