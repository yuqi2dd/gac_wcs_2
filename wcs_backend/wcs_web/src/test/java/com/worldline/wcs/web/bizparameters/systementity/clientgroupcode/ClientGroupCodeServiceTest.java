package com.worldline.wcs.web.bizparameters.systementity.clientgroupcode;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.systementity.clientgroupcode.ClientGroupCode;
import com.worldline.wcs.base.jpa.systementity.clientgroupcode.ClientGroupCodeRepository;
import com.worldline.wcs.base.model.WcsException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ClientGroupCodeServiceTest {

    @Mock
    private ClientGroupCodeRepository clientGroupCodeRepository;

    @InjectMocks
    private ClientGroupCodeService clientGroupCodeService;

    @Test
    void createRejectsInvalidClientGroupId() {
        ClientGroupCodeSaveRequest request = new ClientGroupCodeSaveRequest("100A1", "VIP", null);

        assertThatThrownBy(() -> clientGroupCodeService.create(request, "tester"))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("5 位数字");
    }

    @Test
    void updateStampsOperatorAndKeepsPrimaryKey() {
        ClientGroupCode entity = new ClientGroupCode();
        entity.setClientGroupId("20001");
        entity.setClientGroupName("Legacy");
        when(clientGroupCodeRepository.findById("20001")).thenReturn(Optional.of(entity));

        clientGroupCodeService.update(new ClientGroupCodeSaveRequest("20001", " VIP Group ", " Desc "), "editor");

        ArgumentCaptor<ClientGroupCode> captor = ArgumentCaptor.forClass(ClientGroupCode.class);
        verify(clientGroupCodeRepository).save(captor.capture());
        assertThat(captor.getValue().getClientGroupId()).isEqualTo("20001");
        assertThat(captor.getValue().getClientGroupName()).isEqualTo("VIP Group");
        assertThat(captor.getValue().getDescription()).isEqualTo("Desc");
        assertThat(captor.getValue().getUpdateUserId()).isEqualTo("editor");
        assertThat(captor.getValue().getUpdateDt()).isNotNull();
    }
}
