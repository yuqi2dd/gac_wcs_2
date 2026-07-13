package com.worldline.wcs.web.desensitization.auth.service;

import com.worldline.wcs.base.jpa.system.User;
import com.worldline.wcs.base.jpa.system.UserRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.service.system.SystemParamLookupService;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.ApplyRequest;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.ApplyResponse;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.ApprovalStatusResponse;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.BatchApplyRequest;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.BatchApplyResponse;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.EnabledResponse;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.StartViewingRequest;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.StartViewingResponse;
import com.worldline.wcs.web.desensitization.auth.dto.DesensitizationAuthDtos.WhiteListResponse;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 脱敏授权服务，负责脱敏开关、白名单、审批申请和查看有效期的统一控制。
 */
@Service
public class DesensitizationAuthService {

    private static final String STATUS_NONE = "NONE";
    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_APPROVED = "APPROVED";
    private static final String STATUS_REJECTED = "REJECTED";
    private static final String STATUS_APPROVED_NOT_STARTED = "APPROVED_NOT_STARTED";
    private static final String STATUS_APPROVED_EXPIRED = "APPROVED_EXPIRED";
    private static final String STATUS_APPROVED_VIEWING = "APPROVED_VIEWING";
    private static final String STATUS_APPLY_FAILED = "APPLY_FAILED";

    private static final String PARAM_DESENSITIZATION_ENABLED = "DESEN_ENABLED";
    private static final String PARAM_APPROVAL_ENABLED = "DESEN_APPROVAL_ENAB";
    private static final String PARAM_WHITELIST = "DESEN_WHITELIST";
    private static final String PARAM_VIEW_DURATION = "DESEN_VIEW_DURATION";

    private static final int DEFAULT_VIEW_DURATION_MINUTES = 5;

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final SystemParamLookupService systemParamLookupService;
    private final UserRepository userRepository;
    private final CurrentRequestContextService currentRequestContextService;

    public DesensitizationAuthService(
            NamedParameterJdbcTemplate jdbcTemplate,
            SystemParamLookupService systemParamLookupService,
            UserRepository userRepository,
            CurrentRequestContextService currentRequestContextService) {
        this.jdbcTemplate = jdbcTemplate;
        this.systemParamLookupService = systemParamLookupService;
        this.userRepository = userRepository;
        this.currentRequestContextService = currentRequestContextService;
    }

    /**
     * 校验指定用户是否在脱敏白名单内，userId 为空时按当前登录用户校验。
     */
    @Transactional(readOnly = true)
    public WhiteListResponse checkWhiteList(String userId) {
        boolean whiteList = isUserInWhiteList(resolveUserId(userId));
        return new WhiteListResponse(whiteList, whiteList ? "Y" : "N");
    }

    /**
     * 读取脱敏功能总开关，未配置时按开启处理。
     */
    @Transactional(readOnly = true)
    public EnabledResponse checkEnabled() {
        boolean open = isOpen();
        return new EnabledResponse(open, open ? "Y" : "N");
    }

    /**
     * 查询当前用户和合同当天最新审批状态，返回结构化状态和页面状态字符串。
     */
    @Transactional(readOnly = true)
    public ApprovalStatusResponse checkApprovalStatus(String userId, String contractNo) {
        String normalizedUserId = resolveUserId(userId);
        String normalizedContractNo = requireText(contractNo, "contractNo 不能为空");
        return getApprovalStatus(normalizedUserId, normalizedContractNo);
    }

    /**
     * 提交单合同脱敏查看申请，重复待审批或已审批申请会以业务失败结果返回。
     */
    @Transactional
    public ApplyResponse submitApply(ApplyRequest request) {
        String userId = resolveUserId(request == null ? null : request.userId());
        String contractNo = requireText(request == null ? null : request.contractNo(), "contractNo 不能为空");
        String result = processSingleApplication(userId, contractNo);
        boolean success = "SUCCESS".equals(result);
        return new ApplyResponse(success, success ? "SUCCESS" : STATUS_APPLY_FAILED, success ? null : result);
    }

    /**
     * 开始一次脱敏查看，成功后写入有效期起止时间；重复开始查看保持幂等成功。
     */
    @Transactional
    public StartViewingResponse startViewing(StartViewingRequest request) {
        String userId = resolveUserId(request == null ? null : request.userId());
        String contractNo = requireText(request == null ? null : request.contractNo(), "contractNo 不能为空");
        boolean success = startViewing(userId, contractNo);
        return new StartViewingResponse(success, success ? "SUCCESS" : "FAILED");
    }

    /**
     * 批量提交脱敏查看申请，逐条记录成功和失败，单条失败不影响其他合同。
     */
    @Transactional
    public BatchApplyResponse batchApply(BatchApplyRequest request) {
        String userId = currentRequestContextService.currentUserId();
        List<String> contractNos = request == null || request.contractNos() == null
                ? List.of()
                : request.contractNos().stream()
                        .map(this::blankToNull)
                        .filter(Objects::nonNull)
                        .distinct()
                        .toList();
        if (contractNos.isEmpty()) {
            throw new WcsException("DESENSITIZATION_AUTH_EMPTY_CONTRACTS", "合同号列表不能为空");
        }

        int successCount = 0;
        int failCount = 0;
        List<String> failMessages = new ArrayList<>();
        for (String contractNo : contractNos) {
            String result = processSingleApplication(userId, contractNo);
            if ("SUCCESS".equals(result)) {
                successCount++;
            } else {
                failCount++;
                failMessages.add(contractNo + ": " + result);
            }
        }
        return new BatchApplyResponse(successCount, failCount, failMessages);
    }

    private String processSingleApplication(String userId, String contractNo) {
        try {
            ApprovalStatusResponse currentStatus = getApprovalStatus(userId, contractNo);
            if (STATUS_PENDING.equals(currentStatus.status())) {
                return "已存在待审批申请";
            }
            // 已审批的各个派生状态都代表当天已有可用授权，避免重复插入审批单。
            if (currentStatus.status() != null && currentStatus.status().startsWith(STATUS_APPROVED)) {
                return "已存在已通过申请";
            }
            if (STATUS_APPLY_FAILED.equals(currentStatus.status())) {
                return "申请失败";
            }

            return createApprovalRequest(userId, contractNo) ? "SUCCESS" : "申请失败";
        } catch (Exception ex) {
            return "申请异常";
        }
    }

    private ApprovalStatusResponse getApprovalStatus(String userId, String contractNo) {
        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                    select *
                      from (
                            select APPROVAL_STATUS as approvalStatus,
                                   VALID_START_TIME as validStartTime,
                                   VALID_END_TIME as validEndTime,
                                   ID as id
                              from SM_DESENSITIZATION_APPROVAL
                             where USER_ID = :userId
                               and CONTRACT_NO = :contractNo
                               and APPLY_TIME >= trunc(sysdate)
                               and APPLY_TIME < trunc(sysdate) + 1
                             order by APPLY_TIME desc
                           )
                     where rownum = 1
                    """, new MapSqlParameterSource()
                    .addValue("userId", userId)
                    .addValue("contractNo", contractNo));
            if (rows.isEmpty()) {
                return new ApprovalStatusResponse(STATUS_NONE, STATUS_NONE, null);
            }

            Map<String, Object> row = rows.get(0);
            String status = asString(row, "approvalStatus", "APPROVALSTATUS", "APPROVAL_STATUS");
            if (!STATUS_APPROVED.equals(status)) {
                return new ApprovalStatusResponse(status == null ? STATUS_NONE : status, status == null ? STATUS_NONE : status, null);
            }

            LocalDateTime validStartTime = asLocalDateTime(rowValue(row, "validStartTime", "VALIDSTARTTIME", "VALID_START_TIME"));
            LocalDateTime validEndTime = asLocalDateTime(rowValue(row, "validEndTime", "VALIDENDTIME", "VALID_END_TIME"));
            LocalDateTime now = LocalDateTime.now();
            if (validStartTime == null) {
                return new ApprovalStatusResponse(STATUS_APPROVED_NOT_STARTED, STATUS_APPROVED_NOT_STARTED, null);
            }
            if (validEndTime != null && now.isAfter(validEndTime)) {
                return new ApprovalStatusResponse(STATUS_APPROVED_EXPIRED, STATUS_APPROVED_EXPIRED, null);
            }
            if (validEndTime != null) {
                long remainingSeconds = Math.max(0, Duration.between(now, validEndTime).getSeconds());
                return new ApprovalStatusResponse(
                        STATUS_APPROVED_VIEWING,
                        STATUS_APPROVED_VIEWING + ":" + remainingSeconds,
                        remainingSeconds);
            }
            return new ApprovalStatusResponse(STATUS_APPROVED, STATUS_APPROVED, null);
        } catch (Exception ex) {
            // 状态读取失败时返回明确失败状态，让调用方按申请失败处理。
            return new ApprovalStatusResponse(STATUS_APPLY_FAILED, STATUS_APPLY_FAILED, null);
        }
    }

    private boolean createApprovalRequest(String userId, String contractNo) {
        LocalDateTime now = LocalDateTime.now();
        User user = userRepository.findFirstByUserId(userId).orElse(null);
        String userName = user == null ? userId : firstNonBlank(user.getUserNameCn(), user.getUserNameEn(), user.getUserId());
        String customerName = findCustomerName(contractNo);
        boolean autoApprove = isUserInWhiteList(userId) || !isApprovalEnabled();
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", UUID.randomUUID().toString().replace("-", ""))
                .addValue("userId", userId)
                .addValue("userName", userName)
                .addValue("contractNo", contractNo)
                .addValue("customerName", customerName)
                .addValue("approvalStatus", autoApprove ? STATUS_APPROVED : STATUS_PENDING)
                .addValue("now", Timestamp.valueOf(now));
        if (!autoApprove) {
            int inserted = jdbcTemplate.update("""
                    insert into SM_DESENSITIZATION_APPROVAL
                    (ID, USER_ID, USER_NAME, CONTRACT_NO, CUSTOMER_NAME, APPROVAL_STATUS,
                     APPLY_TIME, CREATE_TIME, UPDATE_TIME)
                    values
                    (:id, :userId, :userName, :contractNo, :customerName, :approvalStatus,
                     :now, :now, :now)
                    """, params);
            return inserted > 0;
        }

        // 白名单或关闭审批时直接写入审批通过信息，后续查看时仍需调用 start-viewing 开启有效期。
        params.addValue("approverId", "GAC1040005")
                .addValue("approverName", "敏感信息审批专员")
                .addValue("approvalReason", "敏感信息审批专员审批");
        int inserted = jdbcTemplate.update("""
                insert into SM_DESENSITIZATION_APPROVAL
                (ID, USER_ID, USER_NAME, CONTRACT_NO, CUSTOMER_NAME, APPROVAL_STATUS,
                 APPROVER_ID, APPROVER_NAME, APPROVAL_TIME, APPROVAL_REASON,
                 APPLY_TIME, CREATE_TIME, UPDATE_TIME)
                values
                (:id, :userId, :userName, :contractNo, :customerName, :approvalStatus,
                 :approverId, :approverName, :now, :approvalReason,
                 :now, :now, :now)
                """, params);
        return inserted > 0;
    }

    private boolean startViewing(String userId, String contractNo) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                select *
                  from (
                        select ID as id,
                               VALID_START_TIME as validStartTime,
                               VALID_END_TIME as validEndTime
                          from SM_DESENSITIZATION_APPROVAL
                         where USER_ID = :userId
                           and CONTRACT_NO = :contractNo
                           and APPLY_TIME >= trunc(sysdate)
                           and APPLY_TIME < trunc(sysdate) + 1
                           and APPROVAL_STATUS = 'APPROVED'
                         order by APPLY_TIME desc
                       )
                 where rownum = 1
                """, new MapSqlParameterSource()
                .addValue("userId", userId)
                .addValue("contractNo", contractNo));
        if (rows.isEmpty()) {
            return false;
        }

        Map<String, Object> row = rows.get(0);
        String approvalId = asString(row, "id", "ID");
        LocalDateTime validStartTime = asLocalDateTime(rowValue(row, "validStartTime", "VALIDSTARTTIME", "VALID_START_TIME"));
        LocalDateTime validEndTime = asLocalDateTime(rowValue(row, "validEndTime", "VALIDENDTIME", "VALID_END_TIME"));
        LocalDateTime now = LocalDateTime.now();

        // 已在有效查看窗口内时保持幂等成功，避免重复点击开始查看不断改写有效期。
        if (validStartTime != null && (validEndTime == null || !now.isAfter(validEndTime))) {
            return true;
        }

        LocalDateTime endTime = now.plusMinutes(resolveViewDurationMinutes());
        // 已过期的审批记录允许重新开启一轮查看窗口，因此这里同时覆盖“从未开始”和“已过期”两种状态。
        int updated = jdbcTemplate.update("""
                update SM_DESENSITIZATION_APPROVAL
                   set VALID_START_TIME = :validStartTime,
                       VALID_END_TIME = :validEndTime,
                       UPDATE_TIME = :updateTime
                 where ID = :id
                   and (
                        VALID_START_TIME is null
                        or VALID_END_TIME is null
                        or VALID_END_TIME < :currentTime
                   )
                """, new MapSqlParameterSource()
                .addValue("id", approvalId)
                .addValue("validStartTime", Timestamp.valueOf(now))
                .addValue("validEndTime", Timestamp.valueOf(endTime))
                .addValue("currentTime", Timestamp.valueOf(now))
                .addValue("updateTime", Timestamp.valueOf(now)));
        return updated > 0;
    }

    private boolean isUserInWhiteList(String userId) {
        String whiteList = systemParamLookupService.getParamValue(PARAM_WHITELIST);
        if (!StringUtils.hasText(whiteList)) {
            return false;
        }
        for (String item : whiteList.split(",")) {
            if (userId.equals(blankToNull(item))) {
                return true;
            }
        }
        return false;
    }

    private boolean isOpen() {
        String value = systemParamLookupService.getParamValueDbWithDefault(PARAM_DESENSITIZATION_ENABLED, "Y");
        return "Y".equalsIgnoreCase(blankToNull(value));
    }

    private boolean isApprovalEnabled() {
        String value = systemParamLookupService.getParamValue(PARAM_APPROVAL_ENABLED);
        return !"N".equalsIgnoreCase(blankToNull(value));
    }

    private int resolveViewDurationMinutes() {
        String value = systemParamLookupService.getParamValue(PARAM_VIEW_DURATION);
        if (!StringUtils.hasText(value)) {
            return DEFAULT_VIEW_DURATION_MINUTES;
        }
        try {
            int minutes = Integer.parseInt(value.trim());
            return minutes > 0 ? minutes : DEFAULT_VIEW_DURATION_MINUTES;
        } catch (NumberFormatException ex) {
            return DEFAULT_VIEW_DURATION_MINUTES;
        }
    }

    private String findCustomerName(String contractNo) {
        try {
            return jdbcTemplate.queryForObject("""
                    select BUSINESS_PARTNER_NME
                      from CM_CASE_SUM
                     where CONTRACT_NO = :contractNo
                       and rownum = 1
                    """, new MapSqlParameterSource().addValue("contractNo", contractNo), String.class);
        } catch (EmptyResultDataAccessException ex) {
            return null;
        }
    }

    private String resolveUserId(String userId) {
        String normalized = blankToNull(userId);
        return normalized == null ? currentRequestContextService.currentUserId() : normalized;
    }

    private String requireText(String value, String message) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            throw new WcsException("DESENSITIZATION_AUTH_INVALID_REQUEST", message);
        }
        return normalized;
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            String normalized = blankToNull(value);
            if (normalized != null) {
                return normalized;
            }
        }
        return null;
    }

    private Object rowValue(Map<String, Object> row, String... keys) {
        for (String key : keys) {
            if (row.containsKey(key)) {
                return row.get(key);
            }
            String upper = key.toUpperCase(Locale.ROOT);
            if (row.containsKey(upper)) {
                return row.get(upper);
            }
        }
        return null;
    }

    private String asString(Map<String, Object> row, String... keys) {
        Object value = rowValue(row, keys);
        return value == null ? null : String.valueOf(value);
    }

    private LocalDateTime asLocalDateTime(Object value) {
        if (value instanceof Timestamp timestamp) {
            return timestamp.toLocalDateTime();
        }
        if (value instanceof java.sql.Date date) {
            return date.toLocalDate().atStartOfDay();
        }
        if (value instanceof java.util.Date date) {
            return new Timestamp(date.getTime()).toLocalDateTime();
        }
        if (value instanceof LocalDateTime dateTime) {
            return dateTime;
        }
        return null;
    }
}
