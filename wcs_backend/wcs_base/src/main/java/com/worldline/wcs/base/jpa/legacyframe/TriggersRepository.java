package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.Triggers;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TriggersRepository extends JpaRepository<Triggers, TriggersId>, JpaSpecificationExecutor<Triggers> {
}
