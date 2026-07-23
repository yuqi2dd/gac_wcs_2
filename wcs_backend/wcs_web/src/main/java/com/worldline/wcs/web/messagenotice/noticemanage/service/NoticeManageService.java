package com.worldline.wcs.web.messagenotice.noticemanage.service;

import com.worldline.wcs.base.jpa.legacycc.NoticeReader;
import com.worldline.wcs.base.jpa.legacycc.NoticeReaderRepository;
import com.worldline.wcs.base.jpa.legacyframe.Notice;
import com.worldline.wcs.base.jpa.legacyframe.NoticeRepository;
import com.worldline.wcs.base.jpa.system.RoleRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.service.system.SystemParamLookupService;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.messagenotice.noticemanage.dto.NoticeDeleteRequest;
import com.worldline.wcs.web.messagenotice.noticemanage.dto.NoticeDetailDto;
import com.worldline.wcs.web.messagenotice.noticemanage.dto.NoticeListItem;
import com.worldline.wcs.web.messagenotice.noticemanage.dto.NoticePreAddResponse;
import com.worldline.wcs.web.messagenotice.noticemanage.dto.NoticeQueryResponse;
import com.worldline.wcs.web.messagenotice.noticemanage.dto.NoticeRoleOption;
import com.worldline.wcs.web.messagenotice.noticemanage.dto.NoticeSaveRequest;
import com.worldline.wcs.web.messagenotice.noticemanage.dto.NoticeUpdateRequest;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

/**
 * 公告管理业务：列表（自己发布 ∪ 角色可读）、发布、详情、编辑、删除。
 * 对齐旧 NoticeWebAction；外部推送仅保留 isPush 入参兼容，不调用 PushMessageUtil。
 */
@Service
public class NoticeManageService {

    private static final String AVAILABLE_DAYS = "AVAILABLE_DAYS";
    private static final SimpleDateFormat DAY_FMT = new SimpleDateFormat("yyyy-MM-dd");
    private static final SimpleDateFormat TIME_FMT = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    private final CurrentRequestContextService currentRequestContextService;
    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final NoticeRepository noticeRepository;
    private final NoticeReaderRepository noticeReaderRepository;
    private final RoleRepository roleRepository;
    private final SystemParamLookupService systemParamLookupService;
    private final SystemBusinessDateService businessDateService;

    public NoticeManageService(
            CurrentRequestContextService currentRequestContextService,
            NamedParameterJdbcTemplate jdbcTemplate,
            NoticeRepository noticeRepository,
            NoticeReaderRepository noticeReaderRepository,
            RoleRepository roleRepository,
            SystemParamLookupService systemParamLookupService,
            SystemBusinessDateService businessDateService) {
        this.currentRequestContextService = currentRequestContextService;
        this.jdbcTemplate = jdbcTemplate;
        this.noticeRepository = noticeRepository;
        this.noticeReaderRepository = noticeReaderRepository;
        this.roleRepository = roleRepository;
        this.systemParamLookupService = systemParamLookupService;
        this.businessDateService = businessDateService;
    }

    /** 可见公告列表：自己创建 ∪ 角色可读（排除自己创建的重复）。 */
    @Transactional(readOnly = true)
    public NoticeQueryResponse query() {
        String normalizedUserId = currentRequestContextService.currentUserId();
        List<NoticeListItem> items = jdbcTemplate.query(
                """
                select * from (
                    select sn.NOTICE_ID,
                           sn.TITLE,
                           sn.BODY,
                           sn.CREATE_USER,
                           sn.CREATE_DATETIME,
                           sn.MODIFY_USER,
                           sn.MODIFY_DATETIME,
                           sn.INVALID_DATE
                      from SM_NOTICE sn
                     where sn.CREATE_USER = :userId
                    union
                    select sn.NOTICE_ID,
                           sn.TITLE,
                           sn.BODY,
                           sn.CREATE_USER,
                           sn.CREATE_DATETIME,
                           sn.MODIFY_USER,
                           sn.MODIFY_DATETIME,
                           sn.INVALID_DATE
                      from SM_NOTICE sn
                     inner join SM_NOTICE_READER snr on snr.NOTICE_ID = sn.NOTICE_ID
                     where snr.ROLE_ID in (
                            select distinct srp.ROLE_ID
                              from SM_USER_POSITION sup
                             inner join SM_ROLE_POSITION srp on sup.POSITION_ID = srp.POSITION_ID
                             where sup.USER_ID = :userId
                     )
                       and sn.CREATE_USER <> :userId
                )
                order by NOTICE_ID desc
                """,
                new MapSqlParameterSource("userId", normalizedUserId),
                (rs, rowNum) -> {
                    String createUser = rs.getString("CREATE_USER");
                    return new NoticeListItem(
                            rs.getInt("NOTICE_ID"),
                            rs.getString("TITLE"),
                            rs.getString("BODY"),
                            createUser,
                            formatDateTime(rs.getTimestamp("CREATE_DATETIME")),
                            rs.getString("MODIFY_USER"),
                            formatDateTime(rs.getTimestamp("MODIFY_DATETIME")),
                            formatDay(rs.getDate("INVALID_DATE")),
                            normalizedUserId.equals(createUser));
                });
        return new NoticeQueryResponse(items);
    }

    /** 发布前：全部角色 + 默认失效日（业务日 + AVAILABLE_DAYS）。 */
    @Transactional(readOnly = true)
    public NoticePreAddResponse preAdd() {
        currentRequestContextService.currentUserId();
        List<NoticeRoleOption> roles = roleRepository.findAll().stream()
                .sorted((a, b) -> String.valueOf(a.getRoleId()).compareTo(String.valueOf(b.getRoleId())))
                .map(r -> new NoticeRoleOption(
                        r.getRoleId(),
                        StringUtils.hasText(r.getRoleName()) ? r.getRoleName() : r.getRoleId()))
                .toList();
        int days = parseAvailableDays();
        LocalDate invalid = businessDateService.businessDate().plusDays(days);
        return new NoticePreAddResponse(roles, invalid.toString());
    }

    /** 保存公告并写入 NoticeReader（按角色）。 */
    @Transactional
    public void save(NoticeSaveRequest request) {
        String normalizedUserId = currentRequestContextService.currentUserId();
        if (request == null) {
            throw new WcsException("NOTICE_INVALID_REQUEST", "请求体不能为空");
        }
        String title = requireText(request.title(), "公告标题不能为空");
        String body = requireText(request.body(), "公告内容不能为空");
        List<String> roles = normalizeIds(request.roles());
        if (roles.isEmpty()) {
            throw new WcsException("NOTICE_INVALID_REQUEST", "请选择通知角色");
        }
        Date invalidDate = parseDay(requireText(request.invalidDate(), "失效日期不能为空"));
        body = replaceNewlines(body);

        Integer noticeId = nextIntId();
        Notice notice = new Notice();
        notice.setNoticeId(noticeId);
        notice.setTitle(title);
        notice.setBody(body);
        notice.setCreateUser(normalizedUserId);
        // 对齐旧逻辑：创建时间取业务日
        notice.setCreateDatetime(Timestamp.valueOf(businessDateService.businessDate().atStartOfDay()));
        notice.setInvalidDate(invalidDate);
        noticeRepository.save(notice);

        for (String roleId : roles) {
            if (!roleRepository.existsById(roleId)) {
                throw new WcsException("NOTICE_INVALID_REQUEST", "角色不存在: " + roleId);
            }
            NoticeReader reader = new NoticeReader();
            reader.setId(nextNoticeReaderId());
            reader.setNotice(noticeId);
            reader.setRole(roleId);
            noticeReaderRepository.save(reader);
        }
    }

    /** 详情：仅创建人或角色可读可访问。 */
    @Transactional(readOnly = true)
    public NoticeDetailDto detail(Integer noticeId) {
        String normalizedUserId = currentRequestContextService.currentUserId();
        if (noticeId == null) {
            throw new WcsException("NOTICE_INVALID_REQUEST", "noticeId 不能为空");
        }
        assertCanView(normalizedUserId, noticeId);
        Notice notice = noticeRepository.findById(noticeId)
                .orElseThrow(() -> new WcsException("NOTICE_NOT_FOUND", "公告不存在"));
        return toDetail(notice, normalizedUserId);
    }

    /** 编辑前加载（仅创建人）。 */
    @Transactional(readOnly = true)
    public NoticeDetailDto preUpdate(Integer noticeId) {
        String normalizedUserId = currentRequestContextService.currentUserId();
        if (noticeId == null) {
            throw new WcsException("NOTICE_INVALID_REQUEST", "noticeId 不能为空");
        }
        Notice notice = noticeRepository.findById(noticeId)
                .orElseThrow(() -> new WcsException("NOTICE_NOT_FOUND", "公告不存在"));
        if (!normalizedUserId.equals(notice.getCreateUser())) {
            throw new WcsException("NOTICE_ACCESS_DENIED", "禁止越权访问[公告]");
        }
        return toDetail(notice, normalizedUserId);
    }

    /** 更新公告内容与失效日（仅创建人）。 */
    @Transactional
    public void update(NoticeUpdateRequest request) {
        String normalizedUserId = currentRequestContextService.currentUserId();
        if (request == null || request.noticeId() == null) {
            throw new WcsException("NOTICE_INVALID_REQUEST", "noticeId 不能为空");
        }
        Notice notice = noticeRepository.findById(request.noticeId())
                .orElseThrow(() -> new WcsException("NOTICE_NOT_FOUND", "公告不存在"));
        if (!normalizedUserId.equals(notice.getCreateUser())) {
            throw new WcsException("NOTICE_ACCESS_DENIED", "禁止越权访问[公告]");
        }
        notice.setTitle(requireText(request.title(), "公告标题不能为空"));
        notice.setBody(replaceNewlines(requireText(request.body(), "公告内容不能为空")));
        notice.setInvalidDate(parseDay(requireText(request.invalidDate(), "失效日期不能为空")));
        notice.setModifyUser(normalizedUserId);
        notice.setModifyDatetime(new Date());
        noticeRepository.save(notice);
    }

    /** 删除公告及 NoticeReader（仅创建人）。 */
    @Transactional
    public void delete(NoticeDeleteRequest request) {
        String normalizedUserId = currentRequestContextService.currentUserId();
        if (request == null || request.noticeId() == null) {
            throw new WcsException("NOTICE_INVALID_REQUEST", "noticeId 不能为空");
        }
        Notice notice = noticeRepository.findById(request.noticeId())
                .orElseThrow(() -> new WcsException("NOTICE_NOT_FOUND", "公告不存在"));
        if (!normalizedUserId.equals(notice.getCreateUser())) {
            throw new WcsException("NOTICE_ACCESS_DENIED", "禁止越权访问[公告]");
        }
        jdbcTemplate.update(
                "delete from SM_NOTICE_READER where NOTICE_ID = :noticeId",
                new MapSqlParameterSource("noticeId", request.noticeId()));
        noticeRepository.delete(notice);
    }

    private void assertCanView(String userId, Integer noticeId) {
        Long count = jdbcTemplate.queryForObject(
                """
                select count(1)
                  from SM_NOTICE sn
                 where sn.NOTICE_ID = :noticeId
                   and (
                        sn.CREATE_USER = :userId
                     or exists (
                            select 1
                              from SM_NOTICE_READER snr
                             where snr.NOTICE_ID = sn.NOTICE_ID
                               and snr.ROLE_ID in (
                                    select distinct srp.ROLE_ID
                                      from SM_USER_POSITION sup
                                     inner join SM_ROLE_POSITION srp on sup.POSITION_ID = srp.POSITION_ID
                                     where sup.USER_ID = :userId
                               )
                     )
                   )
                """,
                new MapSqlParameterSource()
                        .addValue("noticeId", noticeId)
                        .addValue("userId", userId),
                Long.class);
        if (count == null || count == 0) {
            throw new WcsException("NOTICE_ACCESS_DENIED", "禁止越权访问[公告]");
        }
    }

    private NoticeDetailDto toDetail(Notice notice, String userId) {
        return new NoticeDetailDto(
                notice.getNoticeId(),
                notice.getTitle(),
                notice.getBody(),
                notice.getCreateUser(),
                formatDateTime(notice.getCreateDatetime()),
                notice.getModifyUser(),
                formatDateTime(notice.getModifyDatetime()),
                formatDay(notice.getInvalidDate()),
                userId.equals(notice.getCreateUser()));
    }

    private int parseAvailableDays() {
        String value = systemParamLookupService.getParamValueWithDefault(AVAILABLE_DAYS, "7");
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            return 7;
        }
    }

    private Integer nextIntId() {
        Integer id = jdbcTemplate.queryForObject(
                "select HIBERNATE_SEQUENCE.nextval from dual",
                new MapSqlParameterSource(),
                Integer.class);
        if (id == null) {
            throw new WcsException("NOTICE_ID_ERROR", "生成公告主键失败");
        }
        return id;
    }

    private String nextNoticeReaderId() {
        // CommonIDGenerator 使用 NOTICE_READER 序列，字符串主键
        String id = jdbcTemplate.queryForObject(
                "select to_char(NOTICE_READER.nextval) from dual",
                new MapSqlParameterSource(),
                String.class);
        if (!StringUtils.hasText(id)) {
            throw new WcsException("NOTICE_ID_ERROR", "生成公告读者主键失败");
        }
        return id.trim();
    }

    private String replaceNewlines(String body) {
        return body.replace("\r\n", "<br>")
                .replace("\n", "<br>")
                .replace("\r", "<br>");
    }

    private Date parseDay(String text) {
        try {
            synchronized (DAY_FMT) {
                return DAY_FMT.parse(text);
            }
        } catch (ParseException e) {
            throw new WcsException("NOTICE_INVALID_REQUEST", "日期格式错误，应为 yyyy-MM-dd");
        }
    }

    private String formatDay(Date date) {
        if (date == null) {
            return null;
        }
        synchronized (DAY_FMT) {
            return DAY_FMT.format(date);
        }
    }

    private String formatDateTime(Date date) {
        if (date == null) {
            return null;
        }
        synchronized (TIME_FMT) {
            return TIME_FMT.format(date);
        }
    }

    private List<String> normalizeIds(List<String> values) {
        if (CollectionUtils.isEmpty(values)) {
            return List.of();
        }
        return values.stream().map(this::trimToNull).filter(Objects::nonNull).distinct().toList();
    }

    private String requireText(String value, String message) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            throw new WcsException("NOTICE_INVALID_REQUEST", message);
        }
        return normalized;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
