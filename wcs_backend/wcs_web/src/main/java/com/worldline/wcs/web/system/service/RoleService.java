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
import com.worldline.wcs.web.system.entity.Model;
import com.worldline.wcs.web.system.entity.ModelType;
import com.worldline.wcs.web.system.entity.Role;
import com.worldline.wcs.web.system.entity.RoleModel;
import com.worldline.wcs.web.system.repository.ModelRepository;
import com.worldline.wcs.web.system.repository.ModelTypeRepository;
import com.worldline.wcs.web.system.repository.RoleModelRepository;
import com.worldline.wcs.web.system.repository.RolePositionRepository;
import com.worldline.wcs.web.system.repository.RoleRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 角色管理服务，负责角色基础信息和角色授权模块关系维护。
 */
@Service
public class RoleService {

    private final RoleRepository roleRepository;
    private final RoleModelRepository roleModelRepository;
    private final RolePositionRepository rolePositionRepository;
    private final ModelRepository modelRepository;
    private final ModelTypeRepository modelTypeRepository;

    public RoleService(
            RoleRepository roleRepository,
            RoleModelRepository roleModelRepository,
            RolePositionRepository rolePositionRepository,
            ModelRepository modelRepository,
            ModelTypeRepository modelTypeRepository) {
        this.roleRepository = roleRepository;
        this.roleModelRepository = roleModelRepository;
        this.rolePositionRepository = rolePositionRepository;
        this.modelRepository = modelRepository;
        this.modelTypeRepository = modelTypeRepository;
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

        long modelCount = roleModelRepository.countByRoleId(role.getRoleId());
        if (modelCount > 0) {
            throw new WcsException("ROLE_HAS_MODELS", "Role has assigned menus, please unassign menus before deleting: " + role.getRoleId());
        }

        long positionCount = rolePositionRepository.countByRoleId(role.getRoleId());
        if (positionCount > 0) {
            throw new WcsException("ROLE_HAS_POSITIONS", "Role has assigned positions, please unassign positions before deleting: " + role.getRoleId());
        }

        roleRepository.delete(role);
    }

    @Transactional(readOnly = true)
    public List<RoleAssignedModelDto> getAssignedModels(String roleId) {
        Role role = findRole(roleId);
        List<String> modelIds = roleModelRepository.findByRoleIdOrderByModelId(role.getRoleId()).stream()
                .map(RoleModel::getModelId)
                .toList();
        Map<String, Model> models = modelRepository.findByModelIdIn(modelIds).stream()
                .collect(Collectors.toMap(Model::getModelId, Function.identity(), (left, right) -> left));
        Map<String, ModelType> modelTypes = modelTypeRepository.findAll().stream()
                .collect(Collectors.toMap(ModelType::getModelTypeId, Function.identity(), (left, right) -> left));
        return modelIds.stream()
                .map(models::get)
                .filter(java.util.Objects::nonNull)
                .sorted(modelComparator(modelTypes))
                .map(model -> new RoleAssignedModelDto(
                        trimToNull(model.getModelId()),
                        trimToNull(model.getModelName()),
                        trimToNull(model.getModelNameEng())))
                .toList();
    }

    /**
     * 覆盖保存角色关联模块；空集合表示清空当前角色的模块授权。
     */
    @Transactional
    public void updateAssignedModels(String roleId, RoleModelsUpdateRequest req) {
        Role role = findRole(roleId);
        List<String> modelIds = normalizeModelIds(req == null ? null : req.getModelIds());
        assertModelsExist(modelIds);

        roleModelRepository.deleteByRoleId(role.getRoleId());
        if (modelIds.isEmpty()) {
            return;
        }

        List<RoleModel> roleModels = modelIds.stream()
                .map(modelId -> {
                    RoleModel roleModel = new RoleModel();
                    roleModel.setRoleId(role.getRoleId());
                    roleModel.setModelId(modelId);
                    roleModel.setAuth(1);
                    return roleModel;
                })
                .toList();
        roleModelRepository.saveAll(roleModels);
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
        List<String> existing = modelRepository.findByModelIdIn(modelIds).stream()
                .map(Model::getModelId)
                .toList();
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

    private Comparator<Model> modelComparator(Map<String, ModelType> modelTypes) {
        return Comparator
                .comparing((Model model) -> sortValue(modelTypes.get(model.getModelTypeId())), Comparator.nullsLast(Integer::compareTo))
                .thenComparing(model -> trimToNull(model.getModelTypeId()), Comparator.nullsLast(String::compareTo))
                .thenComparing(model -> trimToNull(model.getModelId()), Comparator.nullsLast(String::compareTo));
    }

    private Integer sortValue(ModelType modelType) {
        return modelType == null ? null : modelType.getSort();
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
