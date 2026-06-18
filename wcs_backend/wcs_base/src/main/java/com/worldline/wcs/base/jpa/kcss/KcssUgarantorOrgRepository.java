package com.worldline.wcs.base.jpa.kcss;

import com.worldline.wcs.base.jpa.kcss.KcssUgarantorOrg;
import com.worldline.wcs.base.jpa.kcss.KcssUgarantorOrgId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface KcssUgarantorOrgRepository extends JpaRepository<KcssUgarantorOrg, KcssUgarantorOrgId>, JpaSpecificationExecutor<KcssUgarantorOrg> {
}
