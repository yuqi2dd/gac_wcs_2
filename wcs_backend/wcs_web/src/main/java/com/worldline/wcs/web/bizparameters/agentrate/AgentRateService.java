package com.worldline.wcs.web.bizparameters.agentrate;

import com.worldline.wcs.base.jpa.agentrate.AgentInfo;
import com.worldline.wcs.base.jpa.agentrate.AgentInfoRepository;
import com.worldline.wcs.base.jpa.agentrate.AgentRate;
import com.worldline.wcs.base.jpa.agentrate.AgentRateRepository;
import com.worldline.wcs.base.model.WcsException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AgentRateService {

    private final AgentRateRepository agentRateRepository;
    private final AgentInfoRepository agentInfoRepository;

    public AgentRateService(
            AgentRateRepository agentRateRepository,
            AgentInfoRepository agentInfoRepository) {
        this.agentRateRepository = agentRateRepository;
        this.agentInfoRepository = agentInfoRepository;
    }

    @Transactional(readOnly = true)
    public AgentRateQueryResponse query(Integer page, Integer size) {
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        Page<AgentRate> result = agentRateRepository.findAll(PageRequest.of(pageNo - 1, pageSize, Sort.by(Sort.Order.asc("agentId"))));
        List<AgentRate> content = result.getContent();
        Map<String, AgentInfo> infoMap = loadAgentInfos(content.stream().map(AgentRate::getAgentId).collect(Collectors.toSet()));
        List<AgentRateDto> items = content.stream()
                .map(item -> toDto(item, infoMap.get(item.getAgentId())))
                .toList();
        return new AgentRateQueryResponse(
                items,
                result.getTotalElements(),
                pageNo,
                pageSize,
                result.getTotalPages(),
                result.isFirst(),
                result.isLast());
    }

    @Transactional(readOnly = true)
    public AgentRateViewResponse view(String agentId) {
        String normalizedId = normalizeAgentId(agentId);
        AgentRate rate = agentRateRepository.findById(normalizedId)
                .orElseThrow(() -> new WcsException("AGENT_RATE_NOT_FOUND", "外包公司费率配置不存在：" + normalizedId));
        AgentInfo info = agentInfoRepository.findById(normalizedId).orElse(null);
        return new AgentRateViewResponse(toDto(rate, info));
    }

    @Transactional(readOnly = true)
    public AgentRatePreAddResponse preAdd() {
        List<AgentRateOption> agents = agentInfoRepository.findAvailableForRate().stream()
                .map(item -> new AgentRateOption(item.getAgentId(), defaultText(item.getAgentName(), item.getAgentId())))
                .toList();
        return new AgentRatePreAddResponse(agents);
    }

    @Transactional
    public void add(AgentRateSaveRequest request) {
        if (request == null) {
            throw new WcsException("AGENT_RATE_INVALID_REQUEST", "外包公司费率请求不能为空");
        }
        String agentId = normalizeAgentId(request.agentId());
        if (agentRateRepository.existsById(agentId)) {
            throw new WcsException("AGENT_RATE_DUPLICATED", "外包公司费率已存在：" + agentId);
        }
        AgentRate rate = new AgentRate();
        fillEntity(rate, agentId, request);
        agentRateRepository.save(rate);
    }

    @Transactional
    public void update(AgentRateSaveRequest request) {
        if (request == null) {
            throw new WcsException("AGENT_RATE_INVALID_REQUEST", "外包公司费率请求不能为空");
        }
        String agentId = normalizeAgentId(request.agentId());
        AgentRate rate = agentRateRepository.findById(agentId)
                .orElseThrow(() -> new WcsException("AGENT_RATE_NOT_FOUND", "外包公司费率配置不存在：" + agentId));
        fillEntity(rate, agentId, request);
        agentRateRepository.save(rate);
    }

    @Transactional
    public void delete(AgentRateDeleteRequest request) {
        if (request == null) {
            throw new WcsException("AGENT_RATE_INVALID_REQUEST", "删除请求不能为空");
        }
        String agentId = normalizeAgentId(request.agentId());
        if (!agentRateRepository.existsById(agentId)) {
            throw new WcsException("AGENT_RATE_NOT_FOUND", "外包公司费率配置不存在：" + agentId);
        }
        agentRateRepository.deleteById(agentId);
    }

    private AgentRateDto toDto(AgentRate rate, AgentInfo info) {
        String agentName = info == null ? null : blankToNull(info.getAgentName());
        return new AgentRateDto(
                rate.getAgentId(),
                defaultText(agentName, rate.getAgentId()),
                rate.getRateFirst(),
                rate.getRateSecond(),
                rate.getRateThird(),
                rate.getRateFour(),
                rate.getRateFive(),
                rate.getRateSix(),
                rate.getRateSeven(),
                rate.getRateEight());
    }

    private Map<String, AgentInfo> loadAgentInfos(Set<String> agentIds) {
        if (agentIds == null || agentIds.isEmpty()) {
            return Map.of();
        }
        return agentInfoRepository.findAllById(agentIds).stream()
                .filter(item -> StringUtils.hasText(item.getAgentId()))
                .collect(Collectors.toMap(item -> item.getAgentId().trim(), item -> item, (left, right) -> left, LinkedHashMap::new));
    }

    private void fillEntity(AgentRate rate, String agentId, AgentRateSaveRequest request) {
        rate.setAgentId(agentId);
        rate.setRateFirst(normalizeRate(request.rateFirst(), "一手费率不能为空"));
        rate.setRateSecond(normalizeRate(request.rateSecond(), "二手费率不能为空"));
        rate.setRateThird(normalizeRate(request.rateThird(), "三手费率不能为空"));
        rate.setRateFour(normalizeRate(request.rateFour(), "四手费率不能为空"));
        rate.setRateFive(normalizeRate(request.rateFive(), "五手费率不能为空"));
        rate.setRateSix(normalizeRate(request.rateSix(), "六手费率不能为空"));
        rate.setRateSeven(normalizeRate(request.rateSeven(), "七手费率不能为空"));
        rate.setRateEight(normalizeRate(request.rateEight(), "八手费率不能为空"));
    }

    private String normalizeAgentId(String agentId) {
        if (!StringUtils.hasText(agentId)) {
            throw new WcsException("AGENT_RATE_INVALID_REQUEST", "外包公司不能为空");
        }
        return agentId.trim();
    }

    private BigDecimal normalizeRate(BigDecimal value, String emptyMessage) {
        if (value == null) {
            throw new WcsException("AGENT_RATE_INVALID_RATE", emptyMessage);
        }
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new WcsException("AGENT_RATE_INVALID_RATE", "费率必须为非负数");
        }
        if (value.scale() > 2) {
            throw new WcsException("AGENT_RATE_INVALID_RATE", "费率最多保留两位小数");
        }
        if (value.precision() > 5) {
            throw new WcsException("AGENT_RATE_INVALID_RATE", "费率最大长度不能超过5位");
        }
        return value;
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String defaultText(String value, String fallback) {
        return StringUtils.hasText(value) ? value : fallback;
    }
}
