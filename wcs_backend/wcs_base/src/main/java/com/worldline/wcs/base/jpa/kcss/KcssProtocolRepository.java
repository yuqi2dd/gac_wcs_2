package com.worldline.wcs.base.jpa.kcss;

import com.worldline.wcs.base.jpa.kcss.KcssProtocol;
import com.worldline.wcs.base.jpa.kcss.KcssProtocolId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface KcssProtocolRepository extends JpaRepository<KcssProtocol, KcssProtocolId>, JpaSpecificationExecutor<KcssProtocol> {
}
