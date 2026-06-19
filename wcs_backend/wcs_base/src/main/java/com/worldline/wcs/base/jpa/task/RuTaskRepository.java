package com.worldline.wcs.base.jpa.task;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RuTaskRepository extends JpaRepository<RuTask, String>, JpaSpecificationExecutor<RuTask> {

    List<RuTask> findByCaseIdOrderByCreateTimeDesc(String caseId);
}
