package com.worldline.wcs.base.jpa.waiveoff;

import com.worldline.wcs.base.jpa.waiveoff.CtWaiveOff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CtWaiveOffRepository extends JpaRepository<CtWaiveOff, String>, JpaSpecificationExecutor<CtWaiveOff> {
}
