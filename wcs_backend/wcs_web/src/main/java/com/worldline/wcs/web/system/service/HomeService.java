package com.worldline.wcs.web.system.service;

import com.worldline.wcs.web.system.dto.HomeDataDto;
import com.worldline.wcs.web.system.dto.HomePositionDto;
import com.worldline.wcs.web.system.dto.MenuItemDto;
import com.worldline.wcs.web.system.entity.Model;
import com.worldline.wcs.web.system.entity.ModelType;
import com.worldline.wcs.web.system.entity.Position;
import com.worldline.wcs.web.system.entity.RoleModel;
import com.worldline.wcs.web.system.entity.RolePosition;
import com.worldline.wcs.web.system.repository.ModelRepository;
import com.worldline.wcs.web.system.repository.ModelTypeRepository;
import com.worldline.wcs.web.system.repository.PositionRepository;
import com.worldline.wcs.web.system.repository.RoleModelRepository;
import com.worldline.wcs.web.system.repository.RolePositionRepository;
import java.time.LocalDate;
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

    private static final String USER_MANAGEMENT_JSP = "base/general/user/userlists.jsp?objectName=User&objectEvent=ViewList";
    private static final String USER_MANAGEMENT_ROUTE = "/default/system/user";
    private static final String POSITION_MANAGEMENT_JSP = "base/general/position/uptreebeanfromlist.jsp";
    private static final String POSITION_MANAGEMENT_EVENT = "objectEvent=OrgPositonTree";
    private static final String POSITION_MANAGEMENT_ROUTE = "/default/system/position";
    private static final String POSITION_USER_MANAGEMENT_JSP = "base/general/position/positionuser_mgr.jsp";
    private static final String POSITION_USER_MANAGEMENT_ROUTE = "/default/system/position-user";
    private static final String POSITION_ROLE_MANAGEMENT_JSP = "base/general/position/positionrole_mgr.jsp";
    private static final String POSITION_ROLE_MANAGEMENT_ROUTE = "/default/system/position-role";
    private static final String FIELD_CITY_JSP = "base/fieldcity/citylist.jsp?objectName=FieldCity&objectEvent=QueryCity";
    private static final String FIELD_CITY_ROUTE = "/default/system/field-city";
    private static final String CONTROLLER_CITY_JSP = "base/controllercity/citylist.jsp?objectName=FieldCity&objectEvent=QueryCity";
    private static final String CONTROLLER_CITY_ROUTE = "/default/system/controller-city";
    private static final String ROLE_MANAGEMENT_JSP = "base/role/rolelist.jsp?objectName=Role&objectEvent=Query";
    private static final String ROLE_MANAGEMENT_ROUTE = "/default/system/role-manager";
    private static final String CASE_TYPE_JSP = "base/casetype/casetypelist.jsp?objectName=TaskCaseType&objectEvent=Query";
    private static final String CASE_TYPE_ROUTE = "/default/biz-parameters/case-type";
    private static final String TASK_CATEGORY_JSP = "base/taskcategory/taskcategorylist.jsp?objectName=TaskCategory&objectEvent=Query";
    private static final String TASK_CATEGORY_ROUTE = "/default/biz-parameters/collection-que-define";
    private static final String ACCOUNT_EVENT_CODE_JSP = "base/acoountEventCode/accEventCodelists.jsp?objectName=AccountEventCode&objectEvent=ViewList";
    private static final String ACCOUNT_EVENT_CODE_ROUTE = "/default/biz-parameters/account-event-code";
    private static final String CS_USER_AREA_JSP = "base/csuserarea/csarealist.jsp?objectName=CsUserArea&objectEvent=ListCsUser";
    private static final String CS_USER_AREA_ROUTE = "/default/biz-parameters/cs-user-area";
    private static final String AGENT_RATE_JSP = "base/agentrate/agentratelist.jsp?objectName=AgentRate&objectEvent=Query";
    private static final String AGENT_RATE_ROUTE = "/default/biz-parameters/agent-rate";
    private static final String MAINTAIN_HISTORY_JSP = "base/log/maintainHistory.jsp?objectName=MaintainHistory&objectEvent=ViewList";
    private static final String MAINTAIN_HISTORY_ROUTE = "/default/system-admin/maintain-history";

    private final PositionRepository positionRepository;
    private final RolePositionRepository rolePositionRepository;
    private final RoleModelRepository roleModelRepository;
    private final ModelRepository modelRepository;
    private final ModelTypeRepository modelTypeRepository;

    public HomeService(
            PositionRepository positionRepository,
            RolePositionRepository rolePositionRepository,
            RoleModelRepository roleModelRepository,
            ModelRepository modelRepository,
            ModelTypeRepository modelTypeRepository) {
        this.positionRepository = positionRepository;
        this.rolePositionRepository = rolePositionRepository;
        this.roleModelRepository = roleModelRepository;
        this.modelRepository = modelRepository;
        this.modelTypeRepository = modelTypeRepository;
    }

    public HomeDataDto getHomeData(String userId, String positionId) {
        if (!StringUtils.hasText(userId)) {
            return new HomeDataDto(null, List.of(), Map.of(), LocalDate.now().toString());
        }

        List<HomePositionDto> positions = findPositionsByUser(userId);
        HomePositionDto currentPosition = positions.stream()
                .filter(position -> position.positionId().equals(positionId))
                .findFirst()
                .orElse(positions.isEmpty() ? null : positions.get(0));
        Map<String, MenuItemDto> menuMap = currentPosition == null
                ? Map.of()
                : getMenus(currentPosition.positionId());
        return new HomeDataDto(currentPosition, positions, menuMap, LocalDate.now().toString());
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
                .distinct()
                .toList();
        Map<String, ModelType> modelTypes = modelTypeRepository.findAll().stream()
                .collect(Collectors.toMap(ModelType::getModelTypeId, Function.identity(), (left, right) -> left));
        List<Model> rows = modelRepository.findByModelIdIn(modelIds).stream()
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
            child.setName(firstNonBlank(row.getModelKey(), row.getModelName(), row.getModelId()));
            child.setNameFallback(firstNonBlank(row.getModelName(), row.getModelNameEng(), row.getModelId()));
            child.setIcon(row.getIcon());
            child.setUrl(mapMenuUrl(row.getModelUrl()));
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

    private String mapMenuUrl(String oldUrl) {
        if (!StringUtils.hasText(oldUrl)) {
            return "";
        }
        String normalized = oldUrl.trim();
        /*
         * 菜单来源 URL 存在多种历史形态，这里只做当前前端可识别路由的归一化映射。
         */
        if (normalized.contains(USER_MANAGEMENT_JSP)) {
            return USER_MANAGEMENT_ROUTE;
        }
        if (normalized.contains(POSITION_MANAGEMENT_JSP) && normalized.contains(POSITION_MANAGEMENT_EVENT)) {
            return POSITION_MANAGEMENT_ROUTE;
        }
        if (normalized.contains(POSITION_USER_MANAGEMENT_JSP) && normalized.contains(POSITION_MANAGEMENT_EVENT)) {
            return POSITION_USER_MANAGEMENT_ROUTE;
        }
        if (normalized.contains(POSITION_ROLE_MANAGEMENT_JSP) && normalized.contains(POSITION_MANAGEMENT_EVENT)) {
            return POSITION_ROLE_MANAGEMENT_ROUTE;
        }
        if (normalized.contains(FIELD_CITY_JSP)) {
            return FIELD_CITY_ROUTE;
        }
        if (normalized.contains(CONTROLLER_CITY_JSP)) {
            return CONTROLLER_CITY_ROUTE;
        }
        if (normalized.contains(ROLE_MANAGEMENT_JSP)) {
            return ROLE_MANAGEMENT_ROUTE;
        }
        if (normalized.contains(CASE_TYPE_JSP)) {
            return CASE_TYPE_ROUTE;
        }
        if (normalized.contains(TASK_CATEGORY_JSP)) {
            return TASK_CATEGORY_ROUTE;
        }
        if (normalized.contains(ACCOUNT_EVENT_CODE_JSP)) {
            return ACCOUNT_EVENT_CODE_ROUTE;
        }
        if (normalized.contains(CS_USER_AREA_JSP)) {
            return CS_USER_AREA_ROUTE;
        }
        if (normalized.contains(AGENT_RATE_JSP)) {
            return AGENT_RATE_ROUTE;
        }
        if (normalized.contains(MAINTAIN_HISTORY_JSP)) {
            return MAINTAIN_HISTORY_ROUTE;
        }
        if (normalized.startsWith("/default/")) {
            return normalized;
        }
        return normalized;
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
}
