package com.worldline.wcs.web.tabpage.viewlitigationinfo;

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
import com.worldline.wcs.base.util.WcsValidation;
import com.worldline.wcs.base.util.WcsStrings;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ViewLitigationInfoTabService {

    private static final Map<String, String> LAW_STEP_LABELS = Map.ofEntries(
            Map.entry("S1", "等候庭前调解"),
            Map.entry("S2", "等候开庭"),
            Map.entry("S3", "等候判决"),
            Map.entry("S4", "等候二次开庭"),
            Map.entry("S5", "等候二审判决"),
            Map.entry("S6", "等候判决生效"),
            Map.entry("S7", "准备申请执行"),
            Map.entry("S8", "申请执行"),
            Map.entry("S9", "等待提交材料"),
            Map.entry("S10", "执行中"),
            Map.entry("S11", "执行终止"),
            Map.entry("S12", "执行终结"),
            Map.entry("S13", "已裁决"));

    private static final Map<String, String> OUTSOURCING_EVENT_LABELS = Map.of(
            "OE1", "诉讼流程",
            "OE2", "诉讼流程及催收",
            "OE3", "其他");

    private static final Map<String, String> FEE_TYPE_LABELS = Map.ofEntries(
            Map.entry("F1", "一审预交诉讼费"),
            Map.entry("F2", "一审补缴诉讼费"),
            Map.entry("F3", "一审判决后需退诉讼费"),
            Map.entry("F4", "一审公告费"),
            Map.entry("F5", "一审律师费"),
            Map.entry("F6", "财产保全费"),
            Map.entry("F7", "保证金"),
            Map.entry("F8", "需退保全费"),
            Map.entry("F9", "财产保全律师费"),
            Map.entry("F10", "二审预交诉讼费"),
            Map.entry("F11", "二审判决后需退诉讼费"),
            Map.entry("F12", "二审律师费"),
            Map.entry("F13", "仲裁费"),
            Map.entry("F14", "邮寄费"),
            Map.entry("F15", "执行费"),
            Map.entry("F16", "二审公告费"));

    private static final Map<String, String> AGENCY_PROPERTY_LABELS = Map.of(
            "A1", "一拍机构",
            "A2", "二拍机构",
            "A3", "拍卖",
            "A4", "变卖");

    private static final Map<String, String> COURT_TYPE_LABELS = Map.ofEntries(
            Map.entry("C1", "债权确认法院"),
            Map.entry("C2", "仲裁委员会"),
            Map.entry("C3", "一审法院"),
            Map.entry("C4", "保全法院"),
            Map.entry("C5", "二审法院"),
            Map.entry("C6", "执行法院"),
            Map.entry("C7", "再审法院"),
            Map.entry("C8", "委托执行法院"));

    private final CaseSumNewRepository caseSumNewRepository;
    private final LitigaDetailRepository litigaDetailRepository;
    private final LitigaFeeRepository litigaFeeRepository;
    private final LitigaEstimateRepository litigaEstimateRepository;
    private final LitigaCourtRepository litigaCourtRepository;
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public ViewLitigationInfoTabService(
            CaseSumNewRepository caseSumNewRepository,
            LitigaDetailRepository litigaDetailRepository,
            LitigaFeeRepository litigaFeeRepository,
            LitigaEstimateRepository litigaEstimateRepository,
            LitigaCourtRepository litigaCourtRepository,
            NamedParameterJdbcTemplate jdbcTemplate) {
        this.caseSumNewRepository = caseSumNewRepository;
        this.litigaDetailRepository = litigaDetailRepository;
        this.litigaFeeRepository = litigaFeeRepository;
        this.litigaEstimateRepository = litigaEstimateRepository;
        this.litigaCourtRepository = litigaCourtRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public ViewLitigationInfoTabDto detail(String caseId) {
        String normalizedCaseId = WcsValidation.requireText(caseId, "VIEW_LITIGATION_INFO_BAD_REQUEST", "caseId 不能为空");
        CaseSumNew caseSum = caseSumNewRepository.findById(normalizedCaseId)
                .orElseThrow(() -> new WcsException("VIEW_LITIGATION_INFO_NOT_FOUND", "案件不存在"));
        LitigaDetail lawsuit = litigaDetailRepository.findById(normalizedCaseId).orElse(null);
        SupplementalInfo supplemental = loadSupplemental(caseSum);

        return new ViewLitigationInfoTabDto(
                buildBasicInfo(caseSum, lawsuit, supplemental),
                buildClaimInfo(lawsuit),
                buildFirstTrialInfo(lawsuit),
                buildSecondTrialInfo(lawsuit),
                buildRetrialInfo(lawsuit),
                buildAwardInfo(lawsuit),
                buildPropertyPreservationInfo(lawsuit),
                buildExecutionInfo(lawsuit),
                buildPaymentInfo(lawsuit),
                buildOperatorInfo(lawsuit),
                litigaFeeRepository.findByCaseIdOrderByEnterTimeAscFeeIdAsc(normalizedCaseId).stream()
                        .map(this::toFeeRow)
                        .toList(),
                litigaEstimateRepository.findByCaseIdOrderByEnterTimeAscEstimateIdAsc(normalizedCaseId).stream()
                        .map(this::toEstimateRow)
                        .toList(),
                litigaCourtRepository.findByCaseIdOrderByEnterTimeAscCourtIdAsc(normalizedCaseId).stream()
                        .map(this::toCourtRow)
                        .toList());
    }

    private ViewLitigationInfoTabDto.BasicInfo buildBasicInfo(CaseSumNew caseSum, LitigaDetail lawsuit, SupplementalInfo supplemental) {
        return new ViewLitigationInfoTabDto.BasicInfo(
                supplemental.customerName(),
                WcsStrings.blankToNull(caseSum.getContractNo()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getLawsuitSn()),
                supplemental.customerIdNo(),
                supplemental.coborrowerName(),
                resolveLabel(LAW_STEP_LABELS, lawsuit == null ? null : lawsuit.getLawStep()),
                caseSum.getContractId() == null ? null : String.valueOf(caseSum.getContractId()),
                supplemental.coborrowerIdNo(),
                supplemental.guaranteeName(),
                supplemental.guaranteeIdNo(),
                WcsStrings.blankToNull(caseSum.getStateNme()),
                supplemental.regionName(),
                WcsStrings.blankToNull(caseSum.getVehicleRegNbr()),
                supplemental.agentStartDate(),
                resolveLabel(OUTSOURCING_EVENT_LABELS, lawsuit == null ? null : lawsuit.getOutsourcingEvent()),
                supplemental.propertyTypeDescription(),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getHasContractOrig()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getHasContractCopy()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getHasTransferVoucher()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getHasVehicleCertOrig()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getHasVehicleCertCopy()));
    }

    private ViewLitigationInfoTabDto.ClaimInfo buildClaimInfo(LitigaDetail lawsuit) {
        return new ViewLitigationInfoTabDto.ClaimInfo(
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getAdvocateTime()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getAdvocateResultTime()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getCollDocTime()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getFee2MyAccountTime()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getFee2SystemTime()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getAdvocateResult()));
    }

    private ViewLitigationInfoTabDto.FirstTrialInfo buildFirstTrialInfo(LitigaDetail lawsuit) {
        return new ViewLitigationInfoTabDto.FirstTrialInfo(
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getAppointArbitration()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getCaseNbrFst()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getDocs2CourtTime()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getArbitrationMoney()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getArbitrationPrincipal()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getArbitrationInterest()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getArbitrationPenalty()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getArbitrationFee()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getCaseDataTime()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getCaseAcceptedTime()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getCourtOpentimeFst()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getCourtOpenAddressFst()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getCourtOpentimeFst2()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getCourtOpenAddressFst2()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getJudgmentTime()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getAdjustTime()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getOtherArbitrationTime()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getJudgmentResult()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getAdjustResult()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getOtherArbitrationResult()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getAdjustFinalPaymentTime()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getAdjustFirstPaymentTime()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getFileEffectTime()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getFileSignedTime()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getArbitrationResultFst()));
    }

    private ViewLitigationInfoTabDto.SecondTrialInfo buildSecondTrialInfo(LitigaDetail lawsuit) {
        return new ViewLitigationInfoTabDto.SecondTrialInfo(
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getCaseNbrSec()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getAppellor()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getAppellatePetitionSubmitedTime()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getAppellatePetitionReceivedTime()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getCourtOpentimeSec()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getCourtOpenAddressSec()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getCourtOpentimeSec2()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getCourtOpenAddressSec2()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getFileEffectTimeSec()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getFileSignedTimeSec()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getArbitrationResultSec()));
    }

    private ViewLitigationInfoTabDto.RetrialInfo buildRetrialInfo(LitigaDetail lawsuit) {
        return new ViewLitigationInfoTabDto.RetrialInfo(
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getCaseNbrRetrial()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getRetrialAppellor()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getRetrialAppellatePetitionSubmitedTime()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getFeeReturnedAfterJudgment()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getFeeReturnedDoc2CourtTime()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getFee2AccountTime()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getCourtOpentimeRetrial()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getCourtOpenAddressRetrial()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getCourtOpentimeRetrial2()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getCourtOpenAddressRetrial2()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getFileEffectTimeRetrial()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getFileSignedTimeRetrial()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getArbitrationResultRetrial()));
    }

    private ViewLitigationInfoTabDto.AwardInfo buildAwardInfo(LitigaDetail lawsuit) {
        return new ViewLitigationInfoTabDto.AwardInfo(
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getAbamMyNoteFee()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getAbamMyEvaluateFee()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getAbamMyJudgementFee()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getAbamMyAPF()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getAbamMyHoldFee()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getAbamMyOtherFee()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getAbamMyExecuteFee()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getAbamMyWinFee()));
    }

    private ViewLitigationInfoTabDto.PropertyPreservationInfo buildPropertyPreservationInfo(LitigaDetail lawsuit) {
        return new ViewLitigationInfoTabDto.PropertyPreservationInfo(
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getApplyPropertyProtectTime()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getPropertyProtectType()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getTakePropertyProtectTime()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getApplyPropertyProtectStatus()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getPropertyProtectCarUnderControl()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getPropertyProtectStartTime()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getPropertyProtectEndTime()));
    }

    private ViewLitigationInfoTabDto.ExecutionInfo buildExecutionInfo(LitigaDetail lawsuit) {
        return new ViewLitigationInfoTabDto.ExecutionInfo(
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getExecuteCaseNbr()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getExecuteMoney2AccountTime()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getExecuteArbitrationForceTime()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getExecuteJudgementTime()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getExecuteAdjustPaymentTime()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getExecutePayment2BorrowerAccountTime()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getExecuteAdjustContent()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getExecuteResult()));
    }

    private ViewLitigationInfoTabDto.PaymentInfo buildPaymentInfo(LitigaDetail lawsuit) {
        return new ViewLitigationInfoTabDto.PaymentInfo(
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getPaymentTime()),
                WcsStrings.asString(lawsuit == null ? null : lawsuit.getPaymentAmount()),
                lawsuit == null ? null : WcsStrings.asString(lawsuit.getPaymentReturnDays()));
    }

    private ViewLitigationInfoTabDto.OperatorInfo buildOperatorInfo(LitigaDetail lawsuit) {
        return new ViewLitigationInfoTabDto.OperatorInfo(
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getOperatorLawyerName()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getOperatorLawyerTel()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getOperatorLawyerAssistantName()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getOperatorLawyerAssistantTel()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getOperatorSpecialistName()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getOperatorSpecialistTel()),
                lawsuit == null ? null : WcsStrings.blankToNull(lawsuit.getOperatorNote()));
    }

    private ViewLitigationInfoTabDto.FeeRow toFeeRow(LitigaFee fee) {
        return new ViewLitigationInfoTabDto.FeeRow(
                resolveLabel(FEE_TYPE_LABELS, fee.getFeeType()),
                WcsStrings.asString(fee.getFeeAmount()),
                WcsStrings.asString(fee.getFeeDate()),
                WcsStrings.blankToNull(fee.getPaymentUser()),
                WcsStrings.blankToNull(fee.getInvoiceReimbursementStatus()),
                WcsStrings.blankToNull(fee.getEnterUserId()));
    }

    private ViewLitigationInfoTabDto.EstimateRow toEstimateRow(LitigaEstimate estimate) {
        return new ViewLitigationInfoTabDto.EstimateRow(
                WcsStrings.blankToNull(estimate.getOrgName()),
                resolveLabel(AGENCY_PROPERTY_LABELS, estimate.getAgencyProperty()),
                WcsStrings.blankToNull(estimate.getOrgAddress()),
                WcsStrings.blankToNull(estimate.getLinkman()),
                WcsStrings.blankToNull(estimate.getPhone()),
                WcsStrings.asString(estimate.getEstimateTime()),
                WcsStrings.asString(estimate.getEstimateAmount()),
                WcsStrings.blankToNull(estimate.getEnterUserId()),
                WcsStrings.asString(estimate.getEnterTime()));
    }

    private ViewLitigationInfoTabDto.CourtRow toCourtRow(LitigaCourt court) {
        return new ViewLitigationInfoTabDto.CourtRow(
                WcsStrings.blankToNull(court.getCourtName()),
                resolveLabel(COURT_TYPE_LABELS, court.getCourtType()),
                WcsStrings.blankToNull(court.getJustice()),
                WcsStrings.blankToNull(court.getPhone()),
                WcsStrings.blankToNull(court.getCourtAddress()),
                WcsStrings.blankToNull(court.getCity()),
                WcsStrings.blankToNull(court.getDistrict()),
                WcsStrings.blankToNull(court.getEnterUserId()),
                WcsStrings.asString(court.getEnterTime()));
    }

    private SupplementalInfo loadSupplemental(CaseSumNew caseSum) {
        Map<String, String> customer = querySingle("""
                select bp.business_partner_nme as customerName,
                       bp.business_partner_nbr as customerIdNo
                  from bp_main bp
                 where bp.business_partner_id = :businessPartnerId
                """, new MapSqlParameterSource().addValue("businessPartnerId", caseSum.getBusinessPartnerId()));
        Map<String, String> coborrower = querySingle("""
                select bp.business_partner_nme as bpname,
                       bp.business_partner_nbr as bpid
                  from bp_main bp
                  join bp_role br on bp.business_partner_id = br.business_partner_id
                  join contract_bp cb on bp.business_partner_id = cb.business_partner_id
                  join bp_individual bi on bp.business_partner_id = bi.business_partner_id
                 where cb.contract_id = :contractId
                   and br.role_cde = :roleCode
                """, new MapSqlParameterSource()
                .addValue("contractId", caseSum.getContractId())
                .addValue("roleCode", "00004"));
        Map<String, String> guarantor = querySingle("""
                select bp.business_partner_nme as bpname,
                       bp.business_partner_nbr as bpid
                  from bp_main bp
                  join bp_role br on bp.business_partner_id = br.business_partner_id
                  join contract_bp cb on bp.business_partner_id = cb.business_partner_id
                  join bp_individual bi on bp.business_partner_id = bi.business_partner_id
                 where cb.contract_id = :contractId
                   and br.role_cde = :roleCode
                """, new MapSqlParameterSource()
                .addValue("contractId", caseSum.getContractId())
                .addValue("roleCode", "00005"));
        Map<String, String> agent = querySingle("""
                select poc.plac_date as agentStartDate
                  from pm_outsource_case poc
                 where poc.case_id = :caseId
                   and poc.status = 'A'
                """, new MapSqlParameterSource().addValue("caseId", caseSum.getCaseId()));
        Map<String, String> property = querySingle("""
                select ptc.property_type_dsc as propertyTypeDescription
                  from address_property ap
                  join property_type_code ptc on ap.property_type_cde = ptc.property_type_cde
                 where ap.business_partner_id = :businessPartnerId
                """, new MapSqlParameterSource().addValue("businessPartnerId", caseSum.getBusinessPartnerId()));
        Map<String, String> region = querySingle("""
                select cr.region_name as regionName
                  from ct_region cr
                 where cr.region_code = :regionCode
                   and rownum = 1
                """, new MapSqlParameterSource().addValue("regionCode", caseSum.getRegionCde()));
        return new SupplementalInfo(
                lookup(customer, "customerName"),
                lookup(customer, "customerIdNo"),
                lookup(coborrower, "bpname"),
                lookup(coborrower, "bpid"),
                lookup(guarantor, "bpname"),
                lookup(guarantor, "bpid"),
                lookup(agent, "agentStartDate"),
                lookup(property, "propertyTypeDescription"),
                lookup(region, "regionName"));
    }

    private Map<String, String> querySingle(String sql, MapSqlParameterSource params) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, params);
        if (rows.isEmpty()) {
            return Map.of();
        }
        Map<String, Object> row = rows.get(0);
        Map<String, String> result = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : row.entrySet()) {
            result.put(entry.getKey(), WcsStrings.asString(entry.getValue()));
            result.put(entry.getKey().toLowerCase(Locale.ROOT), WcsStrings.asString(entry.getValue()));
        }
        return result;
    }

    private String lookup(Map<String, String> values, String key) {
        if (values == null || key == null) {
            return null;
        }
        String value = values.get(key);
        if (value == null) {
            value = values.get(key.toUpperCase(Locale.ROOT));
        }
        if (value == null) {
            value = values.get(key.toLowerCase(Locale.ROOT));
        }
        return value;
    }

    private String resolveLabel(Map<String, String> labels, String code) {
        String normalized = WcsStrings.blankToNull(code);
        if (normalized == null) {
            return null;
        }
        return labels.getOrDefault(normalized, normalized);
    }




    private record SupplementalInfo(
            String customerName,
            String customerIdNo,
            String coborrowerName,
            String coborrowerIdNo,
            String guaranteeName,
            String guaranteeIdNo,
            String agentStartDate,
            String propertyTypeDescription,
            String regionName) {
    }
}
