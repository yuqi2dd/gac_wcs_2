package com.worldline.wcs.base.jpa.dataselector;

import com.worldline.wcs.base.jpa.dataselector.DataSelectorTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DataSelectorTableRepository extends JpaRepository<DataSelectorTable, String>, JpaSpecificationExecutor<DataSelectorTable> {
}
