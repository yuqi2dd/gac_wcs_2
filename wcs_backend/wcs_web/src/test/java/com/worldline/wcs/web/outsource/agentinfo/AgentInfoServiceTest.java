package com.worldline.wcs.web.outsource.agentinfo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.jpa.agentrate.AgentInfo;
import com.worldline.wcs.base.jpa.agentrate.AgentInfoRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.outsource.agentinfo.dto.AgentInfoDtos.AgentInfoQueryRequest;
import com.worldline.wcs.web.outsource.agentinfo.dto.AgentInfoDtos.AgentInfoSaveRequest;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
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
class AgentInfoServiceTest {

    @Mock
    private AgentInfoRepository agentInfoRepository;

    @Mock
    private EnumLoader enumLoader;

    @InjectMocks
    private AgentInfoService agentInfoService;

    @BeforeEach
    void setUpEnums() {
        EnumLoader.EnumData empty = mock(EnumLoader.EnumData.class);
        lenient().when(empty.getData()).thenReturn(List.of());
        lenient().when(enumLoader.loadByName(any())).thenReturn(empty);
    }

    @Test
    void queryReturnsPagedList() {
        AgentInfo entity = buildEntity("A123456789", "测试公司");
        when(agentInfoRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(entity)));

        var response = agentInfoService.query(new AgentInfoQueryRequest(1, 10, null, null, null, null, null, null, null, null, null));

        assertThat(response.total()).isEqualTo(1);
        assertThat(response.list()).hasSize(1);
        assertThat(response.list().get(0).agentName()).isEqualTo("测试公司");
    }

    @Test
    void createRejectsDuplicateId() {
        when(agentInfoRepository.existsById("A123456789")).thenReturn(true);

        assertThatThrownBy(() -> agentInfoService.create(buildSaveRequest("A123456789")))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("已存在");
    }

    @Test
    void createRejectsInvalidPartnerShipDuringContract() {
        when(agentInfoRepository.existsById("A123456789")).thenReturn(false);

        AgentInfoSaveRequest request = buildSaveRequest("A123456789");
        // 合同期内却标记已终止合作
        AgentInfoSaveRequest invalid = new AgentInfoSaveRequest(
                request.agentId(),
                request.agentName(),
                request.shortName(),
                request.isKey(),
                request.agentType(),
                request.positionId(),
                "已终止合作",
                yesterday(),
                tomorrow(),
                request.area(),
                request.state(),
                request.city(),
                request.phone(),
                request.contactPerson(),
                request.director(),
                request.directorPhone(),
                request.currentPartner(),
                request.advantageRegional(),
                request.skilled(),
                request.isIntroducer(),
                request.evaluate(),
                request.remark());

        assertThatThrownBy(() -> agentInfoService.create(invalid))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("合作状态");
    }

    @Test
    void createSavesWhenValid() {
        when(agentInfoRepository.existsById("A123456789")).thenReturn(false);
        when(agentInfoRepository.findByPositionId("POS1")).thenReturn(List.of());

        agentInfoService.create(buildSaveRequest("A123456789"));

        ArgumentCaptor<AgentInfo> captor = ArgumentCaptor.forClass(AgentInfo.class);
        verify(agentInfoRepository).save(captor.capture());
        assertThat(captor.getValue().getAgentName()).isEqualTo("测试公司");
        assertThat(captor.getValue().getPositionId()).isEqualTo("POS1");
    }

    @Test
    void checkPositionReturnsConflict() {
        AgentInfo occupied = buildEntity("B123456789", "已占用公司");
        when(agentInfoRepository.findByPositionId("POS9")).thenReturn(List.of(occupied));

        var result = agentInfoService.checkPosition("POS9", null);

        assertThat(result.available()).isFalse();
        assertThat(result.agentName()).isEqualTo("已占用公司");
    }

    @Test
    void deleteById() {
        AgentInfo entity = buildEntity("A123456789", "测试公司");
        when(agentInfoRepository.findById("A123456789")).thenReturn(Optional.of(entity));

        agentInfoService.delete("A123456789");

        verify(agentInfoRepository).delete(entity);
    }

    private AgentInfo buildEntity(String agentId, String agentName) {
        AgentInfo entity = new AgentInfo();
        entity.setAgentId(agentId);
        entity.setAgentName(agentName);
        entity.setShortName("简称");
        entity.setAgentType("ORA");
        entity.setPositionId("POS1");
        entity.setPartnerShip("合作中正常派案");
        entity.setIsKey("Y");
        entity.setCity("上海");
        return entity;
    }

    private AgentInfoSaveRequest buildSaveRequest(String agentId) {
        return new AgentInfoSaveRequest(
                agentId,
                "测试公司",
                "简称",
                "Y",
                "ORA",
                "POS1",
                "合作中正常派案",
                yesterday(),
                tomorrow(),
                "华东",
                "上海",
                "上海",
                "13800000000",
                "联系人",
                "负责人",
                "13900000000",
                null,
                null,
                null,
                null,
                null,
                "备注");
    }

    private String yesterday() {
        return format(shiftDays(-1));
    }

    private String tomorrow() {
        return format(shiftDays(30));
    }

    private Date shiftDays(int days) {
        return new Date(System.currentTimeMillis() + days * 24L * 60L * 60L * 1000L);
    }

    private String format(Date date) {
        return new SimpleDateFormat("yyyy-MM-dd").format(date);
    }
}
