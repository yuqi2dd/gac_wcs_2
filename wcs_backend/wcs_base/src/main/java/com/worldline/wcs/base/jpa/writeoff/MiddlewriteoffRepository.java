package com.worldline.wcs.base.jpa.writeoff;

import com.worldline.wcs.base.jpa.writeoff.Middlewriteoff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MiddlewriteoffRepository extends JpaRepository<Middlewriteoff, Long>, JpaSpecificationExecutor<Middlewriteoff> {
}
