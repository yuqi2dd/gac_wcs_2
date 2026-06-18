package com.worldline.wcs.base.jpa.writeoff;

import com.worldline.wcs.base.jpa.writeoff.Writeoffs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WriteoffsRepository extends JpaRepository<Writeoffs, String>, JpaSpecificationExecutor<Writeoffs> {
}
