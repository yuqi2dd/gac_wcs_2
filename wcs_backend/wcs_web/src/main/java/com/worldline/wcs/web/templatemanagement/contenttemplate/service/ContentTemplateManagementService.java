package com.worldline.wcs.web.templatemanagement.contenttemplate.service;

import com.worldline.wcs.base.jpa.dataselector.DataSelectorRow;
import com.worldline.wcs.base.jpa.dataselector.DataSelectorRowRepository;
import com.worldline.wcs.base.jpa.legacycc.TmpTaskTypeAuthRepository;
import com.worldline.wcs.base.jpa.legacyframe.ContentTemplate;
import com.worldline.wcs.base.jpa.legacyframe.ContentTemplateRepository;
import com.worldline.wcs.base.jpa.legacyframe.ContentType;
import com.worldline.wcs.base.jpa.legacyframe.ContentTypeRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateDetailDto;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateListItem;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateOptionDto;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplatePreloadResponse;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateQueryFilter;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateQueryResponse;
import com.worldline.wcs.web.templatemanagement.smstemplate.dto.SmsTemplateSaveRequest;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ContentTemplateManagementService {

    private static final String DEFAULT_DISABLE_FLAG = "N";
    private static final Pattern INVALID_TEMPLATE_ID_PATTERN = Pattern.compile("[~'!@#$%^&*()\\-+=:]");
    private static final List<SmsTemplateOptionDto> DISABLE_FLAG_OPTIONS = List.of(
            new SmsTemplateOptionDto("Y", "Y"),
            new SmsTemplateOptionDto("N", "N"));
    private static final List<SmsTemplateOptionDto> PLACEHOLDER_OPTIONS = List.of(
            new SmsTemplateOptionDto("caseId", "caseId = 案件ID"),
            new SmsTemplateOptionDto("businessPartnerNme", "businessPartnerNme = 借款人"),
            new SmsTemplateOptionDto("genderSts", "genderSts = 称呼"),
            new SmsTemplateOptionDto("totalOdAmt", "totalOdAmt = 逾期应收款总计"),
            new SmsTemplateOptionDto("contractNo", "contractNo = 合同号"),
            new SmsTemplateOptionDto("paymentDd", "paymentDd = 合同还款日"),
            new SmsTemplateOptionDto("accountNbr", "accountNbr = 银行账号"));

    private final ContentTemplateRepository contentTemplateRepository;
    private final ContentTypeRepository contentTypeRepository;
    private final TmpTaskTypeAuthRepository tmpTaskTypeAuthRepository;
    private final DataSelectorRowRepository dataSelectorRowRepository;

    public ContentTemplateManagementService(
            ContentTemplateRepository contentTemplateRepository,
            ContentTypeRepository contentTypeRepository,
            TmpTaskTypeAuthRepository tmpTaskTypeAuthRepository,
            DataSelectorRowRepository dataSelectorRowRepository) {
        this.contentTemplateRepository = contentTemplateRepository;
        this.contentTypeRepository = contentTypeRepository;
        this.tmpTaskTypeAuthRepository = tmpTaskTypeAuthRepository;
        this.dataSelectorRowRepository = dataSelectorRowRepository;
    }

    @Transactional(readOnly = true)
    public SmsTemplateQueryResponse query(
            ContentTemplateManagementDefinition definition,
            Integer page,
            Integer size,
            SmsTemplateQueryFilter filter) {
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        String contentTypeName = resolveContentTypeName(definition);
        Page<ContentTemplate> result = contentTemplateRepository.findAll(
                buildSpec(definition, filter),
                PageRequest.of(pageNo - 1, pageSize));
        List<SmsTemplateListItem> items = result.getContent().stream()
                .map(item -> toListItem(item, contentTypeName, definition.showDisableFlag()))
                .toList();
        long totalCount = result.getTotalElements();
        int pages = result.getTotalPages();
        return new SmsTemplateQueryResponse(items, totalCount, pageNo, pageSize, pages, pageNo <= 1, pages == 0 || pageNo >= pages);
    }

    @Transactional(readOnly = true)
    public SmsTemplatePreloadResponse preAdd(ContentTemplateManagementDefinition definition) {
        return new SmsTemplatePreloadResponse(
                definition.contentTypeId(),
                resolveContentTypeName(definition),
                resolveDefaultDisableFlag(definition),
                definition.showDisableFlag() ? DISABLE_FLAG_OPTIONS : List.of(),
                PLACEHOLDER_OPTIONS,
                null);
    }

    @Transactional(readOnly = true)
    public SmsTemplatePreloadResponse preUpdate(ContentTemplateManagementDefinition definition, String id) {
        return new SmsTemplatePreloadResponse(
                definition.contentTypeId(),
                resolveContentTypeName(definition),
                resolveDefaultDisableFlag(definition),
                definition.showDisableFlag() ? DISABLE_FLAG_OPTIONS : List.of(),
                PLACEHOLDER_OPTIONS,
                toDetail(findTemplate(definition, id), definition.showDisableFlag(), definition));
    }

    @Transactional(readOnly = true)
    public SmsTemplateDetailDto detail(ContentTemplateManagementDefinition definition, String id) {
        return toDetail(findTemplate(definition, id), definition.showDisableFlag(), definition);
    }

    @Transactional
    public void create(ContentTemplateManagementDefinition definition, SmsTemplateSaveRequest request) {
        String contentTemplateId = validateTemplateId(request == null ? null : request.contentTemplateId());
        if (contentTemplateRepository.existsById(contentTemplateId)) {
            throw new WcsException("CONTENT_TEMPLATE_EXISTS", "模板代码已存在：" + contentTemplateId);
        }

        ContentTemplate entity = new ContentTemplate();
        entity.setContentTemplateId(contentTemplateId);
        entity.setContentType(definition.contentTypeId());
        applyEditableFields(entity, request, definition);
        contentTemplateRepository.save(entity);
    }

    @Transactional
    public void update(ContentTemplateManagementDefinition definition, SmsTemplateSaveRequest request) {
        String id = requireText(request == null ? null : request.id(), "模板代码不能为空");
        ContentTemplate entity = findTemplate(definition, id);
        applyEditableFields(entity, request, definition);
        contentTemplateRepository.save(entity);
        syncSelectorRowResultName(entity);
    }

    @Transactional
    public void delete(ContentTemplateManagementDefinition definition, String id) {
        ContentTemplate entity = findTemplate(definition, id);
        if (tmpTaskTypeAuthRepository.existsByContentTemplateId(entity.getContentTemplateId())) {
            throw new WcsException(
                    "CONTENT_TEMPLATE_IN_USE",
                    "模板已被渠道模板权限管理引用，无法删除：" + entity.getContentTemplateId());
        }
        contentTemplateRepository.delete(entity);
    }

    private void applyEditableFields(
            ContentTemplate entity,
            SmsTemplateSaveRequest request,
            ContentTemplateManagementDefinition definition) {
        entity.setContentTemplateName(validateTemplateName(request == null ? null : request.contentTemplateName()));
        entity.setContentTemplateDocument(validateTemplateDocument(request == null ? null : request.contentTemplateDocument()));
        entity.setDisableFlag(resolveDisableFlag(request == null ? null : request.disableFlag(), definition));
    }

    private ContentTemplate findTemplate(ContentTemplateManagementDefinition definition, String id) {
        String normalizedId = requireText(id, "模板代码不能为空");
        ContentTemplate entity = contentTemplateRepository.findById(normalizedId)
                .orElseThrow(() -> new WcsException(
                        "CONTENT_TEMPLATE_NOT_FOUND",
                        definition.templateDisplayName() + "不存在：" + normalizedId));
        if (!definition.contentTypeId().equals(blankToNull(entity.getContentType()))) {
            throw new WcsException(
                    "CONTENT_TEMPLATE_NOT_FOUND",
                    definition.templateDisplayName() + "不存在：" + normalizedId);
        }
        return entity;
    }

    private Specification<ContentTemplate> buildSpec(
            ContentTemplateManagementDefinition definition,
            SmsTemplateQueryFilter filter) {
        return (root, query, cb) -> {
            if (!isCountQuery(query)) {
                query.orderBy(cb.asc(root.get("contentTemplateId")));
            }

            Predicate predicate = cb.equal(root.get("contentType"), definition.contentTypeId());
            if (filter == null) {
                return predicate;
            }

            predicate = addLikePredicate(predicate, cb, root.get("contentTemplateId"), filter.contentTemplateId());
            predicate = addLikePredicate(predicate, cb, root.get("contentTemplateName"), filter.contentTemplateName());
            return predicate;
        };
    }

    private Predicate addLikePredicate(Predicate predicate, CriteriaBuilder cb, Path<String> path, String value) {
        if (!StringUtils.hasText(value)) {
            return predicate;
        }
        return cb.and(predicate, cb.like(cb.lower(path), "%" + value.trim().toLowerCase(Locale.ROOT) + "%"));
    }

    private SmsTemplateListItem toListItem(
            ContentTemplate entity,
            String contentTypeName,
            boolean showDisableFlag) {
        return new SmsTemplateListItem(
                blankToNull(entity.getContentTemplateId()),
                firstNonBlank(entity.getContentTemplateName(), entity.getContentTemplateNameEn(), entity.getContentTemplateId()),
                blankToNull(entity.getContentType()),
                contentTypeName,
                showDisableFlag ? blankToNull(entity.getDisableFlag()) : null);
    }

    private SmsTemplateDetailDto toDetail(
            ContentTemplate entity,
            boolean showDisableFlag,
            ContentTemplateManagementDefinition definition) {
        return new SmsTemplateDetailDto(
                blankToNull(entity.getContentTemplateId()),
                blankToNull(entity.getContentTemplateName()),
                definition.contentTypeId(),
                resolveContentTypeName(definition),
                blankToNull(entity.getContentTemplateDocument()),
                showDisableFlag ? blankToNull(entity.getDisableFlag()) : null);
    }

    private void syncSelectorRowResultName(ContentTemplate entity) {
        List<DataSelectorRow> rows = dataSelectorRowRepository.findByRowResult(entity.getContentTemplateId());
        if (rows.isEmpty()) {
            return;
        }
        for (DataSelectorRow row : rows) {
            row.setRowResultName(entity.getContentTemplateName());
        }
        dataSelectorRowRepository.saveAll(rows);
    }

    private String resolveContentTypeName(ContentTemplateManagementDefinition definition) {
        return contentTypeRepository.findById(definition.contentTypeId())
                .map(this::toContentTypeName)
                .orElse(definition.contentTypeId());
    }

    private String toContentTypeName(ContentType contentType) {
        return firstNonBlank(
                contentType.getContentTypeName(),
                contentType.getContentTypeNameEn(),
                contentType.getContentTypeId());
    }

    private String validateTemplateId(String value) {
        String normalized = requireText(value, "模板代码不能为空");
        if (normalized.length() != 8) {
            throw new WcsException("CONTENT_TEMPLATE_INVALID_ID", "模板代码必须为8位");
        }
        if (INVALID_TEMPLATE_ID_PATTERN.matcher(normalized).find()) {
            throw new WcsException("CONTENT_TEMPLATE_INVALID_ID", "模板代码包含非法字符");
        }
        return normalized;
    }

    private String validateTemplateName(String value) {
        String normalized = requireText(value, "模板名称不能为空");
        if (normalized.length() >= 30) {
            throw new WcsException("CONTENT_TEMPLATE_INVALID_NAME", "模板名称长度必须小于30");
        }
        return normalized;
    }

    private String validateTemplateDocument(String value) {
        String normalized = requireText(value, "模板内容不能为空");
        if (legacyTextLength(normalized) >= 500) {
            throw new WcsException("CONTENT_TEMPLATE_INVALID_DOCUMENT", "模板内容长度必须小于500");
        }
        return normalized;
    }

    private String resolveDisableFlag(String value, ContentTemplateManagementDefinition definition) {
        if (StringUtils.hasText(definition.forcedDisableFlag())) {
            return definition.forcedDisableFlag();
        }
        String normalized = requireText(value, "停用标识不能为空");
        if (!"Y".equals(normalized) && !"N".equals(normalized)) {
            throw new WcsException("CONTENT_TEMPLATE_INVALID_DISABLE_FLAG", "停用标识只能为 Y 或 N");
        }
        return normalized;
    }

    private String resolveDefaultDisableFlag(ContentTemplateManagementDefinition definition) {
        return StringUtils.hasText(definition.forcedDisableFlag())
                ? definition.forcedDisableFlag()
                : DEFAULT_DISABLE_FLAG;
    }

    private int legacyTextLength(String value) {
        int total = 0;
        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);
            total += current < 27 || current > 126 ? 2 : 1;
        }
        return total;
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("CONTENT_TEMPLATE_INVALID_REQUEST", message);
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
