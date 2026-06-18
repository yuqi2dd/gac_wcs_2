package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.JobTaskLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface JobTaskLogRepository extends JpaRepository<JobTaskLog, Integer>, JpaSpecificationExecutor<JobTaskLog> {
}
