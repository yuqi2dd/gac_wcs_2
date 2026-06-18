package com.worldline.wcs.base.jpa.proc;

import com.worldline.wcs.base.jpa.proc.NodeDef;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface NodeDefRepository extends JpaRepository<NodeDef, String>, JpaSpecificationExecutor<NodeDef> {
}
