package com.worldline.wcs.base.jpa.phonecollperf;

import com.worldline.wcs.base.jpa.phonecollperf.PhoneCollPerformanceHis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PhoneCollPerformanceHisRepository extends JpaRepository<PhoneCollPerformanceHis, String>, JpaSpecificationExecutor<PhoneCollPerformanceHis> {
}
