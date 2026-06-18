package com.worldline.wcs.base.jpa.wcsphone;

import com.worldline.wcs.base.jpa.wcsphone.BdWcsCustomerPhoneInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BdWcsCustomerPhoneInfoRepository extends JpaRepository<BdWcsCustomerPhoneInfo, String>, JpaSpecificationExecutor<BdWcsCustomerPhoneInfo> {
}
