package com.worldline.wcs.base.jpa.repossmemo;

import com.worldline.wcs.base.jpa.repossmemo.RepossMemo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RepossMemoRepository extends JpaRepository<RepossMemo, String>, JpaSpecificationExecutor<RepossMemo> {
    List<RepossMemo> findByCaseIdOrderByAddTimeDesc(String caseId);
}
