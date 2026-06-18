package com.worldline.wcs.web.bizparameters.systementity.cityregion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.systementity.cityregion.CityRegion;
import com.worldline.wcs.base.jpa.systementity.cityregion.CityRegionRepository;
import com.worldline.wcs.base.model.WcsException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.dao.DataIntegrityViolationException;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CityRegionServiceTest {

    @Mock
    private CityRegionRepository cityRegionRepository;

    @InjectMocks
    private CityRegionService cityRegionService;

    @Test
    void createRejectsInvalidRegionCode() {
        CityRegionSaveRequest request = new CityRegionSaveRequest("A1", "East", null, null, null, "Y");

        assertThatThrownBy(() -> cityRegionService.create(request))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("字母、数字或下划线");
    }

    @Test
    void createAcceptsUnderscoreRegionCode() {
        CityRegionSaveRequest request = new CityRegionSaveRequest("CN_1", "China North", null, null, null, "Y");
        when(cityRegionRepository.existsById("CN_1")).thenReturn(false);

        cityRegionService.create(request);

        ArgumentCaptor<CityRegion> captor = ArgumentCaptor.forClass(CityRegion.class);
        verify(cityRegionRepository).save(captor.capture());
        assertThat(captor.getValue().getRegionCode()).isEqualTo("CN_1");
    }

    @Test
    void createSavesNormalizedRegion() {
        CityRegionSaveRequest request = new CityRegionSaveRequest(" A001 ".substring(1), " North ", " Desc ", null, null, "y");
        when(cityRegionRepository.existsById("A001")).thenReturn(false);

        cityRegionService.create(request);

        ArgumentCaptor<CityRegion> captor = ArgumentCaptor.forClass(CityRegion.class);
        verify(cityRegionRepository).save(captor.capture());
        assertThat(captor.getValue().getRegionCode()).isEqualTo("A001");
        assertThat(captor.getValue().getRegionName()).isEqualTo("North");
        assertThat(captor.getValue().getRegionDesc()).isEqualTo("Desc");
        assertThat(captor.getValue().getIsvalid()).isEqualTo("Y");
    }

    @Test
    void createRejectsDuplicateRegionCode() {
        CityRegionSaveRequest request = new CityRegionSaveRequest("A001", "North", null, null, null, "Y");
        when(cityRegionRepository.existsById("A001")).thenReturn(true);

        assertThatThrownBy(() -> cityRegionService.create(request))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("A001");
    }

    @Test
    void updateRejectsMissingRegion() {
        CityRegionSaveRequest request = new CityRegionSaveRequest("A001", "North", null, null, null, "Y");
        when(cityRegionRepository.findById("A001")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cityRegionService.update(request))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("不存在");
    }

    @Test
    void removeTranslatesDataIntegrityViolation() {
        CityRegionRemoveRequest request = new CityRegionRemoveRequest(java.util.List.of("A001"));
        doThrow(new DataIntegrityViolationException("fk")).when(cityRegionRepository).deleteAllByIdInBatch(anyList());

        assertThatThrownBy(() -> cityRegionService.remove(request))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("无法删除");
    }
}
