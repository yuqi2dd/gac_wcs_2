package com.worldline.wcs.web.casemanager.collectiontasks.tabs.approveprogress;

import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.proc.NodeDef;
import com.worldline.wcs.base.jpa.proc.NodeDefRepository;
import com.worldline.wcs.base.jpa.proc.WfProcInst;
import com.worldline.wcs.base.jpa.proc.WfProcInstRepository;
import com.worldline.wcs.base.model.WcsException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ApproveProgressTabService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_SIZE = 7;
    private static final int MAX_SIZE = 100;
    private static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    private final CaseSumNewRepository caseSumNewRepository;
    private final WfProcInstRepository wfProcInstRepository;
    private final NodeDefRepository nodeDefRepository;

    public ApproveProgressTabService(
            CaseSumNewRepository caseSumNewRepository,
            WfProcInstRepository wfProcInstRepository,
            NodeDefRepository nodeDefRepository) {
        this.caseSumNewRepository = caseSumNewRepository;
        this.wfProcInstRepository = wfProcInstRepository;
        this.nodeDefRepository = nodeDefRepository;
    }

    @Transactional(readOnly = true)
    public ApproveProgressTabDto detail(String caseId, Integer page, Integer size) {
        String normalizedCaseId = requireText(caseId, "caseId 不能为空");
        int normalizedPage = page == null || page < 1 ? DEFAULT_PAGE : page;
        int normalizedSize = size == null || size < 1 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        CaseSumNew caseSum = loadCaseSum(normalizedCaseId);
        long total = queryTotal(normalizedCaseId);
        List<ApproveProgressRowDto> rows = queryRows(
                normalizedCaseId,
                blankToNull(caseSum.getBusinessPartnerName()),
                blankToNull(caseSum.getContractNo()),
                normalizedPage,
                normalizedSize);
        return new ApproveProgressTabDto(
                blankToNull(caseSum.getBusinessPartnerName()),
                normalizedPage,
                normalizedSize,
                total,
                rows);
    }

    private long queryTotal(String caseId) {
        return wfProcInstRepository.countByCaseId(caseId);
    }

    private List<ApproveProgressRowDto> queryRows(
            String caseId,
            String borrowerName,
            String fallbackContractNo,
            int page,
            int size) {
        List<WfProcInst> instances = wfProcInstRepository.findByCaseId(
                        caseId,
                        PageRequest.of(
                                page - 1,
                                size,
                                Sort.by(
                                        Sort.Order.desc("createDate"),
                                        Sort.Order.desc("lastApproveDate"),
                                        Sort.Order.desc("procInstId"))))
                .getContent();
        Map<String, NodeDef> nodeDefsByKey = loadNodeDefs(instances);
        return instances.stream()
                .map(instance -> toRow(
                        instance,
                        nodeDefsByKey.get(instance.getCurrNodeDefKey()),
                        borrowerName,
                        fallbackContractNo))
                .toList();
    }

    private Map<String, NodeDef> loadNodeDefs(List<WfProcInst> instances) {
        List<String> nodeDefKeys = instances.stream()
                .map(WfProcInst::getCurrNodeDefKey)
                .filter(StringUtils::hasText)
                .distinct()
                .toList();
        if (nodeDefKeys.isEmpty()) {
            return Map.of();
        }
        return nodeDefRepository.findAllById(nodeDefKeys).stream()
                .collect(Collectors.toMap(
                        NodeDef::getNodeDefKey,
                        Function.identity(),
                        (left, right) -> left,
                        LinkedHashMap::new));
    }

    private ApproveProgressRowDto toRow(
            WfProcInst instance,
            NodeDef nodeDef,
            String borrowerName,
            String fallbackContractNo) {
        return new ApproveProgressRowDto(
                borrowerName,
                firstNonBlank(blankToNull(instance.getContractNo()), fallbackContractNo),
                nodeDef == null ? null : blankToNull(nodeDef.getNodeDefNameCn()),
                blankToNull(instance.getApplyMan()),
                formatDateTime(instance.getCreateDate()),
                blankToNull(instance.getTitle()),
                mapStatus(blankToNull(instance.getStatus())),
                blankToNull(instance.getCurrentUser()),
                formatDateTime(instance.getLastApproveDate()),
                mapInstResult(blankToNull(instance.getInstResult())));
    }

    private CaseSumNew loadCaseSum(String caseId) {
        return caseSumNewRepository.findById(caseId)
                .orElseThrow(() -> new WcsException(
                        "APPROVE_PROGRESS_CASE_NOT_FOUND",
                        "案件不存在"));
    }

    private String mapStatus(String value) {
        if ("1".equals(value)) {
            return "已审批";
        }
        if ("0".equals(value)) {
            return "审核中";
        }
        if ("2".equals(value)) {
            return "自动取消";
        }
        return value;
    }

    private String mapInstResult(String value) {
        if ("1".equals(value)) {
            return "拒绝";
        }
        if ("0".equals(value)) {
            return "通过";
        }
        return value;
    }

    private String formatDateTime(Object value) {
        if (value instanceof Date date) {
            return new SimpleDateFormat(DATE_TIME_PATTERN).format(date);
        }
        return value == null ? null : String.valueOf(value);
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("APPROVE_PROGRESS_BAD_REQUEST", message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }
}
