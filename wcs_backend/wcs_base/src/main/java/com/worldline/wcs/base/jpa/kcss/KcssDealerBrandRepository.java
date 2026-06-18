package com.worldline.wcs.base.jpa.kcss;

import com.worldline.wcs.base.jpa.kcss.KcssDealerBrand;
import com.worldline.wcs.base.jpa.kcss.KcssDealerBrandId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface KcssDealerBrandRepository extends JpaRepository<KcssDealerBrand, KcssDealerBrandId>, JpaSpecificationExecutor<KcssDealerBrand> {
}
