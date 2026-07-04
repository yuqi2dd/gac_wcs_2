package com.worldline.wcs.web.tabpage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.litiga.LitigaFee;
import com.worldline.wcs.base.jpa.litiga.LitigaFeeRepository;
import com.worldline.wcs.base.jpa.repayentrywriteoff.RepayEntryDetail;
import com.worldline.wcs.base.jpa.repayentrywriteoff.RepayEntryDetailRepository;
import com.worldline.wcs.base.jpa.repayentrywriteoff.RepayEntryWriteOff;
import com.worldline.wcs.base.jpa.repayentrywriteoff.RepayEntryWriteOffRepository;
import com.worldline.wcs.base.jpa.writeoff.Interest;
import com.worldline.wcs.base.jpa.writeoff.InterestRepository;
import com.worldline.wcs.base.jpa.writeoff.Writeoffs;
import com.worldline.wcs.base.jpa.writeoff.WriteoffsHis;
import com.worldline.wcs.base.jpa.writeoff.WriteoffsHisRepository;
import com.worldline.wcs.base.jpa.writeoff.WriteoffsRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.tabpage.writeoffrepayment.WriteoffRepaymentTabDto;
import com.worldline.wcs.web.tabpage.writeoffrepayment.WriteoffRepaymentTabService;
import java.math.BigDecimal;
import java.util.Date;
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
class WriteoffRepaymentTabServiceTest {

    @Mock
    private WriteoffsRepository writeoffsRepository;
    @Mock
    private RepayEntryWriteOffRepository repayEntryWriteOffRepository;
    @Mock
    private RepayEntryDetailRepository repayEntryDetailRepository;
    @Mock
    private WriteoffsHisRepository writeoffsHisRepository;
    @Mock
    private InterestRepository interestRepository;
    @Mock
    private LitigaFeeRepository litigaFeeRepository;
    @Mock
    private NamedParameterJdbcTemplate jdbcTemplate;

    private WriteoffRepaymentTabService service;

    @BeforeEach
    void setUp() {
        service = new WriteoffRepaymentTabService(
                writeoffsRepository,
                repayEntryWriteOffRepository,
                repayEntryDetailRepository,
                writeoffsHisRepository,
                interestRepository,
                litigaFeeRepository,
                jdbcTemplate);
    }

    @Test
    void detailThrowsWhenCaseIdIsBlank() {
        assertThatThrownBy(() -> service.detail(" "))
                .isInstanceOf(WcsException.class)
                .hasMessage("caseId 不能为空");
    }

    @Test
    void detailReturnsEmptySectionsWhenWriteoffDoesNotExist() {
        Interest interest = new Interest();
        interest.setCaseId("CASE-EMPTY");
        interest.setPackagePrincipal(100d);
        interest.setWcsDate(new Date(1704067200000L));

        when(writeoffsRepository.findFirstByCaseIdOrderByApprovedDateDesc("CASE-EMPTY")).thenReturn(Optional.empty());
        when(repayEntryWriteOffRepository.findByCaseIdOrderByEntryTimeDesc("CASE-EMPTY")).thenReturn(List.of());
        when(interestRepository.findByCaseIdOrderByWcsDateDesc("CASE-EMPTY")).thenReturn(List.of(interest));
        when(litigaFeeRepository.findByCaseIdOrderByEnterTimeAscFeeIdAsc("CASE-EMPTY")).thenReturn(List.of());

        WriteoffRepaymentTabDto dto = service.detail("CASE-EMPTY");

        assertThat(dto.basicInfo().contractNo()).isNull();
        assertThat(dto.basicInfo().litigationFee()).isEqualTo("0.00");
        assertThat(dto.repaymentRecords()).isEmpty();
        assertThat(dto.repaymentTotals().totalRepaymentAmt()).isEqualTo("0.00");
        assertThat(dto.interestHistory()).hasSize(1);
    }

    @Test
    void detailAggregatesLegacyWriteoffRepaymentView() {
        Writeoffs writeoffs = new Writeoffs();
        writeoffs.setCaseId("CASE-1");
        writeoffs.setContractId(88L);
        writeoffs.setContractno("CN-001");
        writeoffs.setApplyPricipal(1000d);
        writeoffs.setApplyInterest(200d);
        writeoffs.setApplyCharge(30d);
        writeoffs.setApplyPenalty(20d);
        writeoffs.setPackagePrincipal(500d);
        writeoffs.setPackageInterest(150d);
        writeoffs.setPackageCharge(40d);
        writeoffs.setWcsInterest(60d);
        writeoffs.setWcsCharge(15d);
        writeoffs.setCmsPackagePrincipal(520d);
        writeoffs.setCmsPackageInterest(170d);
        writeoffs.setCmsPackageCharge(35d);
        writeoffs.setCmswriteoffdate(new Date(1711929600000L));
        writeoffs.setApplyDate(new Date(1712016000000L));
        writeoffs.setApprovedDate(new Date(1712102400000L));
        writeoffs.setNcaWriteoffFlag("N");
        writeoffs.setStatus("3");
        writeoffs.setRemark("wcs memo");
        writeoffs.setCmsremark("cms memo");
        writeoffs.setParkingFee(88d);
        writeoffs.setLimitInterest(1200d);
        when(writeoffsRepository.findFirstByCaseIdOrderByApprovedDateDesc("CASE-1")).thenReturn(Optional.of(writeoffs));

        RepayEntryWriteOff entry = new RepayEntryWriteOff();
        entry.setEntryId("ENTRY-1");
        entry.setCaseId("CASE-1");
        entry.setRepaymentAmt(250d);
        entry.setRepaymentPnme("Alice");
        entry.setEntryTime(new Date(1712188800000L));
        entry.setUserId("u01");
        entry.setEntryFlag("Y");
        when(repayEntryWriteOffRepository.findByCaseIdOrderByEntryTimeDesc("CASE-1")).thenReturn(List.of(entry));

        RepayEntryDetail principal = new RepayEntryDetail();
        principal.setEntryId("ENTRY-1");
        principal.setRepaymentType("1");
        principal.setRepaymentAmt(120d);
        RepayEntryDetail packageInterest = new RepayEntryDetail();
        packageInterest.setEntryId("ENTRY-1");
        packageInterest.setRepaymentType("2");
        packageInterest.setRepaymentAmt(80d);
        RepayEntryDetail wcsInterest = new RepayEntryDetail();
        wcsInterest.setEntryId("ENTRY-1");
        wcsInterest.setRepaymentType("3");
        wcsInterest.setRepaymentAmt(50d);
        when(repayEntryDetailRepository.findByEntryIdIn(List.of("ENTRY-1"))).thenReturn(List.of(principal, packageInterest, wcsInterest));

        WriteoffsHis writeoffsHis = new WriteoffsHis();
        writeoffsHis.setWaiveoffId("ENTRY-1");
        writeoffsHis.setStatus("Y");
        writeoffsHis.setGobackUser("checker");
        writeoffsHis.setGobackTime(new Date(1712275200000L));
        when(writeoffsHisRepository.findByWaiveoffIdIn(List.of("ENTRY-1"))).thenReturn(List.of(writeoffsHis));

        Interest interest = new Interest();
        interest.setCaseId("CASE-1");
        interest.setPackagePrincipal(500d);
        interest.setPackageInterest(150d);
        interest.setPackageCharge(40d);
        interest.setWcsInterest(60d);
        interest.setWcsDate(new Date(1712361600000L));
        when(interestRepository.findByCaseIdOrderByWcsDateDesc("CASE-1")).thenReturn(List.of(interest));

        LitigaFee fee1 = new LitigaFee();
        fee1.setCaseId("CASE-1");
        fee1.setFeeType("F1");
        fee1.setFeeAmount(new BigDecimal("12.34"));
        LitigaFee fee2 = new LitigaFee();
        fee2.setCaseId("CASE-1");
        fee2.setFeeType("X1");
        fee2.setFeeAmount(new BigDecimal("99.99"));
        LitigaFee fee3 = new LitigaFee();
        fee3.setCaseId("CASE-1");
        fee3.setFeeType("F10");
        fee3.setFeeAmount(new BigDecimal("7.66"));
        when(litigaFeeRepository.findByCaseIdOrderByEnterTimeAscFeeIdAsc("CASE-1")).thenReturn(List.of(fee1, fee2, fee3));

        when(jdbcTemplate.queryForList(anyString(), any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.of("INTEREST_RTE", new BigDecimal("0.225"))));

        WriteoffRepaymentTabDto dto = service.detail("CASE-1");

        assertThat(dto.basicInfo().contractNo()).isEqualTo("CN-001");
        assertThat(dto.basicInfo().totalWriteoffAmt()).isEqualTo("1250.00");
        assertThat(dto.basicInfo().currentSettlementAmt()).isEqualTo("710.00");
        assertThat(dto.basicInfo().interestRate()).isEqualTo("0.23");
        assertThat(dto.basicInfo().writeoffStatus()).contains("非诉讼类");
        assertThat(dto.basicInfo().litigationFee()).isEqualTo("20.00");
        assertThat(dto.basicInfo().maxAmount()).isEqualTo("1950.00");

        assertThat(dto.repaymentRecords()).hasSize(1);
        WriteoffRepaymentTabDto.RepaymentRecord record = dto.repaymentRecords().get(0);
        assertThat(record.repaymentAmt()).isEqualTo("250.00");
        assertThat(record.deductPackagePrincipal()).isEqualTo("120.00");
        assertThat(record.deductPackageInterest()).isEqualTo("80.00");
        assertThat(record.deductWcsInterest()).isEqualTo("50.00");
        assertThat(record.postedFlag()).isEqualTo("Has Entry");
        assertThat(record.highlighted()).isTrue();
        assertThat(record.gobackStatus()).isEqualTo("Y");

        assertThat(dto.repaymentTotals().totalRepaymentAmt()).isEqualTo("250.00");
        assertThat(dto.repaymentTotals().totalDeductPackagePrincipal()).isEqualTo("120.00");
        assertThat(dto.repaymentTotals().totalDeductPackageInterest()).isEqualTo("80.00");
        assertThat(dto.repaymentTotals().totalDeductWcsInterest()).isEqualTo("50.00");
        assertThat(dto.interestHistory()).hasSize(1);
    }

    @Test
    void detailHandlesNullWriteoffStatus() {
        Writeoffs writeoffs = new Writeoffs();
        writeoffs.setCaseId("CASE-NULL-STATUS");
        writeoffs.setContractId(99L);
        writeoffs.setContractno("CN-NULL");
        writeoffs.setApplyPricipal(100d);
        writeoffs.setApplyInterest(0d);
        writeoffs.setApplyCharge(0d);
        writeoffs.setApplyPenalty(0d);
        writeoffs.setPackagePrincipal(100d);
        writeoffs.setPackageInterest(0d);
        writeoffs.setWcsInterest(0d);
        writeoffs.setLimitInterest(100d);
        writeoffs.setStatus(null);

        when(writeoffsRepository.findFirstByCaseIdOrderByApprovedDateDesc("CASE-NULL-STATUS"))
                .thenReturn(Optional.of(writeoffs));
        when(repayEntryWriteOffRepository.findByCaseIdOrderByEntryTimeDesc("CASE-NULL-STATUS")).thenReturn(List.of());
        when(interestRepository.findByCaseIdOrderByWcsDateDesc("CASE-NULL-STATUS")).thenReturn(List.of());
        when(litigaFeeRepository.findByCaseIdOrderByEnterTimeAscFeeIdAsc("CASE-NULL-STATUS")).thenReturn(List.of());
        when(jdbcTemplate.queryForList(anyString(), any(MapSqlParameterSource.class))).thenReturn(List.of());

        WriteoffRepaymentTabDto dto = service.detail("CASE-NULL-STATUS");

        assertThat(dto.basicInfo().contractNo()).isEqualTo("CN-NULL");
        assertThat(dto.basicInfo().writeoffStatus()).isNull();
    }
}
