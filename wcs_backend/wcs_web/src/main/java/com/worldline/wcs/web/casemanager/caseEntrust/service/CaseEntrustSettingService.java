package com.worldline.wcs.web.casemanager.caseEntrust.service;

import com.worldline.wcs.base.jpa.entrustment.CaseEntrustment;
import com.worldline.wcs.base.jpa.entrustment.CaseEntrustmentRepository;
import com.worldline.wcs.base.jpa.categoryposition.TaskCategoryPosition;
import com.worldline.wcs.base.jpa.categoryposition.TaskCategoryPositionRepository;
import com.worldline.wcs.base.jpa.system.Position;
import com.worldline.wcs.base.jpa.system.PositionRepository;
import com.worldline.wcs.base.jpa.system.User;
import com.worldline.wcs.base.jpa.system.UserPosition;
import com.worldline.wcs.base.jpa.system.UserPositionRepository;
import com.worldline.wcs.base.jpa.system.UserRepository;
import com.worldline.wcs.base.jpa.systementity.cityregion.CityRegionRepository;
import com.worldline.wcs.base.jpa.task.RuTask;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategory;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategoryRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.casemanager.caseEntrust.dto.CaseEntrustCancelRequest;
import com.worldline.wcs.web.casemanager.caseEntrust.dto.CaseEntrustOptionDto;
import com.worldline.wcs.web.casemanager.caseEntrust.dto.CaseEntrustPreloadRequest;
import com.worldline.wcs.web.casemanager.caseEntrust.dto.CaseEntrustPreloadResponse;
import com.worldline.wcs.web.casemanager.caseEntrust.dto.CaseEntrustSettingInitResponse;
import com.worldline.wcs.web.casemanager.caseEntrust.dto.CaseEntrustSettingListItem;
import com.worldline.wcs.web.casemanager.caseEntrust.dto.CaseEntrustSettingQueryRequest;
import com.worldline.wcs.web.casemanager.caseEntrust.dto.CaseEntrustSettingQueryResponse;
import com.worldline.wcs.web.casemanager.caseEntrust.dto.CaseEntrustSubmitRequest;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CaseEntrustSettingService {

    private static final List<CaseEntrustOptionDto> IS_ENTRUSTMENT_OPTIONS = List.of(
            new CaseEntrustOptionDto("N", "未代管", "Not Entrusted"),
            new CaseEntrustOptionDto("Y", "已代管", "Entrusted"));

    private static final List<CaseEntrustOptionDto> RESTRUCTURE_FLAG_OPTIONS = List.of(
            new CaseEntrustOptionDto("T", "是", "Yes"),
            new CaseEntrustOptionDto("F", "否", "No"));

    private static final List<CaseEntrustOptionDto> PTP_BROKEN_OPTIONS = List.of(
            new CaseEntrustOptionDto("S", "S", "S"),
            new CaseEntrustOptionDto("B", "B", "B"));

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final CaseEntrustmentRepository caseEntrustmentRepository;
    private final TaskCategoryRepository taskCategoryRepository;
    private final TaskCategoryPositionRepository taskCategoryPositionRepository;
    private final PositionRepository positionRepository;
    private final UserRepository userRepository;
    private final UserPositionRepository userPositionRepository;
    private final CityRegionRepository cityRegionRepository;
    private final RuTaskRepository ruTaskRepository;

    public CaseEntrustSettingService(
            NamedParameterJdbcTemplate jdbcTemplate,
            CaseEntrustmentRepository caseEntrustmentRepository,
            TaskCategoryRepository taskCategoryRepository,
            TaskCategoryPositionRepository taskCategoryPositionRepository,
            PositionRepository positionRepository,
            UserRepository userRepository,
            UserPositionRepository userPositionRepository,
            CityRegionRepository cityRegionRepository,
            RuTaskRepository ruTaskRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.caseEntrustmentRepository = caseEntrustmentRepository;
        this.taskCategoryRepository = taskCategoryRepository;
        this.taskCategoryPositionRepository = taskCategoryPositionRepository;
        this.positionRepository = positionRepository;
        this.userRepository = userRepository;
        this.userPositionRepository = userPositionRepository;
        this.cityRegionRepository = cityRegionRepository;
        this.ruTaskRepository = ruTaskRepository;
    }

    @Transactional(readOnly = true)
    public CaseEntrustSettingInitResponse init(String userId, String positionId) {
        requireText(userId, "X-User-Id 不能为空");
        String normalizedPositionId = requireText(positionId, "X-Position-Id 不能为空");
        return new CaseEntrustSettingInitResponse(
                loadAccessibleTaskCategories(normalizedPositionId),
                loadRegionOptions(),
                IS_ENTRUSTMENT_OPTIONS,
                RESTRUCTURE_FLAG_OPTIONS,
                PTP_BROKEN_OPTIONS);
    }

    @Transactional(readOnly = true)
    public CaseEntrustSettingQueryResponse query(
            String userId,
            String positionId,
            CaseEntrustSettingQueryRequest request) {
        requireText(userId, "X-User-Id 不能为空");
        String normalizedPositionId = requireText(positionId, "X-Position-Id 不能为空");
        CaseEntrustSettingQueryRequest payload = request == null
                ? new CaseEntrustSettingQueryRequest(
                        1,
                        10,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        "N",
                        null)
                : request;

        int page = payload.page() == null || payload.page() < 1 ? 1 : payload.page();
        int size = payload.size() == null || payload.size() < 1 ? 10 : payload.size();
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("positionId", normalizedPositionId)
                .addValue("isEntrustment", defaultString(payload.isEntrustment(), "N"));
        String baseSql = buildQuerySql(normalizedPositionId, payload, params);
        long total = queryCount(baseSql, params);
        List<CaseEntrustSettingListItem> list = queryPage(baseSql, params, page, size).stream()
                .map(this::toListItem)
                .toList();
        return new CaseEntrustSettingQueryResponse(list, total, page, size);
    }

    @Transactional(readOnly = true)
    public CaseEntrustPreloadResponse preEntrust(CaseEntrustPreloadRequest request) {
        List<String> taskIds = normalizeIds(request == null ? null : request.taskIds());
        if (taskIds.isEmpty()) {
            throw new WcsException("CASE_ENTRUST_TASK_REQUIRED", "请选择需要代管的案件");
        }
        List<CaseEntrustOptionDto> positionOptions = loadEntrustPositionOptions();
        if (positionOptions.isEmpty()) {
            throw new WcsException("CASE_ENTRUST_POSITION_EMPTY", "未找到可代管岗位");
        }
        String selectedPositionId = trimToNull(request == null ? null : request.targetPositionId());
        String requestedPositionId = selectedPositionId;
        if (requestedPositionId == null || positionOptions.stream().noneMatch(item -> Objects.equals(item.value(), requestedPositionId))) {
            selectedPositionId = positionOptions.get(0).value();
        }
        Set<String> excludedUsers = loadOriginalUsers(taskIds);
        List<CaseEntrustOptionDto> userOptions = loadUserOptions(selectedPositionId, excludedUsers);
        return new CaseEntrustPreloadResponse(taskIds, selectedPositionId, positionOptions, userOptions);
    }

    @Transactional
    public void entrust(String userId, String positionId, CaseEntrustSubmitRequest request) {
        String operatorUserId = requireText(userId, "X-User-Id 不能为空");
        String operatorPositionId = requireText(positionId, "X-Position-Id 不能为空");
        List<String> taskIds = normalizeIds(request == null ? null : request.taskIds());
        List<String> targetUserIds = normalizeIds(request == null ? null : request.targetUserIds());
        String targetPositionId = requireText(request == null ? null : request.targetPositionId(), "目标岗位不能为空");
        Integer days = request == null ? null : request.days();
        String remark = trimToNull(request == null ? null : request.remark());

        if (taskIds.isEmpty()) {
            throw new WcsException("CASE_ENTRUST_TASK_REQUIRED", "请选择需要代管的案件");
        }
        if (targetUserIds.isEmpty()) {
            throw new WcsException("CASE_ENTRUST_USER_REQUIRED", "请选择代管用户");
        }
        if (days == null || days < 1) {
            throw new WcsException("CASE_ENTRUST_DAYS_INVALID", "代管天数必须为正整数");
        }
        if (countLegacyBytes(remark) > 600) {
            throw new WcsException("CASE_ENTRUST_REMARK_TOO_LONG", "备注不能超过300个中文字符");
        }

        Map<String, RuTask> tasks = loadTasks(taskIds);
        if (tasks.size() != taskIds.size()) {
            throw new WcsException("CASE_ENTRUST_TASK_NOT_FOUND", "部分任务不存在或已关闭");
        }
        if (tasks.values().stream().anyMatch(task -> Objects.equals("Y", trimToNull(task.getIsentrustment())))) {
            throw new WcsException("CASE_ENTRUST_ALREADY_SET", "当前选中案件已设置代管，不能设置代管");
        }

        Set<String> validUsers = userPositionRepository.findByPositionIdOrderByUserId(targetPositionId).stream()
                .map(UserPosition::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (!validUsers.containsAll(targetUserIds)) {
            throw new WcsException("CASE_ENTRUST_USER_INVALID", "代管用户与所选岗位不匹配");
        }

        List<CaseEntrustment> entrustments = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        Timestamp nowTimestamp = Timestamp.valueOf(now);
        Timestamp endTimestamp = Timestamp.valueOf(now.plusDays(days.longValue()));
        int index = 0;
        List<RuTask> tasksToUpdate = new ArrayList<>();

        for (String taskId : taskIds) {
            RuTask task = tasks.get(taskId);
            String assignedUser = chooseTargetUser(targetUserIds, task.getUserId(), index);
            if (assignedUser == null) {
                throw new WcsException("CASE_ENTRUST_TARGET_CONFLICT", "所选代管用户不能与原处理人完全重合");
            }
            index++;
            task.setIsentrustment("Y");
            task.setLastUpdateTime(new Date(nowTimestamp.getTime()));
            tasksToUpdate.add(task);

            CaseEntrustment entrustment = new CaseEntrustment();
            entrustment.setEntrustmentId(UUID.randomUUID().toString().replace("-", ""));
            entrustment.setCaseSumNew(trimToNull(task.getCaseId()));
            entrustment.setRuTask(trimToNull(task.getTaskId()));
            entrustment.setOlduserId(trimToNull(task.getUserId()));
            entrustment.setNewuserId(assignedUser);
            entrustment.setEntrustmentDate(new Date(nowTimestamp.getTime()));
            entrustment.setEntrustmentEndDate(new Date(endTimestamp.getTime()));
            entrustment.setUserId(operatorUserId);
            entrustment.setValid("Y");
            entrustment.setRemark(remark);
            entrustment.setPositionId(targetPositionId);
            entrustments.add(entrustment);
        }

        ruTaskRepository.saveAll(tasksToUpdate);
        caseEntrustmentRepository.saveAll(entrustments);
    }

    @Transactional
    public void cancel(String userId, String positionId, CaseEntrustCancelRequest request) {
        requireText(userId, "X-User-Id 不能为空");
        requireText(positionId, "X-Position-Id 不能为空");
        List<String> taskIds = normalizeIds(request == null ? null : request.taskIds());
        if (taskIds.isEmpty()) {
            throw new WcsException("CASE_ENTRUST_TASK_REQUIRED", "请选择需要取消代管的案件");
        }

        Map<String, RuTask> tasks = loadTasks(taskIds);
        if (tasks.size() != taskIds.size()) {
            throw new WcsException("CASE_ENTRUST_TASK_NOT_FOUND", "部分任务不存在或已关闭");
        }
        if (tasks.values().stream().anyMatch(task -> !Objects.equals("Y", trimToNull(task.getIsentrustment())))) {
            throw new WcsException("CASE_ENTRUST_NOT_SET", "当前选中案件未代管，不能取消代管");
        }

        List<CaseEntrustment> entrustments = caseEntrustmentRepository.findByRuTaskInAndValidOrderByEntrustmentDateDesc(taskIds, "Y");
        Map<String, CaseEntrustment> activeMap = new LinkedHashMap<>();
        for (CaseEntrustment entrustment : entrustments) {
            if (!activeMap.containsKey(entrustment.getRuTask())) {
                activeMap.put(entrustment.getRuTask(), entrustment);
            }
        }
        if (activeMap.size() != taskIds.size()) {
            throw new WcsException("CASE_ENTRUST_NOT_SET", "当前选中案件未代管，不能取消代管");
        }

        Timestamp cancelTime = Timestamp.valueOf(LocalDateTime.now());
        List<RuTask> tasksToUpdate = new ArrayList<>();
        List<CaseEntrustment> entrustmentsToUpdate = new ArrayList<>();
        for (String taskId : taskIds) {
            CaseEntrustment entrustment = activeMap.get(taskId);
            entrustment.setValid("N");
            entrustment.setArtcancelDate(new Date(cancelTime.getTime()));
            entrustmentsToUpdate.add(entrustment);
            RuTask task = tasks.get(taskId);
            task.setIsentrustment("N");
            task.setLastUpdateTime(new Date(cancelTime.getTime()));
            tasksToUpdate.add(task);
        }
        caseEntrustmentRepository.saveAll(entrustmentsToUpdate);
        ruTaskRepository.saveAll(tasksToUpdate);
    }

    private List<CaseEntrustOptionDto> loadAccessibleTaskCategories(String positionId) {
        Set<String> accessiblePositionIds = collectAccessiblePositionIds(positionId);
        if (accessiblePositionIds.isEmpty()) {
            return List.of();
        }
        Set<String> taskCategoryIds = taskCategoryPositionRepository.findAll().stream()
                .filter(item -> accessiblePositionIds.contains(trimToNull(item.getPositionId())))
                .map(TaskCategoryPosition::getTaskCategoryId)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        return taskCategoryRepository.findAllById(taskCategoryIds).stream()
                .filter(item -> Objects.equals("PHONE_COLL", trimToNull(item.getCaseTypeId())))
                .sorted((left, right) -> compareNullable(left.getTaskCategoryId(), right.getTaskCategoryId()))
                .map(item -> new CaseEntrustOptionDto(
                        trimToNull(item.getTaskCategoryId()),
                        trimToNull(item.getTaskCategoryNameCn()),
                        trimToNull(item.getTaskCategoryNameEn())))
                .toList();
    }

    private List<CaseEntrustOptionDto> loadRegionOptions() {
        return cityRegionRepository.findAll().stream()
                .sorted((left, right) -> compareNullable(left.getRegionCode(), right.getRegionCode()))
                .map(region -> new CaseEntrustOptionDto(
                        trimToNull(region.getRegionCode()),
                        trimToNull(region.getRegionName()),
                        trimToNull(region.getRegionNameEn())))
                .toList();
    }

    private String buildQuerySql(
            String positionId,
            CaseEntrustSettingQueryRequest request,
            MapSqlParameterSource params) {
        StringBuilder sql = new StringBuilder("""
                select task.TASK_ID as taskId,
                       task.TASK_CATEGORY_ID as taskCategoryId,
                       tc.TASK_CATEGORY_NAME_CN as taskCategoryName,
                       cc.CASE_ID as caseId,
                       cc.BUSINESS_PARTNER_NME as bpName,
                       contract.EXTERNAL_CONTRACT_NBR as contractNo,
                       to_char(cc.OVERDUE_DD) as overdueDD,
                       to_char(cc.TOTAL_OD_AMT) as totalODAmt,
                       cc.STATE_NME as stateNme,
                       cc.CITY_NME as cityNme,
                       region.REGION_NAME as cityRegion,
                       task.USER_ID as userId,
                       activeEntrustment.ENTRUSTMENT_USER as entrustmentUser,
                       nvl(task.IS_ENTRUSTMENT, 'N') as isEntrustment
                  from TH_RU_TASK task
                  join CM_CASE_SUM cc on cc.CASE_ID = task.CASE_ID
                  join CONTRACT contract on contract.CONTRACT_ID = cc.CONTRACT_ID
                  join BP_INDIVIDUAL bp on bp.BUSINESS_PARTNER_ID = cc.BUSINESS_PARTNER_ID
                  join TH_TASK_CATEGORY tc on tc.TASK_CATEGORY_ID = task.TASK_CATEGORY_ID
                  left join PHONE_VIEW phone on phone.BUSINESS_PARTNER_ID = cc.BUSINESS_PARTNER_ID
                  left join CT_REGION region on region.REGION_CODE = cc.REGION_CDE
                  left join (
                      select ce.TASK_ID,
                             max(ce.NEWUSER_ID) keep (dense_rank last order by ce.ENTRUSTMENT_DATE, ce.ENTRUSTMENT_ID) as ENTRUSTMENT_USER
                        from BD_CASE_ENTRUSTMENT ce
                       where ce.VALID = 'Y'
                         and ce.ARTCANCEL_DATE is null
                       group by ce.TASK_ID
                  ) activeEntrustment on activeEntrustment.TASK_ID = task.TASK_ID
                 where task.CLOSED_TIME is null
                   and nvl(task.IS_ENTRUSTMENT, 'N') = :isEntrustment
                """);

        String taskCategoryId = trimToNull(request.taskCategoryId());
        if (taskCategoryId != null) {
            sql.append(" and task.TASK_CATEGORY_ID = :taskCategoryId ");
            params.addValue("taskCategoryId", taskCategoryId);
        } else {
            sql.append("""
                     and exists (
                         select 1
                           from TH_TASK_CATEGORY_POSITION tcp
                           join TH_TASK_CATEGORY atc on atc.TASK_CATEGORY_ID = tcp.TASK_CATEGORY_ID
                          where tcp.TASK_CATEGORY_ID = task.TASK_CATEGORY_ID
                            and atc.CASE_TYPE_ID = 'PHONE_COLL'
                            and tcp.POSITION_ID in (
                                select sp.POSITION_ID
                                  from SM_POSITION sp
                                 start with sp.POSITION_ID = :positionId
                               connect by prior sp.POSITION_ID = sp.PARENT_POSITION_ID
                            )
                     )
                    """);
        }

        addLike(sql, params, "phone.PHONE_NBR", "phoneNbr", request.phoneNbr());
        addLike(sql, params, "cc.VEHICLE_REG_NBR", "vehicleRegistrationNbr", request.vehicleRegistrationNbr());
        addLike(sql, params, "bp.NID_NBR", "businessPartnerId", request.businessPartnerId());
        addLike(sql, params, "cc.BUSINESS_PARTNER_NME", "bpName", request.bpName());
        addLike(sql, params, "contract.EXTERNAL_CONTRACT_NBR", "contractNo", request.contractNo());
        addRange(sql, params, "cc.OVERDUE_DD", "dueDateFrom", request.dueDateFrom(), "dueDateTo", request.dueDateTo());
        addEqual(sql, params, "cc.REQUEST_STATUS_CDE", "paymentStatus", request.paymentStatus());
        addEqual(sql, params, "cc.ET_STATUS", "etStatus", request.etStatus());
        addEqual(sql, params, "cc.RESTRUCTURE_STATUS", "restructureFlag", request.restructureFlag());
        addEqual(sql, params, "cc.PTP_RESULT", "ptpBroken", request.ptpBroken());
        addRange(sql, params, "cc.RENTAL_TERMS", "rentalTermsMin", request.rentalTermsMin(), "rentalTermsMax", request.rentalTermsMax());
        addRange(sql, params, "cc.RENTAL_UN_PAID", "rentalUnPaidMin", request.rentalUnPaidMin(), "rentalUnPaidMax", request.rentalUnPaidMax());
        addEqual(sql, params, "cc.REGION_CDE", "regionCode", request.regionCode());
        addRange(sql, params, "contract.PAYMENT_DD", "od1DueDaysMin", request.od1DueDaysMin(), "od1DueDaysMax", request.od1DueDaysMax());
        addLike(sql, params, "cc.STATE_NME", "stateNme", request.stateNme());
        addLike(sql, params, "task.USER_ID", "mandataryUser", request.mandataryUser());
        sql.append(" order by task.CREATE_TIME desc, task.TASK_ID desc ");
        return sql.toString();
    }

    private List<Map<String, Object>> queryPage(String baseSql, MapSqlParameterSource params, int page, int size) {
        int startRow = (page - 1) * size;
        int endRow = startRow + size;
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

    private long queryCount(String baseSql, MapSqlParameterSource params) {
        Long total = jdbcTemplate.queryForObject("select count(1) from (" + baseSql + ")", params, Long.class);
        return total == null ? 0 : total;
    }

    private CaseEntrustSettingListItem toListItem(Map<String, Object> row) {
        return new CaseEntrustSettingListItem(
                asString(row.get("TASKID")),
                asString(row.get("TASKCATEGORYID")),
                asString(row.get("TASKCATEGORYNAME")),
                asString(row.get("CASEID")),
                asString(row.get("BPNAME")),
                asString(row.get("CONTRACTNO")),
                asString(row.get("OVERDUEDD")),
                asString(row.get("TOTALODAMT")),
                asString(row.get("STATENME")),
                asString(row.get("CITYNME")),
                asString(row.get("CITYREGION")),
                asString(row.get("USERID")),
                asString(row.get("ENTRUSTMENTUSER")),
                asString(row.get("ISENTRUSTMENT")));
    }

    private List<CaseEntrustOptionDto> loadEntrustPositionOptions() {
        Set<String> phoneCollTaskCategoryIds = taskCategoryRepository.findAll().stream()
                .filter(item -> Objects.equals("PHONE_COLL", trimToNull(item.getCaseTypeId())))
                .map(TaskCategory::getTaskCategoryId)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (phoneCollTaskCategoryIds.isEmpty()) {
            return List.of();
        }
        Set<String> positionIds = taskCategoryPositionRepository.findAll().stream()
                .filter(item -> phoneCollTaskCategoryIds.contains(trimToNull(item.getTaskCategoryId())))
                .map(TaskCategoryPosition::getPositionId)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        return positionRepository.findAllById(positionIds).stream()
                .sorted((left, right) -> compareNullable(left.getPositionId(), right.getPositionId()))
                .map(position -> new CaseEntrustOptionDto(
                        trimToNull(position.getPositionId()),
                        trimToNull(position.getPositionName()),
                        trimToNull(position.getPositionNameEn())))
                .toList();
    }

    private Set<String> loadOriginalUsers(List<String> taskIds) {
        return ruTaskRepository.findAllById(taskIds).stream()
                .map(RuTask::getUserId)
                .map(this::trimToNull)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private List<CaseEntrustOptionDto> loadUserOptions(String positionId, Set<String> excludedUsers) {
        List<String> userIds = userPositionRepository.findByPositionIdOrderByUserId(positionId).stream()
                .map(UserPosition::getUserId)
                .filter(Objects::nonNull)
                .filter(userId -> !excludedUsers.contains(userId))
                .distinct()
                .toList();
        if (userIds.isEmpty()) {
            return List.of();
        }
        Map<String, User> users = userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getUserId, user -> user));
        return userIds.stream()
                .map(users::get)
                .filter(Objects::nonNull)
                .map(user -> new CaseEntrustOptionDto(
                        trimToNull(user.getUserId()),
                        firstNonBlank(user.getUserNameCn(), user.getUserId()),
                        firstNonBlank(user.getUserNameEn(), user.getUserId())))
                .toList();
    }

    private Map<String, RuTask> loadTasks(List<String> taskIds) {
        Map<String, RuTask> result = new LinkedHashMap<>();
        for (RuTask task : ruTaskRepository.findAllById(taskIds)) {
            if (task.getClosedTime() == null) {
                result.put(trimToNull(task.getTaskId()), task);
            }
        }
        return result;
    }

    private Set<String> collectAccessiblePositionIds(String rootPositionId) {
        String normalizedRoot = trimToNull(rootPositionId);
        if (normalizedRoot == null) {
            return Set.of();
        }
        Map<String, List<String>> childrenByParent = new LinkedHashMap<>();
        for (Position position : positionRepository.findAll()) {
            String parentId = trimToNull(position.getParentPositionId());
            String positionId = trimToNull(position.getPositionId());
            if (parentId == null || positionId == null || Objects.equals(parentId, positionId)) {
                continue;
            }
            childrenByParent.computeIfAbsent(parentId, key -> new ArrayList<>()).add(positionId);
        }

        Set<String> result = new LinkedHashSet<>();
        List<String> stack = new ArrayList<>();
        stack.add(normalizedRoot);
        while (!stack.isEmpty()) {
            String current = stack.remove(stack.size() - 1);
            if (!result.add(current)) {
                continue;
            }
            List<String> children = childrenByParent.get(current);
            if (children != null) {
                stack.addAll(children);
            }
        }
        return result;
    }

    private String chooseTargetUser(List<String> targetUserIds, String originalUserId, int startIndex) {
        if (targetUserIds.isEmpty()) {
            return null;
        }
        for (int offset = 0; offset < targetUserIds.size(); offset++) {
            String candidate = targetUserIds.get((startIndex + offset) % targetUserIds.size());
            if (!Objects.equals(trimToNull(candidate), trimToNull(originalUserId))) {
                return candidate;
            }
        }
        return null;
    }

    private void addLike(StringBuilder sql, MapSqlParameterSource params, String column, String paramName, String value) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            return;
        }
        sql.append(" and ").append(column).append(" like :").append(paramName).append(' ');
        params.addValue(paramName, "%" + normalized + "%");
    }

    private void addEqual(StringBuilder sql, MapSqlParameterSource params, String column, String paramName, String value) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            return;
        }
        sql.append(" and ").append(column).append(" = :").append(paramName).append(' ');
        params.addValue(paramName, normalized);
    }

    private void addRange(
            StringBuilder sql,
            MapSqlParameterSource params,
            String column,
            String minParam,
            String minValue,
            String maxParam,
            String maxValue) {
        String normalizedMin = trimToNull(minValue);
        String normalizedMax = trimToNull(maxValue);
        if (normalizedMin != null) {
            sql.append(" and ").append(column).append(" >= :").append(minParam).append(' ');
            params.addValue(minParam, normalizedMin);
        }
        if (normalizedMax != null) {
            sql.append(" and ").append(column).append(" <= :").append(maxParam).append(' ');
            params.addValue(maxParam, normalizedMax);
        }
    }

    private List<String> normalizeIds(List<String> values) {
        if (values == null) {
            return List.of();
        }
        return values.stream()
                .map(this::trimToNull)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private int countLegacyBytes(String text) {
        if (text == null) {
            return 0;
        }
        int total = 0;
        for (int i = 0; i < text.length(); i++) {
            total += text.charAt(i) > 255 ? 2 : 1;
        }
        return total;
    }

    private String requireText(String value, String message) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            throw new WcsException("CASE_ENTRUST_INVALID_REQUEST", message);
        }
        return normalized;
    }

    private String defaultString(String value, String defaultValue) {
        String normalized = trimToNull(value);
        return normalized == null ? defaultValue : normalized;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String asString(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value);
        return trimToNull(text);
    }

    private String firstNonBlank(String first, String second) {
        String normalizedFirst = trimToNull(first);
        if (normalizedFirst != null) {
            return normalizedFirst;
        }
        return trimToNull(second);
    }

    private int compareNullable(String left, String right) {
        String normalizedLeft = left == null ? "" : left;
        String normalizedRight = right == null ? "" : right;
        return normalizedLeft.compareTo(normalizedRight);
    }
}
