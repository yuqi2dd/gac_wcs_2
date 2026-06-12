package com.worldline.wcs.web.system.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.system.dto.PageInfo;
import com.worldline.wcs.web.system.dto.RoleAssignedModelDto;
import com.worldline.wcs.web.system.dto.RoleCreateRequest;
import com.worldline.wcs.web.system.dto.RoleDto;
import com.worldline.wcs.web.system.dto.RoleFilterDto;
import com.worldline.wcs.web.system.dto.RoleModelsUpdateRequest;
import com.worldline.wcs.web.system.dto.RoleUpdateRequest;
import com.worldline.wcs.web.system.dto.SearchCommonVO;
import com.worldline.wcs.web.system.entity.Role;
import com.worldline.wcs.web.system.repository.RoleRepository;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 角色管理服务，负责角色基础信息和角色授权模块关系维护。
 */
@Service
public class RoleService {

    private final RoleRepository roleRepository;
    private final JdbcTemplate jdbcTemplate;

    public RoleService(RoleRepository roleRepository, JdbcTemplate jdbcTemplate) {
        this.roleRepository = roleRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public PageInfo<RoleDto> query(SearchCommonVO<RoleFilterDto> req) {
        int pageIndex = Math.max(1, req == null ? 1 : req.getPageIndex());
        int pageSize = Math.max(0, req == null ? 10 : req.getPageSize());
        if (pageSize == 0) {
            pageSize = 1000;
        }

        RoleFilterDto filters = req == null ? null : req.getFilters();
        Page<Role> page = roleRepository.query(
                filters == null ? null : trimToNull(filters.getRoleId()),
                filters == null ? null : trimToNull(filters.getRoleName()),
                PageRequest.of(pageIndex - 1, pageSize));

        return PageInfo.of(pageIndex, pageSize, page.getTotalElements(), page.getContent().stream().map(this::toDto).toList());
    }

    @Transactional(readOnly = true)
    public RoleDto getDetail(String roleId) {
        return toDto(findRole(roleId));
    }

    @Transactional
    public void create(RoleCreateRequest req) {
        String roleId = requireText(req.getRoleId(), "roleId is required");
        if (roleRepository.existsById(roleId)) {
            throw new WcsException("ROLE_EXISTS", "Role already exists: " + roleId);
        }

        Role role = new Role();
        role.setRoleId(roleId);
        applyMutableFields(role, req.getRoleName(), req.getRoleNameEn(), req.getRoleDesc(), req.getRoleDescEn());
        roleRepository.save(role);
    }

    @Transactional
    public void update(String roleId, RoleUpdateRequest req) {
        Role role = findRole(roleId);
        applyMutableFields(role, req.getRoleName(), req.getRoleNameEn(), req.getRoleDesc(), req.getRoleDescEn());
        roleRepository.save(role);
    }

    /**
     * 删除角色前校验模块和岗位绑定，避免授权关系失去有效角色。
     */
    @Transactional
    public void delete(String roleId) {
        Role role = findRole(roleId);

        long modelCount = roleRepository.countAssignedModels(role.getRoleId());
        if (modelCount > 0) {
            throw new WcsException("ROLE_HAS_MODELS", "Role has assigned menus, please unassign menus before deleting: " + role.getRoleId());
        }

        long positionCount = roleRepository.countAssignedPositions(role.getRoleId());
        if (positionCount > 0) {
            throw new WcsException("ROLE_HAS_POSITIONS", "Role has assigned positions, please unassign positions before deleting: " + role.getRoleId());
        }

        roleRepository.delete(role);
    }

    @Transactional(readOnly = true)
    public List<RoleAssignedModelDto> getAssignedModels(String roleId) {
        Role role = findRole(roleId);
        return jdbcTemplate.query("""
                select
                    m.MODEL_ID,
                    m.MODEL_NAME,
                    m.MODEL_NAME_ENG
                from SM_ROLE_MODEL rm
                join SM_MODEL_NEW m on m.MODEL_ID = rm.MODEL_ID
                left join CT_MODEL_TYPE mt on m.MODEL_TYPE_ID = mt.MODEL_TYPE_ID
                where trim(rm.ROLE_ID) = trim(?)
                order by mt.SORT, m.MODEL_TYPE_ID, m.MODEL_ID
                """, (rs, rowNum) -> new RoleAssignedModelDto(
                rs.getString("MODEL_ID"),
                rs.getString("MODEL_NAME"),
                rs.getString("MODEL_NAME_ENG")), role.getRoleId());
    }

    /**
     * 覆盖保存角色关联模块；空集合表示清空当前角色的模块授权。
     */
    @Transactional
    public void updateAssignedModels(String roleId, RoleModelsUpdateRequest req) {
        Role role = findRole(roleId);
        List<String> modelIds = normalizeModelIds(req == null ? null : req.getModelIds());
        assertModelsExist(modelIds);

        jdbcTemplate.update("delete from SM_ROLE_MODEL where trim(ROLE_ID) = trim(?)", role.getRoleId());
        if (modelIds.isEmpty()) {
            return;
        }

        List<Object[]> batchArgs = modelIds.stream()
                .map(modelId -> new Object[] {role.getRoleId(), modelId})
                .toList();
        jdbcTemplate.batchUpdate("insert into SM_ROLE_MODEL (ROLE_ID, MODEL_ID, AUTH) values (?, ?, 1)", batchArgs);
    }

    private Role findRole(String roleId) {
        String normalized = requireText(roleId, "roleId is required");
        return roleRepository.findById(normalized)
                .orElseThrow(() -> new WcsException("ROLE_NOT_FOUND", "Role not found: " + normalized));
    }

    private void assertModelsExist(List<String> modelIds) {
        if (modelIds.isEmpty()) {
            return;
        }
        String placeholders = String.join(",", modelIds.stream().map(ignored -> "?").toList());
        List<String> existing = jdbcTemplate.queryForList(
                "select trim(MODEL_ID) from SM_MODEL_NEW where MODEL_ID in (" + placeholders + ")",
                String.class,
                modelIds.toArray());
        if (existing.size() != modelIds.size()) {
            Set<String> existingSet = new LinkedHashSet<>(existing);
            List<String> missing = modelIds.stream().filter(modelId -> !existingSet.contains(modelId)).toList();
            throw new WcsException("MODEL_NOT_FOUND", "Some menus are missing: " + String.join(",", missing));
        }
    }

    private List<String> normalizeModelIds(List<String> modelIds) {
        if (modelIds == null || modelIds.isEmpty()) {
            return List.of();
        }
        List<String> normalized = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        for (String modelId : modelIds) {
            String value = trimToNull(modelId);
            if (value != null && seen.add(value)) {
                normalized.add(value);
            }
        }
        return normalized;
    }

    private void applyMutableFields(Role role, String roleName, String roleNameEn, String roleDesc, String roleDescEn) {
        role.setRoleName(trimToNull(roleName));
        role.setRoleNameEn(trimToNull(roleNameEn));
        role.setRoleDesc(trimToNull(roleDesc));
        role.setRoleDescEn(trimToNull(roleDescEn));
    }

    private RoleDto toDto(Role role) {
        return new RoleDto(
                trimToNull(role.getRoleId()),
                trimToNull(role.getRoleName()),
                trimToNull(role.getRoleNameEn()),
                trimToNull(role.getRoleDesc()),
                trimToNull(role.getRoleDescEn()));
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("ROLE_BAD_REQUEST", message);
        }
        return value.trim();
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
