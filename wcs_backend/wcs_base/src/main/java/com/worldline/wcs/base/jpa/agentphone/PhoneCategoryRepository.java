package com.worldline.wcs.base.jpa.agentphone;

import com.worldline.wcs.base.jpa.agentphone.PhoneCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PhoneCategoryRepository extends JpaRepository<PhoneCategory, String>, JpaSpecificationExecutor<PhoneCategory> {
}
