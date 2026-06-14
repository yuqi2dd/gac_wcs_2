package com.worldline.wcs.web.system.terminaluser.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.security.UserContext;
import com.worldline.wcs.web.system.terminaluser.dto.TerminalUserCheckAddResponse;
import com.worldline.wcs.web.system.terminaluser.dto.TerminalUserCreateRequest;
import com.worldline.wcs.web.system.terminaluser.dto.TerminalUserDetailResponse;
import com.worldline.wcs.web.system.terminaluser.dto.TerminalUserOption;
import com.worldline.wcs.web.system.terminaluser.dto.TerminalUserPreAddResponse;
import com.worldline.wcs.web.system.terminaluser.dto.TerminalUserQueryFilter;
import com.worldline.wcs.web.system.terminaluser.dto.TerminalUserQueryResponse;
import com.worldline.wcs.web.system.terminaluser.dto.TerminalUserRow;
import com.worldline.wcs.web.system.terminaluser.dto.TerminalUserUpdateRequest;
import com.worldline.wcs.web.system.terminaluser.entity.TerminalUser;
import com.worldline.wcs.web.system.terminaluser.repository.TerminalUserRepository;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class TerminalUserService {

    private static final List<String> YES_NO_VALUES = List.of("Y", "N");
    private static final List<TerminalUserOption> VALID_OPTIONS = List.of(
            new TerminalUserOption("Y", "有效"),
            new TerminalUserOption("N", "无效"));
    private static final List<TerminalUserOption> MONITOR_OPTIONS = List.of(
            new TerminalUserOption("Y", "监控"),
            new TerminalUserOption("N", "不监控"));
    private static final List<TerminalUserOption> LEADER_OPTIONS = List.of(
            new TerminalUserOption("Y", "主管"),
            new TerminalUserOption("N", "非主管"));

    private final TerminalUserRepository terminalUserRepository;

    public TerminalUserService(TerminalUserRepository terminalUserRepository) {
        this.terminalUserRepository = terminalUserRepository;
    }

    @Transactional(readOnly = true)
    public TerminalUserQueryResponse query(Integer page, Integer size, TerminalUserQueryFilter filter) {
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        Page<TerminalUser> result = terminalUserRepository.findAll(
                buildSpec(filter),
                PageRequest.of(pageNo - 1, pageSize, Sort.by("userId").ascending().and(Sort.by("terminalId").ascending()).and(Sort.by("id").ascending())));
        int pages = result.getTotalPages();
        return new TerminalUserQueryResponse(
                result.getContent().stream().map(this::toRow).toList(),
                result.getTotalElements(),
                pageNo,
                pageSize,
                pages,
                pageNo <= 1,
                pages == 0 || pageNo >= pages);
    }

    @Transactional(readOnly = true)
    public TerminalUserPreAddResponse preAdd() {
        return new TerminalUserPreAddResponse(VALID_OPTIONS, MONITOR_OPTIONS, LEADER_OPTIONS);
    }

    @Transactional(readOnly = true)
    public TerminalUserDetailResponse preUpdate(String id) {
        TerminalUser terminalUser = getById(id);
        return new TerminalUserDetailResponse(
                terminalUser.getId(),
                blankToNull(terminalUser.getUserId()),
                blankToNull(terminalUser.getTerminalId()),
                blankToNull(terminalUser.getPositionId()),
                blankToNull(terminalUser.getIsValid()),
                blankToNull(terminalUser.getIsMonitor()),
                blankToNull(terminalUser.getIsLeader()),
                blankToNull(terminalUser.getCreateUser()),
                terminalUser.getCreateDatetime(),
                blankToNull(terminalUser.getUpdateUser()),
                terminalUser.getUpdateDatetime());
    }

    @Transactional
    public void create(TerminalUserCreateRequest req) {
        if (req == null) {
            throw new WcsException("TERMINAL_USER_INVALID_REQUEST", "request body is required");
        }
        String userId = requireText(req.getUserId(), "userId is required");
        String terminalId = requireText(req.getTerminalId(), "terminalId is required");
        assertDuplicate(userId, terminalId, null);

        TerminalUser terminalUser = new TerminalUser();
        terminalUser.setId(UUID.randomUUID().toString().replace("-", ""));
        terminalUser.setUserId(userId);
        terminalUser.setTerminalId(terminalId);
        terminalUser.setPositionId(requireText(req.getPositionId(), "positionId is required"));
        terminalUser.setIsValid(validateYesNo(req.getIsValid(), "isValid"));
        terminalUser.setIsMonitor(validateYesNo(req.getIsMonitor(), "isMonitor"));
        terminalUser.setIsLeader(validateYesNo(req.getIsLeader(), "isLeader"));
        terminalUser.setCreateUser(UserContext.currentUserIdOrSystem());
        terminalUser.setCreateDatetime(LocalDateTime.now());
        terminalUserRepository.save(terminalUser);
    }

    @Transactional
    public void update(TerminalUserUpdateRequest req) {
        if (req == null) {
            throw new WcsException("TERMINAL_USER_INVALID_REQUEST", "request body is required");
        }
        String id = requireText(req.getId(), "id is required");
        TerminalUser terminalUser = getById(id);
        String userId = requireText(req.getUserId(), "userId is required");
        String terminalId = requireText(req.getTerminalId(), "terminalId is required");
        assertDuplicate(userId, terminalId, id);

        terminalUser.setUserId(userId);
        terminalUser.setTerminalId(terminalId);
        terminalUser.setPositionId(requireText(req.getPositionId(), "positionId is required"));
        terminalUser.setIsValid(validateYesNo(req.getIsValid(), "isValid"));
        terminalUser.setIsMonitor(validateYesNo(req.getIsMonitor(), "isMonitor"));
        terminalUser.setIsLeader(validateYesNo(req.getIsLeader(), "isLeader"));
        terminalUser.setUpdateUser(UserContext.currentUserIdOrSystem());
        terminalUser.setUpdateDatetime(LocalDateTime.now());
        terminalUserRepository.save(terminalUser);
    }

    @Transactional
    public void delete(String id) {
        terminalUserRepository.delete(getById(id));
    }

    @Transactional(readOnly = true)
    public TerminalUserCheckAddResponse checkAdd(String userId, String terminalId, String excludeId) {
        long count = terminalUserRepository.countDuplicate(
                requireText(userId, "userId is required"),
                requireText(terminalId, "terminalId is required"),
                blankToNull(excludeId));
        return new TerminalUserCheckAddResponse(count > 0 ? "Y" : "N");
    }

    private Specification<TerminalUser> buildSpec(TerminalUserQueryFilter filter) {
        return (root, query, cb) -> {
            Predicate predicate = cb.conjunction();
            if (filter == null) {
                return predicate;
            }
            predicate = addLikePredicate(predicate, cb, root.get("userId"), filter.userId());
            predicate = addLikePredicate(predicate, cb, root.get("terminalId"), filter.terminalId());
            predicate = addLikePredicate(predicate, cb, root.get("positionId"), filter.positionId());
            predicate = addEqualPredicate(predicate, cb, root.get("isValid"), validateOptionalYesNo(filter.isValid()));
            return predicate;
        };
    }

    private Predicate addLikePredicate(
            Predicate predicate,
            jakarta.persistence.criteria.CriteriaBuilder cb,
            jakarta.persistence.criteria.Path<String> path,
            String value) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return predicate;
        }
        return cb.and(predicate, cb.like(cb.lower(path), "%" + normalized.toLowerCase() + "%"));
    }

    private Predicate addEqualPredicate(
            Predicate predicate,
            jakarta.persistence.criteria.CriteriaBuilder cb,
            jakarta.persistence.criteria.Path<String> path,
            String value) {
        if (value == null) {
            return predicate;
        }
        return cb.and(predicate, cb.equal(path, value));
    }

    private TerminalUserRow toRow(TerminalUser terminalUser) {
        return new TerminalUserRow(
                terminalUser.getId(),
                blankToNull(terminalUser.getUserId()),
                blankToNull(terminalUser.getTerminalId()),
                blankToNull(terminalUser.getPositionId()),
                blankToNull(terminalUser.getIsValid()),
                blankToNull(terminalUser.getIsMonitor()),
                blankToNull(terminalUser.getIsLeader()),
                blankToNull(terminalUser.getCreateUser()),
                terminalUser.getCreateDatetime(),
                blankToNull(terminalUser.getUpdateUser()),
                terminalUser.getUpdateDatetime());
    }

    private void assertDuplicate(String userId, String terminalId, String excludeId) {
        if (terminalUserRepository.countDuplicate(userId, terminalId, excludeId) > 0) {
            throw new WcsException("TERMINAL_USER_EXISTS", "Terminal user already exists for the same userId and terminalId");
        }
    }

    private TerminalUser getById(String id) {
        String normalizedId = requireText(id, "id is required");
        return terminalUserRepository.findById(normalizedId)
                .orElseThrow(() -> new WcsException("TERMINAL_USER_NOT_FOUND", "Terminal user not found: " + normalizedId));
    }

    private String validateYesNo(String value, String field) {
        String normalized = requireText(value, field + " is required").toUpperCase();
        if (!YES_NO_VALUES.contains(normalized)) {
            throw new WcsException("TERMINAL_USER_INVALID_VALUE", field + " is invalid: " + value);
        }
        return normalized;
    }

    private String validateOptionalYesNo(String value) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            return null;
        }
        return validateYesNo(normalized, "isValid");
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("TERMINAL_USER_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
