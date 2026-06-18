package com.worldline.wcs.web.bizparameters.csuserarea;

import com.worldline.wcs.base.jpa.csuserarea.CsUserArea;
import com.worldline.wcs.base.jpa.csuserarea.CsUserAreaId;
import com.worldline.wcs.base.jpa.csuserarea.CsUserAreaRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.jpa.systementity.cityregion.CityRegion;
import com.worldline.wcs.base.jpa.systementity.cityregion.CityRegionRepository;
import com.worldline.wcs.base.jpa.system.entity.Position;
import com.worldline.wcs.base.jpa.system.entity.User;
import com.worldline.wcs.base.jpa.system.entity.UserPosition;
import com.worldline.wcs.base.jpa.system.repository.PositionRepository;
import com.worldline.wcs.base.jpa.system.repository.UserPositionRepository;
import com.worldline.wcs.base.jpa.system.repository.UserRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CsUserAreaService {

    private static final Map<String, String[]> TASK_CATEGORY_LABELS = Map.of(
            "OUTSR_COLL", new String[] {"外包催收", "Outsource Collection"},
            "LITIG_COLL", new String[] {"诉讼催收", "Litigation Collection"},
            "FIELD_COLL", new String[] {"实地催收", "Field Collection"},
            "REPOSS_COL", new String[] {"车辆处置", "Repossess"},
            "INF_REPAIR", new String[] {"信息修复", "Information Repair"},
            "INF_REPAIR_OUT", new String[] {"外委信息修复", "Outsourced Information Repair"});

    private static final Map<String, String[]> TYPE_LABELS = Map.of(
            "N", new String[] {"零售", "Retail"},
            "Y", new String[] {"SME", "SME"});

    private static final Map<String, String[]> OUTSOURCE_FLAG_LABELS = Map.of(
            "N", new String[] {"N-只能看到没打标的合同", "N-Only unflagged contracts"},
            "Y", new String[] {"Y-只能看到有打标的合同", "Y-Only flagged contracts"},
            "A", new String[] {"A-可同时看到没打标和有打标合同", "A-Both flagged and unflagged contracts"});

    private final CsUserAreaRepository csUserAreaRepository;
    private final UserRepository userRepository;
    private final PositionRepository positionRepository;
    private final UserPositionRepository userPositionRepository;
    private final CityRegionRepository cityRegionRepository;

    public CsUserAreaService(
            CsUserAreaRepository csUserAreaRepository,
            UserRepository userRepository,
            PositionRepository positionRepository,
            UserPositionRepository userPositionRepository,
            CityRegionRepository cityRegionRepository) {
        this.csUserAreaRepository = csUserAreaRepository;
        this.userRepository = userRepository;
        this.positionRepository = positionRepository;
        this.userPositionRepository = userPositionRepository;
        this.cityRegionRepository = cityRegionRepository;
    }

    @Transactional(readOnly = true)
    public CsUserAreaQueryResponse query(Integer page, Integer size, String userId) {
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        Page<CsUserArea> result = csUserAreaRepository.query(
                blankToNull(userId),
                PageRequest.of(
                        pageNo - 1,
                        pageSize,
                        Sort.by(
                                Sort.Order.asc("id.type"),
                                Sort.Order.asc("id.taskCategory"),
                                Sort.Order.asc("id.areaCode"),
                                Sort.Order.asc("id.outsourceLitigaFlag"),
                                Sort.Order.asc("id.odDaysStart"),
                                Sort.Order.asc("id.odDaysEnd"))));
        List<CsUserArea> content = result.getContent();

        Map<String, User> userMap = loadUsers(content.stream().map(item -> item.getId().getUserId()).collect(Collectors.toSet()));
        Map<String, Position> positionMap = loadPositions(content.stream().map(item -> item.getId().getPositionId()).collect(Collectors.toSet()));
        Map<String, CityRegion> areaMap = loadAreas(content.stream().map(item -> item.getId().getAreaCode()).collect(Collectors.toSet()));

        List<CsUserAreaDto> items = content.stream()
                .map(item -> toDto(item, userMap, positionMap, areaMap))
                .toList();

        List<String> optionUserIds = csUserAreaRepository.findDistinctUserIds();
        Map<String, User> optionUsers = loadUsers(new TreeSet<>(optionUserIds));
        List<CsUserAreaOption> userOptions = optionUserIds.stream()
                .map(id -> toUserOption(id, optionUsers.get(id)))
                .toList();

        return new CsUserAreaQueryResponse(
                items,
                result.getTotalElements(),
                pageNo,
                pageSize,
                result.getTotalPages(),
                result.isFirst(),
                result.isLast(),
                userOptions);
    }

    @Transactional(readOnly = true)
    public CsUserAreaPreAddResponse preAdd() {
        List<CsUserAreaOption> positions = positionRepository.findAll(Sort.by(Sort.Order.asc("positionId"))).stream()
                .map(this::toPositionOption)
                .toList();
        List<CsUserAreaOption> areas = cityRegionRepository.findAll(Sort.by(Sort.Order.asc("regionCode"))).stream()
                .map(this::toAreaOption)
                .toList();
        List<CsUserAreaOption> taskCategories = TASK_CATEGORY_LABELS.entrySet().stream()
                .map(entry -> toStaticOption(entry.getKey(), entry.getValue()))
                .toList();
        List<CsUserAreaOption> types = TYPE_LABELS.entrySet().stream()
                .map(entry -> toStaticOption(entry.getKey(), entry.getValue()))
                .toList();
        List<CsUserAreaOption> outsourceFlags = OUTSOURCE_FLAG_LABELS.entrySet().stream()
                .map(entry -> toStaticOption(entry.getKey(), entry.getValue()))
                .toList();
        return new CsUserAreaPreAddResponse(positions, areas, taskCategories, types, outsourceFlags);
    }

    @Transactional(readOnly = true)
    public CsUserAreaUsersByPositionResponse usersByPosition(String positionId) {
        String normalized = requireText(positionId, "岗位不能为空");
        List<UserPosition> relations = userPositionRepository.findByPositionIdOrderByUserId(normalized);
        Set<String> userIds = relations.stream().map(UserPosition::getUserId).collect(Collectors.toCollection(TreeSet::new));
        Map<String, User> userMap = loadUsers(userIds);
        List<CsUserAreaOption> users = userIds.stream()
                .map(id -> toUserOption(id, userMap.get(id)))
                .toList();
        return new CsUserAreaUsersByPositionResponse(users);
    }

    @Transactional(readOnly = true)
    public CsUserAreaPreUpdateResponse preUpdate(
            String userId,
            String areaCode,
            String taskCategory,
            String positionId,
            String type,
            String outsourceLitigaFlag) {
        CsUserArea entity = csUserAreaRepository
                .findFirstByIdUserIdAndIdAreaCodeAndIdTaskCategoryAndIdPositionIdAndIdTypeAndIdOutsourceLitigaFlag(
                        requireText(userId, "用户不能为空"),
                        requireText(areaCode, "区域不能为空"),
                        normalizeTaskCategory(taskCategory),
                        requireText(positionId, "岗位不能为空"),
                        normalizeType(type),
                        normalizeOutsourceLitigaFlag(outsourceLitigaFlag))
                .orElseThrow(() -> new WcsException("CS_USER_AREA_NOT_FOUND", "专员区域映射不存在"));
        Map<String, User> userMap = loadUsers(Set.of(entity.getId().getUserId()));
        Map<String, Position> positionMap = loadPositions(Set.of(entity.getId().getPositionId()));
        Map<String, CityRegion> areaMap = loadAreas(Set.of(entity.getId().getAreaCode()));
        return new CsUserAreaPreUpdateResponse(toDto(entity, userMap, positionMap, areaMap));
    }

    @Transactional
    public void add(CsUserAreaSaveRequest request) {
        if (request == null) {
            throw new WcsException("CS_USER_AREA_INVALID_REQUEST", "专员区域映射请求不能为空");
        }
        Normalized normalized = normalizeRequest(
                request.userId(),
                request.areaCode(),
                request.taskCategory(),
                request.positionId(),
                request.type(),
                request.outsourceLitigaFlag(),
                request.odDaysStart(),
                request.odDaysEnd());

        if (csUserAreaRepository.existsByIdAreaCodeAndIdTaskCategoryAndIdTypeAndIdOutsourceLitigaFlagAndIdPositionIdNot(
                normalized.areaCode(),
                normalized.taskCategory(),
                normalized.type(),
                normalized.outsourceLitigaFlag(),
                normalized.positionId())) {
            throw new WcsException("CS_USER_AREA_POSITION_CONFLICT", "同一区域且同外包诉讼标识只能配置同一个岗位");
        }

        if (csUserAreaRepository.existsByIdAreaCodeAndIdUserIdAndIdTaskCategoryAndIdTypeAndIdPositionIdAndIdOutsourceLitigaFlag(
                normalized.areaCode(),
                normalized.userId(),
                normalized.taskCategory(),
                normalized.type(),
                normalized.positionId(),
                normalized.outsourceLitigaFlag())) {
            throw new WcsException("CS_USER_AREA_DUPLICATED", "同一专员、区域、岗位和类型不能重复配置");
        }

        CsUserAreaId id = new CsUserAreaId();
        id.setUserId(normalized.userId());
        id.setAreaCode(normalized.areaCode());
        id.setTaskCategory(normalized.taskCategory());
        id.setPositionId(normalized.positionId());
        id.setType(normalized.type());
        id.setOutsourceLitigaFlag(normalized.outsourceLitigaFlag());
        id.setOdDaysStart(normalized.odDaysStart());
        id.setOdDaysEnd(normalized.odDaysEnd());

        CsUserArea entity = new CsUserArea();
        entity.setId(id);
        csUserAreaRepository.save(entity);
    }

    @Transactional
    public void update(CsUserAreaUpdateRequest request) {
        if (request == null) {
            throw new WcsException("CS_USER_AREA_INVALID_REQUEST", "专员区域映射请求不能为空");
        }
        Normalized normalized = normalizeRequest(
                request.userId(),
                request.areaCode(),
                request.taskCategory(),
                request.positionId(),
                request.type(),
                request.outsourceLitigaFlag(),
                request.odDaysStart(),
                request.odDaysEnd());

        int changed = csUserAreaRepository.updateRange(
                normalized.userId(),
                normalized.areaCode(),
                normalized.taskCategory(),
                normalized.positionId(),
                normalized.type(),
                normalized.outsourceLitigaFlag(),
                normalized.odDaysStart(),
                normalized.odDaysEnd());
        if (changed < 1) {
            throw new WcsException("CS_USER_AREA_NOT_FOUND", "专员区域映射不存在");
        }
    }

    @Transactional
    public void remove(CsUserAreaRemoveRequest request) {
        if (request == null) {
            throw new WcsException("CS_USER_AREA_INVALID_REQUEST", "专员区域映射请求不能为空");
        }
        Normalized normalized = normalizeRequest(
                request.userId(),
                request.areaCode(),
                request.taskCategory(),
                request.positionId(),
                request.type(),
                request.outsourceLitigaFlag(),
                request.odDaysStart(),
                request.odDaysEnd());
        CsUserAreaId id = new CsUserAreaId();
        id.setUserId(normalized.userId());
        id.setAreaCode(normalized.areaCode());
        id.setTaskCategory(normalized.taskCategory());
        id.setPositionId(normalized.positionId());
        id.setType(normalized.type());
        id.setOutsourceLitigaFlag(normalized.outsourceLitigaFlag());
        id.setOdDaysStart(normalized.odDaysStart());
        id.setOdDaysEnd(normalized.odDaysEnd());
        csUserAreaRepository.deleteById(id);
    }

    private CsUserAreaDto toDto(
            CsUserArea entity,
            Map<String, User> userMap,
            Map<String, Position> positionMap,
            Map<String, CityRegion> areaMap) {
        CsUserAreaId id = entity.getId();
        User user = userMap.get(id.getUserId());
        Position position = positionMap.get(id.getPositionId());
        CityRegion area = areaMap.get(id.getAreaCode());

        String userNameCn = user == null ? null : blankToNull(user.getUserNameCn());
        String userNameEn = user == null ? null : blankToNull(user.getUserNameEn());
        String positionNameCn = position == null ? null : blankToNull(position.getPositionName());
        String positionNameEn = position == null ? null : blankToNull(position.getPositionNameEn());
        String areaNameCn = area == null ? null : blankToNull(area.getRegionName());
        String areaNameEn = area == null ? null : blankToNull(area.getRegionNameEn());
        String[] taskCategoryLabel = TASK_CATEGORY_LABELS.getOrDefault(id.getTaskCategory(), new String[] {id.getTaskCategory(), id.getTaskCategory()});
        String[] typeLabel = TYPE_LABELS.getOrDefault(id.getType(), new String[] {id.getType(), id.getType()});
        String[] outsourceLabel = OUTSOURCE_FLAG_LABELS.getOrDefault(
                id.getOutsourceLitigaFlag(),
                new String[] {id.getOutsourceLitigaFlag(), id.getOutsourceLitigaFlag()});

        return new CsUserAreaDto(
                id.getUserId(),
                userNameCn,
                userNameEn,
                i18nOrFallback(userNameCn, userNameEn, id.getUserId()),
                id.getAreaCode(),
                areaNameCn,
                areaNameEn,
                i18nOrFallback(areaNameCn, areaNameEn, id.getAreaCode()),
                id.getTaskCategory(),
                i18nOrFallback(taskCategoryLabel[0], taskCategoryLabel[1], id.getTaskCategory()),
                id.getType(),
                i18nOrFallback(typeLabel[0], typeLabel[1], id.getType()),
                id.getPositionId(),
                positionNameCn,
                positionNameEn,
                i18nOrFallback(positionNameCn, positionNameEn, id.getPositionId()),
                id.getOutsourceLitigaFlag(),
                i18nOrFallback(outsourceLabel[0], outsourceLabel[1], id.getOutsourceLitigaFlag()),
                id.getOdDaysStart(),
                id.getOdDaysEnd());
    }

    private CsUserAreaOption toUserOption(String userId, User user) {
        String cn = user == null ? null : blankToNull(user.getUserNameCn());
        String en = user == null ? null : blankToNull(user.getUserNameEn());
        return new CsUserAreaOption(userId, cn, en, i18nOrFallback(cn, en, userId));
    }

    private CsUserAreaOption toPositionOption(Position position) {
        String id = blankToNull(position.getPositionId());
        String cn = blankToNull(position.getPositionName());
        String en = blankToNull(position.getPositionNameEn());
        return new CsUserAreaOption(id, cn, en, i18nOrFallback(cn, en, id));
    }

    private CsUserAreaOption toAreaOption(CityRegion area) {
        String id = blankToNull(area.getRegionCode());
        String cn = blankToNull(area.getRegionName());
        String en = blankToNull(area.getRegionNameEn());
        return new CsUserAreaOption(id, cn, en, i18nOrFallback(cn, en, id));
    }

    private CsUserAreaOption toStaticOption(String value, String[] labels) {
        String cn = labels[0];
        String en = labels[1];
        return new CsUserAreaOption(value, cn, en, i18nOrFallback(cn, en, value));
    }

    private Map<String, User> loadUsers(Set<String> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Map.of();
        }
        return userRepository.findAllById(userIds).stream()
                .filter(user -> StringUtils.hasText(user.getUserId()))
                .collect(Collectors.toMap(user -> user.getUserId().trim(), user -> user, (left, right) -> left, LinkedHashMap::new));
    }

    private Map<String, Position> loadPositions(Set<String> positionIds) {
        if (positionIds == null || positionIds.isEmpty()) {
            return Map.of();
        }
        return positionRepository.findAllById(positionIds).stream()
                .filter(position -> StringUtils.hasText(position.getPositionId()))
                .collect(Collectors.toMap(position -> position.getPositionId().trim(), position -> position, (left, right) -> left, LinkedHashMap::new));
    }

    private Map<String, CityRegion> loadAreas(Set<String> areaCodes) {
        if (areaCodes == null || areaCodes.isEmpty()) {
            return Map.of();
        }
        return cityRegionRepository.findAllById(areaCodes).stream()
                .filter(area -> StringUtils.hasText(area.getRegionCode()))
                .collect(Collectors.toMap(area -> area.getRegionCode().trim(), area -> area, (left, right) -> left, LinkedHashMap::new));
    }

    private Normalized normalizeRequest(
            String userId,
            String areaCode,
            String taskCategory,
            String positionId,
            String type,
            String outsourceLitigaFlag,
            Integer odDaysStart,
            Integer odDaysEnd) {
        Integer start = normalizeOdDays(odDaysStart, "逾期天数起始值不能为空");
        Integer end = normalizeOdDays(odDaysEnd, "逾期天数结束值不能为空");
        if (start >= end) {
            throw new WcsException("CS_USER_AREA_INVALID_RANGE", "逾期天数起始值必须小于结束值");
        }
        return new Normalized(
                requireText(userId, "用户不能为空"),
                requireText(areaCode, "区域不能为空"),
                normalizeTaskCategory(taskCategory),
                requireText(positionId, "岗位不能为空"),
                normalizeType(type),
                normalizeOutsourceLitigaFlag(outsourceLitigaFlag),
                start,
                end);
    }

    private String normalizeTaskCategory(String value) {
        String normalized = requireText(value, "专员类型不能为空").toUpperCase(Locale.ROOT);
        if (!TASK_CATEGORY_LABELS.containsKey(normalized)) {
            throw new WcsException("CS_USER_AREA_INVALID_TASK_CATEGORY", "专员类型不合法");
        }
        return normalized;
    }

    private String normalizeType(String value) {
        String normalized = requireText(value, "类型不能为空").toUpperCase(Locale.ROOT);
        if (!TYPE_LABELS.containsKey(normalized)) {
            throw new WcsException("CS_USER_AREA_INVALID_TYPE", "类型只能是 Y 或 N");
        }
        return normalized;
    }

    private String normalizeOutsourceLitigaFlag(String value) {
        String normalized = requireText(value, "外包诉讼标识不能为空").toUpperCase(Locale.ROOT);
        if (!OUTSOURCE_FLAG_LABELS.containsKey(normalized)) {
            throw new WcsException("CS_USER_AREA_INVALID_OUTSOURCE_FLAG", "外包诉讼标识不合法");
        }
        return normalized;
    }

    private Integer normalizeOdDays(Integer value, String message) {
        if (value == null) {
            throw new WcsException("CS_USER_AREA_INVALID_OD_DAYS", message);
        }
        if (value < 0) {
            throw new WcsException("CS_USER_AREA_INVALID_OD_DAYS", "逾期天数必须为非负整数");
        }
        return value;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("CS_USER_AREA_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String i18nOrFallback(String zhText, String enText, String fallback) {
        Locale locale = LocaleContextHolder.getLocale();
        String zh = blankToNull(zhText);
        String en = blankToNull(enText);
        if (Locale.US.equals(locale) && StringUtils.hasText(en)) {
            return en;
        }
        String preferred = StringUtils.hasText(zh) ? zh : en;
        return StringUtils.hasText(preferred) ? preferred : fallback;
    }

    private record Normalized(
            String userId,
            String areaCode,
            String taskCategory,
            String positionId,
            String type,
            String outsourceLitigaFlag,
            Integer odDaysStart,
            Integer odDaysEnd) {
    }
}
