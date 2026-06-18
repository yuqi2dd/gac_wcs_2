package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.JobQueue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface JobQueueRepository extends JpaRepository<JobQueue, String>, JpaSpecificationExecutor<JobQueue> {
}
