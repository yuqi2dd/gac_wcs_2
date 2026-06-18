package com.worldline.wcs.base.jpa.cmsdatamigra;

import com.worldline.wcs.base.jpa.cmsdatamigra.TransactionDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TransactionDetailRepository extends JpaRepository<TransactionDetail, String>, JpaSpecificationExecutor<TransactionDetail> {
}
