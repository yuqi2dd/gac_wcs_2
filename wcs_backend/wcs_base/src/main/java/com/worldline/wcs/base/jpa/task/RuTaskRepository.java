package com.worldline.wcs.base.jpa.task;

import com.worldline.wcs.base.jpa.task.RuTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RuTaskRepository extends JpaRepository<RuTask, String>, JpaSpecificationExecutor<RuTask> {
}
