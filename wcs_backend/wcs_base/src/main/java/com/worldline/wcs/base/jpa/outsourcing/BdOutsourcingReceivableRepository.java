package com.worldline.wcs.base.jpa.outsourcing;

import com.worldline.wcs.base.jpa.outsourcing.BdOutsourcingReceivable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BdOutsourcingReceivableRepository extends JpaRepository<BdOutsourcingReceivable, String>, JpaSpecificationExecutor<BdOutsourcingReceivable> {
}
