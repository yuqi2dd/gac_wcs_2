package com.worldline.wcs.web.bizparameters.systementity.attachmenttype;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.systementity.attachmenttype.AttachmentType;
import com.worldline.wcs.base.jpa.systementity.attachmenttype.AttachmentTypeRepository;
import com.worldline.wcs.base.model.WcsException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class AttachmentTypeServiceTest {

    @Mock
    private AttachmentTypeRepository attachmentTypeRepository;

    @InjectMocks
    private AttachmentTypeService attachmentTypeService;

    @Test
    void createRejectsNonAlphanumericId() {
        AttachmentTypeSaveRequest request = new AttachmentTypeSaveRequest("A-01", "Contract", null, "Y");

        assertThatThrownBy(() -> attachmentTypeService.create(request))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("字母或数字");
    }

    @Test
    void createSavesNormalizedAttachmentType() {
        AttachmentTypeSaveRequest request = new AttachmentTypeSaveRequest(" A01 ", " Contract ", " Desc ", "n");
        when(attachmentTypeRepository.existsById("A01")).thenReturn(false);

        attachmentTypeService.create(request);

        ArgumentCaptor<AttachmentType> captor = ArgumentCaptor.forClass(AttachmentType.class);
        verify(attachmentTypeRepository).save(captor.capture());
        assertThat(captor.getValue().getTypId()).isEqualTo("A01");
        assertThat(captor.getValue().getTypName()).isEqualTo("Contract");
        assertThat(captor.getValue().getTypDesc()).isEqualTo("Desc");
        assertThat(captor.getValue().getIsvalid()).isEqualTo("N");
    }

    @Test
    void removeWrapsConstraintFailure() {
        doThrow(new DataIntegrityViolationException("fk")).when(attachmentTypeRepository).deleteAllByIdInBatch(any());

        assertThatThrownBy(() -> attachmentTypeService.remove(new AttachmentTypeRemoveRequest(List.of("A001"))))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("无法删除");
    }
}
