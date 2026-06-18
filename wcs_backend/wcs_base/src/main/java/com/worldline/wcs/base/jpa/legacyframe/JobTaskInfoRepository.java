package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.JobTaskInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface JobTaskInfoRepository extends JpaRepository<JobTaskInfo, JobTaskInfoId>, JpaSpecificationExecutor<JobTaskInfo> {
}
