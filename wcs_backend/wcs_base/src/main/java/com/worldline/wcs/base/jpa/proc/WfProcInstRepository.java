package com.worldline.wcs.base.jpa.proc;

import com.worldline.wcs.base.jpa.proc.WfProcInst;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WfProcInstRepository extends JpaRepository<WfProcInst, String>, JpaSpecificationExecutor<WfProcInst> {
}
