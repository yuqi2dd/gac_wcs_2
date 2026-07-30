package com.worldline.wcs.web.collectionquery.tasks.service;

import com.worldline.wcs.base.jpa.categoryposition.CategoryPositionRepository;
import com.worldline.wcs.base.jpa.categoryposition.TaskCategoryPosition;
import com.worldline.wcs.base.jpa.memo.CaseMemo;
import com.worldline.wcs.base.jpa.memo.CaseMemoRepository;
import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.jpa.system.Position;
import com.worldline.wcs.base.jpa.system.PositionRepository;
import com.worldline.wcs.base.jpa.system.User;
import com.worldline.wcs.base.jpa.system.UserPosition;
import com.worldline.wcs.base.jpa.system.UserPositionRepository;
import com.worldline.wcs.base.jpa.system.UserRepository;
import com.worldline.wcs.base.jpa.task.RuTask;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategory;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategoryRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.collectionquery.tasks.dto.TaskQueryDtos.TaskCustomerExportRequest;
import com.worldline.wcs.web.collectionquery.tasks.dto.TaskQueryDtos.TaskParallelFailureRow;
import com.worldline.wcs.web.collectionquery.tasks.dto.TaskQueryDtos.TaskParallelOptionsResponse;
import com.worldline.wcs.web.collectionquery.tasks.dto.TaskQueryDtos.TaskParallelRequest;
import com.worldline.wcs.web.collectionquery.tasks.dto.TaskQueryDtos.TaskParallelResponse;
import com.worldline.wcs.web.collectionquery.tasks.dto.TaskQueryDtos.TaskQueryOption;
import com.worldline.wcs.web.collectionquery.tasks.dto.TaskQueryDtos.TaskQueryOptionsResponse;
import com.worldline.wcs.web.collectionquery.tasks.dto.TaskQueryDtos.TaskQueryRequest;
import com.worldline.wcs.web.collectionquery.tasks.dto.TaskQueryDtos.TaskQueryResponse;
import com.worldline.wcs.web.collectionquery.tasks.dto.TaskQueryDtos.TaskQueryRow;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 催收任务查询菜单的后端服务。
 * 查询、导出和批量并行都集中在这里，避免旧菜单的 SQL 语义散落到多个类。
 */
@Service
public class TaskQueryService {

    private static final int EXPORT_LIMIT = 10_000;

    private static final String STAGE_PHONE = "PHONE_COLL";
    private static final String STAGE_FIELD = "FIELD_COLL";
    private static final String STAGE_LITIGATION = "LITIG_COLL";
    private static final String STAGE_OUTSOURCE = "OUTSR_COLL";
    private static final String STAGE_REPAIR = "INF_REPAIR";

    private static final String CATEGORY_PRE_OUTSOURCE = "PRE_OUTSOC";
    private static final String CATEGORY_PRE_LITIGATION = "PRE_LITIGA";
    private static final String CATEGORY_FIELD = "CFV_FIELD";
    private static final String CATEGORY_CONTROLLER = "CTRL_FIELD";
    private static final String CATEGORY_SKIP_TRACE = "SKIP_TRACE";

    private static final Map<String, String> ORDER_FIELD_MAP = Map.ofEntries(
            Map.entry("stateNme", "cc.STATE_NME"),
            Map.entry("cityNme", "cc.CITY_NME"),
            Map.entry("overdueDD", "cc.OVERDUE_DD"),
            Map.entry("businessPartnerName", "cc.BUSINESS_PARTNER_NME"),
            Map.entry("taskCategoryName", "task.TASK_CATEGORY_NAME"),
            Map.entry("dealerNme", "cc.DEALER_NME"),
            Map.entry("odPricipalAmt", "cc.RESIDE_DUE_PRINCIPAL_AMT"),
            Map.entry("residueTotalAmt", "cc.RESIDUAL_TOTAL_AMT"),
            Map.entry("appointDate", "task.APPOINT_DATE"),
            Map.entry("lastCollectionTime", "cc.LAST_COLLECTION_TIME"),
            Map.entry("contractNo", "cc.CONTRACT_NO"),
            Map.entry("financedAmt", "cc.FINANCED_AMT"));

    private static final List<TaskQueryOption> STAGE_OPTIONS = List.of(
            new TaskQueryOption(STAGE_PHONE, "电催阶段", "Phone Collection"),
            new TaskQueryOption(STAGE_FIELD, "实地阶段", "Field Collection"),
            new TaskQueryOption(STAGE_OUTSOURCE, "外包阶段", "Outsource Collection"),
            new TaskQueryOption(STAGE_LITIGATION, "诉讼阶段", "Litigation Collection"),
            new TaskQueryOption(STAGE_REPAIR, "信息修复阶段", "Information Repair"));

    private static final DateTimeFormatter EXPORT_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final CurrentRequestContextService currentRequestContextService;
    private final TaskCategoryRepository taskCategoryRepository;
    private final CategoryPositionRepository categoryPositionRepository;
    private final PositionRepository positionRepository;
    private final UserPositionRepository userPositionRepository;
    private final UserRepository userRepository;
    private final RuTaskRepository ruTaskRepository;
    private final CaseMemoRepository caseMemoRepository;
    private final EnumLoader enumLoader;

    public TaskQueryService(
            NamedParameterJdbcTemplate jdbcTemplate,
            CurrentRequestContextService currentRequestContextService,
            TaskCategoryRepository taskCategoryRepository,
            CategoryPositionRepository categoryPositionRepository,
            PositionRepository positionRepository,
            UserPositionRepository userPositionRepository,
            UserRepository userRepository,
            RuTaskRepository ruTaskRepository,
            CaseMemoRepository caseMemoRepository,
            EnumLoader enumLoader) {
        this.jdbcTemplate = jdbcTemplate;
        this.currentRequestContextService = currentRequestContextService;
        this.taskCategoryRepository = taskCategoryRepository;
        this.categoryPositionRepository = categoryPositionRepository;
        this.positionRepository = positionRepository;
        this.userPositionRepository = userPositionRepository;
        this.userRepository = userRepository;
        this.ruTaskRepository = ruTaskRepository;
        this.caseMemoRepository = caseMemoRepository;
        this.enumLoader = enumLoader;
    }

    /**
     * 按旧菜单查询条件分页返回任务列表。
     */
    @Transactional(readOnly = true)
    public TaskQueryResponse query(TaskQueryRequest request) {
        String userId = currentRequestContextService.currentUserId();
        String positionId = currentRequestContextService.currentPositionId();
        TaskQueryRequest payload = request == null ? new TaskQueryRequest() : request;
        int page = payload.getPage() == null || payload.getPage() < 1 ? 1 : payload.getPage();
        int size = payload.getSize() == null || payload.getSize() < 1 ? 20 : payload.getSize();
        QueryParts parts = buildQueryParts(payload, userId, positionId);
        long total = queryCount(parts.baseSql(), parts.params());
        List<TaskQueryRow> list = queryPage(parts.baseSql(), parts.orderBy(), parts.params(), page, size);
        return new TaskQueryResponse(list, total, page, size);
    }

    /**
     * 提供查询页与批量并行弹窗所需的显式字典。
     */
    @Transactional(readOnly = true)
    public TaskQueryOptionsResponse options() {
        Map<String, List<TaskQueryOption>> options = new LinkedHashMap<>();
        options.put("taskCategories", toTaskQueryOptions(enumLoader.loadByName("taskTypeName")));
        options.put("regions", toTaskQueryOptions(enumLoader.loadByName("cityRegionList")));
        options.put("requestStatusCde", toTaskQueryOptions(enumLoader.loadByName("requestStatusCde")));
        options.put("etStatuses", toTaskQueryOptions(enumLoader.loadByName("tfStatusList")));
        options.put("restructureStatuses", toTaskQueryOptions(enumLoader.loadByName("tfStatusList")));
        options.put("ptpResults", toTaskQueryOptions(enumLoader.loadByName("ptpResult")));
        options.put("yesOrNo", toTaskQueryOptions(enumLoader.loadByName("YesOrNo")));
        options.put("orderFields", ORDER_FIELD_MAP.keySet().stream()
                .map(value -> new TaskQueryOption(value, value, value))
                .toList());
        options.put("parallelStages", STAGE_OPTIONS);
        return new TaskQueryOptionsResponse(options);
    }

    /**
     * 导出当前筛选结果的 CSV。
     */
    @Transactional(readOnly = true)
    public byte[] export(TaskQueryRequest request) {
        String userId = currentRequestContextService.currentUserId();
        String positionId = currentRequestContextService.currentPositionId();
        TaskQueryRequest payload = request == null ? new TaskQueryRequest() : request;
        QueryParts parts = buildQueryParts(payload, userId, positionId);
        List<TaskQueryRow> rows = queryPage(parts.baseSql(), parts.orderBy(), parts.params(), 1, EXPORT_LIMIT);
        StringBuilder csv = new StringBuilder();
        appendCsvLine(csv, List.of(
                "借款人", "合同号", "省份", "城市", "逾期天数", "贷款金额", "未偿本金", "剩余金额",
                "车型", "首付比例", "职业类型", "经销商", "产品", "约会时间", "PTP标识", "最近行动代码",
                "最近行动时间", "任务队列名称", "任务状态", "收车状态", "外包标识", "ABS标识", "核销标识"));
        for (TaskQueryRow row : rows) {
            appendCsvLine(csv, List.of(
                    value(row.businessPartnerName()),
                    value(row.contractNo()),
                    value(row.stateNme()),
                    value(row.cityNme()),
                    value(row.overdueDD()),
                    value(row.financedAmt()),
                    value(row.odPricipalAmt()),
                    value(row.residueTotalAmt()),
                    value(row.assetModelDsc()),
                    value(row.cashDepositPct()),
                    value(row.occupationDsc()),
                    value(row.dealerNme()),
                    value(row.financialProductNme()),
                    value(row.appointDate()),
                    value(row.ptpResult()),
                    value(row.lastCollectionCode()),
                    value(row.lastCollectionTime()),
                    value(row.taskCategoryName()),
                    value(row.status()),
                    value(row.repossStatus()),
                    value(row.outsourceFlag()),
                    value(row.absFlag()),
                    value(row.writeOffFlag())));
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    /**
     * 生成客户资料导出文件。单选返回 docx，多选返回 zip。
     */
    @Transactional(readOnly = true)
    public BinaryFilePayload customerExport(TaskCustomerExportRequest request) {
        List<String> contractNos = request == null || request.contractNos() == null
                ? List.of()
                : request.contractNos().stream()
                        .map(this::blankToNull)
                        .filter(Objects::nonNull)
                        .distinct()
                        .toList();
        if (contractNos.isEmpty()) {
            throw new WcsException("TASK_QUERY_CUSTOMER_EXPORT_EMPTY", "请先选择需要导出的合同");
        }

        List<CustomerExportSnapshot> snapshots = loadCustomerExportSnapshots(contractNos);
        if (snapshots.isEmpty()) {
            throw new WcsException("TASK_QUERY_CUSTOMER_EXPORT_NOT_FOUND", "未找到可导出的客户资料");
        }

        if (snapshots.size() == 1) {
            CustomerExportSnapshot snapshot = snapshots.get(0);
            return new BinaryFilePayload(
                    sanitizeFileName(snapshot.contractNo()) + ".docx",
                    MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
                    buildCustomerDoc(snapshot));
        }

        return new BinaryFilePayload(
                "customer-info-" + EXPORT_TIME_FORMAT.format(LocalDateTime.now()) + ".zip",
                MediaType.APPLICATION_OCTET_STREAM,
                buildCustomerZip(snapshots));
    }

    /**
     * 查询批量并行催收弹窗的候选项。
     */
    @Transactional(readOnly = true)
    public TaskParallelOptionsResponse parallelOptions(
            String stage,
            String targetTaskCategoryId,
            String targetPositionId) {
        currentRequestContextService.current();
        String selectedStage = blankToNull(stage);
        if (selectedStage == null) {
            selectedStage = STAGE_PHONE;
        }
        List<TaskQueryOption> categories = loadParallelCategoryOptions(selectedStage);
        String selectedTaskCategoryId = blankToNull(targetTaskCategoryId);
        if (selectedTaskCategoryId == null && !categories.isEmpty()) {
            selectedTaskCategoryId = categories.get(0).value();
        }
        List<TaskQueryOption> positions = loadPositionOptions(selectedTaskCategoryId);
        String selectedPositionId = blankToNull(targetPositionId);
        if (selectedPositionId == null && !positions.isEmpty()) {
            selectedPositionId = positions.get(0).value();
        }
        List<TaskQueryOption> users = loadUserOptions(selectedTaskCategoryId, selectedPositionId);
        return new TaskParallelOptionsResponse(
                STAGE_OPTIONS,
                selectedStage,
                categories,
                selectedTaskCategoryId,
                positions,
                selectedPositionId,
                users);
    }

    /**
     * 批量发起并行催收任务，并返回失败明细供前端直接展示。
     */
    @Transactional
    public TaskParallelResponse parallel(TaskParallelRequest request) {
        String operator = currentRequestContextService.currentUserId();
        List<String> taskIds = request == null || request.getTaskIds() == null
                ? List.of()
                : request.getTaskIds().stream()
                        .map(this::blankToNull)
                        .filter(Objects::nonNull)
                        .distinct()
                        .toList();
        if (taskIds.isEmpty()) {
            throw new WcsException("TASK_QUERY_PARALLEL_EMPTY", "请先选择需要并行的任务");
        }

        String targetTaskCategoryId = requireText(request.getTargetTaskCategoryId(), "目标任务队列不能为空");
        String targetPositionId = requireText(request.getTargetPositionId(), "目标岗位不能为空");
        String memo = blankToNull(request.getMemo());
        TaskCategory targetCategory = taskCategoryRepository.findById(targetTaskCategoryId)
                .orElseThrow(() -> new WcsException("TASK_QUERY_PARALLEL_CATEGORY_NOT_FOUND", "目标任务队列不存在"));
        String targetUserId = blankToNull(request.getTargetUserId());
        if (!"GROUP".equalsIgnoreCase(blankToNull(targetCategory.getAssignMethod())) && targetUserId == null) {
            throw new WcsException("TASK_QUERY_PARALLEL_USER_REQUIRED", "当前目标队列必须选择处理人");
        }
        if ("GROUP".equalsIgnoreCase(blankToNull(targetCategory.getAssignMethod()))) {
            targetUserId = null;
        }

        List<TaskParallelFailureRow> failures = new ArrayList<>();
        int successCount = 0;
        for (String taskId : taskIds) {
            TaskSnapshot task = loadTaskSnapshot(taskId);
            String existingQueueName = findExistingParallelQueue(task.caseId(), blankToNull(targetCategory.getCaseTypeId()));
            if (existingQueueName != null) {
                failures.add(new TaskParallelFailureRow(
                        task.contractNo(),
                        task.cityNme(),
                        existingQueueName,
                        "案件已存在相同阶段的未关闭任务"));
                continue;
            }

            createParallelTask(task, targetCategory, targetPositionId, targetUserId, operator);
            saveParallelMemo(task.caseId(), memo, operator);
            saveParallelRecord(task, targetCategory, targetPositionId, targetUserId, operator, memo);
            successCount++;
        }

        return new TaskParallelResponse(successCount, failures.size(), failures);
    }

    /**
     * 二进制导出文件统一通过这个轻量对象在 Controller 与 Service 之间传递。
     */
    public record BinaryFilePayload(String fileName, MediaType mediaType, byte[] content) {
    }

    private QueryParts buildQueryParts(TaskQueryRequest request, String userId, String positionId) {
        boolean csUser = isCsUser(positionId);
        StringBuilder sql = new StringBuilder("""
                select task.TASK_ID as taskId,
                       cc.CASE_ID as caseId,
                       to_char(cc.CONTRACT_ID) as contractId,
                       cc.STATE_NME as stateNme,
                       cc.CITY_NME as cityNme,
                       to_char(cc.OVERDUE_DD) as overdueDD,
                       cc.BUSINESS_PARTNER_NME as businessPartnerName,
                       to_char(cc.FINANCED_AMT) as financedAmt,
                       to_char(cc.RESIDE_DUE_PRINCIPAL_AMT) as odPricipalAmt,
                       to_char(cc.RESIDUAL_TOTAL_AMT) as residueTotalAmt,
                       cc.DEALER_NME as dealerNme,
                       cc.FINANCIAL_PRODUCT_NME as financialProductNme,
                       cc.ASSET_MODEL_DSC as assetModelDsc,
                       to_char(cc.CASH_DEPOSIT_PCT) as cashDepositPct,
                       cc.CONTRACT_NO as contractNo,
                       to_char(task.APPOINT_DATE, 'YYYY-MM-DD HH24:MI:SS') as appointDate,
                       cc.LAST_COLLECTION_CODE as lastCollectionCode,
                       to_char(cc.LAST_COLLECTION_TIME, 'YYYY-MM-DD HH24:MI:SS') as lastCollectionTime,
                       task.TASK_CATEGORY_NAME as taskCategoryName,
                       cc.PTP_RESULT as ptpResult,
                       task.STATUS as status,
                       cc.OCCUPATION_DSC as occupationDsc,
                       decode(cc.REPOSS_STATUS,'Y','已收车','P','已放车','N','未收车','未收车') as repossStatus,
                       decode(cc.WRITE_OFF_FLAG,'Y','已核销','W','核销中','B','待核销审批','未核销') as writeOffFlag,
                       case when cc.LAST_HAND is not null and out_case.STATUS = 'A' then 'Y' else 'N' end as outsourceFlag,
                       cc.ABS_FLAG as absFlag,
                       task.TASK_CATEGORY_ID as taskCategoryId,
                       case when task.USER_ID is null then 'GROUP' else 'USER' end as assignType
                  from TH_RU_TASK task
                  join CM_CASE_SUM cc on cc.CASE_ID = task.CASE_ID
                  left join PM_OUTSOURCE_CASE out_case on out_case.CASE_ID = cc.CASE_ID
                                                      and out_case.TASK_ID = task.TASK_ID
                 where task.CLOSED_TIME is null
                   and cc.SME_FLAG = 'N'
                   and (task.IS_ENTRUSTMENT is null or task.IS_ENTRUSTMENT = 'N')
                """);
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", userId)
                .addValue("positionId", positionId);

        // 旧任务查询的核心在于“本人任务 + 当前岗位可见的未分配任务”。
        if (csUser) {
            sql.append("""
                     and (
                            (task.POSITION_ID = :positionId and task.USER_ID = :userId)
                         or (
                                task.USER_ID is null
                            and (
                                    exists (
                                        select 1
                                          from TH_TASK_CATEGORY category
                                         where category.TASK_CATEGORY_ID = task.TASK_CATEGORY_ID
                                           and category.CASE_TYPE_ID in ('LITIG_COLL', 'OUTSR_COLL', 'REPOSS_COL')
                                           and (
                                                   task.FOLLOW_UP_PS = :userId
                                                or (
                                                       task.FOLLOW_UP_PS is null
                                                   and """);
            sql.append(buildCsUserAreaExistsCondition("cc", "category"));
            sql.append("""
                                                )
                                           )
                                    )
                            )
                         )
                     )
                    """);
        } else {
            sql.append("""
                     and (
                            (task.POSITION_ID = :positionId and task.USER_ID = :userId)
                         or (task.POSITION_ID = :positionId and task.USER_ID is null)
                     )
                    """);
        }

        addExistsText(sql, params, "BP_PHONE phone", "phone.BUSINESS_PARTNER_ID = cc.BUSINESS_PARTNER_ID",
                "phone.PHONE_NBR", "phoneNbr", request.getPhoneNbr(), request.getPhoneNbrOperator());
        addText(sql, params, "cc.VEHICLE_REG_NBR", "vehicleRegNbr", request.getVehicleRegNbr(), request.getVehicleRegNbrOperator());
        addText(sql, params, "cc.BUSINESS_PARTNER_NME", "businessPartnerName", request.getBusinessPartnerName(), request.getBusinessPartnerNameOperator());
        addExistsText(sql, params, "BP_MAIN bp", "bp.BUSINESS_PARTNER_ID = cc.BUSINESS_PARTNER_ID",
                "bp.BUSINESS_PARTNER_NBR", "businessPartnerNbr", request.getBusinessPartnerNbr(), request.getBusinessPartnerNbrOperator());
        addText(sql, params, "cc.OCCUPATION_DSC", "occupationDsc", request.getOccupationDsc(), request.getOccupationDscOperator());
        addText(sql, params, "cc.DEALER_NME", "dealerNme", request.getDealerNme(), request.getDealerNmeOperator());
        addText(sql, params, "cc.CONTRACT_NO", "contractNo", request.getContractNo(), request.getContractNoOperator());
        addEqual(sql, params, "task.TASK_CATEGORY_ID", "taskCategoryId", request.getTaskCategoryId());
        addEqual(sql, params, "cc.REQUEST_STATUS_CDE", "requestStatusCde", request.getRequestStatusCde());
        addEqual(sql, params, "cc.ET_STATUS", "etStatus", request.getEtStatus());
        addEqual(sql, params, "cc.RESTRUCTURE_STATUS", "restructureStatus", request.getRestructureStatus());
        addEqual(sql, params, "cc.PTP_RESULT", "ptpResult", request.getPtpResult());
        addNumber(sql, params, "cc.RENTAL_TERMS", "rentalTerms", request.getRentalTerms(), request.getRentalTermsOperator(), false);
        addNumber(sql, params, "cc.FINANCED_AMT", "financedAmt", request.getFinancedAmt(), request.getFinancedAmtOperator(), true);
        addNumber(sql, params, "cc.RENTAL_UN_PAID", "unPaidRentals", request.getUnPaidRentals(), request.getUnPaidRentalsOperator(), false);
        addNumber(sql, params, "cc.PAYMENT_DD", "paymentDD", request.getPaymentDD(), request.getPaymentDDOperator(), false);
        addNumber(sql, params, "cc.OVERDUE_DD", "overdueDD", request.getOverdueDD(), request.getOverdueDDOperator(), false);
        // 旧字段 overdueDD1 本质仍然比较 OVERDUE_DD，只是作为上限输入单独保留。
        addNumber(sql, params, "cc.OVERDUE_DD", "overdueDD1", request.getOverdueDD1(), request.getOverdueDD1Operator(), false);
        addEqual(sql, params, "cc.REGION_CDE", "regionCde", request.getRegionCde());
        addText(sql, params, "cc.STATE_NME", "stateNme", request.getStateNme(), request.getStateNmeOperator());
        addEqual(sql, params, "cc.SIGN_JURISDICTION_FLAG", "signJurisdictionFlag", request.getSignJurisdictionFlag());
        addEqual(sql, params, "cc.ABS_FLAG", "absFlag", request.getAbsFlag());
        addText(sql, params, "cc.CITY_NME", "cityNme", request.getCityNme(), request.getCityNmeOperator());

        return new QueryParts(sql.toString(), buildOrderBy(request), params);
    }

    private String buildOrderBy(TaskQueryRequest request) {
        String requested = blankToNull(request.getOrderBy());
        String orderField = requested == null ? "cc.STATE_NME" : ORDER_FIELD_MAP.getOrDefault(requested, "cc.STATE_NME");
        String orderSort = "desc".equalsIgnoreCase(blankToNull(request.getOrderSort())) ? "desc" : "asc";
        return " order by " + orderField + " " + orderSort + ", task.CREATE_TIME desc, task.TASK_ID asc";
    }

    private long queryCount(String baseSql, MapSqlParameterSource params) {
        Long total = jdbcTemplate.queryForObject("select count(1) from (" + baseSql + ")", params, Long.class);
        return total == null ? 0 : total;
    }

    private List<TaskQueryRow> queryPage(
            String baseSql,
            String orderBy,
            MapSqlParameterSource params,
            int page,
            int size) {
        int startRow = (page - 1) * size;
        int endRow = startRow + size;
        MapSqlParameterSource pageParams = new MapSqlParameterSource(params.getValues())
                .addValue("startRow", startRow)
                .addValue("endRow", endRow);
        String sql = """
                select * from (
                    select inner_query.*, rownum as rn
                      from (
                """ + baseSql + orderBy + """
                      ) inner_query
                     where rownum <= :endRow
                )
                where rn > :startRow
                """;
        return jdbcTemplate.queryForList(sql, pageParams).stream()
                .map(this::toRow)
                .toList();
    }

    private TaskQueryRow toRow(Map<String, Object> row) {
        return new TaskQueryRow(
                asString(row.get("TASKID")),
                asString(row.get("CASEID")),
                asString(row.get("CONTRACTID")),
                asString(row.get("STATENME")),
                asString(row.get("CITYNME")),
                asString(row.get("OVERDUEDD")),
                asString(row.get("BUSINESSPARTNERNAME")),
                asString(row.get("FINANCEDAMT")),
                asString(row.get("ODPRICIPALAMT")),
                asString(row.get("RESIDUETOTALAMT")),
                asString(row.get("DEALERNME")),
                asString(row.get("FINANCIALPRODUCTNME")),
                asString(row.get("ASSETMODELDSC")),
                asString(row.get("CASHDEPOSITPCT")),
                asString(row.get("CONTRACTNO")),
                asString(row.get("APPOINTDATE")),
                asString(row.get("LASTCOLLECTIONCODE")),
                asString(row.get("LASTCOLLECTIONTIME")),
                asString(row.get("TASKCATEGORYNAME")),
                asString(row.get("PTPRESULT")),
                asString(row.get("STATUS")),
                asString(row.get("OCCUPATIONDSC")),
                asString(row.get("REPOSSSTATUS")),
                asString(row.get("WRITEOFFFLAG")),
                asString(row.get("OUTSOURCEFLAG")),
                asString(row.get("ABSFLAG")),
                asString(row.get("TASKCATEGORYID")),
                asString(row.get("ASSIGNTYPE")));
    }

    private List<TaskQueryOption> toTaskQueryOptions(EnumLoader.EnumData enumData) {
        return enumData.getData().stream()
                .map(item -> new TaskQueryOption(blankToNull(item.id()), blankToNull(item.value()), null))
                .toList();
    }

    private List<CustomerExportSnapshot> loadCustomerExportSnapshots(List<String> contractNos) {
        return jdbcTemplate.queryForList("""
                select contract.EXTERNAL_CONTRACT_NBR as contractNo,
                       bp.BUSINESS_PARTNER_NME as customerName,
                       bp.BUSINESS_PARTNER_NBR as customerIdNo,
                       cc.STATE_NME as stateNme,
                       cc.CITY_NME as cityNme,
                       cc.DEALER_NME as dealerNme,
                       cc.FINANCIAL_PRODUCT_NME as productName,
                       to_char(cc.OVERDUE_DD) as overdueDD,
                       to_char(cc.TOTAL_OD_AMT) as totalOdAmt,
                       (
                           select min(phone.PHONE_NBR)
                             from BP_PHONE phone
                            where phone.BUSINESS_PARTNER_ID = cc.BUSINESS_PARTNER_ID
                       ) as phoneNbr
                  from CONTRACT contract
                  join CM_CASE_SUM cc on cc.CONTRACT_ID = contract.CONTRACT_ID
                  join BP_MAIN bp on bp.BUSINESS_PARTNER_ID = cc.BUSINESS_PARTNER_ID
                 where contract.EXTERNAL_CONTRACT_NBR in (:contractNos)
                 order by contract.EXTERNAL_CONTRACT_NBR
                """, new MapSqlParameterSource().addValue("contractNos", contractNos)).stream()
                .map(row -> new CustomerExportSnapshot(
                        asString(row.get("CONTRACTNO")),
                        asString(row.get("CUSTOMERNAME")),
                        asString(row.get("CUSTOMERIDNO")),
                        asString(row.get("PHONENBR")),
                        asString(row.get("STATENME")),
                        asString(row.get("CITYNME")),
                        asString(row.get("DEALERNME")),
                        asString(row.get("PRODUCTNAME")),
                        asString(row.get("OVERDUEDD")),
                        asString(row.get("TOTALODAMT"))))
                .toList();
    }

    private byte[] buildCustomerDoc(CustomerExportSnapshot snapshot) {
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            XWPFParagraph title = document.createParagraph();
            XWPFRun titleRun = title.createRun();
            titleRun.setBold(true);
            titleRun.setFontSize(16);
            titleRun.setText("客户资料导出");

            addDocLine(document, "合同号", snapshot.contractNo());
            addDocLine(document, "客户姓名", snapshot.customerName());
            addDocLine(document, "证件号码", snapshot.customerIdNo());
            addDocLine(document, "联系电话", snapshot.phoneNbr());
            addDocLine(document, "省份/城市", value(snapshot.stateNme()) + " " + value(snapshot.cityNme()));
            addDocLine(document, "经销商", snapshot.dealerNme());
            addDocLine(document, "产品", snapshot.productName());
            addDocLine(document, "逾期天数", snapshot.overdueDD());
            addDocLine(document, "逾期金额", snapshot.totalOdAmt());

            document.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException ex) {
            throw new WcsException("TASK_QUERY_CUSTOMER_EXPORT_IO", "生成客户资料文件失败");
        }
    }

    private byte[] buildCustomerZip(List<CustomerExportSnapshot> snapshots) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             ZipOutputStream zipOutputStream = new ZipOutputStream(outputStream, StandardCharsets.UTF_8)) {
            for (CustomerExportSnapshot snapshot : snapshots) {
                ZipEntry entry = new ZipEntry(sanitizeFileName(snapshot.contractNo()) + ".docx");
                zipOutputStream.putNextEntry(entry);
                zipOutputStream.write(buildCustomerDoc(snapshot));
                zipOutputStream.closeEntry();
            }
            zipOutputStream.finish();
            return outputStream.toByteArray();
        } catch (IOException ex) {
            throw new WcsException("TASK_QUERY_CUSTOMER_EXPORT_ZIP", "打包客户资料失败");
        }
    }

    private void addDocLine(XWPFDocument document, String label, String value) {
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun labelRun = paragraph.createRun();
        labelRun.setBold(true);
        labelRun.setText(label + "：");
        XWPFRun valueRun = paragraph.createRun();
        valueRun.setText(value(value));
    }

    private List<TaskQueryOption> loadParallelCategoryOptions(String stage) {
        return switch (blankToNull(stage)) {
            case STAGE_PHONE -> taskCategoryRepository.findAll().stream()
                    .filter(item -> Objects.equals(STAGE_PHONE, blankToNull(item.getCaseTypeId())))
                    .sorted(Comparator.comparing(item -> firstNonBlank(item.getTaskCategoryNameCn(), item.getTaskCategoryId())))
                    .map(this::toTaskCategoryOption)
                    .toList();
            case STAGE_FIELD -> taskCategoryRepository.findAllById(List.of(CATEGORY_FIELD, CATEGORY_CONTROLLER)).stream()
                    .sorted(Comparator.comparing(item -> firstNonBlank(item.getTaskCategoryNameCn(), item.getTaskCategoryId())))
                    .map(this::toTaskCategoryOption)
                    .toList();
            case STAGE_LITIGATION -> taskCategoryRepository.findById(CATEGORY_PRE_LITIGATION)
                    .map(item -> List.of(toTaskCategoryOption(item)))
                    .orElse(List.of());
            case STAGE_OUTSOURCE -> taskCategoryRepository.findById(CATEGORY_PRE_OUTSOURCE)
                    .map(item -> List.of(toTaskCategoryOption(item)))
                    .orElse(List.of());
            case STAGE_REPAIR -> taskCategoryRepository.findById(CATEGORY_SKIP_TRACE)
                    .map(item -> List.of(toTaskCategoryOption(item)))
                    .orElse(List.of());
            default -> List.of();
        };
    }

    private TaskQueryOption toTaskCategoryOption(TaskCategory item) {
        return new TaskQueryOption(
                blankToNull(item.getTaskCategoryId()),
                firstNonBlank(item.getTaskCategoryNameCn(), item.getTaskCategoryId()),
                blankToNull(item.getTaskCategoryNameEn()));
    }

    private List<TaskQueryOption> loadPositionOptions(String taskCategoryId) {
        String normalizedTaskCategoryId = blankToNull(taskCategoryId);
        if (normalizedTaskCategoryId == null) {
            return List.of();
        }
        List<TaskCategoryPosition> mappings = categoryPositionRepository.findByTaskCategoryIdOrderByPositionId(normalizedTaskCategoryId);
        Map<String, Position> positions = positionRepository.findAllById(mappings.stream()
                .map(TaskCategoryPosition::getPositionId)
                .toList()).stream()
                .collect(Collectors.toMap(Position::getPositionId, Function.identity(), (left, right) -> left));
        return mappings.stream()
                .map(mapping -> positions.get(mapping.getPositionId()))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(item -> blankToNull(item.getPositionId())))
                .map(item -> new TaskQueryOption(
                        blankToNull(item.getPositionId()),
                        firstNonBlank(item.getPositionName(), item.getPositionId()),
                        blankToNull(item.getPositionNameEn())))
                .toList();
    }

    private List<TaskQueryOption> loadUserOptions(String taskCategoryId, String positionId) {
        String normalizedTaskCategoryId = blankToNull(taskCategoryId);
        String normalizedPositionId = blankToNull(positionId);
        if (normalizedTaskCategoryId == null || normalizedPositionId == null) {
            return List.of();
        }
        TaskCategory category = taskCategoryRepository.findById(normalizedTaskCategoryId).orElse(null);
        if (category == null || "GROUP".equalsIgnoreCase(blankToNull(category.getAssignMethod()))) {
            return List.of();
        }
        List<UserPosition> userPositions = userPositionRepository.findByPositionIdOrderByUserId(normalizedPositionId);
        Map<String, User> users = userRepository.findAllById(userPositions.stream().map(UserPosition::getUserId).toList()).stream()
                .collect(Collectors.toMap(User::getUserId, Function.identity(), (left, right) -> left));
        return userPositions.stream()
                .map(item -> users.get(item.getUserId()))
                .filter(Objects::nonNull)
                .map(item -> new TaskQueryOption(
                        blankToNull(item.getUserId()),
                        firstNonBlank(item.getUserNameCn(), item.getUserNameEn(), item.getUserId()),
                        blankToNull(item.getUserNameEn())))
                .toList();
    }

    private String findExistingParallelQueue(String caseId, String targetCaseTypeId) {
        try {
            return jdbcTemplate.queryForObject("""
                    select category.TASK_CATEGORY_NAME_CN
                      from TH_RU_TASK task
                      join TH_TASK_CATEGORY category on category.TASK_CATEGORY_ID = task.TASK_CATEGORY_ID
                     where task.CASE_ID = :caseId
                       and task.CLOSED_TIME is null
                       and category.CASE_TYPE_ID = :caseTypeId
                       and rownum = 1
                    """, new MapSqlParameterSource()
                    .addValue("caseId", caseId)
                    .addValue("caseTypeId", targetCaseTypeId), String.class);
        } catch (EmptyResultDataAccessException ex) {
            return null;
        }
    }

    private TaskSnapshot loadTaskSnapshot(String taskId) {
        try {
            Map<String, Object> row = jdbcTemplate.queryForMap("""
                    select task.TASK_ID as taskId,
                           task.CASE_ID as caseId,
                           category.CASE_TYPE_ID as caseTypeId,
                           task.TASK_CATEGORY_ID as taskCategoryId,
                           category.TASK_CATEGORY_NAME_CN as taskCategoryName,
                           contract.EXTERNAL_CONTRACT_NBR as contractNo,
                           cc.CITY_NME as cityNme,
                           task.USER_ID as userId
                      from TH_RU_TASK task
                      join TH_TASK_CATEGORY category on category.TASK_CATEGORY_ID = task.TASK_CATEGORY_ID
                      join CM_CASE_SUM cc on cc.CASE_ID = task.CASE_ID
                      join CONTRACT contract on contract.CONTRACT_ID = cc.CONTRACT_ID
                     where task.TASK_ID = :taskId
                    """, new MapSqlParameterSource().addValue("taskId", taskId));
            return new TaskSnapshot(
                    asString(row.get("TASKID")),
                    asString(row.get("CASEID")),
                    asString(row.get("CASETYPEID")),
                    asString(row.get("TASKCATEGORYID")),
                    asString(row.get("TASKCATEGORYNAME")),
                    asString(row.get("CONTRACTNO")),
                    asString(row.get("CITYNME")),
                    asString(row.get("USERID")));
        } catch (EmptyResultDataAccessException ex) {
            throw new WcsException("TASK_QUERY_TASK_NOT_FOUND", "任务不存在或已关闭");
        }
    }

    private void createParallelTask(
            TaskSnapshot sourceTask,
            TaskCategory targetCategory,
            String targetPositionId,
            String targetUserId,
            String operator) {
        RuTask task = new RuTask();
        Date now = new Date();

        // 新任务必须补齐创建时间、队列、岗位和状态，否则不会出现在任务查询和任务处理列表里。
        task.setTaskId(UUID.randomUUID().toString().replace("-", ""));
        task.setCaseId(sourceTask.caseId());
        task.setTaskCategoryId(targetCategory.getTaskCategoryId());
        task.setTaskCategoryName(firstNonBlank(targetCategory.getTaskCategoryNameCn(), targetCategory.getTaskCategoryId()));
        task.setTaskCategoryIdFrom(sourceTask.taskCategoryId());
        task.setTaskCategoryNameFrom(sourceTask.taskCategoryName());
        task.setCreateTime(now);
        task.setLastUpdateTime(now);
        // CREATE_TYPE 列长 1：S=系统 / M=手工（对齐旧 AbstractTaskService.newTask）
        task.setCreateType("M");
        task.setPositionId(targetPositionId);
        task.setUserId(targetUserId);
        task.setIsentrustment("N");
        task.setStatus("0300");
        task.setAppointDate(now);
        task.setFollowUpPs(targetUserId);
        task.setHandler(operator);
        ruTaskRepository.save(task);
    }

    private void saveParallelMemo(String caseId, String memo, String operator) {
        if (!StringUtils.hasText(memo)) {
            return;
        }
        CaseMemo caseMemo = new CaseMemo();
        caseMemo.setMemoId(UUID.randomUUID().toString().replace("-", ""));
        caseMemo.setCaseId(caseId);
        caseMemo.setMemoContent(memo.trim());
        caseMemo.setCreateTime(LocalDateTime.now());
        caseMemo.setUserId(operator);
        caseMemoRepository.save(caseMemo);
    }

    private void saveParallelRecord(
            TaskSnapshot sourceTask,
            TaskCategory targetCategory,
            String targetPositionId,
            String targetUserId,
            String operator,
            String memo) {
        jdbcTemplate.update("""
                insert into PARALLEL_RECORDS (
                    CASE_ID,
                    PROC_INST_ID,
                    OLD_CASETYPE,
                    NEW_CASETYPE,
                    NEW_CATEGORY_ID,
                    NEW_POSITION_ID,
                    NEW_USER_ID,
                    PARALLEL_USER,
                    PARALLEL_TIME,
                    MEMO
                ) values (
                    :caseId,
                    null,
                    :oldCasetype,
                    :newCasetype,
                    :newCategoryId,
                    :newPositionId,
                    :newUserId,
                    :parallelUser,
                    :parallelTime,
                    :memo
                )
                """, new MapSqlParameterSource()
                .addValue("caseId", sourceTask.caseId())
                .addValue("oldCasetype", sourceTask.caseTypeId())
                .addValue("newCasetype", blankToNull(targetCategory.getCaseTypeId()))
                .addValue("newCategoryId", blankToNull(targetCategory.getTaskCategoryId()))
                .addValue("newPositionId", targetPositionId)
                .addValue("newUserId", targetUserId)
                .addValue("parallelUser", operator)
                .addValue("parallelTime", LocalDateTime.now())
                .addValue("memo", memo));
    }

    private boolean isCsUser(String positionId) {
        Long count = jdbcTemplate.queryForObject("""
                select count(1)
                  from SM_SYSTEM_PARAM ssp
                  join SM_ROLE_POSITION srp on ssp.PARAM_VALUE = srp.ROLE_ID
                 where ssp.PARAM_NAME in (
                    'CS_OUTSOURCE_ROLE','CS_LITIGA_ROLE','REPOSS_ROLE','CS_INFOREPAIR_ROLE','CS_OUTINFO_ROLE',
                    'SME_OUTSOURCE_ROLE','SME_LITIGA_ROLE','SME_REPOSS_ROLE','SME_INFOREPAIR_ROLE','SME_OUTINFO_ROLE'
                 )
                   and srp.POSITION_ID = :positionId
                """, new MapSqlParameterSource().addValue("positionId", positionId), Long.class);
        return count != null && count > 0;
    }

    private String buildCsUserAreaExistsCondition(String caseAlias, String taskCategoryAlias) {
        return " exists ("
                + " select 1"
                + "   from CT_CSUSER_AREA area"
                + "  where area.USER_ID = :userId"
                + "    and area.POSITION_ID = :positionId"
                + "    and area.TASK_CATEGORY = " + taskCategoryAlias + ".CASE_TYPE_ID"
                + "    and " + caseAlias + ".REGION_CDE = area.AREA_CODE"
                + "    and " + caseAlias + ".OVERDUE_DD >= area.OD_DAYS_START"
                + "    and " + caseAlias + ".OVERDUE_DD <= area.OD_DAYS_END"
                + "    and (area.OUTSOURCE_LITIGA_FLAG = 'A' or area.OUTSOURCE_LITIGA_FLAG = " + caseAlias + ".OUTSOURCE_LITIGA_FLAG)"
                + " )";
    }

    private void addExistsText(
            StringBuilder sql,
            MapSqlParameterSource params,
            String table,
            String joinCondition,
            String column,
            String paramName,
            String value,
            String operator) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        sql.append(" and exists (select 1 from ").append(table).append(" where ").append(joinCondition);
        appendTextPredicate(sql, params, column, paramName, normalized, operator);
        sql.append(") ");
    }

    private void addText(
            StringBuilder sql,
            MapSqlParameterSource params,
            String column,
            String paramName,
            String value,
            String operator) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        appendTextPredicate(sql, params, column, paramName, normalized, operator);
    }

    private void appendTextPredicate(
            StringBuilder sql,
            MapSqlParameterSource params,
            String column,
            String paramName,
            String normalized,
            String operator) {
        String normalizedOperator = normalizeTextOperator(operator);
        if ("in".equals(normalizedOperator)) {
            sql.append(" and ").append(column).append(" in (:").append(paramName).append(") ");
            params.addValue(paramName, splitCsvValues(normalized));
            return;
        }
        if ("like".equals(normalizedOperator)) {
            sql.append(" and ").append(column).append(" like :").append(paramName).append(" ");
            params.addValue(paramName, "%" + normalized + "%");
            return;
        }
        sql.append(" and ").append(column).append(" = :").append(paramName).append(" ");
        params.addValue(paramName, normalized);
    }

    private void addEqual(StringBuilder sql, MapSqlParameterSource params, String column, String paramName, String value) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        sql.append(" and ").append(column).append(" = :").append(paramName).append(" ");
        params.addValue(paramName, normalized);
    }

    private void addNumber(
            StringBuilder sql,
            MapSqlParameterSource params,
            String column,
            String paramName,
            String value,
            String operator,
            boolean decimalAllowed) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return;
        }
        String pattern = decimalAllowed ? "\\d+(\\.\\d{1,2})?" : "\\d+";
        if (!normalized.matches(pattern)) {
            throw new WcsException("TASK_QUERY_NUMBER_INVALID", paramName + " 格式不正确");
        }
        sql.append(" and ").append(column).append(" ").append(normalizeNumberOperator(operator)).append(" :").append(paramName).append(" ");
        params.addValue(paramName, new BigDecimal(normalized));
    }

    private String normalizeTextOperator(String operator) {
        String normalized = blankToNull(operator);
        if (normalized == null) {
            return "=";
        }
        String lowered = normalized.toLowerCase(Locale.ROOT);
        return List.of("=", "like", "in").contains(lowered) ? lowered : "=";
    }

    private String normalizeNumberOperator(String operator) {
        String normalized = blankToNull(operator);
        if (normalized == null) {
            return "=";
        }
        return List.of("=", "<=", ">=").contains(normalized) ? normalized : "=";
    }

    private List<String> splitCsvValues(String value) {
        return List.of(value.split(",")).stream()
                .map(this::blankToNull)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private void appendCsvLine(StringBuilder csv, List<String> values) {
        for (int index = 0; index < values.size(); index++) {
            if (index > 0) {
                csv.append(',');
            }
            csv.append(escapeCsv(values.get(index)));
        }
        csv.append("\r\n");
    }

    private String escapeCsv(String value) {
        String normalized = value(value);
        if (normalized.contains(",") || normalized.contains("\"") || normalized.contains("\n") || normalized.contains("\r")) {
            return "\"" + normalized.replace("\"", "\"\"") + "\"";
        }
        return normalized;
    }

    private String requireText(String value, String message) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            throw new WcsException("TASK_QUERY_INVALID_REQUEST", message);
        }
        return normalized;
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private String sanitizeFileName(String value) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return "customer-info";
        }
        return normalized.replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    private String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private String value(String value) {
        return value == null ? "" : value;
    }

    private record QueryParts(String baseSql, String orderBy, MapSqlParameterSource params) {
    }

    private record CustomerExportSnapshot(
            String contractNo,
            String customerName,
            String customerIdNo,
            String phoneNbr,
            String stateNme,
            String cityNme,
            String dealerNme,
            String productName,
            String overdueDD,
            String totalOdAmt) {
    }

    private record TaskSnapshot(
            String taskId,
            String caseId,
            String caseTypeId,
            String taskCategoryId,
            String taskCategoryName,
            String contractNo,
            String cityNme,
            String userId) {
    }
}
