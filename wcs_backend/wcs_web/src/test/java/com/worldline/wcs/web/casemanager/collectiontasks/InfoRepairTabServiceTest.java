package com.worldline.wcs.web.casemanager.collectiontasks;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.cases.ContractSumRepository;
import com.worldline.wcs.base.jpa.fieldcity.CityCodeRepository;
import com.worldline.wcs.base.jpa.fieldcity.StateCodeRepository;
import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairAddressRepository;
import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairCarRepository;
import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairFeedback;
import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairFeedbackRepository;
import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairOutsocRepository;
import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairPhone;
import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairPhoneRepository;
import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairStatus;
import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairStatusRepository;
import com.worldline.wcs.base.jpa.repossessionentry.RepossEntryRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabDto;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabDto.FeedbackDetailDto;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabRequests.FeedbackSaveRequest;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabRequests.PhoneSaveRequest;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabRequests.StatusSaveRequest;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabService;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@ExtendWith(MockitoExtension.class)
class InfoRepairTabServiceTest {

    @Mock
    private CaseSumNewRepository caseSumNewRepository;
    @Mock
    private ContractSumRepository contractSumRepository;
    @Mock
    private InfoRepairPhoneRepository phoneRepository;
    @Mock
    private InfoRepairAddressRepository addressRepository;
    @Mock
    private InfoRepairOutsocRepository outsocRepository;
    @Mock
    private InfoRepairFeedbackRepository feedbackRepository;
    @Mock
    private InfoRepairCarRepository carRepository;
    @Mock
    private InfoRepairStatusRepository statusRepository;
    @Mock
    private RepossEntryRepository repossEntryRepository;
    @Mock
    private StateCodeRepository stateCodeRepository;
    @Mock
    private CityCodeRepository cityCodeRepository;
    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;
    @Mock
    private CurrentRequestContextService currentRequestContextService;

    private InfoRepairTabService service;

    @BeforeEach
    void setUp() {
        when(currentRequestContextService.currentUserId()).thenReturn("USER-1");
        service = new InfoRepairTabService(
                caseSumNewRepository,
                contractSumRepository,
                phoneRepository,
                addressRepository,
                outsocRepository,
                feedbackRepository,
                carRepository,
                statusRepository,
                repossEntryRepository,
                stateCodeRepository,
                cityCodeRepository,
                jdbcTemplate,
                currentRequestContextService);
    }

    @Test
    void detailThrowsWhenCaseDoesNotExist() {
        when(caseSumNewRepository.findById("CASE-404")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.detail("CASE-404", null))
                .isInstanceOf(WcsException.class)
                .hasMessage("案件不存在");
    }

    @Test
    void detailThrowsWhenSmeCaseMissingContractNo() {
        CaseSumNew caseSum = baseCase();
        caseSum.setSmeFlag("Y");
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(caseSum));

        assertThatThrownBy(() -> service.detail("CASE-1", null))
                .isInstanceOf(WcsException.class)
                .hasMessage("SME 案件必须提供 contractNo");
    }

    @Test
    void detailMapsLoanVehicleAndLists() {
        CaseSumNew caseSum = baseCase();
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(caseSum));
        when(repossEntryRepository.findFirstByCaseId("CASE-1")).thenReturn(Optional.empty());
        when(phoneRepository.findByCaseIdOrderByUpdateTimeDesc("CASE-1")).thenReturn(List.of());
        when(addressRepository.findByCaseIdOrderByUpdateTimeDesc("CASE-1")).thenReturn(List.of());
        when(outsocRepository.findByCaseIdOrderByUpdateTimeDesc("CASE-1")).thenReturn(List.of());
        when(statusRepository.findById("CASE-1")).thenReturn(Optional.empty());
        when(carRepository.findById("CASE-1")).thenReturn(Optional.empty());
        when(jdbcTemplate.queryForMap(anyString(), any(MapSqlParameterSource.class))).thenReturn(Map.of(
                "PROPOSAL_NBR", "P-001",
                "nid_nbr", "110101199001011234"));
        when(jdbcTemplate.queryForList(anyString(), any(MapSqlParameterSource.class))).thenReturn(List.of(
                Map.of("STATE_NME", "上海", "CITY_NME", "上海市", "TOWN_AREA", "浦东新区", "VILLAGE_STREET", "张江镇", "DATA", "021-123456"),
                Map.of("DATA_TYPE", "SS", "STATE_NME", "上海", "CITY_NME", "上海市", "DATA", "http://social.example")));

        InfoRepairTabDto dto = service.detail("CASE-1", null);

        assertThat(dto.smeMode()).isFalse();
        assertThat(dto.loanInfo().businessPartnerName()).isEqualTo("张三");
        assertThat(dto.loanInfo().proposalNbr()).isEqualTo("P-001");
        assertThat(dto.vehicleInfo().vehicleRegNbr()).isEqualTo("沪A12345");
        assertThat(dto.adminAreas()).hasSize(1);
        assertThat(dto.securityList()).hasSize(1);
    }

    @Test
    void createPhonePersistsPhoneAndFeedback() {
        CaseSumNew caseSum = baseCase();
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(caseSum));
        when(repossEntryRepository.findFirstByCaseId("CASE-1")).thenReturn(Optional.empty());
        when(phoneRepository.findByCaseIdOrderByUpdateTimeDesc("CASE-1")).thenReturn(List.of());
        when(addressRepository.findByCaseIdOrderByUpdateTimeDesc("CASE-1")).thenReturn(List.of());
        when(outsocRepository.findByCaseIdOrderByUpdateTimeDesc("CASE-1")).thenReturn(List.of());
        when(statusRepository.findById("CASE-1")).thenReturn(Optional.empty());
        when(carRepository.findById("CASE-1")).thenReturn(Optional.empty());
        when(jdbcTemplate.queryForMap(anyString(), any(MapSqlParameterSource.class))).thenReturn(Map.of());
        when(jdbcTemplate.queryForList(anyString(), any(MapSqlParameterSource.class))).thenReturn(List.of());

        PhoneSaveRequest request = new PhoneSaveRequest(
                "CASE-1", "CN-001", "A", "张三", "手机", "13800000000", "外包", "Y", "测试备注");
        service.createPhone(request);

        ArgumentCaptor<InfoRepairPhone> phoneCaptor = ArgumentCaptor.forClass(InfoRepairPhone.class);
        verify(phoneRepository).save(phoneCaptor.capture());
        assertThat(phoneCaptor.getValue().getPhoneNbr()).isEqualTo("13800000000");
        assertThat(phoneCaptor.getValue().getContractNo()).isEqualTo("CN-001");
        verify(feedbackRepository).save(any());
    }

    @Test
    void updatePhoneThrowsWhenCaseMismatch() {
        InfoRepairPhone phone = new InfoRepairPhone();
        phone.setId("P-1");
        phone.setCaseId("CASE-OTHER");
        phone.setContractNo("CN-001");
        when(phoneRepository.findById("P-1")).thenReturn(Optional.of(phone));

        PhoneSaveRequest request = new PhoneSaveRequest(
                "CASE-1", "CN-001", "A", "张三", "手机", "13800000000", "外包", "Y", "测试备注");

        assertThatThrownBy(() -> service.updatePhone("P-1", request))
                .isInstanceOf(WcsException.class)
                .hasMessage("电话记录与案件不匹配");
    }

    @Test
    void feedbackDetailReturnsEmptyHistory() {
        when(feedbackRepository.findByFeedbackIdAndFeedbackTypeOrderByUpdateTimeDesc("P-1", "P"))
                .thenReturn(List.of());

        FeedbackDetailDto dto = service.feedbackDetail("CASE-1", "P-1", "P");

        assertThat(dto.feedbackId()).isEqualTo("P-1");
        assertThat(dto.isValid()).isNull();
        assertThat(dto.remark()).isNull();
        assertThat(dto.history()).isEmpty();
    }

    @Test
    void saveFeedbackSyncsSourcePhoneAndAppendsHistory() {
        CaseSumNew caseSum = baseCase();
        InfoRepairPhone phone = new InfoRepairPhone();
        phone.setId("P-1");
        phone.setCaseId("CASE-1");
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(caseSum));
        when(phoneRepository.findById("P-1")).thenReturn(Optional.of(phone));
        when(feedbackRepository.findByFeedbackIdAndFeedbackTypeOrderByUpdateTimeDesc("P-1", "P"))
                .thenReturn(List.of(new InfoRepairFeedback()));

        service.saveFeedback(new FeedbackSaveRequest("CASE-1", "P-1", "P", "N", "updated remark"));

        assertThat(phone.getIsValid()).isEqualTo("N");
        assertThat(phone.getRemark()).isEqualTo("updated remark");
        verify(phoneRepository).save(phone);
        verify(feedbackRepository).save(any());
    }

    @Test
    void feedbackDetailThrowsWhenFeedbackTypeInvalid() {
        assertThatThrownBy(() -> service.feedbackDetail("CASE-1", "P-1", "X"))
                .isInstanceOf(WcsException.class)
                .hasMessage("feedbackType 无效");
    }

    @Test
    void saveStatusUpdatesStatusAndCaseSum() {
        CaseSumNew caseSum = baseCase();
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(caseSum));
        when(statusRepository.findById("CASE-1")).thenReturn(Optional.empty());
        when(repossEntryRepository.findFirstByCaseId("CASE-1")).thenReturn(Optional.empty());
        when(phoneRepository.findByCaseIdOrderByUpdateTimeDesc("CASE-1")).thenReturn(List.of());
        when(addressRepository.findByCaseIdOrderByUpdateTimeDesc("CASE-1")).thenReturn(List.of());
        when(outsocRepository.findByCaseIdOrderByUpdateTimeDesc("CASE-1")).thenReturn(List.of());
        when(carRepository.findById("CASE-1")).thenReturn(Optional.empty());
        when(jdbcTemplate.queryForMap(anyString(), any(MapSqlParameterSource.class))).thenReturn(Map.of());
        when(jdbcTemplate.queryForList(anyString(), any(MapSqlParameterSource.class))).thenReturn(List.of());

        service.saveStatus(new StatusSaveRequest("CASE-1", "CN-001", "A"));

        ArgumentCaptor<InfoRepairStatus> statusCaptor = ArgumentCaptor.forClass(InfoRepairStatus.class);
        verify(statusRepository).save(statusCaptor.capture());
        assertThat(statusCaptor.getValue().getStatus()).isEqualTo("A");
        assertThat(caseSum.getRepairStatus()).isEqualTo("A");
        verify(caseSumNewRepository).save(caseSum);
    }

    private CaseSumNew baseCase() {
        CaseSumNew caseSum = new CaseSumNew();
        caseSum.setCaseId("CASE-1");
        caseSum.setContractNo("CN-001");
        caseSum.setContractId(100L);
        caseSum.setBusinessPartnerName("张三");
        caseSum.setCityCde("310100");
        caseSum.setCityNme("上海市");
        caseSum.setVehicleRegNbr("沪A12345");
        caseSum.setVinNbr("VIN-001");
        caseSum.setEngineNo("ENG-001");
        caseSum.setAssetModelDsc("SUV");
        return caseSum;
    }
}
