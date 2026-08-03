package com.worldline.wcs.web.outsource.agentcommissioninfo;

import com.worldline.wcs.base.jpa.agentcommission.PmAgentCommission;
import com.worldline.wcs.base.jpa.agentcommission.PmAgentCommissionRepository;
import com.worldline.wcs.base.jpa.agentrate.AgentInfo;
import com.worldline.wcs.base.jpa.agentrate.AgentInfoRepository;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Subquery;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 外包佣金查询服务。
 * <p>
 * 负责分页读取 {@code PM_AGENT_COMMISSION}，并按外包公司名称、结算月份组装查询条件。
 * 本菜单为只读查询，不提供新增、修改、删除。
 */
@Service
public class AgentCommissionInfoService {

    private static final int DEFAULT_PAGE_SIZE = 10;

    private final PmAgentCommissionRepository pmAgentCommissionRepository;
    private final AgentInfoRepository agentInfoRepository;

    public AgentCommissionInfoService(
            PmAgentCommissionRepository pmAgentCommissionRepository,
            AgentInfoRepository agentInfoRepository) {
        this.pmAgentCommissionRepository = pmAgentCommissionRepository;
        this.agentInfoRepository = agentInfoRepository;
    }

    /**
     * 分页查询外包佣金。
     *
     * @param request 页码、页大小及可选过滤条件；为空时按默认分页返回全部
     * @return 含外包公司名称的分页结果
     */
    @Transactional(readOnly = true)
    public AgentCommissionInfoQueryResponse query(AgentCommissionInfoQueryRequest request) {
        int pageNo = request == null || request.page() == null || request.page() < 1 ? 1 : request.page();
        int pageSize = request == null || request.size() == null || request.size() < 1
                ? DEFAULT_PAGE_SIZE
                : request.size();
        String agentId = request == null ? null : request.agentId();
        String agentName = request == null ? null : request.agentName();
        String commissionMonth = request == null ? null : request.commissionMonth();

        // 按结算月份、主键倒序，保证同月数据展示顺序稳定
        Page<PmAgentCommission> result = pmAgentCommissionRepository.findAll(
                buildSpec(agentId, agentName, commissionMonth),
                PageRequest.of(
                        pageNo - 1,
                        pageSize,
                        Sort.by(Sort.Order.desc("commissionMonth"), Sort.Order.desc("seq"))));

        List<PmAgentCommission> content = result.getContent();
        Map<String, AgentInfo> infoMap = loadAgentInfos(
                content.stream().map(PmAgentCommission::getAgentId).collect(Collectors.toSet()));
        List<AgentCommissionInfoDto> items = content.stream()
                .map(item -> toDto(item, infoMap.get(normalizeKey(item.getAgentId()))))
                .toList();

        int totalPages = result.getTotalPages();
        return new AgentCommissionInfoQueryResponse(
                items,
                result.getTotalElements(),
                pageNo,
                pageSize,
                totalPages,
                pageNo <= 1,
                totalPages == 0 || pageNo >= totalPages);
    }

    /**
     * 查询页外包公司下拉（可搜索）。
     */
    @Transactional(readOnly = true)
    public AgentCommissionInfoOptionsResponse options() {
        List<AgentCommissionInfoOption> agents = agentInfoRepository
                .findAll(Sort.by(Sort.Order.asc("agentName")))
                .stream()
                .map(entity -> new AgentCommissionInfoOption(
                        entity.getAgentId(),
                        StringUtils.hasText(entity.getAgentName())
                                ? entity.getAgentName()
                                : entity.getAgentId()))
                .toList();
        return new AgentCommissionInfoOptionsResponse(agents);
    }

    /**
     * 组装动态查询条件。
     * <p>
     * agentId 精确优先；否则外包公司名称通过子查询反查 AGENT_ID。
     */
    private Specification<PmAgentCommission> buildSpec(
            String agentId, String agentName, String commissionMonth) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(agentId)) {
                predicates.add(cb.equal(root.get("agentId"), agentId.trim()));
            } else if (StringUtils.hasText(agentName)) {
                // 名称模糊匹配后取 AGENT_ID 集合，与旧 search express 语义一致
                Subquery<String> subquery = query.subquery(String.class);
                var agentRoot = subquery.from(AgentInfo.class);
                subquery.select(agentRoot.get("agentId"))
                        .where(cb.like(agentRoot.get("agentName"), wrapLike(agentName)));
                predicates.add(root.get("agentId").in(subquery));
            }

            if (StringUtils.hasText(commissionMonth)) {
                predicates.add(cb.equal(root.get("commissionMonth"), commissionMonth.trim()));
            }

            if (predicates.isEmpty()) {
                return cb.conjunction();
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private AgentCommissionInfoDto toDto(PmAgentCommission entity, AgentInfo info) {
        String agentName = info == null ? null : blankToNull(info.getAgentName());
        return new AgentCommissionInfoDto(
                entity.getSeq(),
                entity.getAgentId(),
                // 名称缺失时回退显示 ID，避免列表空白
                defaultText(agentName, entity.getAgentId()),
                entity.getCommission(),
                entity.getCommissionMonth(),
                entity.getCollectionAmt());
    }

    private Map<String, AgentInfo> loadAgentInfos(Set<String> agentIds) {
        if (agentIds == null || agentIds.isEmpty()) {
            return Map.of();
        }
        Set<String> normalizedIds = agentIds.stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .collect(Collectors.toSet());
        if (normalizedIds.isEmpty()) {
            return Map.of();
        }
        return agentInfoRepository.findAllById(normalizedIds).stream()
                .filter(item -> StringUtils.hasText(item.getAgentId()))
                .collect(Collectors.toMap(
                        item -> item.getAgentId().trim(),
                        item -> item,
                        (left, right) -> left,
                        LinkedHashMap::new));
    }

    private String wrapLike(String value) {
        return "%" + value.trim() + "%";
    }

    private String normalizeKey(String value) {
        return StringUtils.hasText(value) ? value.trim() : value;
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String defaultText(String value, String fallback) {
        return StringUtils.hasText(value) ? value : fallback;
    }
}
