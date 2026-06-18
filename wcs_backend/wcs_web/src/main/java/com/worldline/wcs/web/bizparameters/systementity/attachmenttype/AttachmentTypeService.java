package com.worldline.wcs.web.bizparameters.systementity.attachmenttype;

import com.worldline.wcs.base.jpa.systementity.attachmenttype.AttachmentType;
import com.worldline.wcs.base.jpa.systementity.attachmenttype.AttachmentTypeRepository;
import com.worldline.wcs.base.model.WcsException;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AttachmentTypeService {

    private static final Pattern TYPE_ID_PATTERN = Pattern.compile("^[A-Za-z0-9]+$");

    private final AttachmentTypeRepository attachmentTypeRepository;

    public AttachmentTypeService(AttachmentTypeRepository attachmentTypeRepository) {
        this.attachmentTypeRepository = attachmentTypeRepository;
    }

    @Transactional(readOnly = true)
    public AttachmentTypeQueryResponse query(Integer page, Integer size) {
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        Page<AttachmentType> result = attachmentTypeRepository.findAll(
                PageRequest.of(pageNo - 1, pageSize, Sort.by(Sort.Direction.ASC, "typId")));
        List<AttachmentTypeDto> items = result.getContent().stream().map(this::toDto).toList();
        return new AttachmentTypeQueryResponse(
                items,
                result.getTotalElements(),
                pageNo,
                pageSize,
                result.getTotalPages(),
                result.isFirst(),
                result.isLast());
    }

    @Transactional
    public void create(AttachmentTypeSaveRequest request) {
        String typId = requireTypeId(request.typId());
        if (attachmentTypeRepository.existsById(typId)) {
            throw new WcsException("ATTACHMENT_TYPE_EXISTS", "附件类型已存在：" + typId);
        }
        AttachmentType entity = new AttachmentType();
        entity.setTypId(typId);
        applyFields(entity, request);
        attachmentTypeRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public AttachmentTypePreUpdateResponse preUpdate(String typId) {
        return new AttachmentTypePreUpdateResponse(toDto(findById(typId)));
    }

    @Transactional(readOnly = true)
    public AttachmentTypeDto detail(String typId) {
        return toDto(findById(typId));
    }

    @Transactional
    public void update(AttachmentTypeSaveRequest request) {
        AttachmentType entity = findById(request.typId());
        applyFields(entity, request);
        attachmentTypeRepository.save(entity);
    }

    @Transactional
    public void remove(AttachmentTypeRemoveRequest request) {
        List<String> ids = normalizeIds(request == null ? null : request.typId(), "attachment type");
        try {
            attachmentTypeRepository.deleteAllByIdInBatch(ids);
            attachmentTypeRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new WcsException("ATTACHMENT_TYPE_IN_USE", "附件类型已被引用，无法删除");
        }
    }

    private void applyFields(AttachmentType entity, AttachmentTypeSaveRequest request) {
        entity.setTypName(requireText(request.typName(), "附件类型名称不能为空"));
        entity.setTypDesc(blankToNull(request.typDesc()));
        entity.setIsvalid(normalizeFlag(request.isvalid()));
    }

    private AttachmentType findById(String typId) {
        String normalized = requireText(typId, "附件类型编号不能为空");
        return attachmentTypeRepository.findById(normalized)
                .orElseThrow(() -> new WcsException("ATTACHMENT_TYPE_NOT_FOUND", "附件类型不存在：" + normalized));
    }

    private AttachmentTypeDto toDto(AttachmentType entity) {
        return new AttachmentTypeDto(
                blankToNull(entity.getTypId()),
                blankToNull(entity.getTypName()),
                blankToNull(entity.getTypDesc()),
                normalizeFlag(entity.getIsvalid()));
    }

    private List<String> normalizeIds(List<String> values, String label) {
        if (values == null || values.isEmpty()) {
            throw new WcsException("ATTACHMENT_TYPE_INVALID_REQUEST", "未提供" + label + "编号");
        }
        return values.stream().map(value -> requireText(value, "附件类型编号不能为空")).distinct().toList();
    }

    private String requireTypeId(String value) {
        String normalized = requireText(value, "附件类型编号不能为空");
        if (!TYPE_ID_PATTERN.matcher(normalized).matches()) {
            throw new WcsException("ATTACHMENT_TYPE_INVALID_ID", "附件类型编号只能包含字母或数字");
        }
        return normalized;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("ATTACHMENT_TYPE_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private String normalizeFlag(String value) {
        if (!StringUtils.hasText(value)) {
            return "Y";
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        if (!normalized.equals("Y") && !normalized.equals("N")) {
            throw new WcsException("ATTACHMENT_TYPE_INVALID_STATUS", "状态只能是 Y 或 N");
        }
        return normalized;
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
