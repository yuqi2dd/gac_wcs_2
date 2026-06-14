package com.worldline.wcs.web.bizparameters.systementity.clientgroupcode;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ClientGroupCodeRepository extends JpaRepository<ClientGroupCode, String>, JpaSpecificationExecutor<ClientGroupCode> {
}
