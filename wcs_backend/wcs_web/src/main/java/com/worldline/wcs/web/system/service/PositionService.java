package com.worldline.wcs.web.system.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.security.UserContext;
import com.worldline.wcs.web.system.maintainhistory.logger.MaintainLogger;
import com.worldline.wcs.web.system.maintainhistory.logger.MaintainLoggerSupport;
import com.worldline.wcs.web.system.dto.PositionAssignedRoleDto;
import com.worldline.wcs.web.system.dto.PositionAssignedUserDto;
import com.worldline.wcs.web.system.dto.PositionCreateRequest;
import com.worldline.wcs.web.system.dto.PositionDetailDto;
import com.worldline.wcs.web.system.dto.PositionRolesUpdateRequest;
import com.worldline.wcs.web.system.dto.PositionTreeNodeDto;
import com.worldline.wcs.web.system.dto.PositionUpdateRequest;
import com.worldline.wcs.web.system.dto.PositionUserAssignmentDto;
import com.worldline.wcs.web.system.dto.PositionUserPowerUpdateRequest;
import com.worldline.wcs.web.system.dto.PositionUsersAddRequest;
import com.worldline.wcs.web.system.dto.PositionUsersUpdateRequest;
import com.worldline.wcs.web.system.entity.Position;
import com.worldline.wcs.web.system.entity.Role;
import com.worldline.wcs.web.system.entity.RolePosition;
import com.worldline.wcs.web.system.entity.User;
import com.worldline.wcs.web.system.entity.UserPosition;
import com.worldline.wcs.web.system.entity.UserPositionId;
import com.worldline.wcs.web.system.repository.PositionRepository;
import com.worldline.wcs.web.system.repository.RolePositionRepository;
import com.worldline.wcs.web.system.repository.RoleRepository;
import com.worldline.wcs.web.system.repository.UserPositionRepository;
import com.worldline.wcs.web.system.repository.UserRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 岗位管理服务，负责岗位树维护以及岗位与用户、角色绑定关系的读写。
 */
@Service
public class PositionService {

    private static final Logger log = LoggerFactory.getLogger(PositionService.class);

    private final PositionRepository positionRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserPositionRepository userPositionRepository;
    private final RolePositionRepository rolePositionRepository;
    private final MaintainLoggerSupport maintainLoggerSupport;

    public PositionService(
            PositionRepository positionRepository,
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserPositionRepository userPositionRepository,
            RolePositionRepository rolePositionRepository,
            MaintainLoggerSupport maintainLoggerSupport) {
        this.positionRepository = positionRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userPositionRepository = userPositionRepository;
        this.rolePositionRepository = rolePositionRepository;
        this.maintainLoggerSupport = maintainLoggerSupport;
    }

    @Transactional(readOnly = true)
    public List<PositionTreeNodeDto> getTree() {
        return positionRepository.findAll().stream()
                .sorted(Comparator.comparing(position -> normalize(position.getPositionId()), String.CASE_INSENSITIVE_ORDER))
                .map(this::toTreeNode)
                .toList();
    }

    @Transactional(readOnly = true)
    public PositionDetailDto getDetail(String positionId) {
        return toDetail(findPosition(positionId));
    }

    @Transactional
    public void create(PositionCreateRequest req) {
        String positionId = requireText(req.getPositionId(), "positionId is required");
        String parentPositionId = requireText(req.getParentPositionId(), "parentPositionId is required");
        if (positionId.equals(parentPositionId)) {
            throw new WcsException("POSITION_PARENT_SELF", "Position cannot use itself as parent");
        }
        if (positionRepository.existsById(positionId)) {
            throw new WcsException("POSITION_EXISTS", "Position already exists: " + positionId);
        }

        Position parent = findPosition(parentPositionId);
        Position position = new Position();
        position.setPositionId(positionId);
        position.setParentPositionId(parent.getPositionId());
        position.setOrgId(parent.getOrgId());
        applyMutableFields(position, req.getPositionName(), req.getPositionNameEn(), req.getPositionDesc(), req.getIsOutsource());
        positionRepository.save(position);
        recordCreateHistory(position.getPositionId());
    }

    @Transactional
    public void update(String positionId, PositionUpdateRequest req) {
        Position position = findPosition(positionId);
        String parentPositionId = requireText(req.getParentPositionId(), "parentPositionId is required");
        if (normalize(position.getPositionId()).equals(parentPositionId)) {
            throw new WcsException("POSITION_PARENT_SELF", "Position cannot use itself as parent");
        }

        Position parent = findPosition(parentPositionId);
        position.setParentPositionId(parent.getPositionId());
        if (!StringUtils.hasText(position.getOrgId())) {
            position.setOrgId(parent.getOrgId());
        }
        applyMutableFields(position, req.getPositionName(), req.getPositionNameEn(), req.getPositionDesc(), req.getIsOutsource());
        positionRepository.save(position);
    }

    /**
     * 删除岗位前校验子岗位、用户和角色绑定，避免留下孤立授权关系。
     */
    @Transactional
    public void delete(String positionId) {
        Position position = findPosition(positionId);
        long childCount = positionRepository.countByParentPositionId(position.getPositionId());
        if (childCount > 0) {
            throw new WcsException("POSITION_HAS_CHILDREN", "Position has child positions, cannot delete: " + position.getPositionId());
        }
        long userCount = userPositionRepository.countByPositionId(position.getPositionId());
        if (userCount > 0) {
            throw new WcsException("POSITION_HAS_USERS", "Position has assigned users, cannot delete: " + position.getPositionId());
        }
        long roleCount = rolePositionRepository.countByPositionId(position.getPositionId());
        if (roleCount > 0) {
            throw new WcsException("POSITION_HAS_ROLES", "Position has assigned roles, cannot delete: " + position.getPositionId());
        }
        positionRepository.delete(position);
    }

    @Transactional(readOnly = true)
    public List<PositionAssignedUserDto> getAssignedUsers(String positionId) {
        Position position = findPosition(positionId);
        List<UserPosition> assignments = userPositionRepository.findByPositionIdOrderByUserId(position.getPositionId());
        Map<String, User> users = userRepository.findAllById(assignments.stream().map(UserPosition::getUserId).toList()).stream()
                .collect(Collectors.toMap(User::getUserId, Function.identity(), (left, right) -> left));
        return assignments.stream()
                .map(assignment -> toAssignedUserDto(assignment, users.get(assignment.getUserId())))
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    /**
     * 覆盖保存岗位用户关系；空集合表示清空当前岗位下的用户绑定。
     */
    @Transactional
    public void updateAssignedUsers(String positionId, PositionUsersUpdateRequest req) {
        Position position = findPosition(positionId);
        List<PositionUserAssignment> assignments = normalizeAssignments(req == null ? null : req.getUsers(), req == null ? null : req.getUserIds(), 1);
        assertUsersExist(assignments);

        userPositionRepository.deleteByPositionId(position.getPositionId());
        userPositionRepository.saveAll(toUserPositions(position.getPositionId(), assignments));
    }

    @Transactional
    public void addAssignedUsers(String positionId, PositionUsersAddRequest req) {
        Position position = findPosition(positionId);
        List<PositionUserAssignment> assignments = normalizeAssignments(req == null ? null : req.getUsers(), req == null ? null : req.getUserIds(), 1);
        assertUsersExist(assignments);
        if (assignments.isEmpty()) {
            return;
        }

        assignments.forEach(assignment -> userPositionRepository.deleteByPositionIdAndUserId(position.getPositionId(), assignment.userId()));
        userPositionRepository.saveAll(toUserPositions(position.getPositionId(), assignments));
    }

    @Transactional
    public void removeAssignedUser(String positionId, String userId) {
        Position position = findPosition(positionId);
        String normalizedUserId = requireText(userId, "userId is required");
        userPositionRepository.deleteByPositionIdAndUserId(position.getPositionId(), normalizedUserId);
    }

    @Transactional
    public void updateAssignedUserPower(String positionId, String userId, PositionUserPowerUpdateRequest req) {
        Position position = findPosition(positionId);
        String normalizedUserId = requireText(userId, "userId is required");
        int power = requireNonNegative(req == null ? null : req.getPower(), "power must be a non-negative integer");
        UserPosition userPosition = userPositionRepository.findById(new UserPositionId(normalizedUserId, position.getPositionId()))
                .orElseThrow(() -> new WcsException("POSITION_USER_NOT_FOUND", "Position user assignment not found: " + position.getPositionId() + "/" + normalizedUserId));
        userPosition.setPower(power);
        userPositionRepository.save(userPosition);
    }

    @Transactional(readOnly = true)
    public List<PositionAssignedRoleDto> getAssignedRoles(String positionId) {
        Position position = findPosition(positionId);
        List<RolePosition> assignments = rolePositionRepository.findByPositionIdOrderByRoleId(position.getPositionId());
        Map<String, Role> roles = roleRepository.findAllById(assignments.stream().map(RolePosition::getRoleId).toList()).stream()
                .collect(Collectors.toMap(Role::getRoleId, Function.identity(), (left, right) -> left));
        return assignments.stream()
                .map(assignment -> roles.get(assignment.getRoleId()))
                .filter(java.util.Objects::nonNull)
                .map(role -> new PositionAssignedRoleDto(
                        blankToNull(role.getRoleId()),
                        blankToNull(role.getRoleName()),
                        blankToNull(role.getRoleNameEn())))
                .toList();
    }

    /**
     * 覆盖保存岗位角色关系；空集合表示清空当前岗位下的角色绑定。
     */
    @Transactional
    public void updateAssignedRoles(String positionId, PositionRolesUpdateRequest req) {
        Position position = findPosition(positionId);
        List<String> roleIds = normalizeRoleIds(req == null ? null : req.getRoleIds());
        assertRolesExist(roleIds);

        rolePositionRepository.deleteByPositionId(position.getPositionId());
        if (roleIds.isEmpty()) {
            return;
        }

        List<RolePosition> assignments = roleIds.stream()
                .map(roleId -> {
                    RolePosition rolePosition = new RolePosition();
                    rolePosition.setPositionId(position.getPositionId());
                    rolePosition.setRoleId(roleId);
                    return rolePosition;
                })
                .toList();
        rolePositionRepository.saveAll(assignments);
    }

    private Position findPosition(String positionId) {
        String normalized = requireText(positionId, "positionId is required");
        return positionRepository.findById(normalized)
                .orElseThrow(() -> new WcsException("POSITION_NOT_FOUND", "Position not found: " + normalized));
    }

    private void applyMutableFields(Position position, String name, String nameEn, String desc, String isOutsource) {
        position.setPositionName(requireText(name, "positionName is required"));
        position.setPositionNameEn(blankToNull(nameEn));
        position.setPositionDesc(blankToNull(desc));
        position.setIsOutsource("Y".equalsIgnoreCase(isOutsource) ? "Y" : "N");
    }

    private List<UserPosition> toUserPositions(String positionId, List<PositionUserAssignment> assignments) {
        return assignments.stream()
                .map(assignment -> {
                    UserPosition userPosition = new UserPosition();
                    userPosition.setPositionId(positionId);
                    userPosition.setUserId(assignment.userId());
                    userPosition.setPower(assignment.power());
                    return userPosition;
                })
                .toList();
    }

    private List<PositionUserAssignment> normalizeAssignments(
            List<PositionUserAssignmentDto> users,
            List<String> userIds,
            int defaultPower) {
        Map<String, PositionUserAssignment> normalized = new LinkedHashMap<>();
        if (users != null) {
            for (PositionUserAssignmentDto user : users) {
                if (user == null || !StringUtils.hasText(user.getUserId())) {
                    continue;
                }
                String userId = user.getUserId().trim();
                int power = user.getPower() == null ? defaultPower : requireNonNegative(user.getPower(), "power must be a non-negative integer");
                Integer capacity = user.getCapacity() == null ? null : requireNonNegative(user.getCapacity(), "capacity must be a non-negative integer");
                normalized.putIfAbsent(userId, new PositionUserAssignment(userId, power, capacity));
            }
        }
        if (userIds != null) {
            for (String userIdValue : userIds) {
                if (!StringUtils.hasText(userIdValue)) {
                    continue;
                }
                String userId = userIdValue.trim();
                normalized.putIfAbsent(userId, new PositionUserAssignment(userId, defaultPower, null));
            }
        }
        return new ArrayList<>(normalized.values());
    }

    private void assertUsersExist(List<PositionUserAssignment> assignments) {
        List<String> missing = assignments.stream()
                .map(PositionUserAssignment::userId)
                .filter(userId -> !userRepository.existsById(userId))
                .toList();
        if (!missing.isEmpty()) {
            throw new WcsException("USER_NOT_FOUND", "User not found: " + String.join(",", missing));
        }
    }

    private List<String> normalizeRoleIds(List<String> roleIds) {
        Map<String, String> normalized = new LinkedHashMap<>();
        if (roleIds != null) {
            for (String roleIdValue : roleIds) {
                if (StringUtils.hasText(roleIdValue)) {
                    String roleId = roleIdValue.trim();
                    normalized.putIfAbsent(roleId, roleId);
                }
            }
        }
        return new ArrayList<>(normalized.values());
    }

    private void assertRolesExist(List<String> roleIds) {
        List<String> missing = roleIds.stream()
                .filter(roleId -> !roleRepository.existsById(roleId))
                .toList();
        if (!missing.isEmpty()) {
            throw new WcsException("ROLE_NOT_FOUND", "Role not found: " + String.join(",", missing));
        }
    }

    private PositionTreeNodeDto toTreeNode(Position position) {
        String positionId = normalize(position.getPositionId());
        String name = firstNonBlank(position.getPositionName(), position.getPositionNameEn(), positionId);
        return new PositionTreeNodeDto(
                positionId,
                blankToNull(position.getParentPositionId()),
                name,
                blankToNull(position.getPositionNameEn()),
                blankToNull(position.getPositionDesc()),
                blankToNull(position.getIsOutsource()));
    }

    private PositionDetailDto toDetail(Position position) {
        return new PositionDetailDto(
                normalize(position.getPositionId()),
                normalize(position.getPositionName()),
                blankToNull(position.getPositionNameEn()),
                blankToNull(position.getPositionDesc()),
                blankToNull(position.getParentPositionId()),
                blankToNull(position.getIsOutsource()));
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("POSITION_BAD_REQUEST", message);
        }
        return value.trim();
    }

    private int requireNonNegative(Integer value, String message) {
        if (value == null || value < 0) {
            throw new WcsException("POSITION_BAD_REQUEST", message);
        }
        return value;
    }

    private PositionAssignedUserDto toAssignedUserDto(UserPosition assignment, User user) {
        if (user == null) {
            return null;
        }
        return new PositionAssignedUserDto(
                blankToNull(user.getUserId()),
                blankToNull(user.getEmployeeNum()),
                blankToNull(user.getUserNameCn()),
                blankToNull(user.getUserNameEn()),
                blankToNull(user.getPhoneNum()),
                assignment.getPower());
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return "";
    }

    private record PositionUserAssignment(String userId, int power, Integer capacity) {
    }

    private void recordCreateHistory(String positionId) {
        try {
            new MaintainLogger(maintainLoggerSupport, UserContext.currentUserIdOrSystem(), MaintainLogger.POSITION).recordNew(positionId);
        } catch (RuntimeException ex) {
            log.warn("Failed to save maintain history for positionId={}", positionId, ex);
        }
    }
}
