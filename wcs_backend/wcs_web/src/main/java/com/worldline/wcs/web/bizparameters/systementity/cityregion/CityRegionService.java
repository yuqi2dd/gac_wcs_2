package com.worldline.wcs.web.bizparameters.systementity.cityregion;

import com.worldline.wcs.base.jpa.systementity.cityregion.CityRegion;
import com.worldline.wcs.base.jpa.systementity.cityregion.CityRegionRepository;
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
            throw new WcsException("CITY_REGION_EXISTS", "区域已存在：" + regionCode);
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
            throw new WcsException("CITY_REGION_IN_USE", "区域已被引用，无法删除");
        }
    }

    private void applyFields(CityRegion entity, CityRegionSaveRequest request) {
        String regionName = requireText(request.regionName(), "区域名称不能为空");
        if (regionName.length() > 30) {
            throw new WcsException("CITY_REGION_INVALID_NAME", "区域名称长度不能超过 30 个字符");
        }
        entity.setRegionName(regionName);
        entity.setRegionDesc(blankToNull(request.regionDescription()));
        entity.setRegionNameEn(blankToNull(request.regionNameEn()));
        entity.setRegionDescEn(blankToNull(request.regionDescriptionEn()));
        entity.setIsvalid(normalizeFlag(request.isvalid()));
    }

    private CityRegion findById(String regionCode) {
        String normalized = requireText(regionCode, "区域编号不能为空");
        return cityRegionRepository.findById(normalized)
                .orElseThrow(() -> new WcsException("CITY_REGION_NOT_FOUND", "区域不存在：" + normalized));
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
            throw new WcsException("CITY_REGION_INVALID_REQUEST", "未提供" + label + "编号");
        }
        return values.stream().map(value -> requireText(value, "区域编号不能为空")).distinct().toList();
    }

    private String requireRegionCode(String value) {
        String normalized = requireText(value, "区域编号不能为空");
        if (!REGION_CODE_PATTERN.matcher(normalized).matches()) {
            throw new WcsException("CITY_REGION_INVALID_CODE", "区域编号必须为 4 位，只能包含字母、数字或下划线");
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
            throw new WcsException("CITY_REGION_INVALID_STATUS", "状态只能是 Y 或 N");
        }
        return normalized;
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
