package com.worldline.wcs.base.jpa.bprolecode;

import com.worldline.wcs.base.jpa.bprolecode.BpRoleCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BpRoleCodeRepository extends JpaRepository<BpRoleCode, String>, JpaSpecificationExecutor<BpRoleCode> {
}
