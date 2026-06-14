package com.worldline.wcs.web.bizparameters.systementity.fraudflag;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface FraudFlagRepository extends JpaRepository<FraudFlag, String>, JpaSpecificationExecutor<FraudFlag> {
}
