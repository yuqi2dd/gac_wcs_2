package com.worldline.wcs.web.casemanager.mandatorycoll.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollBatchActionResult;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollBatchUpdateRequest;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollCreateQueryRequest;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollCreateRow;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollHistoryRow;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollManageQueryRequest;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollManageRow;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollStageOption;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollSubmitRequest;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class MandatoryCollService {

    private static final String DEFAULT_ORDER_FIELD = "contract.CONTRACT_ID";
    private static final Map<String, String> STAGE_LABELS = Map.of(
            "PC", "电催阶段",
            "CC", "实地阶段",
            "OC", "外包阶段",
            "LC", "诉讼阶段",
            "WO", "核销阶段");
    private static final Map<String, String> OPERATION_LABELS = Map.of(
            "C", "新增",
            "U", "修改",
            "O", "出催");

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public MandatoryCollService(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public List<MandatoryCollStageOption> stages() {
        return STAGE_LABELS.entrySet().stream()
                .map(entry -> new MandatoryCollStageOption(entry.getKey(), entry.getValue()))
                .toList();
    }

    @Transactional(readOnly = true)
    public PageInfo<MandatoryCollCreateRow> queryCreate(SearchCommonVO<MandatoryCollCreateQueryRequest> request) {
        int pageIndex = normalizePageIndex(request == null ? null : request.getPageIndex());
        int pageSize = normalizePageSize(request == null ? null : request.getPageSize());
        MandatoryCollCreateQueryRequest filters = request == null ? null : request.getFilters();
        MapSqlParameterSource params = new MapSqlParameterSource();
        String baseSql = buildCreateBaseSql(filters, params);
        long total = queryCount(baseSql, params);
        List<Map<String, Object>> rows = queryPage(baseSql, params, pageIndex, pageSize);
        Map<String, TaskViewTarget> viewTargets = loadViewTargets(rows);
        List<MandatoryCollCreateRow> list = rows.stream()
                .map(row -> toCreateRow(row, viewTargets.get(asString(row.get("CASEID")))))
                .toList();
        return PageInfo.of(pageIndex, pageSize, total, list);
    }

    @Transactional
    public MandatoryCollBatchActionResult submitCreate(String userId, String positionId, MandatoryCollSubmitRequest request) {
        requireHeader(userId, "X-User-Id 不能为空");
        requireHeader(positionId, "X-Position-Id 不能为空");
        String stageTag = requireStageTag(request == null ? null : request.stageTag());
        List<String> contractNos = normalizeContractNos(request == null ? null : request.contractNos());
        if (contractNos.isEmpty()) {
            throw new WcsException("MANDATORY_COLL_INVALID_REQUEST", "合同号列表不能为空");
        }

        List<Map<String, Object>> contractRows = jdbcTemplate.queryForList("""
                select CONTRACT_ID as contractId,
                       EXTERNAL_CONTRACT_NBR as contractNo
                  from CONTRACT
                 where EXTERNAL_CONTRACT_NBR in (:contractNos)
                """, new MapSqlParameterSource("contractNos", contractNos));
        if (contractRows.size() != contractNos.size()) {
            throw new WcsException("MANDATORY_COLL_INVALID_REQUEST", "部分合同不存在，无法执行强制入催");
        }

        Set<String> existing = new LinkedHashSet<>(jdbcTemplate.queryForList("""
                select CONTRACT_NO
                  from BD_MANDATORY_CONTRACT
                 where CONTRACT_NO in (:contractNos)
                """, new MapSqlParameterSource("contractNos", contractNos), String.class));
        if (!existing.isEmpty()) {
            throw new WcsException("MANDATORY_COLL_DUPLICATED", "以下合同已存在强制入催记录：" + String.join(",", existing));
        }

        LocalDateTime now = LocalDateTime.now();
        for (Map<String, Object> row : contractRows) {
            String contractNo = asString(row.get("CONTRACTNO"));
            String contractId = asString(row.get("CONTRACTID"));
            jdbcTemplate.update("""
                    insert into BD_MANDATORY_CONTRACT
                    (ID, CONTRACT_NO, CONTRACT_ID, STAGE_TAG, IN_TIME, UPDATE_USER, UPDATE_TIME)
                    values (:id, :contractNo, :contractId, :stageTag, :inTime, :updateUser, :updateTime)
                    """, new MapSqlParameterSource()
                    .addValue("id", uuidHex())
                    .addValue("contractNo", contractNo)
                    .addValue("contractId", contractId)
                    .addValue("stageTag", stageTag)
                    .addValue("inTime", Timestamp.valueOf(now))
                    .addValue("updateUser", userId)
                    .addValue("updateTime", Timestamp.valueOf(now)));
            insertOperation(contractId, contractNo, "C", stageTag, userId, now);
        }
        return new MandatoryCollBatchActionResult(contractNos.size(), 0, List.of());
    }

    @Transactional(readOnly = true)
    public PageInfo<MandatoryCollManageRow> queryManage(SearchCommonVO<MandatoryCollManageQueryRequest> request) {
        int pageIndex = normalizePageIndex(request == null ? null : request.getPageIndex());
        int pageSize = normalizePageSize(request == null ? null : request.getPageSize());
        MandatoryCollManageQueryRequest filters = request == null ? null : request.getFilters();
        MapSqlParameterSource params = new MapSqlParameterSource();
        String baseSql = buildManageBaseSql(filters, params);
        long total = queryCount(baseSql, params);
        List<Map<String, Object>> rows = queryPage(baseSql, params, pageIndex, pageSize);
        Map<String, TaskViewTarget> viewTargets = loadViewTargets(rows);
        List<MandatoryCollManageRow> list = rows.stream()
                .map(row -> toManageRow(row, viewTargets.get(asString(row.get("CASEID")))))
                .toList();
        return PageInfo.of(pageIndex, pageSize, total, list);
    }

    @Transactional
    public MandatoryCollBatchActionResult cancel(String userId, String positionId, MandatoryCollSubmitRequest request) {
        requireHeader(userId, "X-User-Id 不能为空");
        requireHeader(positionId, "X-Position-Id 不能为空");
        return changeMandatoryStatus(userId, request == null ? null : request.contractNos(), null, true);
    }

    @Transactional
    public MandatoryCollBatchActionResult updateStage(String userId, String positionId, MandatoryCollBatchUpdateRequest request) {
        requireHeader(userId, "X-User-Id 不能为空");
        requireHeader(positionId, "X-Position-Id 不能为空");
        String stageTag = requireStageTag(request == null ? null : request.stageTag());
        return changeMandatoryStatus(userId, request == null ? null : request.contractNos(), stageTag, false);
    }

    @Transactional(readOnly = true)
    public List<MandatoryCollHistoryRow> history(String contractNo) {
        String normalizedContractNo = requireText(contractNo, "contractNo 不能为空");
        return jdbcTemplate.queryForList("""
                select CONTRACT_NO as contractNo,
                       OP_TYPE as operationType,
                       TAG_CODE as tagCode,
                       OP_USER as operator,
                       to_char(OP_TIME, 'YYYY-MM-DD HH24:MI:SS') as operateTime
                  from BD_MANDATORY_OP
                 where CONTRACT_NO = :contractNo
                 order by OP_TIME desc nulls last, SEQ desc
                """, new MapSqlParameterSource("contractNo", normalizedContractNo)).stream()
                .map(row -> new MandatoryCollHistoryRow(
                        asString(row.get("CONTRACTNO")),
                        asString(row.get("OPERATIONTYPE")),
                        OPERATION_LABELS.getOrDefault(asString(row.get("OPERATIONTYPE")), asString(row.get("OPERATIONTYPE"))),
                        asString(row.get("TAGCODE")),
                        STAGE_LABELS.getOrDefault(asString(row.get("TAGCODE")), asString(row.get("TAGCODE"))),
                        asString(row.get("OPERATOR")),
                        asString(row.get("OPERATETIME"))))
                .toList();
    }

    private MandatoryCollBatchActionResult changeMandatoryStatus(
            String userId,
            List<String> requestContractNos,
            String stageTag,
            boolean cancelMode) {
        List<String> contractNos = normalizeContractNos(requestContractNos);
        if (contractNos.isEmpty()) {
            throw new WcsException("MANDATORY_COLL_INVALID_REQUEST", "合同号列表不能为空");
        }

        List<Map<String, Object>> records = jdbcTemplate.queryForList("""
                select CONTRACT_NO as contractNo,
                       CONTRACT_ID as contractId,
                       OUT_TAG as outTag,
                       IN_CASE as inCase
                  from BD_MANDATORY_CONTRACT
                 where CONTRACT_NO in (:contractNos)
                """, new MapSqlParameterSource("contractNos", contractNos));
        if (records.isEmpty()) {
            throw new WcsException("MANDATORY_COLL_NOT_FOUND", "未找到对应的强制入催记录");
        }

        LocalDateTime now = LocalDateTime.now();
        int successCount = 0;
        List<String> skipped = new ArrayList<>();
        for (Map<String, Object> record : records) {
            String contractNo = asString(record.get("CONTRACTNO"));
            String contractId = asString(record.get("CONTRACTID"));
            String outTag = asString(record.get("OUTTAG"));
            String inCase = asString(record.get("INCASE"));
            if (cancelMode) {
                if (Objects.equals("Y", outTag)) {
                    skipped.add(contractNo);
                    continue;
                }
                jdbcTemplate.update("""
                        update BD_MANDATORY_CONTRACT
                           set OUT_TAG = 'Y',
                               OUT_TIME = :outTime,
                               UPDATE_USER = :updateUser,
                               UPDATE_TIME = :updateTime
                         where CONTRACT_NO = :contractNo
                        """, new MapSqlParameterSource()
                        .addValue("outTime", Timestamp.valueOf(now))
                        .addValue("updateUser", userId)
                        .addValue("updateTime", Timestamp.valueOf(now))
                        .addValue("contractNo", contractNo));
                insertOperation(contractId, contractNo, "O", null, userId, now);
                successCount++;
            } else {
                if (Objects.equals("Y", outTag) || Objects.equals("Y", inCase)) {
                    skipped.add(contractNo);
                    continue;
                }
                jdbcTemplate.update("""
                        update BD_MANDATORY_CONTRACT
                           set STAGE_TAG = :stageTag,
                               UPDATE_USER = :updateUser,
                               UPDATE_TIME = :updateTime
                         where CONTRACT_NO = :contractNo
                        """, new MapSqlParameterSource()
                        .addValue("stageTag", stageTag)
                        .addValue("updateUser", userId)
                        .addValue("updateTime", Timestamp.valueOf(now))
                        .addValue("contractNo", contractNo));
                insertOperation(contractId, contractNo, "U", stageTag, userId, now);
                successCount++;
            }
        }
        return new MandatoryCollBatchActionResult(successCount, skipped.size(), skipped);
    }

    private void insertOperation(String contractId, String contractNo, String opType, String tagCode, String userId, LocalDateTime now) {
        jdbcTemplate.update("""
                insert into BD_MANDATORY_OP
                (SEQ, CONTRACT_ID, CONTRACT_NO, OP_TYPE, TAG_CODE, OP_USER, OP_TIME)
                values (:seq, :contractId, :contractNo, :opType, :tagCode, :opUser, :opTime)
                """, new MapSqlParameterSource()
                .addValue("seq", uuidHex())
                .addValue("contractId", contractId)
                .addValue("contractNo", contractNo)
                .addValue("opType", opType)
                .addValue("tagCode", tagCode)
                .addValue("opUser", userId)
                .addValue("opTime", Timestamp.valueOf(now)));
    }

    private String buildCreateBaseSql(MandatoryCollCreateQueryRequest filters, MapSqlParameterSource params) {
        StringBuilder sql = new StringBuilder("""
                select distinct contract.CONTRACT_ID as contractId,
                                contract.EXTERNAL_CONTRACT_NBR as contractNo,
                                bp.BUSINESS_PARTNER_NME as businessPartnerName,
                                status.REQUEST_STATUS_DSC as requestStatusDesc,
                                product.FINANCIAL_PRODUCT_NME as financialProductName,
                                case_sum.CASE_ID as caseId
                  from CONTRACT contract
                  join CONTRACT_BP contract_bp
                    on contract_bp.CONTRACT_ID = contract.CONTRACT_ID
                   and contract_bp.ROLE_CDE = '00003'
                  join BP_MAIN bp
                    on bp.BUSINESS_PARTNER_ID = contract_bp.BUSINESS_PARTNER_ID
                  join FINANCIAL_PRODUCT product
                    on product.FINANCIAL_PRODUCT_ID = contract.FINANCIAL_PRODUCT_ID
                  join REQUEST_STATUS_CODE status
                    on status.REQUEST_STATUS_CDE = contract.REQUEST_STATUS_CDE
             left join CM_CASE_SUM case_sum
                    on case_sum.CONTRACT_ID = contract.CONTRACT_ID
             left join BP_PHONE phone
                    on phone.BUSINESS_PARTNER_ID = bp.BUSINESS_PARTNER_ID
             left join BP_INDIVIDUAL individual
                    on individual.BUSINESS_PARTNER_ID = bp.BUSINESS_PARTNER_ID
             left join ID_CARD_TYPE id_card_type
                    on id_card_type.ID_CARD_CDE = individual.ID_TYPE_CDE
             left join CONTRACT_ASSET contract_asset
                    on contract_asset.CONTRACT_ID = contract.CONTRACT_ID
             left join VEHICLE_INFORMATION vehicle
                    on vehicle.ASSET_ID = contract_asset.ASSET_ID
                 where contract.OVERDUE_DD = 0
                   and (case_sum.DISPLAY_FLAG is null or case_sum.DISPLAY_FLAG <> 'Y')
                   and not exists (
                        select 1
                          from BD_MANDATORY_CONTRACT mandatory_contract
                         where mandatory_contract.CONTRACT_ID = contract.CONTRACT_ID
                   )
                """);
        if (filters != null) {
            addTextCondition(sql, params, "contract.EXTERNAL_CONTRACT_NBR", "contractNo", filters.getContractNo(), filters.getContractNoOperator());
            addTextCondition(sql, params, "contract.PROPOSAL_NBR", "proposalNo", filters.getProposalNo(), filters.getProposalNoOperator());
            addTextCondition(sql, params, "bp.BUSINESS_PARTNER_NME", "customerName", filters.getCustomerName(), filters.getCustomerNameOperator());
            addTextCondition(sql, params, "phone.PHONE_NBR", "phoneNo", filters.getPhoneNo(), filters.getPhoneNoOperator());
            addEqualCondition(sql, params, "id_card_type.ID_CARD_CDE", "idType", filters.getIdType());
            addTextCondition(sql, params, "individual.NID_NBR", "idNumber", filters.getIdNumber(), filters.getIdNumberOperator());
            addTextCondition(sql, params, "vehicle.VEHICLE_REGISTRATION_NBR", "plateNumber", filters.getPlateNumber(), filters.getPlateNumberOperator());
            addEqualCondition(sql, params, "contract.CITY_CDE", "cityCode", filters.getCityCode());
            addRequestStatusCondition(sql, params, filters.getRequestStatusCode(), filters.getRequestStatusOperator());
        }
        String orderSort = normalizeSort(filters == null ? null : filters.getOrderSort());
        sql.append(" order by ").append(DEFAULT_ORDER_FIELD).append(' ').append(orderSort);
        return sql.toString();
    }

    private String buildManageBaseSql(MandatoryCollManageQueryRequest filters, MapSqlParameterSource params) {
        StringBuilder sql = new StringBuilder("""
                select distinct contract.EXTERNAL_CONTRACT_NBR as contractNo,
                                contract.CONTRACT_ID as contractId,
                                bp.BUSINESS_PARTNER_NME as businessPartnerName,
                                status.REQUEST_STATUS_DSC as requestStatusDesc,
                                product.FINANCIAL_PRODUCT_NME as financialProductName,
                                mandatory_contract.STAGE_TAG as stageTag,
                                mandatory_contract.OUT_TAG as outTag,
                                mandatory_contract.IN_CASE as inCase,
                                to_char(mandatory_contract.IN_TIME, 'YYYY-MM-DD HH24:MI:SS') as inTime,
                                to_char(mandatory_contract.UPDATE_TIME, 'YYYY-MM-DD HH24:MI:SS') as updateTime,
                                mandatory_contract.UPDATE_USER as updateUser,
                                case_sum.CASE_ID as caseId
                  from BD_MANDATORY_CONTRACT mandatory_contract
                  join CONTRACT contract
                    on contract.EXTERNAL_CONTRACT_NBR = mandatory_contract.CONTRACT_NO
                  join CONTRACT_BP contract_bp
                    on contract_bp.CONTRACT_ID = contract.CONTRACT_ID
                   and contract_bp.ROLE_CDE = '00003'
                  join BP_MAIN bp
                    on bp.BUSINESS_PARTNER_ID = contract_bp.BUSINESS_PARTNER_ID
                  join FINANCIAL_PRODUCT product
                    on product.FINANCIAL_PRODUCT_ID = contract.FINANCIAL_PRODUCT_ID
                  join REQUEST_STATUS_CODE status
                    on status.REQUEST_STATUS_CDE = contract.REQUEST_STATUS_CDE
             left join CM_CASE_SUM case_sum
                    on case_sum.CONTRACT_ID = contract.CONTRACT_ID
                 where 1 = 1
                """);
        if (filters != null) {
            addEqualCondition(sql, params, "mandatory_contract.CONTRACT_NO", "contractNo", filters.getContractNo());
            addEqualCondition(sql, params, "mandatory_contract.STAGE_TAG", "stageTag", filters.getStageTag());
            String isOut = trimToNull(filters.getIsOut());
            if (Objects.equals("Y", isOut)) {
                sql.append(" and mandatory_contract.OUT_TAG = 'Y' ");
            } else if (Objects.equals("N", isOut)) {
                sql.append(" and mandatory_contract.OUT_TAG is null ");
            }
            String inCase = trimToNull(filters.getInCase());
            if (Objects.equals("Y", inCase)) {
                sql.append(" and mandatory_contract.IN_CASE = 'Y' ");
            } else if (Objects.equals("N", inCase)) {
                sql.append(" and mandatory_contract.IN_CASE is null ");
            }
        }
        sql.append(" order by mandatory_contract.UPDATE_TIME desc nulls last, mandatory_contract.CONTRACT_NO asc ");
        return sql.toString();
    }

    private void addRequestStatusCondition(
            StringBuilder sql,
            MapSqlParameterSource params,
            String requestStatusCode,
            String operator) {
        String normalizedValue = trimToNull(requestStatusCode);
        if (normalizedValue == null) {
            return;
        }
        String normalizedOperator = normalizeOperator(operator, Set.of("=", ">"));
        sql.append(" and contract.REQUEST_STATUS_CDE ").append(normalizedOperator).append(" :requestStatusCode ");
        params.addValue("requestStatusCode", normalizedValue);
    }

    private void addTextCondition(
            StringBuilder sql,
            MapSqlParameterSource params,
            String column,
            String paramPrefix,
            String value,
            String operator) {
        String normalizedValue = trimToNull(value);
        if (normalizedValue == null) {
            return;
        }
        String normalizedOperator = normalizeOperator(operator, Set.of("=", "like", "in"));
        switch (normalizedOperator) {
            case "=" -> {
                sql.append(" and ").append(column).append(" = :").append(paramPrefix).append(' ');
                params.addValue(paramPrefix, normalizedValue);
            }
            case "like" -> {
                sql.append(" and ").append(column).append(" like :").append(paramPrefix).append(' ');
                params.addValue(paramPrefix, "%" + normalizedValue + "%");
            }
            case "in" -> {
                List<String> values = splitInValues(normalizedValue);
                sql.append(" and ").append(column).append(" in (:").append(paramPrefix).append("List) ");
                params.addValue(paramPrefix + "List", values);
            }
            default -> throw new WcsException("MANDATORY_COLL_INVALID_OPERATOR", "不支持的查询操作符：" + normalizedOperator);
        }
    }

    private void addEqualCondition(
            StringBuilder sql,
            MapSqlParameterSource params,
            String column,
            String paramPrefix,
            String value) {
        String normalizedValue = trimToNull(value);
        if (normalizedValue == null) {
            return;
        }
        sql.append(" and ").append(column).append(" = :").append(paramPrefix).append(' ');
        params.addValue(paramPrefix, normalizedValue);
    }

    private long queryCount(String baseSql, MapSqlParameterSource params) {
        Long total = jdbcTemplate.queryForObject("select count(1) from (" + baseSql + ")", params, Long.class);
        return total == null ? 0 : total;
    }

    private List<Map<String, Object>> queryPage(String baseSql, MapSqlParameterSource params, int pageIndex, int pageSize) {
        int startRow = (pageIndex - 1) * pageSize;
        int endRow = startRow + pageSize;
        MapSqlParameterSource pageParams = new MapSqlParameterSource(params.getValues())
                .addValue("startRow", startRow)
                .addValue("endRow", endRow);
        String sql = """
                select * from (
                    select inner_query.*, rownum as rn
                      from (
                """ + baseSql + """
                      ) inner_query
                     where rownum <= :endRow
                )
                where rn > :startRow
                """;
        return jdbcTemplate.queryForList(sql, pageParams);
    }

    private Map<String, TaskViewTarget> loadViewTargets(List<Map<String, Object>> rows) {
        List<String> caseIds = rows.stream()
                .map(row -> asString(row.get("CASEID")))
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (caseIds.isEmpty()) {
            return Map.of();
        }
        List<Map<String, Object>> taskRows = jdbcTemplate.queryForList("""
                select task.CASE_ID as caseId,
                       task.TASK_ID as viewTaskId,
                       task.TASK_CATEGORY_ID as viewTaskCategoryId,
                       case when task.USER_ID is null then 'GROUP' else 'USER' end as viewType,
                       row_number() over (
                           partition by task.CASE_ID
                           order by nvl(task.LAST_UPDATE_TIME, task.CREATE_TIME) desc, task.TASK_ID desc
                       ) as rn
                  from TH_RU_TASK task
                 where task.CASE_ID in (:caseIds)
                   and task.CLOSED_TIME is null
                   and (task.IS_ENTRUSTMENT is null or task.IS_ENTRUSTMENT = 'N')
                """, new MapSqlParameterSource("caseIds", caseIds));
        Map<String, TaskViewTarget> result = new LinkedHashMap<>();
        for (Map<String, Object> taskRow : taskRows) {
            String caseId = asString(taskRow.get("CASEID"));
            if (caseId == null || result.containsKey(caseId) || !Objects.equals("1", asString(taskRow.get("RN")))) {
                continue;
            }
            String taskId = asString(taskRow.get("VIEWTASKID"));
            if (taskId == null) {
                continue;
            }
            result.put(caseId, new TaskViewTarget(taskId, asString(taskRow.get("VIEWTASKCATEGORYID")), asString(taskRow.get("VIEWTYPE"))));
        }
        return result;
    }

    private MandatoryCollCreateRow toCreateRow(Map<String, Object> row, TaskViewTarget viewTarget) {
        return new MandatoryCollCreateRow(
                asString(row.get("CONTRACTID")),
                asString(row.get("CONTRACTNO")),
                asString(row.get("BUSINESSPARTNERNAME")),
                asString(row.get("REQUESTSTATUSDESC")),
                asString(row.get("FINANCIALPRODUCTNAME")),
                viewTarget == null ? null : viewTarget.taskId(),
                viewTarget == null ? null : viewTarget.taskCategoryId(),
                viewTarget == null ? null : viewTarget.type(),
                viewTarget != null && StringUtils.hasText(viewTarget.taskId()));
    }

    private MandatoryCollManageRow toManageRow(Map<String, Object> row, TaskViewTarget viewTarget) {
        return new MandatoryCollManageRow(
                asString(row.get("CONTRACTID")),
                asString(row.get("CONTRACTNO")),
                asString(row.get("BUSINESSPARTNERNAME")),
                asString(row.get("REQUESTSTATUSDESC")),
                asString(row.get("FINANCIALPRODUCTNAME")),
                asString(row.get("STAGETAG")),
                asString(row.get("OUTTAG")),
                asString(row.get("INCASE")),
                asString(row.get("INTIME")),
                asString(row.get("UPDATETIME")),
                asString(row.get("UPDATEUSER")),
                viewTarget == null ? null : viewTarget.taskId(),
                viewTarget == null ? null : viewTarget.taskCategoryId(),
                viewTarget == null ? null : viewTarget.type(),
                viewTarget != null && StringUtils.hasText(viewTarget.taskId()));
    }

    private List<String> normalizeContractNos(List<String> contractNos) {
        if (contractNos == null) {
            return List.of();
        }
        return contractNos.stream()
                .map(this::trimToNull)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private String requireStageTag(String stageTag) {
        String normalized = requireText(stageTag, "入催阶段不能为空");
        if (!STAGE_LABELS.containsKey(normalized)) {
            throw new WcsException("MANDATORY_COLL_INVALID_STAGE", "无效的入催阶段：" + normalized);
        }
        return normalized;
    }

    private String requireHeader(String value, String message) {
        return requireText(value, message);
    }

    private String requireText(String value, String message) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            throw new WcsException("MANDATORY_COLL_INVALID_REQUEST", message);
        }
        return normalized;
    }

    private String normalizeOperator(String operator, Set<String> supported) {
        String normalized = trimToNull(operator);
        if (normalized == null) {
            return supported.contains("=") ? "=" : supported.iterator().next();
        }
        String lowerCase = normalized.toLowerCase(Locale.ROOT);
        if (!supported.contains(lowerCase) && !supported.contains(normalized)) {
            throw new WcsException("MANDATORY_COLL_INVALID_OPERATOR", "不支持的查询操作符：" + operator);
        }
        return supported.contains(lowerCase) ? lowerCase : normalized;
    }

    private String normalizeSort(String orderSort) {
        String normalized = trimToNull(orderSort);
        if (normalized == null) {
            return "ASC";
        }
        String upper = normalized.toUpperCase(Locale.ROOT);
        return Objects.equals("D", upper) || Objects.equals("DESC", upper) ? "DESC" : "ASC";
    }

    private List<String> splitInValues(String raw) {
        String[] tokens = raw.split("[,;\\r\\n]+");
        List<String> values = new ArrayList<>();
        for (String token : tokens) {
            String normalized = trimToNull(token);
            if (normalized != null) {
                values.add(normalized);
            }
        }
        if (values.isEmpty()) {
            throw new WcsException("MANDATORY_COLL_INVALID_REQUEST", "IN 查询值不能为空");
        }
        return values;
    }

    private int normalizePageIndex(Integer pageIndex) {
        return pageIndex == null || pageIndex < 1 ? 1 : pageIndex;
    }

    private int normalizePageSize(Integer pageSize) {
        return pageSize == null || pageSize < 1 ? 10 : pageSize;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String asString(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Collection<?> collection) {
            List<String> parts = new ArrayList<>();
            for (Object item : collection) {
                if (item != null) {
                    parts.add(String.valueOf(item));
                }
            }
            return parts.isEmpty() ? null : String.join(",", parts);
        }
        return trimToNull(String.valueOf(value));
    }

    private String uuidHex() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private record TaskViewTarget(String taskId, String taskCategoryId, String type) {
    }
}
