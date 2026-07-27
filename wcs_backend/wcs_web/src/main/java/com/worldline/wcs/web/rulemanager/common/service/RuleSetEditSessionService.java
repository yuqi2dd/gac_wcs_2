package com.worldline.wcs.web.rulemanager.common.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.rulemanager.common.ReuiConstants;
import com.worldline.wcs.web.rulemanager.common.domain.RuleSet;
import com.worldline.wcs.web.rulemanager.common.dto.RuleSetTypeListItemDto;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import org.springframework.stereotype.Service;

/**
 * 规则编辑会话：用 Caffeine 替代旧 EHCache RULECACHE。
 * key = ruleType，value = 内存中的编辑版 RuleSet。
 *
 * <p>当前为进程内缓存：多实例部署时待审列表/草稿不共享，生产需单实例或后续外置 Redis。
 */
@Service
public class RuleSetEditSessionService {

    private final Cache<String, RuleSet> editCache = Caffeine.newBuilder()
            .expireAfterAccess(8, TimeUnit.HOURS)
            .maximumSize(200)
            .build();

    private final Map<String, String> editorByType = new ConcurrentHashMap<>();

    /** 放入或覆盖编辑会话。 */
    public void put(String ruleType, RuleSet ruleSet, String userId) {
        editCache.put(ruleType, ruleSet);
        editorByType.put(ruleType, userId);
    }

    /** 取编辑会话，不存在则返回 null。 */
    public RuleSet get(String ruleType) {
        return editCache.getIfPresent(ruleType);
    }

    /** 取编辑会话，不存在抛错。 */
    public RuleSet require(String ruleType) {
        RuleSet ruleSet = get(ruleType);
        if (ruleSet == null) {
            throw new WcsException("RULE_EDIT_SESSION_MISSING", "不存在该规则集的编辑版本，请先进入编辑：" + ruleType);
        }
        return ruleSet;
    }

    /** 当前编辑人。 */
    public String getEditor(String ruleType) {
        return editorByType.get(ruleType);
    }

    /** 清除编辑草稿。 */
    public void remove(String ruleType) {
        editCache.invalidate(ruleType);
        editorByType.remove(ruleType);
    }

    /** 若已有他人编辑会话则拒绝。 */
    public void assertNoForeignSession(String ruleType, String userId) {
        RuleSet existing = get(ruleType);
        if (existing == null) {
            return;
        }
        String editor = editorByType.get(ruleType);
        if (editor != null && !editor.equals(userId)) {
            throw new WcsException("RULE_EDIT_LOCKED", "已存在该规则集的编辑版本，请先放弃修改");
        }
    }

    /** 待审批列表：状态为已申请部署或已申请撤销部署。 */
    public List<RuleSetTypeListItemDto> listPendingApprove() {
        List<RuleSetTypeListItemDto> list = new ArrayList<>();
        for (Map.Entry<String, RuleSet> entry : editCache.asMap().entrySet()) {
            RuleSet ruleSet = entry.getValue();
            String status = ruleSet.getStatus();
            if (!ReuiConstants.RULE_STATUS_DEPLOY_APPLIED.equals(status)
                    && !ReuiConstants.RULE_STATUS_CANCEL_DEPLOY_APPLIED.equals(status)) {
                continue;
            }
            RuleSetTypeListItemDto item = new RuleSetTypeListItemDto();
            item.setSeq(entry.getKey());
            item.setRuleSetName(ruleSet.getRuleSetTypeInfo().getRuleSetName());
            item.setVersion(ruleSet.getRuleSetInfo() != null ? ruleSet.getRuleSetInfo().getSeq() : null);
            item.setDescription(ruleSet.getRuleSetTypeInfo().getDescription());
            item.setStatus(status);
            list.add(item);
        }
        return list;
    }
}
