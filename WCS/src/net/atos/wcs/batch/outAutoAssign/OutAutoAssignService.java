package net.atos.wcs.batch.outAutoAssign;

import net.atos.wcs.agent.command.OutsourceCommand;
import net.atos.wcs.contract.web.service.ContractSumHander;
import net.atos.wcs.entity.agent.AgentInfomation;
import net.atos.wcs.entity.agentcommission.AgentCommissionInfo;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.outAutoAssign.OutAutoAssignConf;
import net.atos.wcs.entity.outAutoAssign.OutAutoAssignLog;
import net.atos.wcs.entity.outAutoAssign.OutAutoAssignOca;
import net.atos.wcs.entity.outsource.OutsourceCase;
import net.atos.wcs.entity.outsource.OutsourceCaseHs;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCategory;

import net.atos.wcs.outsorc.OutsourceConstant;
import net.atos.wcs.outsorc.helper.OutSourceHelper;
import net.atos.wcs.rule.help.RuleExecuteHelper;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.runtime.TaskEngineFactory;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.springframework.util.CollectionUtils;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.DateUtils;

import java.math.BigDecimal;
import java.util.*;

/**
 * 自动派案服务类
 * 负责核心派案业务逻辑
 */
public class OutAutoAssignService {

    private static Logger logger = Logger.getLogger(OutAutoAssignService.class);
    private static final String OUT_AUTO_ASSIGN_CASE_COUNT_PARAM = "OUT_ASSIGN_CASE_CNT";
    private static final int OUT_AUTO_ASSIGN_ALL_CASE_COUNT = 9999999;

    // 缓存管理器
    private OutAutoAssignCacheManager cacheManager;

    // 外包自动派案标识，只处理非SME外包案件
    private boolean smeFlag = false;

    public OutAutoAssignService(OutAutoAssignCacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }


    /**
     * 获取外包自动派案-待派案列表
     *
     * @return
     */
    public List<?> getAutoAssignList() {
        int caseCountLimit = getOutAutoAssignCaseCountLimit();
        if (caseCountLimit <= 0) {
            logger.info("外包自动派案案件数量参数为0，跳过本次自动派案");
            return new ArrayList<Object>();
        }
        SQL sql = SQL.begin().sql("select o, t from CaseSumNew o, RuTask t where o.caseId=t.caseId ")
                .sql(" and t.caseId not in (select caseId from RuTask where taskCategoryId=? and closedTime is null)", TaskConstant.PRE_LITIGAT_CATEGORY)
                .sql(" and t.closedTime is null")
                .sql(" and o.smeFlag ='N' ")
                .sql(" and t.taskCategoryId=?", TaskConstant.PRE_OUTSOURCE_CATEGORY)
                .end();
        if (caseCountLimit >= OUT_AUTO_ASSIGN_ALL_CASE_COUNT) {
            return HibernateTemplateEx.getInstance().findByHQL(sql);
        }
        return HibernateTemplateEx.getInstance().findPartByHql(sql, 0, caseCountLimit);
    }

    private int getOutAutoAssignCaseCountLimit() {
        try {
            String countLimitStr = SysParamHandler.getInstance().getParamValueDbWithDefault(OUT_AUTO_ASSIGN_CASE_COUNT_PARAM,"0");
            if (StringUtils.isBlank(countLimitStr)) {
                return 0;
            }
            int caseCountLimit = Integer.parseInt(countLimitStr.trim());
            if (caseCountLimit < 0) {
                logger.warn("外包自动派案案件数量参数小于0，按默认值0处理: " + caseCountLimit);
                return 0;
            }
            return caseCountLimit;
        } catch (Exception e) {
            logger.warn("获取外包自动派案案件数量参数失败，使用默认值0", e);
            return 0;
        }
    }

    /**
     * 处理单个案件的派案逻辑
     */
    public boolean processAssignmentCase(Object obj, List<OutAutoAssignConf> confList,
                                         List<OutAutoAssignOca> ocaList) {
        Object[] object = (Object[]) obj;
        CaseSumNew caseSum = (CaseSumNew) object[0];
        RuTask task = (RuTask) object[1];
        String caseId = caseSum.getCaseId();
        Integer overdueDD = caseSum.getOverdueDD();

        OutAutoAssignConf matchedConf = null;
        OutAutoAssignOca selectedOca = null;
        Integer hitLevel = null;
        String hitDescription = null;
        String failReason = null;
        String taskCategoryId = null;
        String placType = null;
        Date dueDate = null;
        OutsourceCase outsourceCase = null;
        ContractSum contractSum = null;
        boolean assignResult = false;
        boolean cacheReserved = false;

        try {
            // 1. 根据逾期天数匹配适用规则
            matchedConf = findMatchedConf(confList, overdueDD);
            if (matchedConf == null) {
                logger.info("案件 " + caseId + " 逾期天数 " + overdueDD + " 不匹配任何规则，跳过派案");
                failReason = "逾期天数不匹配任何规则";
                return false;
            }

            dueDate = getDueDate(overdueDD, matchedConf);

            // 2. 检查派案频次要求
            if (!isAssign(matchedConf)) {
                logger.info("案件 " + caseId + " 今日不满足派案频次要求，跳过派案");
                failReason = "今日不满足派案频次要求";
                return false;
            }

            // 3. 获取历史外包记录
            List<OutsourceCaseHs> outsourceCaseHsList = getOutsourceCaseHistory(caseId);

            // 4. 获取可用的OCA机构列表，剔除上一次被外派过的机构
            List<OutAutoAssignOca> availableOcaList = getAvailableOcaList(ocaList, matchedConf, caseSum, outsourceCaseHsList);
            if (availableOcaList.isEmpty()) {
                logger.info("案件 " + caseId + " 可用OCA机构数为0，跳过派案");
                failReason = "可用OCA机构数为0";
                return false;
            }

            // 5. 执行规则计算，确定任务分类和外包方式
            taskCategoryId = RuleExecuteHelper.getInstance().calcOutDistCase(caseSum);
            if (!validateTaskCategory(taskCategoryId, caseId)) {
                failReason = "任务分类验证失败";
                return false;
            }

            placType = matchedConf.getPlacType();
            if (StringUtils.isBlank(placType)) {
                failReason = "外包方式验证失败";
                return false;
            }

            contractSum = ContractSumHander.getInstance().getContractSumByNo(caseSum.getContractNo());
            if (contractSum == null) {
                failReason = "未获取到合同信息";
                logger.error("案件 " + caseId + " 未获取到合同信息，跳过派案");
                return false;
            }

            // 6. 在同一临界区内完成“选机构 + 预占统计值”，保证多线程下案件量统计正确。
            synchronized (cacheManager) {
                OcaSelectionResult selectionResult = selectOptimalOca(availableOcaList, matchedConf, caseSum, taskCategoryId);
                if (selectionResult == null) {
                    failReason = "无法选择合适的OCA机构";
                    return false;
                }
                selectedOca = selectionResult.getSelectedOca();
                hitLevel = selectionResult.getHitLevel();
                hitDescription = selectionResult.getHitDescription();

                outsourceCase = prepareOutsourceCase(caseSum, selectedOca, taskCategoryId, task, placType, dueDate);
                setPlacAmount(outsourceCase, contractSum, placType);
                cacheManager.updateWeightConditionCache(selectedOca, outsourceCase, caseSum);
                cacheReserved = true;
            }

            // 7. 执行案件分配
            try {
                outsourceCase = executeAssignmentAndReturnCase(caseSum, task, contractSum, selectedOca, taskCategoryId, outsourceCase);
                assignResult = (outsourceCase != null);
            } catch (Exception e) {
                failReason = "派案执行异常: " + e.getMessage();
                logger.error("派案执行异常", e);
            }

        } finally {
            if (!assignResult && cacheReserved && selectedOca != null && outsourceCase != null) {
                synchronized (cacheManager) {
                    cacheManager.rollbackWeightConditionCache(selectedOca, outsourceCase, caseSum);
                }
            }
            // 8. 统一保存派案记录（无论成功还是失败都会执行）
            saveAssignmentLog(caseSum, selectedOca, matchedConf, taskCategoryId, placType, dueDate,
                    assignResult, failReason, outsourceCase, hitLevel, hitDescription);
        }

        if (assignResult) {
            logger.info("案件 " + caseId + " 成功分配给OCA机构: " + selectedOca.getId().getAgentId());

            // 通过缓存管理器缓存派案成功的案例
            String positionId = selectedOca.getId().getPositionId();
            cacheManager.addSuccessfulAssignment(positionId, outsourceCase);

        } else {
            logger.error("案件 " + caseId + " 分配失败，失败原因："+ failReason);
        }

        return assignResult;
    }

    /**
     * 根据逾期天数查找匹配的派案规则配置
     */
    private OutAutoAssignConf findMatchedConf(List<OutAutoAssignConf> confList, Integer overdueDD) {
        for (Object confObj : confList) {
            OutAutoAssignConf conf = (OutAutoAssignConf) confObj;
            if (overdueDD >= conf.getOverdueDdStart() && overdueDD <= conf.getOverdueDdEnd()) {
                return conf;
            }
        }
        return null;
    }

    /**
     * 获取案件的外包历史记录
     */
    @SuppressWarnings("unchecked")
    private List<OutsourceCaseHs> getOutsourceCaseHistory(String caseId) {
        return HibernateTemplateEx.getInstance().find(
                "select och from OutsourceCaseHs och, RuTask rt where och.taskId = rt.taskId and och.caseId = ? order by rt.createTime desc", caseId);
    }

    /**
     * 选择最优的OCA机构
     * 采用多级选择策略：
     * 第一级：按权重条件选择 - 默认派案量检查
     * 第二级：按被派次数筛选
     * 第三级：权重条件计算
     */
    private OcaSelectionResult selectOptimalOca(List<OutAutoAssignOca> availableOcaList,
                                                OutAutoAssignConf matchedConf, CaseSumNew caseSum, String taskCategoryId) {
        if (availableOcaList.size() == 1) {
            OutAutoAssignOca singleOca = availableOcaList.get(0);
            return new OcaSelectionResult(singleOca, 0,
                    "仅有一个可用机构，直接命中机构: " + singleOca.getId().getPositionId());
        }

        // 第一级：按权重条件选择 - 默认派案量检查
        OcaSelectionResult selectedByDefaultCount = checkDefaultCountDifference(
                availableOcaList, caseSum.getCaseId(), matchedConf.getWeightScope(), matchedConf.getWeightCondition());
        if (selectedByDefaultCount != null) {
            return selectedByDefaultCount;
        }

        // 第二级：按被派次数筛选
        OcaSelectionResult selectedByAssignmentCount = selectOcaByAssignmentCount(availableOcaList, caseSum.getCaseId());
        if (selectedByAssignmentCount != null) {
            return selectedByAssignmentCount;
        }

        // 第三级：权重条件计算
        return selectOcaByWeightCondition(matchedConf, availableOcaList, caseSum, taskCategoryId);
    }

    /**
     * 验证任务分类的有效性
     */
    private boolean validateTaskCategory(String taskCategoryId, String caseId) {
        if (StringUtils.isBlank(taskCategoryId) || !cacheManager.getTaskCategoryMap().containsKey(taskCategoryId) ||
                TaskConstant.PRE_OUTSOURCE_CATEGORY.equals(taskCategoryId)) {
            logger.error("案件 " + caseId + " 外包派案规则执行失败，taskCategoryId: " + taskCategoryId);
            return false;
        }
        return true;
    }

    /**
     * 根据规则的派案频次确定今天是否进行派案
     * 从当月1号开始计算，如频次=2，则1、3、5号自动派案；频次=5，则1、6、11号派案
     */
    private boolean isAssign(OutAutoAssignConf conf) {
        try {
            Calendar cal = Calendar.getInstance();
            int currentDay = cal.get(Calendar.DAY_OF_MONTH);
            int frequency = conf.getAssignFrequency();

            if (frequency <= 0) {
                return false;
            }

            // 1号总是派案
            if (currentDay == 1) {
                return true;
            }

            // 计算当前日期是否在派案日期序列中
            int dayDiff = currentDay - 1;
            return dayDiff % frequency == 0;

        } catch (Exception e) {
            logger.error("计算派案频次时发生错误", e);
            return false;
        }
    }

    /**
     * 获取可用的OCA机构列表，剔除上一次被外派过的机构
     */
    private List<OutAutoAssignOca> getAvailableOcaList(List<OutAutoAssignOca> ocaList, OutAutoAssignConf conf,
                                                       CaseSumNew caseSum, List<OutsourceCaseHs> outsourceCaseHsList) {
        List<OutAutoAssignOca> availableOcaList = new ArrayList<OutAutoAssignOca>();

        // 获取该规则关联的所有OCA机构
        for (OutAutoAssignOca ocaObj : ocaList) {
            if (ocaObj.getId().getRuleId().equals(conf.getId())) {
                availableOcaList.add(ocaObj);
            }
        }

        // 剔除上一次被外派过的机构
        if (outsourceCaseHsList != null && outsourceCaseHsList.size() > 0) {
            String lastAssignedPositionId = outsourceCaseHsList.get(0).getPositionId();
            Iterator<OutAutoAssignOca> iterator = availableOcaList.iterator();
            while (iterator.hasNext()) {
                OutAutoAssignOca oca = iterator.next();
                if (oca.getId().getPositionId().equals(lastAssignedPositionId)) {
                    iterator.remove();
                    break;
                }
            }
        }

        return availableOcaList;
    }

    /**
     * 按照最小被派次数比例筛选OCA机构
     * 如果"最少次数/最多次数 < 阈值"，则返回最少次数的机构
     */
    private OcaSelectionResult selectOcaByAssignmentCount(List<OutAutoAssignOca> availableOcaList, String caseId) {
        if (CollectionUtils.isEmpty(availableOcaList)) {
            return null;
        }

        // 获取被派次数比值阈值参数，默认0.5
        double threshold = getAssignmentCountRatioThreshold();

        // 统计各机构的派案次数
        Map<String, Integer> assignmentCountMap = getAssignmentCountMap(availableOcaList, caseId);

        // 计算最少次数和最多次数
        int minCount = Collections.min(assignmentCountMap.values());
        int maxCount = Collections.max(assignmentCountMap.values());

        // 如果比例小于阈值，选择最少次数的机构
        if (maxCount > 0 && (double) minCount / maxCount < threshold) {
            // 返回最少次数的任意一个机构即可
            for (OutAutoAssignOca oca : availableOcaList) {
                String positionId = oca.getId().getPositionId();
                if (assignmentCountMap.get(positionId) == minCount) {
                    logger.info("案件 " + caseId + " 按被派次数筛选，返回最少次数的机构: " + positionId + 
                               " (最少次数: " + minCount + ", 最多次数: " + maxCount + ", 比值: " + 
                               String.format("%.3f", (double) minCount / maxCount) + ", 阈值: " + threshold + ")");
                    String hitDescription = "按被派次数筛选命中，最少次数机构: " + positionId +
                            " (最少次数: " + minCount + ", 最多次数: " + maxCount + ", 比值: " +
                            String.format("%.3f", (double) minCount / maxCount) + ", 阈值: " + threshold + ")";
                    return new OcaSelectionResult(oca, 2, hitDescription);
                }
            }
        }

        return null;
    }

    /**
     * 获取各机构的派案次数统计
     */
    private Map<String, Integer> getAssignmentCountMap(List<OutAutoAssignOca> availableOcaList, String caseId) {
        // 构建查询SQL
        final SqlBuilder sql = SQL.begin()
                .sql("SELECT POSITION_ID, COUNT(1) as ASSIGN_COUNT FROM PM_OUTSOURCE_CASE_HS WHERE CASE_ID = ? ", caseId)
                .sql("AND POSITION_ID IN (");

        for (int i = 0; i < availableOcaList.size(); i++) {
            if (i > 0) {
                sql.sql(", ");
            }
            sql.sql("?", availableOcaList.get(i).getId().getPositionId());
        }
        sql.sql(") GROUP BY POSITION_ID");

        List<?> countResults = JdbcTemplateEx.getInstance().find(sql.end());

        // 构建派案次数映射表
        Map<String, Integer> assignmentCountMap = new HashMap<String, Integer>();

        // 初始化所有可用机构的计数为0
        for (OutAutoAssignOca oca : availableOcaList) {
            assignmentCountMap.put(oca.getId().getPositionId(), 0);
        }

        // 从查询结果中更新实际的派案次数
        for (Object result : countResults) {
            @SuppressWarnings("unchecked")
            Map<String, Object> row = (Map<String, Object>) result;
            String positionId = (String) row.get("POSITION_ID");
            Object countObj = row.get("ASSIGN_COUNT");
            Integer count = countObj != null ? ((Number) countObj).intValue() : 0;
            assignmentCountMap.put(positionId, count);
        }

        return assignmentCountMap;
    }

    /**
     * 第三级：根据权重条件计算选择最优的OCA机构
     * 计算权重比值：满足权重条件的案件总数(或总金额)/权重，比值越小说明越需要案件投入
     */
    private OcaSelectionResult selectOcaByWeightCondition(OutAutoAssignConf matchedConf, List<OutAutoAssignOca> availableOcaList, CaseSumNew caseSum, String taskCategoryId) {
        String weightCondition = matchedConf.getWeightCondition();
        String weightScope = matchedConf.getWeightScope();
        Map<String, ? extends Number> conditionCountMap = cacheManager.getConditionCountMap(weightCondition, weightScope);

        if (conditionCountMap == null) {
            logger.warn("案件 " + caseSum.getCaseId() + " 无法获取权重条件统计数据，返回第一个可用机构");
            OutAutoAssignOca fallbackOca = availableOcaList.get(0);
            return new OcaSelectionResult(fallbackOca, 3, "权重条件统计数据为空，回退选择首个机构: " + fallbackOca.getId().getPositionId());
        }

        OutAutoAssignOca selectedOca = null;
        double minRatio = Double.MAX_VALUE;

        logger.info("案件 " + caseSum.getCaseId() + " 开始权重条件计算选择，权重条件: " + weightCondition + ", 权重口径: " + weightScope);

        for (OutAutoAssignOca oca : availableOcaList) {
            String positionId = oca.getId().getPositionId();
            String ruleId = oca.getId().getRuleId();
            Number conditionValue = getConditionValue(weightCondition, positionId, ruleId, conditionCountMap, caseSum, taskCategoryId);
            Integer weight = oca.getWeight();

            if (weight != null && weight > 0) {
                double ratio = (conditionValue != null ? conditionValue.doubleValue() : 0.0) / weight.doubleValue();
                logger.debug("机构 " + positionId + " - 权重条件值: " + 
                           (conditionValue != null ? conditionValue.doubleValue() : 0.0) + 
                           ", 权重: " + weight + ", 比值: " + String.format("%.3f", ratio));
                
                if (ratio < minRatio) {
                    minRatio = ratio;
                    selectedOca = oca;
                }
            }
        }

        if (selectedOca != null) {
            logger.info("案件 " + caseSum.getCaseId() + " 权重条件计算选择机构: " + selectedOca.getId().getPositionId() + 
                       " (最小权重比值: " + String.format("%.3f", minRatio) + ")");
            String hitDescription = "权重条件计算命中机构: " + selectedOca.getId().getPositionId() +
                    " (最小权重比值: " + String.format("%.3f", minRatio) + ")";
            return new OcaSelectionResult(selectedOca, 3, hitDescription);
        }

        return null;
    }

    /**
     * 检查默认统计值/权重比值差异
     * OUTSRC_AMT按金额/权重计算，其余按案件量/权重计算
     * 如果最大与最小比值差异超过阈值，返回比值最小的机构
     * 否则返回null，继续执行权重选择逻辑
     */
    private OcaSelectionResult checkDefaultCountDifference(List<OutAutoAssignOca> availableOcaList, String caseId,
                                                           String weightScope, String weightCondition) {
        try {
            // 获取默认派案量差异阈值参数，默认0.05（5%）
            double threshold = getDefaultCountDiffThreshold();
            boolean isAmountCondition = "OUTSRC_AMT".equals(weightCondition);
            Map<String, Integer> defaultCountMap = isAmountCondition ? null : cacheManager.getDefaultCountMap(weightScope);
            Map<String, BigDecimal> defaultAmountMap = isAmountCondition ? cacheManager.getDefaultAmountMap(weightScope) : null;

            double minRatio = Double.MAX_VALUE;
            double maxRatio = Double.MIN_VALUE;
            OutAutoAssignOca minRatioOca = null;

            // 统计各机构的默认统计值/权重比值
            for (OutAutoAssignOca oca : availableOcaList) {
                String positionId = oca.getId().getPositionId();
                String ruleId = oca.getId().getRuleId();
                String defaultKey = positionId + "_" + ruleId;

                double metricValue;
                if (isAmountCondition) {
                    BigDecimal amount = defaultAmountMap != null ? defaultAmountMap.get(defaultKey) : null;
                    metricValue = amount != null ? amount.doubleValue() : 0.0;
                } else {
                    Integer count = defaultCountMap != null ? defaultCountMap.get(defaultKey) : null;
                    metricValue = count != null ? count.doubleValue() : 0.0;
                }
                // 计算默认统计值/权重比值
                double ratio = metricValue / oca.getWeight();

                if (ratio < minRatio) {
                    minRatio = ratio;
                    minRatioOca = oca;
                }
                if (ratio > maxRatio) {
                    maxRatio = ratio;
                }

                logger.debug("机构 " + positionId + " - " + (isAmountCondition ? "外包金额" : "案件量") + ": " +
                        String.format("%.2f", metricValue) + ", 权重: " + oca.getWeight() +
                        ", 比值: " + String.format("%.3f", ratio));
            }

            // 计算差异百分比
            double differencePercentage = 0.0;
            if (maxRatio > 0) {
                differencePercentage = (maxRatio - minRatio) / maxRatio;
            }

            String metricName = isAmountCondition ? "金额" : "案件量";
            logger.info("案件 " + caseId + " " + metricName + "/权重比值统计 - 最小比值: " + String.format("%.3f", minRatio) +
                    ", 最大比值: " + String.format("%.3f", maxRatio) + ", 差异百分比: " + String.format("%.2f%%", differencePercentage * 100) +
                    ", 阈值: " + String.format("%.2f%%", threshold * 100));

            // 如果差异超过阈值，直接返回比值最小的机构
            if (differencePercentage > threshold) {
                logger.info("案件 " + caseId + " " + metricName + "/权重比值差异超过" + String.format("%.0f%%", threshold * 100) + "，直接选择比值最小的机构: " + minRatioOca.getId().getPositionId() +
                        " (比值: " + String.format("%.3f", minRatio) + ")");
                String hitDescription = metricName + "/权重比值差异超过" + String.format("%.0f%%", threshold * 100) +
                        "，命中机构: " + minRatioOca.getId().getPositionId() +
                        " (比值: " + String.format("%.3f", minRatio) + ")";
                return new OcaSelectionResult(minRatioOca, 1, hitDescription);
            }

            logger.info("案件 " + caseId + " " + metricName + "/权重比值差异在" + String.format("%.0f%%", threshold * 100) + "以内，继续按被派次数筛选");
            return null; // 继续执行下一级选择逻辑

        } catch (Exception e) {
            logger.error("检查默认统计值/权重比值差异时发生错误", e);
            return null; // 出错时继续执行下一级选择逻辑
        }
    }

    /**
     * 获取权重条件对应的数值
     */
    private Number getConditionValue(String weightCondition, String positionId, String ruleId,
                                     Map<String, ? extends Number> conditionCountMap, CaseSumNew caseSum, String taskCategoryId) {
        String key = null;

        if ("HAND_TYPE".equals(weightCondition)) {
            TaskCategory newTaskCategory = cacheManager.getTaskCategoryMap().get(taskCategoryId);
            String hand = newTaskCategory.getHand();
            key = positionId + "_" + ruleId + "_HAND_" + (hand != null ? hand : "");
        } else if ("RISK_LEVEL".equals(weightCondition)) {
            // 使用案件的风险等级
            String riskLevel = caseSum.getM2RiskLevel();
            key = positionId + "_" + ruleId + "_M2_" + (riskLevel != null ? riskLevel : "");
        } else if ("OUTSRC_CNT".equals(weightCondition) || "OUTSRC_AMT".equals(weightCondition)) {
            // 使用逾期阶段
            Integer overdueDD = caseSum.getOverdueDD();
            int overdueStage = (overdueDD == null || overdueDD == 0) ? 1 : (int) Math.ceil(overdueDD / 30.0);
            if ("OUTSRC_CNT".equals(weightCondition)) {
                key = positionId + "_" + ruleId + "_OVERDUE_STAGE_COUNT_" + overdueStage;
            } else {
                key = positionId + "_" + ruleId + "_OVERDUE_STAGE_SUM_" + overdueStage;
            }
        } else {
            key = positionId + "_" + ruleId;
        }

        return conditionCountMap.get(key);
    }

    /**
     * 执行案件派案，返回创建的OutsourceCase对象（如果成功）
     */
    private OutsourceCase executeAssignmentAndReturnCase(final CaseSumNew caseSum, final RuTask oldTask,
                                                         final ContractSum contractSum, OutAutoAssignOca selectedOca,
                                                         final String taskCategoryId, final OutsourceCase outsourceCase) {
        try {
            final String positionId = selectedOca.getId().getPositionId();

            // 处理非SME外包特殊逻辑
            if (!smeFlag) {
                OutsourceCommand.processSmeOutsourceLogic(outsourceCase);
            }

            //事务保护
            HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
                public Object doInHibernate(Session session) throws HibernateException {
                    // 执行任务转移
                    RuTask newTask = performTaskTransfer(oldTask, taskCategoryId, positionId);
                    // 更新相关实体信息并保存
                    updateAndSaveEntities(session, contractSum, caseSum, outsourceCase, newTask.getTaskId());
                    return null;
                }
            });

            return outsourceCase;
        } catch (Exception e) {
            logger.error("执行案件分配时发生错误 - 案件ID: " + caseSum.getCaseId() +
                    ", 机构: " + selectedOca.getId().getAgentId(), e);
            return null;
        }
    }

    /**
     * 根据案件逾期天数计算退案日期
     * 逾期≤180天派案1个月，逾期>180天派案3个月
     */
    private Date getDueDate(Integer overdueDD, OutAutoAssignConf matchedConf) {
        if (matchedConf.getReturnDate() != null) {
            return matchedConf.getReturnDate();
        }

        Calendar cal = Calendar.getInstance();
        if (overdueDD <= 180) {
            cal.add(Calendar.MONTH, 1);
        } else {
            cal.add(Calendar.MONTH, 3);
        }
        return cal.getTime();
    }

    /**
     * 准备外包案件基本信息
     */
    private OutsourceCase prepareOutsourceCase(CaseSumNew caseSum, OutAutoAssignOca selectedOca,
                                               String taskCategoryId, RuTask oldTask, String placType, Date dueDate) {
        OutsourceCase outsourceCase = OutSourceHelper.getInstance().getOutsourceCaseByContractNo(caseSum.getContractNo());
        if (outsourceCase == null) {
            outsourceCase = new OutsourceCase();
        }

        // 设置基本信息
        outsourceCase.setCaseId(caseSum.getCaseId());
        outsourceCase.setContractNo(caseSum.getContractNo());
        outsourceCase.setDueDate(dueDate);

        TaskCategory newTaskCategory = cacheManager.getTaskCategoryMap().get(taskCategoryId);
        outsourceCase.setHand(newTaskCategory.getHand());

        if (outsourceCase.getOutsourceTimes() == null) {
            outsourceCase.setOutsourceTimes(0);
        }

        // 设置派案相关信息
        outsourceCase.setStatus(OutsourceConstant.OUTSOURCE_STATUS_ASSIGNING);
        outsourceCase.setTaskCategoryId(taskCategoryId);
        outsourceCase.setOperatePosition("SYSTEM");
        outsourceCase.setOperator("SYSTEM");
        outsourceCase.setPositionId(selectedOca.getId().getPositionId());
        outsourceCase.setAgentCode(selectedOca.getId().getAgentId());
        outsourceCase.setPlacType(placType);
        outsourceCase.setPlacDate(DateUtils.getBusinessDate("0001"));
        outsourceCase.setAssignOverdueDD(caseSum.getOverdueDD());
        outsourceCase.setSysPlacDate(DateUtils.getSysDate());
        outsourceCase.setAssignPerson("SYSTEM");
        
        // 设置派案时M2风险等级
        outsourceCase.setAssignM2RiskLevel(caseSum.getM2RiskLevel());

        return outsourceCase;
    }

    /**
     * 执行任务转移
     */
    private RuTask performTaskTransfer(RuTask oldTask, String taskCategoryId, String positionId) {
        TaskCategory newTaskCategory = cacheManager.getTaskCategoryMap().get(taskCategoryId);
        TaskCategory fromTaskCategory = cacheManager.getTaskCategoryMap().get(oldTask.getTaskCategoryId());
        RuTask newTask = TaskEngineFactory.transferCase(oldTask, newTaskCategory, fromTaskCategory, "SYSTEM", positionId, null,
                oldTask.getLastUpdateTime(), oldTask.getFollowUpPs());
        return newTask;
    }

    /**
     * 更新相关实体信息并保存到数据库
     */
    private void updateAndSaveEntities(Session session, ContractSum contractSum, CaseSumNew caseSum,
                                       OutsourceCase outsourceCase, String newTaskId) {
        final String lastHand = outsourceCase.getHand();

        // 更新lastHand信息
        contractSum.setLastHand(lastHand);
        outsourceCase.setTaskId(newTaskId);

        // 创建代理佣金信息
        AgentCommissionInfo agentCommissionInfo = createAgentCommissionInfo(outsourceCase);

        // 保存所有实体
        HibernateTemplateEx hibernateTemplate = HibernateTemplateEx.getInstance();

        hibernateTemplate.update(contractSum);

        // caseSum 是在主线程的 Session 中加载的，其延迟加载的关联代理(myCase/bpMain/contract)
        // 仍绑定在那个尚未关闭的 Session 上。若直接 update(caseSum)，Hibernate 会尝试将这些代理
        // 关联到当前事务的 Session，从而抛出
        // "illegally attempted to associate a proxy with two open Sessions"。
        // 因此在当前事务 Session 中按主键重新加载，再修改其字段，依靠脏检查随事务提交刷库。
        CaseSumNew managedCaseSum = (CaseSumNew) session.get(CaseSumNew.class, caseSum.getCaseId());
        if (managedCaseSum != null) {
            managedCaseSum.setLastHand(lastHand);
        } else {
            caseSum.setLastHand(lastHand);
            hibernateTemplate.update(caseSum);
        }

        hibernateTemplate.saveOrUpdate(outsourceCase);
        hibernateTemplate.save(agentCommissionInfo);
    }

    /**
     * 根据委案类型设置委案金额
     */
    private void setPlacAmount(OutsourceCase outCase, ContractSum contractSum, String placType) {
        BigDecimal etAmt = OutSourceHelper.getInstance().getCasePlacAmount(contractSum);
        outCase.setAssignEtAmt(etAmt);
        if (OutsourceConstant.PLAC_TYPE_O.equals(placType)) {
            outCase.setPlacAmount(contractSum.getTotalOdAmt());
        } else if (OutsourceConstant.PLAC_TYPE_A.equals(placType) ||
                OutsourceConstant.PLAC_TYPE_C.equals(placType)) {
            outCase.setPlacAmount(etAmt != null ? etAmt : BigDecimal.ZERO);
        } else {
            outCase.setPlacAmount(null);
        }
    }

    /**
     * 创建代理佣金信息
     */
    private AgentCommissionInfo createAgentCommissionInfo(OutsourceCase outsourceCase) {
        AgentCommissionInfo agentCommissionInfo = new AgentCommissionInfo();
        agentCommissionInfo.setTaskCategoryId(outsourceCase.getTaskCategoryId());
        agentCommissionInfo.setAgentCode(outsourceCase.getAgentCode());
        agentCommissionInfo.setAssignOverdueDD(outsourceCase.getAssignOverdueDD());
        agentCommissionInfo.setAssignPerson(outsourceCase.getAssignPerson());
        agentCommissionInfo.setCaseId(outsourceCase.getCaseId());
        agentCommissionInfo.setContractNo(outsourceCase.getContractNo());
        agentCommissionInfo.setPlacDate(outsourceCase.getPlacDate());
        agentCommissionInfo.setPlacType(outsourceCase.getPlacType());
        agentCommissionInfo.setPositionId(outsourceCase.getPositionId());
        agentCommissionInfo.setTaskId(outsourceCase.getTaskId());
        agentCommissionInfo.setPlacAmount(outsourceCase.getPlacAmount());
        return agentCommissionInfo;
    }

    /**
     * 保存派案记录
     */
    private void saveAssignmentLog(CaseSumNew caseSum, OutAutoAssignOca selectedOca,
                                   OutAutoAssignConf matchedConf, String taskCategoryId,
                                   String placType, Date dueDate, boolean isSuccess, String failReason,
                                   OutsourceCase outsourceCase, Integer hitLevel, String hitDescription) {
        try {
            OutAutoAssignLog log = new OutAutoAssignLog();

            // 设置基本信息
            log.setCaseId(caseSum.getCaseId());
            log.setContractNo(caseSum.getContractNo());

            // 设置规则信息
            if (matchedConf != null) {
                log.setRuleId(matchedConf.getId());
            }

            log.setTaskCategoryId(taskCategoryId);
            log.setPlacType(placType);
            log.setOverdueDD(caseSum.getOverdueDD());

            // 设置OCA机构信息
            if (selectedOca != null) {
                log.setPositionId(selectedOca.getId().getPositionId());
                log.setAgentId(selectedOca.getId().getAgentId());

                // 获取OCA公司名称
                AgentInfomation agentInfo = cacheManager.getAgentInfomationMap().get(selectedOca.getId().getPositionId());
                if (agentInfo != null) {
                    log.setAgentName(agentInfo.getAgentName());
                }
            } else {
                log.setPositionId(null);
                log.setAgentId(null);
                log.setAgentName(null);
            }

            // 设置手别信息
            if (outsourceCase !=null) {
                log.setHand(outsourceCase.getHand());
            }

            // 查询并设置申请件编号（PROPOSAL_NBR）
            if (caseSum.getContractId() != null) {
                try {
                    // 通过contract_id查询contract表获取PROPOSAL_NBR
                    SQL proposalSql = SQL.begin()
                            .sql("SELECT PROPOSAL_NBR FROM CONTRACT WHERE CONTRACT_ID = ?", caseSum.getContractId())
                            .end();
                    List<?> proposalResult = JdbcTemplateEx.getInstance().find(proposalSql);
                    if (proposalResult != null && proposalResult.size() > 0) {
                        Map<?, ?> resultMap = (Map<?, ?>) proposalResult.get(0);
                        String proposalNbr = (String) resultMap.get("PROPOSAL_NBR");
                        if (StringUtils.isNotBlank(proposalNbr)) {
                            log.setProposalNbr(proposalNbr);
                        }
                    }
                } catch (Exception e) {
                    logger.warn("查询申请件编号失败 - contract_id: " + caseSum.getContractId(), e);
                }
            }

            // 设置省份（从caseSum获取）
            log.setStateNme(caseSum.getStateNme());
            log.setHitLevel(hitLevel);
            log.setRemark(truncateByGbk(hitDescription, 500));

            // 设置派案结果
            log.setIsSuccess(isSuccess ? "1" : "0");
            log.setFailReason(truncateByGbk(failReason, 500));
            log.setDueDate(dueDate);
            log.setAssignPerson("SYSTEM");
            log.setAssignDate(DateUtils.getBusinessDate("0001"));

            // 设置审计字段
            Date currentTime = DateUtils.getSysDate();
            log.setCreateBy("SYSTEM");
            log.setCreateTime(currentTime);
            log.setUpdateBy("SYSTEM");
            log.setUpdateTime(currentTime);

            // 如果派案成功且提供了OutsourceCase对象，直接使用其委案金额
            if (isSuccess && outsourceCase != null) {
                log.setPlacAmount(outsourceCase.getPlacAmount());
            }

            // 保存记录
            HibernateTemplateEx.getInstance().save(log);

            logger.debug("派案记录保存成功 - 案件ID: " + caseSum.getCaseId() +
                    ", 机构: " + (selectedOca != null ? selectedOca.getId().getAgentId() : "无") +
                    ", 结果: " + (isSuccess ? "成功" : "失败"));

        } catch (Exception e) {
            logger.error("保存派案记录时发生错误 - 案件ID: " + caseSum.getCaseId() +
                    ", 机构: " + (selectedOca != null ? selectedOca.getId().getAgentId() : "无"), e);
        }
    }

    /**
     * 获取默认派案量差异阈值参数
     * @return 阈值，默认0.05（5%）
     */
    private double getDefaultCountDiffThreshold() {
        final String PARAM_KEY = "DEF_CNT_DIFF_THRES"; 
        try {
            String thresholdStr = SysParamHandler.getInstance().getParamValue(PARAM_KEY);
            if (StringUtils.isNotBlank(thresholdStr)) {
                return Double.parseDouble(thresholdStr);
            }
        } catch (Exception e) {
            logger.warn("获取默认派案量差异阈值参数失败，使用默认值0.05", e);
        }
        return 0.05; // 默认5%
    }

    /**
     * 获取被派次数比值阈值参数
     * @return 阈值，默认0.5
     */
    private double getAssignmentCountRatioThreshold() {
        final String PARAM_KEY = "ASSIGN_CNT_RATIO_TH"; 
        try {
            String thresholdStr = SysParamHandler.getInstance().getParamValue(PARAM_KEY);
            if (StringUtils.isNotBlank(thresholdStr)) {
                return Double.parseDouble(thresholdStr);
            }
        } catch (Exception e) {
            logger.warn("获取被派次数比值阈值参数失败，使用默认值0.5", e);
        }
        return 0.5; // 默认0.5
    }

    private String truncateByGbk(String text, int maxBytes) throws Exception {
        if (text == null) {
            return null;
        }
        String truncated = text;
        while (truncated.getBytes("GBK").length > maxBytes && truncated.length() > 0) {
            truncated = truncated.substring(0, truncated.length() - 1);
        }
        return truncated;
    }

    private static class OcaSelectionResult {
        private final OutAutoAssignOca selectedOca;
        private final Integer hitLevel;
        private final String hitDescription;

        private OcaSelectionResult(OutAutoAssignOca selectedOca, Integer hitLevel, String hitDescription) {
            this.selectedOca = selectedOca;
            this.hitLevel = hitLevel;
            this.hitDescription = hitDescription;
        }

        private OutAutoAssignOca getSelectedOca() {
            return selectedOca;
        }

        private Integer getHitLevel() {
            return hitLevel;
        }

        private String getHitDescription() {
            return hitDescription;
        }
    }

}
