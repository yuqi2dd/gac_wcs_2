package com.worldline.wcs.web.bizparameters.useragent.service;

import com.worldline.wcs.base.jpa.legacycss.UserAgent;
import com.worldline.wcs.base.jpa.legacycss.UserAgentRepository;
import com.worldline.wcs.base.jpa.system.User;
import com.worldline.wcs.base.jpa.system.UserRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.security.UserContext;
import com.worldline.wcs.web.bizparameters.useragent.dto.UserAgentDto;
import com.worldline.wcs.web.bizparameters.useragent.dto.UserAgentOption;
import com.worldline.wcs.web.bizparameters.useragent.dto.UserAgentPreAddResponse;
import com.worldline.wcs.web.bizparameters.useragent.dto.UserAgentPreUpdateResponse;
import com.worldline.wcs.web.bizparameters.useragent.dto.UserAgentQueryFilter;
import com.worldline.wcs.web.bizparameters.useragent.dto.UserAgentQueryResponse;
import com.worldline.wcs.web.bizparameters.useragent.dto.UserAgentRemoveRequest;
import com.worldline.wcs.web.bizparameters.useragent.dto.UserAgentSaveRequest;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 催收员坐席映射业务服务：查询、新增查重、编辑、删除，以及未映射用户下拉。
 */
@Service
public class UserAgentService {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int AGENT_ID_MAX_LENGTH = 35;
    private static final int PHONE_NUM_MAX_LENGTH = 15;
    private static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    private final UserAgentRepository userAgentRepository;
    private final UserRepository userRepository;

    public UserAgentService(UserAgentRepository userAgentRepository, UserRepository userRepository) {
        this.userAgentRepository = userAgentRepository;
        this.userRepository = userRepository;
    }

    /**
     * 分页查询坐席映射，支持按用户、坐席工号、话机号码模糊过滤。
     */
    @Transactional(readOnly = true)
    public UserAgentQueryResponse query(Integer page, Integer size, UserAgentQueryFilter filter) {
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? DEFAULT_PAGE_SIZE : size;
        Page<UserAgent> result = userAgentRepository.findAll(
                buildSpec(filter),
                PageRequest.of(pageNo - 1, pageSize, Sort.by(Sort.Order.asc("userId"), Sort.Order.asc("seq"))));
        List<UserAgentDto> items = result.getContent().stream().map(this::toDto).toList();
        int totalPages = result.getTotalPages();
        return new UserAgentQueryResponse(
                items,
                result.getTotalElements(),
                pageNo,
                pageSize,
                totalPages,
                pageNo <= 1,
                totalPages == 0 || pageNo >= totalPages);
    }

    /**
     * 新增前置：返回尚未建立映射的系统用户，避免同一催收员重复建映射。
     */
    @Transactional(readOnly = true)
    public UserAgentPreAddResponse preAdd() {
        List<String> userIds = userAgentRepository.findUnmappedUserIds().stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .toList();
        Map<String, User> userMap = loadUsers(Set.copyOf(userIds));
        List<UserAgentOption> users =
                userIds.stream().map(id -> toUserOption(id, userMap.get(id))).toList();
        return new UserAgentPreAddResponse(users);
    }

    /**
     * 新增映射；同一 userId 只允许一条记录。
     */
    @Transactional
    public void add(UserAgentSaveRequest request) {
        String userId = requireText(request == null ? null : request.userId(), "催收员不能为空");
        // 与旧系统 userAgentExists 一致：一个催收员只能绑定一条坐席映射
        if (userAgentRepository.existsByUserId(userId)) {
            throw new WcsException("USER_AGENT_EXISTS", "催收员坐席映射已存在：" + userId);
        }
        UserAgent entity = new UserAgent();
        entity.setUserId(userId);
        applyMutableFields(entity, request);
        touchAudit(entity);
        userAgentRepository.save(entity);
    }

    /**
     * 编辑前置：加载当前映射供表单回填。
     */
    @Transactional(readOnly = true)
    public UserAgentPreUpdateResponse preUpdate(Integer seq) {
        return new UserAgentPreUpdateResponse(toDto(findBySeq(seq)));
    }

    /**
     * 更新坐席工号与话机号码；催收员不可变更。
     */
    @Transactional
    public void update(UserAgentSaveRequest request) {
        if (request == null || request.seq() == null) {
            throw new WcsException("USER_AGENT_INVALID_REQUEST", "主键不能为空");
        }
        UserAgent entity = findBySeq(request.seq());
        applyMutableFields(entity, request);
        touchAudit(entity);
        userAgentRepository.save(entity);
    }

    /**
     * 按主键查看详情。
     */
    @Transactional(readOnly = true)
    public UserAgentDto viewDetail(Integer seq) {
        return toDto(findBySeq(seq));
    }

    /**
     * 按主键删除映射。
     */
    @Transactional
    public void remove(UserAgentRemoveRequest request) {
        if (request == null || request.seq() == null) {
            throw new WcsException("USER_AGENT_INVALID_REQUEST", "主键不能为空");
        }
        userAgentRepository.delete(findBySeq(request.seq()));
    }

    private void applyMutableFields(UserAgent entity, UserAgentSaveRequest request) {
        if (request == null) {
            throw new WcsException("USER_AGENT_INVALID_REQUEST", "催收员坐席映射请求不能为空");
        }
        String agentId = requireText(request.agentId(), "AD域用户名不能为空");
        if (agentId.length() > AGENT_ID_MAX_LENGTH) {
            throw new WcsException("USER_AGENT_INVALID_AGENT_ID", "AD域用户名长度不能超过 35");
        }
        String phoneNum = requireText(request.phoneNum(), "话机号码不能为空");
        if (phoneNum.length() > PHONE_NUM_MAX_LENGTH) {
            throw new WcsException("USER_AGENT_INVALID_PHONE_NUM", "话机号码长度不能超过 15");
        }
        entity.setAgentId(agentId);
        entity.setPhoneNum(phoneNum);
    }

    private void touchAudit(UserAgent entity) {
        entity.setModifyUser(UserContext.currentUserIdOrSystem());
        entity.setModifyDatetime(new Date());
    }

    private UserAgent findBySeq(Integer seq) {
        if (seq == null) {
            throw new WcsException("USER_AGENT_INVALID_REQUEST", "主键不能为空");
        }
        return userAgentRepository
                .findById(seq)
                .orElseThrow(() -> new WcsException("USER_AGENT_NOT_FOUND", "催收员坐席映射不存在：" + seq));
    }

    private Specification<UserAgent> buildSpec(UserAgentQueryFilter filter) {
        return (root, query, cb) -> {
            Predicate predicate = cb.conjunction();
            if (filter == null) {
                return predicate;
            }
            predicate = addLikePredicate(predicate, cb, root.get("userId"), filter.userId());
            predicate = addLikePredicate(predicate, cb, root.get("agentId"), filter.agentId());
            predicate = addLikePredicate(predicate, cb, root.get("phoneNum"), filter.phoneNum());
            return predicate;
        };
    }

    private Predicate addLikePredicate(Predicate predicate, CriteriaBuilder cb, Path<String> path, String value) {
        if (!StringUtils.hasText(value)) {
            return predicate;
        }
        return cb.and(predicate, cb.like(cb.lower(path), "%" + value.trim().toLowerCase(Locale.ROOT) + "%"));
    }

    private UserAgentDto toDto(UserAgent entity) {
        SimpleDateFormat formatter = new SimpleDateFormat(DATE_TIME_PATTERN);
        return new UserAgentDto(
                entity.getSeq(),
                blankToNull(entity.getUserId()),
                blankToNull(entity.getAgentId()),
                blankToNull(entity.getPhoneNum()),
                blankToNull(entity.getModifyUser()),
                entity.getModifyDatetime() == null ? null : formatter.format(entity.getModifyDatetime()));
    }

    private UserAgentOption toUserOption(String userId, User user) {
        String cn = user == null ? null : blankToNull(user.getUserNameCn());
        String en = user == null ? null : blankToNull(user.getUserNameEn());
        return new UserAgentOption(userId, cn, en, i18nOrFallback(cn, en, userId));
    }

    private Map<String, User> loadUsers(Set<String> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Map.of();
        }
        return userRepository.findAllById(userIds).stream()
                .filter(user -> StringUtils.hasText(user.getUserId()))
                .collect(Collectors.toMap(
                        user -> user.getUserId().trim(), user -> user, (left, right) -> left, LinkedHashMap::new));
    }

    private String i18nOrFallback(String cn, String en, String fallback) {
        Locale locale = LocaleContextHolder.getLocale();
        boolean english = locale != null && "en".equalsIgnoreCase(locale.getLanguage());
        if (english) {
            return StringUtils.hasText(en) ? en : (StringUtils.hasText(cn) ? cn : fallback);
        }
        return StringUtils.hasText(cn) ? cn : (StringUtils.hasText(en) ? en : fallback);
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("USER_AGENT_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
