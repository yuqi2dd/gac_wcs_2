package com.worldline.wcs.base.jpa.gl;

import com.worldline.wcs.base.jpa.gl.GlHead;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GlHeadRepository extends JpaRepository<GlHead, String>, JpaSpecificationExecutor<GlHead> {
}
