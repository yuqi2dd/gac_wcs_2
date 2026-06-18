package com.worldline.wcs.base.jpa.proc;

import com.worldline.wcs.base.jpa.proc.ProcessDef;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProcessDefRepository extends JpaRepository<ProcessDef, String>, JpaSpecificationExecutor<ProcessDef> {
}
