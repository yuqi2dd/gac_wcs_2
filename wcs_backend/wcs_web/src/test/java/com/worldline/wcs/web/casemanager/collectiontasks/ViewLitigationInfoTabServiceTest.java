package com.worldline.wcs.web.casemanager.collectiontasks;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.litiga.LitigaCourt;
import com.worldline.wcs.base.jpa.litiga.LitigaCourtRepository;
import com.worldline.wcs.base.jpa.litiga.LitigaDetail;
import com.worldline.wcs.base.jpa.litiga.LitigaDetailRepository;
import com.worldline.wcs.base.jpa.litiga.LitigaEstimate;
import com.worldline.wcs.base.jpa.litiga.LitigaEstimateRepository;
import com.worldline.wcs.base.jpa.litiga.LitigaFee;
import com.worldline.wcs.base.jpa.litiga.LitigaFeeRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.viewlitigationinfo.ViewLitigationInfoTabDto;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.viewlitigationinfo.ViewLitigationInfoTabService;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@ExtendWith(MockitoExtension.class)
class ViewLitigationInfoTabServiceTest {

    @Mock
    private CaseSumNewRepository caseSumNewRepository;
    @Mock
    private LitigaDetailRepository litigaDetailRepository;
    @Mock
    private LitigaFeeRepository litigaFeeRepository;
    @Mock
    private LitigaEstimateRepository litigaEstimateRepository;
    @Mock
    private LitigaCourtRepository litigaCourtRepository;
    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;

    private ViewLitigationInfoTabService service;

    @BeforeEach
    void setUp() {
        service = new ViewLitigationInfoTabService(
                caseSumNewRepository,
                litigaDetailRepository,
                litigaFeeRepository,
                litigaEstimateRepository,
                litigaCourtRepository,
                jdbcTemplate);
    }

    @Test
    void detailThrowsWhenCaseIdMissing() {
        assertThatThrownBy(() -> service.detail(" "))
                .isInstanceOf(WcsException.class)
                .hasMessage("caseId 不能为空");
    }

    @Test
    void detailReturnsMainSectionsAndRows() {
        CaseSumNew caseSum = caseSum();
        LitigaDetail detail = litigaDetail();
        LitigaFee fee = new LitigaFee();
        fee.setFeeId("FEE-1");
        fee.setFeeType("F13");
        fee.setFeeAmount(new BigDecimal("1200.00"));
        fee.setFeeDate(Timestamp.valueOf(LocalDateTime.of(2026, 1, 5, 8, 0)));
        fee.setPaymentUser("李四");
        fee.setInvoiceReimbursementStatus("已报销");
        fee.setEnterUserId("USER1");
        fee.setEnterTime(Timestamp.valueOf(LocalDateTime.of(2026, 1, 5, 8, 30)));
        LitigaEstimate estimate = new LitigaEstimate();
        estimate.setEstimateId("EST-1");
        estimate.setOrgName("评估机构");
        estimate.setAgencyProperty("A1");
        estimate.setOrgAddress("上海");
        estimate.setLinkman("王五");
        estimate.setPhone("12345");
        estimate.setEstimateTime(Timestamp.valueOf(LocalDateTime.of(2026, 1, 6, 9, 0)));
        estimate.setEstimateAmount(new BigDecimal("5000"));
        estimate.setEnterUserId("USER2");
        estimate.setEnterTime(Timestamp.valueOf(LocalDateTime.of(2026, 1, 6, 10, 0)));
        LitigaCourt court = new LitigaCourt();
        court.setCourtId("COURT-1");
        court.setCourtName("浦东法院");
        court.setCourtType("C3");
        court.setJustice("法官甲");
        court.setPhone("6789");
        court.setCourtAddress("浦东新区");
        court.setCity("上海");
        court.setDistrict("浦东");
        court.setEnterUserId("USER3");
        court.setEnterTime(Timestamp.valueOf(LocalDateTime.of(2026, 1, 7, 11, 0)));

        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(caseSum));
        when(litigaDetailRepository.findById("CASE-1")).thenReturn(Optional.of(detail));
        when(litigaFeeRepository.findByCaseSumNewOrderByEnterTimeAscFeeIdAsc("CASE-1")).thenReturn(List.of(fee));
        when(litigaEstimateRepository.findByCaseSumNewOrderByEnterTimeAscEstimateIdAsc("CASE-1")).thenReturn(List.of(estimate));
        when(litigaCourtRepository.findByCaseSumNewOrderByEnterTimeAscCourtIdAsc("CASE-1")).thenReturn(List.of(court));
        when(jdbcTemplate.queryForList(anyString(), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.of("CUSTOMERNAME", "张三", "CUSTOMERIDNO", "ID-1")))
                .thenReturn(List.of(Map.of("BPNAME", "共同借款人", "BPID", "CO-1")))
                .thenReturn(List.of(Map.of("BPNAME", "担保人", "BPID", "GU-1")))
                .thenReturn(List.of(Map.of("AGENTSTARTDATE", Timestamp.valueOf(LocalDateTime.of(2026, 1, 2, 8, 0))))
                )
                .thenReturn(List.of(Map.of("PROPERTYTYPEDESCRIPTION", "商品房")))
                .thenReturn(List.of(Map.of("REGIONNAME", "浦东")));

        ViewLitigationInfoTabDto dto = service.detail("CASE-1");

        assertThat(dto.basicInfo().customerName()).isEqualTo("张三");
        assertThat(dto.basicInfo().lawStep()).isEqualTo("等候开庭");
        assertThat(dto.basicInfo().hasContractOrig()).isEqualTo("是");
        assertThat(dto.claimInfo().advocateResult()).isEqualTo("主张成立");
        assertThat(dto.firstTrialInfo().appointArbitration()).isEqualTo("是");
        assertThat(dto.propertyPreservationInfo().propertyProtectType()).isEqualTo("诉前保全");
        assertThat(dto.fees()).hasSize(1);
        assertThat(dto.fees().get(0).feeType()).isEqualTo("仲裁费");
        assertThat(dto.estimates().get(0).agencyProperty()).isEqualTo("一拍机构");
        assertThat(dto.courts().get(0).courtType()).isEqualTo("一审法院");
    }

    @Test
    void detailReturnsBaseInfoWhenLitigationDetailMissing() {
        CaseSumNew caseSum = caseSum();
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(caseSum));
        when(litigaDetailRepository.findById("CASE-1")).thenReturn(Optional.empty());
        when(litigaFeeRepository.findByCaseSumNewOrderByEnterTimeAscFeeIdAsc("CASE-1")).thenReturn(List.of());
        when(litigaEstimateRepository.findByCaseSumNewOrderByEnterTimeAscEstimateIdAsc("CASE-1")).thenReturn(List.of());
        when(litigaCourtRepository.findByCaseSumNewOrderByEnterTimeAscCourtIdAsc("CASE-1")).thenReturn(List.of());
        when(jdbcTemplate.queryForList(anyString(), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.of("CUSTOMERNAME", "张三", "CUSTOMERIDNO", "ID-1")))
                .thenReturn(List.of())
                .thenReturn(List.of())
                .thenReturn(List.of())
                .thenReturn(List.of())
                .thenReturn(List.of());

        ViewLitigationInfoTabDto dto = service.detail("CASE-1");

        assertThat(dto.basicInfo().customerName()).isEqualTo("张三");
        assertThat(dto.basicInfo().lawsuitSn()).isNull();
        assertThat(dto.claimInfo().advocateResult()).isNull();
        assertThat(dto.fees()).isEmpty();
        assertThat(dto.estimates()).isEmpty();
        assertThat(dto.courts()).isEmpty();
    }

    private CaseSumNew caseSum() {
        CaseSumNew caseSum = new CaseSumNew();
        caseSum.setCaseId("CASE-1");
        caseSum.setContractNo("CN-1");
        caseSum.setContractId(1001L);
        caseSum.setBusinessPartnerId(2002L);
        caseSum.setStateNme("上海");
        caseSum.setRegionCde("310115");
        caseSum.setVehicleRegNbr("沪A12345");
        return caseSum;
    }

    private LitigaDetail litigaDetail() {
        LitigaDetail detail = new LitigaDetail();
        detail.setCaseId("CASE-1");
        detail.setLawsuitSn("LS-1");
        detail.setLawStep("S2");
        detail.setOutsourcingEvent("OE1");
        detail.setHasContractOrig("Y");
        detail.setHasContractCopy("N");
        detail.setHasTransferVoucher("Y");
        detail.setHasVehicleCertOrig("N");
        detail.setHasVehicleCertCopy("Y");
        detail.setAdvocateResult("主张成立");
        detail.setAdvocateTime(Timestamp.valueOf(LocalDateTime.of(2026, 1, 1, 8, 0)));
        detail.setAdvocateResultTime(Timestamp.valueOf(LocalDateTime.of(2026, 1, 2, 8, 0)));
        detail.setCollDocTime(Timestamp.valueOf(LocalDateTime.of(2026, 1, 3, 8, 0)));
        detail.setFee2MyAccountTime(Timestamp.valueOf(LocalDateTime.of(2026, 1, 4, 8, 0)));
        detail.setFee2SystemTime(Timestamp.valueOf(LocalDateTime.of(2026, 1, 5, 8, 0)));
        detail.setAppointArbitration("Y");
        detail.setCaseNbrFst("NO-1");
        detail.setDocs2CourtTime(Timestamp.valueOf(LocalDateTime.of(2026, 1, 6, 8, 0)));
        detail.setArbitrationMoney("10000");
        detail.setArbitrationPrincipal(new BigDecimal("8000"));
        detail.setArbitrationInterest(new BigDecimal("1000"));
        detail.setArbitrationPenalty(new BigDecimal("500"));
        detail.setArbitrationFee(new BigDecimal("300"));
        detail.setCaseDataTime(Timestamp.valueOf(LocalDateTime.of(2026, 1, 7, 8, 0)));
        detail.setCaseAcceptedTime(Timestamp.valueOf(LocalDateTime.of(2026, 1, 8, 8, 0)));
        detail.setPropertyProtectType("1");
        return detail;
    }
}
