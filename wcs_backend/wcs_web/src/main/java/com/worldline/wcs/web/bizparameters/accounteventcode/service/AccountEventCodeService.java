package com.worldline.wcs.web.bizparameters.accounteventcode.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.security.UserContext;
import com.worldline.wcs.web.bizparameters.accounteventcode.dto.AccountEventCodeDto;
import com.worldline.wcs.web.bizparameters.accounteventcode.dto.AccountEventCodePreUpdateResponse;
import com.worldline.wcs.web.bizparameters.accounteventcode.dto.AccountEventCodeQueryFilter;
import com.worldline.wcs.web.bizparameters.accounteventcode.dto.AccountEventCodeQueryResponse;
import com.worldline.wcs.web.bizparameters.accounteventcode.dto.AccountEventCodeSaveRequest;
import com.worldline.wcs.web.bizparameters.accounteventcode.entity.AccountEventCode;
import com.worldline.wcs.web.bizparameters.accounteventcode.repository.AccountEventCodeRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AccountEventCodeService {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int EVENT_KEY_MAX_LENGTH = 50;
    private static final int CODE_MAX_LENGTH = 10;
    private static final int DESC_MAX_LENGTH = 50;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final AccountEventCodeRepository accountEventCodeRepository;

    public AccountEventCodeService(AccountEventCodeRepository accountEventCodeRepository) {
        this.accountEventCodeRepository = accountEventCodeRepository;
    }

    @Transactional(readOnly = true)
    public AccountEventCodeQueryResponse query(Integer page, Integer size, AccountEventCodeQueryFilter filter) {
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? DEFAULT_PAGE_SIZE : size;
        Page<AccountEventCode> result = accountEventCodeRepository.findAll(
                buildSpec(filter),
                PageRequest.of(pageNo - 1, pageSize));
        List<AccountEventCodeDto> items = result.getContent().stream()
                .map(this::toDto)
                .toList();
        int totalPages = result.getTotalPages();
        return new AccountEventCodeQueryResponse(
                items,
                result.getTotalElements(),
                pageNo,
                pageSize,
                totalPages,
                pageNo <= 1,
                totalPages == 0 || pageNo >= totalPages);
    }

    @Transactional(readOnly = true)
    public Void preAdd() {
        return null;
    }

    @Transactional
    public void create(AccountEventCodeSaveRequest request) {
        String eventKey = normalizeEventKey(request == null ? null : request.eventKey());
        if (accountEventCodeRepository.existsById(eventKey)) {
            throw new WcsException("ACCOUNT_EVENT_CODE_EXISTS", "会计事件主键已存在：" + eventKey);
        }
        AccountEventCode entity = new AccountEventCode();
        entity.setEventKey(eventKey);
        applyFields(entity, request);
        accountEventCodeRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public AccountEventCodePreUpdateResponse preUpdate(String eventKey) {
        return new AccountEventCodePreUpdateResponse(toDto(findById(eventKey)));
    }

    @Transactional
    public void update(AccountEventCodeSaveRequest request) {
        AccountEventCode entity = findById(request == null ? null : request.eventKey());
        applyFields(entity, request);
        accountEventCodeRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public AccountEventCodeDto detail(String eventKey) {
        return toDto(findById(eventKey));
    }

    @Transactional
    public void delete(String eventKey) {
        accountEventCodeRepository.delete(findById(eventKey));
    }

    private void applyFields(AccountEventCode entity, AccountEventCodeSaveRequest request) {
        if (request == null) {
            throw new WcsException("ACCOUNT_EVENT_CODE_INVALID_REQUEST", "会计事件配置请求不能为空");
        }
        entity.setMainEventType(requireCode(request.mainEventType(), "主事件编号不能为空"));
        entity.setMainEventDec(optionalDescription(request.mainEventDec(), "主事件描述长度不能超过 50"));
        entity.setSubEventType(requireCode(request.subEventType(), "子事件编号不能为空"));
        entity.setSubEventDec(optionalDescription(request.subEventDec(), "子事件描述长度不能超过 50"));
        entity.setAmountCode(requireCode(request.amountCode(), "Amount编号不能为空"));
        entity.setAmountDec(optionalDescription(request.amountDec(), "Amount编号描述长度不能超过 50"));
        entity.setUpdateUserId(UserContext.currentUserIdOrSystem());
        entity.setUpdateDt(new Timestamp(System.currentTimeMillis()));
    }

    private AccountEventCode findById(String eventKey) {
        String normalized = normalizeEventKey(eventKey);
        return accountEventCodeRepository.findById(normalized)
                .orElseThrow(() -> new WcsException("ACCOUNT_EVENT_CODE_NOT_FOUND", "会计事件配置不存在：" + normalized));
    }

    private Specification<AccountEventCode> buildSpec(AccountEventCodeQueryFilter filter) {
        return (root, query, cb) -> {
            if (!isCountQuery(query)) {
                query.orderBy(cb.asc(root.get("mainEventType")), cb.asc(root.get("amountCode")));
            }
            Predicate predicate = cb.conjunction();
            if (filter == null) {
                return predicate;
            }
            predicate = addLikePredicate(predicate, cb, root.get("eventKey"), filter.eventKey());
            predicate = addLikePredicate(predicate, cb, root.get("mainEventType"), filter.mainEventType());
            predicate = addLikePredicate(predicate, cb, root.get("mainEventDec"), filter.mainEventDec());
            predicate = addLikePredicate(predicate, cb, root.get("subEventType"), filter.subEventType());
            predicate = addLikePredicate(predicate, cb, root.get("subEventDec"), filter.subEventDec());
            predicate = addLikePredicate(predicate, cb, root.get("amountCode"), filter.amountCode());
            predicate = addLikePredicate(predicate, cb, root.get("amountDec"), filter.amountDec());
            predicate = addLikePredicate(predicate, cb, root.get("updateUserId"), filter.updateUserId());
            if (StringUtils.hasText(filter.updateDt())) {
                Expression<String> formattedDate = cb.function("TO_CHAR", String.class, root.get("updateDt"), cb.literal("YYYY-MM-DD"));
                predicate = cb.and(predicate, cb.like(cb.lower(formattedDate), "%" + filter.updateDt().trim().toLowerCase(Locale.ROOT) + "%"));
            }
            return predicate;
        };
    }

    private Predicate addLikePredicate(Predicate predicate, CriteriaBuilder cb, Path<String> path, String value) {
        if (!StringUtils.hasText(value)) {
            return predicate;
        }
        return cb.and(predicate, cb.like(cb.lower(path), "%" + value.trim().toLowerCase(Locale.ROOT) + "%"));
    }

    private AccountEventCodeDto toDto(AccountEventCode entity) {
        return new AccountEventCodeDto(
                blankToNull(entity.getEventKey()),
                blankToNull(entity.getMainEventType()),
                blankToNull(entity.getMainEventDec()),
                blankToNull(entity.getSubEventType()),
                blankToNull(entity.getSubEventDec()),
                blankToNull(entity.getAmountCode()),
                blankToNull(entity.getAmountDec()),
                blankToNull(entity.getUpdateUserId()),
                entity.getUpdateDt() == null ? null : DATE_FORMATTER.format(entity.getUpdateDt().toLocalDateTime().toLocalDate()));
    }

    private String normalizeEventKey(String value) {
        String normalized = requireText(value, "主键不能为空").toUpperCase(Locale.ROOT);
        if (normalized.length() > EVENT_KEY_MAX_LENGTH) {
            throw new WcsException("ACCOUNT_EVENT_CODE_INVALID_EVENT_KEY", "主键长度不能超过 50");
        }
        return normalized;
    }

    private String requireCode(String value, String emptyMessage) {
        String normalized = requireText(value, emptyMessage);
        if (normalized.length() > CODE_MAX_LENGTH) {
            throw new WcsException("ACCOUNT_EVENT_CODE_INVALID_CODE_LENGTH", "编号长度不能超过 10");
        }
        return normalized;
    }

    private String optionalDescription(String value, String maxLengthMessage) {
        String normalized = blankToNull(value);
        if (normalized != null && normalized.length() > DESC_MAX_LENGTH) {
            throw new WcsException("ACCOUNT_EVENT_CODE_INVALID_DESCRIPTION_LENGTH", maxLengthMessage);
        }
        return normalized;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("ACCOUNT_EVENT_CODE_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private static boolean isCountQuery(jakarta.persistence.criteria.CriteriaQuery<?> query) {
        return Long.class.equals(query.getResultType()) || long.class.equals(query.getResultType());
    }
}
