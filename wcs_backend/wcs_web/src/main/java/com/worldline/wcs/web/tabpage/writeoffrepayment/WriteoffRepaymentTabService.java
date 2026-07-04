package com.worldline.wcs.web.tabpage.writeoffrepayment;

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
import com.worldline.wcs.base.util.WcsStrings;
import com.worldline.wcs.base.util.WcsValidation;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class WriteoffRepaymentTabService {

    private static final Set<String> LITIGATION_FEE_TYPES = Set.of("F1", "F2", "F10", "F13");
    private static final String DATE_FORMAT = "yyyy-MM-dd";
    private static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    private static final String DATE_MINUTE_FORMAT = "yyyy-MM-dd HH:mm";

    private final WriteoffsRepository writeoffsRepository;
    private final RepayEntryWriteOffRepository repayEntryWriteOffRepository;
    private final RepayEntryDetailRepository repayEntryDetailRepository;
    private final WriteoffsHisRepository writeoffsHisRepository;
    private final InterestRepository interestRepository;
    private final LitigaFeeRepository litigaFeeRepository;
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public WriteoffRepaymentTabService(
            WriteoffsRepository writeoffsRepository,
            RepayEntryWriteOffRepository repayEntryWriteOffRepository,
            RepayEntryDetailRepository repayEntryDetailRepository,
            WriteoffsHisRepository writeoffsHisRepository,
            InterestRepository interestRepository,
            LitigaFeeRepository litigaFeeRepository,
            NamedParameterJdbcTemplate jdbcTemplate) {
        this.writeoffsRepository = writeoffsRepository;
        this.repayEntryWriteOffRepository = repayEntryWriteOffRepository;
        this.repayEntryDetailRepository = repayEntryDetailRepository;
        this.writeoffsHisRepository = writeoffsHisRepository;
        this.interestRepository = interestRepository;
        this.litigaFeeRepository = litigaFeeRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public WriteoffRepaymentTabDto detail(String caseId) {
        String normalizedCaseId = WcsValidation.requireText(caseId, "WRITEOFF_REPAYMENT_BAD_REQUEST", "caseId 不能为空");
        Writeoffs writeoffs = writeoffsRepository.findFirstByCaseIdOrderByApprovedDateDesc(normalizedCaseId).orElse(null);
        List<RepayEntryWriteOff> entries = repayEntryWriteOffRepository.findByCaseIdOrderByEntryTimeDesc(normalizedCaseId);
        Map<String, List<RepayEntryDetail>> detailsByEntryId = loadRepayDetails(entries);
        Map<String, WriteoffsHis> writeoffsHisByEntryId = loadWriteoffsHis(entries);
        WriteoffRepaymentTabDto.RepaymentTotals totals = buildTotals(entries, detailsByEntryId);
        List<WriteoffRepaymentTabDto.RepaymentRecord> records = entries.stream()
                .map(entry -> toRepaymentRecord(entry, detailsByEntryId.get(entry.getEntryId()), writeoffsHisByEntryId.get(entry.getEntryId())))
                .toList();
        List<WriteoffRepaymentTabDto.InterestHistoryRow> interestHistory = interestRepository
                .findByCaseIdOrderByWcsDateDesc(normalizedCaseId)
                .stream()
                .map(this::toInterestHistoryRow)
                .toList();
        BigDecimal litigationFee = loadLitigationFee(normalizedCaseId);
        return new WriteoffRepaymentTabDto(
                buildBasicInfo(writeoffs, totals, litigationFee),
                records,
                totals,
                interestHistory);
    }

    private WriteoffRepaymentTabDto.BasicInfo buildBasicInfo(
            Writeoffs writeoffs,
            WriteoffRepaymentTabDto.RepaymentTotals totals,
            BigDecimal litigationFee) {
        if (writeoffs == null) {
            return new WriteoffRepaymentTabDto.BasicInfo(
                    null, null, null, null, null, null, null, null, null, null, null,
                    null, null, null, null, null, null, null, null, null, null, null,
                    null, formatAmount(litigationFee), null, null);
        }
        BigDecimal currentSettlementAmt = amount(writeoffs.getPackagePrincipal())
                .add(amount(writeoffs.getPackageInterest()))
                .add(amount(writeoffs.getWcsInterest()));
        BigDecimal totalWriteoffAmt = amount(writeoffs.getApplyPricipal())
                .add(amount(writeoffs.getApplyInterest()))
                .add(amount(writeoffs.getApplyCharge()))
                .add(amount(writeoffs.getApplyPenalty()));
        BigDecimal maxAmount = amount(writeoffs.getApplyPricipal())
                .add(amount(writeoffs.getLimitInterest()))
                .subtract(parseAmount(totals.totalRepaymentAmt()));
        if (maxAmount.signum() < 0) {
            maxAmount = BigDecimal.ZERO;
        }
        return new WriteoffRepaymentTabDto.BasicInfo(
                WcsStrings.blankToNull(writeoffs.getContractno()),
                formatAmount(writeoffs.getApplyPricipal()),
                formatAmount(writeoffs.getApplyInterest()),
                formatAmount(writeoffs.getApplyCharge()),
                formatAmount(writeoffs.getApplyPenalty()),
                formatAmount(totalWriteoffAmt),
                formatAmount(currentSettlementAmt),
                formatDate(writeoffs.getCmswriteoffdate(), DATE_FORMAT),
                formatAmount(writeoffs.getCmsPackagePrincipal()),
                formatAmount(writeoffs.getCmsPackageInterest()),
                formatAmount(writeoffs.getCmsPackageCharge()),
                formatAmount(writeoffs.getPackagePrincipal()),
                formatAmount(writeoffs.getPackageInterest()),
                formatAmount(writeoffs.getPackageCharge()),
                formatAmount(writeoffs.getWcsInterest()),
                formatAmount(writeoffs.getWcsCharge()),
                WcsStrings.blankToNull(writeoffs.getNcaWriteoffFlag()),
                formatDate(writeoffs.getApplyDate(), DATE_FORMAT),
                formatDate(writeoffs.getApprovedDate(), DATE_FORMAT),
                loadInterestRate(writeoffs.getContractId()),
                resolveWriteoffStatus(writeoffs.getStatus()),
                WcsStrings.blankToNull(writeoffs.getRemark()),
                WcsStrings.blankToNull(writeoffs.getCmsremark()),
                formatAmount(litigationFee),
                formatAmount(writeoffs.getParkingFee()),
                formatAmount(maxAmount));
    }

    private Map<String, List<RepayEntryDetail>> loadRepayDetails(List<RepayEntryWriteOff> entries) {
        List<String> entryIds = entries.stream()
                .map(RepayEntryWriteOff::getEntryId)
                .filter(StringUtils::hasText)
                .toList();
        if (entryIds.isEmpty()) {
            return Map.of();
        }
        return repayEntryDetailRepository.findByEntryIdIn(entryIds).stream()
                .collect(Collectors.groupingBy(
                        RepayEntryDetail::getEntryId,
                        LinkedHashMap::new,
                        Collectors.toList()));
    }

    private Map<String, WriteoffsHis> loadWriteoffsHis(List<RepayEntryWriteOff> entries) {
        List<String> entryIds = entries.stream()
                .map(RepayEntryWriteOff::getEntryId)
                .filter(StringUtils::hasText)
                .toList();
        if (entryIds.isEmpty()) {
            return Map.of();
        }
        Map<String, WriteoffsHis> result = new LinkedHashMap<>();
        for (WriteoffsHis item : writeoffsHisRepository.findByWaiveoffIdIn(entryIds)) {
            String waiveoffId = WcsStrings.blankToNull(item.getWaiveoffId());
            if (waiveoffId == null || result.containsKey(waiveoffId)) {
                continue;
            }
            result.put(waiveoffId, item);
        }
        return result;
    }

    private WriteoffRepaymentTabDto.RepaymentTotals buildTotals(
            List<RepayEntryWriteOff> entries,
            Map<String, List<RepayEntryDetail>> detailsByEntryId) {
        BigDecimal totalRepayment = BigDecimal.ZERO;
        BigDecimal totalPrincipal = BigDecimal.ZERO;
        BigDecimal totalPackageInterest = BigDecimal.ZERO;
        BigDecimal totalWcsInterest = BigDecimal.ZERO;
        for (RepayEntryWriteOff entry : entries) {
            totalRepayment = totalRepayment.add(amount(entry.getRepaymentAmt()));
            for (RepayEntryDetail detail : detailsByEntryId.getOrDefault(entry.getEntryId(), List.of())) {
                String type = WcsStrings.blankToNull(detail.getRepaymentType());
                BigDecimal repayAmount = amount(detail.getRepaymentAmt());
                if (Objects.equals(type, "1")) {
                    totalPrincipal = totalPrincipal.add(repayAmount);
                } else if (Objects.equals(type, "2")) {
                    totalPackageInterest = totalPackageInterest.add(repayAmount);
                } else if (Objects.equals(type, "3")) {
                    totalWcsInterest = totalWcsInterest.add(repayAmount);
                }
            }
        }
        return new WriteoffRepaymentTabDto.RepaymentTotals(
                formatAmount(totalRepayment),
                formatAmount(totalPrincipal),
                formatAmount(totalPackageInterest),
                formatAmount(totalWcsInterest));
    }

    private WriteoffRepaymentTabDto.RepaymentRecord toRepaymentRecord(
            RepayEntryWriteOff entry,
            List<RepayEntryDetail> details,
            WriteoffsHis writeoffsHis) {
        Map<String, BigDecimal> detailAmounts = new LinkedHashMap<>();
        for (RepayEntryDetail detail : details == null ? List.<RepayEntryDetail>of() : details) {
            String type = WcsStrings.blankToNull(detail.getRepaymentType());
            if (type != null && !detailAmounts.containsKey(type)) {
                detailAmounts.put(type, amount(detail.getRepaymentAmt()));
            }
        }
        boolean highlighted = writeoffsHis != null && Objects.equals(WcsStrings.blankToNull(writeoffsHis.getStatus()), "Y");
        return new WriteoffRepaymentTabDto.RepaymentRecord(
                entry.getEntryId(),
                formatAmount(entry.getRepaymentAmt()),
                formatAmount(detailAmounts.get("1")),
                formatAmount(detailAmounts.get("2")),
                formatAmount(detailAmounts.get("3")),
                WcsStrings.blankToNull(entry.getRepaymentPnme()),
                formatDate(entry.getEntryTime(), DATE_TIME_FORMAT),
                WcsStrings.blankToNull(entry.getUserId()),
                resolvePostedFlag(entry.getEntryFlag()),
                highlighted ? WcsStrings.blankToNull(writeoffsHis.getGobackUser()) : null,
                highlighted ? formatDate(writeoffsHis.getGobackTime(), DATE_TIME_FORMAT) : null,
                highlighted ? WcsStrings.blankToNull(writeoffsHis.getStatus()) : "N",
                highlighted);
    }

    private WriteoffRepaymentTabDto.InterestHistoryRow toInterestHistoryRow(Interest interest) {
        return new WriteoffRepaymentTabDto.InterestHistoryRow(
                formatAmount(interest.getPackagePrincipal()),
                formatAmount(interest.getPackageInterest()),
                formatAmount(interest.getPackageCharge()),
                formatAmount(interest.getWcsInterest()),
                formatDate(interest.getWcsDate(), DATE_MINUTE_FORMAT));
    }

    private BigDecimal loadLitigationFee(String caseId) {
        return litigaFeeRepository.findByCaseIdOrderByEnterTimeAscFeeIdAsc(caseId).stream()
                .filter(item -> LITIGATION_FEE_TYPES.contains(WcsStrings.blankToNull(item.getFeeType())))
                .map(LitigaFee::getFeeAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String loadInterestRate(Long contractId) {
        if (contractId == null) {
            return null;
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                select f.ACTUAL_RTE * 1.5 as INTEREST_RTE
                  from FINANCIAL_AGREEMENT f
                 where f.CONTRACT_ID = :contractId
                """, new MapSqlParameterSource("contractId", contractId));
        if (rows.isEmpty()) {
            return null;
        }
        return formatAmount(rawDecimal(rows.get(0), "INTEREST_RTE"));
    }

    private BigDecimal rawDecimal(Map<String, Object> row, String key) {
        Object value = row.get(key);
        if (value == null) {
            value = row.get(key.toLowerCase(Locale.ROOT));
        }
        return value instanceof BigDecimal decimal ? decimal : parseAmount(value == null ? null : String.valueOf(value));
    }

    private String resolveWriteoffStatus(String status) {
        String normalized = WcsStrings.blankToNull(status);
        if (normalized == null) {
            return null;
        }
        return switch (normalized) {
            case "1" -> "诉讼类-诉讼已终结执行。无论逾期时间长短";
            case "2" -> "诉讼类-诉讼未终结执行。逾期未满3年";
            case "3" -> "非诉讼类-逾期满3年，无论车辆是否处置完毕";
            case "4" -> "非诉讼类-逾期未满3年，且车辆处置完毕";
            default -> null;
        };
    }

    private String resolvePostedFlag(String entryFlag) {
        String normalized = WcsStrings.blankToNull(entryFlag);
        if (normalized == null) {
            return null;
        }
        return switch (normalized) {
            case "N" -> "No Check";
            case "P" -> "Has Check";
            case "Y" -> "Has Entry";
            default -> null;
        };
    }

    private BigDecimal amount(Double value) {
        return value == null ? BigDecimal.ZERO : BigDecimal.valueOf(value);
    }

    private BigDecimal amount(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private BigDecimal parseAmount(String value) {
        if (!StringUtils.hasText(value)) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException ex) {
            return BigDecimal.ZERO;
        }
    }

    private String formatAmount(Double value) {
        return formatAmount(amount(value));
    }

    private String formatAmount(BigDecimal value) {
        if (value == null) {
            return null;
        }
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private String formatDate(Date value, String pattern) {
        return value == null ? null : new SimpleDateFormat(pattern).format(value);
    }
}
