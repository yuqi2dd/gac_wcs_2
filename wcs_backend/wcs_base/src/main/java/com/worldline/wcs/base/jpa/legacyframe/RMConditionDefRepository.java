package com.worldline.wcs.base.jpa.legacyframe;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RMConditionDefRepository
        extends JpaRepository<RMConditionDef, String>, JpaSpecificationExecutor<RMConditionDef> {

    /** 按决策表主键查出条件列定义。 */
    List<RMConditionDef> findByTable(String table);
}
