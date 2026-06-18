package com.worldline.wcs.base.jpa.waiveoff;

import com.worldline.wcs.base.jpa.waiveoff.WaiveOffCancel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WaiveOffCancelRepository extends JpaRepository<WaiveOffCancel, String>, JpaSpecificationExecutor<WaiveOffCancel> {
}
