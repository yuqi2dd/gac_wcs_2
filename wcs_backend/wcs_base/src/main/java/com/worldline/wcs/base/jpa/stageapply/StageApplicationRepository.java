package com.worldline.wcs.base.jpa.stageapply;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface StageApplicationRepository extends JpaRepository<StageApplication, String>, JpaSpecificationExecutor<StageApplication> {

    /** 同案是否已有在途转阶段申请（对齐旧 actCheck）。 */
    boolean existsByCaseId(String caseId);
}
