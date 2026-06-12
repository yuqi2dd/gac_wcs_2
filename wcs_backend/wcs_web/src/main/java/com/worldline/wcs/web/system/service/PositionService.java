package com.worldline.wcs.web.system.service;

import com.worldline.wcs.base.model.WcsException;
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
import com.worldline.wcs.web.system.repository.PositionRepository;
import com.worldline.wcs.web.system.repository.RoleRepository;
import com.worldline.wcs.web.system.repository.UserRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 岗位管理服务，负责岗位树维护以及岗位与用户、角色绑定关系的读写。
 */
@Service
public class PositionService {

    private final PositionRepository positionRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final JdbcTemplate jdbcTemplate;

    public PositionService(PositionRepository positionRepository, UserRepository userRepository, RoleRepository roleRepository, JdbcTemplate jdbcTemplate) {
        this.positionRepository = positionRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.jdbcTemplate = jdbcTemplate;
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
        long childCount = positionRepository.countChildren(position.getPositionId());
        if (childCount > 0) {
            throw new WcsException("POSITION_HAS_CHILDREN", "Position has child positions, cannot delete: " + position.getPositionId());
        }
        long userCount = positionRepository.countAssignedUsers(position.getPositionId());
        if (userCount > 0) {
            throw new WcsException("POSITION_HAS_USERS", "Position has assigned users, cannot delete: " + position.getPositionId());
        }
        long roleCount = positionRepository.countAssignedRoles(position.getPositionId());
        if (roleCount > 0) {
            throw new WcsException("POSITION_HAS_ROLES", "Position has assigned roles, cannot delete: " + position.getPositionId());
        }
        positionRepository.delete(position);
    }

    @Transactional(readOnly = true)
    public List<PositionAssignedUserDto> getAssignedUsers(String positionId) {
        Position position = findPosition(positionId);
        return jdbcTemplate.query("""
                select
                    u.USER_ID,
                    u.EMPLOYEE_NUM,
                    u.USER_NAME_CN,
                    u.USER_NAME_EN,
                    u.PHONE_NUM,
                    up.POWER
                from SM_USER_POSITION up
                join SM_USER u on trim(u.USER_ID) = trim(up.USER_ID)
                where trim(up.POSITION_ID) = trim(?)
                order by u.USER_ID
                """, (rs, rowNum) -> new PositionAssignedUserDto(
                blankToNull(rs.getString("USER_ID")),
                blankToNull(rs.getString("EMPLOYEE_NUM")),
                blankToNull(rs.getString("USER_NAME_CN")),
                blankToNull(rs.getString("USER_NAME_EN")),
                blankToNull(rs.getString("PHONE_NUM")),
                getInteger(rs.getObject("POWER"))), position.getPositionId());
    }

    /**
     * 覆盖保存岗位用户关系；空集合表示清空当前岗位下的用户绑定。
     */
    @Transactional
    public void updateAssignedUsers(String positionId, PositionUsersUpdateRequest req) {
        Position position = findPosition(positionId);
        List<PositionUserAssignment> assignments = normalizeAssignments(req == null ? null : req.getUsers(), req == null ? null : req.getUserIds(), 1);
        assertUsersExist(assignments);

        jdbcTemplate.update("delete from SM_USER_POSITION where trim(POSITION_ID) = trim(?)", position.getPositionId());
        insertAssignments(position.getPositionId(), assignments);
    }

    @Transactional
    public void addAssignedUsers(String positionId, PositionUsersAddRequest req) {
        Position position = findPosition(positionId);
        List<PositionUserAssignment> assignments = normalizeAssignments(req == null ? null : req.getUsers(), req == null ? null : req.getUserIds(), 1);
        assertUsersExist(assignments);
        if (assignments.isEmpty()) {
            return;
        }

        List<Object[]> deleteArgs = assignments.stream()
                .map(assignment -> new Object[] {position.getPositionId(), assignment.userId()})
                .toList();
        jdbcTemplate.batchUpdate(
                "delete from SM_USER_POSITION where trim(POSITION_ID) = trim(?) and trim(USER_ID) = trim(?)",
                deleteArgs);
        insertAssignments(position.getPositionId(), assignments);
    }

    @Transactional
    public void removeAssignedUser(String positionId, String userId) {
        Position position = findPosition(positionId);
        String normalizedUserId = requireText(userId, "userId is required");
        jdbcTemplate.update(
                "delete from SM_USER_POSITION where trim(POSITION_ID) = trim(?) and trim(USER_ID) = trim(?)",
                position.getPositionId(),
                normalizedUserId);
    }

    @Transactional
    public void updateAssignedUserPower(String positionId, String userId, PositionUserPowerUpdateRequest req) {
        Position position = findPosition(positionId);
        String normalizedUserId = requireText(userId, "userId is required");
        int power = requireNonNegative(req == null ? null : req.getPower(), "power must be a non-negative integer");
        int updated = jdbcTemplate.update(
                "update SM_USER_POSITION set POWER = ? where trim(POSITION_ID) = trim(?) and trim(USER_ID) = trim(?)",
                power,
                position.getPositionId(),
                normalizedUserId);
        if (updated == 0) {
            throw new WcsException("POSITION_USER_NOT_FOUND", "Position user assignment not found: " + position.getPositionId() + "/" + normalizedUserId);
        }
    }

    @Transactional(readOnly = true)
    public List<PositionAssignedRoleDto> getAssignedRoles(String positionId) {
        Position position = findPosition(positionId);
        return jdbcTemplate.query("""
                select
                    r.ROLE_ID,
                    r.ROLE_NAME,
                    r.ROLE_NAME_EN
                from SM_ROLE_POSITION rp
                join SM_ROLE r on trim(r.ROLE_ID) = trim(rp.ROLE_ID)
                where trim(rp.POSITION_ID) = trim(?)
                order by r.ROLE_ID
                """, (rs, rowNum) -> new PositionAssignedRoleDto(
                blankToNull(rs.getString("ROLE_ID")),
                blankToNull(rs.getString("ROLE_NAME")),
                blankToNull(rs.getString("ROLE_NAME_EN"))), position.getPositionId());
    }

    /**
     * 覆盖保存岗位角色关系；空集合表示清空当前岗位下的角色绑定。
     */
    @Transactional
    public void updateAssignedRoles(String positionId, PositionRolesUpdateRequest req) {
        Position position = findPosition(positionId);
        List<String> roleIds = normalizeRoleIds(req == null ? null : req.getRoleIds());
        assertRolesExist(roleIds);

        jdbcTemplate.update("delete from SM_ROLE_POSITION where trim(POSITION_ID) = trim(?)", position.getPositionId());
        if (roleIds.isEmpty()) {
            return;
        }

        List<Object[]> args = roleIds.stream()
                .map(roleId -> new Object[] {position.getPositionId(), roleId})
                .toList();
        jdbcTemplate.batchUpdate("insert into SM_ROLE_POSITION (POSITION_ID, ROLE_ID) values (?, ?)", args);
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

    private void insertAssignments(String positionId, List<PositionUserAssignment> assignments) {
        if (assignments.isEmpty()) {
            return;
        }
        List<Object[]> args = assignments.stream()
                .map(assignment -> new Object[] {positionId, assignment.userId(), assignment.power()})
                .toList();
        jdbcTemplate.batchUpdate(
                "insert into SM_USER_POSITION (POSITION_ID, USER_ID, POWER) values (?, ?, ?)",
                args);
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

    private Integer getInteger(Object value) {
        return value instanceof Number number ? number.intValue() : null;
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
}
