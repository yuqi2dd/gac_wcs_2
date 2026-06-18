package com.worldline.wcs.base.jpa.proc;

import com.worldline.wcs.base.jpa.proc.WfTrace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WfTraceRepository extends JpaRepository<WfTrace, String>, JpaSpecificationExecutor<WfTrace> {
}
