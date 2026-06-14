package com.worldline.wcs.web.bizparameters.systementity.clientgroupcode;

import com.worldline.wcs.base.model.WcsException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ClientGroupCodeService {

    private static final Pattern CLIENT_GROUP_ID_PATTERN = Pattern.compile("^\\d{5}$");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ClientGroupCodeRepository clientGroupCodeRepository;

    public ClientGroupCodeService(ClientGroupCodeRepository clientGroupCodeRepository) {
        this.clientGroupCodeRepository = clientGroupCodeRepository;
    }

    @Transactional(readOnly = true)
    public ClientGroupCodeQueryResponse query(Integer page, Integer size) {
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        Page<ClientGroupCode> result = clientGroupCodeRepository.findAll(
                PageRequest.of(pageNo - 1, pageSize, Sort.by(Sort.Direction.ASC, "clientGroupId")));
        List<ClientGroupCodeDto> items = result.getContent().stream().map(this::toDto).toList();
        return new ClientGroupCodeQueryResponse(
                items,
                result.getTotalElements(),
                pageNo,
                pageSize,
                result.getTotalPages(),
                result.isFirst(),
                result.isLast());
    }

    @Transactional
    public void create(ClientGroupCodeSaveRequest request, String operator) {
        String clientGroupId = requireClientGroupId(request.clientGroupId());
        if (clientGroupCodeRepository.existsById(clientGroupId)) {
            throw new WcsException("CLIENT_GROUP_EXISTS", "Client group code already exists: " + clientGroupId);
        }
        ClientGroupCode entity = new ClientGroupCode();
        entity.setClientGroupId(clientGroupId);
        applyFields(entity, request, operator);
        clientGroupCodeRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public ClientGroupCodeDto detail(String clientGroupId) {
        return toDto(findById(clientGroupId));
    }

    @Transactional(readOnly = true)
    public ClientGroupCodePreUpdateResponse preUpdate(String clientGroupId) {
        return new ClientGroupCodePreUpdateResponse(toDto(findById(clientGroupId)));
    }

    @Transactional
    public void update(ClientGroupCodeSaveRequest request, String operator) {
        ClientGroupCode entity = findById(request.clientGroupId());
        applyFields(entity, request, operator);
        clientGroupCodeRepository.save(entity);
    }

    @Transactional
    public void remove(ClientGroupCodeRemoveRequest request) {
        List<String> ids = normalizeIds(request == null ? null : request.clientGroupId(), "client group");
        try {
            clientGroupCodeRepository.deleteAllByIdInBatch(ids);
            clientGroupCodeRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new WcsException("CLIENT_GROUP_IN_USE", "Client group code is referenced and cannot be deleted");
        }
    }

    private void applyFields(ClientGroupCode entity, ClientGroupCodeSaveRequest request, String operator) {
        entity.setClientGroupName(requireText(request.clientGroupName(), "Client group name is required"));
        entity.setDescription(blankToNull(request.description()));
        entity.setUpdateUserId(blankToNull(operator));
        entity.setUpdateDt(new Timestamp(System.currentTimeMillis()));
    }

    private ClientGroupCode findById(String clientGroupId) {
        String normalized = requireText(clientGroupId, "Client group id is required");
        return clientGroupCodeRepository.findById(normalized)
                .orElseThrow(() -> new WcsException("CLIENT_GROUP_NOT_FOUND", "Client group code not found: " + normalized));
    }

    private ClientGroupCodeDto toDto(ClientGroupCode entity) {
        return new ClientGroupCodeDto(
                blankToNull(entity.getClientGroupId()),
                blankToNull(entity.getClientGroupName()),
                blankToNull(entity.getDescription()),
                blankToNull(entity.getUpdateUserId()),
                entity.getUpdateDt() == null ? null : DATE_TIME_FORMATTER.format(entity.getUpdateDt().toLocalDateTime()));
    }

    private List<String> normalizeIds(List<String> values, String label) {
        if (values == null || values.isEmpty()) {
            throw new WcsException("CLIENT_GROUP_INVALID_REQUEST", "No " + label + " ids were provided");
        }
        return values.stream().map(value -> requireText(value, "Client group id is required")).distinct().toList();
    }

    private String requireClientGroupId(String value) {
        String normalized = requireText(value, "Client group id is required");
        if (!CLIENT_GROUP_ID_PATTERN.matcher(normalized).matches()) {
            throw new WcsException("CLIENT_GROUP_INVALID_ID", "Client group id must be a 5-digit number");
        }
        return normalized;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("CLIENT_GROUP_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
