package com.worldline.wcs.web.bizparameters.systementity.cityregion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.model.WcsException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
                .hasMessageContaining("letters, digits, or underscore");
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
}
