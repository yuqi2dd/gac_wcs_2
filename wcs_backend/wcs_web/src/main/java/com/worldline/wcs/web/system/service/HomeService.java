package com.worldline.wcs.web.system.service;

import com.worldline.wcs.web.system.dto.HomeDataDto;
import com.worldline.wcs.web.system.dto.HomePositionDto;
import com.worldline.wcs.web.system.dto.MenuItemDto;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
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
    private static final String ROLE_MANAGEMENT_JSP = "base/role/rolelist.jsp?objectName=Role&objectEvent=Query";
    private static final String ROLE_MANAGEMENT_ROUTE = "/default/system/role-manager";
    private static final String CASE_TYPE_JSP = "base/casetype/casetypelist.jsp?objectName=TaskCaseType&objectEvent=Query";
    private static final String CASE_TYPE_ROUTE = "/default/biz-parameters/case-type";
    private static final String TASK_CATEGORY_JSP = "base/taskcategory/taskcategorylist.jsp?objectName=TaskCategory&objectEvent=Query";
    private static final String TASK_CATEGORY_ROUTE = "/default/biz-parameters/collection-que-define";

    private final JdbcTemplate jdbcTemplate;

    public HomeService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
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
        return jdbcTemplate.query("""
                select
                    p.POSITION_ID,
                    p.ORG_ID,
                    p.PARENT_POSITION_ID,
                    p.POSITION_NAME,
                    p.POSITION_NAME_EN,
                    p.POSITION_DESC,
                    p.POSITION_DESC_EN,
                    p.PHASE,
                    p.REGION,
                    p.IS_OUTSOURCE,
                    p.ASSIGN_PATTERN,
                    p.LM_DELEG_ORG_NAME,
                    p.LM_DELEG_ORG_PHONE,
                    p.LM_DELEG_ORG_CONTACT
                from SM_USER_POSITION up
                join SM_POSITION p on p.POSITION_ID = up.POSITION_ID
                where trim(up.USER_ID) = trim(?)
                order by up.POSITION_ID
                """, (rs, rowNum) -> toHomePosition(rs), userId);
    }

    private Map<String, MenuItemDto> getMenus(String positionId) {
        /*
         * 菜单按岗位授权读取后再按模块类型分组，返回给前端的结构需要保持类型顺序稳定。
         */
        List<MenuRow> rows = jdbcTemplate.query("""
                select distinct
                    a.MODEL_ID,
                    a.MODEL_KEY,
                    a.MODEL_NAME,
                    a.MODEL_URL,
                    a.MODEL_NAME_ENG,
                    a.ICON as MODEL_ICON,
                    b.MODEL_TYPE_ID,
                    b.MODELTYPE_NAME,
                    b.MODELTYPE_NAME_EN,
                    b.ICON as TYPE_ICON,
                    b.SORT as TYPE_SORT
                from SM_MODEL_NEW a
                left join CT_MODEL_TYPE b on a.MODEL_TYPE_ID = b.MODEL_TYPE_ID
                left join SM_ROLE_MODEL rm on a.MODEL_ID = rm.MODEL_ID
                left join SM_ROLE_POSITION rp on rm.ROLE_ID = rp.ROLE_ID
                where rp.POSITION_ID = ?
                order by b.SORT, b.MODEL_TYPE_ID, a.MODEL_ID
                """, (rs, rowNum) -> new MenuRow(
                rs.getString("MODEL_ID"),
                rs.getString("MODEL_KEY"),
                rs.getString("MODEL_NAME"),
                rs.getString("MODEL_URL"),
                rs.getString("MODEL_NAME_ENG"),
                rs.getString("MODEL_ICON"),
                rs.getString("MODEL_TYPE_ID"),
                rs.getString("MODELTYPE_NAME"),
                rs.getString("MODELTYPE_NAME_EN"),
                rs.getString("TYPE_ICON")), positionId);

        Map<String, MenuItemDto> menuMap = new LinkedHashMap<>();
        for (MenuRow row : rows) {
            String typeId = firstNonBlank(row.modelTypeId(), "system");
            MenuItemDto category = menuMap.computeIfAbsent(typeId, ignored -> {
                MenuItemDto item = new MenuItemDto();
                item.setId(typeId);
                item.setName(firstNonBlank(row.modeltypeName(), typeId));
                item.setNameFallback(firstNonBlank(row.modeltypeName(), row.modeltypeNameEn(), typeId));
                item.setIcon(row.typeIcon());
                return item;
            });

            MenuItemDto child = new MenuItemDto();
            child.setId(row.modelId());
            child.setName(firstNonBlank(row.modelKey(), row.modelName(), row.modelId()));
            child.setNameFallback(firstNonBlank(row.modelName(), row.modelNameEng(), row.modelId()));
            child.setIcon(row.modelIcon());
            child.setUrl(mapMenuUrl(row.modelUrl()));
            category.getSubMenus().add(child);
        }
        return menuMap;
    }

    private HomePositionDto toHomePosition(ResultSet rs) throws SQLException {
        String positionName = rs.getString("POSITION_NAME");
        String positionDesc = rs.getString("POSITION_DESC");
        return new HomePositionDto(
                rs.getString("POSITION_ID"),
                rs.getString("ORG_ID"),
                rs.getString("PARENT_POSITION_ID"),
                positionName,
                rs.getString("POSITION_NAME_EN"),
                positionDesc,
                rs.getString("POSITION_DESC_EN"),
                rs.getString("PHASE"),
                rs.getString("REGION"),
                rs.getString("IS_OUTSOURCE"),
                rs.getString("ASSIGN_PATTERN"),
                rs.getString("LM_DELEG_ORG_NAME"),
                rs.getString("LM_DELEG_ORG_PHONE"),
                rs.getString("LM_DELEG_ORG_CONTACT"),
                positionName,
                positionDesc);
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
        if (normalized.contains(ROLE_MANAGEMENT_JSP)) {
            return ROLE_MANAGEMENT_ROUTE;
        }
        if (normalized.contains(CASE_TYPE_JSP)) {
            return CASE_TYPE_ROUTE;
        }
        if (normalized.contains(TASK_CATEGORY_JSP)) {
            return TASK_CATEGORY_ROUTE;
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

    private record MenuRow(
            String modelId,
            String modelKey,
            String modelName,
            String modelUrl,
            String modelNameEng,
            String modelIcon,
            String modelTypeId,
            String modeltypeName,
            String modeltypeNameEn,
            String typeIcon) {
    }
}
