package com.worldline.wcs.web.tabpage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.caseflag.CaseFlag;
import com.worldline.wcs.base.jpa.caseflag.CaseFlagRepository;
import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.systementity.clientgroupcode.ClientGroupCode;
import com.worldline.wcs.base.jpa.systementity.clientgroupcode.ClientGroupCodeRepository;
import com.worldline.wcs.base.jpa.systementity.fraudflag.FraudFlag;
import com.worldline.wcs.base.jpa.systementity.fraudflag.FraudFlagRepository;
import com.worldline.wcs.base.jpa.writeoff.Writeoffs;
import com.worldline.wcs.base.jpa.writeoff.WriteoffsRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.tabpage.caseflag.CaseFlagTabDto;
import com.worldline.wcs.web.tabpage.caseflag.CaseFlagTabService;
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
class CaseFlagTabServiceTest {

    @Mock
    private CaseFlagRepository caseFlagRepository;
    @Mock
    private CaseSumNewRepository caseSumNewRepository;
    @Mock
    private ClientGroupCodeRepository clientGroupCodeRepository;
    @Mock
    private FraudFlagRepository fraudFlagRepository;
    @Mock
    private WriteoffsRepository writeoffsRepository;
    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;

    private CaseFlagTabService service;

    @BeforeEach
    void setUp() {
        service = new CaseFlagTabService(
                caseFlagRepository,
                caseSumNewRepository,
                clientGroupCodeRepository,
                fraudFlagRepository,
                writeoffsRepository,
                jdbcTemplate);
    }

    @Test
    void detailThrowsWhenCaseDoesNotExist() {
        when(caseSumNewRepository.findById("CASE-404")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.detail("CASE-404", null, null, null))
                .isInstanceOf(WcsException.class)
                .hasMessage("案件不存在");
    }

    @Test
    void detailMapsLegacyFlagsAndFraudNamesInOrder() {
        CaseSumNew caseSum = new CaseSumNew();
        caseSum.setCaseId("CASE-1");
        caseSum.setFraudCode("F02,F01");
        caseSum.setClientGroupCode("CG1");
        caseSum.setCollectionPauseFlag("Y");
        caseSum.setSignJurisdictionFlag("N");
        caseSum.setManualRiskFlag("Y");
        caseSum.setLostContactFlag("N");
        caseSum.setOdLBFlag("W");
        caseSum.setMortageFlag("Y");
        when(caseSumNewRepository.findById("CASE-1")).thenReturn(Optional.of(caseSum));

        CaseFlag caseFlag = new CaseFlag();
        caseFlag.setCaseId("CASE-1");
        caseFlag.setHomeAddr1Flag("HA1");
        caseFlag.setHomeAddr2Flag("HA2");
        caseFlag.setHomeAddr3Flag("HA3");
        caseFlag.setWorkAddr1Flag("WA1");
        caseFlag.setWorkAddr2Flag("WA2");
        caseFlag.setWorkAddr3Flag("WA3");
        caseFlag.setFieldFlag("FF1");
        caseFlag.setStrawBuyer("SB1");
        caseFlag.setVehicleFlag("VF1");
        caseFlag.setGpsFlag("Y");
        when(caseFlagRepository.findFirstByCaseId("CASE-1")).thenReturn(Optional.of(caseFlag));

        ClientGroupCode clientGroup = new ClientGroupCode();
        clientGroup.setClientGroupId("CG1");
        clientGroup.setClientGroupName("VIP Group");
        when(clientGroupCodeRepository.findById("CG1")).thenReturn(Optional.of(clientGroup));

        FraudFlag fraud1 = new FraudFlag();
        fraud1.setFraudId("F01");
        fraud1.setFraudName("Fraud One");
        FraudFlag fraud2 = new FraudFlag();
        fraud2.setFraudId("F02");
        fraud2.setFraudName("Fraud Two");
        when(fraudFlagRepository.findByFraudIdIn(List.of("F02", "F01"))).thenReturn(List.of(fraud1, fraud2));

        Writeoffs writeoffs = new Writeoffs();
        writeoffs.setCaseId("CASE-1");
        writeoffs.setWriteOffFlag("Y");
        writeoffs.setNcaWriteoffFlag("Y");
        when(writeoffsRepository.findFirstByCaseIdAndWriteOffFlag("CASE-1", "Y")).thenReturn(Optional.of(writeoffs));

        when(jdbcTemplate.queryForList(anyString(), any(MapSqlParameterSource.class))).thenReturn(List.of(
                Map.of("FLAG_ID", "HA1", "FLAG_DESC", "Home A"),
                Map.of("FLAG_ID", "HA2", "FLAG_DESC", "Home B"),
                Map.of("FLAG_ID", "HA3", "FLAG_DESC", "Home C"),
                Map.of("FLAG_ID", "WA1", "FLAG_DESC", "Work A"),
                Map.of("FLAG_ID", "WA2", "FLAG_DESC", "Work B"),
                Map.of("FLAG_ID", "WA3", "FLAG_DESC", "Work C"),
                Map.of("FLAG_ID", "FF1", "FLAG_DESC", "Field Visit"),
                Map.of("FLAG_ID", "SB1", "FLAG_DESC", "Straw Buyer"),
                Map.of("FLAG_ID", "VF1", "FLAG_DESC", "Vehicle Flag")));

        CaseFlagTabDto dto = service.detail("CASE-1", "TASK-1", "CAT-1", "POS-1");

        assertThat(dto.homeAddress().borrower()).isEqualTo("Home A");
        assertThat(dto.homeAddress().coborrower()).isEqualTo("Home B");
        assertThat(dto.homeAddress().guarantor()).isEqualTo("Home C");
        assertThat(dto.unitAddress().borrower()).isEqualTo("Work A");
        assertThat(dto.fieldFlag()).isEqualTo("Field Visit");
        assertThat(dto.strawBuyer()).isEqualTo("Straw Buyer");
        assertThat(dto.vehicleFlag()).isEqualTo("Vehicle Flag");
        assertThat(dto.gpsFlag()).isEqualTo("Y");
        assertThat(dto.fraudCode()).isEqualTo("Fraud Two;Fraud One");
        assertThat(dto.clientGroupCode()).isEqualTo("VIP Group");
        assertThat(dto.ncaWriteoffFlag()).isEqualTo("Y");
        assertThat(dto.litigaFlag()).isEqualTo("W");
        assertThat(dto.mortageFlag()).isEqualTo("Y");
    }

    @Test
    void detailHandlesCaseFlagWithNullFields() {
        CaseSumNew caseSum = new CaseSumNew();
        caseSum.setCaseId("CASE-3");
        when(caseSumNewRepository.findById("CASE-3")).thenReturn(Optional.of(caseSum));

        CaseFlag caseFlag = new CaseFlag();
        caseFlag.setCaseId("CASE-3");
        when(caseFlagRepository.findFirstByCaseId("CASE-3")).thenReturn(Optional.of(caseFlag));
        when(writeoffsRepository.findFirstByCaseIdAndWriteOffFlag("CASE-3", "Y")).thenReturn(Optional.empty());

        CaseFlagTabDto dto = service.detail("CASE-3", null, null, null);

        assertThat(dto.homeAddress().borrower()).isNull();
        assertThat(dto.unitAddress().borrower()).isNull();
        assertThat(dto.fieldFlag()).isNull();
        assertThat(dto.strawBuyer()).isNull();
        assertThat(dto.vehicleFlag()).isNull();
    }

    @Test
    void detailReturnsEmptyDisplayValuesWhenCaseFlagDoesNotExist() {
        CaseSumNew caseSum = new CaseSumNew();
        caseSum.setCaseId("CASE-2");
        caseSum.setMortageFlag("N");
        when(caseSumNewRepository.findById("CASE-2")).thenReturn(Optional.of(caseSum));
        when(caseFlagRepository.findFirstByCaseId("CASE-2")).thenReturn(Optional.empty());
        when(writeoffsRepository.findFirstByCaseIdAndWriteOffFlag("CASE-2", "Y")).thenReturn(Optional.empty());

        CaseFlagTabDto dto = service.detail("CASE-2", null, null, null);

        assertThat(dto.homeAddress().borrower()).isNull();
        assertThat(dto.unitAddress().borrower()).isNull();
        assertThat(dto.fraudCode()).isNull();
        assertThat(dto.clientGroupCode()).isNull();
        assertThat(dto.ncaWriteoffFlag()).isNull();
        assertThat(dto.mortageFlag()).isEqualTo("N");
    }
}
