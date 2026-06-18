package com.worldline.wcs.web.bizparameters.systementity.fraudflag;

import com.worldline.wcs.base.jpa.systementity.fraudflag.FraudFlag;
import com.worldline.wcs.base.jpa.systementity.fraudflag.FraudFlagRepository;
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
            throw new WcsException("FRAUD_FLAG_EXISTS", "欺诈标识已存在：" + fraudId);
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
            throw new WcsException("FRAUD_FLAG_IN_USE", "欺诈标识已被引用，无法删除");
        }
    }

    private void applyFields(FraudFlag entity, FraudFlagSaveRequest request, String operator) {
        entity.setFraudName(requireText(request.fraudName(), "欺诈标识名称不能为空"));
        entity.setDescription(blankToNull(request.description()));
        entity.setUpdateUserId(blankToNull(operator));
        entity.setUpdateDt(new Timestamp(System.currentTimeMillis()));
    }

    private FraudFlag findById(String fraudId) {
        String normalized = requireText(fraudId, "欺诈标识编号不能为空");
        return fraudFlagRepository.findById(normalized)
                .orElseThrow(() -> new WcsException("FRAUD_FLAG_NOT_FOUND", "欺诈标识不存在：" + normalized));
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
            throw new WcsException("FRAUD_FLAG_INVALID_REQUEST", "未提供" + label + "编号");
        }
        return values.stream().map(value -> requireText(value, "欺诈标识编号不能为空")).distinct().toList();
    }

    private String requireFraudId(String value) {
        String normalized = requireText(value, "欺诈标识编号不能为空");
        if (!FRAUD_ID_PATTERN.matcher(normalized).matches()) {
            throw new WcsException("FRAUD_FLAG_INVALID_ID", "欺诈标识编号必须为 5 位数字");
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
