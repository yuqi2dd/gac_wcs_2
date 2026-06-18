package com.worldline.wcs.base.jpa.repossessionentry;

import com.worldline.wcs.base.jpa.repossessionentry.RedeemRegister;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RedeemRegisterRepository extends JpaRepository<RedeemRegister, String>, JpaSpecificationExecutor<RedeemRegister> {
}
