package com.worldline.wcs.base.jpa.kcss;

import com.worldline.wcs.base.jpa.kcss.KcssDealer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface KcssDealerRepository extends JpaRepository<KcssDealer, Long>, JpaSpecificationExecutor<KcssDealer> {
}
