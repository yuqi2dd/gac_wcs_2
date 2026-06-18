package com.worldline.wcs.base.jpa.appinfo;

import com.worldline.wcs.base.jpa.appinfo.AppRoute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AppRouteRepository extends JpaRepository<AppRoute, String>, JpaSpecificationExecutor<AppRoute> {
}
