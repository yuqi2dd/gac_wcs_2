package com.worldline.wcs.web.system.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.web.system.base.service.UserService;
import com.worldline.wcs.web.system.base.dto.UserCreateRequest;
import com.worldline.wcs.base.jpa.system.entity.User;
import com.worldline.wcs.base.jpa.system.entity.UserPasswordHistory;
import com.worldline.wcs.base.jpa.maintainhistory.entity.MaintainHistory;
import com.worldline.wcs.web.system.maintainhistory.logger.MaintainLoggerSupport;
import com.worldline.wcs.base.jpa.system.repository.PositionRepository;
import com.worldline.wcs.base.jpa.system.repository.RoleRepository;
import com.worldline.wcs.base.jpa.system.repository.UserPasswordHistoryRepository;
import com.worldline.wcs.base.jpa.system.repository.UserPositionRepository;
import com.worldline.wcs.base.jpa.system.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserServiceMaintainHistoryTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PositionRepository positionRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private UserPasswordHistoryRepository userPasswordHistoryRepository;
    @Mock
    private UserPositionRepository userPositionRepository;
    @Mock
    private MaintainLoggerSupport maintainLoggerSupport;

    @InjectMocks
    private UserService userService;

    @Test
    void createWritesMaintainHistoryAfterUserSave() {
        UserCreateRequest req = new UserCreateRequest();
        req.setUserId("user1");
        req.setPassword("Pass1234");

        when(userRepository.existsById("user1")).thenReturn(false);

        userService.create(req);

        verify(userRepository).save(any(User.class));
        verify(userPasswordHistoryRepository).save(any(UserPasswordHistory.class));
        ArgumentCaptor<MaintainHistory> historyCaptor = ArgumentCaptor.forClass(MaintainHistory.class);
        verify(maintainLoggerSupport).save(historyCaptor.capture());
        MaintainHistory history = historyCaptor.getValue();
        assertThatCode(() -> history.getLogId().length()).doesNotThrowAnyException();
        org.assertj.core.api.Assertions.assertThat(history.getModleType()).isEqualTo("用户管理");
        org.assertj.core.api.Assertions.assertThat(history.getOperateType()).isEqualTo("新增");
        org.assertj.core.api.Assertions.assertThat(history.getOperator()).isEqualTo("SYSTEM");
        org.assertj.core.api.Assertions.assertThat(history.getContent()).isEqualTo("新增记录.user1.");
    }

    @Test
    void createIgnoresMaintainHistoryFailure() {
        UserCreateRequest req = new UserCreateRequest();
        req.setUserId("user2");
        req.setPassword("Pass1234");

        when(userRepository.existsById("user2")).thenReturn(false);
        org.mockito.Mockito.doThrow(new RuntimeException("db error")).when(maintainLoggerSupport).save(any(MaintainHistory.class));

        assertThatCode(() -> userService.create(req)).doesNotThrowAnyException();

        verify(userRepository).save(any(User.class));
        verify(userPasswordHistoryRepository).save(any(UserPasswordHistory.class));
        verify(maintainLoggerSupport).save(any(MaintainHistory.class));
    }
}
