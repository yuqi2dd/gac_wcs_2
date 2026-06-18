package com.worldline.wcs.web.system.base.service;

import com.worldline.wcs.base.security.UserPrincipal;
import com.worldline.wcs.web.security.JwtService;
import com.worldline.wcs.web.system.base.dto.QuietLoginRequest;
import com.worldline.wcs.web.system.base.dto.QuietLoginResultDto;
import com.worldline.wcs.web.system.base.dto.VerificationCodeFlagDto;
import com.worldline.wcs.base.jpa.system.entity.LogonHis;
import com.worldline.wcs.base.jpa.system.entity.User;
import com.worldline.wcs.base.jpa.system.repository.LogonHisRepository;
import com.worldline.wcs.base.jpa.system.repository.RoleRepository;
import com.worldline.wcs.base.jpa.system.repository.UserPasswordHistoryRepository;
import com.worldline.wcs.base.jpa.system.repository.UserPositionRepository;
import com.worldline.wcs.base.jpa.system.repository.UserRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 登录服务，负责静默登录校验、JWT 签发、登录历史记录和会话退出标记。
 */
@Service
public class LoginService {

    private static final Logger log = LoggerFactory.getLogger(LoginService.class);
    private static final String DEFAULT_ACTION_TYPE = "doLogin";
    private static final int PASSWORD_CHANGE_NOTICE_DAYS = 7;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserPasswordHistoryRepository userPasswordHistoryRepository;
    private final LogonHisRepository logonHisRepository;
    private final UserPositionRepository userPositionRepository;
    private final LoginCredentialCryptoService cryptoService;
    private final JwtService jwtService;

    public LoginService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserPasswordHistoryRepository userPasswordHistoryRepository,
            LogonHisRepository logonHisRepository,
            UserPositionRepository userPositionRepository,
            LoginCredentialCryptoService cryptoService,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userPasswordHistoryRepository = userPasswordHistoryRepository;
        this.logonHisRepository = logonHisRepository;
        this.userPositionRepository = userPositionRepository;
        this.cryptoService = cryptoService;
        this.jwtService = jwtService;
    }

    /**
     * 执行静默登录；成功时强制结束同一用户未退出的会话并签发新的访问令牌。
     */
    @Transactional
    public QuietLoginResultDto quietLogon(QuietLoginRequest request, String requestHost, String clientIp) {
        String actionType = resolveActionType(request);
        if (!DEFAULT_ACTION_TYPE.equalsIgnoreCase(actionType) && !"refreshLogin".equalsIgnoreCase(actionType)) {
            return QuietLoginResultDto.failure(actionType, "UnsupportedActionType");
        }

        String userName;
        String password;
        try {
            userName = cryptoService.decryptIfEncrypted(request == null ? null : request.resolvedUserName());
            password = cryptoService.decryptIfEncrypted(request == null ? null : request.password());
        } catch (IllegalArgumentException ex) {
            return QuietLoginResultDto.failure(actionType, "tokenValidError");
        }

        if (!StringUtils.hasText(userName) || !StringUtils.hasText(password)) {
            saveFailedLogon(userName, clientIp, requestHost, "41");
            return QuietLoginResultDto.failure(actionType, "UserOrPWDEmtry");
        }

        String normalizedUserId = userName.trim();
        User user = userRepository.findFirstByUserId(normalizedUserId).orElse(null);
        if (user == null) {
            saveFailedLogon(normalizedUserId, clientIp, requestHost, "43");
            return QuietLoginResultDto.failure(actionType, "accountAndPwError");
        }

        String availability = evaluateUserAvailability(user);
        if (!"useravailable".equals(availability)) {
            saveFailedLogon(normalizedUserId, clientIp, requestHost, "44");
            return QuietLoginResultDto.failure(actionType, availability);
        }
        if (isPasswordExpired(user)) {
            saveFailedLogon(normalizedUserId, clientIp, requestHost, "47");
            return QuietLoginResultDto.failure(actionType, "pwdExpired");
        }
        if (!isPasswordMatch(user, password)) {
            saveFailedLogon(normalizedUserId, clientIp, requestHost, "48");
            return QuietLoginResultDto.failure(actionType, "pwdIncorrect");
        }

        String positionId = userPositionRepository.findFirstByUserIdOrderByPositionId(normalizedUserId)
                .map(userPosition -> userPosition.getPositionId())
                .orElse(null);
        if (!StringUtils.hasText(positionId)) {
            return QuietLoginResultDto.failure(actionType, "UserNoPosition");
        }

        forceLogoutExistingSession(normalizedUserId);
        List<String> roles = roleRepository.findRolesByUser(normalizedUserId).stream()
                .map(role -> role.getRoleId() == null ? "" : role.getRoleId())
                .filter(StringUtils::hasText)
                .toList();
        String accessToken = jwtService.issue(new UserPrincipal(
                normalizedUserId,
                StringUtils.hasText(user.getUserNameCn()) ? user.getUserNameCn() : normalizedUserId,
                roles));

        user.setLstLoginTime(LocalDateTime.now());
        userRepository.save(user);
        saveSuccessLogon(normalizedUserId, clientIp, requestHost);

        String result = shouldNoticePasswordChange(user, normalizedUserId) ? "noticePsd" : "success";
        String message = "noticePsd".equals(result) ? "noticePsd" : "OK";
        return new QuietLoginResultDto(result, actionType, message, normalizedUserId, positionId, accessToken, null, null, null, null);
    }

    @Transactional
    public void logout(String currentUserId) {
        if (!StringUtils.hasText(currentUserId)) {
            return;
        }
        logonHisRepository.findTopByUserIdAndLogoutTimeIsNullAndLogoutTypeIsNullOrderByLoginTimeDesc(currentUserId)
                .ifPresent(logonHis -> {
                    logonHis.setLogoutType("10");
                    logonHis.setLogoutTime(LocalDateTime.now());
                    logonHisRepository.save(logonHis);
                });
    }

    public VerificationCodeFlagDto getVerificationCodeFlag() {
        return new VerificationCodeFlagDto(false, 180);
    }

    private String resolveActionType(QuietLoginRequest request) {
        if (request == null || !StringUtils.hasText(request.actionType())) {
            return DEFAULT_ACTION_TYPE;
        }
        return request.actionType().trim();
    }

    private boolean isPasswordMatch(User user, String plainPassword) {
        if (!StringUtils.hasText(user.getPassword())) {
            return false;
        }
        if (user.getPassword().equals(plainPassword)) {
            return true;
        }
        return user.getPassword().equalsIgnoreCase(UserService.encryptPwd(user.getUserId(), plainPassword));
    }

    private String evaluateUserAvailability(User user) {
        if ("Y".equalsIgnoreCase(user.getHaltCode())) {
            if ("30".equals(user.getHaltReason())) {
                return "pwdlock";
            }
            return "halt";
        }
        if (!isWorkTime(user.getLoginS(), user.getLoginE())) {
            return "outoftime";
        }
        return "useravailable";
    }

    private boolean isWorkTime(Integer loginS, Integer loginE) {
        if (loginS == null || loginE == null) {
            return true;
        }
        int now = LocalTime.now().getHour();
        if (loginS <= loginE) {
            return now >= loginS && now <= loginE;
        }
        // 登录时间段跨零点时，起止小时需要拆成两段判断。
        return now >= loginS || now <= loginE;
    }

    private boolean isPasswordExpired(User user) {
        return user.getPwdDteE() != null && user.getPwdDteE().isBefore(LocalDate.now());
    }

    private boolean shouldNoticePasswordChange(User user, String userId) {
        if (user.getPwdDteE() != null) {
            long daysLeft = user.getPwdDteE().toEpochDay() - LocalDate.now().toEpochDay();
            if (daysLeft >= 0 && daysLeft <= PASSWORD_CHANGE_NOTICE_DAYS) {
                return true;
            }
        }
        return userPasswordHistoryRepository.countByUserId(userId) <= 1;
    }

    private void forceLogoutExistingSession(String userId) {
        List<LogonHis> activeSessions = logonHisRepository.findByUserIdAndLogoutTimeIsNullAndLogoutTypeIsNull(userId);
        if (activeSessions.isEmpty()) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        // 同一用户只保留最新登录态，被顶下线的历史记录使用独立退出类型标记。
        for (LogonHis session : activeSessions) {
            session.setLogoutType("30");
            session.setLogoutTime(now);
        }
        logonHisRepository.saveAll(activeSessions);
    }

    private void saveSuccessLogon(String userId, String clientIp, String requestHost) {
        try {
            LogonHis entity = new LogonHis();
            entity.setUserId(userId);
            entity.setLoginTime(LocalDateTime.now());
            entity.setClientIp(clientIp);
            entity.setSsoIp(requestHost);
            entity.setSessionId(UUID.randomUUID().toString());
            logonHisRepository.save(entity);
        } catch (RuntimeException ex) {
            log.warn("Failed to save login history for userId={}", userId, ex);
        }
    }

    private void saveFailedLogon(String userId, String clientIp, String requestHost, String logoutType) {
        try {
            LogonHis entity = new LogonHis();
            entity.setUserId(StringUtils.hasText(userId) ? userId.trim() : "UNKNOWN");
            entity.setLoginTime(LocalDateTime.now());
            entity.setClientIp(clientIp);
            entity.setSsoIp(requestHost);
            entity.setSessionId("FAIL-" + UUID.randomUUID());
            entity.setLogoutType(logoutType);
            entity.setLogoutTime(LocalDateTime.now());
            logonHisRepository.save(entity);
        } catch (RuntimeException ex) {
            log.warn("Failed to save failed login history for userId={}", userId, ex);
        }
    }
}
