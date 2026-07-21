package com.worldline.wcs.base.enums;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@ExtendWith(MockitoExtension.class)
class EnumLoaderTest {

    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;

    @Test
    void loadByNameReturnsManualEnumEntries() {
        EnumLoader loader = new EnumLoader(jdbcTemplate, new PathMatchingResourcePatternResolver());

        EnumLoader.EnumData result = loader.loadByName("tfStatusList");

        assertThat(result.getData())
                .containsExactly(
                        new EnumLoader.EnumEntry("T", "是"),
                        new EnumLoader.EnumEntry("F", "否"));
        assertThat(result.getDataMap()).containsEntry("T", "是").containsEntry("F", "否");
    }

    @Test
    void loadByNameReturnsSqlEnumEntriesAndSkipsCacheWhenDisabled() {
        when(jdbcTemplate.queryForList(contains("REQUEST_STATUS_CODE"), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(
                        Map.of("ID", "20", "VALUE", "正常"),
                        Map.of("ID", "24", "VALUE", "已结清")))
                .thenReturn(List.of(Map.of("ID", "25", "VALUE", "已提前结清")));
        EnumLoader loader = new EnumLoader(jdbcTemplate, new PathMatchingResourcePatternResolver());

        EnumLoader.EnumData first = loader.loadByName("requestStatusCde");

        assertThat(first.getData())
                .containsExactly(
                        new EnumLoader.EnumEntry("20", "正常"),
                        new EnumLoader.EnumEntry("24", "已结清"));
        verify(jdbcTemplate, times(2)).queryForList(contains("REQUEST_STATUS_CODE"), any(MapSqlParameterSource.class));
    }
}
