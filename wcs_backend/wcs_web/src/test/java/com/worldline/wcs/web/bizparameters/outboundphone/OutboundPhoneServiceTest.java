package com.worldline.wcs.web.bizparameters.outboundphone;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhoneCategoryMappingAddRequest;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhoneSaveRequest;
import com.worldline.wcs.web.bizparameters.outboundphone.entity.OutboundPhone;
import com.worldline.wcs.web.bizparameters.outboundphone.entity.OutboundPhoneCategoryMapping;
import com.worldline.wcs.web.bizparameters.outboundphone.repository.OutboundPhoneCategoryMappingRepository;
import com.worldline.wcs.web.bizparameters.outboundphone.repository.OutboundPhoneRepository;
import com.worldline.wcs.web.bizparameters.outboundphone.repository.OutboundTaskCategoryRepository;
import com.worldline.wcs.web.bizparameters.outboundphone.service.OutboundPhoneService;
import com.worldline.wcs.web.bizparameters.taskcategory.entity.TaskCategory;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OutboundPhoneServiceTest {

    @Mock
    private OutboundPhoneRepository outboundPhoneRepository;

    @Mock
    private OutboundPhoneCategoryMappingRepository mappingRepository;

    @Mock
    private OutboundTaskCategoryRepository taskCategoryRepository;

    @InjectMocks
    private OutboundPhoneService outboundPhoneService;

    @Test
    void createSavesNormalizedOutboundPhone() {
        when(outboundPhoneRepository.existsByPhoneNo("123456")).thenReturn(false);

        outboundPhoneService.create(new OutboundPhoneSaveRequest(null, " 123456 ", "y"));

        ArgumentCaptor<OutboundPhone> captor = ArgumentCaptor.forClass(OutboundPhone.class);
        verify(outboundPhoneRepository).save(captor.capture());
        assertThat(captor.getValue().getPhoneNo()).isEqualTo("123456");
        assertThat(captor.getValue().getIsValid()).isEqualTo("Y");
        assertThat(captor.getValue().getSapId()).isNotBlank();
    }

    @Test
    void createRejectsDuplicatePhoneNo() {
        when(outboundPhoneRepository.existsByPhoneNo("123")).thenReturn(true);

        assertThatThrownBy(() -> outboundPhoneService.create(new OutboundPhoneSaveRequest(null, "123", "Y")))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("外呼号码已存在");
    }

    @Test
    void updateAllowsUnchangedPhoneNo() {
        OutboundPhone entity = new OutboundPhone();
        entity.setSapId("S1");
        entity.setPhoneNo("123");
        when(outboundPhoneRepository.findById("S1")).thenReturn(Optional.of(entity));
        when(outboundPhoneRepository.existsByPhoneNoAndSapIdNot("123", "S1")).thenReturn(false);

        outboundPhoneService.update(new OutboundPhoneSaveRequest("S1", "123", "N"));

        verify(outboundPhoneRepository).save(entity);
        assertThat(entity.getIsValid()).isEqualTo("N");
    }

    @Test
    void updateRejectsExistingPhoneNoOnDifferentRecord() {
        OutboundPhone entity = new OutboundPhone();
        entity.setSapId("S1");
        when(outboundPhoneRepository.findById("S1")).thenReturn(Optional.of(entity));
        when(outboundPhoneRepository.existsByPhoneNoAndSapIdNot("456", "S1")).thenReturn(true);

        assertThatThrownBy(() -> outboundPhoneService.update(new OutboundPhoneSaveRequest("S1", "456", "Y")))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("外呼号码已存在");
    }

    @Test
    void deleteRejectsWhenMappingsExist() {
        OutboundPhone entity = new OutboundPhone();
        entity.setSapId("S1");
        entity.setPhoneNo("123");
        when(outboundPhoneRepository.findById("S1")).thenReturn(Optional.of(entity));
        when(outboundPhoneRepository.countMappingsByPhoneNo("123")).thenReturn(1L);

        assertThatThrownBy(() -> outboundPhoneService.delete("S1"))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("无法删除");
    }

    @Test
    void addMappingRejectsDuplicateRelation() {
        TaskCategory category = new TaskCategory();
        category.setTaskCategoryId("TC1");
        category.setCaseTypeId("PHONE_COLL");
        when(outboundPhoneRepository.existsByPhoneNo("123")).thenReturn(true);
        when(taskCategoryRepository.findById("TC1")).thenReturn(Optional.of(category));
        when(mappingRepository.existsByPhoneNoAndTaskCategoryId("123", "TC1")).thenReturn(true);

        assertThatThrownBy(() -> outboundPhoneService.addMapping(new OutboundPhoneCategoryMappingAddRequest("123", "TC1")))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("映射已存在");
    }

    @Test
    void addMappingSavesNewRelation() {
        TaskCategory category = new TaskCategory();
        category.setTaskCategoryId("TC1");
        category.setCaseTypeId("PHONE_COLL");
        when(outboundPhoneRepository.existsByPhoneNo("123")).thenReturn(true);
        when(taskCategoryRepository.findById("TC1")).thenReturn(Optional.of(category));
        when(mappingRepository.existsByPhoneNoAndTaskCategoryId("123", "TC1")).thenReturn(false);

        outboundPhoneService.addMapping(new OutboundPhoneCategoryMappingAddRequest("123", "TC1"));

        ArgumentCaptor<OutboundPhoneCategoryMapping> captor = ArgumentCaptor.forClass(OutboundPhoneCategoryMapping.class);
        verify(mappingRepository).save(captor.capture());
        assertThat(captor.getValue().getPhoneNo()).isEqualTo("123");
        assertThat(captor.getValue().getTaskCategoryId()).isEqualTo("TC1");
    }
}
