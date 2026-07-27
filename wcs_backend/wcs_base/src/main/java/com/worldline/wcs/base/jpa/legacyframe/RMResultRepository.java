package com.worldline.wcs.base.jpa.legacyframe;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RMResultRepository
        extends JpaRepository<RMResult, String>, JpaSpecificationExecutor<RMResult> {

    /** 按行主键查出结果单元格。 */
    List<RMResult> findByRow(String row);
}
