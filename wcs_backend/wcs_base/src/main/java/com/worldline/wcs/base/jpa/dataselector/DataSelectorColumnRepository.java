package com.worldline.wcs.base.jpa.dataselector;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** 数据筛选规则条件列仓储。 */
public interface DataSelectorColumnRepository
        extends JpaRepository<DataSelectorColumn, String>, JpaSpecificationExecutor<DataSelectorColumn> {

    List<DataSelectorColumn> findByTableId(String tableId);

    List<DataSelectorColumn> findByRowId(String rowId);

    /** 删除某规则行下全部条件列；须在事务内先于删行调用。 */
    @Modifying(clearAutomatically = true)
    @Query("delete from DataSelectorColumn c where c.rowId = :rowId")
    void deleteByRowId(@Param("rowId") String rowId);
}
