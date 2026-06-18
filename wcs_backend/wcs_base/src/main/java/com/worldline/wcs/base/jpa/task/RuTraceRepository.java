package com.worldline.wcs.base.jpa.task;

import com.worldline.wcs.base.jpa.task.RuTrace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RuTraceRepository extends JpaRepository<RuTrace, String>, JpaSpecificationExecutor<RuTrace> {
}
