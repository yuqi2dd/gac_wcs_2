package com.worldline.wcs.web.bizparameters.portfoliofreq;

import com.worldline.wcs.base.jpa.portfoliofreq.PortfolioFreq;
import com.worldline.wcs.base.jpa.portfoliofreq.PortfolioFreqRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.security.UserContext;
import com.worldline.wcs.base.jpa.taskcategory.entity.TaskCaseType;
import com.worldline.wcs.base.jpa.taskcategory.repository.TaskCaseTypeRepository;
import com.worldline.wcs.base.jpa.system.entity.User;
import com.worldline.wcs.base.jpa.system.repository.UserRepository;
import jakarta.persistence.EntityManager;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class PortfolioFreqService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final List<String> FIXED_ORDER = List.of("FIELD_COLL", "OUTSR_COLL", "LITIG_COLL");

    private final PortfolioFreqRepository portfolioFreqRepository;
    private final TaskCaseTypeRepository taskCaseTypeRepository;
    private final UserRepository userRepository;
    private final EntityManager entityManager;

    public PortfolioFreqService(
            PortfolioFreqRepository portfolioFreqRepository,
            TaskCaseTypeRepository taskCaseTypeRepository,
            UserRepository userRepository,
            EntityManager entityManager) {
        this.portfolioFreqRepository = portfolioFreqRepository;
        this.taskCaseTypeRepository = taskCaseTypeRepository;
        this.userRepository = userRepository;
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public PortfolioFreqQueryResponse query(Integer page, Integer size) {
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        List<PortfolioFreq> sorted = portfolioFreqRepository.findAll().stream()
                .sorted(Comparator
                        .comparingInt((PortfolioFreq item) -> fixedOrderIndex(item.getCaseTypeId()))
                        .thenComparing(PortfolioFreq::getCaseTypeId, Comparator.nullsLast(String::compareTo)))
                .toList();

        int total = sorted.size();
        int fromIndex = Math.min((pageNo - 1) * pageSize, total);
        int toIndex = Math.min(fromIndex + pageSize, total);
        List<PortfolioFreqDto> items = sorted.subList(fromIndex, toIndex).stream()
                .map(this::toDto)
                .toList();
        int pages = pageSize <= 0 ? 0 : (int) Math.ceil(total / (double) pageSize);
        return new PortfolioFreqQueryResponse(items, total, pageNo, pageSize, pages, pageNo <= 1, pages == 0 || pageNo >= pages);
    }

    @Transactional(readOnly = true)
    public PortfolioFreqDto detail(String caseTypeId) {
        return toDto(findById(caseTypeId));
    }

    @Transactional
    public void update(PortfolioFreqUpdateRequest request) {
        if (request == null) {
            throw new WcsException("PORTFOLIO_FREQ_INVALID_REQUEST", "Portfolio频率设置请求不能为空");
        }
        PortfolioFreq entity = findById(request.caseTypeId());
        entity.setPflFreq(normalizeFreq(request.pflFreq()));
        entity.setUpdateBy(UserContext.currentUserIdOrSystem());
        entity.setUpdateTime(new Timestamp(System.currentTimeMillis()));
        portfolioFreqRepository.save(entity);
        entityManager.flush();
    }

    private PortfolioFreq findById(String caseTypeId) {
        String normalized = requireText(caseTypeId, "催收阶段不能为空");
        return portfolioFreqRepository.findById(normalized)
                .orElseThrow(() -> new WcsException("PORTFOLIO_FREQ_NOT_FOUND", "Portfolio频率设置不存在：" + normalized));
    }

    private PortfolioFreqDto toDto(PortfolioFreq entity) {
        String caseTypeKey = blankToNull(entity.getCaseTypeId());
        TaskCaseType caseType = StringUtils.hasText(caseTypeKey)
                ? taskCaseTypeRepository.findById(caseTypeKey).orElse(null)
                : null;
        User user = StringUtils.hasText(entity.getUpdateBy())
                ? userRepository.findById(entity.getUpdateBy().trim()).orElse(null)
                : null;
        String caseTypeNameCn = caseType == null ? null : blankToNull(caseType.getCaseTypeNameCn());
        String caseTypeNameEn = caseType == null ? null : blankToNull(caseType.getCaseTypeNameEn());
        String updateUserNameCn = user == null ? null : blankToNull(user.getUserNameCn());
        String updateUserNameEn = user == null ? null : blankToNull(user.getUserNameEn());
        String caseTypeDisplay = defaultText(resolveI18nText(caseTypeNameCn, caseTypeNameEn), caseTypeKey);
        String updateUserDisplay = defaultText(resolveI18nText(updateUserNameCn, updateUserNameEn), blankToNull(entity.getUpdateBy()));
        return new PortfolioFreqDto(
                blankToNull(entity.getCaseTypeId()),
                caseTypeNameCn,
                caseTypeNameEn,
                caseTypeDisplay,
                entity.getPflFreq(),
                blankToNull(entity.getUpdateBy()),
                updateUserNameCn,
                updateUserNameEn,
                updateUserDisplay,
                entity.getUpdateTime() == null ? null : DATE_TIME_FORMATTER.format(entity.getUpdateTime().toLocalDateTime()));
    }

    private String resolveI18nText(String zhValue, String enValue) {
        String zhText = blankToNull(zhValue);
        String enText = blankToNull(enValue);
        Locale locale = LocaleContextHolder.getLocale();
        if (Locale.US.equals(locale) && StringUtils.hasText(enText)) {
            return enText;
        }
        return StringUtils.hasText(zhText) ? zhText : enText;
    }

    private int fixedOrderIndex(String caseTypeId) {
        String normalized = blankToNull(caseTypeId);
        int index = FIXED_ORDER.indexOf(normalized);
        return index >= 0 ? index : FIXED_ORDER.size();
    }

    private Integer normalizeFreq(Integer value) {
        if (value == null) {
            throw new WcsException("PORTFOLIO_FREQ_INVALID_FREQ", "频率（天数）不能为空");
        }
        if (value < 1 || value > 999) {
            throw new WcsException("PORTFOLIO_FREQ_INVALID_FREQ", "频率（天数）必须在1到999之间");
        }
        return value;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("PORTFOLIO_FREQ_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String defaultText(String value, String fallback) {
        return StringUtils.hasText(value) ? value : fallback;
    }
}
