package com.worldline.wcs.web.rulemanager.approve.deploy;

import com.worldline.wcs.base.jpa.legacyframe.RuleSetTypeInfo;
import com.worldline.wcs.base.jpa.legacyframe.RuleSetTypeInfoRepository;
import com.worldline.wcs.web.rulemanager.approve.service.RuleApproveService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** 延迟发布任务：扫描 PRE_RULESET_SEQ 到期后执行 Drools 部署。 */
@Component
public class DelayedRuleDeployJob {

    private static final Logger log = LoggerFactory.getLogger(DelayedRuleDeployJob.class);

    private final RuleSetTypeInfoRepository ruleSetTypeInfoRepository;
    private final RuleApproveService ruleApproveService;

    public DelayedRuleDeployJob(
            RuleSetTypeInfoRepository ruleSetTypeInfoRepository, RuleApproveService ruleApproveService) {
        this.ruleSetTypeInfoRepository = ruleSetTypeInfoRepository;
        this.ruleApproveService = ruleApproveService;
    }

    /** 每分钟扫描一次延迟部署。 */
    @Scheduled(fixedDelay = 60_000L)
    public void run() {
        for (RuleSetTypeInfo type : ruleSetTypeInfoRepository.findAll()) {
            if (type.getPreRuleSetSeq() == null || type.getPreRuleSetSeq().isBlank()) {
                continue;
            }
            try {
                ruleApproveService.deployDelayed(type);
            } catch (Exception ex) {
                log.error("延迟部署失败 ruleType={}", type.getSeq(), ex);
            }
        }
    }
}
