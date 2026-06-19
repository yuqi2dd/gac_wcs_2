package com.worldline.wcs.web.templatemanagement.channeltemplateauth.service;

import com.worldline.wcs.base.jpa.legacycc.TmpTaskTypeAuth;
import com.worldline.wcs.base.jpa.legacycc.TmpTaskTypeAuthRepository;
import com.worldline.wcs.base.jpa.legacyframe.ContentTemplate;
import com.worldline.wcs.base.jpa.legacyframe.ContentTemplateRepository;
import com.worldline.wcs.base.jpa.legacyframe.ContentType;
import com.worldline.wcs.base.jpa.legacyframe.ContentTypeRepository;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategory;
import com.worldline.wcs.base.jpa.taskcategory.TaskCategoryRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.templatemanagement.channeltemplateauth.dto.ChannelTemplateAuthDetailDto;
import com.worldline.wcs.web.templatemanagement.channeltemplateauth.dto.ChannelTemplateAuthListItem;
import com.worldline.wcs.web.templatemanagement.channeltemplateauth.dto.ChannelTemplateAuthOptionDto;
import com.worldline.wcs.web.templatemanagement.channeltemplateauth.dto.ChannelTemplateAuthPreloadResponse;
import com.worldline.wcs.web.templatemanagement.channeltemplateauth.dto.ChannelTemplateAuthQueryResponse;
import com.worldline.wcs.web.templatemanagement.channeltemplateauth.dto.ChannelTemplateAuthSaveRequest;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ChannelTemplateAuthService {

    private static final String EXCLUDED_CASE_TYPE_ID = "ENDC";
    private static final String EXCLUDED_CONTENT_TYPE_ID = "1002";

    private final TmpTaskTypeAuthRepository tmpTaskTypeAuthRepository;
    private final TaskCategoryRepository taskCategoryRepository;
    private final ContentTypeRepository contentTypeRepository;
    private final ContentTemplateRepository contentTemplateRepository;

    public ChannelTemplateAuthService(
            TmpTaskTypeAuthRepository tmpTaskTypeAuthRepository,
            TaskCategoryRepository taskCategoryRepository,
            ContentTypeRepository contentTypeRepository,
            ContentTemplateRepository contentTemplateRepository) {
        this.tmpTaskTypeAuthRepository = tmpTaskTypeAuthRepository;
        this.taskCategoryRepository = taskCategoryRepository;
        this.contentTypeRepository = contentTypeRepository;
        this.contentTemplateRepository = contentTemplateRepository;
    }

    @Transactional(readOnly = true)
    public ChannelTemplateAuthQueryResponse query(Integer page, Integer size) {
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        DictionaryBundle dictionaries = loadDictionaries();

        List<ChannelTemplateAuthListItem> allItems = tmpTaskTypeAuthRepository.findAll().stream()
                .map(entity -> toListItem(entity, dictionaries))
                .sorted(Comparator
                        .comparing(ChannelTemplateAuthListItem::taskCategoryName, Comparator.nullsLast(String::compareTo))
                        .reversed()
                        .thenComparing(ChannelTemplateAuthListItem::contentTemplateName, Comparator.nullsLast(String::compareTo))
                        .thenComparing(ChannelTemplateAuthListItem::id, Comparator.nullsLast(String::compareTo)))
                .toList();

        long total = allItems.size();
        int pages = total == 0 ? 0 : (int) Math.ceil((double) total / pageSize);
        int fromIndex = Math.max(0, (pageNo - 1) * pageSize);
        int toIndex = Math.min(allItems.size(), fromIndex + pageSize);
        List<ChannelTemplateAuthListItem> pageItems = fromIndex >= allItems.size()
                ? List.of()
                : allItems.subList(fromIndex, toIndex);

        return new ChannelTemplateAuthQueryResponse(
                pageItems,
                total,
                pageNo,
                pageSize,
                pages,
                pageNo <= 1,
                pages == 0 || pageNo >= pages);
    }

    @Transactional(readOnly = true)
    public ChannelTemplateAuthPreloadResponse preAdd() {
        DictionaryBundle dictionaries = loadDictionaries();
        return new ChannelTemplateAuthPreloadResponse(
                dictionaries.taskCategoryOptions(),
                dictionaries.contentTypeOptions(),
                dictionaries.contentTemplateOptions(),
                null);
    }

    @Transactional(readOnly = true)
    public ChannelTemplateAuthPreloadResponse preUpdate(String id) {
        DictionaryBundle dictionaries = loadDictionaries();
        TmpTaskTypeAuth entity = findEntity(id);
        return new ChannelTemplateAuthPreloadResponse(
                dictionaries.taskCategoryOptions(),
                dictionaries.contentTypeOptions(),
                dictionaries.contentTemplateOptions(),
                toDetail(entity, dictionaries));
    }

    @Transactional(readOnly = true)
    public ChannelTemplateAuthDetailDto detail(String id) {
        return toDetail(findEntity(id), loadDictionaries());
    }

    @Transactional
    public void create(ChannelTemplateAuthSaveRequest request) {
        ValidatedPayload payload = validateRequest(request, null);
        TmpTaskTypeAuth entity = new TmpTaskTypeAuth();
        entity.setId(requireText(tmpTaskTypeAuthRepository.nextId(), "生成主键失败"));
        entity.setTaskCategoryId(payload.taskCategory().getTaskCategoryId());
        entity.setContentTypeId(payload.contentType().getContentTypeId());
        entity.setContentTemplateId(payload.contentTemplate().getContentTemplateId());
        tmpTaskTypeAuthRepository.save(entity);
    }

    @Transactional
    public void update(ChannelTemplateAuthSaveRequest request) {
        String id = requireText(request == null ? null : request.id(), "主键不能为空");
        TmpTaskTypeAuth entity = findEntity(id);
        ValidatedPayload payload = validateRequest(request, id);
        entity.setTaskCategoryId(payload.taskCategory().getTaskCategoryId());
        entity.setContentTypeId(payload.contentType().getContentTypeId());
        entity.setContentTemplateId(payload.contentTemplate().getContentTemplateId());
        tmpTaskTypeAuthRepository.save(entity);
    }

    @Transactional
    public void delete(String id) {
        tmpTaskTypeAuthRepository.delete(findEntity(id));
    }

    private ValidatedPayload validateRequest(ChannelTemplateAuthSaveRequest request, String currentId) {
        String taskCategoryId = requireText(request == null ? null : request.taskCategoryId(), "任务队列不能为空");
        String contentTypeId = requireText(request == null ? null : request.contentTypeId(), "模板类型不能为空");
        String contentTemplateId = requireText(request == null ? null : request.contentTemplateId(), "模板名称不能为空");

        TaskCategory taskCategory = taskCategoryRepository.findById(taskCategoryId)
                .orElseThrow(() -> new WcsException("TASK_CATEGORY_NOT_FOUND", "任务队列不存在：" + taskCategoryId));
        if (EXCLUDED_CASE_TYPE_ID.equals(blankToNull(taskCategory.getCaseTypeId()))) {
            throw new WcsException("TASK_CATEGORY_NOT_ALLOWED", "任务队列不允许用于渠道模板权限管理：" + taskCategoryId);
        }

        if (EXCLUDED_CONTENT_TYPE_ID.equals(contentTypeId)) {
            throw new WcsException("CONTENT_TYPE_NOT_ALLOWED", "模板类型不允许选择：" + contentTypeId);
        }

        ContentType contentType = contentTypeRepository.findById(contentTypeId)
                .orElseThrow(() -> new WcsException("CONTENT_TYPE_NOT_FOUND", "模板类型不存在：" + contentTypeId));
        ContentTemplate contentTemplate = contentTemplateRepository.findById(contentTemplateId)
                .orElseThrow(() -> new WcsException("CONTENT_TEMPLATE_NOT_FOUND", "模板不存在：" + contentTemplateId));
        if (!Objects.equals(blankToNull(contentTemplate.getContentType()), contentTypeId)) {
            throw new WcsException("CONTENT_TEMPLATE_TYPE_MISMATCH", "模板类型与模板名称不匹配");
        }

        boolean exists = currentId == null
                ? tmpTaskTypeAuthRepository.existsByTaskCategoryIdAndContentTemplateId(taskCategoryId, contentTemplateId)
                : tmpTaskTypeAuthRepository.existsByTaskCategoryIdAndContentTemplateIdAndIdNot(taskCategoryId, contentTemplateId, currentId);
        if (exists) {
            throw new WcsException("CHANNEL_TEMPLATE_AUTH_EXISTS", "该任务队列与模板名称的权限关系已存在");
        }

        return new ValidatedPayload(taskCategory, contentType, contentTemplate);
    }

    private TmpTaskTypeAuth findEntity(String id) {
        String normalizedId = requireText(id, "主键不能为空");
        return tmpTaskTypeAuthRepository.findById(normalizedId)
                .orElseThrow(() -> new WcsException("CHANNEL_TEMPLATE_AUTH_NOT_FOUND", "渠道模板权限记录不存在：" + normalizedId));
    }

    private ChannelTemplateAuthListItem toListItem(TmpTaskTypeAuth entity, DictionaryBundle dictionaries) {
        return new ChannelTemplateAuthListItem(
                blankToNull(entity.getId()),
                blankToNull(entity.getTaskCategoryId()),
                dictionaries.taskCategoryNameMap().get(blankToNull(entity.getTaskCategoryId())),
                blankToNull(entity.getContentTypeId()),
                dictionaries.contentTypeNameMap().get(blankToNull(entity.getContentTypeId())),
                blankToNull(entity.getContentTemplateId()),
                dictionaries.contentTemplateNameMap().get(blankToNull(entity.getContentTemplateId())));
    }

    private ChannelTemplateAuthDetailDto toDetail(TmpTaskTypeAuth entity, DictionaryBundle dictionaries) {
        ChannelTemplateAuthListItem item = toListItem(entity, dictionaries);
        return new ChannelTemplateAuthDetailDto(
                item.id(),
                item.taskCategoryId(),
                item.taskCategoryName(),
                item.contentTypeId(),
                item.contentTypeName(),
                item.contentTemplateId(),
                item.contentTemplateName());
    }

    private DictionaryBundle loadDictionaries() {
        List<TaskCategory> taskCategories = taskCategoryRepository.findByCaseTypeIdNotOrderByTaskCategoryNameCnDesc(EXCLUDED_CASE_TYPE_ID);
        List<ContentType> contentTypes = contentTypeRepository.findByContentTypeIdNotOrderByContentTypeIdAsc(EXCLUDED_CONTENT_TYPE_ID);
        List<ContentTemplate> contentTemplates = contentTemplateRepository.findAllByOrderByContentTypeAscContentTemplateIdAsc();

        Map<String, String> taskCategoryNameMap = taskCategories.stream()
                .collect(Collectors.toMap(
                        TaskCategory::getTaskCategoryId,
                        item -> firstNonBlank(item.getTaskCategoryNameCn(), item.getTaskCategoryNameEn(), item.getTaskCategoryId()),
                        (left, right) -> left));
        Map<String, String> contentTypeNameMap = contentTypes.stream()
                .collect(Collectors.toMap(
                        ContentType::getContentTypeId,
                        item -> firstNonBlank(item.getContentTypeName(), item.getContentTypeNameEn(), item.getContentTypeId()),
                        (left, right) -> left));
        Map<String, String> contentTemplateNameMap = contentTemplates.stream()
                .collect(Collectors.toMap(
                        ContentTemplate::getContentTemplateId,
                        item -> firstNonBlank(item.getContentTemplateName(), item.getContentTemplateNameEn(), item.getContentTemplateId()),
                        (left, right) -> left));

        List<ChannelTemplateAuthOptionDto> taskCategoryOptions = taskCategories.stream()
                .map(item -> new ChannelTemplateAuthOptionDto(
                        item.getTaskCategoryId(),
                        firstNonBlank(item.getTaskCategoryNameCn(), item.getTaskCategoryNameEn(), item.getTaskCategoryId()),
                        null))
                .toList();
        List<ChannelTemplateAuthOptionDto> contentTypeOptions = contentTypes.stream()
                .map(item -> new ChannelTemplateAuthOptionDto(
                        item.getContentTypeId(),
                        firstNonBlank(item.getContentTypeName(), item.getContentTypeNameEn(), item.getContentTypeId()),
                        null))
                .toList();
        List<ChannelTemplateAuthOptionDto> contentTemplateOptions = contentTemplates.stream()
                .map(item -> new ChannelTemplateAuthOptionDto(
                        item.getContentTemplateId(),
                        firstNonBlank(item.getContentTemplateName(), item.getContentTemplateNameEn(), item.getContentTemplateId()),
                        toTemplateExtra(item.getContentType())))
                .toList();

        return new DictionaryBundle(
                taskCategoryOptions,
                contentTypeOptions,
                contentTemplateOptions,
                taskCategoryNameMap,
                contentTypeNameMap,
                contentTemplateNameMap);
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("CHANNEL_TEMPLATE_AUTH_INVALID", message);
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

    private Map<String, String> toTemplateExtra(String contentTypeId) {
        String normalized = blankToNull(contentTypeId);
        return normalized == null ? null : Map.of("contentTypeId", normalized);
    }

    private record ValidatedPayload(
            TaskCategory taskCategory,
            ContentType contentType,
            ContentTemplate contentTemplate) {
    }

    private record DictionaryBundle(
            List<ChannelTemplateAuthOptionDto> taskCategoryOptions,
            List<ChannelTemplateAuthOptionDto> contentTypeOptions,
            List<ChannelTemplateAuthOptionDto> contentTemplateOptions,
            Map<String, String> taskCategoryNameMap,
            Map<String, String> contentTypeNameMap,
            Map<String, String> contentTemplateNameMap) {
    }
}
