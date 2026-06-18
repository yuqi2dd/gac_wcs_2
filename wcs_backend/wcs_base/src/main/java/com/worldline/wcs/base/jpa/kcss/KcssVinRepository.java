package com.worldline.wcs.base.jpa.kcss;

import com.worldline.wcs.base.jpa.kcss.KcssVin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface KcssVinRepository extends JpaRepository<KcssVin, String>, JpaSpecificationExecutor<KcssVin> {
}
