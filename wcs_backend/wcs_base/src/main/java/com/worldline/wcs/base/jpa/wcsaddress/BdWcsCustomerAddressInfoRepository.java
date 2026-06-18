package com.worldline.wcs.base.jpa.wcsaddress;

import com.worldline.wcs.base.jpa.wcsaddress.BdWcsCustomerAddressInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BdWcsCustomerAddressInfoRepository extends JpaRepository<BdWcsCustomerAddressInfo, String>, JpaSpecificationExecutor<BdWcsCustomerAddressInfo> {
}
