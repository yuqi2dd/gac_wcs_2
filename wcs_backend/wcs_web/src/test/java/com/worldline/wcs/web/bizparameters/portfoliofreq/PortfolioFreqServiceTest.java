package com.worldline.wcs.web.bizparameters.portfoliofreq;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.portfoliofreq.PortfolioFreq;
import com.worldline.wcs.base.jpa.portfoliofreq.PortfolioFreqRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.jpa.taskcategory.entity.TaskCaseType;
import com.worldline.wcs.base.jpa.taskcategory.repository.TaskCaseTypeRepository;
import com.worldline.wcs.base.jpa.system.entity.User;
import com.worldline.wcs.base.jpa.system.repository.UserRepository;
import java.sql.Timestamp;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.i18n.LocaleContextHolder;

@ExtendWith(MockitoExtension.class)
class PortfolioFreqServiceTest {

    @Mock
    private PortfolioFreqRepository portfolioFreqRepository;

    @Mock
    private TaskCaseTypeRepository taskCaseTypeRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private jakarta.persistence.EntityManager entityManager;

    @InjectMocks
    private PortfolioFreqService portfolioFreqService;

    @AfterEach
    void tearDown() {
        LocaleContextHolder.resetLocaleContext();
    }

    @Test
    void queryReturnsFixedOrderAndLocalizedNames() {
        LocaleContextHolder.setLocale(Locale.SIMPLIFIED_CHINESE);
        PortfolioFreq litig = buildFreq("LITIG_COLL", 8, "u3", "2026-06-15 10:00:00");
        PortfolioFreq field = buildFreq("FIELD_COLL", 5, "u1", "2026-06-15 08:00:00");
        PortfolioFreq outsrc = buildFreq("OUTSR_COLL", 6, "u2", "2026-06-15 09:00:00");
        when(portfolioFreqRepository.findAll()).thenReturn(List.of(litig, field, outsrc));
        when(taskCaseTypeRepository.findById("FIELD_COLL")).thenReturn(Optional.of(caseType("FIELD_COLL", "实地阶段", "Field Stage")));
        when(taskCaseTypeRepository.findById("OUTSR_COLL")).thenReturn(Optional.of(caseType("OUTSR_COLL", "外包阶段", "Outsource Stage")));
        when(taskCaseTypeRepository.findById("LITIG_COLL")).thenReturn(Optional.of(caseType("LITIG_COLL", "诉讼阶段", "Litigation Stage")));
        when(userRepository.findById("u1")).thenReturn(Optional.of(user("u1", "张三", "Tom")));
        when(userRepository.findById("u2")).thenReturn(Optional.of(user("u2", "李四", "Jerry")));
        when(userRepository.findById("u3")).thenReturn(Optional.of(user("u3", "王五", "Kevin")));

        PortfolioFreqQueryResponse response = portfolioFreqService.query(1, 10);

        assertThat(response.items()).extracting(PortfolioFreqDto::caseTypeId)
                .containsExactly("FIELD_COLL", "OUTSR_COLL", "LITIG_COLL");
        assertThat(response.items()).extracting(PortfolioFreqDto::caseTypeNameI18N)
                .containsExactly("实地阶段", "外包阶段", "诉讼阶段");
    }

    @Test
    void detailReturnsLocalizedRecord() {
        LocaleContextHolder.setLocale(Locale.SIMPLIFIED_CHINESE);
        PortfolioFreq entity = buildFreq("FIELD_COLL", 5, "u1", "2026-06-15 08:00:00");
        when(portfolioFreqRepository.findById("FIELD_COLL")).thenReturn(Optional.of(entity));
        when(taskCaseTypeRepository.findById("FIELD_COLL")).thenReturn(Optional.of(caseType("FIELD_COLL", "实地阶段", "Field Stage")));
        when(userRepository.findById("u1")).thenReturn(Optional.of(user("u1", "张三", "Tom")));

        PortfolioFreqDto dto = portfolioFreqService.detail(" FIELD_COLL ");

        assertThat(dto.caseTypeNameI18N()).isEqualTo("实地阶段");
        assertThat(dto.updateUserNameI18N()).isEqualTo("张三");
    }

    @Test
    void updateRejectsInvalidFrequency() {
        assertThatThrownBy(() -> portfolioFreqService.update(new PortfolioFreqUpdateRequest("FIELD_COLL", 0)))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("频率（天数）");
    }

    @Test
    void updateWritesOperatorAndTime() {
        PortfolioFreq entity = buildFreq("FIELD_COLL", 5, "old-user", "2026-06-15 08:00:00");
        when(portfolioFreqRepository.findById("FIELD_COLL")).thenReturn(Optional.of(entity));

        portfolioFreqService.update(new PortfolioFreqUpdateRequest("FIELD_COLL", 7));

        ArgumentCaptor<PortfolioFreq> captor = ArgumentCaptor.forClass(PortfolioFreq.class);
        verify(portfolioFreqRepository).save(captor.capture());
        assertThat(captor.getValue().getPflFreq()).isEqualTo(7);
        assertThat(captor.getValue().getUpdateBy()).isEqualTo("SYSTEM");
        assertThat(captor.getValue().getUpdateTime()).isNotNull();
    }

    private PortfolioFreq buildFreq(String caseTypeId, int freq, String updateBy, String timestamp) {
        PortfolioFreq entity = new PortfolioFreq();
        entity.setCaseTypeId(caseTypeId);
        entity.setPflFreq(freq);
        entity.setUpdateBy(updateBy);
        entity.setUpdateTime(Timestamp.valueOf(timestamp));
        return entity;
    }

    private TaskCaseType caseType(String id, String cn, String en) {
        TaskCaseType taskCaseType = new TaskCaseType();
        taskCaseType.setCaseTypeId(id);
        taskCaseType.setCaseTypeNameCn(cn);
        taskCaseType.setCaseTypeNameEn(en);
        return taskCaseType;
    }

    private User user(String id, String cn, String en) {
        User user = new User();
        user.setUserId(id);
        user.setUserNameCn(cn);
        user.setUserNameEn(en);
        return user;
    }
}
