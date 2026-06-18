package com.worldline.wcs.base.jpa.waiveoff;

import com.worldline.wcs.base.jpa.waiveoff.FeeWaiveoff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface FeeWaiveoffRepository extends JpaRepository<FeeWaiveoff, String>, JpaSpecificationExecutor<FeeWaiveoff> {
}
