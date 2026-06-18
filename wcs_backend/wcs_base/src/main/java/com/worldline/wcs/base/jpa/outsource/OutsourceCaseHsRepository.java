package com.worldline.wcs.base.jpa.outsource;

import com.worldline.wcs.base.jpa.outsource.OutsourceCaseHs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface OutsourceCaseHsRepository extends JpaRepository<OutsourceCaseHs, String>, JpaSpecificationExecutor<OutsourceCaseHs> {
}
