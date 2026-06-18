package com.worldline.wcs.base.jpa.desensitization;

import com.worldline.wcs.base.jpa.desensitization.DesensitizationApproval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DesensitizationApprovalRepository extends JpaRepository<DesensitizationApproval, String>, JpaSpecificationExecutor<DesensitizationApproval> {
}
