package com.worldline.wcs.base.jpa.agentcommission;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * 外包佣金结算表仓储，支持主键 CRUD 与动态 Specification 分页查询。
 */
public interface PmAgentCommissionRepository
        extends JpaRepository<PmAgentCommission, String>, JpaSpecificationExecutor<PmAgentCommission> {
}
