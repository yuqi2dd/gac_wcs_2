package com.worldline.wcs.web.casemanager.collectiontasks.tabs.viewlitigationinfo;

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
        String normalizedCaseId = requireText(caseId, "caseId 不能为空");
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
                blankToNull(caseSum.getContractNo()),
                lawsuit == null ? null : blankToNull(lawsuit.getLawsuitSn()),
                supplemental.customerIdNo(),
                supplemental.coborrowerName(),
                resolveLabel(LAW_STEP_LABELS, lawsuit == null ? null : lawsuit.getLawStep()),
                caseSum.getContractId() == null ? null : String.valueOf(caseSum.getContractId()),
                supplemental.coborrowerIdNo(),
                supplemental.guaranteeName(),
                supplemental.guaranteeIdNo(),
                blankToNull(caseSum.getStateNme()),
                supplemental.regionName(),
                blankToNull(caseSum.getVehicleRegNbr()),
                supplemental.agentStartDate(),
                resolveLabel(OUTSOURCING_EVENT_LABELS, lawsuit == null ? null : lawsuit.getOutsourcingEvent()),
                supplemental.propertyTypeDescription(),
                lawsuit == null ? null : blankToNull(lawsuit.getHasContractOrig()),
                lawsuit == null ? null : blankToNull(lawsuit.getHasContractCopy()),
                lawsuit == null ? null : blankToNull(lawsuit.getHasTransferVoucher()),
                lawsuit == null ? null : blankToNull(lawsuit.getHasVehicleCertOrig()),
                lawsuit == null ? null : blankToNull(lawsuit.getHasVehicleCertCopy()));
    }

    private ViewLitigationInfoTabDto.ClaimInfo buildClaimInfo(LitigaDetail lawsuit) {
        return new ViewLitigationInfoTabDto.ClaimInfo(
                stringValue(lawsuit == null ? null : lawsuit.getAdvocateTime()),
                stringValue(lawsuit == null ? null : lawsuit.getAdvocateResultTime()),
                stringValue(lawsuit == null ? null : lawsuit.getCollDocTime()),
                stringValue(lawsuit == null ? null : lawsuit.getFee2MyAccountTime()),
                stringValue(lawsuit == null ? null : lawsuit.getFee2SystemTime()),
                lawsuit == null ? null : blankToNull(lawsuit.getAdvocateResult()));
    }

    private ViewLitigationInfoTabDto.FirstTrialInfo buildFirstTrialInfo(LitigaDetail lawsuit) {
        return new ViewLitigationInfoTabDto.FirstTrialInfo(
                lawsuit == null ? null : blankToNull(lawsuit.getAppointArbitration()),
                lawsuit == null ? null : blankToNull(lawsuit.getCaseNbrFst()),
                stringValue(lawsuit == null ? null : lawsuit.getDocs2CourtTime()),
                lawsuit == null ? null : blankToNull(lawsuit.getArbitrationMoney()),
                stringValue(lawsuit == null ? null : lawsuit.getArbitrationPrincipal()),
                stringValue(lawsuit == null ? null : lawsuit.getArbitrationInterest()),
                stringValue(lawsuit == null ? null : lawsuit.getArbitrationPenalty()),
                stringValue(lawsuit == null ? null : lawsuit.getArbitrationFee()),
                stringValue(lawsuit == null ? null : lawsuit.getCaseDataTime()),
                stringValue(lawsuit == null ? null : lawsuit.getCaseAcceptedTime()),
                stringValue(lawsuit == null ? null : lawsuit.getCourtOpentimeFst()),
                lawsuit == null ? null : blankToNull(lawsuit.getCourtOpenAddressFst()),
                stringValue(lawsuit == null ? null : lawsuit.getCourtOpentimeFst2()),
                lawsuit == null ? null : blankToNull(lawsuit.getCourtOpenAddressFst2()),
                stringValue(lawsuit == null ? null : lawsuit.getJudgmentTime()),
                stringValue(lawsuit == null ? null : lawsuit.getAdjustTime()),
                stringValue(lawsuit == null ? null : lawsuit.getOtherArbitrationTime()),
                lawsuit == null ? null : blankToNull(lawsuit.getJudgmentResult()),
                lawsuit == null ? null : blankToNull(lawsuit.getAdjustResult()),
                lawsuit == null ? null : blankToNull(lawsuit.getOtherArbitrationResult()),
                stringValue(lawsuit == null ? null : lawsuit.getAdjustFinalPaymentTime()),
                stringValue(lawsuit == null ? null : lawsuit.getAdjustFirstPaymentTime()),
                stringValue(lawsuit == null ? null : lawsuit.getFileEffectTime()),
                stringValue(lawsuit == null ? null : lawsuit.getFileSignedTime()),
                lawsuit == null ? null : blankToNull(lawsuit.getArbitrationResultFst()));
    }

    private ViewLitigationInfoTabDto.SecondTrialInfo buildSecondTrialInfo(LitigaDetail lawsuit) {
        return new ViewLitigationInfoTabDto.SecondTrialInfo(
                lawsuit == null ? null : blankToNull(lawsuit.getCaseNbrSec()),
                lawsuit == null ? null : blankToNull(lawsuit.getAppellor()),
                stringValue(lawsuit == null ? null : lawsuit.getAppellatePetitionSubmitedTime()),
                stringValue(lawsuit == null ? null : lawsuit.getAppellatePetitionReceivedTime()),
                stringValue(lawsuit == null ? null : lawsuit.getCourtOpentimeSec()),
                lawsuit == null ? null : blankToNull(lawsuit.getCourtOpenAddressSec()),
                stringValue(lawsuit == null ? null : lawsuit.getCourtOpentimeSec2()),
                lawsuit == null ? null : blankToNull(lawsuit.getCourtOpenAddressSec2()),
                stringValue(lawsuit == null ? null : lawsuit.getFileEffectTimeSec()),
                stringValue(lawsuit == null ? null : lawsuit.getFileSignedTimeSec()),
                lawsuit == null ? null : blankToNull(lawsuit.getArbitrationResultSec()));
    }

    private ViewLitigationInfoTabDto.RetrialInfo buildRetrialInfo(LitigaDetail lawsuit) {
        return new ViewLitigationInfoTabDto.RetrialInfo(
                lawsuit == null ? null : blankToNull(lawsuit.getCaseNbrRetrial()),
                lawsuit == null ? null : blankToNull(lawsuit.getRetrialAppellor()),
                stringValue(lawsuit == null ? null : lawsuit.getRetrialAppellatePetitionSubmitedTime()),
                lawsuit == null ? null : blankToNull(lawsuit.getFeeReturnedAfterJudgment()),
                stringValue(lawsuit == null ? null : lawsuit.getFeeReturnedDoc2CourtTime()),
                stringValue(lawsuit == null ? null : lawsuit.getFee2AccountTime()),
                stringValue(lawsuit == null ? null : lawsuit.getCourtOpentimeRetrial()),
                lawsuit == null ? null : blankToNull(lawsuit.getCourtOpenAddressRetrial()),
                stringValue(lawsuit == null ? null : lawsuit.getCourtOpentimeRetrial2()),
                lawsuit == null ? null : blankToNull(lawsuit.getCourtOpenAddressRetrial2()),
                stringValue(lawsuit == null ? null : lawsuit.getFileEffectTimeRetrial()),
                stringValue(lawsuit == null ? null : lawsuit.getFileSignedTimeRetrial()),
                lawsuit == null ? null : blankToNull(lawsuit.getArbitrationResultRetrial()));
    }

    private ViewLitigationInfoTabDto.AwardInfo buildAwardInfo(LitigaDetail lawsuit) {
        return new ViewLitigationInfoTabDto.AwardInfo(
                stringValue(lawsuit == null ? null : lawsuit.getAbamMyNoteFee()),
                stringValue(lawsuit == null ? null : lawsuit.getAbamMyEvaluateFee()),
                stringValue(lawsuit == null ? null : lawsuit.getAbamMyJudgementFee()),
                stringValue(lawsuit == null ? null : lawsuit.getAbamMyAPF()),
                stringValue(lawsuit == null ? null : lawsuit.getAbamMyHoldFee()),
                stringValue(lawsuit == null ? null : lawsuit.getAbamMyOtherFee()),
                stringValue(lawsuit == null ? null : lawsuit.getAbamMyExecuteFee()),
                stringValue(lawsuit == null ? null : lawsuit.getAbamMyWinFee()));
    }

    private ViewLitigationInfoTabDto.PropertyPreservationInfo buildPropertyPreservationInfo(LitigaDetail lawsuit) {
        return new ViewLitigationInfoTabDto.PropertyPreservationInfo(
                stringValue(lawsuit == null ? null : lawsuit.getApplyPropertyProtectTime()),
                lawsuit == null ? null : blankToNull(lawsuit.getPropertyProtectType()),
                stringValue(lawsuit == null ? null : lawsuit.getTakePropertyProtectTime()),
                lawsuit == null ? null : blankToNull(lawsuit.getApplyPropertyProtectStatus()),
                lawsuit == null ? null : blankToNull(lawsuit.getPropertyProtectCarUnderControl()),
                stringValue(lawsuit == null ? null : lawsuit.getPropertyProtectStartTime()),
                stringValue(lawsuit == null ? null : lawsuit.getPropertyProtectEndTime()));
    }

    private ViewLitigationInfoTabDto.ExecutionInfo buildExecutionInfo(LitigaDetail lawsuit) {
        return new ViewLitigationInfoTabDto.ExecutionInfo(
                lawsuit == null ? null : blankToNull(lawsuit.getExecuteCaseNbr()),
                stringValue(lawsuit == null ? null : lawsuit.getExecuteMoney2AccountTime()),
                stringValue(lawsuit == null ? null : lawsuit.getExecuteArbitrationForceTime()),
                stringValue(lawsuit == null ? null : lawsuit.getExecuteJudgementTime()),
                stringValue(lawsuit == null ? null : lawsuit.getExecuteAdjustPaymentTime()),
                stringValue(lawsuit == null ? null : lawsuit.getExecutePayment2BorrowerAccountTime()),
                lawsuit == null ? null : blankToNull(lawsuit.getExecuteAdjustContent()),
                lawsuit == null ? null : blankToNull(lawsuit.getExecuteResult()));
    }

    private ViewLitigationInfoTabDto.PaymentInfo buildPaymentInfo(LitigaDetail lawsuit) {
        return new ViewLitigationInfoTabDto.PaymentInfo(
                stringValue(lawsuit == null ? null : lawsuit.getPaymentTime()),
                stringValue(lawsuit == null ? null : lawsuit.getPaymentAmount()),
                lawsuit == null ? null : stringValue(lawsuit.getPaymentReturnDays()));
    }

    private ViewLitigationInfoTabDto.OperatorInfo buildOperatorInfo(LitigaDetail lawsuit) {
        return new ViewLitigationInfoTabDto.OperatorInfo(
                lawsuit == null ? null : blankToNull(lawsuit.getOperatorLawyerName()),
                lawsuit == null ? null : blankToNull(lawsuit.getOperatorLawyerTel()),
                lawsuit == null ? null : blankToNull(lawsuit.getOperatorLawyerAssistantName()),
                lawsuit == null ? null : blankToNull(lawsuit.getOperatorLawyerAssistantTel()),
                lawsuit == null ? null : blankToNull(lawsuit.getOperatorSpecialistName()),
                lawsuit == null ? null : blankToNull(lawsuit.getOperatorSpecialistTel()),
                lawsuit == null ? null : blankToNull(lawsuit.getOperatorNote()));
    }

    private ViewLitigationInfoTabDto.FeeRow toFeeRow(LitigaFee fee) {
        return new ViewLitigationInfoTabDto.FeeRow(
                resolveLabel(FEE_TYPE_LABELS, fee.getFeeType()),
                stringValue(fee.getFeeAmount()),
                stringValue(fee.getFeeDate()),
                blankToNull(fee.getPaymentUser()),
                blankToNull(fee.getInvoiceReimbursementStatus()),
                blankToNull(fee.getEnterUserId()));
    }

    private ViewLitigationInfoTabDto.EstimateRow toEstimateRow(LitigaEstimate estimate) {
        return new ViewLitigationInfoTabDto.EstimateRow(
                blankToNull(estimate.getOrgName()),
                resolveLabel(AGENCY_PROPERTY_LABELS, estimate.getAgencyProperty()),
                blankToNull(estimate.getOrgAddress()),
                blankToNull(estimate.getLinkman()),
                blankToNull(estimate.getPhone()),
                stringValue(estimate.getEstimateTime()),
                stringValue(estimate.getEstimateAmount()),
                blankToNull(estimate.getEnterUserId()),
                stringValue(estimate.getEnterTime()));
    }

    private ViewLitigationInfoTabDto.CourtRow toCourtRow(LitigaCourt court) {
        return new ViewLitigationInfoTabDto.CourtRow(
                blankToNull(court.getCourtName()),
                resolveLabel(COURT_TYPE_LABELS, court.getCourtType()),
                blankToNull(court.getJustice()),
                blankToNull(court.getPhone()),
                blankToNull(court.getCourtAddress()),
                blankToNull(court.getCity()),
                blankToNull(court.getDistrict()),
                blankToNull(court.getEnterUserId()),
                stringValue(court.getEnterTime()));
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
            result.put(entry.getKey(), stringValue(entry.getValue()));
            result.put(entry.getKey().toLowerCase(Locale.ROOT), stringValue(entry.getValue()));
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
        String normalized = blankToNull(code);
        if (normalized == null) {
            return null;
        }
        return labels.getOrDefault(normalized, normalized);
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("VIEW_LITIGATION_INFO_BAD_REQUEST", message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String stringValue(Object value) {
        if (value == null) {
            return null;
        }
        return String.valueOf(value);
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
