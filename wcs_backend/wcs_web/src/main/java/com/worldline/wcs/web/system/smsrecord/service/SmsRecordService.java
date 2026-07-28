package com.worldline.wcs.web.system.smsrecord.service;

import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import com.worldline.wcs.web.system.smsrecord.dto.SmsRecordDto;
import com.worldline.wcs.web.system.smsrecord.dto.SmsRecordFilterDto;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 短信日志记录查询服务。
 * 对齐旧 CCSMSService.getSmsRecord：联查 BD_CHANNEL_RECORD 与 CM_CASE_SUM，
 * 展示用 SEND_TYPE 按 USER_ID 派生（system→自动，其它→人工）。
 */
@Service
public class SmsRecordService {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public SmsRecordService(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 分页查询短信发送日志。
     *
     * @param request 分页参数与可选模糊条件
     * @return 分页结果；filters 为空时不过滤
     */
    @Transactional(readOnly = true)
    public PageInfo<SmsRecordDto> query(SearchCommonVO<SmsRecordFilterDto> request) {
        int pageIndex = Math.max(1, request == null ? 1 : request.getPageIndex());
        int pageSize = Math.max(0, request == null ? 10 : request.getPageSize());
        if (pageSize == 0) {
            pageSize = 1000;
        }

        SmsRecordFilterDto filters = request == null ? null : request.getFilters();
        String contractNo = trimToNull(filters == null ? null : filters.getContractNo());
        String bpFullname = trimToNull(filters == null ? null : filters.getBpFullname());
        String phoneNo = trimToNull(filters == null ? null : filters.getPhoneNo());

        MapSqlParameterSource params = new MapSqlParameterSource();
        String baseSql = buildBaseSql(contractNo, bpFullname, phoneNo, params);
        long total = queryCount(baseSql, params);
        List<SmsRecordDto> list = queryPage(baseSql, params, pageIndex, pageSize).stream()
                .map(this::toDto)
                .toList();
        return PageInfo.of(pageIndex, pageSize, total, list);
    }

    /**
     * 组装旧 getSmsRecord 等价 SQL：INNER JOIN + 三条件 LIKE + SEND_TYPE 派生。
     * 旧 SQL 无 order by；日志页按发送时间倒序，便于浏览最近记录。
     */
    private String buildBaseSql(
            String contractNo, String bpFullname, String phoneNo, MapSqlParameterSource params) {
        StringBuilder sql = new StringBuilder("""
                select B.RECORD_ID as recordId,
                       C.CONTRACT_NO as contractNo,
                       to_char(B.SEND_TIME, 'YYYY-MM-DD HH24:MI:SS') as sendTime,
                       B.BP_FULLNAME as bpFullname,
                       B.TEMPLATE_ID as templateId,
                       B.TEMPLATE_NAME as templateName,
                       B.SMS_PHONE as smsPhone,
                       case when B.USER_ID = 'system' then '自动' else '人工' end as sendType
                  from BD_CHANNEL_RECORD B
                  join CM_CASE_SUM C on C.CASE_ID = B.CASE_ID
                 where 1 = 1
                """);
        if (contractNo != null) {
            sql.append(" and C.CONTRACT_NO like :contractNo ");
            params.addValue("contractNo", "%" + contractNo + "%");
        }
        if (bpFullname != null) {
            sql.append(" and B.BP_FULLNAME like :bpFullname ");
            params.addValue("bpFullname", "%" + bpFullname + "%");
        }
        if (phoneNo != null) {
            sql.append(" and B.SMS_PHONE like :phoneNo ");
            params.addValue("phoneNo", "%" + phoneNo + "%");
        }
        sql.append(" order by B.SEND_TIME desc nulls last, B.RECORD_ID asc ");
        return sql.toString();
    }

    private long queryCount(String baseSql, MapSqlParameterSource params) {
        Long total = jdbcTemplate.queryForObject("select count(1) from (" + baseSql + ")", params, Long.class);
        return total == null ? 0 : total;
    }

    private List<Map<String, Object>> queryPage(
            String baseSql, MapSqlParameterSource params, int pageIndex, int pageSize) {
        int startRow = (pageIndex - 1) * pageSize;
        int endRow = startRow + pageSize;
        MapSqlParameterSource pageParams = new MapSqlParameterSource(params.getValues())
                .addValue("startRow", startRow)
                .addValue("endRow", endRow);
        String sql = """
                select * from (
                    select inner_query.*, rownum as rn
                      from (
                """ + baseSql + """
                      ) inner_query
                     where rownum <= :endRow
                )
                where rn > :startRow
                """;
        return jdbcTemplate.queryForList(sql, pageParams);
    }

    private SmsRecordDto toDto(Map<String, Object> row) {
        return new SmsRecordDto(
                asString(row.get("RECORDID")),
                asString(row.get("CONTRACTNO")),
                asString(row.get("SENDTIME")),
                asString(row.get("BPFULLNAME")),
                asString(row.get("TEMPLATEID")),
                asString(row.get("TEMPLATENAME")),
                asString(row.get("SMSPHONE")),
                asString(row.get("SENDTYPE")));
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }
}
