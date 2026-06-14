package com.worldline.wcs.web.system.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.security.UserContext;
import com.worldline.wcs.web.system.maintainhistory.logger.MaintainLogger;
import com.worldline.wcs.web.system.maintainhistory.logger.MaintainLoggerSupport;
import com.worldline.wcs.web.system.dto.LegacyUserDto;
import com.worldline.wcs.web.system.dto.PageInfo;
import com.worldline.wcs.web.system.dto.SearchCommonVO;
import com.worldline.wcs.web.system.dto.UserCreateRequest;
import com.worldline.wcs.web.system.dto.UserFilterDto;
import com.worldline.wcs.web.system.dto.UserPositionDto;
import com.worldline.wcs.web.system.dto.UserRoleDto;
import com.worldline.wcs.web.system.dto.UserUpdateRequest;
import com.worldline.wcs.web.system.entity.Position;
import com.worldline.wcs.web.system.entity.User;
import com.worldline.wcs.web.system.entity.UserPasswordHistory;
import com.worldline.wcs.web.system.repository.PositionRepository;
import com.worldline.wcs.web.system.repository.RoleRepository;
import com.worldline.wcs.web.system.repository.RoleView;
import com.worldline.wcs.web.system.repository.UserPasswordHistoryRepository;
import com.worldline.wcs.web.system.repository.UserPositionRepository;
import com.worldline.wcs.web.system.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户管理服务，负责用户资料维护、密码规则校验、密码历史和用户授权信息查询。
 */
@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PositionRepository positionRepository;
    private final RoleRepository roleRepository;
    private final UserPasswordHistoryRepository userPasswordHistoryRepository;
    private final UserPositionRepository userPositionRepository;
    private final MaintainLoggerSupport maintainLoggerSupport;

    public UserService(
            UserRepository userRepository,
            PositionRepository positionRepository,
            RoleRepository roleRepository,
            UserPasswordHistoryRepository userPasswordHistoryRepository,
            UserPositionRepository userPositionRepository,
            MaintainLoggerSupport maintainLoggerSupport) {
        this.userRepository = userRepository;
        this.positionRepository = positionRepository;
        this.roleRepository = roleRepository;
        this.userPasswordHistoryRepository = userPasswordHistoryRepository;
        this.userPositionRepository = userPositionRepository;
        this.maintainLoggerSupport = maintainLoggerSupport;
    }

    @Transactional(readOnly = true)
    public PageInfo<LegacyUserDto> query(SearchCommonVO<UserFilterDto> req) {
        int pageIndex = Math.max(1, req == null ? 1 : req.getPageIndex());
        int pageSize = Math.max(0, req == null ? 10 : req.getPageSize());
        if (pageSize == 0) {
            pageSize = 1000;
        }

        UserFilterDto filters = req == null ? null : req.getFilters();
        Page<User> page = userRepository.query(
                filters == null ? null : filters.getUserId(),
                filters == null ? null : filters.getEmployeeNum(),
                filters == null ? null : filters.getUserNameCn(),
                filters == null ? null : filters.getPhoneNum(),
                PageRequest.of(pageIndex - 1, pageSize));

        return PageInfo.of(pageIndex, pageSize, page.getTotalElements(), page.getContent().stream().map(this::toDto).toList());
    }

    @Transactional(readOnly = true)
    public LegacyUserDto getDetail(String userId) {
        return userRepository.findById(userId)
                .map(this::toDto)
                .orElseThrow(() -> new WcsException("NOT_FOUND", "User not found: " + userId));
    }

    @Transactional
    public void create(UserCreateRequest req) {
        if (userRepository.existsById(req.getUserId())) {
            throw new WcsException("BAD_REQUEST", "User already exists: " + req.getUserId());
        }
        validatePassword(req.getPassword());

        User user = new User();
        user.setUserId(req.getUserId());
        user.setEmployeeNum(req.getEmployeeNum() == null || req.getEmployeeNum().isBlank() ? req.getUserId() : req.getEmployeeNum());
        applyCreateFields(user, req);
        String encryptedPassword = encryptPwd(user.getUserId(), req.getPassword());
        user.setPassword(encryptedPassword);
        LocalDateTime now = LocalDateTime.now();
        user.setCreateTime(now);
        user.setUpdateTime(now);
        userRepository.save(user);
        savePasswordHistory(user.getUserId(), encryptedPassword, now);
        recordCreateHistory(user.getUserId());
    }

    /**
     * 修改用户资料；请求中带新密码时同步校验强度、历史复用并写入密码历史。
     */
    @Transactional
    public void update(String userId, UserUpdateRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new WcsException("NOT_FOUND", "User not found: " + userId));
        applyUpdateFields(user, req);

        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            validatePassword(req.getPassword());
            String encryptedPassword = encryptPwd(user.getUserId(), req.getPassword());
            assertNotInRecentPasswordHistory(user.getUserId(), encryptedPassword);
            user.setPassword(encryptedPassword);
            savePasswordHistory(user.getUserId(), encryptedPassword, LocalDateTime.now());
        }

        user.setUpdateTime(LocalDateTime.now());
        userRepository.save(user);
    }

    /**
     * 删除用户时同时清理岗位绑定和密码历史，避免后续授权查询命中无效用户。
     */
    @Transactional
    public void delete(String userId) {
        if (!userRepository.existsById(userId)) {
            throw new WcsException("NOT_FOUND", "User not found: " + userId);
        }
        userPositionRepository.deleteByUserId(userId);
        userPasswordHistoryRepository.deleteByUserId(userId);
        userRepository.deleteById(userId);
    }

    @Transactional(readOnly = true)
    public boolean isPasswordAllowed(String userId, String plainPassword) {
        String encryptedPassword = encryptPwd(userId, plainPassword);
        return userPasswordHistoryRepository.findTop10ByUserIdOrderByCreateTimeDesc(userId).stream()
                .noneMatch(history -> encryptedPassword.equals(history.getPassWord()));
    }

    /**
     * 修改当前用户密码，校验原密码、密码强度和最近十次密码历史。
     */
    @Transactional
    public void changePassword(String userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new WcsException("NOT_FOUND", "User not found: " + userId));
        if (!isPasswordMatch(user, oldPassword)) {
            throw new WcsException("VALIDATION_ERROR", "Original password is incorrect");
        }
        validatePassword(newPassword);
        String encryptedPassword = encryptPwd(user.getUserId(), newPassword);
        assertNotInRecentPasswordHistory(user.getUserId(), encryptedPassword);
        user.setPassword(encryptedPassword);
        user.setPwdDteS(LocalDate.now());
        user.setUpdateTime(LocalDateTime.now());
        userRepository.save(user);
        savePasswordHistory(user.getUserId(), encryptedPassword, LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public List<UserPositionDto> getPositionsByUser(String userId) {
        assertUserExists(userId);
        return positionRepository.findPositionsByUser(userId).stream()
                .map(position -> new UserPositionDto(position.getPositionId(), position.getPositionName(), position.getPositionNameEn()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UserRoleDto> getRolesByUser(String userId) {
        assertUserExists(userId);
        return roleRepository.findRolesByUser(userId).stream()
                .map(this::toRoleDto)
                .toList();
    }

    public static String encryptPwd(String userId, String password) {
        if (password == null) {
            return null;
        }
        try {
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            byte[] digest = md5.digest((password + userId).getBytes(StandardCharsets.UTF_8));
            char[] hexDigits = "0123456789abcdef".toCharArray();
            char[] out = new char[digest.length * 2];
            for (int i = 0; i < digest.length; i++) {
                int b = digest[i] & 0xff;
                out[i * 2] = hexDigits[b >>> 4];
                out[i * 2 + 1] = hexDigits[b & 0x0f];
            }
            return new String(out);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("MD5 not available", ex);
        }
    }

    private void assertUserExists(String userId) {
        if (!userRepository.existsById(userId)) {
            throw new WcsException("NOT_FOUND", "User not found: " + userId);
        }
    }

    private void validatePassword(String password) {
        if (password == null || password.isBlank()) {
            throw new WcsException("VALIDATION_ERROR", "Password is required");
        }
        if (password.length() < 8) {
            throw new WcsException("VALIDATION_ERROR", "Password too short");
        }
        boolean hasLetter = password.chars().anyMatch(Character::isLetter);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        if (!hasLetter || !hasDigit) {
            throw new WcsException("VALIDATION_ERROR", "Password must include letters and digits");
        }
    }

    private boolean isPasswordMatch(User user, String plainPassword) {
        if (plainPassword == null || plainPassword.isBlank() || user.getPassword() == null || user.getPassword().isBlank()) {
            return false;
        }
        return user.getPassword().equals(plainPassword)
                || user.getPassword().equalsIgnoreCase(encryptPwd(user.getUserId(), plainPassword));
    }

    private void assertNotInRecentPasswordHistory(String userId, String encryptedPassword) {
        boolean reused = userPasswordHistoryRepository.findTop10ByUserIdOrderByCreateTimeDesc(userId).stream()
                .anyMatch(history -> encryptedPassword.equals(history.getPassWord()));
        if (reused) {
            throw new WcsException("VALIDATION_ERROR", "Password has been used in recent history");
        }
    }

    private void savePasswordHistory(String userId, String encryptedPassword, LocalDateTime createTime) {
        UserPasswordHistory history = new UserPasswordHistory();
        history.setRecordId(UUID.randomUUID().toString().replace("-", ""));
        history.setUserId(userId);
        history.setPassWord(encryptedPassword);
        history.setCreateTime(createTime);
        userPasswordHistoryRepository.save(history);
    }

    private void recordCreateHistory(String userId) {
        try {
            new MaintainLogger(maintainLoggerSupport, UserContext.currentUserIdOrSystem(), MaintainLogger.USER).recordNew(userId);
        } catch (RuntimeException ex) {
            log.warn("Failed to save maintain history for userId={}", userId, ex);
        }
    }

    private void applyCreateFields(User user, UserCreateRequest req) {
        user.setEmployeeIdNum(req.getEmployeeIdNum());
        user.setUserNameCn(req.getUserNameCn());
        user.setUserNameEn(req.getUserNameEn());
        user.setSalaryClass(req.getSalaryClass());
        user.setEmployeeOutName(req.getEmployeeOutName());
        user.setPhoneNum(req.getPhoneNum());
        user.setPhoneExtNum(req.getPhoneExtNum());
        user.setJoinDate(req.getJoinDate());
        user.setDimissionDate(req.getDimissionDate());
        user.setNativePlace(req.getNativePlace());
        user.setKpiResult(req.getKpiResult());
        user.setMlId(req.getMlId());
        user.setLoginS(req.getLoginS());
        user.setLoginE(req.getLoginE());
        user.setPwdDteS(req.getPwdDteS());
        user.setPwdDteE(req.getPwdDteE());
        user.setHaltCode(req.getHaltCode());
        user.setHaltReason(req.getHaltReason());
        user.setMemo(req.getMemo());
        user.setHaltDate("Y".equalsIgnoreCase(req.getHaltCode())
                ? (req.getHaltDate() == null ? LocalDateTime.now() : req.getHaltDate())
                : null);
    }

    private void applyUpdateFields(User user, UserUpdateRequest req) {
        user.setEmployeeNum(req.getEmployeeNum());
        user.setEmployeeIdNum(req.getEmployeeIdNum());
        user.setUserNameCn(req.getUserNameCn());
        user.setUserNameEn(req.getUserNameEn());
        user.setSalaryClass(req.getSalaryClass());
        user.setEmployeeOutName(req.getEmployeeOutName());
        user.setPhoneNum(req.getPhoneNum());
        user.setPhoneExtNum(req.getPhoneExtNum());
        user.setJoinDate(req.getJoinDate());
        user.setDimissionDate(req.getDimissionDate());
        user.setNativePlace(req.getNativePlace());
        user.setKpiResult(req.getKpiResult());
        user.setMlId(req.getMlId());
        user.setLoginS(req.getLoginS());
        user.setLoginE(req.getLoginE());
        user.setPwdDteS(req.getPwdDteS());
        user.setPwdDteE(req.getPwdDteE());
        user.setHaltCode(req.getHaltCode());
        user.setHaltReason(req.getHaltReason());
        user.setMemo(req.getMemo());
        user.setHaltDate("Y".equalsIgnoreCase(req.getHaltCode())
                ? (req.getHaltDate() == null ? LocalDateTime.now() : req.getHaltDate())
                : null);
    }

    private UserRoleDto toRoleDto(RoleView view) {
        return new UserRoleDto(view.getRoleId(), view.getRoleName(), view.getRoleDesc(), view.getRoleNameEn(), view.getRoleDescEn());
    }

    private LegacyUserDto toDto(User user) {
        return new LegacyUserDto(
                user.getUserId(),
                user.getEmployeeNum(),
                user.getEmployeeIdNum(),
                user.getUserNameCn(),
                user.getUserNameEn(),
                user.getSalaryClass(),
                user.getEmployeeOutName(),
                user.getPhoneNum(),
                user.getPhoneExtNum(),
                user.getJoinDate(),
                user.getDimissionDate(),
                user.getNativePlace(),
                user.getKpiResult(),
                user.getMlId(),
                user.getLoginS(),
                user.getLoginE(),
                user.getPwdDteS(),
                user.getPwdDteE(),
                user.getHaltCode(),
                user.getHaltReason(),
                user.getHaltDate(),
                user.getLstLoginTime(),
                user.getCreateTime(),
                user.getUpdateTime(),
                user.getMemo());
    }
}
