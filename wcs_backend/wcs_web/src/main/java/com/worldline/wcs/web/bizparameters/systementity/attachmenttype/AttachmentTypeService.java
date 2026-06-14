package com.worldline.wcs.web.bizparameters.systementity.attachmenttype;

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
            throw new WcsException("ATTACHMENT_TYPE_EXISTS", "Attachment type already exists: " + typId);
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
            throw new WcsException("ATTACHMENT_TYPE_IN_USE", "Attachment type is referenced and cannot be deleted");
        }
    }

    private void applyFields(AttachmentType entity, AttachmentTypeSaveRequest request) {
        entity.setTypName(requireText(request.typName(), "Attachment type name is required"));
        entity.setTypDesc(blankToNull(request.typDesc()));
        entity.setIsvalid(normalizeFlag(request.isvalid()));
    }

    private AttachmentType findById(String typId) {
        String normalized = requireText(typId, "Attachment type id is required");
        return attachmentTypeRepository.findById(normalized)
                .orElseThrow(() -> new WcsException("ATTACHMENT_TYPE_NOT_FOUND", "Attachment type not found: " + normalized));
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
            throw new WcsException("ATTACHMENT_TYPE_INVALID_REQUEST", "No " + label + " ids were provided");
        }
        return values.stream().map(value -> requireText(value, "Attachment type id is required")).distinct().toList();
    }

    private String requireTypeId(String value) {
        String normalized = requireText(value, "Attachment type id is required");
        if (!TYPE_ID_PATTERN.matcher(normalized).matches()) {
            throw new WcsException("ATTACHMENT_TYPE_INVALID_ID", "Attachment type id must contain only letters or digits");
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
            throw new WcsException("ATTACHMENT_TYPE_INVALID_STATUS", "Status must be Y or N");
        }
        return normalized;
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
