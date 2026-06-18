package com.worldline.wcs.base.jpa.interfac.gl;

import com.worldline.wcs.base.jpa.interfac.gl.IGLHeader;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface IGLHeaderRepository extends JpaRepository<IGLHeader, String>, JpaSpecificationExecutor<IGLHeader> {
}
