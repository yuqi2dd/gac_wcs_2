package com.worldline.wcs.web.rulemanager.common.service;

import com.worldline.wcs.base.jpa.legacyframe.RMCondition;
import com.worldline.wcs.base.jpa.legacyframe.RMConditionDef;
import com.worldline.wcs.base.jpa.legacyframe.RMConditionDefRepository;
import com.worldline.wcs.base.jpa.legacyframe.RMConditionRepository;
import com.worldline.wcs.base.jpa.legacyframe.RMResult;
import com.worldline.wcs.base.jpa.legacyframe.RMResultRepository;
import com.worldline.wcs.base.jpa.legacyframe.RMRow;
import com.worldline.wcs.base.jpa.legacyframe.RMRowRepository;
import com.worldline.wcs.base.jpa.legacyframe.RMTable;
import com.worldline.wcs.base.jpa.legacyframe.RMTableRepository;
import com.worldline.wcs.base.jpa.legacyframe.RuleSetInfo;
import com.worldline.wcs.base.jpa.legacyframe.RuleSetInfoRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.rulemanager.common.ReuiConstants;
import com.worldline.wcs.web.rulemanager.common.domain.ConditionCell;
import com.worldline.wcs.web.rulemanager.common.domain.ConditionDef;
import com.worldline.wcs.web.rulemanager.common.domain.ResultCell;
import com.worldline.wcs.web.rulemanager.common.domain.ResultDef;
import com.worldline.wcs.web.rulemanager.common.domain.RuleAttribute;
import com.worldline.wcs.web.rulemanager.common.domain.RuleEntity;
import com.worldline.wcs.web.rulemanager.common.domain.RuleRow;
import com.worldline.wcs.web.rulemanager.common.domain.RuleSetContent;
import com.worldline.wcs.web.rulemanager.common.domain.RuleSetDef;
import com.worldline.wcs.web.rulemanager.common.domain.RuleTable;
import com.worldline.wcs.web.rulemanager.common.operator.OperatorRegistry;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 规则内容与 RM_* 表互转：db2content 供查询/编辑装载，content2Db 供审批落库。
 */
@Service
public class RuleSetContentService {

    private final RuleSetInfoRepository ruleSetInfoRepository;
    private final RuleSetDefService ruleSetDefService;
    private final RMTableRepository rmTableRepository;
    private final RMConditionDefRepository rmConditionDefRepository;
    private final RMRowRepository rmRowRepository;
    private final RMConditionRepository rmConditionRepository;
    private final RMResultRepository rmResultRepository;

    public RuleSetContentService(
            RuleSetInfoRepository ruleSetInfoRepository,
            RuleSetDefService ruleSetDefService,
            RMTableRepository rmTableRepository,
            RMConditionDefRepository rmConditionDefRepository,
            RMRowRepository rmRowRepository,
            RMConditionRepository rmConditionRepository,
            RMResultRepository rmResultRepository) {
        this.ruleSetInfoRepository = ruleSetInfoRepository;
        this.ruleSetDefService = ruleSetDefService;
        this.rmTableRepository = rmTableRepository;
        this.rmConditionDefRepository = rmConditionDefRepository;
        this.rmRowRepository = rmRowRepository;
        this.rmConditionRepository = rmConditionRepository;
        this.rmResultRepository = rmResultRepository;
    }

    /** 从数据库装载指定规则集版本的决策表内容。 */
    public RuleSetContent db2content(String ruleKey) {
        RuleSetInfo info = ruleSetInfoRepository
                .findById(ruleKey)
                .orElseThrow(() -> new WcsException("RULESET_NOT_FOUND", "规则集版本不存在：" + ruleKey));
        RuleSetDef def = ruleSetDefService.getRuleSetDef(info.getRuleSetType());

        Map<String, RuleAttribute> attributeMap = new HashMap<>();
        for (RuleEntity entity : def.getEntities()) {
            for (RuleAttribute attribute : entity.getAttributes()) {
                attributeMap.put(attribute.getAttr(), attribute);
            }
        }
        Map<String, ResultDef> resultDefMap = new HashMap<>();
        for (ResultDef resultDef : def.getResultDefs()) {
            resultDefMap.put(resultDef.getKey(), resultDef);
        }

        RuleSetContent content = new RuleSetContent();
        content.setTables(new LinkedHashMap<>());
        List<RMTable> tables = rmTableRepository.findByRuleSetInfo(ruleKey);
        for (RMTable rmTable : tables) {
            RuleTable table = new RuleTable();
            table.setKey(rmTable.getSeq());
            table.setName(rmTable.getTableName());
            table.setSeq(rmTable.getSortSeq());
            table.setStatus(ReuiConstants.TABLE_STATUS_UNMODIFIED);
            table.setConditionDefMap(new LinkedHashMap<>());
            table.setRowMap(new LinkedHashMap<>());
            content.getTables().put(table.getKey(), table);

            for (RMConditionDef rmDef : rmConditionDefRepository.findByTable(rmTable.getSeq())) {
                ConditionDef conditionDef = new ConditionDef();
                conditionDef.setKey(rmDef.getSeq());
                conditionDef.setSeq(rmDef.getSortSeq());
                conditionDef.setAttribute(attributeMap.get(rmDef.getAttributeKey()));
                table.getConditionDefMap().put(conditionDef.getKey(), conditionDef);
            }

            for (RMRow rmRow : rmRowRepository.findByTable(rmTable.getSeq())) {
                RuleRow row = new RuleRow();
                row.setKey(rmRow.getSeq());
                row.setSeq(rmRow.getSortSeq());
                row.setTable(table);
                row.setConditionCellMap(new LinkedHashMap<>());
                row.setResultCellMap(new LinkedHashMap<>());
                table.getRowMap().put(row.getKey(), row);

                for (RMResult rmResult : rmResultRepository.findByRow(rmRow.getSeq())) {
                    ResultDef resultDef = resultDefMap.get(rmResult.getKey());
                    if (resultDef == null) {
                        continue;
                    }
                    ResultCell resultCell = new ResultCell();
                    resultCell.setResultDef(resultDef);
                    resultCell.setValue(rmResult.getValue());
                    row.getResultCellMap().put(resultCell.getKey(), resultCell);
                }

                for (RMCondition rmCondition : rmConditionRepository.findByRow(rmRow.getSeq())) {
                    ConditionDef conditionDef = table.getConditionDefMap().get(rmCondition.getConditionDef());
                    if (conditionDef == null) {
                        continue;
                    }
                    ConditionCell cell = new ConditionCell();
                    cell.setConditionDef(conditionDef);
                    cell.setOperator(OperatorRegistry.resolve(rmCondition.getOperator()));
                    cell.setValue(rmCondition.getValue());
                    row.getConditionCellMap().put(cell.getKey(), cell);
                }
            }
        }
        return content;
    }

    /**
     * 将内存内容写入 RM_*（用于新生成的 RuleSetInfo 主键）。
     * 调用前应保证 ruleSetInfo.seq 已持久化。
     */
    @Transactional
    public void content2Db(RuleSetInfo ruleSetInfo, RuleSetContent content) {
        if (ruleSetInfo == null || ruleSetInfo.getSeq() == null) {
            throw new WcsException("RULESET_INFO_REQUIRED", "写入规则内容需要有效的规则集版本");
        }
        for (RuleTable table : content.getTables().values()) {
            if (ReuiConstants.TABLE_STATUS_DELETED.equals(table.getStatus())) {
                continue;
            }
            RMTable rmTable = new RMTable();
            rmTable.setRuleSetInfo(ruleSetInfo.getSeq());
            rmTable.setSortSeq(table.getSeq());
            rmTable.setTableName(table.getName());
            rmTable = rmTableRepository.saveAndFlush(rmTable);

            Map<String, RMConditionDef> defMap = new HashMap<>();
            for (ConditionDef conditionDef : table.getConditionDefMap().values()) {
                if (conditionDef.getAttribute() == null) {
                    continue;
                }
                RMConditionDef rmDef = new RMConditionDef();
                rmDef.setSortSeq(conditionDef.getSeq());
                rmDef.setAttributeKey(conditionDef.getAttribute().getAttr());
                rmDef.setEntityKey(conditionDef.getAttribute().getEntity().getAlias());
                rmDef.setTable(rmTable.getSeq());
                rmDef = rmConditionDefRepository.saveAndFlush(rmDef);
                defMap.put(conditionDef.getKey(), rmDef);
            }

            for (RuleRow row : table.getRowMap().values()) {
                if ("delete".equals(row.getStatusCode())) {
                    continue;
                }
                RMRow rmRow = new RMRow();
                rmRow.setSortSeq(row.getSeq());
                rmRow.setTable(rmTable.getSeq());
                rmRow = rmRowRepository.saveAndFlush(rmRow);

                for (ResultCell resultCell : row.getResultCellMap().values()) {
                    RMResult rmResult = new RMResult();
                    rmResult.setKey(resultCell.getKey());
                    rmResult.setValue(resultCell.getValue());
                    rmResult.setRow(rmRow.getSeq());
                    rmResultRepository.save(rmResult);
                }

                for (ConditionCell conditionCell : row.getConditionCellMap().values()) {
                    RMConditionDef rmDef = defMap.get(conditionCell.getKey());
                    if (rmDef == null || conditionCell.getOperator() == null) {
                        continue;
                    }
                    RMCondition rmCondition = new RMCondition();
                    rmCondition.setOperator(OperatorRegistry.toLegacyFqcn(conditionCell.getOperator()));
                    rmCondition.setValue(conditionCell.getValue());
                    rmCondition.setRow(rmRow.getSeq());
                    rmCondition.setConditionDef(rmDef.getSeq());
                    rmConditionRepository.save(rmCondition);
                }
            }
        }
    }
}
