package com.worldline.wcs.web.bizparameters.accounteventcode.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.bizparameters.accounteventcode.dto.AccountEventCodeSaveRequest;
import com.worldline.wcs.web.bizparameters.accounteventcode.entity.AccountEventCode;
import com.worldline.wcs.web.bizparameters.accounteventcode.repository.AccountEventCodeRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccountEventCodeServiceTest {

    @Mock
    private AccountEventCodeRepository accountEventCodeRepository;

    @InjectMocks
    private AccountEventCodeService accountEventCodeService;

    @Test
    void createUppercasesKeyAndStampsOperator() {
        AccountEventCodeSaveRequest request = new AccountEventCodeSaveRequest(
                " event01 ",
                "10",
                " Main Desc ",
                "20",
                " Sub Desc ",
                "30",
                " Amount Desc ");
        when(accountEventCodeRepository.existsById("EVENT01")).thenReturn(false);

        accountEventCodeService.create(request);

        ArgumentCaptor<AccountEventCode> captor = ArgumentCaptor.forClass(AccountEventCode.class);
        verify(accountEventCodeRepository).save(captor.capture());
        assertThat(captor.getValue().getEventKey()).isEqualTo("EVENT01");
        assertThat(captor.getValue().getMainEventDec()).isEqualTo("Main Desc");
        assertThat(captor.getValue().getSubEventDec()).isEqualTo("Sub Desc");
        assertThat(captor.getValue().getAmountDec()).isEqualTo("Amount Desc");
        assertThat(captor.getValue().getUpdateUserId()).isEqualTo("SYSTEM");
        assertThat(captor.getValue().getUpdateDt()).isNotNull();
    }

    @Test
    void createRejectsDuplicateKey() {
        when(accountEventCodeRepository.existsById("EVENT01")).thenReturn(true);

        assertThatThrownBy(() -> accountEventCodeService.create(new AccountEventCodeSaveRequest("event01", "10", null, "20", null, "30", null)))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("已存在");
    }

    @Test
    void detailReturnsFormattedDate() {
        AccountEventCode entity = new AccountEventCode();
        entity.setEventKey("EVENT01");
        entity.setMainEventType("10");
        entity.setSubEventType("20");
        entity.setAmountCode("30");
        entity.setUpdateUserId("tester");
        entity.setUpdateDt(java.sql.Timestamp.valueOf("2026-06-15 10:20:30"));
        when(accountEventCodeRepository.findById("EVENT01")).thenReturn(Optional.of(entity));

        assertThat(accountEventCodeService.detail(" event01 ").updateDt()).isEqualTo("2026-06-15");
    }
}
