package com.worldline.wcs.base.jpa.dataselector;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/** 数据筛选规则行仓储。 */
public interface DataSelectorRowRepository
        extends JpaRepository<DataSelectorRow, String>, JpaSpecificationExecutor<DataSelectorRow> {

    List<DataSelectorRow> findByRowResult(String rowResult);

    /** 按映射表加载规则行，创建时间升序便于列表稳定展示。 */
    List<DataSelectorRow> findByDataSelectorTableOrderByCreateTimeAsc(String dataSelectorTable);
}
