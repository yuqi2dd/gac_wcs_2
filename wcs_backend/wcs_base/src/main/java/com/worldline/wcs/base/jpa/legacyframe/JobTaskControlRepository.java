package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.JobTaskControl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface JobTaskControlRepository extends JpaRepository<JobTaskControl, String>, JpaSpecificationExecutor<JobTaskControl> {
}
