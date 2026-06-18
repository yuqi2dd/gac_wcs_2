package com.worldline.wcs.base.jpa.gl;

import com.worldline.wcs.base.jpa.gl.GlBody;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GlBodyRepository extends JpaRepository<GlBody, String>, JpaSpecificationExecutor<GlBody> {
}
