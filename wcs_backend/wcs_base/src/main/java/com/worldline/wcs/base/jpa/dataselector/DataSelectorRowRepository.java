package com.worldline.wcs.base.jpa.dataselector;

import com.worldline.wcs.base.jpa.dataselector.DataSelectorRow;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DataSelectorRowRepository extends JpaRepository<DataSelectorRow, String>, JpaSpecificationExecutor<DataSelectorRow> {

    List<DataSelectorRow> findByRowResult(String rowResult);
}
