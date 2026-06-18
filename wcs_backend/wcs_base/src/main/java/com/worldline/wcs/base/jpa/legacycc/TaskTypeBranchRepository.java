package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.TaskTypeBranch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TaskTypeBranchRepository extends JpaRepository<TaskTypeBranch, String>, JpaSpecificationExecutor<TaskTypeBranch> {
}
