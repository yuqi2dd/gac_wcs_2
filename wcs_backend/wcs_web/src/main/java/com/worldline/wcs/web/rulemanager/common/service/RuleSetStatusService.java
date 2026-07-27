package com.worldline.wcs.web.rulemanager.common.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.rulemanager.common.ReuiConstants;
import com.worldline.wcs.web.rulemanager.common.domain.RuleSet;
import com.worldline.wcs.web.rulemanager.common.domain.RuleTable;
import org.springframework.stereotype.Service;

/** 规则集 / 决策表状态推进，对齐旧 RuleSetStatusHelper 主路径。 */
@Service
public class RuleSetStatusService {

    /** 标记规则集已修改。 */
    public void markModified(RuleSet ruleSet) {
        if (ReuiConstants.RULE_STATUS_DEPLOY_APPLIED.equals(ruleSet.getStatus())
                || ReuiConstants.RULE_STATUS_CANCEL_DEPLOY_APPLIED.equals(ruleSet.getStatus())
                || ReuiConstants.RULE_STATUS_TO_DEPLOY.equals(ruleSet.getStatus())) {
            throw new WcsException("RULE_STATUS_INVALID", "当前状态不允许继续修改：" + ruleSet.getStatus());
        }
        ruleSet.setStatus(ReuiConstants.RULE_STATUS_MODIFIED);
    }

    /** 提交部署申请。 */
    public void deployApply(RuleSet ruleSet) {
        ruleSet.setStatus(ReuiConstants.RULE_STATUS_DEPLOY_APPLIED);
    }

    /** 提交撤销部署申请。 */
    public void cancelDeployApply(RuleSet ruleSet) {
        ruleSet.setStatus(ReuiConstants.RULE_STATUS_CANCEL_DEPLOY_APPLIED);
    }

    /** 审批通过后进入待部署或已部署。 */
    public void approve(RuleSet ruleSet) {
        if (ReuiConstants.RULE_STATUS_DEPLOY_APPLIED.equals(ruleSet.getStatus())) {
            ruleSet.setStatus(ReuiConstants.RULE_STATUS_TO_DEPLOY);
        } else {
            ruleSet.setStatus(ReuiConstants.RULE_STATUS_UNMODIFIED);
        }
    }

    /** 审批驳回回到可编辑。 */
    public void reject(RuleSet ruleSet) {
        ruleSet.setStatus(ReuiConstants.RULE_STATUS_MODIFIED);
    }

    /** 部署完成。 */
    public void deployed(RuleSet ruleSet) {
        ruleSet.setStatus(ReuiConstants.RULE_STATUS_UNMODIFIED);
    }

    /** 标记决策表已修改。 */
    public void tableModified(RuleTable table) {
        if (ReuiConstants.TABLE_STATUS_ADDED.equals(table.getStatus())) {
            return;
        }
        if (ReuiConstants.TABLE_STATUS_DELETED.equals(table.getStatus())) {
            throw new WcsException("RULE_TABLE_DELETED", "已删除的决策表不能修改");
        }
        table.setStatus(ReuiConstants.TABLE_STATUS_MODIFIED);
    }

    /** 标记决策表删除。 */
    public void tableRemoved(RuleTable table) {
        if (ReuiConstants.TABLE_STATUS_ADDED.equals(table.getStatus())) {
            table.setStatus(ReuiConstants.TABLE_STATUS_DELETED);
            return;
        }
        table.setStatus(ReuiConstants.TABLE_STATUS_DELETED);
    }
}
