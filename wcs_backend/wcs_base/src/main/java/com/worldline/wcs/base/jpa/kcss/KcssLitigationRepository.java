package com.worldline.wcs.base.jpa.kcss;

import com.worldline.wcs.base.jpa.kcss.KcssLitigation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface KcssLitigationRepository extends JpaRepository<KcssLitigation, String>, JpaSpecificationExecutor<KcssLitigation> {
}
