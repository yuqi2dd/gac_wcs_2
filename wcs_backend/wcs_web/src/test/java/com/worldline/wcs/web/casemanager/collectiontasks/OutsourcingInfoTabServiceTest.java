package com.worldline.wcs.web.casemanager.collectiontasks;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.system.Position;
import com.worldline.wcs.base.jpa.system.PositionRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.outsourcinginfo.OutsourcingInfoTabDto;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.outsourcinginfo.OutsourcingInfoTabService;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@ExtendWith(MockitoExtension.class)
class OutsourcingInfoTabServiceTest {

    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;
    @Mock
    private PositionRepository positionRepository;

    private OutsourcingInfoTabService service;

    @BeforeEach
    void setUp() {
        service = new OutsourcingInfoTabService(jdbcTemplate, positionRepository);
    }

    @Test
    void detailThrowsWhenPositionIdMissing() {
        assertThatThrownBy(() -> service.detail("CASE-1", null))
                .isInstanceOf(WcsException.class)
                .hasMessage("positionId 不能为空");
    }

    @Test
    void detailHidesHistoryForOutsourcePosition() {
        when(jdbcTemplate.queryForList(anyString(), any(MapSqlParameterSource.class))).thenReturn(List.of(
                Map.ofEntries(
                        Map.entry("CURRENTOUTSOURCINGCOMPANY", "甲公司"),
                        Map.entry("COMMITMENT", "收全款"),
                        Map.entry("CURRENTHAND", "1"),
                        Map.entry("PLACDATE", Timestamp.valueOf(LocalDateTime.of(2026, 1, 2, 8, 0))),
                        Map.entry("DUEDATE", Timestamp.valueOf(LocalDateTime.of(2026, 1, 30, 8, 0))),
                        Map.entry("PLACAMOUNT", new BigDecimal("1000.00")),
                        Map.entry("OUTSOURCINGREPRESENTATIVE", "张三"),
                        Map.entry("CONTACTPHONE", "123456"),
                        Map.entry("ASSIGNOVERDUEDD", "9"),
                        Map.entry("ASSIGNPERSON", "李四"))));
        when(positionRepository.findById("POS-1")).thenReturn(Optional.of(position("Y")));

        OutsourcingInfoTabDto dto = service.detail("CASE-1", "POS-1");

        assertThat(dto.historyVisible()).isFalse();
        assertThat(dto.historyRecords()).isEmpty();
        assertThat(dto.currentOutsourcing().currentOutsourcingCompany()).isEqualTo("甲公司");
        assertThat(dto.currentOutsourcing().placDate()).isEqualTo("2026-01-02");
        verify(positionRepository).findById("POS-1");
    }

    @Test
    void detailShowsHistoryForNonOutsourcePositionInAscendingOrder() {
        when(jdbcTemplate.queryForList(anyString(), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.ofEntries(
                        Map.entry("CURRENTOUTSOURCINGCOMPANY", "甲公司"),
                        Map.entry("COMMITMENT", "收逾期款"),
                        Map.entry("CURRENTHAND", "2"),
                        Map.entry("PLACDATE", Timestamp.valueOf(LocalDateTime.of(2026, 2, 2, 8, 0))),
                        Map.entry("DUEDATE", Timestamp.valueOf(LocalDateTime.of(2026, 2, 28, 8, 0))),
                        Map.entry("PLACAMOUNT", new BigDecimal("2500.00")),
                        Map.entry("OUTSOURCINGREPRESENTATIVE", "赵六"),
                        Map.entry("CONTACTPHONE", "99999"),
                        Map.entry("ASSIGNOVERDUEDD", "12"),
                        Map.entry("ASSIGNPERSON", "王五"))),
                        List.of(
                                Map.ofEntries(
                                        Map.entry("COMPANY", "一手公司"),
                                        Map.entry("COMMITMENT", "收车"),
                                        Map.entry("HAND", "1"),
                                        Map.entry("PLACDATE", Timestamp.valueOf(LocalDateTime.of(2025, 11, 1, 8, 0))),
                                        Map.entry("DUEDATE", Timestamp.valueOf(LocalDateTime.of(2025, 11, 30, 8, 0))),
                                        Map.entry("PLACAMOUNT", new BigDecimal("800.00")),
                                        Map.entry("ASSIGNOVERDUEDD", "5"),
                                        Map.entry("ASSIGNPERSON", "甲")),
                                Map.ofEntries(
                                        Map.entry("COMPANY", "二手公司"),
                                        Map.entry("COMMITMENT", "收逾期款"),
                                        Map.entry("HAND", "2"),
                                        Map.entry("PLACDATE", Timestamp.valueOf(LocalDateTime.of(2025, 12, 1, 8, 0))),
                                        Map.entry("DUEDATE", Timestamp.valueOf(LocalDateTime.of(2025, 12, 31, 8, 0))),
                                        Map.entry("PLACAMOUNT", new BigDecimal("900.00")),
                                        Map.entry("ASSIGNOVERDUEDD", "8"),
                                        Map.entry("ASSIGNPERSON", "乙"))));
        when(positionRepository.findById("POS-2")).thenReturn(Optional.of(position("N")));

        OutsourcingInfoTabDto dto = service.detail("CASE-1", "POS-2");

        assertThat(dto.historyVisible()).isTrue();
        assertThat(dto.currentOutsourcing().commitment()).isEqualTo("收逾期款");
        assertThat(dto.historyRecords()).hasSize(2);
        assertThat(dto.historyRecords().get(0).company()).isEqualTo("一手公司");
        assertThat(dto.historyRecords().get(0).placDate()).isEqualTo("2025-11-01");
        assertThat(dto.historyRecords().get(1).company()).isEqualTo("二手公司");
    }

    @Test
    void detailReturnsEmptyCurrentWhenNoCurrentRecord() {
        when(jdbcTemplate.queryForList(anyString(), any(MapSqlParameterSource.class))).thenReturn(List.of(), List.of());
        when(positionRepository.findById("POS-2")).thenReturn(Optional.of(position("N")));

        OutsourcingInfoTabDto dto = service.detail("CASE-1", "POS-2");

        assertThat(dto.currentOutsourcing()).isNotNull();
        assertThat(dto.currentOutsourcing().currentOutsourcingCompany()).isNull();
        assertThat(dto.historyVisible()).isTrue();
        assertThat(dto.historyRecords()).isEmpty();
    }

    @Test
    void detailKeepsCurrentQueryOnlyWhenHistoryHidden() {
        when(jdbcTemplate.queryForList(anyString(), any(MapSqlParameterSource.class))).thenReturn(List.of());
        when(positionRepository.findById("POS-1")).thenReturn(Optional.of(position("Y")));

        service.detail("CASE-1", "POS-1");

        verify(jdbcTemplate).queryForList(anyString(), any(MapSqlParameterSource.class));
        verify(positionRepository).findById("POS-1");
    }

    private Position position(String isOutsource) {
        Position position = new Position();
        position.setPositionId("POS");
        position.setIsOutsource(isOutsource);
        return position;
    }
}
