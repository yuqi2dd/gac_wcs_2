package com.worldline.wcs.base.jpa.agentcommission;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AgentCommissionInfoRepository
        extends JpaRepository<AgentCommissionInfo, String>, JpaSpecificationExecutor<AgentCommissionInfo> {

    /** 按案件与任务定位派案佣金信息，用于同步外包金额类型。 */
    Optional<AgentCommissionInfo> findFirstByCaseIdAndTaskId(String caseId, String taskId);
}
