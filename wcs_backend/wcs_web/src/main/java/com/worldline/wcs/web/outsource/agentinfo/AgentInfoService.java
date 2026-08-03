package com.worldline.wcs.web.outsource.agentinfo;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.jpa.agentrate.AgentInfo;
import com.worldline.wcs.base.jpa.agentrate.AgentInfoRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.outsource.agentinfo.dto.AgentInfoDtos.AgentInfoDto;
import com.worldline.wcs.web.outsource.agentinfo.dto.AgentInfoDtos.AgentInfoOptionsResponse;
import com.worldline.wcs.web.outsource.agentinfo.dto.AgentInfoDtos.AgentInfoQueryRequest;
import com.worldline.wcs.web.outsource.agentinfo.dto.AgentInfoDtos.AgentInfoQueryResponse;
import com.worldline.wcs.web.outsource.agentinfo.dto.AgentInfoDtos.AgentInfoSaveRequest;
import com.worldline.wcs.web.outsource.agentinfo.dto.AgentInfoDtos.OptionItem;
import com.worldline.wcs.web.outsource.agentinfo.dto.AgentInfoDtos.PositionCheckResponse;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import java.io.ByteArrayOutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 外包公司信息管理业务服务：分页查询、CRUD、岗位唯一性校验、合作状态校验与 Excel 导出。
 */
@Service
public class AgentInfoService {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final String DATE_PATTERN = "yyyy-MM-dd";
    private static final Set<String> ALLOWED_ORDER_FIELDS =
            Set.of("agentName", "partnerEndDate", "agentType", "partnerShip", "isKey");
    private static final Set<String> ACTIVE_PARTNER_SHIPS = Set.of("合作中正常派案", "合作中但暂停派案");
    private static final String TERMINATED_PARTNER_SHIP = "已终止合作";
    private static final String[] EXPORT_TITLES = {
            "外包公司ID", "外包公司名称", "简称", "外包类型", "外包岗位", "合同起始日期", "合同结束日期", "合作状态",
            "区域", "省份", "城市", "联系电话", "联系人", "负责人", "负责人电话", "目前AFC合作伙伴", "优势区域",
            "擅长", "是否有其他AFC推荐", "其他AFC评价", "备注"
    };

    private final AgentInfoRepository agentInfoRepository;
    private final EnumLoader enumLoader;

    public AgentInfoService(AgentInfoRepository agentInfoRepository, EnumLoader enumLoader) {
        this.agentInfoRepository = agentInfoRepository;
        this.enumLoader = enumLoader;
    }

    /**
     * 分页查询外包公司列表；支持名称模糊、终止日期区间、类型/状态/关键外包筛选与白名单排序。
     */
    @Transactional(readOnly = true)
    public AgentInfoQueryResponse query(AgentInfoQueryRequest request) {
        AgentInfoQueryRequest safe = request == null
                ? new AgentInfoQueryRequest(null, null, null, null, null, null, null, null, null, null, null)
                : request;
        int pageNo = safe.page() == null || safe.page() < 1 ? 1 : safe.page();
        int pageSize = safe.size() == null || safe.size() < 1 ? DEFAULT_PAGE_SIZE : safe.size();
        Map<String, String> positionNames = loadPositionNameMap();
        Page<AgentInfo> result = agentInfoRepository.findAll(
                buildSpec(safe),
                PageRequest.of(pageNo - 1, pageSize, resolveSort(safe.orderField(), safe.orderSort())));
        List<AgentInfoDto> list = result.getContent().stream()
                .map(entity -> toDto(entity, positionNames))
                .toList();
        return new AgentInfoQueryResponse(list, result.getTotalElements(), pageNo, pageSize);
    }

    /**
     * 返回表单下拉选项；若传入 agentId 则附带回填记录（编辑前置）。
     */
    @Transactional(readOnly = true)
    public AgentInfoOptionsResponse options(String agentId) {
        AgentInfoDto record = null;
        if (StringUtils.hasText(agentId)) {
            record = toDto(findRequired(agentId.trim()), loadPositionNameMap());
        }
        List<OptionItem> agents = agentInfoRepository.findAll(Sort.by(Sort.Order.asc("agentName"))).stream()
                .map(entity -> new OptionItem(
                        entity.getAgentId(),
                        defaultText(entity.getAgentName(), entity.getAgentId())))
                .toList();
        return new AgentInfoOptionsResponse(
                agents,
                toOptions(enumLoader.loadByName("agentType")),
                toOptions(enumLoader.loadByName("partnerShipStatus")),
                toOptions(enumLoader.loadByName("YesOrNo")),
                toOptions(enumLoader.loadByName("agentPosition")),
                record);
    }

    /**
     * 按主键查看详情。
     */
    @Transactional(readOnly = true)
    public AgentInfoDto detail(String agentId) {
        return toDto(findRequired(agentId), loadPositionNameMap());
    }

    /**
     * 检查外包岗位是否已被其他公司占用。
     *
     * @param positionId 待绑定岗位
     * @param agentId    编辑时传入当前公司，新增时为空
     */
    @Transactional(readOnly = true)
    public PositionCheckResponse checkPosition(String positionId, String agentId) {
        String normalizedPosition = requireText(positionId, "外包岗位不能为空");
        List<AgentInfo> conflicts;
        if (StringUtils.hasText(agentId)) {
            conflicts = agentInfoRepository.findByPositionIdAndAgentIdNot(normalizedPosition, agentId.trim());
        } else {
            conflicts = agentInfoRepository.findByPositionId(normalizedPosition);
        }
        if (conflicts.isEmpty()) {
            return new PositionCheckResponse(true, null);
        }
        return new PositionCheckResponse(false, blankToNull(conflicts.get(0).getAgentName()));
    }

    /**
     * 新增外包公司；校验主键唯一、岗位唯一、合同日期与合作状态一致性。
     */
    @Transactional
    public void create(AgentInfoSaveRequest request) {
        String agentId = requireText(request == null ? null : request.agentId(), "外包公司ID不能为空");
        if (agentId.length() != 10) {
            throw new WcsException("AGENT_INFO_INVALID_ID", "外包公司ID必须为10位");
        }
        if (agentInfoRepository.existsById(agentId)) {
            throw new WcsException("AGENT_INFO_EXISTS", "外包公司已存在：" + agentId);
        }
        AgentInfo entity = new AgentInfo();
        entity.setAgentId(agentId);
        applyFields(entity, request, true);
        agentInfoRepository.save(entity);
    }

    /**
     * 更新外包公司；主键不可变，其余字段按请求覆盖。
     */
    @Transactional
    public void update(String agentId, AgentInfoSaveRequest request) {
        AgentInfo entity = findRequired(agentId);
        applyFields(entity, request, false);
        agentInfoRepository.save(entity);
    }

    /**
     * 按主键删除外包公司。
     */
    @Transactional
    public void delete(String agentId) {
        AgentInfo entity = findRequired(agentId);
        agentInfoRepository.delete(entity);
    }

    /**
     * 按当前筛选条件导出全部匹配记录为 xls（不分页）。
     */
    @Transactional(readOnly = true)
    public ExportResult export(AgentInfoQueryRequest request) {
        AgentInfoQueryRequest safe = request == null
                ? new AgentInfoQueryRequest(null, null, null, null, null, null, null, null, null, null, null)
                : request;
        List<AgentInfo> rows = agentInfoRepository.findAll(
                buildSpec(safe),
                resolveSort(safe.orderField(), safe.orderSort()));
        Map<String, String> positionNames = loadPositionNameMap();
        byte[] content = buildExcel(rows, positionNames);
        String fileName = "agentList_" + formatDate(new Date()) + ".xls";
        return new ExportResult(fileName, content);
    }

    private void applyFields(AgentInfo entity, AgentInfoSaveRequest request, boolean creating) {
        if (request == null) {
            throw new WcsException("AGENT_INFO_INVALID_REQUEST", "请求不能为空");
        }
        String agentName = requireText(request.agentName(), "外包公司名称不能为空");
        String shortName = requireText(request.shortName(), "简称不能为空");
        if (shortName.length() > 8) {
            throw new WcsException("AGENT_INFO_INVALID_SHORT_NAME", "简称不能超过8位");
        }
        String agentType = requireText(request.agentType(), "外包类型不能为空");
        String positionId = requireText(request.positionId(), "请选择外包岗位");
        String partnerShip = requireText(request.partnerShip(), "合作状态不能为空");
        String isKey = requireText(request.isKey(), "是否关键外包不能为空");
        String city = requireText(request.city(), "城市不能为空");
        Date startDate = parseRequiredDate(request.partnerStartDate(), "合作起始日期不能为空");
        Date endDate = parseRequiredDate(request.partnerEndDate(), "合作终止日期不能为空");
        validatePartnerDates(startDate, endDate, partnerShip);
        // 岗位全局唯一：同一外包岗位只能绑定一家公司
        PositionCheckResponse positionCheck = checkPosition(positionId, creating ? null : entity.getAgentId());
        if (!positionCheck.available()) {
            throw new WcsException(
                    "AGENT_INFO_POSITION_USED",
                    "外包岗位已被外包公司'" + defaultText(positionCheck.agentName(), "") + "'使用");
        }

        entity.setAgentName(agentName);
        entity.setShortName(shortName);
        entity.setAgentType(agentType);
        entity.setPositionId(positionId);
        entity.setPartnerShip(partnerShip);
        entity.setIsKey(isKey);
        entity.setPartnerStartDate(startDate);
        entity.setPartnerEndDate(endDate);
        entity.setArea(blankToNull(request.area()));
        entity.setState(blankToNull(request.state()));
        entity.setCity(city);
        entity.setPhone(blankToNull(request.phone()));
        entity.setContactPerson(blankToNull(request.contactPerson()));
        entity.setDirector(blankToNull(request.director()));
        entity.setDirectorPhone(blankToNull(request.directorPhone()));
        entity.setCurrentPartner(blankToNull(request.currentPartner()));
        entity.setAdvantageRegional(blankToNull(request.advantageRegional()));
        entity.setSkilled(blankToNull(request.skilled()));
        entity.setIsIntroducer(blankToNull(request.isIntroducer()));
        entity.setEvaluate(blankToNull(request.evaluate()));
        entity.setRemark(blankToNull(request.remark()));
    }

    /**
     * 对齐旧页面逻辑：起始日期不得晚于终止日期；合同期内仅允许“合作中*”状态，到期后必须为“已终止合作”。
     */
    private void validatePartnerDates(Date startDate, Date endDate, String partnerShip) {
        if (startDate.after(endDate)) {
            throw new WcsException("AGENT_INFO_INVALID_DATE", "有效起始日期必须小于或等于有效终止日期，请重新填写！");
        }
        long now = System.currentTimeMillis();
        long start = startDate.getTime();
        long end = endOfDay(endDate).getTime();
        boolean inContract = start <= now && now <= end;
        boolean afterContract = now > end;
        if ((inContract && !ACTIVE_PARTNER_SHIPS.contains(partnerShip))
                || (afterContract && !TERMINATED_PARTNER_SHIP.equals(partnerShip))) {
            throw new WcsException("AGENT_INFO_INVALID_PARTNER_SHIP", "合作状态与合同开始结束日期不符，请重新填写！");
        }
    }

    private Specification<AgentInfo> buildSpec(AgentInfoQueryRequest filter) {
        return (root, query, cb) -> {
            Predicate predicate = cb.conjunction();
            if (StringUtils.hasText(filter.agentId())) {
                predicate = cb.and(predicate, cb.equal(root.get("agentId"), filter.agentId().trim()));
            } else if (StringUtils.hasText(filter.agentName())) {
                predicate = cb.and(
                        predicate,
                        cb.like(cb.lower(root.get("agentName")), "%" + filter.agentName().trim().toLowerCase(Locale.ROOT) + "%"));
            }
            // 日期区间在参数侧解析，避免对列使用 to_char
            Date from = parseOptionalDate(filter.partnerEndDateFrom());
            if (from != null) {
                predicate = cb.and(predicate, cb.greaterThanOrEqualTo(root.get("partnerEndDate"), from));
            }
            Date to = parseOptionalDate(filter.partnerEndDateTo());
            if (to != null) {
                predicate = cb.and(predicate, cb.lessThanOrEqualTo(root.get("partnerEndDate"), to));
            }
            predicate = addEquals(predicate, cb, root.get("agentType"), filter.agentType());
            predicate = addEquals(predicate, cb, root.get("partnerShip"), filter.partnerShip());
            predicate = addEquals(predicate, cb, root.get("isKey"), filter.isKey());
            return predicate;
        };
    }

    private Predicate addEquals(Predicate predicate, CriteriaBuilder cb, Path<String> path, String value) {
        if (!StringUtils.hasText(value)) {
            return predicate;
        }
        return cb.and(predicate, cb.equal(path, value.trim()));
    }

    private Sort resolveSort(String orderField, String orderSort) {
        String field = StringUtils.hasText(orderField) ? orderField.trim() : "";
        // 前端可能传列名大写（与旧 JSP 一致），统一映射到实体属性
        String property = switch (field.toUpperCase(Locale.ROOT)) {
            case "AGENT_NAME", "AGENTNAME" -> "agentName";
            case "PARTNER_END_DATE", "PARTNERENDDATE" -> "partnerEndDate";
            case "AGENT_TYPE", "AGENTTYPE" -> "agentType";
            case "PARTNER_SHIP", "PARTNERSHIP" -> "partnerShip";
            case "IS_KEY", "ISKEY" -> "isKey";
            default -> null;
        };
        if (property == null || !ALLOWED_ORDER_FIELDS.contains(property)) {
            return Sort.by(Sort.Order.asc("agentId"));
        }
        boolean desc = "DESC".equalsIgnoreCase(orderSort);
        return Sort.by(desc ? Sort.Order.desc(property) : Sort.Order.asc(property));
    }

    private AgentInfo findRequired(String agentId) {
        String normalized = requireText(agentId, "外包公司ID不能为空");
        return agentInfoRepository.findById(normalized)
                .orElseThrow(() -> new WcsException("AGENT_INFO_NOT_FOUND", "外包公司不存在：" + normalized));
    }

    private AgentInfoDto toDto(AgentInfo entity, Map<String, String> positionNames) {
        String positionId = blankToNull(entity.getPositionId());
        return new AgentInfoDto(
                blankToNull(entity.getAgentId()),
                blankToNull(entity.getAgentName()),
                blankToNull(entity.getShortName()),
                blankToNull(entity.getIsKey()),
                blankToNull(entity.getAgentType()),
                positionId,
                positionId == null ? null : positionNames.getOrDefault(positionId, positionId),
                blankToNull(entity.getPartnerShip()),
                formatDate(entity.getPartnerStartDate()),
                formatDate(entity.getPartnerEndDate()),
                blankToNull(entity.getArea()),
                blankToNull(entity.getState()),
                blankToNull(entity.getCity()),
                blankToNull(entity.getPhone()),
                blankToNull(entity.getContactPerson()),
                blankToNull(entity.getDirector()),
                blankToNull(entity.getDirectorPhone()),
                blankToNull(entity.getCurrentPartner()),
                blankToNull(entity.getAdvantageRegional()),
                blankToNull(entity.getSkilled()),
                blankToNull(entity.getIsIntroducer()),
                blankToNull(entity.getEvaluate()),
                blankToNull(entity.getRemark()));
    }

    private Map<String, String> loadPositionNameMap() {
        Map<String, String> map = new LinkedHashMap<>();
        for (OptionItem item : toOptions(enumLoader.loadByName("agentPosition"))) {
            if (StringUtils.hasText(item.value())) {
                map.put(item.value(), defaultText(item.label(), item.value()));
            }
        }
        return map;
    }

    private List<OptionItem> toOptions(EnumLoader.EnumData enumData) {
        if (enumData == null || enumData.getData() == null) {
            return List.of();
        }
        return enumData.getData().stream()
                .map(item -> new OptionItem(blankToNull(item.id()), blankToNull(item.value())))
                .toList();
    }

    private byte[] buildExcel(List<AgentInfo> rows, Map<String, String> positionNames) {
        try (Workbook workbook = new HSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("外包公司信息管理报表");
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            CellStyle titleStyle = workbook.createCellStyle();
            titleStyle.setFont(titleFont);

            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("外包公司信息管理报表");
            titleCell.setCellStyle(titleStyle);

            Row headerRow = sheet.createRow(1);
            for (int i = 0; i < EXPORT_TITLES.length; i++) {
                headerRow.createCell(i).setCellValue(EXPORT_TITLES[i]);
            }

            int rowIndex = 2;
            for (AgentInfo entity : rows) {
                Row contentRow = sheet.createRow(rowIndex++);
                String[] values = {
                        defaultText(entity.getAgentId(), ""),
                        defaultText(entity.getAgentName(), ""),
                        defaultText(entity.getShortName(), ""),
                        defaultText(entity.getAgentType(), ""),
                        defaultText(
                                positionNames.getOrDefault(
                                        defaultText(entity.getPositionId(), ""),
                                        defaultText(entity.getPositionId(), "")),
                                ""),
                        formatDate(entity.getPartnerStartDate()),
                        formatDate(entity.getPartnerEndDate()),
                        defaultText(entity.getPartnerShip(), ""),
                        defaultText(entity.getArea(), ""),
                        defaultText(entity.getState(), ""),
                        defaultText(entity.getCity(), ""),
                        defaultText(entity.getPhone(), ""),
                        defaultText(entity.getContactPerson(), ""),
                        defaultText(entity.getDirector(), ""),
                        defaultText(entity.getDirectorPhone(), ""),
                        defaultText(entity.getCurrentPartner(), ""),
                        defaultText(entity.getAdvantageRegional(), ""),
                        defaultText(entity.getSkilled(), ""),
                        defaultText(entity.getIsIntroducer(), ""),
                        defaultText(entity.getEvaluate(), ""),
                        defaultText(entity.getRemark(), "")
                };
                for (int i = 0; i < values.length; i++) {
                    contentRow.createCell(i).setCellValue(values[i] == null ? "" : values[i]);
                }
            }
            workbook.write(output);
            return output.toByteArray();
        } catch (Exception ex) {
            throw new WcsException("AGENT_INFO_EXPORT_FAILED", "导出外包公司信息失败：" + ex.getMessage());
        }
    }

    private Date parseRequiredDate(String value, String message) {
        Date parsed = parseOptionalDate(value);
        if (parsed == null) {
            throw new WcsException("AGENT_INFO_INVALID_DATE", message);
        }
        return parsed;
    }

    private Date parseOptionalDate(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            SimpleDateFormat format = new SimpleDateFormat(DATE_PATTERN);
            format.setLenient(false);
            return format.parse(value.trim());
        } catch (ParseException ex) {
            throw new WcsException("AGENT_INFO_INVALID_DATE", "日期格式必须为 yyyy-MM-dd");
        }
    }

    private String formatDate(Date value) {
        if (value == null) {
            return null;
        }
        return new SimpleDateFormat(DATE_PATTERN).format(value);
    }

    private Date endOfDay(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTime();
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("AGENT_INFO_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String defaultText(String value, String fallback) {
        return StringUtils.hasText(value) ? value : fallback;
    }

    /** Excel 导出结果：文件名与二进制内容。 */
    public record ExportResult(String fileName, byte[] content) {
    }
}
