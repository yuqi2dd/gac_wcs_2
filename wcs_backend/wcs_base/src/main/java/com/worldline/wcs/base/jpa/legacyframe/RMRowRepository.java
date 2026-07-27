package com.worldline.wcs.base.jpa.legacyframe;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RMRowRepository extends JpaRepository<RMRow, String>, JpaSpecificationExecutor<RMRow> {

    /** 按决策表主键查出全部行。 */
    List<RMRow> findByTable(String table);
}
