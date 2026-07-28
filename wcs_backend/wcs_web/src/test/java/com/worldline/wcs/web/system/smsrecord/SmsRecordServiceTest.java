package com.worldline.wcs.web.system.smsrecord;

import static java.util.Map.entry;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import com.worldline.wcs.web.system.smsrecord.dto.SmsRecordDto;
import com.worldline.wcs.web.system.smsrecord.dto.SmsRecordFilterDto;
import com.worldline.wcs.web.system.smsrecord.service.SmsRecordService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@ExtendWith(MockitoExtension.class)
class SmsRecordServiceTest {

    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;

    @InjectMocks
    private SmsRecordService smsRecordService;

    @Test
    void queryTrimsFiltersAppliesLikeAndMapsSendType() {
        SearchCommonVO<SmsRecordFilterDto> request = new SearchCommonVO<>();
        request.setPageIndex(2);
        request.setPageSize(5);
        SmsRecordFilterDto filters = new SmsRecordFilterDto();
        filters.setContractNo("  CN001  ");
        filters.setBpFullname("  张三  ");
        filters.setPhoneNo("  138  ");
        request.setFilters(filters);

        when(jdbcTemplate.queryForObject(contains("select count(1) from ("), any(MapSqlParameterSource.class), eq(Long.class)))
                .thenReturn(1L);
        when(jdbcTemplate.queryForList(contains("where rn > :startRow"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.ofEntries(
                        entry("RECORDID", "REC-1"),
                        entry("CONTRACTNO", "CN001"),
                        entry("SENDTIME", "2026-06-18 09:00:00"),
                        entry("BPFULLNAME", "张三"),
                        entry("TEMPLATEID", "T001"),
                        entry("TEMPLATENAME", "逾期提醒"),
                        entry("SMSPHONE", "13800001111"),
                        entry("SENDTYPE", "自动"))));

        PageInfo<SmsRecordDto> page = smsRecordService.query(request);

        assertThat(page.pageIndex()).isEqualTo(2);
        assertThat(page.pageSize()).isEqualTo(5);
        assertThat(page.total()).isEqualTo(1);
        assertThat(page.list()).hasSize(1);
        SmsRecordDto row = page.list().get(0);
        assertThat(row.recordId()).isEqualTo("REC-1");
        assertThat(row.contractNo()).isEqualTo("CN001");
        assertThat(row.sendTime()).isEqualTo("2026-06-18 09:00:00");
        assertThat(row.bpFullname()).isEqualTo("张三");
        assertThat(row.templateId()).isEqualTo("T001");
        assertThat(row.templateName()).isEqualTo("逾期提醒");
        assertThat(row.smsPhone()).isEqualTo("13800001111");
        assertThat(row.sendType()).isEqualTo("自动");

        verify(jdbcTemplate).queryForObject(
                contains("select count(1) from ("),
                argThat((MapSqlParameterSource params) ->
                        "%CN001%".equals(params.getValue("contractNo"))
                                && "%张三%".equals(params.getValue("bpFullname"))
                                && "%138%".equals(params.getValue("phoneNo"))),
                eq(Long.class));
    }

    @Test
    void queryWithoutFiltersSkipsLikeClauses() {
        SearchCommonVO<SmsRecordFilterDto> request = new SearchCommonVO<>();
        request.setPageIndex(1);
        request.setPageSize(10);

        when(jdbcTemplate.queryForObject(contains("select count(1) from ("), any(MapSqlParameterSource.class), eq(Long.class)))
                .thenReturn(0L);
        when(jdbcTemplate.queryForList(contains("where rn > :startRow"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of());

        PageInfo<SmsRecordDto> page = smsRecordService.query(request);

        assertThat(page.total()).isZero();
        assertThat(page.list()).isEmpty();

        verify(jdbcTemplate).queryForObject(
                argThat((String sql) ->
                        !sql.contains(":contractNo")
                                && !sql.contains(":bpFullname")
                                && !sql.contains(":phoneNo")
                                && sql.contains("case when B.USER_ID = 'system'")),
                any(MapSqlParameterSource.class),
                eq(Long.class));
    }
}
