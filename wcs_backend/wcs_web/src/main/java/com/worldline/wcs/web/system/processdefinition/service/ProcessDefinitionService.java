package com.worldline.wcs.web.system.processdefinition.service;

import com.worldline.wcs.base.jpa.proc.NodeDef;
import com.worldline.wcs.base.jpa.proc.NodeDefRepository;
import com.worldline.wcs.base.jpa.proc.ProcessDef;
import com.worldline.wcs.base.jpa.proc.ProcessDefRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.system.processdefinition.dto.ProcessDefinitionDto;
import com.worldline.wcs.web.system.processdefinition.dto.ProcessNodeDto;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ProcessDefinitionService {

    private static final List<String> ALLOWED_PRIVILEGES = List.of("PEER", "POSITION", "USER", "HIGHER");

    private final ProcessDefRepository processDefRepository;
    private final NodeDefRepository nodeDefRepository;

    public ProcessDefinitionService(
            ProcessDefRepository processDefRepository,
            NodeDefRepository nodeDefRepository) {
        this.processDefRepository = processDefRepository;
        this.nodeDefRepository = nodeDefRepository;
    }

    @Transactional(readOnly = true)
    public List<ProcessDefinitionDto> list() {
        List<ProcessDef> processDefs = processDefRepository.findAll(Sort.by(Sort.Direction.ASC, "procDefKey"));
        if (processDefs.isEmpty()) {
            return List.of();
        }

        List<String> procDefKeys = processDefs.stream()
                .map(ProcessDef::getProcDefKey)
                .filter(StringUtils::hasText)
                .toList();
        Map<String, List<NodeDef>> nodesByProcDef = nodeDefRepository.findByProcDefInOrderByProcDefAscNodeSortAsc(procDefKeys)
                .stream()
                .collect(Collectors.groupingBy(NodeDef::getProcDef, LinkedHashMap::new, Collectors.toList()));

        return processDefs.stream()
                .map(processDef -> new ProcessDefinitionDto(
                        processDef.getProcDefKey(),
                        processDef.getProcDefNameCn(),
                        processDef.getProcDefNameEn(),
                        processDef.getProcDefDesc(),
                        processDef.getApproveUrl(),
                        nodesByProcDef.getOrDefault(processDef.getProcDefKey(), List.of()).stream()
                                .map(this::toNodeDto)
                                .toList()))
                .toList();
    }

    @Transactional
    public void updateNodePrivilege(String nodeDefKey, String nodePrivilege) {
        String normalizedNodeDefKey = requireText(nodeDefKey, "nodeDefKey 不能为空");
        String normalizedPrivilege = requireText(nodePrivilege, "nodePrivilege 不能为空").toUpperCase();
        if (!ALLOWED_PRIVILEGES.contains(normalizedPrivilege)) {
            throw new WcsException("PROCESS_DEFINITION_INVALID_PRIVILEGE", "不支持的节点权限：" + normalizedPrivilege);
        }

        int updated = nodeDefRepository.updateNodePrivilegeByNodeDefKey(normalizedNodeDefKey, normalizedPrivilege);
        if (updated == 0) {
            throw new WcsException("PROCESS_DEFINITION_NODE_NOT_FOUND", "节点不存在：" + normalizedNodeDefKey);
        }
    }

    private ProcessNodeDto toNodeDto(NodeDef nodeDef) {
        return new ProcessNodeDto(
                nodeDef.getNodeDefKey(),
                nodeDef.getNodeDefNameCn(),
                nodeDef.getNodeDefNameEn(),
                nodeDef.getNodeSort(),
                nodeDef.getNodeDefDesc(),
                nodeDef.getNodePrivilege());
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("PROCESS_DEFINITION_INVALID_REQUEST", message);
        }
        return value.trim();
    }
}
