package com.worldline.wcs.base.jpa.outsource;

import com.worldline.wcs.base.jpa.outsource.TempOutsourceLitiga;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TempOutsourceLitigaRepository extends JpaRepository<TempOutsourceLitiga, String>, JpaSpecificationExecutor<TempOutsourceLitiga> {
}
