package com.worldline.wcs.web.rulemanager.approve.service;

import com.worldline.wcs.base.jpa.legacyframe.RuleSetInfo;
import com.worldline.wcs.base.jpa.legacyframe.RuleSetInfoRepository;
import com.worldline.wcs.base.jpa.legacyframe.RuleSetTypeInfo;
import com.worldline.wcs.base.jpa.legacyframe.RuleSetTypeInfoRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.security.UserContext;
import com.worldline.wcs.web.rulemanager.common.ReuiConstants;
import com.worldline.wcs.web.rulemanager.common.domain.RuleSet;
import com.worldline.wcs.web.rulemanager.common.domain.RuleTable;
import com.worldline.wcs.web.rulemanager.common.domain.RuleRow;
import com.worldline.wcs.web.rulemanager.common.dto.DecisionTableDto;
import com.worldline.wcs.web.rulemanager.common.dto.RuleScriptDto;
import com.worldline.wcs.web.rulemanager.common.dto.RuleSetDetailDto;
import com.worldline.wcs.web.rulemanager.common.dto.RuleSetTypeListItemDto;
import com.worldline.wcs.web.rulemanager.common.service.DroolsScriptService;
import com.worldline.wcs.web.rulemanager.common.service.RuleSetAssemblyService;
import com.worldline.wcs.web.rulemanager.common.service.RuleSetContentService;
import com.worldline.wcs.web.rulemanager.common.service.RuleSetEditSessionService;
import com.worldline.wcs.web.rulemanager.common.service.RuleSetStatusService;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 规则审批与发布：审批/驳回、落库、Drools 部署。 */
@Service
public class RuleApproveService {

    private final RuleSetEditSessionService sessionService;
    private final RuleSetAssemblyService assemblyService;
    private final DroolsScriptService droolsScriptService;
    private final RuleSetContentService contentService;
    private final RuleSetStatusService statusService;
    private final RuleSetInfoRepository ruleSetInfoRepository;
    private final RuleSetTypeInfoRepository ruleSetTypeInfoRepository;

    public RuleApproveService(
            RuleSetEditSessionService sessionService,
            RuleSetAssemblyService assemblyService,
            DroolsScriptService droolsScriptService,
            RuleSetContentService contentService,
            RuleSetStatusService statusService,
            RuleSetInfoRepository ruleSetInfoRepository,
            RuleSetTypeInfoRepository ruleSetTypeInfoRepository) {
        this.sessionService = sessionService;
        this.assemblyService = assemblyService;
        this.droolsScriptService = droolsScriptService;
        this.contentService = contentService;
        this.statusService = statusService;
        this.ruleSetInfoRepository = ruleSetInfoRepository;
        this.ruleSetTypeInfoRepository = ruleSetTypeInfoRepository;
    }

    public List<RuleSetTypeListItemDto> list() {
        return sessionService.listPendingApprove();
    }

    public RuleSetDetailDto detail(String ruleType) {
        RuleSet ruleSet = sessionService.require(ruleType);
        assertNotSelfApprove(ruleSet);
        return assemblyService.toDetailDto(ruleSet);
    }

    public DecisionTableDto table(String ruleType, String tableKey) {
        RuleSet ruleSet = sessionService.require(ruleType);
        assertNotSelfApprove(ruleSet);
        return assemblyService.toDecisionTableDto(ruleSet, tableKey);
    }

    public RuleScriptDto script(String ruleType) {
        RuleSet ruleSet = sessionService.require(ruleType);
        assertNotSelfApprove(ruleSet);
        return droolsScriptService.buildScriptView(ruleSet);
    }

    @Transactional
    public void approve(String ruleType) {
        String userId = UserContext.currentUserIdOrSystem();
        RuleSet ruleSet = sessionService.require(ruleType);
        assertNotSelfApprove(ruleSet);
        cleanDeletedRows(ruleSet);

        if (ReuiConstants.RULE_STATUS_DEPLOY_APPLIED.equals(ruleSet.getStatus())) {
            String content = droolsScriptService.getDrl(ruleSet);
            RuleSetTypeInfo type = assemblyService.requireType(ruleType);
            RuleSetInfo info = ruleSet.getRuleSetInfo();
            // 新版本主键由 @SequenceGenerator(HIBERNATE_SEQUENCE) 生成，须保持 null
            info.setSeq(null);
            info.setApproveUser(userId);
            info.setApproveTime(new Date());
            info.setRuleSetType(type.getSeq());

            if (ReuiConstants.DEPLOY_METHOD_IMMEDIATELY.equals(info.getDeployMethod())
                    || info.getDeployMethod() == null
                    || info.getDeployMethod().isBlank()) {
                info.setDeployMethod(ReuiConstants.DEPLOY_METHOD_IMMEDIATELY);
                // 先落库，再 deploy；失败则事务回滚，避免内存规则与 DB 不一致
                info = ruleSetInfoRepository.saveAndFlush(info);
                contentService.content2Db(info, ruleSet.getRuleSetContent());
                String deployError = droolsScriptService.deployWithDetail(type.getSeq(), content);
                if (deployError != null) {
                    droolsScriptService.undeploy(type.getSeq());
                    throw new WcsException("RULE_DEPLOY_FAILED", "规则部署失败：" + deployError);
                }
                info.setDeployTime(new Date());
                ruleSetInfoRepository.save(info);
                type.setCurRuleSetSeq(info.getSeq());
                type.setScriptContent(content);
                type.setPreRuleSetSeq(null);
                ruleSetTypeInfoRepository.save(type);
                statusService.approve(ruleSet);
                statusService.deployed(ruleSet);
            } else {
                info = ruleSetInfoRepository.saveAndFlush(info);
                type.setPreRuleSetSeq(info.getSeq());
                ruleSetTypeInfoRepository.save(type);
                contentService.content2Db(info, ruleSet.getRuleSetContent());
                statusService.approve(ruleSet);
            }
            sessionService.remove(ruleType);
            return;
        }

        // 撤销部署申请审批通过：清空待发布指针
        RuleSetTypeInfo type = assemblyService.requireType(ruleType);
        type.setPreRuleSetSeq(null);
        ruleSetTypeInfoRepository.save(type);
        statusService.approve(ruleSet);
        sessionService.remove(ruleType);
    }

    @Transactional
    public void reject(String ruleType) {
        RuleSet ruleSet = sessionService.require(ruleType);
        assertNotSelfApprove(ruleSet);
        statusService.reject(ruleSet);
    }

    /** 延迟发布：到达时间后部署 PRE_RULESET_SEQ。 */
    @Transactional
    public void deployDelayed(RuleSetTypeInfo type) {
        if (type.getPreRuleSetSeq() == null || type.getPreRuleSetSeq().isBlank()) {
            return;
        }
        RuleSetInfo info = ruleSetInfoRepository
                .findById(type.getPreRuleSetSeq())
                .orElse(null);
        if (info == null || info.getPreDeployTime() == null) {
            return;
        }
        if (info.getPreDeployTime().after(new Date())) {
            return;
        }
        if (!ReuiConstants.DEPLOY_METHOD_DELAY.equals(info.getDeployMethod())) {
            return;
        }
        RuleSet ruleSet = assemblyService.getRuleSetByVersion(type.getSeq(), info.getSeq(), info.getModifyUser());
        String content = droolsScriptService.getDrl(ruleSet);
        boolean ok = droolsScriptService.deploy(type.getSeq(), content);
        if (!ok) {
            throw new WcsException("RULE_DELAY_DEPLOY_FAILED", "延迟部署失败：" + type.getSeq());
        }
        info.setDeployTime(new Date());
        ruleSetInfoRepository.save(info);
        type.setCurRuleSetSeq(info.getSeq());
        type.setScriptContent(content);
        type.setPreRuleSetSeq(null);
        ruleSetTypeInfoRepository.save(type);
    }

    private void assertNotSelfApprove(RuleSet ruleSet) {
        String userId = UserContext.currentUserIdOrSystem();
        String modifyUser = ruleSet.getRuleSetInfo() != null ? ruleSet.getRuleSetInfo().getModifyUser() : null;
        if (modifyUser != null && modifyUser.equals(userId)) {
            throw new WcsException("RULE_SELF_APPROVE_FORBIDDEN", "不能审批自己修改的规则集");
        }
    }

    private void cleanDeletedRows(RuleSet ruleSet) {
        for (RuleTable table : ruleSet.getTableMap().values()) {
            Iterator<Map.Entry<String, RuleRow>> it = table.getRowMap().entrySet().iterator();
            while (it.hasNext()) {
                RuleRow row = it.next().getValue();
                if ("delete".equals(row.getStatusCode())) {
                    it.remove();
                } else {
                    row.setStatusCode(null);
                }
            }
        }
    }
}
