package com.worldline.wcs.web.casemanager.taskreminder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.casemanager.taskreminder.dto.TaskReminderDeleteRequest;
import com.worldline.wcs.web.casemanager.taskreminder.dto.TaskReminderOpenRequest;
import com.worldline.wcs.base.jpa.taskreminder.entity.RemindInfo;
import com.worldline.wcs.base.jpa.taskreminder.repository.RemindInfoRepository;
import com.worldline.wcs.web.casemanager.taskreminder.service.TaskReminderService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@ExtendWith(MockitoExtension.class)
class TaskReminderServiceTest {

    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;

    @Mock
    private RemindInfoRepository remindInfoRepository;

    @InjectMocks
    private TaskReminderService taskReminderService;

    @Test
    void openMarksUnreadReminderAsViewed() {
        RemindInfo remindInfo = new RemindInfo();
        remindInfo.setRemindId("R1");
        remindInfo.setContent("content");
        remindInfo.setStatus("N");
        when(remindInfoRepository.countByRemindIdIn(any())).thenReturn(1L);
        when(jdbcTemplate.queryForObject(any(String.class), any(MapSqlParameterSource.class), eq(Long.class))).thenReturn(1L);
        when(remindInfoRepository.findById("R1")).thenReturn(Optional.of(remindInfo));

        var result = taskReminderService.open("u1", "p1", new TaskReminderOpenRequest("R1"));

        verify(remindInfoRepository).save(remindInfo);
        assertThat(remindInfo.getStatus()).isEqualTo("Y");
        assertThat(result.status()).isEqualTo("Y");
    }

    @Test
    void openKeepsViewedReminderUntouched() {
        RemindInfo remindInfo = new RemindInfo();
        remindInfo.setRemindId("R1");
        remindInfo.setContent("content");
        remindInfo.setStatus("Y");
        when(remindInfoRepository.countByRemindIdIn(any())).thenReturn(1L);
        when(jdbcTemplate.queryForObject(any(String.class), any(MapSqlParameterSource.class), eq(Long.class))).thenReturn(1L);
        when(remindInfoRepository.findById("R1")).thenReturn(Optional.of(remindInfo));

        var result = taskReminderService.open("u1", "p1", new TaskReminderOpenRequest("R1"));

        verify(remindInfoRepository, never()).save(remindInfo);
        assertThat(result.status()).isEqualTo("Y");
    }

    @Test
    void deleteRejectsEmptyIds() {
        assertThatThrownBy(() -> taskReminderService.delete("u1", "p1", new TaskReminderDeleteRequest(List.of())))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("remindIds 涓嶈兘涓虹┖");
    }

    @Test
    void deleteRejectsInvisibleReminder() {
        when(remindInfoRepository.countByRemindIdIn(any())).thenReturn(1L);
        when(jdbcTemplate.queryForObject(any(String.class), any(MapSqlParameterSource.class), eq(Long.class))).thenReturn(0L);

        assertThatThrownBy(() -> taskReminderService.delete("u1", "p1", new TaskReminderDeleteRequest(List.of("R1"))))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("鏃犳潈璁块棶");
    }
}

