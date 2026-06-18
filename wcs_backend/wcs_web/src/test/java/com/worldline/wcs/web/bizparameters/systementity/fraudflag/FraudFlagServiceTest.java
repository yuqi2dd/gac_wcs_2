package com.worldline.wcs.web.bizparameters.systementity.fraudflag;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.systementity.fraudflag.FraudFlag;
import com.worldline.wcs.base.jpa.systementity.fraudflag.FraudFlagRepository;
import com.worldline.wcs.base.model.WcsException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FraudFlagServiceTest {

    @Mock
    private FraudFlagRepository fraudFlagRepository;

    @InjectMocks
    private FraudFlagService fraudFlagService;

    @Test
    void createRejectsInvalidFraudId() {
        FraudFlagSaveRequest request = new FraudFlagSaveRequest("12A45", "Fraud", null);

        assertThatThrownBy(() -> fraudFlagService.create(request, "tester"))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("5 位数字");
    }

    @Test
    void createStampsOperatorAndTime() {
        FraudFlagSaveRequest request = new FraudFlagSaveRequest("10001", " High Risk ", " Desc ");
        when(fraudFlagRepository.existsById("10001")).thenReturn(false);

        fraudFlagService.create(request, "tester");

        ArgumentCaptor<FraudFlag> captor = ArgumentCaptor.forClass(FraudFlag.class);
        verify(fraudFlagRepository).save(captor.capture());
        assertThat(captor.getValue().getFraudId()).isEqualTo("10001");
        assertThat(captor.getValue().getFraudName()).isEqualTo("High Risk");
        assertThat(captor.getValue().getDescription()).isEqualTo("Desc");
        assertThat(captor.getValue().getUpdateUserId()).isEqualTo("tester");
        assertThat(captor.getValue().getUpdateDt()).isNotNull();
    }
}
