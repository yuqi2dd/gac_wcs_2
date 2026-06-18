package com.worldline.wcs.base.jpa.stageapply;

import com.worldline.wcs.base.jpa.stageapply.StageApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface StageApplicationRepository extends JpaRepository<StageApplication, String>, JpaSpecificationExecutor<StageApplication> {
}
