package com.worldline.wcs.base.jpa.legacycss;

import com.worldline.wcs.base.jpa.legacycss.UserAgent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UserAgentRepository extends JpaRepository<UserAgent, Integer>, JpaSpecificationExecutor<UserAgent> {
}
