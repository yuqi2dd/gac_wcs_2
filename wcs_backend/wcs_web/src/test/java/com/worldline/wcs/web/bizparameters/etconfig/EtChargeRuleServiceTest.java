package com.worldline.wcs.web.bizparameters.etconfig;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.etconfig.EtChargeRule;
import com.worldline.wcs.base.jpa.etconfig.EtChargeRuleRepository;
import com.worldline.wcs.base.model.WcsException;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EtChargeRuleServiceTest {

    @Mock
    private EtChargeRuleRepository etChargeRuleRepository;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private EtChargeRuleService etChargeRuleService;

    @Test
    void queryReturnsSortedActiveRows() {
        when(etChargeRuleRepository.findByIsValidOrderByEtConfigTypeAscPriorityIdAsc("Y")).thenReturn(List.of(
                buildRule("RULE-1", "1", 1),
                buildRule("RULE-2", "2", 2)));

        List<EtChargeRuleDto> response = etChargeRuleService.query();

        assertThat(response).hasSize(2);
        assertThat(response.get(0).etConfigTypeLabel()).isEqualTo("补偿金");
        assertThat(response.get(1).etConfigTypeLabel()).isEqualTo("补偿金参考");
    }

    @Test
    void createRejectsInvalidRange() {
        assertThatThrownBy(() -> etChargeRuleService.create(new EtChargeRuleCreateRequest(
                        "1",
                        1,
                        5,
                        4,
                        new BigDecimal("1.00"),
                        new BigDecimal("2.00"),
                        1,
                        2,
                        "正常",
                        "产品A",
                        new BigDecimal("5.50"),
                        "备注")))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("实际已还款期数-开始");
    }

    @Test
    void updateWritesNewValues() {
        EtChargeRule existing = buildRule("RULE-1", "1", 1);
        when(etChargeRuleRepository.findById("RULE-1")).thenReturn(Optional.of(existing));

        etChargeRuleService.update("RULE-1", new EtChargeRuleUpdateRequest(
                "RULE-1",
                "2",
                9,
                1,
                3,
                new BigDecimal("1.10"),
                new BigDecimal("2.20"),
                5,
                8,
                "结清",
                "产品B",
                new BigDecimal("7.70"),
                "新备注"));

        ArgumentCaptor<EtChargeRule> captor = ArgumentCaptor.forClass(EtChargeRule.class);
        verify(etChargeRuleRepository).save(captor.capture());
        assertThat(captor.getValue().getEtConfigType()).isEqualTo("2");
        assertThat(captor.getValue().getPriorityId()).isEqualTo(9);
        assertThat(captor.getValue().getEtChargePercentage()).isEqualByComparingTo("7.70");
    }

    @Test
    void deleteSoftDeletesRule() {
        EtChargeRule existing = buildRule("RULE-2", "1", 1);
        when(etChargeRuleRepository.findById("RULE-2")).thenReturn(Optional.of(existing));

        etChargeRuleService.delete("RULE-2");

        verify(etChargeRuleRepository).save(existing);
        assertThat(existing.getIsValid()).isEqualTo("N");
    }

    @Test
    void updateRejectsMismatchedId() {
        assertThatThrownBy(() -> etChargeRuleService.update("RULE-1", new EtChargeRuleUpdateRequest(
                        "RULE-2",
                        "1",
                        1,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        new BigDecimal("1.00"),
                        null)))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("不一致");
    }

    private EtChargeRule buildRule(String id, String type, Integer priority) {
        EtChargeRule entity = new EtChargeRule();
        entity.setId(id);
        entity.setEtConfigType(type);
        entity.setPriorityId(priority);
        entity.setRentalIdStart(1);
        entity.setRentalIdEnd(2);
        entity.setCustomerRteStart(new BigDecimal("1.00"));
        entity.setCustomerRteEnd(new BigDecimal("2.00"));
        entity.setOverdueDdStart(3);
        entity.setOverdueDdEnd(4);
        entity.setRequestStatusDsc("正常");
        entity.setFinancialProductNme("产品A");
        entity.setEtChargePercentage(new BigDecimal("5.50"));
        entity.setRemark("备注");
        entity.setIsValid("Y");
        return entity;
    }
}
