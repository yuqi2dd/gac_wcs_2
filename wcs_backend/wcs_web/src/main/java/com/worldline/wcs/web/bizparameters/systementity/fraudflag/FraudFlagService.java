package com.worldline.wcs.web.bizparameters.systementity.fraudflag;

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
public class FraudFlagService {

    private static final Pattern FRAUD_ID_PATTERN = Pattern.compile("^\\d{5}$");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final FraudFlagRepository fraudFlagRepository;

    public FraudFlagService(FraudFlagRepository fraudFlagRepository) {
        this.fraudFlagRepository = fraudFlagRepository;
    }

    @Transactional(readOnly = true)
    public FraudFlagQueryResponse query(Integer page, Integer size) {
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        Page<FraudFlag> result = fraudFlagRepository.findAll(
                PageRequest.of(pageNo - 1, pageSize, Sort.by(Sort.Direction.ASC, "fraudId")));
        List<FraudFlagDto> items = result.getContent().stream().map(this::toDto).toList();
        return new FraudFlagQueryResponse(
                items,
                result.getTotalElements(),
                pageNo,
                pageSize,
                result.getTotalPages(),
                result.isFirst(),
                result.isLast());
    }

    @Transactional
    public void create(FraudFlagSaveRequest request, String operator) {
        String fraudId = requireFraudId(request.fraudId());
        if (fraudFlagRepository.existsById(fraudId)) {
            throw new WcsException("FRAUD_FLAG_EXISTS", "Fraud flag already exists: " + fraudId);
        }
        FraudFlag entity = new FraudFlag();
        entity.setFraudId(fraudId);
        applyFields(entity, request, operator);
        fraudFlagRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public FraudFlagDto detail(String fraudId) {
        return toDto(findById(fraudId));
    }

    @Transactional(readOnly = true)
    public FraudFlagPreUpdateResponse preUpdate(String fraudId) {
        return new FraudFlagPreUpdateResponse(toDto(findById(fraudId)));
    }

    @Transactional
    public void update(FraudFlagSaveRequest request, String operator) {
        FraudFlag entity = findById(request.fraudId());
        applyFields(entity, request, operator);
        fraudFlagRepository.save(entity);
    }

    @Transactional
    public void remove(FraudFlagRemoveRequest request) {
        List<String> ids = normalizeIds(request == null ? null : request.fraudId(), "fraud flag");
        try {
            fraudFlagRepository.deleteAllByIdInBatch(ids);
            fraudFlagRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new WcsException("FRAUD_FLAG_IN_USE", "Fraud flag is referenced and cannot be deleted");
        }
    }

    private void applyFields(FraudFlag entity, FraudFlagSaveRequest request, String operator) {
        entity.setFraudName(requireText(request.fraudName(), "Fraud flag name is required"));
        entity.setDescription(blankToNull(request.description()));
        entity.setUpdateUserId(blankToNull(operator));
        entity.setUpdateDt(new Timestamp(System.currentTimeMillis()));
    }

    private FraudFlag findById(String fraudId) {
        String normalized = requireText(fraudId, "Fraud flag id is required");
        return fraudFlagRepository.findById(normalized)
                .orElseThrow(() -> new WcsException("FRAUD_FLAG_NOT_FOUND", "Fraud flag not found: " + normalized));
    }

    private FraudFlagDto toDto(FraudFlag entity) {
        return new FraudFlagDto(
                blankToNull(entity.getFraudId()),
                blankToNull(entity.getFraudName()),
                blankToNull(entity.getDescription()),
                blankToNull(entity.getUpdateUserId()),
                entity.getUpdateDt() == null ? null : DATE_TIME_FORMATTER.format(entity.getUpdateDt().toLocalDateTime()));
    }

    private List<String> normalizeIds(List<String> values, String label) {
        if (values == null || values.isEmpty()) {
            throw new WcsException("FRAUD_FLAG_INVALID_REQUEST", "No " + label + " ids were provided");
        }
        return values.stream().map(value -> requireText(value, "Fraud flag id is required")).distinct().toList();
    }

    private String requireFraudId(String value) {
        String normalized = requireText(value, "Fraud flag id is required");
        if (!FRAUD_ID_PATTERN.matcher(normalized).matches()) {
            throw new WcsException("FRAUD_FLAG_INVALID_ID", "Fraud flag id must be a 5-digit number");
        }
        return normalized;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("FRAUD_FLAG_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
