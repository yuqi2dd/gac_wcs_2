package com.worldline.wcs.base.jpa.legacyframe;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RMConditionRepository
        extends JpaRepository<RMCondition, String>, JpaSpecificationExecutor<RMCondition> {

    /** 按行主键查出条件单元格。 */
    List<RMCondition> findByRow(String row);
}
