package com.worldline.wcs.base.jpa.agentcommission;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * 佣金计算基数仓库：支持主键 CRUD 与动态条件分页查询。
 */
public interface CommissionRateRepository
        extends JpaRepository<CommissionRate, String>, JpaSpecificationExecutor<CommissionRate> {
}
