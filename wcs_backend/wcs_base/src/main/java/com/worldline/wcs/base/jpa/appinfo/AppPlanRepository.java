package com.worldline.wcs.base.jpa.appinfo;

import com.worldline.wcs.base.jpa.appinfo.AppPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AppPlanRepository extends JpaRepository<AppPlan, String>, JpaSpecificationExecutor<AppPlan> {
}
