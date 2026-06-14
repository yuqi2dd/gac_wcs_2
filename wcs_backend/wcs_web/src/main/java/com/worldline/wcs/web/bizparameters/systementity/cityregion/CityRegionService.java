package com.worldline.wcs.web.bizparameters.systementity.cityregion;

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
public class CityRegionService {

    private static final Pattern REGION_CODE_PATTERN = Pattern.compile("^[A-Za-z0-9_]{4}$");

    private final CityRegionRepository cityRegionRepository;

    public CityRegionService(CityRegionRepository cityRegionRepository) {
        this.cityRegionRepository = cityRegionRepository;
    }

    @Transactional(readOnly = true)
    public CityRegionQueryResponse query(Integer page, Integer size) {
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        Page<CityRegion> result = cityRegionRepository.findAll(
                PageRequest.of(pageNo - 1, pageSize, Sort.by(Sort.Direction.ASC, "regionCode")));
        List<CityRegionDto> items = result.getContent().stream().map(this::toDto).toList();
        return new CityRegionQueryResponse(
                items,
                result.getTotalElements(),
                pageNo,
                pageSize,
                result.getTotalPages(),
                result.isFirst(),
                result.isLast());
    }

    @Transactional
    public void create(CityRegionSaveRequest request) {
        String regionCode = requireRegionCode(request.regionCode());
        if (cityRegionRepository.existsById(regionCode)) {
            throw new WcsException("CITY_REGION_EXISTS", "Region already exists: " + regionCode);
        }
        CityRegion entity = new CityRegion();
        entity.setRegionCode(regionCode);
        applyFields(entity, request);
        cityRegionRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public CityRegionDto detail(String regionCode) {
        return toDto(findById(regionCode));
    }

    @Transactional(readOnly = true)
    public CityRegionPreUpdateResponse preUpdate(String regionCode) {
        return new CityRegionPreUpdateResponse(toDto(findById(regionCode)));
    }

    @Transactional
    public void update(CityRegionSaveRequest request) {
        CityRegion entity = findById(request.regionCode());
        applyFields(entity, request);
        cityRegionRepository.save(entity);
    }

    @Transactional
    public void remove(CityRegionRemoveRequest request) {
        List<String> ids = normalizeIds(request == null ? null : request.regionCode(), "region");
        try {
            cityRegionRepository.deleteAllByIdInBatch(ids);
            cityRegionRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new WcsException("CITY_REGION_IN_USE", "Region is referenced and cannot be deleted");
        }
    }

    private void applyFields(CityRegion entity, CityRegionSaveRequest request) {
        String regionName = requireText(request.regionName(), "Region name is required");
        if (regionName.length() > 30) {
            throw new WcsException("CITY_REGION_INVALID_NAME", "Region name must be at most 30 characters");
        }
        entity.setRegionName(regionName);
        entity.setRegionDesc(blankToNull(request.regionDescription()));
        entity.setRegionNameEn(blankToNull(request.regionNameEn()));
        entity.setRegionDescEn(blankToNull(request.regionDescriptionEn()));
        entity.setIsvalid(normalizeFlag(request.isvalid()));
    }

    private CityRegion findById(String regionCode) {
        String normalized = requireText(regionCode, "Region code is required");
        return cityRegionRepository.findById(normalized)
                .orElseThrow(() -> new WcsException("CITY_REGION_NOT_FOUND", "Region not found: " + normalized));
    }

    private CityRegionDto toDto(CityRegion entity) {
        return new CityRegionDto(
                blankToNull(entity.getRegionCode()),
                blankToNull(entity.getRegionName()),
                blankToNull(entity.getRegionDesc()),
                blankToNull(entity.getRegionNameEn()),
                blankToNull(entity.getRegionDescEn()),
                normalizeFlag(entity.getIsvalid()));
    }

    private List<String> normalizeIds(List<String> values, String label) {
        if (values == null || values.isEmpty()) {
            throw new WcsException("CITY_REGION_INVALID_REQUEST", "No " + label + " ids were provided");
        }
        return values.stream().map(value -> requireText(value, "Region code is required")).distinct().toList();
    }

    private String requireRegionCode(String value) {
        String normalized = requireText(value, "Region code is required");
        if (!REGION_CODE_PATTERN.matcher(normalized).matches()) {
            throw new WcsException("CITY_REGION_INVALID_CODE", "Region code must be 4 characters using letters, digits, or underscore");
        }
        return normalized;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("CITY_REGION_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private String normalizeFlag(String value) {
        if (!StringUtils.hasText(value)) {
            return "Y";
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        if (!normalized.equals("Y") && !normalized.equals("N")) {
            throw new WcsException("CITY_REGION_INVALID_STATUS", "Status must be Y or N");
        }
        return normalized;
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
