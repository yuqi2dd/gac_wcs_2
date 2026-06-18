package com.worldline.wcs.web.system.fieldcity.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.base.jpa.system.entity.Position;
import com.worldline.wcs.web.system.fieldcity.dto.FieldCityCityDto;
import com.worldline.wcs.web.system.fieldcity.dto.FieldCityCreateRequest;
import com.worldline.wcs.web.system.fieldcity.dto.FieldCityDetailDto;
import com.worldline.wcs.web.system.fieldcity.dto.FieldCityInitResponse;
import com.worldline.wcs.web.system.fieldcity.dto.FieldCityItemDto;
import com.worldline.wcs.web.system.fieldcity.dto.FieldCityMappingType;
import com.worldline.wcs.web.system.fieldcity.dto.FieldCityPositionOptionDto;
import com.worldline.wcs.web.system.fieldcity.dto.FieldCityPreAddResponse;
import com.worldline.wcs.web.system.fieldcity.dto.FieldCityQueryResponse;
import com.worldline.wcs.web.system.fieldcity.dto.FieldCityStateDto;
import com.worldline.wcs.web.system.fieldcity.dto.FieldCityUpdateRequest;
import com.worldline.wcs.base.jpa.fieldcity.entity.CityCode;
import com.worldline.wcs.base.jpa.fieldcity.entity.FieldCity;
import com.worldline.wcs.base.jpa.fieldcity.repository.CityCodeRepository;
import com.worldline.wcs.base.jpa.fieldcity.repository.FieldCityRepository;
import com.worldline.wcs.base.jpa.fieldcity.repository.StateCodeRepository;
import com.worldline.wcs.base.jpa.system.repository.PositionRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 实地/征信员城市岗位映射服务。
 */
@Service
public class FieldCityService {

    private static final Sort STATE_SORT = Sort.by(Sort.Direction.ASC, "stateCde");
    private static final Sort CITY_SORT = Sort.by(Sort.Direction.ASC, "stateCde").and(Sort.by(Sort.Direction.ASC, "cityCde"));
    private static final Sort POSITION_SORT = Sort.by(Sort.Direction.ASC, "positionId");

    private final FieldCityRepository fieldCityRepository;
    private final CityCodeRepository cityCodeRepository;
    private final StateCodeRepository stateCodeRepository;
    private final PositionRepository positionRepository;

    public FieldCityService(
            FieldCityRepository fieldCityRepository,
            CityCodeRepository cityCodeRepository,
            StateCodeRepository stateCodeRepository,
            PositionRepository positionRepository) {
        this.fieldCityRepository = fieldCityRepository;
        this.cityCodeRepository = cityCodeRepository;
        this.stateCodeRepository = stateCodeRepository;
        this.positionRepository = positionRepository;
    }

    @Transactional(readOnly = true)
    public FieldCityInitResponse init(String mappingTypeValue) {
        FieldCityMappingType mappingType = FieldCityMappingType.from(mappingTypeValue);
        List<FieldCityStateDto> states = stateCodeRepository.findAll(STATE_SORT).stream()
                .map(state -> new FieldCityStateDto(blankToNull(state.getStateCde()), blankToNull(state.getStateNme())))
                .toList();
        List<FieldCityCityDto> cities = cityCodeRepository.findAll(CITY_SORT).stream()
                .map(this::toCityDto)
                .toList();
        return new FieldCityInitResponse(
                mappingType.name(),
                mappingType == FieldCityMappingType.FIELD ? "实地工作区域管理" : "征信员工作区域管理",
                mappingType == FieldCityMappingType.FIELD ? "Field-Region Mapping" : "Controller-Region Mapping",
                states,
                cities);
    }

    @Transactional(readOnly = true)
    public FieldCityQueryResponse query(String mappingTypeValue, String cityCode, int pageIndex, int pageSize) {
        FieldCityMappingType mappingType = FieldCityMappingType.from(mappingTypeValue);
        String normalizedCityCode = blankToNull(cityCode);
        if (normalizedCityCode == null) {
            int normalizedPageIndex = Math.max(1, pageIndex);
            int normalizedPageSize = pageSize <= 0 ? 10 : pageSize;
            Page<FieldCity> page = fieldCityRepository.findByIsControllerOrderByCityCdeAscPositionIdAsc(
                    mappingType.getIsControllerFlag(),
                    PageRequest.of(normalizedPageIndex - 1, normalizedPageSize));
            Map<String, Position> positions = loadPositions(page.getContent());
            List<FieldCityItemDto> list = page.getContent().stream()
                    .map(item -> toItemDto(item, positions.get(item.getPositionId())))
                    .toList();
            return new FieldCityQueryResponse(
                    mappingType.name(),
                    true,
                    null,
                    PageInfo.of(normalizedPageIndex, normalizedPageSize, page.getTotalElements(), list),
                    List.of());
        }

        CityCode city = findCity(normalizedCityCode);
        List<FieldCity> mappings = fieldCityRepository.findByIsControllerAndCityCdeOrderByPositionIdAsc(
                mappingType.getIsControllerFlag(),
                normalizedCityCode);
        Map<String, Position> positions = loadPositions(mappings);
        List<FieldCityItemDto> list = mappings.stream()
                .map(item -> toItemDto(item, positions.get(item.getPositionId())))
                .toList();
        return new FieldCityQueryResponse(mappingType.name(), false, toCityDto(city), null, list);
    }

    @Transactional(readOnly = true)
    public FieldCityPreAddResponse preAdd(String mappingTypeValue, String cityCode) {
        FieldCityMappingType mappingType = FieldCityMappingType.from(mappingTypeValue);
        CityCode city = findCity(cityCode);
        List<FieldCityPositionOptionDto> candidates = positionRepository.findAll(POSITION_SORT).stream()
                .map(position -> new FieldCityPositionOptionDto(
                        blankToNull(position.getPositionId()),
                        firstNonBlank(position.getPositionName(), position.getPositionNameEn(), position.getPositionId())))
                .toList();
        return new FieldCityPreAddResponse(mappingType.name(), toCityDto(city), candidates);
    }

    @Transactional
    public void create(FieldCityCreateRequest req, String userId) {
        if (req == null) {
            throw new WcsException("FIELD_CITY_INVALID_REQUEST", "请求体不能为空");
        }
        FieldCityMappingType mappingType = FieldCityMappingType.from(req.getMappingType());
        String cityCode = requireText(req.getCityCode(), "城市编码不能为空");
        String positionId = requireText(req.getPositionId(), "岗位ID不能为空");
        int power = requirePower(req.getPower());

        CityCode city = findCity(cityCode);
        findPosition(positionId);

        fieldCityRepository.findByCityCdeAndPositionId(cityCode, positionId).ifPresent(existing -> {
            throw new WcsException(
                    "FIELD_CITY_EXISTS",
                    "Y".equalsIgnoreCase(existing.getIsController()) ? "此岗位已经在征信员岗位与城市映射功能里分配" : "此岗位已经在实地岗位与城市映射功能里分配");
        });

        FieldCity fieldCity = new FieldCity();
        fieldCity.setCityCde(cityCode);
        fieldCity.setPositionId(positionId);
        fieldCity.setCityName(blankToNull(city.getCityNme()));
        fieldCity.setPower(power);
        fieldCity.setUpdateBy(blankToNull(userId));
        fieldCity.setUpdateTime(LocalDateTime.now());
        fieldCity.setIsController(mappingType.getIsControllerFlag());
        fieldCityRepository.save(fieldCity);
    }

    @Transactional(readOnly = true)
    public FieldCityDetailDto detail(String mappingTypeValue, String cityCode, String positionId) {
        FieldCityMappingType mappingType = FieldCityMappingType.from(mappingTypeValue);
        FieldCity mapping = findMapping(cityCode, positionId, mappingType);
        Position position = findPosition(mapping.getPositionId());
        return new FieldCityDetailDto(
                mappingType.name(),
                blankToNull(mapping.getCityCde()),
                blankToNull(mapping.getCityName()),
                blankToNull(mapping.getPositionId()),
                firstNonBlank(position.getPositionName(), position.getPositionNameEn(), position.getPositionId()),
                mapping.getPower() == null ? 0 : mapping.getPower());
    }

    @Transactional
    public void update(String cityCode, String positionId, FieldCityUpdateRequest req, String userId) {
        if (req == null) {
            throw new WcsException("FIELD_CITY_INVALID_REQUEST", "请求体不能为空");
        }
        FieldCityMappingType mappingType = FieldCityMappingType.from(req.getMappingType());
        FieldCity mapping = findMapping(cityCode, positionId, mappingType);
        mapping.setPower(requirePower(req.getPower()));
        mapping.setUpdateBy(blankToNull(userId));
        mapping.setUpdateTime(LocalDateTime.now());
        fieldCityRepository.save(mapping);
    }

    @Transactional
    public void delete(String mappingTypeValue, String cityCode, String positionId) {
        FieldCityMappingType mappingType = FieldCityMappingType.from(mappingTypeValue);
        FieldCity mapping = findMapping(cityCode, positionId, mappingType);
        fieldCityRepository.deleteByCityCdeAndPositionId(mapping.getCityCde(), mapping.getPositionId());
    }

    private Map<String, Position> loadPositions(List<FieldCity> mappings) {
        return positionRepository.findAllById(mappings.stream().map(FieldCity::getPositionId).distinct().toList()).stream()
                .collect(Collectors.toMap(Position::getPositionId, Function.identity(), (left, right) -> left));
    }

    private FieldCity findMapping(String cityCode, String positionId, FieldCityMappingType mappingType) {
        String normalizedCityCode = requireText(cityCode, "城市编码不能为空");
        String normalizedPositionId = requireText(positionId, "岗位ID不能为空");
        FieldCity mapping = fieldCityRepository.findByCityCdeAndPositionId(normalizedCityCode, normalizedPositionId)
                .orElseThrow(() -> new WcsException("FIELD_CITY_NOT_FOUND", "城市岗位映射不存在: " + normalizedCityCode + "/" + normalizedPositionId));
        if (!mappingType.getIsControllerFlag().equalsIgnoreCase(mapping.getIsController())) {
            throw new WcsException("FIELD_CITY_TYPE_MISMATCH", "当前菜单下找不到对应的城市岗位映射");
        }
        return mapping;
    }

    private CityCode findCity(String cityCode) {
        String normalizedCityCode = requireText(cityCode, "城市编码不能为空");
        return cityCodeRepository.findById(normalizedCityCode)
                .orElseThrow(() -> new WcsException("FIELD_CITY_CITY_NOT_FOUND", "城市不存在: " + normalizedCityCode));
    }

    private Position findPosition(String positionId) {
        String normalizedPositionId = requireText(positionId, "岗位ID不能为空");
        return positionRepository.findById(normalizedPositionId)
                .orElseThrow(() -> new WcsException("FIELD_CITY_POSITION_NOT_FOUND", "岗位不存在: " + normalizedPositionId));
    }

    private FieldCityItemDto toItemDto(FieldCity item, Position position) {
        return new FieldCityItemDto(
                blankToNull(item.getCityCde()),
                blankToNull(item.getCityName()),
                blankToNull(item.getPositionId()),
                firstNonBlank(position == null ? null : position.getPositionName(), position == null ? null : position.getPositionNameEn(), item.getPositionId()),
                item.getPower() == null ? 0 : item.getPower());
    }

    private FieldCityCityDto toCityDto(CityCode cityCode) {
        return new FieldCityCityDto(
                blankToNull(cityCode.getStateCde()),
                blankToNull(cityCode.getCityCde()),
                blankToNull(cityCode.getCityNme()));
    }

    private int requirePower(Integer power) {
        if (power == null || power < 0 || power > 999) {
            throw new WcsException("FIELD_CITY_INVALID_POWER", "权重必须是 0 到 999 之间的整数");
        }
        return power;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("FIELD_CITY_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }
}
