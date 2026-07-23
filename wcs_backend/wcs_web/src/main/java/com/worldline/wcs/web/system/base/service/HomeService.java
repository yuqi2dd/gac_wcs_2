package com.worldline.wcs.web.system.base.service;

import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.system.base.dto.HomeDataDto;
import com.worldline.wcs.web.system.base.dto.HomePositionDto;
import com.worldline.wcs.web.system.base.dto.MenuItemDto;
import com.worldline.wcs.base.jpa.system.Model;
import com.worldline.wcs.base.jpa.system.ModelType;
import com.worldline.wcs.base.jpa.system.Position;
import com.worldline.wcs.base.jpa.system.RoleModel;
import com.worldline.wcs.base.jpa.system.RolePosition;
import com.worldline.wcs.base.jpa.system.ModelRepository;
import com.worldline.wcs.base.jpa.system.ModelTypeRepository;
import com.worldline.wcs.base.jpa.system.PositionRepository;
import com.worldline.wcs.base.jpa.system.RoleModelRepository;
import com.worldline.wcs.base.jpa.system.RolePositionRepository;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 首页数据服务，负责装配当前用户岗位、岗位菜单和业务日期。
 */
@Service
public class HomeService {

    private final PositionRepository positionRepository;
    private final RolePositionRepository rolePositionRepository;
    private final RoleModelRepository roleModelRepository;
    private final ModelRepository modelRepository;
    private final ModelTypeRepository modelTypeRepository;
    private final CurrentRequestContextService currentRequestContextService;
    private final SystemBusinessDateService businessDateService;

    public HomeService(
            PositionRepository positionRepository,
            RolePositionRepository rolePositionRepository,
            RoleModelRepository roleModelRepository,
            ModelRepository modelRepository,
            ModelTypeRepository modelTypeRepository,
            CurrentRequestContextService currentRequestContextService,
            SystemBusinessDateService businessDateService) {
        this.positionRepository = positionRepository;
        this.rolePositionRepository = rolePositionRepository;
        this.roleModelRepository = roleModelRepository;
        this.modelRepository = modelRepository;
        this.modelTypeRepository = modelTypeRepository;
        this.currentRequestContextService = currentRequestContextService;
        this.businessDateService = businessDateService;
    }

    public HomeDataDto getHomeData() {
        String userId = currentRequestContextService.currentUserId();
        String positionId = currentRequestContextService.currentPositionId();
        if (!StringUtils.hasText(userId)) {
            return new HomeDataDto(null, List.of(), Map.of(), currentBusinessDateText());
        }

        List<HomePositionDto> positions = findPositionsByUser(userId);
        HomePositionDto currentPosition = positions.stream()
                .filter(position -> position.positionId().equals(positionId))
                .findFirst()
                .orElse(positions.isEmpty() ? null : positions.get(0));
        Map<String, MenuItemDto> menuMap = currentPosition == null
                ? Map.of()
                : getMenus(currentPosition.positionId());
        return new HomeDataDto(currentPosition, positions, menuMap, currentBusinessDateText());
    }

    private String currentBusinessDateText() {
        return businessDateService.businessDate().toString();
    }

    private List<HomePositionDto> findPositionsByUser(String userId) {
        return positionRepository.findPositionsByUser(userId).stream()
                .map(this::toHomePosition)
                .toList();
    }

    private Map<String, MenuItemDto> getMenus(String positionId) {
        /*
         * 菜单按岗位授权读取后再按模块类型分组，返回给前端的结构需要保持类型顺序稳定。
         */
        List<String> roleIds = rolePositionRepository.findByPositionIdOrderByRoleId(positionId).stream()
                .map(RolePosition::getRoleId)
                .toList();
        if (roleIds.isEmpty()) {
            return Map.of();
        }
        List<String> modelIds = roleModelRepository.findByRoleIdIn(roleIds).stream()
                .map(RoleModel::getModelId)
                .map(this::trimToNull)
                .filter(StringUtils::hasText)
                .distinct()
                .toList();
        Map<String, ModelType> modelTypes = modelTypeRepository.findAll().stream()
                .collect(Collectors.toMap(
                        type -> firstNonBlank(type.getModelTypeId(), ""),
                        Function.identity(),
                        (left, right) -> left));
        // CHAR 主键可能带空格，按 trim 后再匹配 SM_MODEL_NEW
        List<Model> rows = modelRepository.findAll().stream()
                .filter(model -> modelIds.contains(trimToNull(model.getModelId())))
                .sorted(modelComparator(modelTypes))
                .toList();

        Map<String, MenuItemDto> menuMap = new LinkedHashMap<>();
        for (Model row : rows) {
            ModelType modelType = modelTypes.get(row.getModelTypeId());
            String typeId = firstNonBlank(row.getModelTypeId(), "system");
            MenuItemDto category = menuMap.computeIfAbsent(typeId, ignored -> {
                MenuItemDto item = new MenuItemDto();
                item.setId(typeId);
                item.setName(firstNonBlank(modelType == null ? null : modelType.getModeltypeName(), typeId));
                item.setNameFallback(firstNonBlank(modelType == null ? null : modelType.getModeltypeName(), modelType == null ? null : modelType.getModeltypeNameEn(), typeId));
                item.setIcon(modelType == null ? null : modelType.getIcon());
                return item;
            });

            MenuItemDto child = new MenuItemDto();
            child.setId(row.getModelId());
            // 菜单显示名优先中文 MODEL_NAME，避免 MODEL_KEY（如 Message）覆盖业务名称
            child.setName(firstNonBlank(row.getModelName(), row.getModelKey(), row.getModelId()));
            child.setNameFallback(firstNonBlank(row.getModelName(), row.getModelNameEng(), row.getModelId()));
            child.setIcon(row.getIcon());
            child.setUrl(trimToNull(row.getModelUrl()));
            category.getSubMenus().add(child);
        }
        return menuMap;
    }

    private HomePositionDto toHomePosition(Position position) {
        String positionName = position.getPositionName();
        String positionDesc = position.getPositionDesc();
        return new HomePositionDto(
                position.getPositionId(),
                position.getOrgId(),
                position.getParentPositionId(),
                positionName,
                position.getPositionNameEn(),
                positionDesc,
                position.getPositionDescEn(),
                position.getPhase(),
                position.getRegion(),
                position.getIsOutsource(),
                position.getAssignPattern(),
                position.getLmDelegOrgName(),
                position.getLmDelegOrgPhone(),
                position.getLmDelegOrgContact(),
                positionName,
                positionDesc);
    }

    private Comparator<Model> modelComparator(Map<String, ModelType> modelTypes) {
        return Comparator
                .comparing((Model model) -> sortValue(modelTypes.get(model.getModelTypeId())), Comparator.nullsLast(Integer::compareTo))
                .thenComparing(model -> firstNonBlank(model.getModelTypeId(), ""), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(model -> firstNonBlank(model.getModelId(), ""), String.CASE_INSENSITIVE_ORDER);
    }

    private Integer sortValue(ModelType modelType) {
        return modelType == null ? null : modelType.getSort();
    }

    private String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
