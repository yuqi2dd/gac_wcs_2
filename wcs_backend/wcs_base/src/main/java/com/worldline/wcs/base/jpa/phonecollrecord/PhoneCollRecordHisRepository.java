package com.worldline.wcs.base.jpa.phonecollrecord;

import com.worldline.wcs.base.jpa.phonecollrecord.PhoneCollRecordHis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PhoneCollRecordHisRepository extends JpaRepository<PhoneCollRecordHis, String>, JpaSpecificationExecutor<PhoneCollRecordHis> {
}
