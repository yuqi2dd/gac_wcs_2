package com.worldline.wcs.base.jpa.legacyframe;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RMTableRepository extends JpaRepository<RMTable, String>, JpaSpecificationExecutor<RMTable> {

    /** 按规则集版本主键查出全部决策表。 */
    List<RMTable> findByRuleSetInfo(String ruleSetInfo);
}
