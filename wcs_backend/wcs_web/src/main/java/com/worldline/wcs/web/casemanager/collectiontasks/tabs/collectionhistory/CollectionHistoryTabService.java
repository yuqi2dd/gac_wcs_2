package com.worldline.wcs.web.casemanager.collectiontasks.tabs.collectionhistory;

import com.worldline.wcs.base.enums.DefaultContactPerson;
import com.worldline.wcs.base.jpa.collectioncode.CustCollection;
import com.worldline.wcs.base.jpa.collectioncode.CustCollectionRepository;
import com.worldline.wcs.base.jpa.collectioncode.SysCollectionRepository;
import com.worldline.wcs.base.jpa.entrustment.CaseEntrustment;
import com.worldline.wcs.base.jpa.entrustment.CaseEntrustmentRepository;
import com.worldline.wcs.base.jpa.memo.CaseMemo;
import com.worldline.wcs.base.jpa.memo.CaseMemoRepository;
import com.worldline.wcs.base.jpa.system.Position;
import com.worldline.wcs.base.jpa.system.PositionRepository;
import com.worldline.wcs.base.jpa.system.User;
import com.worldline.wcs.base.jpa.system.UserRepository;
import com.worldline.wcs.base.jpa.task.RuTask;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CollectionHistoryTabService {

    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final CustCollectionRepository custCollectionRepository;
    private final SysCollectionRepository sysCollectionRepository;
    private final RuTaskRepository ruTaskRepository;
    private final CaseEntrustmentRepository caseEntrustmentRepository;
    private final PositionRepository positionRepository;
    private final UserRepository userRepository;
    private final CaseMemoRepository caseMemoRepository;
    private final CurrentRequestContextService currentRequestContextService;

    public CollectionHistoryTabService(
            CustCollectionRepository custCollectionRepository,
            SysCollectionRepository sysCollectionRepository,
            RuTaskRepository ruTaskRepository,
            CaseEntrustmentRepository caseEntrustmentRepository,
            PositionRepository positionRepository,
            UserRepository userRepository,
            CaseMemoRepository caseMemoRepository,
            CurrentRequestContextService currentRequestContextService) {
        this.custCollectionRepository = custCollectionRepository;
        this.sysCollectionRepository = sysCollectionRepository;
        this.ruTaskRepository = ruTaskRepository;
        this.caseEntrustmentRepository = caseEntrustmentRepository;
        this.positionRepository = positionRepository;
        this.userRepository = userRepository;
        this.caseMemoRepository = caseMemoRepository;
        this.currentRequestContextService = currentRequestContextService;
    }

    @Transactional(readOnly = true)
    public CollectionHistoryTabDto detail(
            String caseId,
            String userIdKeyword,
            String actionCodeKeyword,
            String memoKeyword,
            String collectionDateFrom,
            String collectionDateTo) {
        String positionId = currentRequestContextService.currentPositionId();
        String normalizedCaseId = requireText(caseId, "caseId 不能为空");
        String normalizedFrom = parseDate(collectionDateFrom, "collectionDateFrom");
        String normalizedTo = parseDate(collectionDateTo, "collectionDateTo");
        boolean taskTraceVisible = canViewTaskTrace(positionId);
        return new CollectionHistoryTabDto(
                new CollectionHistoryTabDto.CollectionHistoryFilter(
                        normalizedCaseId,
                        blankToNull(userIdKeyword),
                        blankToNull(actionCodeKeyword),
                        blankToNull(memoKeyword),
                        normalizedFrom,
                        normalizedTo),
                loadLatestMemo(normalizedCaseId),
                taskTraceVisible,
                taskTraceVisible ? loadTaskTrace(normalizedCaseId) : List.of(),
                loadActionCodes(normalizedCaseId),
                loadCollectionHistory(
                        normalizedCaseId,
                        blankToNull(userIdKeyword),
                        blankToNull(actionCodeKeyword),
                        blankToNull(memoKeyword),
                        normalizedFrom,
                        normalizedTo));
    }

    @Transactional
    public CollectionHistoryTabDto.CollectionHistoryMemoDto saveMemo(CollectionHistoryMemoSaveRequest request) {
        String normalizedUserId = currentRequestContextService.currentUserId();
        String caseId = requireText(request == null ? null : request.getCaseId(), "caseId 不能为空");
        String memoContent = requireText(request == null ? null : request.getMemoContent(), "memoContent 不能为空");

        CaseMemo memo = caseMemoRepository.findTopByCaseIdOrderByCreateTimeDesc(caseId)
                .orElseGet(CaseMemo::new);
        if (!StringUtils.hasText(memo.getMemoId())) {
            memo.setMemoId(UUID.randomUUID().toString().replace("-", ""));
        }
        memo.setCaseId(caseId);
        memo.setMemoContent(memoContent.trim());
        memo.setUserId(normalizedUserId);
        memo.setCreateTime(LocalDateTime.now());
        caseMemoRepository.save(memo);
        return toMemoDto(memo);
    }

    private boolean canViewTaskTrace(String positionId) {
        Position position = positionRepository.findById(positionId).orElse(null);
        return position != null && !"Y".equalsIgnoreCase(blank(position.getIsOutsource()));
    }

    private CollectionHistoryTabDto.CollectionHistoryMemoDto loadLatestMemo(String caseId) {

        return caseMemoRepository.findTopByCaseIdOrderByCreateTimeDesc(caseId)
                .map(this::toMemoDto)
                .orElse(null);
    }

    private CollectionHistoryTabDto.CollectionHistoryMemoDto toMemoDto(CaseMemo memo) {
        User user = memo.getUserId() == null ? null : userRepository.findById(memo.getUserId()).orElse(null);
        return new CollectionHistoryTabDto.CollectionHistoryMemoDto(
                memo.getMemoContent(),
                memo.getUserId(),
                user == null ? null : firstNonBlank(user.getUserNameCn(), user.getUserNameEn(), user.getUserId()),
                format(memo.getCreateTime()));
    }

    private List<CollectionHistoryTabDto.CollectionHistoryTaskTraceRow> loadTaskTrace(String caseId) {
        List<RuTask> tasks = ruTaskRepository.findByCaseIdOrderByCreateTimeDesc(caseId);
        if (tasks.isEmpty()) {
            return List.of();
        }
        Map<String, Position> positions = positionRepository.findAllById(
                        tasks.stream()
                                .map(RuTask::getPositionId)
                                .filter(StringUtils::hasText)
                                .distinct()
                                .toList())
                .stream()
                .collect(Collectors.toMap(Position::getPositionId, Function.identity(), (left, right) -> left));
        Map<String, CaseEntrustment> entrustments = caseEntrustmentRepository.findByRuTaskInOrderByEntrustmentDateDesc(
                        tasks.stream().map(RuTask::getTaskId).toList())
                .stream()
                .collect(Collectors.toMap(
                        CaseEntrustment::getRuTask,
                        Function.identity(),
                        (left, right) -> left,
                        LinkedHashMap::new));
        return tasks.stream()
                .map(task -> new CollectionHistoryTabDto.CollectionHistoryTaskTraceRow(
                        blankToNull(task.getUserId()),
                        blankToNull(task.getHandler()),
                        resolveEntrustmentUser(task, entrustments.get(task.getTaskId())),
                        blankToNull(task.getTaskCategoryId()),
                        blankToNull(task.getTaskCategoryName()),
                        resolvePositionName(positions.get(task.getPositionId())),
                        resolveTaskType(task.getCreateType()),
                        formatTimestamp(task.getCreateTime()),
                        formatTimestamp(task.getClosedTime())))
                .toList();
    }

    private List<CollectionHistoryTabDto.CollectionHistoryActionCodeRow> loadActionCodes(String caseId) {
        return sysCollectionRepository.findByCaseIdOrderByCommitDateDesc(caseId).stream()
                .map(row -> new CollectionHistoryTabDto.CollectionHistoryActionCodeRow(
                        blankToNull(row.getCollectionUser()),
                        blankToNull(row.getCollectionCodeName()),
                        blankToNull(row.getCollectionCodeComment()),
                        formatTimestamp(row.getCommitDate())))
                .toList();


    }

    private List<CollectionHistoryTabDto.CollectionHistoryRow> loadCollectionHistory(
            String caseId,
            String userIdKeyword,
            String actionCodeKeyword,
            String memoKeyword,
            String collectionDateFrom,
            String collectionDateTo) {
        Specification<CustCollection> specification = Specification
                .where(equalSpec("caseId", caseId))
                .and(likeSpec("collectionUser", userIdKeyword))
                .and(likeSpec("collectionCodeName", actionCodeKeyword))
                .and(likeSpec("collectionComment", memoKeyword))
                .and(dateFromSpec("createDatetime", collectionDateFrom))
                .and(dateToExclusiveSpec("createDatetime", collectionDateTo));

        return custCollectionRepository.findAll(specification, Sort.by(Sort.Direction.DESC, "createDatetime")).stream()
                .map(row -> new CollectionHistoryTabDto.CollectionHistoryRow(
                        formatTimestamp(row.getCreateDatetime()),
                        blankToNull(row.getContactType()),
                        DefaultContactPerson.resolveLabel(row.getContactPerson()),
                        blankToNull(row.getCollectionCodeName()),
                        blankToNull(row.getCollectionResult()),
                        blankToNull(row.getCollectionCodeComment()),
                        formatTimestamp(row.getNotifyTime()),
                        formatDecimal(row.getCommitAmount()),
                        formatTimestamp(row.getCommitDate()),
                        blankToNull(row.getContractNo()),
                        blankToNull(row.getCollectionUser()),
                        blankToNull(row.getCollectionComment())))
                .toList();
    }

    private String resolveEntrustmentUser(RuTask task, CaseEntrustment entrustment) {
        if (Objects.equals("Y", blankToNull(task.getIsentrustment()))
                && Objects.equals("Y", entrustment == null ? null : blankToNull(entrustment.getValid()))) {
            return blankToNull(entrustment == null ? null : entrustment.getNewuserId());
        }
        return firstNonBlank(task.getFollowUpPs());
    }

    private String resolveTaskType(String createType) {
        return switch (blank(createType).toUpperCase(Locale.ROOT)) {
            case "S" -> "System";
            case "M" -> "ManualAssign";
            default -> createType;
        };
    }

    private String parseDate(String value, String fieldName) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return null;
        }
        try {
            return LocalDate.parse(normalized).toString();
        } catch (DateTimeParseException ex) {
            throw new WcsException("COLLECTION_HISTORY_BAD_REQUEST", fieldName + " 日期格式必须为 yyyy-MM-dd");
        }
    }

    private String resolvePositionName(Position position) {
        if (position == null) {
            return null;
        }
        return firstNonBlank(position.getPositionName(), position.getPositionNameEn(), position.getPositionId());
    }

    private Specification<CustCollection> equalSpec(String fieldName, String value) {
        return (root, query, cb) -> cb.equal(root.get(fieldName), value);
    }

    private Specification<CustCollection> likeSpec(String fieldName, String value) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return null;
        }
        return (root, query, cb) -> cb.like(root.get(fieldName).as(String.class), "%" + normalized + "%");
    }

    private Specification<CustCollection> dateFromSpec(String fieldName, String value) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return null;
        }
        Date from = Timestamp.valueOf(LocalDate.parse(normalized).atStartOfDay());
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get(fieldName).as(Date.class), from);
    }

    private Specification<CustCollection> dateToExclusiveSpec(String fieldName, String value) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return null;
        }
        Date toExclusive = Timestamp.valueOf(LocalDate.parse(normalized).plusDays(1).atStartOfDay());
        return (root, query, cb) -> cb.lessThan(root.get(fieldName).as(Date.class), toExclusive);
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("COLLECTION_HISTORY_BAD_REQUEST", message);
        }
        return value.trim();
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

    private String format(LocalDateTime value) {
        return value == null ? null : value.format(DATE_TIME_FORMAT);
    }

    private String formatTimestamp(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Date date) {
            return DATE_TIME_FORMAT.format(date.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime());
        }
        if (value instanceof Timestamp timestamp) {
            return timestamp.toLocalDateTime().format(DATE_TIME_FORMAT);
        }
        if (value instanceof LocalDateTime time) {
            return time.format(DATE_TIME_FORMAT);
        }
        return String.valueOf(value);
    }

    private String formatDecimal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal.stripTrailingZeros().toPlainString();
        }
        return String.valueOf(value);
    }

    private String blank(String value) {
        return value == null ? "" : value.trim();
    }
}
