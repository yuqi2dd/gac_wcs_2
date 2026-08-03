package com.worldline.wcs.web.outsource.autoassignrules;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.jpa.outautoassign.OutAutoAssignConf;
import com.worldline.wcs.base.jpa.outautoassign.OutAutoAssignConfRepository;
import com.worldline.wcs.base.jpa.outautoassign.OutAutoAssignOca;
import com.worldline.wcs.base.jpa.outautoassign.OutAutoAssignOcaId;
import com.worldline.wcs.base.jpa.outautoassign.OutAutoAssignOcaRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OcaCreateRequest;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OverlapCheckRequest;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.RuleSaveRequest;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class AutoAssignRulesServiceTest {

    @Mock
    private OutAutoAssignConfRepository confRepository;

    @Mock
    private OutAutoAssignOcaRepository ocaRepository;

    @Mock
    private EnumLoader enumLoader;

    @InjectMocks
    private AutoAssignRulesService service;

    @BeforeEach
    void setUp() {
        EnumLoader.EnumData outType = mock(EnumLoader.EnumData.class);
        lenient()
                .when(outType.getData())
                .thenReturn(List.of(
                        new EnumLoader.EnumEntry("C", "外包收车"),
                        new EnumLoader.EnumEntry("O", "外包收逾期款"),
                        new EnumLoader.EnumEntry("A", "外包收全款")));
        lenient().when(enumLoader.loadByName("outTypeList")).thenReturn(outType);
    }

    @Test
    void queryMapsLabels() {
        OutAutoAssignConf conf = new OutAutoAssignConf();
        conf.setId("1");
        conf.setOverdueDdStart(1);
        conf.setOverdueDdEnd(30);
        conf.setPlacType("C");
        conf.setWeightCondition("HAND_TYPE");
        conf.setWeightScope("CURRENT_MONTH");
        conf.setAssignFrequency(2);
        conf.setStatus("1");
        when(confRepository.findAll(any(Sort.class))).thenReturn(List.of(conf));

        var rows = service.query();

        assertThat(rows).hasSize(1);
        assertThat(rows.get(0).placTypeLabel()).isEqualTo("外包收车");
        assertThat(rows.get(0).weightConditionLabel()).isEqualTo("手别");
        assertThat(rows.get(0).weightScopeLabel()).isEqualTo("当月存量");
    }

    @Test
    void checkOverdueOverlapReturnsMessageWhenConflict() {
        when(confRepository.countActiveOverlap(1, 10)).thenReturn(1L);

        var response = service.checkOverdueOverlap(new OverlapCheckRequest(1, 10, null));

        assertThat(response.passed()).isFalse();
        assertThat(response.message()).contains("重叠");
    }

    @Test
    void createRejectsOverlap() {
        when(confRepository.countActiveOverlap(1, 10)).thenReturn(2L);

        assertThatThrownBy(() -> service.create(validSaveRequest()))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("重叠");
    }

    @Test
    void createPersistsRuleWithGeneratedId() {
        when(confRepository.countActiveOverlap(1, 10)).thenReturn(0L);
        when(confRepository.nextId()).thenReturn("88");

        service.create(validSaveRequest());

        ArgumentCaptor<OutAutoAssignConf> captor = ArgumentCaptor.forClass(OutAutoAssignConf.class);
        verify(confRepository).save(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo("88");
        assertThat(captor.getValue().getStatus()).isEqualTo("1");
        assertThat(captor.getValue().getAssignFrequency()).isEqualTo(2);
    }

    @Test
    void deleteRemovesOcaThenRule() {
        OutAutoAssignConf conf = new OutAutoAssignConf();
        conf.setId("9");
        when(confRepository.findById("9")).thenReturn(Optional.of(conf));

        service.delete("9");

        verify(ocaRepository).deleteByRuleId("9");
        verify(confRepository).delete(conf);
    }

    @Test
    void createOcaRejectsNonPositiveWeight() {
        OutAutoAssignConf conf = new OutAutoAssignConf();
        conf.setId("3");
        when(confRepository.findById("3")).thenReturn(Optional.of(conf));

        assertThatThrownBy(() -> service.createOca("3", new OcaCreateRequest("A1", "P1", 0)))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("权重");
    }

    @Test
    void createOcaSavesEntity() {
        OutAutoAssignConf conf = new OutAutoAssignConf();
        conf.setId("3");
        when(confRepository.findById("3")).thenReturn(Optional.of(conf));
        when(ocaRepository.existsById(any(OutAutoAssignOcaId.class))).thenReturn(false);

        service.createOca("3", new OcaCreateRequest("A1", "P1", 5));

        ArgumentCaptor<OutAutoAssignOca> captor = ArgumentCaptor.forClass(OutAutoAssignOca.class);
        verify(ocaRepository).save(captor.capture());
        assertThat(captor.getValue().getRuleId()).isEqualTo("3");
        assertThat(captor.getValue().getAgentId()).isEqualTo("A1");
        assertThat(captor.getValue().getPositionId()).isEqualTo("P1");
        assertThat(captor.getValue().getWeight()).isEqualTo(5);
    }

    @Test
    void optionsUsesOutTypeEnum() {
        var options = service.options();
        assertThat(options.placTypes()).extracting(AutoAssignRulesDtos.OptionItem::value).contains("C", "O", "A");
        assertThat(options.weightConditions()).isNotEmpty();
        assertThat(options.weightScopes()).hasSize(2);
        verify(enumLoader).loadByName(eq("outTypeList"));
    }

    private RuleSaveRequest validSaveRequest() {
        return new RuleSaveRequest(1, 10, "C", "HAND_TYPE", "CURRENT_MONTH", null, 2);
    }
}
