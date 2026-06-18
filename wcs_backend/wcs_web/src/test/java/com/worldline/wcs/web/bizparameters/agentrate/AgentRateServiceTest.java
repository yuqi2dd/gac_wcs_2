package com.worldline.wcs.web.bizparameters.agentrate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.agentrate.AgentInfo;
import com.worldline.wcs.base.jpa.agentrate.AgentInfoRepository;
import com.worldline.wcs.base.jpa.agentrate.AgentRate;
import com.worldline.wcs.base.jpa.agentrate.AgentRateRepository;
import com.worldline.wcs.base.model.WcsException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class AgentRateServiceTest {

    @Mock
    private AgentRateRepository agentRateRepository;

    @Mock
    private AgentInfoRepository agentInfoRepository;

    @InjectMocks
    private AgentRateService agentRateService;

    @Test
    void queryReturnsPagedRowsWithAgentName() {
        AgentRate rate = buildRate("A01", "1.11");
        when(agentRateRepository.findAll(org.mockito.ArgumentMatchers.any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(rate)));
        AgentInfo info = new AgentInfo();
        info.setAgentId("A01");
        info.setAgentName("外包公司A");
        when(agentInfoRepository.findAllById(List.of("A01"))).thenReturn(List.of(info));

        AgentRateQueryResponse response = agentRateService.query(1, 10);

        assertThat(response.total()).isEqualTo(1);
        assertThat(response.items()).hasSize(1);
        assertThat(response.items().get(0).agentName()).isEqualTo("外包公司A");
    }

    @Test
    void preAddReturnsOnlyAvailableAgents() {
        AgentInfo info = new AgentInfo();
        info.setAgentId("A02");
        info.setAgentName("外包公司B");
        when(agentInfoRepository.findAvailableForRate()).thenReturn(List.of(info));

        AgentRatePreAddResponse response = agentRateService.preAdd();

        assertThat(response.agents()).extracting(AgentRateOption::value).containsExactly("A02");
    }

    @Test
    void addRejectsDuplicateAgentId() {
        when(agentRateRepository.existsById("A03")).thenReturn(true);

        assertThatThrownBy(() -> agentRateService.add(buildRequest("A03", "1.00")))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("已存在");
    }

    @Test
    void updateRejectsTooManyDecimals() {
        AgentRate existing = buildRate("A04", "1.00");
        when(agentRateRepository.findById("A04")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> agentRateService.update(buildRequest("A04", "1.123")))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("两位小数");
    }

    @Test
    void deleteByAgentId() {
        when(agentRateRepository.existsById("A05")).thenReturn(true);

        agentRateService.delete(new AgentRateDeleteRequest("A05"));

        verify(agentRateRepository).deleteById("A05");
    }

    @Test
    void addSavesAllRates() {
        when(agentRateRepository.existsById("A06")).thenReturn(false);

        agentRateService.add(buildRequest("A06", "2.50"));

        ArgumentCaptor<AgentRate> captor = ArgumentCaptor.forClass(AgentRate.class);
        verify(agentRateRepository).save(captor.capture());
        assertThat(captor.getValue().getAgentId()).isEqualTo("A06");
        assertThat(captor.getValue().getRateEight()).isEqualByComparingTo("2.50");
    }

    private AgentRate buildRate(String agentId, String baseRate) {
        AgentRate rate = new AgentRate();
        rate.setAgentId(agentId);
        BigDecimal value = new BigDecimal(baseRate);
        rate.setRateFirst(value);
        rate.setRateSecond(value);
        rate.setRateThird(value);
        rate.setRateFour(value);
        rate.setRateFive(value);
        rate.setRateSix(value);
        rate.setRateSeven(value);
        rate.setRateEight(value);
        return rate;
    }

    private AgentRateSaveRequest buildRequest(String agentId, String baseRate) {
        BigDecimal value = new BigDecimal(baseRate);
        return new AgentRateSaveRequest(agentId, value, value, value, value, value, value, value, value);
    }
}
