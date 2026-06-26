package com.worldline.wcs.web.tabpage.inforepair;

import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.cases.ContractSum;
import com.worldline.wcs.base.jpa.cases.ContractSumRepository;
import com.worldline.wcs.base.jpa.fieldcity.CityCodeRepository;
import com.worldline.wcs.base.jpa.fieldcity.StateCodeRepository;
import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairAddress;
import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairAddressRepository;
import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairCar;
import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairCarRepository;
import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairFeedback;
import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairFeedbackRepository;
import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairOutsoc;
import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairOutsocRepository;
import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairPhone;
import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairPhoneRepository;
import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairStatus;
import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairStatusRepository;
import com.worldline.wcs.base.jpa.repossessionentry.RepossEntry;
import com.worldline.wcs.base.jpa.repossessionentry.RepossEntryRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.util.WcsValidation;
import com.worldline.wcs.base.util.WcsStrings;
import com.worldline.wcs.base.util.WcsIds;
import com.worldline.wcs.base.util.WcsDates;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabDto.AddressRowDto;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabDto.AdminAreaRowDto;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabDto.FeedbackDetailDto;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabDto.FeedbackHistoryRowDto;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabDto.LoanInfoDto;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabDto.OutsocRowDto;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabDto.PhoneRowDto;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabDto.RegionOptionDto;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabDto.SecurityRowDto;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabDto.VehicleInfoDto;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabRequests.AddressSaveRequest;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabRequests.CarRemarkRequest;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabRequests.FeedbackSaveRequest;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabRequests.OutsocSaveRequest;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabRequests.PhoneSaveRequest;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabRequests.StatusSaveRequest;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 信息修复页签服务。
 * 复刻旧 {@code InfoRepairProWebAction} / {@code SMEInfoRepairProWebAction} 的查询与写操作语义。
 */
@Service
public class InfoRepairTabService {
    private static final Logger log = LoggerFactory.getLogger(InfoRepairTabService.class);

    private static final String BAD_REQUEST = "INFO_REPAIR_BAD_REQUEST";

    private static final Set<String> FEEDBACK_TYPES = Set.of("P", "A", "O");

    private static final String ADMIN_AREA_SQL = """
            select a.seq_id         seq_id,
                   a.data_type      data_type,
                   a.town_area      town_area,
                   a.village_street village_street,
                   a.data           data,
                   a.remark         remark,
                   a.update_time    update_time,
                   a.update_user    update_user,
                   b.state_nme      state_nme,
                   c.city_nme       city_nme
              from ct_info_repair_data a
              left join state_code b on a.state_name = b.state_cde
              left join city_code c on a.city_name = c.city_cde
            """;

    private final CaseSumNewRepository caseSumNewRepository;
    private final ContractSumRepository contractSumRepository;
    private final InfoRepairPhoneRepository phoneRepository;
    private final InfoRepairAddressRepository addressRepository;
    private final InfoRepairOutsocRepository outsocRepository;
    private final InfoRepairFeedbackRepository feedbackRepository;
    private final InfoRepairCarRepository carRepository;
    private final InfoRepairStatusRepository statusRepository;
    private final RepossEntryRepository repossEntryRepository;
    private final StateCodeRepository stateCodeRepository;
    private final CityCodeRepository cityCodeRepository;
    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final CurrentRequestContextService currentRequestContextService;

    public InfoRepairTabService(
            CaseSumNewRepository caseSumNewRepository,
            ContractSumRepository contractSumRepository,
            InfoRepairPhoneRepository phoneRepository,
            InfoRepairAddressRepository addressRepository,
            InfoRepairOutsocRepository outsocRepository,
            InfoRepairFeedbackRepository feedbackRepository,
            InfoRepairCarRepository carRepository,
            InfoRepairStatusRepository statusRepository,
            RepossEntryRepository repossEntryRepository,
            StateCodeRepository stateCodeRepository,
            CityCodeRepository cityCodeRepository,
            NamedParameterJdbcTemplate jdbcTemplate,
            CurrentRequestContextService currentRequestContextService) {
        this.caseSumNewRepository = caseSumNewRepository;
        this.contractSumRepository = contractSumRepository;
        this.phoneRepository = phoneRepository;
        this.addressRepository = addressRepository;
        this.outsocRepository = outsocRepository;
        this.feedbackRepository = feedbackRepository;
        this.carRepository = carRepository;
        this.statusRepository = statusRepository;
        this.repossEntryRepository = repossEntryRepository;
        this.stateCodeRepository = stateCodeRepository;
        this.cityCodeRepository = cityCodeRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.currentRequestContextService = currentRequestContextService;
    }

    /**
     * 查询信息修复页签完整数据。
     */
    @Transactional(readOnly = true)
    public InfoRepairTabDto detail(String caseId, String contractNo) {
        CaseSumNew caseSum = loadCaseSum(caseId);
        ContractSum contractSum = resolveContractSum(caseSum, contractNo);
        boolean smeMode = "Y".equals(caseSum.getSmeFlag());
        if (smeMode && contractSum == null) {
            throw new WcsException("INFO_REPAIR_CONTRACT_REQUIRED", "SME 案件必须提供 contractNo");
        }
        String cityCde = smeMode ? WcsStrings.blankToNull(contractSum.getCityCde()) : WcsStrings.blankToNull(caseSum.getCityCde());
        Long contractId = smeMode ? contractSum.getContractId() : caseSum.getContractId();
        Map<String, Object> customerView = loadCustomerView(contractId);

        LoanInfoDto loanInfo = buildLoanInfo(caseSum, contractSum, customerView);
        VehicleInfoDto vehicleInfo = smeMode ? null : buildVehicleInfo(caseSum);
        String carRemark = carRepository.findById(caseId).map(InfoRepairCar::getRemark).orElse(null);
        String repairStatus = statusRepository.findById(caseId)
                .map(InfoRepairStatus::getStatus)
                .orElse(WcsStrings.blankToNull(caseSum.getRepairStatus()));

        return new InfoRepairTabDto(
                smeMode,
                loanInfo,
                vehicleInfo,
                carRemark,
                loadPhones(caseId),
                loadAddresses(caseId),
                loadOutsocs(caseId),
                loadAdminAreas(cityCde),
                loadSecurityList(cityCde),
                repairStatus);
    }

    @Transactional
    public InfoRepairTabDto saveCarRemark(CarRemarkRequest request) {
        String caseId = WcsValidation.requireText(request == null ? null : request.caseId(), BAD_REQUEST, "caseId 不能为空");
        CaseSumNew caseSum = loadCaseSum(caseId);
        String contractNo = WcsStrings.firstNonBlank(WcsStrings.blankToNull(request.contractNo()), WcsStrings.blankToNull(caseSum.getContractNo()));
        InfoRepairCar car = carRepository.findById(caseId).orElseGet(InfoRepairCar::new);
        car.setCaseId(caseId);
        car.setContractNo(contractNo);
        car.setRemark(WcsStrings.blankToNull(request.carRemark()));
        car.setUpdateUser(WcsStrings.blankToNull(currentUserId()));
        car.setUpdateTime(now());
        carRepository.save(car);
        return detail(caseId, contractNo);
    }

    @Transactional
    public InfoRepairTabDto createPhone(PhoneSaveRequest request) {
        validatePhoneRequest(request);
        CaseSumNew caseSum = loadCaseSum(request.caseId());
        String contractNo = resolveContractNo(caseSum, request.contractNo());
        InfoRepairPhone phone = new InfoRepairPhone();
        phone.setId(WcsIds.newUuidHex());
        applyPhone(phone, request, contractNo, true);
        phoneRepository.save(phone);
        appendFeedbackHistory(caseSum, phone.getId(), "P", request.isValid(), request.remark());
        return detail(request.caseId(), contractNo);
    }

    @Transactional
    public InfoRepairTabDto updatePhone(String id, PhoneSaveRequest request) {
        validatePhoneRequest(request);
        InfoRepairPhone phone = loadPhone(id);
        if (!Objects.equals(phone.getCaseId(), request.caseId())) {
            throw new WcsException("INFO_REPAIR_PHONE_MISMATCH", "电话记录与案件不匹配");
        }
        CaseSumNew caseSum = loadCaseSum(request.caseId());
        String contractNo = resolveContractNo(caseSum, request.contractNo(), phone.getContractNo());
        applyPhone(phone, request, phone.getContractNo(), false);
        phoneRepository.save(phone);
        appendFeedbackHistory(caseSum, phone.getId(), "P", request.isValid(), request.remark());
        return detail(request.caseId(), contractNo);
    }

    @Transactional
    public InfoRepairTabDto createAddress(AddressSaveRequest request) {
        validateAddressRequest(request);
        CaseSumNew caseSum = loadCaseSum(request.caseId());
        String contractNo = resolveContractNo(caseSum, request.contractNo());
        InfoRepairAddress address = new InfoRepairAddress();
        address.setId(WcsIds.newUuidHex());
        applyAddress(address, request, contractNo, true);
        addressRepository.save(address);
        appendFeedbackHistory(caseSum, address.getId(), "A", request.isValid(), request.remark());
        return detail(request.caseId(), contractNo);
    }

    @Transactional
    public InfoRepairTabDto updateAddress(String id, AddressSaveRequest request) {
        validateAddressRequest(request);
        InfoRepairAddress address = loadAddress(id);
        if (!Objects.equals(address.getCaseId(), request.caseId())) {
            throw new WcsException("INFO_REPAIR_ADDRESS_MISMATCH", "地址记录与案件不匹配");
        }
        CaseSumNew caseSum = loadCaseSum(request.caseId());
        String contractNo = resolveContractNo(caseSum, request.contractNo(), address.getContractNo());
        applyAddress(address, request, address.getContractNo(), false);
        addressRepository.save(address);
        appendFeedbackHistory(caseSum, address.getId(), "A", request.isValid(), request.remark());
        return detail(request.caseId(), contractNo);
    }

    @Transactional
    public InfoRepairTabDto createOutsoc(OutsocSaveRequest request) {
        validateOutsocRequest(request);
        CaseSumNew caseSum = loadCaseSum(request.caseId());
        String contractNo = resolveContractNo(caseSum, request.contractNo());
        InfoRepairOutsoc outsoc = new InfoRepairOutsoc();
        outsoc.setId(WcsIds.newUuidHex());
        applyOutsoc(outsoc, request, contractNo, true);
        outsocRepository.save(outsoc);
        appendFeedbackHistory(caseSum, outsoc.getId(), "O", request.isValid(), request.remark());
        return detail(request.caseId(), contractNo);
    }

    @Transactional
    public InfoRepairTabDto updateOutsoc(String id, OutsocSaveRequest request) {
        validateOutsocRequest(request);
        InfoRepairOutsoc outsoc = loadOutsoc(id);
        if (!Objects.equals(outsoc.getCaseId(), request.caseId())) {
            throw new WcsException("INFO_REPAIR_OUTSOC_MISMATCH", "外包记录与案件不匹配");
        }
        CaseSumNew caseSum = loadCaseSum(request.caseId());
        String contractNo = resolveContractNo(caseSum, request.contractNo(), outsoc.getContractNo());
        applyOutsoc(outsoc, request, outsoc.getContractNo(), false);
        outsocRepository.save(outsoc);
        appendFeedbackHistory(caseSum, outsoc.getId(), "O", request.isValid(), request.remark());
        return detail(request.caseId(), contractNo);
    }

    @Transactional(readOnly = true)
    public FeedbackDetailDto feedbackDetail(String caseId, String feedbackId, String feedbackType) {
        WcsValidation.requireText(feedbackId, BAD_REQUEST, "feedbackId 不能为空");
        requireFeedbackType(feedbackType);
        List<InfoRepairFeedback> history = feedbackRepository.findByFeedbackIdAndFeedbackTypeOrderByUpdateTimeDesc(
                feedbackId, feedbackType);
        InfoRepairFeedback latest = history.isEmpty() ? null : history.get(0);
        return new FeedbackDetailDto(
                feedbackId,
                feedbackType,
                WcsStrings.blankToNull(caseId),
                latest == null ? null : latest.getIsValid(),
                latest == null ? null : latest.getRemark(),
                history.stream().map(this::toFeedbackHistory).toList());
    }

    @Transactional
    public FeedbackDetailDto saveFeedback(FeedbackSaveRequest request) {
        String caseId = WcsValidation.requireText(request == null ? null : request.caseId(), BAD_REQUEST, "caseId 不能为空");
        String feedbackId = WcsValidation.requireText(request.feedbackId(), BAD_REQUEST, "feedbackId 不能为空");
        String feedbackType = WcsValidation.requireText(request.feedbackType(), BAD_REQUEST, "feedbackType 不能为空");
        String isValid = WcsValidation.requireText(request.isValid(), BAD_REQUEST, "isValid 不能为空");
        requireFeedbackType(feedbackType);
        CaseSumNew caseSum = loadCaseSum(caseId);
        syncSourceRecord(feedbackType, feedbackId, isValid, request.remark());
        appendFeedbackHistory(caseSum, feedbackId, feedbackType, isValid, request.remark());
        return feedbackDetail(caseId, feedbackId, feedbackType);
    }

    @Transactional
    public InfoRepairTabDto saveStatus(StatusSaveRequest request) {
        String caseId = WcsValidation.requireText(request == null ? null : request.caseId(), BAD_REQUEST, "caseId 不能为空");
        String status = WcsValidation.requireText(request.status(), BAD_REQUEST, "status 不能为空");
        CaseSumNew caseSum = loadCaseSum(caseId);
        String contractNo = WcsStrings.firstNonBlank(WcsStrings.blankToNull(request.contractNo()), WcsStrings.blankToNull(caseSum.getContractNo()));

        InfoRepairStatus repairStatus = statusRepository.findById(caseId).orElseGet(InfoRepairStatus::new);
        repairStatus.setCaseId(caseId);
        repairStatus.setContractNo(contractNo);
        repairStatus.setStatus(status);
        repairStatus.setUpdateUser(WcsStrings.blankToNull(currentUserId()));
        repairStatus.setUpdateTime(now());
        statusRepository.save(repairStatus);

        // 旧逻辑同步写回案件汇总表的信息修复状态字段。
        caseSum.setRepairStatus(status);
        caseSumNewRepository.save(caseSum);
        return detail(caseId, contractNo);
    }

    @Transactional(readOnly = true)
    public List<RegionOptionDto> listProvinces() {
        return stateCodeRepository.findAll(Sort.by("stateCde")).stream()
                .map(state -> new RegionOptionDto(state.getStateCde(), state.getStateNme()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RegionOptionDto> listCities(String stateCde) {
        String normalizedState = WcsValidation.requireText(stateCde, BAD_REQUEST, "stateCde 不能为空");
        return cityCodeRepository.findAll(Sort.by("cityCde")).stream()
                .filter(city -> normalizedState.equals(city.getStateCde()))
                .map(city -> new RegionOptionDto(city.getCityCde(), city.getCityNme()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RegionOptionDto> listTowns(String stateCde, String cityCode) {
        WcsValidation.requireText(stateCde, BAD_REQUEST, "stateCde 不能为空");
        WcsValidation.requireText(cityCode, BAD_REQUEST, "cityCode 不能为空");
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("stateCde", stateCde)
                .addValue("cityCode", cityCode);
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "select distinct town_area from ct_info_repair_data where data_type = 'AA' and state_name = :stateCde and city_name = :cityCode order by town_area",
                params);
        List<RegionOptionDto> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            String town = WcsStrings.asString(row.get("TOWN_AREA"), row.get("town_area"));
            if (StringUtils.hasText(town)) {
                result.add(new RegionOptionDto(town, town));
            }
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<AdminAreaRowDto> searchAdminArea(String stateCde, String cityCode, String townName, String villageStreet) {
        WcsValidation.requireText(stateCde, BAD_REQUEST, "stateCde 不能为空");
        WcsValidation.requireText(cityCode, BAD_REQUEST, "cityCode 不能为空");
        StringBuilder sql = new StringBuilder(ADMIN_AREA_SQL).append(" where a.data_type = 'AA' ");
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("stateCde", stateCde)
                .addValue("cityCode", cityCode);
        sql.append(" and a.state_name = :stateCde and a.city_name = :cityCode ");
        if (StringUtils.hasText(townName) && !"0".equals(townName)) {
            sql.append(" and a.town_area = :townName ");
            params.addValue("townName", townName);
        }
        if (StringUtils.hasText(villageStreet)) {
            sql.append(" and a.village_street like :villageStreet ");
            params.addValue("villageStreet", "%" + villageStreet.trim() + "%");
        }
        sql.append(" order by a.town_area, a.village_street");
        return jdbcTemplate.queryForList(sql.toString(), params).stream()
                .map(this::toAdminAreaRow)
                .toList();
    }

    private CaseSumNew loadCaseSum(String caseId) {
        return caseSumNewRepository.findById(WcsValidation.requireText(caseId, BAD_REQUEST, "caseId 不能为空"))
                .orElseThrow(() -> new WcsException("INFO_REPAIR_CASE_NOT_FOUND", "案件不存在"));
    }

    private ContractSum resolveContractSum(CaseSumNew caseSum, String contractNo) {
        String normalizedContractNo = WcsStrings.blankToNull(contractNo);
        if (!StringUtils.hasText(normalizedContractNo)) {
            return null;
        }
        return contractSumRepository.findFirstByCaseIdAndContractNo(caseSum.getCaseId(), normalizedContractNo)
                .orElse(null);
    }

    private String resolveContractNo(CaseSumNew caseSum, String requestContractNo) {
        return WcsStrings.firstNonBlank(
                WcsStrings.blankToNull(requestContractNo),
                WcsStrings.blankToNull(caseSum.getContractNo()));
    }

    private String resolveContractNo(CaseSumNew caseSum, String requestContractNo, String existingContractNo) {
        return WcsStrings.firstNonBlank(
                WcsStrings.blankToNull(requestContractNo),
                WcsStrings.blankToNull(existingContractNo),
                WcsStrings.blankToNull(caseSum.getContractNo()));
    }

    private Map<String, Object> loadCustomerView(Long contractId) {
        if (contractId == null) {
            return Map.of();
        }
        MapSqlParameterSource params = new MapSqlParameterSource("contractId", contractId);
        try {
            return jdbcTemplate.queryForMap(
                    "select PROPOSAL_NBR, business_partner_nme, nid_nbr from CUSTOMER_VIEW where CONTRACT_ID = :contractId",
                    params);
        } catch (EmptyResultDataAccessException ex) {
            log.error("loadCustomerView: 查询客户视图失败", ex);
            return Map.of();
        }
    }

    private LoanInfoDto buildLoanInfo(CaseSumNew caseSum, ContractSum contractSum, Map<String, Object> customerView) {
        String businessPartnerName = WcsStrings.firstNonBlank(
                WcsStrings.asString(customerView.get("BUSINESS_PARTNER_NME"), customerView.get("business_partner_nme")),
                contractSum == null ? null : contractSum.getBusinessPartnerName(),
                caseSum.getBusinessPartnerName());
        String contractNo = contractSum == null ? caseSum.getContractNo() : contractSum.getContractNo();
        String nidNbr = WcsStrings.asString(customerView.get("NID_NBR"), customerView.get("nid_nbr"));
        String proposalNbr = WcsStrings.asString(customerView.get("PROPOSAL_NBR"), customerView.get("proposal_nbr"));
        String cityName = caseSum.getCityNme();
        return new LoanInfoDto(businessPartnerName, contractNo, nidNbr, proposalNbr, cityName);
    }

    private VehicleInfoDto buildVehicleInfo(CaseSumNew caseSum) {
        String carColour = repossEntryRepository.findFirstByCaseId(caseSum.getCaseId())
                .map(RepossEntry::getColor)
                .filter(StringUtils::hasText)
                .orElseGet(() -> loadCarColourFallback(caseSum.getCaseId()));
        return new VehicleInfoDto(
                caseSum.getVehicleRegNbr(),
                carColour,
                caseSum.getVinNbr(),
                caseSum.getEngineNo(),
                caseSum.getAssetModelDsc());
    }

    private String loadCarColourFallback(String caseId) {
        MapSqlParameterSource params = new MapSqlParameterSource("caseId", caseId);
        try {
            Map<String, Object> row = jdbcTemplate.queryForMap(
                    "select car_Color from BD_CAR_INFO where create_Time is not null and case_Id = :caseId order by create_Time desc fetch first 1 rows only",
                    params);
            return WcsStrings.asString(row.get("CAR_COLOR"), row.get("car_Color"));
        } catch (EmptyResultDataAccessException ex) {
            return null;
        }
    }

    private List<PhoneRowDto> loadPhones(String caseId) {
        return phoneRepository.findByCaseIdOrderByUpdateTimeDesc(caseId).stream()
                .map(phone -> new PhoneRowDto(
                        phone.getId(),
                        phone.getRole(),
                        phone.getBussinessName(),
                        phone.getPhoneType(),
                        phone.getPhoneNbr(),
                        phone.getSource(),
                        phone.getIsValid(),
                        phone.getRemark(),
                        phone.getUpdateUser(),
                        WcsDates.formatDateTime(phone.getUpdateTime())))
                .toList();
    }

    private List<AddressRowDto> loadAddresses(String caseId) {
        return addressRepository.findByCaseIdOrderByUpdateTimeDesc(caseId).stream()
                .map(address -> new AddressRowDto(
                        address.getId(),
                        address.getRole(),
                        address.getBussinessName(),
                        address.getAddressType(),
                        address.getAddressDetail(),
                        address.getSource(),
                        address.getIsValid(),
                        address.getRemark(),
                        address.getUpdateUser(),
                        WcsDates.formatDateTime(address.getUpdateTime())))
                .toList();
    }

    private List<OutsocRowDto> loadOutsocs(String caseId) {
        return outsocRepository.findByCaseIdOrderByUpdateTimeDesc(caseId).stream()
                .map(outsoc -> new OutsocRowDto(
                        outsoc.getId(),
                        outsoc.getOutsocName(),
                        outsoc.getIsValid(),
                        outsoc.getRemark(),
                        outsoc.getUpdateUser(),
                        WcsDates.formatDateTime(outsoc.getUpdateTime())))
                .toList();
    }

    private List<AdminAreaRowDto> loadAdminAreas(String cityCde) {
        if (!StringUtils.hasText(cityCde)) {
            return List.of();
        }
        MapSqlParameterSource params = new MapSqlParameterSource("cityCde", cityCde);
        return jdbcTemplate.queryForList(ADMIN_AREA_SQL + " where a.data_type = 'AA' and a.city_name = :cityCde", params).stream()
                .map(this::toAdminAreaRow)
                .toList();
    }

    private List<SecurityRowDto> loadSecurityList(String cityCde) {
        if (!StringUtils.hasText(cityCde)) {
            return List.of();
        }
        MapSqlParameterSource params = new MapSqlParameterSource("cityCde", cityCde);
        return jdbcTemplate.queryForList(
                        ADMIN_AREA_SQL + " where a.data_type in ('SS','AF') and a.city_name = :cityCde",
                        params).stream()
                .map(row -> new SecurityRowDto(
                        WcsStrings.asString(row.get("DATA_TYPE"), row.get("data_type")),
                        WcsStrings.asString(row.get("STATE_NME"), row.get("state_nme")),
                        WcsStrings.asString(row.get("CITY_NME"), row.get("city_nme")),
                        WcsStrings.asString(row.get("DATA"), row.get("data"))))
                .toList();
    }

    private AdminAreaRowDto toAdminAreaRow(Map<String, Object> row) {
        return new AdminAreaRowDto(
                WcsStrings.asString(row.get("STATE_NME"), row.get("state_nme")),
                WcsStrings.asString(row.get("CITY_NME"), row.get("city_nme")),
                WcsStrings.asString(row.get("TOWN_AREA"), row.get("town_area")),
                WcsStrings.asString(row.get("VILLAGE_STREET"), row.get("village_street")),
                WcsStrings.asString(row.get("DATA"), row.get("data")));
    }

    private FeedbackHistoryRowDto toFeedbackHistory(InfoRepairFeedback feedback) {
        return new FeedbackHistoryRowDto(
                feedback.getIsValid(),
                feedback.getRemark(),
                feedback.getUpdateUser(),
                WcsDates.formatDateTime(feedback.getUpdateTime()));
    }

    private void validatePhoneRequest(PhoneSaveRequest request) {
        WcsValidation.requireText(request == null ? null : request.caseId(), BAD_REQUEST, "caseId 不能为空");
        WcsValidation.requireText(request.role(), BAD_REQUEST, "role 不能为空");
        WcsValidation.requireText(request.businessName(), BAD_REQUEST, "businessName 不能为空");
        WcsValidation.requireText(request.phoneType(), BAD_REQUEST, "phoneType 不能为空");
        WcsValidation.requireText(request.phoneNbr(), BAD_REQUEST, "phoneNbr 不能为空");
        WcsValidation.requireText(request.source(), BAD_REQUEST, "source 不能为空");
        WcsValidation.requireText(request.isValid(), BAD_REQUEST, "isValid 不能为空");
    }

    private void validateAddressRequest(AddressSaveRequest request) {
        WcsValidation.requireText(request == null ? null : request.caseId(), BAD_REQUEST, "caseId 不能为空");
        WcsValidation.requireText(request.role(), BAD_REQUEST, "role 不能为空");
        WcsValidation.requireText(request.businessName(), BAD_REQUEST, "businessName 不能为空");
        WcsValidation.requireText(request.addressType(), BAD_REQUEST, "addressType 不能为空");
        WcsValidation.requireText(request.addressDetail(), BAD_REQUEST, "addressDetail 不能为空");
        WcsValidation.requireText(request.source(), BAD_REQUEST, "source 不能为空");
        WcsValidation.requireText(request.isValid(), BAD_REQUEST, "isValid 不能为空");
    }

    private void validateOutsocRequest(OutsocSaveRequest request) {
        WcsValidation.requireText(request == null ? null : request.caseId(), BAD_REQUEST, "caseId 不能为空");
        WcsValidation.requireText(request.outsocName(), BAD_REQUEST, "outsocName 不能为空");
        WcsValidation.requireText(request.isValid(), BAD_REQUEST, "isValid 不能为空");
    }

    private void applyPhone(InfoRepairPhone phone, PhoneSaveRequest request, String contractNo, boolean isNew) {
        if (isNew) {
            phone.setCaseId(request.caseId());
            phone.setContractNo(contractNo);
        }
        phone.setRole(WcsStrings.blankToNull(request.role()));
        phone.setBussinessName(WcsStrings.blankToNull(request.businessName()));
        phone.setPhoneType(WcsStrings.blankToNull(request.phoneType()));
        phone.setPhoneNbr(WcsStrings.blankToNull(request.phoneNbr()));
        phone.setSource(WcsStrings.blankToNull(request.source()));
        phone.setIsValid(WcsStrings.blankToNull(request.isValid()));
        phone.setRemark(WcsStrings.blankToNull(request.remark()));
        phone.setUpdateUser(WcsStrings.blankToNull(currentUserId()));
        phone.setUpdateTime(now());
    }

    private void applyAddress(
            InfoRepairAddress address,
            AddressSaveRequest request,
            String contractNo,
            boolean isNew) {
        if (isNew) {
            address.setCaseId(request.caseId());
            address.setContractNo(contractNo);
        }
        address.setRole(WcsStrings.blankToNull(request.role()));
        address.setBussinessName(WcsStrings.blankToNull(request.businessName()));
        address.setAddressType(WcsStrings.blankToNull(request.addressType()));
        address.setAddressDetail(WcsStrings.blankToNull(request.addressDetail()));
        address.setSource(WcsStrings.blankToNull(request.source()));
        address.setIsValid(WcsStrings.blankToNull(request.isValid()));
        address.setRemark(WcsStrings.blankToNull(request.remark()));
        address.setUpdateUser(WcsStrings.blankToNull(currentUserId()));
        address.setUpdateTime(now());
    }

    private void applyOutsoc(
            InfoRepairOutsoc outsoc,
            OutsocSaveRequest request,
            String contractNo,
            boolean isNew) {
        if (isNew) {
            outsoc.setCaseId(request.caseId());
            outsoc.setContractNo(contractNo);
        }
        outsoc.setOutsocName(WcsStrings.blankToNull(request.outsocName()));
        outsoc.setIsValid(WcsStrings.blankToNull(request.isValid()));
        outsoc.setRemark(WcsStrings.blankToNull(request.remark()));
        outsoc.setUpdateUser(WcsStrings.blankToNull(currentUserId()));
        outsoc.setUpdateTime(now());
    }

    private void appendFeedbackHistory(
            CaseSumNew caseSum,
            String feedbackId,
            String feedbackType,
            String isValid,
            String remark) {
        InfoRepairFeedback feedback = new InfoRepairFeedback();
        feedback.setId(WcsIds.newUuidHex());
        feedback.setCaseId(caseSum.getCaseId());
        feedback.setContractNo(caseSum.getContractNo());
        feedback.setFeedbackId(feedbackId);
        feedback.setFeedbackType(feedbackType);
        feedback.setIsValid(WcsStrings.blankToNull(isValid));
        feedback.setRemark(WcsStrings.blankToNull(remark));
        feedback.setUpdateUser(WcsStrings.blankToNull(currentUserId()));
        feedback.setUpdateTime(now());
        feedbackRepository.save(feedback);
    }

    private String currentUserId() {
        return currentRequestContextService.currentUserId();
    }

    /**
     * 使用反馈保存时，旧逻辑会同步更新源电话/地址/外包记录的有效性与备注。
     */
    private void syncSourceRecord(String feedbackType, String feedbackId, String isValid, String remark) {
        requireFeedbackType(feedbackType);
        if ("P".equals(feedbackType)) {
            InfoRepairPhone phone = loadPhone(feedbackId);
            phone.setIsValid(WcsStrings.blankToNull(isValid));
            phone.setRemark(WcsStrings.blankToNull(remark));
            phoneRepository.save(phone);
            return;
        }
        if ("A".equals(feedbackType)) {
            InfoRepairAddress address = loadAddress(feedbackId);
            address.setIsValid(WcsStrings.blankToNull(isValid));
            address.setRemark(WcsStrings.blankToNull(remark));
            addressRepository.save(address);
            return;
        }
        if ("O".equals(feedbackType)) {
            InfoRepairOutsoc outsoc = loadOutsoc(feedbackId);
            outsoc.setIsValid(WcsStrings.blankToNull(isValid));
            outsoc.setRemark(WcsStrings.blankToNull(remark));
            outsocRepository.save(outsoc);
        }
    }

    private void requireFeedbackType(String feedbackType) {
        WcsValidation.requireText(feedbackType, BAD_REQUEST, "feedbackType 不能为空");
        if (!FEEDBACK_TYPES.contains(feedbackType)) {
            throw new WcsException("INFO_REPAIR_INVALID_FEEDBACK_TYPE", "feedbackType 无效");
        }
    }

    private InfoRepairPhone loadPhone(String id) {
        return phoneRepository.findById(WcsValidation.requireText(id, BAD_REQUEST, "id 不能为空"))
                .orElseThrow(() -> new WcsException("INFO_REPAIR_PHONE_NOT_FOUND", "电话记录不存在"));
    }

    private InfoRepairAddress loadAddress(String id) {
        return addressRepository.findById(WcsValidation.requireText(id, BAD_REQUEST, "id 不能为空"))
                .orElseThrow(() -> new WcsException("INFO_REPAIR_ADDRESS_NOT_FOUND", "地址记录不存在"));
    }

    private InfoRepairOutsoc loadOutsoc(String id) {
        return outsocRepository.findById(WcsValidation.requireText(id, BAD_REQUEST, "id 不能为空"))
                .orElseThrow(() -> new WcsException("INFO_REPAIR_OUTSOC_NOT_FOUND", "外包记录不存在"));
    }


    private Date now() {
        return new Date();
    }
}
