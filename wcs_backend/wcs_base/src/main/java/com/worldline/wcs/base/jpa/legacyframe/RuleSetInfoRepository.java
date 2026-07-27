package com.worldline.wcs.base.jpa.legacyframe;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RuleSetInfoRepository
        extends JpaRepository<RuleSetInfo, String>, JpaSpecificationExecutor<RuleSetInfo> {

    /** 按规则集类型查出历史版本，供维护菜单历史列表使用。 */
    List<RuleSetInfo> findByRuleSetTypeOrderByModifyTimeDesc(String ruleSetType);
}
