package com.worldline.wcs.base.service.time;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.config.BusinessDateCacheProperties;
import com.worldline.wcs.base.jpa.legacyframe.CutOver;
import com.worldline.wcs.base.jpa.legacyframe.CutOverRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SystemBusinessDateServiceTest {

    private static final ZoneId ZONE_ID = ZoneId.of("Asia/Shanghai");
    private static final Instant INSTANT = Instant.parse("2026-06-19T08:15:30Z");

    @Mock
    private CutOverRepository cutOverRepository;

    private BusinessDateCacheProperties cacheProperties;
    private SystemBusinessDateService service;

    @BeforeEach
    void setUp() {
        cacheProperties = defaultCacheProperties();
        service = newService(Clock.fixed(INSTANT, ZONE_ID));
    }

    @Test
    void shouldReturnSystemValuesFromInjectedClock() {
        assertThat(service.currentInstant()).isEqualTo(INSTANT);
        assertThat(service.zoneId()).isEqualTo(ZONE_ID);
        assertThat(service.currentDate()).isEqualTo(LocalDate.of(2026, 6, 19));
        assertThat(service.currentDateTime()).isEqualTo(LocalDateTime.of(2026, 6, 19, 16, 15, 30));
    }

    @Test
    void businessDateReadsCurrDateFromCutOver() {
        when(cutOverRepository.findById(BusinessDateConstants.CASE_TYPE_ONE))
                .thenReturn(Optional.of(cutOver(
                        date(2026, 6, 18),
                        date(2026, 6, 17),
                        date(2026, 6, 19))));

        assertThat(service.businessDate()).isEqualTo(LocalDate.of(2026, 6, 18));
        assertThat(service.businessDate(BusinessDateConstants.CASE_TYPE_ONE)).isEqualTo(LocalDate.of(2026, 6, 18));
        assertThat(service.formatBusinessDate(BusinessDateConstants.DATE_PATTERN, BusinessDateConstants.CASE_TYPE_ONE))
                .isEqualTo("2026-06-18");
    }

    @Test
    void businessDateFallsBackToSystemDateWhenCutOverMissing() {
        when(cutOverRepository.findById(BusinessDateConstants.CASE_TYPE_ONE)).thenReturn(Optional.empty());

        assertThat(service.businessDate()).isEqualTo(LocalDate.of(2026, 6, 19));
    }

    @Test
    void businessDateTimeUsesBusinessDateWithSystemTime() {
        when(cutOverRepository.findById(BusinessDateConstants.CASE_TYPE_ONE))
                .thenReturn(Optional.of(cutOver(
                        date(2026, 6, 18),
                        date(2026, 6, 17),
                        date(2026, 6, 19))));

        assertThat(service.businessDateTime(BusinessDateConstants.CASE_TYPE_ONE))
                .isEqualTo(LocalDateTime.of(2026, 6, 18, 16, 15, 30));
    }

    @Test
    void nextAndPreviousBusinessDatesReadCutOverColumns() {
        when(cutOverRepository.findById(BusinessDateConstants.CASE_TYPE_ONE))
                .thenReturn(Optional.of(cutOver(
                        date(2026, 6, 18),
                        date(2026, 6, 17),
                        date(2026, 6, 19))));

        assertThat(service.nextBusinessDate(BusinessDateConstants.CASE_TYPE_ONE))
                .isEqualTo(LocalDate.of(2026, 6, 19));
        assertThat(service.previousBusinessDate(BusinessDateConstants.CASE_TYPE_ONE))
                .isEqualTo(LocalDate.of(2026, 6, 17));
    }

    @Test
    void cutOverLookupIsCachedWithinTtl() {
        when(cutOverRepository.findById(BusinessDateConstants.CASE_TYPE_ONE))
                .thenReturn(Optional.of(cutOver(
                        date(2026, 6, 18),
                        date(2026, 6, 17),
                        date(2026, 6, 19))));

        assertThat(service.businessDate()).isEqualTo(LocalDate.of(2026, 6, 18));
        assertThat(service.businessDate()).isEqualTo(LocalDate.of(2026, 6, 18));

        verify(cutOverRepository, times(1)).findById(eq(BusinessDateConstants.CASE_TYPE_ONE));
    }

    @Test
    void cutOverLookupBypassesCacheWhenDisabled() {
        cacheProperties.setEnabled(false);
        service = newService(Clock.fixed(INSTANT, ZONE_ID));
        when(cutOverRepository.findById(BusinessDateConstants.CASE_TYPE_ONE))
                .thenReturn(Optional.of(cutOver(
                        date(2026, 6, 18),
                        date(2026, 6, 17),
                        date(2026, 6, 19))));

        assertThat(service.businessDate()).isEqualTo(LocalDate.of(2026, 6, 18));
        assertThat(service.businessDate()).isEqualTo(LocalDate.of(2026, 6, 18));

        verify(cutOverRepository, times(2)).findById(eq(BusinessDateConstants.CASE_TYPE_ONE));
    }

    private SystemBusinessDateService newService(Clock clock) {
        return new SystemBusinessDateService(cutOverRepository, cacheProperties, clock);
    }

    private BusinessDateCacheProperties defaultCacheProperties() {
        BusinessDateCacheProperties properties = new BusinessDateCacheProperties();
        properties.setEnabled(true);
        properties.setMaximumSize(100);
        return properties;
    }

    private CutOver cutOver(LocalDate currDate, LocalDate preDate, LocalDate nextDate) {
        CutOver cutOver = new CutOver();
        cutOver.setCaseTypeId(BusinessDateConstants.CASE_TYPE_ONE);
        cutOver.setCurrDate(currDate);
        cutOver.setPreDate(preDate);
        cutOver.setNextDate(nextDate);
        cutOver.setIsvalid("Y");
        return cutOver;
    }

    private LocalDate date(int year, int month, int day) {
        return LocalDate.of(year, month, day);
    }
}
