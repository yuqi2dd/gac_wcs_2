package com.worldline.wcs.base.jpa.outsource;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;


public interface OutsourceCityRepository extends JpaRepository<OutsourceCity, OutsourceCityId>, JpaSpecificationExecutor<OutsourceCity> {

    /** 按城市加载外包城市岗位权重配置。 */
    List<OutsourceCity> findByCityCde(String cityCde);
}
