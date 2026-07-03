package com.worldline.wcs.web.tabpage.caseflag;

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
import com.worldline.wcs.base.util.WcsValidation;
import com.worldline.wcs.base.util.WcsStrings;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CaseFlagTabService {

    private final CaseFlagRepository caseFlagRepository;
    private final CaseSumNewRepository caseSumNewRepository;
    private final ClientGroupCodeRepository clientGroupCodeRepository;
    private final FraudFlagRepository fraudFlagRepository;
    private final WriteoffsRepository writeoffsRepository;
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public CaseFlagTabService(
            CaseFlagRepository caseFlagRepository,
            CaseSumNewRepository caseSumNewRepository,
            ClientGroupCodeRepository clientGroupCodeRepository,
            FraudFlagRepository fraudFlagRepository,
            WriteoffsRepository writeoffsRepository,
            NamedParameterJdbcTemplate jdbcTemplate) {
        this.caseFlagRepository = caseFlagRepository;
        this.caseSumNewRepository = caseSumNewRepository;
        this.clientGroupCodeRepository = clientGroupCodeRepository;
        this.fraudFlagRepository = fraudFlagRepository;
        this.writeoffsRepository = writeoffsRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public CaseFlagTabDto detail(String caseId, String taskId, String taskCategoryId, String positionId) {
        String normalizedCaseId = WcsValidation.requireText(caseId, "CASE_FLAG_BAD_REQUEST", "caseId 不能为空");
        CaseSumNew caseSum = caseSumNewRepository.findById(normalizedCaseId)
                .orElseThrow(() -> new WcsException("CASE_FLAG_NOT_FOUND", "案件不存在"));
        CaseFlag caseFlag = caseFlagRepository.findFirstByCaseId(normalizedCaseId).orElse(null);

        List<String> collectionFlagIds = collectCollectionFlagIds(caseFlag);
        Map<String, String> flagDescById = loadCollectionFlagDescriptions(collectionFlagIds);
        Map<String, String> fraudNameById = loadFraudNames(caseSum.getFraudCode());
        String fraudCode = joinFraudNames(caseSum.getFraudCode(), fraudNameById);
        String clientGroupCode = resolveClientGroupName(caseSum.getClientGroupCode());
        Writeoffs writeoffs = writeoffsRepository.findFirstByCaseIdAndWriteOffFlag(normalizedCaseId, "Y").orElse(null);

        return new CaseFlagTabDto(
                new CaseFlagTabDto.CaseFlagAddressSection(
                        resolveFlagDesc(caseFlag == null ? null : caseFlag.getHomeAddr1Flag(), flagDescById),
                        resolveFlagDesc(caseFlag == null ? null : caseFlag.getHomeAddr2Flag(), flagDescById),
                        resolveFlagDesc(caseFlag == null ? null : caseFlag.getHomeAddr3Flag(), flagDescById)),
                new CaseFlagTabDto.CaseFlagAddressSection(
                        resolveFlagDesc(caseFlag == null ? null : caseFlag.getWorkAddr1Flag(), flagDescById),
                        resolveFlagDesc(caseFlag == null ? null : caseFlag.getWorkAddr2Flag(), flagDescById),
                        resolveFlagDesc(caseFlag == null ? null : caseFlag.getWorkAddr3Flag(), flagDescById)),
                fraudCode,
                clientGroupCode,
                resolveFlagDesc(caseFlag == null ? null : caseFlag.getStrawBuyer(), flagDescById),
                resolveFlagDesc(caseFlag == null ? null : caseFlag.getFieldFlag(), flagDescById),
                resolveFlagDesc(caseFlag == null ? null : caseFlag.getVehicleFlag(), flagDescById),
                WcsStrings.blankToNull(caseFlag == null ? null : caseFlag.getGpsFlag()),
                WcsStrings.blankToNull(caseSum.getCollectionPauseFlag()),
                WcsStrings.blankToNull(caseSum.getSignJurisdictionFlag()),
                WcsStrings.blankToNull(writeoffs == null ? null : writeoffs.getNcaWriteoffFlag()),
                WcsStrings.blankToNull(caseSum.getManualRiskFlag()),
                WcsStrings.blankToNull(caseSum.getLostContactFlag()),
                WcsStrings.blankToNull(caseSum.getOdLBFlag()),
                WcsStrings.blankToNull(caseSum.getMortageFlag()));
    }

    private List<String> collectCollectionFlagIds(CaseFlag caseFlag) {
        if (caseFlag == null) {
            return List.of();
        }
        return Stream.of(
                        caseFlag.getHomeAddr1Flag(),
                        caseFlag.getHomeAddr2Flag(),
                        caseFlag.getHomeAddr3Flag(),
                        caseFlag.getWorkAddr1Flag(),
                        caseFlag.getWorkAddr2Flag(),
                        caseFlag.getWorkAddr3Flag(),
                        caseFlag.getFieldFlag(),
                        caseFlag.getStrawBuyer(),
                        caseFlag.getVehicleFlag())
                .map(WcsStrings::blankToNull)
                .filter(StringUtils::hasText)
                .distinct()
                .toList();
    }

    private Map<String, String> loadCollectionFlagDescriptions(List<String> flagIds) {
        if (flagIds.isEmpty()) {
            return Map.of();
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                select FLAG_ID, FLAG_DESC
                  from CT_COLLECTION_FLAG
                 where FLAG_ID in (:flagIds)
                """, new MapSqlParameterSource().addValue("flagIds", flagIds));
        Map<String, String> result = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            String flagId = WcsStrings.asString(rawValue(row, "FLAG_ID"));
            if (flagId == null) {
                continue;
            }
            result.put(flagId, WcsStrings.asString(rawValue(row, "FLAG_DESC")));
        }
        return result;
    }

    private Map<String, String> loadFraudNames(String fraudCode) {
        List<String> fraudIds = splitCodes(fraudCode);
        if (fraudIds.isEmpty()) {
            return Map.of();
        }
        return fraudFlagRepository.findByFraudIdIn(fraudIds).stream()
                .collect(Collectors.toMap(
                        item -> WcsStrings.blankToNull(item.getFraudId()),
                        FraudFlag::getFraudName,
                        (left, right) -> left,
                        LinkedHashMap::new));
    }

    private String joinFraudNames(String fraudCode, Map<String, String> fraudNameById) {
        List<String> names = new ArrayList<>();
        for (String fraudId : splitCodes(fraudCode)) {
            String name = WcsStrings.blankToNull(fraudNameById.get(fraudId));
            if (name != null) {
                names.add(name);
            }
        }
        return names.isEmpty() ? null : String.join(";", names);
    }

    private String resolveClientGroupName(String clientGroupCode) {
        String normalizedCode = WcsStrings.blankToNull(clientGroupCode);
        if (normalizedCode == null) {
            return null;
        }
        Optional<ClientGroupCode> clientGroup = clientGroupCodeRepository.findById(normalizedCode);
        return clientGroup.map(ClientGroupCode::getClientGroupName).map(WcsStrings::blankToNull).orElse(null);
    }

    private String resolveFlagDesc(String flagId, Map<String, String> flagDescById) {
        String normalizedFlagId = WcsStrings.blankToNull(flagId);
        if (normalizedFlagId == null) {
            return null;
        }
        return WcsStrings.blankToNull(flagDescById.get(normalizedFlagId));
    }

    private List<String> splitCodes(String codes) {
        String normalized = WcsStrings.blankToNull(codes);
        if (normalized == null) {
            return List.of();
        }
        List<String> result = new ArrayList<>();
        for (String part : normalized.split(",")) {
            String code = WcsStrings.blankToNull(part);
            if (code != null) {
                result.add(code);
            }
        }
        return result;
    }



    private Object rawValue(Map<String, Object> row, String key) {
        if (row == null || key == null) {
            return null;
        }
        Object value = row.get(key);
        if (value == null) {
            value = row.get(key.toUpperCase(Locale.ROOT));
        }
        if (value == null) {
            value = row.get(key.toLowerCase(Locale.ROOT));
        }
        return value;
    }

}
