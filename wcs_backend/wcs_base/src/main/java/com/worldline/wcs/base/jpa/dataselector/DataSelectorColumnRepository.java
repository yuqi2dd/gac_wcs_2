package com.worldline.wcs.base.jpa.dataselector;

import com.worldline.wcs.base.jpa.dataselector.DataSelectorColumn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DataSelectorColumnRepository extends JpaRepository<DataSelectorColumn, String>, JpaSpecificationExecutor<DataSelectorColumn> {
}
