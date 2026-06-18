package com.worldline.wcs.base.jpa.etconfig;

import com.worldline.wcs.base.jpa.etconfig.EtConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface EtConfigRepository extends JpaRepository<EtConfig, String>, JpaSpecificationExecutor<EtConfig> {
}
