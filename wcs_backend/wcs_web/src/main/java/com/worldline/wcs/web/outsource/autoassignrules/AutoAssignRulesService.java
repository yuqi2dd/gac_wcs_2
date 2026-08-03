package com.worldline.wcs.web.outsource.autoassignrules;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.jpa.outautoassign.OutAutoAssignConf;
import com.worldline.wcs.base.jpa.outautoassign.OutAutoAssignConfRepository;
import com.worldline.wcs.base.jpa.outautoassign.OutAutoAssignOca;
import com.worldline.wcs.base.jpa.outautoassign.OutAutoAssignOcaId;
import com.worldline.wcs.base.jpa.outautoassign.OutAutoAssignOcaRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.security.UserContext;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OcaCreateRequest;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OcaDeleteRequest;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OcaDto;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OcaPreAddResponse;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OcaUpdateRequest;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OptionItem;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OptionsResponse;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OverlapCheckRequest;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OverlapCheckResponse;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.RuleDto;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.RuleSaveRequest;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 外包自动派案规则与 OCA 子表维护服务。
 * <p>负责规则 CRUD、逾期区间重叠校验、以及规则下外包公司权重明细维护。</p>
 */
@Service
public class AutoAssignRulesService {

    private static final String STATUS_ACTIVE = "1";
    private static final String OVERLAP_MESSAGE = "逾期阶段与现存规则有重叠，请重新设置";
    private static final String DATE_PATTERN = "yyyy-MM-dd";
    private static final String OUT_TYPE_ENUM = "outTypeList";

    private static final List<OptionItem> WEIGHT_CONDITIONS = List.of(
            new OptionItem("HAND_TYPE", "手别"),
            new OptionItem("RISK_LEVEL", "风险等级"),
            new OptionItem("OUTSRC_AMT", "逾期阶段内外包金额总数"),
            new OptionItem("OUTSRC_CNT", "逾期阶段内外包合同总数"));

    private static final List<OptionItem> WEIGHT_SCOPES = List.of(
            new OptionItem("CURRENT_MONTH", "当月存量"), new OptionItem("CURRENT_DAY", "当日存量"));

    private final OutAutoAssignConfRepository confRepository;
    private final OutAutoAssignOcaRepository ocaRepository;
    private final EnumLoader enumLoader;

    public AutoAssignRulesService(
            OutAutoAssignConfRepository confRepository,
            OutAutoAssignOcaRepository ocaRepository,
            EnumLoader enumLoader) {
        this.confRepository = confRepository;
        this.ocaRepository = ocaRepository;
        this.enumLoader = enumLoader;
    }

    /**
     * 查询全部自动派案规则，按逾期天数始升序。
     *
     * @return 规则列表
     */
    @Transactional(readOnly = true)
    public List<RuleDto> query() {
        Map<String, String> placTypeLabels = placTypeLabelMap();
        Map<String, String> weightConditionLabels = toLabelMap(WEIGHT_CONDITIONS);
        Map<String, String> weightScopeLabels = toLabelMap(WEIGHT_SCOPES);
        return confRepository.findAll(Sort.by(Sort.Order.asc("overdueDdStart"))).stream()
                .map(entity -> toRuleDto(entity, placTypeLabels, weightConditionLabels, weightScopeLabels))
                .toList();
    }

    /**
     * 返回规则表单下拉选项。
     *
     * @return 外包方式、权重条件、权重口径选项
     */
    @Transactional(readOnly = true)
    public OptionsResponse options() {
        List<OptionItem> placTypes = enumLoader.loadByName(OUT_TYPE_ENUM).getData().stream()
                .map(entry -> new OptionItem(entry.id(), entry.value()))
                .toList();
        return new OptionsResponse(placTypes, WEIGHT_CONDITIONS, WEIGHT_SCOPES);
    }

    /**
     * 查询单条规则详情。
     *
     * @param id 规则编号
     * @return 规则详情
     */
    @Transactional(readOnly = true)
    public RuleDto detail(String id) {
        OutAutoAssignConf entity = requireConf(id);
        return toRuleDto(entity, placTypeLabelMap(), toLabelMap(WEIGHT_CONDITIONS), toLabelMap(WEIGHT_SCOPES));
    }

    /**
     * 检查逾期区间是否与已启用规则重叠。
     *
     * @param request 区间与可选排除 ID
     * @return 是否通过及提示文案
     */
    @Transactional(readOnly = true)
    public OverlapCheckResponse checkOverdueOverlap(OverlapCheckRequest request) {
        if (request == null) {
            throw new WcsException("AUTO_ASSIGN_RULE_INVALID", "重叠检查请求不能为空");
        }
        Integer start = requireNonNegative(request.overdueDdStart(), "逾期天数始");
        Integer end = requireNonNegative(request.overdueDdEnd(), "逾期天数止");
        if (start > end) {
            throw new WcsException("AUTO_ASSIGN_RULE_INVALID", "逾期天数始不能大于逾期天数止");
        }
        long count;
        if (StringUtils.hasText(request.id())) {
            count = confRepository.countActiveOverlapExcludingId(request.id().trim(), start, end);
        } else {
            count = confRepository.countActiveOverlap(start, end);
        }
        if (count > 0) {
            return new OverlapCheckResponse(false, OVERLAP_MESSAGE);
        }
        return new OverlapCheckResponse(true, "Y");
    }

    /**
     * 新增自动派案规则。
     *
     * @param request 规则字段
     */
    @Transactional
    public void create(RuleSaveRequest request) {
        ValidatedRuleFields fields = validateAndNormalize(request, null);
        Date now = new Date();
        String userId = UserContext.currentUserIdOrSystem();
        OutAutoAssignConf entity = new OutAutoAssignConf();
        entity.setId(requireText(confRepository.nextId(), "规则编号生成失败"));
        fillConf(entity, fields);
        entity.setStatus(STATUS_ACTIVE);
        entity.setCreateBy(userId);
        entity.setCreateTime(now);
        entity.setUpdateBy(userId);
        entity.setUpdateTime(now);
        confRepository.save(entity);
    }

    /**
     * 更新自动派案规则。
     *
     * @param id 规则编号
     * @param request 规则字段
     */
    @Transactional
    public void update(String id, RuleSaveRequest request) {
        OutAutoAssignConf entity = requireConf(id);
        ValidatedRuleFields fields = validateAndNormalize(request, entity.getId());
        fillConf(entity, fields);
        entity.setUpdateBy(UserContext.currentUserIdOrSystem());
        entity.setUpdateTime(new Date());
        confRepository.save(entity);
    }

    /**
     * 删除规则，并级联删除其 OCA 明细。
     *
     * @param id 规则编号
     */
    @Transactional
    public void delete(String id) {
        OutAutoAssignConf entity = requireConf(id);
        // 先清子表，避免规则删除后残留 OCA 配置
        ocaRepository.deleteByRuleId(entity.getId());
        confRepository.delete(entity);
    }

    /**
     * 查询规则下 OCA 明细列表。
     *
     * @param ruleId 规则编号
     * @return OCA 列表
     */
    @Transactional(readOnly = true)
    public List<OcaDto> queryOca(String ruleId) {
        requireConf(ruleId);
        return ocaRepository.findOcaRowsByRuleId(ruleId.trim()).stream().map(this::toOcaDto).toList();
    }

    /**
     * OCA 新增预处理：返回尚未配置到当前规则的外包公司岗位。
     *
     * @param ruleId 规则编号
     * @return 可选公司岗位列表
     */
    @Transactional(readOnly = true)
    public OcaPreAddResponse preAddOca(String ruleId) {
        String normalizedRuleId = requireText(ruleId, "规则编号不能为空");
        requireConf(normalizedRuleId);
        List<OptionItem> agents = ocaRepository.findAvailableAgentsForRule(normalizedRuleId).stream()
                .map(row -> {
                    String agentId = stringValue(row[0]);
                    String agentName = stringValue(row[1]);
                    String positionId = stringValue(row[2]);
                    String label = agentId + " - " + defaultText(agentName, agentId) + " | " + positionId;
                    return new OptionItem(agentId + "|" + positionId, label);
                })
                .toList();
        return new OcaPreAddResponse(normalizedRuleId, agents);
    }

    /**
     * 新增 OCA 明细。
     *
     * @param ruleId 规则编号
     * @param request 公司、岗位与权重
     */
    @Transactional
    public void createOca(String ruleId, OcaCreateRequest request) {
        String normalizedRuleId = requireText(ruleId, "规则编号不能为空");
        requireConf(normalizedRuleId);
        if (request == null) {
            throw new WcsException("AUTO_ASSIGN_OCA_INVALID", "OCA 请求不能为空");
        }
        String agentId = requireText(request.agentId(), "OCA公司不能为空");
        String positionId = requireText(request.positionId(), "岗位不能为空");
        Integer weight = requirePositive(request.weight(), "权重必须为正整数");

        OutAutoAssignOcaId ocaId = new OutAutoAssignOcaId();
        ocaId.setRuleId(normalizedRuleId);
        ocaId.setAgentId(agentId);
        ocaId.setPositionId(positionId);
        if (ocaRepository.existsById(ocaId)) {
            throw new WcsException("AUTO_ASSIGN_OCA_DUPLICATED", "该OCA公司岗位已配置");
        }

        Date now = new Date();
        String userId = UserContext.currentUserIdOrSystem();
        OutAutoAssignOca oca = new OutAutoAssignOca();
        oca.setRuleId(normalizedRuleId);
        oca.setAgentId(agentId);
        oca.setPositionId(positionId);
        oca.setWeight(weight);
        oca.setCreateBy(userId);
        oca.setCreateTime(now);
        oca.setUpdateBy(userId);
        oca.setUpdateTime(now);
        ocaRepository.save(oca);
    }

    /**
     * 更新 OCA 权重。
     *
     * @param ruleId 规则编号
     * @param request 公司、岗位与新权重
     */
    @Transactional
    public void updateOca(String ruleId, OcaUpdateRequest request) {
        String normalizedRuleId = requireText(ruleId, "规则编号不能为空");
        if (request == null) {
            throw new WcsException("AUTO_ASSIGN_OCA_INVALID", "OCA 请求不能为空");
        }
        OutAutoAssignOca oca = requireOca(normalizedRuleId, request.agentId(), request.positionId());
        oca.setWeight(requirePositive(request.weight(), "权重必须为正整数"));
        oca.setUpdateBy(UserContext.currentUserIdOrSystem());
        oca.setUpdateTime(new Date());
        ocaRepository.save(oca);
    }

    /**
     * 删除 OCA 明细。
     *
     * @param ruleId 规则编号
     * @param request 公司与岗位
     */
    @Transactional
    public void deleteOca(String ruleId, OcaDeleteRequest request) {
        String normalizedRuleId = requireText(ruleId, "规则编号不能为空");
        if (request == null) {
            throw new WcsException("AUTO_ASSIGN_OCA_INVALID", "OCA 删除请求不能为空");
        }
        OutAutoAssignOca oca = requireOca(normalizedRuleId, request.agentId(), request.positionId());
        ocaRepository.delete(oca);
    }

    private ValidatedRuleFields validateAndNormalize(RuleSaveRequest request, String currentId) {
        if (request == null) {
            throw new WcsException("AUTO_ASSIGN_RULE_INVALID", "规则请求不能为空");
        }
        Integer overdueDdStart = requireNonNegative(request.overdueDdStart(), "逾期天数始");
        Integer overdueDdEnd = requireNonNegative(request.overdueDdEnd(), "逾期天数止");
        if (overdueDdStart > overdueDdEnd) {
            throw new WcsException("AUTO_ASSIGN_RULE_INVALID", "逾期天数始不能大于逾期天数止");
        }
        String placType = requireText(request.placType(), "外包方式不能为空");
        String weightCondition = requireText(request.weightCondition(), "权重条件不能为空");
        String weightScope = requireText(request.weightScope(), "权重口径不能为空");
        Integer assignFrequency = requirePositive(request.assignFrequency(), "派案频次必须为正整数");
        Date returnDate = parseReturnDate(request.returnDate());

        // 保存前再次校验重叠，避免绕过前端检查
        long overlapCount = StringUtils.hasText(currentId)
                ? confRepository.countActiveOverlapExcludingId(currentId, overdueDdStart, overdueDdEnd)
                : confRepository.countActiveOverlap(overdueDdStart, overdueDdEnd);
        if (overlapCount > 0) {
            throw new WcsException("AUTO_ASSIGN_RULE_OVERLAP", OVERLAP_MESSAGE);
        }

        return new ValidatedRuleFields(
                overdueDdStart, overdueDdEnd, placType, weightCondition, weightScope, returnDate, assignFrequency);
    }

    private void fillConf(OutAutoAssignConf entity, ValidatedRuleFields fields) {
        entity.setOverdueDdStart(fields.overdueDdStart());
        entity.setOverdueDdEnd(fields.overdueDdEnd());
        entity.setPlacType(fields.placType());
        entity.setWeightCondition(fields.weightCondition());
        entity.setWeightScope(fields.weightScope());
        entity.setReturnDate(fields.returnDate());
        entity.setAssignFrequency(fields.assignFrequency());
    }

    private OutAutoAssignConf requireConf(String id) {
        String normalizedId = requireText(id, "规则编号不能为空");
        return confRepository
                .findById(normalizedId)
                .orElseThrow(() -> new WcsException("AUTO_ASSIGN_RULE_NOT_FOUND", "自动派案规则不存在：" + normalizedId));
    }

    private OutAutoAssignOca requireOca(String ruleId, String agentId, String positionId) {
        OutAutoAssignOcaId ocaId = new OutAutoAssignOcaId();
        ocaId.setRuleId(ruleId);
        ocaId.setAgentId(requireText(agentId, "OCA公司不能为空"));
        ocaId.setPositionId(requireText(positionId, "岗位不能为空"));
        return ocaRepository
                .findById(ocaId)
                .orElseThrow(() -> new WcsException("AUTO_ASSIGN_OCA_NOT_FOUND", "OCA配置不存在"));
    }

    private RuleDto toRuleDto(
            OutAutoAssignConf entity,
            Map<String, String> placTypeLabels,
            Map<String, String> weightConditionLabels,
            Map<String, String> weightScopeLabels) {
        String placType = blankToNull(entity.getPlacType());
        String weightCondition = blankToNull(entity.getWeightCondition());
        String weightScope = blankToNull(entity.getWeightScope());
        return new RuleDto(
                blankToNull(entity.getId()),
                entity.getOverdueDdStart(),
                entity.getOverdueDdEnd(),
                placType,
                labelOrRaw(placTypeLabels, placType),
                weightCondition,
                labelOrRaw(weightConditionLabels, weightCondition),
                weightScope,
                labelOrRaw(weightScopeLabels, weightScope),
                formatDate(entity.getReturnDate()),
                entity.getAssignFrequency(),
                blankToNull(entity.getStatus()));
    }

    private OcaDto toOcaDto(Object[] row) {
        return new OcaDto(
                stringValue(row[0]),
                stringValue(row[1]),
                stringValue(row[3]),
                stringValue(row[2]),
                row[4] == null ? null : Integer.valueOf(row[4].toString()));
    }

    private Map<String, String> placTypeLabelMap() {
        return enumLoader.loadByName(OUT_TYPE_ENUM).getData().stream()
                .collect(Collectors.toMap(EnumLoader.EnumEntry::id, EnumLoader.EnumEntry::value, (a, b) -> a, LinkedHashMap::new));
    }

    private Map<String, String> toLabelMap(List<OptionItem> options) {
        return options.stream()
                .collect(Collectors.toMap(OptionItem::value, OptionItem::label, (a, b) -> a, LinkedHashMap::new));
    }

    private Date parseReturnDate(String returnDate) {
        if (!StringUtils.hasText(returnDate)) {
            return null;
        }
        Date parsed;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DATE_PATTERN);
            sdf.setLenient(false);
            parsed = sdf.parse(returnDate.trim());
        } catch (ParseException ex) {
            throw new WcsException("AUTO_ASSIGN_RULE_INVALID", "退案日期格式不正确");
        }
        // 退案日期必须大于当天，与旧页面日期控件 minDate 一致
        Date tomorrow = startOfDay(addDays(new Date(), 1));
        if (parsed.before(tomorrow)) {
            throw new WcsException("AUTO_ASSIGN_RULE_INVALID", "退案日期必须大于当前日期");
        }
        return parsed;
    }

    private Integer requireNonNegative(Integer value, String fieldName) {
        if (value == null || value < 0) {
            throw new WcsException("AUTO_ASSIGN_RULE_INVALID", fieldName + "必须为非负整数");
        }
        return value;
    }

    private Integer requirePositive(Integer value, String message) {
        if (value == null || value <= 0) {
            throw new WcsException("AUTO_ASSIGN_RULE_INVALID", message);
        }
        return value;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("AUTO_ASSIGN_RULE_INVALID", message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String stringValue(Object value) {
        return value == null ? null : value.toString();
    }

    private String defaultText(String value, String fallback) {
        return StringUtils.hasText(value) ? value.trim() : fallback;
    }

    private String labelOrRaw(Map<String, String> labels, String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return labels.getOrDefault(value, value);
    }

    private String formatDate(Date date) {
        if (date == null) {
            return null;
        }
        return new SimpleDateFormat(DATE_PATTERN).format(date);
    }

    private Date startOfDay(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    private Date addDays(Date date, int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, days);
        return calendar.getTime();
    }

    private record ValidatedRuleFields(
            Integer overdueDdStart,
            Integer overdueDdEnd,
            String placType,
            String weightCondition,
            String weightScope,
            Date returnDate,
            Integer assignFrequency) {
    }
}
