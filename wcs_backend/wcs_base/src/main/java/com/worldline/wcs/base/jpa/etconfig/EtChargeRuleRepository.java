package com.worldline.wcs.base.jpa.etconfig;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface EtChargeRuleRepository extends JpaRepository<EtChargeRule, String>, JpaSpecificationExecutor<EtChargeRule> {

    List<EtChargeRule> findByIsValidOrderByEtConfigTypeAscPriorityIdAsc(String isValid);
}
