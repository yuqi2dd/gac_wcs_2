package com.worldline.wcs.base.jpa.agentphone;

import com.worldline.wcs.base.jpa.agentphone.AgentPhone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AgentPhoneRepository extends JpaRepository<AgentPhone, String>, JpaSpecificationExecutor<AgentPhone> {
}
