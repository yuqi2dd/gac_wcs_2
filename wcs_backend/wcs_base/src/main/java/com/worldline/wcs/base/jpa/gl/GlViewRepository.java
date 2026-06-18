package com.worldline.wcs.base.jpa.gl;

import com.worldline.wcs.base.jpa.gl.GlView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GlViewRepository extends JpaRepository<GlView, Long>, JpaSpecificationExecutor<GlView> {
}
