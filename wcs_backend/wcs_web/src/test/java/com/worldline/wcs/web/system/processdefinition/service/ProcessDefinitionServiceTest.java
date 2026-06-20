package com.worldline.wcs.web.system.processdefinition.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.proc.NodeDef;
import com.worldline.wcs.base.jpa.proc.NodeDefRepository;
import com.worldline.wcs.base.jpa.proc.ProcessDef;
import com.worldline.wcs.base.jpa.proc.ProcessDefRepository;
import com.worldline.wcs.base.model.WcsException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class ProcessDefinitionServiceTest {

    @Mock
    private ProcessDefRepository processDefRepository;

    @Mock
    private NodeDefRepository nodeDefRepository;

    @InjectMocks
    private ProcessDefinitionService processDefinitionService;

    @Test
    void listReturnsProcessDefinitionsWithSortedNodes() {
        ProcessDef processDef = new ProcessDef();
        processDef.setProcDefKey("PROC01");
        processDef.setProcDefNameCn("审批流程A");
        processDef.setProcDefNameEn("Approval A");
        processDef.setApproveUrl("/approve/a");

        NodeDef first = node("NODE01", "PROC01", 1, "初审", "First Review", "PEER");
        NodeDef second = node("NODE02", "PROC01", 2, "复审", "Second Review", "POSITION");

        when(processDefRepository.findAll(any(Sort.class))).thenReturn(List.of(processDef));
        when(nodeDefRepository.findByProcDefInOrderByProcDefAscNodeSortAsc(List.of("PROC01")))
                .thenReturn(List.of(first, second));

        var result = processDefinitionService.list();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).procDefKey()).isEqualTo("PROC01");
        assertThat(result.get(0).nodes()).extracting(node -> node.nodeDefKey())
                .containsExactly("NODE01", "NODE02");

        ArgumentCaptor<Sort> sortCaptor = ArgumentCaptor.forClass(Sort.class);
        verify(processDefRepository).findAll(sortCaptor.capture());
        assertThat(sortCaptor.getValue().toString()).isEqualTo("procDefKey: ASC");
    }

    @Test
    void updateNodePrivilegePersistsNormalizedValue() {
        when(nodeDefRepository.updateNodePrivilegeByNodeDefKey("NODE01", "HIGHER")).thenReturn(1);

        processDefinitionService.updateNodePrivilege(" NODE01 ", " higher ");

        verify(nodeDefRepository).updateNodePrivilegeByNodeDefKey("NODE01", "HIGHER");
    }

    @Test
    void updateNodePrivilegeRejectsMissingNode() {
        when(nodeDefRepository.updateNodePrivilegeByNodeDefKey("NODE99", "PEER")).thenReturn(0);

        assertThatThrownBy(() -> processDefinitionService.updateNodePrivilege("NODE99", "PEER"))
                .isInstanceOf(WcsException.class)
                .hasMessageContaining("节点不存在");
        verify(nodeDefRepository, never()).save(any(NodeDef.class));
    }

    private NodeDef node(String key, String procDef, Integer sort, String cn, String en, String privilege) {
        NodeDef nodeDef = new NodeDef();
        nodeDef.setNodeDefKey(key);
        nodeDef.setProcDef(procDef);
        nodeDef.setNodeSort(sort);
        nodeDef.setNodeDefNameCn(cn);
        nodeDef.setNodeDefNameEn(en);
        nodeDef.setNodePrivilege(privilege);
        return nodeDef;
    }
}
