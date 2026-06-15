package com.worldline.wcs.web.bizparameters.outboundphone.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.security.UserContext;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhoneCategoryMappingAddRequest;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhoneCategoryMappingPreAddResponse;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhoneCategoryMappingRow;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhoneCategoryOption;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhoneCheckResponse;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhoneDetail;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhoneOption;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhonePreAddResponse;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhonePreUpdateResponse;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhoneQueryFilter;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhoneQueryResponse;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhoneRow;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhoneSaveRequest;
import com.worldline.wcs.web.bizparameters.outboundphone.entity.OutboundPhone;
import com.worldline.wcs.web.bizparameters.outboundphone.entity.OutboundPhoneCategoryMapping;
import com.worldline.wcs.web.bizparameters.outboundphone.repository.OutboundPhoneCategoryMappingRepository;
import com.worldline.wcs.web.bizparameters.outboundphone.repository.OutboundPhoneRepository;
import com.worldline.wcs.web.bizparameters.outboundphone.repository.OutboundTaskCategoryRepository;
import com.worldline.wcs.web.bizparameters.taskcategory.entity.TaskCategory;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class OutboundPhoneService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final List<String> VALID_VALUES = List.of("Y", "N");

    private final OutboundPhoneRepository outboundPhoneRepository;
    private final OutboundPhoneCategoryMappingRepository mappingRepository;
    private final OutboundTaskCategoryRepository taskCategoryRepository;

    public OutboundPhoneService(
            OutboundPhoneRepository outboundPhoneRepository,
            OutboundPhoneCategoryMappingRepository mappingRepository,
            OutboundTaskCategoryRepository taskCategoryRepository) {
        this.outboundPhoneRepository = outboundPhoneRepository;
        this.mappingRepository = mappingRepository;
        this.taskCategoryRepository = taskCategoryRepository;
    }

    @Transactional(readOnly = true)
    public OutboundPhoneQueryResponse query(Integer page, Integer size, OutboundPhoneQueryFilter filter) {
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        Page<OutboundPhone> result = outboundPhoneRepository.findAll(
                buildSpec(filter),
                PageRequest.of(pageNo - 1, pageSize, Sort.by(Sort.Order.asc("sapId"))));
        List<OutboundPhoneRow> items = result.getContent().stream().map(this::toRow).toList();
        int totalPages = result.getTotalPages();
        return new OutboundPhoneQueryResponse(items, result.getTotalElements(), pageNo, pageSize, totalPages, pageNo <= 1, totalPages == 0 || pageNo >= totalPages);
    }

    @Transactional(readOnly = true)
    public OutboundPhonePreAddResponse preAdd() {
        return new OutboundPhonePreAddResponse(validOptions());
    }

    @Transactional
    public void create(OutboundPhoneSaveRequest request) {
        OutboundPhone entity = new OutboundPhone();
        entity.setSapId(UUID.randomUUID().toString().replace("-", ""));
        applyFields(entity, request, true);
        outboundPhoneRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public OutboundPhonePreUpdateResponse preUpdate(String sapId) {
        return new OutboundPhonePreUpdateResponse(validOptions(), toDetail(findPhone(sapId)));
    }

    @Transactional
    public void update(OutboundPhoneSaveRequest request) {
        OutboundPhone entity = findPhone(request == null ? null : request.sapId());
        applyFields(entity, request, false);
        outboundPhoneRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public OutboundPhoneDetail detail(String sapId) {
        return toDetail(findPhone(sapId));
    }

    @Transactional
    public void delete(String sapId) {
        OutboundPhone entity = findPhone(sapId);
        if (outboundPhoneRepository.countMappingsByPhoneNo(entity.getPhoneNo()) > 0) {
            throw new WcsException("OUTBOUND_PHONE_HAS_MAPPING", "该外呼号码已配置任务队列映射，无法删除：" + entity.getPhoneNo());
        }
        outboundPhoneRepository.delete(entity);
    }

    @Transactional(readOnly = true)
    public OutboundPhoneCheckResponse checkPhoneNo(String phoneNo, String excludeSapId) {
        String normalizedPhoneNo = normalizePhoneNo(phoneNo);
        boolean exists = StringUtils.hasText(excludeSapId)
                ? outboundPhoneRepository.existsByPhoneNoAndSapIdNot(normalizedPhoneNo, excludeSapId.trim())
                : outboundPhoneRepository.existsByPhoneNo(normalizedPhoneNo);
        return new OutboundPhoneCheckResponse(exists);
    }

    @Transactional(readOnly = true)
    public List<OutboundPhoneCategoryMappingRow> queryMappings() {
        return mappingRepository.findMappingRows();
    }

    @Transactional(readOnly = true)
    public OutboundPhoneCategoryMappingPreAddResponse mappingPreAdd() {
        List<OutboundPhoneOption> phoneOptions = outboundPhoneRepository.findValidPhones().stream()
                .map(item -> new OutboundPhoneOption(item.getPhoneNo(), item.getPhoneNo(), item.getPhoneNo()))
                .toList();
        List<OutboundPhoneCategoryOption> taskCategoryOptions = taskCategoryRepository.findPhoneCollTaskCategories().stream()
                .map(this::toCategoryOption)
                .toList();
        return new OutboundPhoneCategoryMappingPreAddResponse(phoneOptions, taskCategoryOptions);
    }

    @Transactional
    public void addMapping(OutboundPhoneCategoryMappingAddRequest request) {
        if (request == null) {
            throw new WcsException("OUTBOUND_PHONE_MAPPING_INVALID_REQUEST", "外呼号码队列映射请求不能为空");
        }
        String phoneNo = normalizePhoneNo(request.phoneNo());
        String taskCategoryId = requireText(request.taskCategoryId(), "任务队列不能为空");
        if (!outboundPhoneRepository.existsByPhoneNo(phoneNo)) {
            throw new WcsException("OUTBOUND_PHONE_NOT_FOUND", "外呼号码不存在：" + phoneNo);
        }
        TaskCategory taskCategory = taskCategoryRepository.findById(taskCategoryId)
                .orElseThrow(() -> new WcsException("TASK_CATEGORY_NOT_FOUND", "任务队列不存在：" + taskCategoryId));
        if (!"PHONE_COLL".equalsIgnoreCase(blankToNull(taskCategory.getCaseTypeId()))) {
            throw new WcsException("OUTBOUND_PHONE_MAPPING_INVALID_CATEGORY", "仅支持 PHONE_COLL 任务队列映射：" + taskCategoryId);
        }
        if (mappingRepository.existsByPhoneNoAndTaskCategoryId(phoneNo, taskCategoryId)) {
            throw new WcsException("OUTBOUND_PHONE_MAPPING_EXISTS", "外呼号码与任务队列映射已存在：" + phoneNo + " / " + taskCategoryId);
        }
        OutboundPhoneCategoryMapping entity = new OutboundPhoneCategoryMapping();
        entity.setId(UUID.randomUUID().toString().replace("-", ""));
        entity.setPhoneNo(phoneNo);
        entity.setTaskCategoryId(taskCategoryId);
        mappingRepository.save(entity);
    }

    @Transactional
    public void deleteMapping(String id) {
        OutboundPhoneCategoryMapping entity = mappingRepository.findById(requireText(id, "映射主键不能为空"))
                .orElseThrow(() -> new WcsException("OUTBOUND_PHONE_MAPPING_NOT_FOUND", "外呼号码队列映射不存在：" + id));
        mappingRepository.delete(entity);
    }

    private void applyFields(OutboundPhone entity, OutboundPhoneSaveRequest request, boolean creating) {
        if (request == null) {
            throw new WcsException("OUTBOUND_PHONE_INVALID_REQUEST", "外呼号码请求不能为空");
        }
        String phoneNo = normalizePhoneNo(request.phoneNo());
        boolean exists = creating
                ? outboundPhoneRepository.existsByPhoneNo(phoneNo)
                : outboundPhoneRepository.existsByPhoneNoAndSapIdNot(phoneNo, entity.getSapId());
        if (exists) {
            throw new WcsException("OUTBOUND_PHONE_EXISTS", "外呼号码已存在：" + phoneNo);
        }
        entity.setPhoneNo(phoneNo);
        entity.setIsValid(normalizeValid(request.isValid()));
        entity.setUpdateUserId(UserContext.currentUserIdOrSystem());
        entity.setUpdateDt(new Timestamp(System.currentTimeMillis()));
    }

    private OutboundPhone findPhone(String sapId) {
        String normalized = requireText(sapId, "sapId不能为空");
        return outboundPhoneRepository.findById(normalized)
                .orElseThrow(() -> new WcsException("OUTBOUND_PHONE_NOT_FOUND", "外呼号码不存在：" + normalized));
    }

    private Specification<OutboundPhone> buildSpec(OutboundPhoneQueryFilter filter) {
        return (root, query, cb) -> {
            Predicate predicate = cb.conjunction();
            if (filter == null) {
                return predicate;
            }
            predicate = addLikePredicate(predicate, cb, root.get("phoneNo"), filter.phoneNo());
            predicate = addEqualsPredicate(predicate, cb, root.get("isValid"), normalizeUpper(filter.isValid()));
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

    private Predicate addEqualsPredicate(Predicate predicate, CriteriaBuilder cb, Path<String> path, String value) {
        if (!StringUtils.hasText(value)) {
            return predicate;
        }
        return cb.and(predicate, cb.equal(path, value));
    }

    private OutboundPhoneRow toRow(OutboundPhone entity) {
        return new OutboundPhoneRow(
                blankToNull(entity.getSapId()),
                blankToNull(entity.getPhoneNo()),
                blankToNull(entity.getIsValid()),
                blankToNull(entity.getUpdateUserId()),
                entity.getUpdateDt() == null ? null : DATE_FORMATTER.format(entity.getUpdateDt().toLocalDateTime().toLocalDate()));
    }

    private OutboundPhoneDetail toDetail(OutboundPhone entity) {
        return new OutboundPhoneDetail(
                blankToNull(entity.getSapId()),
                blankToNull(entity.getPhoneNo()),
                blankToNull(entity.getIsValid()),
                blankToNull(entity.getUpdateUserId()),
                entity.getUpdateDt() == null ? null : DATE_FORMATTER.format(entity.getUpdateDt().toLocalDateTime().toLocalDate()));
    }

    private OutboundPhoneCategoryOption toCategoryOption(TaskCategory taskCategory) {
        return new OutboundPhoneCategoryOption(
                blankToNull(taskCategory.getTaskCategoryId()),
                blankToNull(taskCategory.getTaskCategoryNameCn()),
                blankToNull(taskCategory.getTaskCategoryNameEn()));
    }

    private List<OutboundPhoneOption> validOptions() {
        return List.of(
                new OutboundPhoneOption("Y", "是", "Yes"),
                new OutboundPhoneOption("N", "否", "No"));
    }

    private String normalizePhoneNo(String phoneNo) {
        String normalized = requireText(phoneNo, "外呼号码不能为空");
        if (!normalized.matches("^\\d{1,8}$")) {
            throw new WcsException("OUTBOUND_PHONE_INVALID_PHONE_NO", "外呼号码必须为 1 到 8 位数字");
        }
        return normalized;
    }

    private String normalizeValid(String isValid) {
        String normalized = normalizeUpper(isValid);
        if (!StringUtils.hasText(normalized)) {
            throw new WcsException("OUTBOUND_PHONE_INVALID_IS_VALID", "是否有效不能为空");
        }
        if (!VALID_VALUES.contains(normalized)) {
            throw new WcsException("OUTBOUND_PHONE_INVALID_IS_VALID", "是否有效仅支持 Y 或 N");
        }
        return normalized;
    }

    private String normalizeUpper(String value) {
        return StringUtils.hasText(value) ? value.trim().toUpperCase(Locale.ROOT) : null;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("OUTBOUND_PHONE_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
