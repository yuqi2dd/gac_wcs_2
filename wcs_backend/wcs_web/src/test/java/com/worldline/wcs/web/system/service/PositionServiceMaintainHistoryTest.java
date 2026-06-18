package com.worldline.wcs.web.system.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.web.system.base.service.PositionService;
import com.worldline.wcs.web.system.base.dto.PositionCreateRequest;
import com.worldline.wcs.base.jpa.system.entity.Position;
import com.worldline.wcs.base.jpa.maintainhistory.entity.MaintainHistory;
import com.worldline.wcs.web.system.maintainhistory.logger.MaintainLoggerSupport;
import com.worldline.wcs.base.jpa.system.repository.PositionRepository;
import com.worldline.wcs.base.jpa.system.repository.RolePositionRepository;
import com.worldline.wcs.base.jpa.system.repository.RoleRepository;
import com.worldline.wcs.base.jpa.system.repository.UserPositionRepository;
import com.worldline.wcs.base.jpa.system.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PositionServiceMaintainHistoryTest {

    @Mock
    private PositionRepository positionRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private UserPositionRepository userPositionRepository;
    @Mock
    private RolePositionRepository rolePositionRepository;
    @Mock
    private MaintainLoggerSupport maintainLoggerSupport;

    @InjectMocks
    private PositionService positionService;

    @Test
    void createWritesMaintainHistoryAfterPositionSave() {
        PositionCreateRequest req = new PositionCreateRequest();
        req.setPositionId("P100");
        req.setParentPositionId("P001");
        req.setPositionName("Test Position");
        req.setPositionNameEn("Test Position");
        req.setIsOutsource("N");

        Position parent = new Position();
        parent.setPositionId("P001");
        parent.setOrgId("ORG1");

        when(positionRepository.existsById("P100")).thenReturn(false);
        when(positionRepository.findById("P001")).thenReturn(java.util.Optional.of(parent));

        positionService.create(req);

        verify(positionRepository).save(any(Position.class));
        ArgumentCaptor<MaintainHistory> historyCaptor = ArgumentCaptor.forClass(MaintainHistory.class);
        verify(maintainLoggerSupport).save(historyCaptor.capture());
        MaintainHistory history = historyCaptor.getValue();
        org.assertj.core.api.Assertions.assertThat(history.getModleType()).isEqualTo("岗位管理");
        org.assertj.core.api.Assertions.assertThat(history.getOperateType()).isEqualTo("新增");
        org.assertj.core.api.Assertions.assertThat(history.getOperator()).isEqualTo("SYSTEM");
        org.assertj.core.api.Assertions.assertThat(history.getContent()).isEqualTo("新增记录.P100.");
    }

    @Test
    void createIgnoresMaintainHistoryFailure() {
        PositionCreateRequest req = new PositionCreateRequest();
        req.setPositionId("P200");
        req.setParentPositionId("P001");
        req.setPositionName("Test Position");
        req.setPositionNameEn("Test Position");
        req.setIsOutsource("N");

        Position parent = new Position();
        parent.setPositionId("P001");
        parent.setOrgId("ORG1");

        when(positionRepository.existsById("P200")).thenReturn(false);
        when(positionRepository.findById("P001")).thenReturn(java.util.Optional.of(parent));
        org.mockito.Mockito.doThrow(new RuntimeException("db error")).when(maintainLoggerSupport).save(any(MaintainHistory.class));

        assertThatCode(() -> positionService.create(req)).doesNotThrowAnyException();

        verify(positionRepository).save(any(Position.class));
        verify(maintainLoggerSupport).save(any(MaintainHistory.class));
    }
}
