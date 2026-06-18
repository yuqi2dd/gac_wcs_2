package com.worldline.wcs.web.bizparameters.csuserarea;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.csuserarea.CsUserArea;
import com.worldline.wcs.base.jpa.csuserarea.CsUserAreaRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.jpa.systementity.cityregion.CityRegionRepository;
import com.worldline.wcs.base.jpa.system.repository.PositionRepository;
import com.worldline.wcs.base.jpa.system.repository.UserPositionRepository;
import com.worldline.wcs.base.jpa.system.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CsUserAreaServiceTest {

    @Mock
    private CsUserAreaRepository csUserAreaRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PositionRepository positionRepository;

    @Mock
    private UserPositionRepository userPositionRepository;

    @Mock
    private CityRegionRepository cityRegionRepository;

    @InjectMocks
    private CsUserAreaService csUserAreaService;

    @Test
    void addRejectsRangeWhenStartGreaterThanEnd() {
        CsUserAreaSaveRequest request = new CsUserAreaSaveRequest("u01", "1101", "OUTSR_COLL", "P001", "N", "N", 10, 5);

        assertThatThrownBy(() -> csUserAreaService.add(request))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("逾期天数起始值必须小于结束值");
    }

    @Test
    void addRejectsPositionConflict() {
        when(csUserAreaRepository.existsByIdAreaCodeAndIdTaskCategoryAndIdTypeAndIdOutsourceLitigaFlagAndIdPositionIdNot(
                        "1101", "OUTSR_COLL", "N", "N", "P001"))
                .thenReturn(true);

        CsUserAreaSaveRequest request = new CsUserAreaSaveRequest("u01", "1101", "OUTSR_COLL", "P001", "N", "N", 1, 10);

        assertThatThrownBy(() -> csUserAreaService.add(request))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("同一区域且同外包诉讼标识只能配置同一个岗位");
    }

    @Test
    void addPersistsEntityWhenRequestIsValid() {
        when(csUserAreaRepository.existsByIdAreaCodeAndIdTaskCategoryAndIdTypeAndIdOutsourceLitigaFlagAndIdPositionIdNot(
                        "1101", "OUTSR_COLL", "N", "N", "P001"))
                .thenReturn(false);
        when(csUserAreaRepository.existsByIdAreaCodeAndIdUserIdAndIdTaskCategoryAndIdTypeAndIdPositionIdAndIdOutsourceLitigaFlag(
                        "1101", "u01", "OUTSR_COLL", "N", "P001", "N"))
                .thenReturn(false);

        CsUserAreaSaveRequest request = new CsUserAreaSaveRequest("u01", "1101", "OUTSR_COLL", "P001", "N", "N", 1, 10);
        csUserAreaService.add(request);

        verify(csUserAreaRepository).save(any(CsUserArea.class));
    }

    @Test
    void updateThrowsNotFoundWhenNoRowUpdated() {
        when(csUserAreaRepository.updateRange("u01", "1101", "OUTSR_COLL", "P001", "N", "N", 1, 10)).thenReturn(0);

        CsUserAreaUpdateRequest request = new CsUserAreaUpdateRequest("u01", "1101", "OUTSR_COLL", "P001", "N", "N", 1, 10);

        assertThatThrownBy(() -> csUserAreaService.update(request))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("专员区域映射不存在");
    }
}
