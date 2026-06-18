package com.worldline.wcs.base.jpa.outsource;

import com.worldline.wcs.base.jpa.outsource.OutsourceCase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface OutsourceCaseRepository extends JpaRepository<OutsourceCase, String>, JpaSpecificationExecutor<OutsourceCase> {
}
