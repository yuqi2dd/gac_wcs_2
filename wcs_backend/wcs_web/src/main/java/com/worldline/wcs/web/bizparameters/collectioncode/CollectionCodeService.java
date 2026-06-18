package com.worldline.wcs.web.bizparameters.collectioncode;

import com.worldline.wcs.base.jpa.collectioncode.CollectionCode;
import com.worldline.wcs.base.jpa.collectioncode.CollectionCodeRepository;
import com.worldline.wcs.base.model.WcsException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CollectionCodeService {

    private static final Pattern COLLECTION_CODE_ID_PATTERN = Pattern.compile("^[A-Za-z0-9]{8}$");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final CollectionCodeRepository collectionCodeRepository;

    public CollectionCodeService(CollectionCodeRepository collectionCodeRepository) {
        this.collectionCodeRepository = collectionCodeRepository;
    }

    @Transactional(readOnly = true)
    public CollectionCodeQueryResponse query(Integer page, Integer size) {
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        Page<CollectionCode> result = collectionCodeRepository.findAll(
                PageRequest.of(pageNo - 1, pageSize, Sort.by(Sort.Direction.ASC, "collectionCodeId")));
        List<CollectionCodeDto> items = result.getContent().stream().map(this::toDto).toList();
        return new CollectionCodeQueryResponse(
                items,
                result.getTotalElements(),
                pageNo,
                pageSize,
                result.getTotalPages(),
                result.isFirst(),
                result.isLast());
    }

    @Transactional
    public void create(CollectionCodeSaveRequest request, String operator) {
        String collectionCodeId = requireCollectionCodeId(request.collectionCodeId());
        if (collectionCodeRepository.existsById(collectionCodeId)) {
            throw new WcsException("COLLECTION_CODE_EXISTS", "催收代码已存在：" + collectionCodeId);
        }
        CollectionCode entity = new CollectionCode();
        entity.setCollectionCodeId(collectionCodeId);
        applyFields(entity, request, operator);
        collectionCodeRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public CollectionCodeDto detail(String collectionCodeId) {
        return toDto(findById(collectionCodeId));
    }

    @Transactional(readOnly = true)
    public CollectionCodePreUpdateResponse preUpdate(String collectionCodeId) {
        return new CollectionCodePreUpdateResponse(toDto(findById(collectionCodeId)));
    }

    @Transactional
    public void update(CollectionCodeSaveRequest request, String operator) {
        CollectionCode entity = findById(request.collectionCodeId());
        applyFields(entity, request, operator);
        collectionCodeRepository.save(entity);
    }

    @Transactional
    public void remove(CollectionCodeRemoveRequest request) {
        List<String> ids = normalizeIds(request == null ? null : request.collectionCodeId(), "collection code");
        try {
            collectionCodeRepository.deleteAllByIdInBatch(ids);
            collectionCodeRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new WcsException("COLLECTION_CODE_IN_USE", "催收代码已被引用，无法删除");
        }
    }

    private void applyFields(CollectionCode entity, CollectionCodeSaveRequest request, String operator) {
        entity.setCollectionCodeName(requireName(request.collectionCodeName()));
        entity.setCollectionCodeComment(requireComment(request.collectionCodeComment()));
        entity.setIsEffectable(normalizeRequiredFlag(request.isEffectable(), "COLLECTION_CODE_INVALID_EFFECTABLE", "是否有效只能是 Y 或 N"));
        entity.setIsPtpAmount(normalizeRequiredFlag(request.isPtpAmount(), "COLLECTION_CODE_INVALID_PTP_AMOUNT", "是否具有承诺金额属性只能是 Y 或 N"));
        entity.setAppointmentDay(normalizeAppointmentDay(request.appointmentDay()));
        entity.setBlPhoneColl(normalizeOptionalFlag(request.blPhoneColl()));
        entity.setBlFieldColl(normalizeOptionalFlag(request.blFieldColl()));
        entity.setBlOutsrColl(normalizeOptionalFlag(request.blOutsrColl()));
        entity.setBlLitigColl(normalizeOptionalFlag(request.blLitigColl()));
        entity.setBlPreWrtoff(normalizeOptionalFlag(request.blPreWrtoff()));
        entity.setBlOtherBowl(normalizeOptionalFlag(request.blOtherBowl()));
        entity.setBlRepossCol(normalizeOptionalFlag(request.blRepossCol()));
        entity.setBlInfRepair(normalizeOptionalFlag(request.blInfRepair()));
        entity.setScore(entity.getScore() == null ? 1 : entity.getScore());
        entity.setIsContactable(normalizeDefaultFlag(entity.getIsContactable(), "Y"));
        entity.setIsStatble(normalizeDefaultFlag(entity.getIsStatble(), "Y"));
        entity.setTimeUnit(normalizeTimeUnit(entity.getTimeUnit()));
        entity.setModifyUser(blankToNull(operator));
        entity.setModifyDatetime(new Timestamp(System.currentTimeMillis()));
    }

    private CollectionCode findById(String collectionCodeId) {
        String normalized = requireText(collectionCodeId, "催收代码不能为空");
        return collectionCodeRepository.findById(normalized)
                .orElseThrow(() -> new WcsException("COLLECTION_CODE_NOT_FOUND", "催收代码不存在：" + normalized));
    }

    private CollectionCodeDto toDto(CollectionCode entity) {
        return new CollectionCodeDto(
                blankToNull(entity.getCollectionCodeId()),
                blankToNull(entity.getCollectionCodeName()),
                resolveI18nText(entity.getCollectionCodeName(), entity.getCollectionCodeNameEn()),
                blankToNull(entity.getCollectionCodeComment()),
                resolveI18nText(entity.getCollectionCodeComment(), entity.getCollectionCodeCommentEn()),
                normalizeDefaultFlag(entity.getIsEffectable(), "Y"),
                normalizeDefaultFlag(entity.getIsPtpAmount(), "N"),
                entity.getAppointmentDay(),
                normalizeOptionalFlag(entity.getBlPhoneColl()),
                normalizeOptionalFlag(entity.getBlFieldColl()),
                normalizeOptionalFlag(entity.getBlOutsrColl()),
                normalizeOptionalFlag(entity.getBlLitigColl()),
                normalizeOptionalFlag(entity.getBlPreWrtoff()),
                normalizeOptionalFlag(entity.getBlOtherBowl()),
                normalizeOptionalFlag(entity.getBlRepossCol()),
                normalizeOptionalFlag(entity.getBlInfRepair()),
                blankToNull(entity.getModifyUser()),
                entity.getModifyDatetime() == null ? null : DATE_TIME_FORMATTER.format(entity.getModifyDatetime().toLocalDateTime()));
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

    private List<String> normalizeIds(List<String> values, String label) {
        if (values == null || values.isEmpty()) {
            throw new WcsException("COLLECTION_CODE_INVALID_REQUEST", "未提供 " + label + " 编号");
        }
        return values.stream().map(value -> requireText(value, "催收代码不能为空")).distinct().toList();
    }

    private String requireCollectionCodeId(String value) {
        String normalized = requireText(value, "催收代码不能为空");
        if (!COLLECTION_CODE_ID_PATTERN.matcher(normalized).matches()) {
            throw new WcsException("COLLECTION_CODE_INVALID_ID", "催收代码必须为 8 位字母或数字");
        }
        return normalized;
    }

    private String requireName(String value) {
        String normalized = requireText(value, "催收代码名称不能为空");
        if (normalized.length() > 15) {
            throw new WcsException("COLLECTION_CODE_INVALID_NAME", "催收代码名称长度不能超过 15");
        }
        return normalized;
    }

    private String requireComment(String value) {
        String normalized = requireText(value, "催收代码备注不能为空");
        if (normalized.length() > 60) {
            throw new WcsException("COLLECTION_CODE_INVALID_COMMENT", "催收代码备注长度不能超过 60");
        }
        return normalized;
    }

    private Integer normalizeAppointmentDay(Integer value) {
        if (value == null) {
            return 0;
        }
        if (value < 0) {
            throw new WcsException("COLLECTION_CODE_INVALID_APPOINTMENT_DAY", "约会天数必须为非负整数");
        }
        return value;
    }

    private String normalizeRequiredFlag(String value, String code, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException(code, message);
        }
        return normalizeFlagValue(value, code, message);
    }

    private String normalizeOptionalFlag(String value) {
        if (!StringUtils.hasText(value)) {
            return "N";
        }
        return normalizeFlagValue(value, "COLLECTION_CODE_INVALID_CASE_TYPE_FLAG", "所属案件类型标记只能是 Y 或 N");
    }

    private String normalizeDefaultFlag(String value, String defaultValue) {
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        return normalizeFlagValue(value, "COLLECTION_CODE_INVALID_FLAG", "标记只能是 Y 或 N");
    }

    private String normalizeFlagValue(String value, String code, String message) {
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        if (!normalized.equals("Y") && !normalized.equals("N")) {
            throw new WcsException(code, message);
        }
        return normalized;
    }

    private String normalizeTimeUnit(String value) {
        if (!StringUtils.hasText(value)) {
            return "d";
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        if (!normalized.equals("d")) {
            throw new WcsException("COLLECTION_CODE_INVALID_TIME_UNIT", "时间单位只能是 d");
        }
        return normalized;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("COLLECTION_CODE_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
