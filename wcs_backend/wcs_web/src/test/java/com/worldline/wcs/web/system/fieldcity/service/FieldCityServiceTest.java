package com.worldline.wcs.web.system.fieldcity.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.system.entity.Position;
import com.worldline.wcs.web.system.fieldcity.dto.FieldCityCreateRequest;
import com.worldline.wcs.web.system.fieldcity.dto.FieldCityMappingType;
import com.worldline.wcs.web.system.fieldcity.dto.FieldCityPreAddResponse;
import com.worldline.wcs.web.system.fieldcity.dto.FieldCityUpdateRequest;
import com.worldline.wcs.web.system.fieldcity.entity.CityCode;
import com.worldline.wcs.web.system.fieldcity.entity.FieldCity;
import com.worldline.wcs.web.system.fieldcity.repository.CityCodeRepository;
import com.worldline.wcs.web.system.fieldcity.repository.FieldCityRepository;
import com.worldline.wcs.web.system.fieldcity.repository.StateCodeRepository;
import com.worldline.wcs.web.system.repository.PositionRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class FieldCityServiceTest {

    @Mock
    private FieldCityRepository fieldCityRepository;

    @Mock
    private CityCodeRepository cityCodeRepository;

    @Mock
    private StateCodeRepository stateCodeRepository;

    @Mock
    private PositionRepository positionRepository;

    @InjectMocks
    private FieldCityService fieldCityService;

    @Test
    void createSavesFieldMapping() {
        FieldCityCreateRequest request = new FieldCityCreateRequest();
        request.setMappingType(FieldCityMappingType.FIELD.name());
        request.setCityCode(" 310100 ");
        request.setPositionId(" POS001 ");
        request.setPower(12);

        when(cityCodeRepository.findById("310100")).thenReturn(Optional.of(city("310100", "上海", "31")));
        when(positionRepository.findById("POS001")).thenReturn(Optional.of(position("POS001", "外访岗")));
        when(fieldCityRepository.findByCityCdeAndPositionId("310100", "POS001")).thenReturn(Optional.empty());

        fieldCityService.create(request, "tester");

        ArgumentCaptor<FieldCity> captor = ArgumentCaptor.forClass(FieldCity.class);
        verify(fieldCityRepository).save(captor.capture());
        assertThat(captor.getValue().getCityCde()).isEqualTo("310100");
        assertThat(captor.getValue().getPositionId()).isEqualTo("POS001");
        assertThat(captor.getValue().getIsController()).isEqualTo("N");
        assertThat(captor.getValue().getPower()).isEqualTo(12);
    }

    @Test
    void createRejectsConflictWithControllerMapping() {
        FieldCityCreateRequest request = new FieldCityCreateRequest();
        request.setMappingType(FieldCityMappingType.FIELD.name());
        request.setCityCode("310100");
        request.setPositionId("POS001");
        request.setPower(5);

        FieldCity existing = new FieldCity();
        existing.setCityCde("310100");
        existing.setPositionId("POS001");
        existing.setIsController("Y");

        when(cityCodeRepository.findById("310100")).thenReturn(Optional.of(city("310100", "上海", "31")));
        when(positionRepository.findById("POS001")).thenReturn(Optional.of(position("POS001", "外访岗")));
        when(fieldCityRepository.findByCityCdeAndPositionId("310100", "POS001")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> fieldCityService.create(request, "tester"))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("征信员岗位与城市映射");
        verify(fieldCityRepository, never()).save(any(FieldCity.class));
    }

    @Test
    void preAddReturnsAllPositionsAsCandidates() {
        when(cityCodeRepository.findById("310100")).thenReturn(Optional.of(city("310100", "上海", "31")));
        when(positionRepository.findAll(Sort.by(Sort.Direction.ASC, "positionId")))
                .thenReturn(List.of(position("POS001", "外访岗"), position("POS002", "催收岗")));

        FieldCityPreAddResponse response = fieldCityService.preAdd(FieldCityMappingType.CONTROLLER.name(), "310100");

        assertThat(response.mappingType()).isEqualTo("CONTROLLER");
        assertThat(response.city().cityCode()).isEqualTo("310100");
        assertThat(response.candidates()).hasSize(2);
        assertThat(response.candidates().get(0).positionId()).isEqualTo("POS001");
    }

    @Test
    void updateRejectsOutOfRangePower() {
        FieldCity mapping = new FieldCity();
        mapping.setCityCde("310100");
        mapping.setPositionId("POS001");
        mapping.setIsController("N");
        mapping.setPower(10);

        FieldCityUpdateRequest request = new FieldCityUpdateRequest();
        request.setMappingType(FieldCityMappingType.FIELD.name());
        request.setPower(1000);

        when(fieldCityRepository.findByCityCdeAndPositionId("310100", "POS001")).thenReturn(Optional.of(mapping));

        assertThatThrownBy(() -> fieldCityService.update("310100", "POS001", request, "tester"))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("0 到 999");
        verify(fieldCityRepository, never()).save(any(FieldCity.class));
    }

    private CityCode city(String cityCode, String cityName, String stateCode) {
        CityCode city = new CityCode();
        city.setCityCde(cityCode);
        city.setCityNme(cityName);
        city.setStateCde(stateCode);
        return city;
    }

    private Position position(String positionId, String positionName) {
        Position position = new Position();
        position.setPositionId(positionId);
        position.setPositionName(positionName);
        return position;
    }
}
