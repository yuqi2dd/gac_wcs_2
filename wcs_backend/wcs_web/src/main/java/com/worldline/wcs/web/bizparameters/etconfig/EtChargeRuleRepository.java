package com.worldline.wcs.web.bizparameters.etconfig;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EtChargeRuleRepository extends JpaRepository<EtChargeRule, String> {

    List<EtChargeRule> findByIsValidOrderByEtConfigTypeAscPriorityIdAsc(String isValid);
}
