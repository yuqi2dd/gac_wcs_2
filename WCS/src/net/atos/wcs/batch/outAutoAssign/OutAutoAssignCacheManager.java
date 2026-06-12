package net.atos.wcs.batch.outAutoAssign;

import net.atos.wcs.entity.agent.AgentInfomation;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.outAutoAssign.OutAutoAssignOca;
import net.atos.wcs.entity.outsource.OutsourceCase;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.task.TaskConstant;
import org.apache.log4j.Logger;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.DateUtils;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 自动派案缓存管理器
 * 负责管理各种统计数据缓存，提高查询性能
 */
public class OutAutoAssignCacheManager {

    private static Logger logger = Logger.getLogger(OutAutoAssignCacheManager.class);

    // 基础数据缓存
    private Map<String, TaskCategory> taskCategoryMap = new HashMap<String, TaskCategory>();
    private Map<String, AgentInfomation> agentInfomationMap = new HashMap<String, AgentInfomation>();

    // 权重条件统计数据缓存 - 按权重口径分别维护
    // 当月统计缓存
    private Map<String, Integer> monthlyHandTypeCountMap = new HashMap<String, Integer>();
    private Map<String, Integer> monthlyRiskLevelCountMap = new HashMap<String, Integer>();
    private Map<String, Integer> monthlyOutsrcCntCountMap = new HashMap<String, Integer>();
    private Map<String, BigDecimal> monthlyOutsrcAmtCountMap = new HashMap<String, BigDecimal>();
    private Map<String, Integer> monthlyDefaultCountMap = new HashMap<String, Integer>();
    private Map<String, BigDecimal> monthlyDefaultAmountMap = new HashMap<String, BigDecimal>();
    
    // 当日统计缓存
    private Map<String, Integer> dailyHandTypeCountMap = new HashMap<String, Integer>();
    private Map<String, Integer> dailyRiskLevelCountMap = new HashMap<String, Integer>();
    private Map<String, Integer> dailyOutsrcCntCountMap = new HashMap<String, Integer>();
    private Map<String, BigDecimal> dailyOutsrcAmtCountMap = new HashMap<String, BigDecimal>();
    private Map<String, Integer> dailyDefaultCountMap = new HashMap<String, Integer>();
    private Map<String, BigDecimal> dailyDefaultAmountMap = new HashMap<String, BigDecimal>();

    // 派案成功的案例缓存（按positionId分组）
    private Map<String, List<OutsourceCase>> successfulAssignments = new HashMap<String, List<OutsourceCase>>();

    // 单例实例
    private static OutAutoAssignCacheManager instance;

    private OutAutoAssignCacheManager() {
    }

    public static synchronized OutAutoAssignCacheManager getInstance() {
        if (instance == null) {
            instance = new OutAutoAssignCacheManager();
        }
        return instance;
    }

    /**
     * 初始化所有缓存数据
     */
    public void initializeAllCaches() {
        logger.info("开始初始化基础数据和权重统计缓存");
        clearAllCaches();
        initializeBaseMaps();
        initializeStatisticsCaches();
        logger.info("权重统计缓存预加载完成");
    }

    /**
     * 初始化基础数据映射表（任务分类和代理机构信息）
     */
    private void initializeBaseMaps() {
        // 查询外包任务队列列表
        @SuppressWarnings("unchecked")
        List<TaskCategory> ouTaskCategoryList = HibernateTemplateEx.getInstance().find(
                "from TaskCategory tc where tc.caseTypeId=?", TaskConstant.CASE_TYPE_OUTSRC);

        // 查询外包公司列表
        @SuppressWarnings("unchecked")
        List<AgentInfomation> agentInfomationList = HibernateTemplateEx.getInstance().find(
                "from AgentInfomation ai");

        // 转换成map，提高查询效率
        for (TaskCategory tc : ouTaskCategoryList) {
            taskCategoryMap.put(tc.getTaskCategoryId(), tc);
        }

        for (AgentInfomation agentInfomation : agentInfomationList) {
            agentInfomationMap.put(agentInfomation.getPositionId(), agentInfomation);
        }

        logger.info("基础数据初始化完成，开始预加载权重统计缓存");
    }

    /**
     * 初始化所有统计数据缓存
     * 同时初始化当月和当日的权重口径统计数据，因为不同规则可能使用不同口径
     */
    private void initializeStatisticsCaches() {
        logger.info("开始初始化统计数据缓存（当月和当日权重口径）...");
        
        // 初始化当月统计数据
        initializeMonthlyStatistics();

        // 初始化当日统计数据
        initializeDailyStatistics();

        logger.info("统计数据缓存初始化完成");

    }
    
    /**
     * 初始化当月统计数据
     */
    private void initializeMonthlyStatistics() {
        logger.info("初始化当月统计数据缓存...");
        
        // 初始化当月手别统计
        populatePositionBasedCountMap(buildMonthlyHandTypeCountSQL(), monthlyHandTypeCountMap);
        logger.info("当月手别统计数据已加载: " + monthlyHandTypeCountMap.size() + " 条记录");
        
        // 初始化当月风险等级统计
        populatePositionBasedCountMap(buildMonthlyRiskLevelCountSQL(), monthlyRiskLevelCountMap);
        logger.info("当月风险等级统计数据已加载: " + monthlyRiskLevelCountMap.size() + " 条记录");
        
        // 初始化当月外包数量统计
        populatePositionBasedCountMap(buildMonthlyOverdueStageCountSQL(), monthlyOutsrcCntCountMap);
        logger.info("当月外包数量统计数据已加载: " + monthlyOutsrcCntCountMap.size() + " 条记录");
        
        // 初始化当月外包金额统计
        populateOverdueStageAmountCountMap(buildMonthlyOverdueStageSumSQL(), monthlyOutsrcAmtCountMap);
        logger.info("当月外包金额统计数据已加载: " + monthlyOutsrcAmtCountMap.size() + " 条记录");
        
        // 初始化当月默认统计
        populatePositionBasedCountMap(buildMonthlyDefaultCountSQL(), monthlyDefaultCountMap);
        logger.info("当月默认统计数据已加载: " + monthlyDefaultCountMap.size() + " 条记录");
        populateDefaultAmountCountMap(buildMonthlyDefaultAmountSQL(), monthlyDefaultAmountMap);
        logger.info("当月默认金额统计数据已加载: " + monthlyDefaultAmountMap.size() + " 条记录");
    }
    
    /**
     * 初始化当日统计数据
     */
    private void initializeDailyStatistics() {
        logger.info("初始化当日统计数据缓存...");
        
        // 初始化当日手别统计
        populatePositionBasedCountMap(buildDailyHandTypeCountSQL(), dailyHandTypeCountMap);
        logger.info("当日手别统计数据已加载: " + dailyHandTypeCountMap.size() + " 条记录");
        
        // 初始化当日风险等级统计
        populatePositionBasedCountMap(buildDailyRiskLevelCountSQL(), dailyRiskLevelCountMap);
        logger.info("当日风险等级统计数据已加载: " + dailyRiskLevelCountMap.size() + " 条记录");
        
        // 初始化当日外包数量统计
        populatePositionBasedCountMap(buildDailyOverdueStageCountSQL(), dailyOutsrcCntCountMap);
        logger.info("当日外包数量统计数据已加载: " + dailyOutsrcCntCountMap.size() + " 条记录");
        
        // 初始化当日外包金额统计
        populateOverdueStageAmountCountMap(buildDailyOverdueStageSumSQL(), dailyOutsrcAmtCountMap);
        logger.info("当日外包金额统计数据已加载: " + dailyOutsrcAmtCountMap.size() + " 条记录");
        
        // 初始化当日默认统计
        populatePositionBasedCountMap(buildDailyDefaultCountSQL(), dailyDefaultCountMap);
        logger.info("当日默认统计数据已加载: " + dailyDefaultCountMap.size() + " 条记录");
        populateDefaultAmountCountMap(buildDailyDefaultAmountSQL(), dailyDefaultAmountMap);
        logger.info("当日默认金额统计数据已加载: " + dailyDefaultAmountMap.size() + " 条记录");
    }

    /**
     * 获取手别统计数据（根据权重口径）
     */
    public Map<String, Integer> getHandTypeCountMap(String weightScope) {
        if ("CURRENT_MONTH".equals(weightScope)) {
            return monthlyHandTypeCountMap;
        } else {
            return dailyHandTypeCountMap;
        }
    }


    /**
     * 获取风险等级统计数据（根据权重口径）
     */
    public Map<String, Integer> getRiskLevelCountMap(String weightScope) {
        if ("CURRENT_MONTH".equals(weightScope)) {
            return monthlyRiskLevelCountMap;
        } else {
            return dailyRiskLevelCountMap;
        }
    }


    /**
     * 获取外包合同总数统计数据（根据权重口径）
     */
    public Map<String, Integer> getOutsrcCntCountMap(String weightScope) {
        if ("CURRENT_MONTH".equals(weightScope)) {
            return monthlyOutsrcCntCountMap;
        } else {
            return dailyOutsrcCntCountMap;
        }
    }


    /**
     * 获取外包金额总数统计数据（根据权重口径）
     */
    public Map<String, BigDecimal> getOutsrcAmtCountMap(String weightScope) {
        if ("CURRENT_MONTH".equals(weightScope)) {
            return monthlyOutsrcAmtCountMap;
        } else {
            return dailyOutsrcAmtCountMap;
        }
    }


    /**
     * 获取默认统计数据
     */
    public Map<String, Integer> getDefaultCountMap(String weightScope) {
        if ("CURRENT_MONTH".equals(weightScope)) {
            return monthlyDefaultCountMap;
        } else {
            return dailyDefaultCountMap;
        }
    }

    /**
     * 获取默认金额统计数据
     */
    public Map<String, BigDecimal> getDefaultAmountMap(String weightScope) {
        if ("CURRENT_MONTH".equals(weightScope)) {
            return monthlyDefaultAmountMap;
        } else {
            return dailyDefaultAmountMap;
        }
    }


    /**
     * 根据权重条件和权重口径获取对应的统计数据映射表
     */
    public Map<String, ? extends Number> getConditionCountMap(String weightCondition, String weightScope) {
        if ("HAND_TYPE".equals(weightCondition)) {
            return getHandTypeCountMap(weightScope);
        } else if ("RISK_LEVEL".equals(weightCondition)) {
            return getRiskLevelCountMap(weightScope);
        } else if ("OUTSRC_CNT".equals(weightCondition)) {
            return getOutsrcCntCountMap(weightScope);
        } else if ("OUTSRC_AMT".equals(weightCondition)) {
            return getOutsrcAmtCountMap(weightScope);
        } else {
            return getDefaultCountMap(weightScope);
        }

    }


    /**
     * 更新权重条件统计数据缓存，提高后续查询性能
     * 同时更新当月和当日的统计缓存，因为不同规则可能使用不同权重口径
     */
    public synchronized void updateWeightConditionCache(OutAutoAssignOca selectedOca, OutsourceCase outsourceCase,
                                                        CaseSumNew caseSum) {
        try {
            String positionId = selectedOca.getId().getPositionId();
            String ruleId = selectedOca.getId().getRuleId();

            // 构造各种统计key
            String handKey = positionId + "_" + ruleId + "_HAND_" + (outsourceCase.getHand() != null ? outsourceCase.getHand() : "");
            String riskKey = positionId + "_" + ruleId + "_M2_" + (caseSum.getM2RiskLevel() != null ? caseSum.getM2RiskLevel() : "");
            
            // 使用逾期阶段
            Integer overdueDD = caseSum.getOverdueDD();
            int overdueStage = (overdueDD == null || overdueDD == 0) ? 1 : (int) Math.ceil(overdueDD / 30.0);
            String cntKey = positionId + "_" + ruleId + "_OVERDUE_STAGE_COUNT_" + overdueStage;
            String amtKey = positionId + "_" + ruleId + "_OVERDUE_STAGE_SUM_" + overdueStage;

            // 同时更新当月和当日的手别统计数据
            updateCountCache(monthlyHandTypeCountMap, handKey);
            updateCountCache(dailyHandTypeCountMap, handKey);

            // 同时更新当月和当日的风险等级统计数据
            updateCountCache(monthlyRiskLevelCountMap, riskKey);
            updateCountCache(dailyRiskLevelCountMap, riskKey);

            // 同时更新当月和当日的外包合同总数统计数据
            updateCountCache(monthlyOutsrcCntCountMap, cntKey);
            updateCountCache(dailyOutsrcCntCountMap, cntKey);

            // 同时更新当月和当日的外包合同总金额统计数据
            updateAmountCache(monthlyOutsrcAmtCountMap, amtKey, outsourceCase.getAssignEtAmt());
            updateAmountCache(dailyOutsrcAmtCountMap, amtKey, outsourceCase.getAssignEtAmt());

            // 同时更新当月和当日的默认统计数据
            String defaultKey = positionId + "_" + ruleId;
            updateCountCache(monthlyDefaultCountMap, defaultKey);
            updateCountCache(dailyDefaultCountMap, defaultKey);
            updateAmountCache(monthlyDefaultAmountMap, defaultKey, outsourceCase.getAssignEtAmt());
            updateAmountCache(dailyDefaultAmountMap, defaultKey, outsourceCase.getAssignEtAmt());
            
            logger.info("已更新权重条件统计数据缓存, CaseId: " + outsourceCase.getCaseId()+", PositionId: " + positionId + ", HandKey: " + handKey
            + ", RiskKey: " + riskKey + ", CntKey: " + cntKey + ", AmtKey: " + amtKey);

        } catch (Exception e) {
            logger.warn("更新权重条件统计数据时发生错误", e);
        }
    }

    /**
     * 回滚已预占的权重条件统计缓存。
     * 多线程派案下，机构选择会先预占统计值；若后续派案失败，需要撤销这次预占。
     */
    public synchronized void rollbackWeightConditionCache(OutAutoAssignOca selectedOca, OutsourceCase outsourceCase,
                                                          CaseSumNew caseSum) {
        try {
            String positionId = selectedOca.getId().getPositionId();
            String ruleId = selectedOca.getId().getRuleId();

            String handKey = positionId + "_" + ruleId + "_HAND_" + (outsourceCase.getHand() != null ? outsourceCase.getHand() : "");
            String riskKey = positionId + "_" + ruleId + "_M2_" + (caseSum.getM2RiskLevel() != null ? caseSum.getM2RiskLevel() : "");

            Integer overdueDD = caseSum.getOverdueDD();
            int overdueStage = (overdueDD == null || overdueDD == 0) ? 1 : (int) Math.ceil(overdueDD / 30.0);
            String cntKey = positionId + "_" + ruleId + "_OVERDUE_STAGE_COUNT_" + overdueStage;
            String amtKey = positionId + "_" + ruleId + "_OVERDUE_STAGE_SUM_" + overdueStage;

            decrementCountCache(monthlyHandTypeCountMap, handKey);
            decrementCountCache(dailyHandTypeCountMap, handKey);

            decrementCountCache(monthlyRiskLevelCountMap, riskKey);
            decrementCountCache(dailyRiskLevelCountMap, riskKey);

            decrementCountCache(monthlyOutsrcCntCountMap, cntKey);
            decrementCountCache(dailyOutsrcCntCountMap, cntKey);

            decrementAmountCache(monthlyOutsrcAmtCountMap, amtKey, outsourceCase.getAssignEtAmt());
            decrementAmountCache(dailyOutsrcAmtCountMap, amtKey, outsourceCase.getAssignEtAmt());

            String defaultKey = positionId + "_" + ruleId;
            decrementCountCache(monthlyDefaultCountMap, defaultKey);
            decrementCountCache(dailyDefaultCountMap, defaultKey);
            decrementAmountCache(monthlyDefaultAmountMap, defaultKey, outsourceCase.getAssignEtAmt());
            decrementAmountCache(dailyDefaultAmountMap, defaultKey, outsourceCase.getAssignEtAmt());

            logger.info("已回滚权重条件统计缓存, CaseId: " + outsourceCase.getCaseId() + ", PositionId: " + positionId);
        } catch (Exception e) {
            logger.warn("回滚权重条件统计数据时发生错误", e);
        }
    }
    
    /**
     * 更新计数缓存的辅助方法
     */
    private void updateCountCache(Map<String, Integer> cacheMap, String key) {
        Integer count = cacheMap.get(key);
        cacheMap.put(key, count != null ? count + 1 : 1);
    }

    private void decrementCountCache(Map<String, Integer> cacheMap, String key) {
        Integer count = cacheMap.get(key);
        if (count == null || count.intValue() <= 1) {
            cacheMap.put(key, 0);
        } else {
            cacheMap.put(key, count - 1);
        }
    }
    
    /**
     * 更新金额缓存的辅助方法
     */
    private void updateAmountCache(Map<String, BigDecimal> cacheMap, String key, BigDecimal amount) {
        BigDecimal currentAmount = cacheMap.get(key);
        BigDecimal newAmount = currentAmount != null ? currentAmount : BigDecimal.ZERO;
        BigDecimal delta = amount != null ? amount : BigDecimal.ZERO;
        cacheMap.put(key, newAmount.add(delta));
    }

    private void decrementAmountCache(Map<String, BigDecimal> cacheMap, String key, BigDecimal amount) {
        BigDecimal currentAmount = cacheMap.get(key);
        BigDecimal delta = amount != null ? amount : BigDecimal.ZERO;
        BigDecimal newAmount = currentAmount != null ? currentAmount.subtract(delta) : BigDecimal.ZERO.subtract(delta);
        if (newAmount.compareTo(BigDecimal.ZERO) < 0) {
            newAmount = BigDecimal.ZERO;
        }
        cacheMap.put(key, newAmount);
    }

    /**
     * 填充基于positionId的统计Map (positionId + 条件值作为key)
     */
    private void populatePositionBasedCountMap(SQL sql, Map<String, Integer> countMap) {
        List<?> results = JdbcTemplateEx.getInstance().find(sql);
        for (Object result : results) {
            Map<String, Object> row = (Map<String, Object>) result;
            String positionId = String.valueOf(row.get("POSITION_ID"));
            String ruleId = row.get("RULE_ID") != null ? String.valueOf(row.get("RULE_ID")) : "";
            Object conditionValue = null;
            String key = "";
            // 根据查询结果确定条件值字段
            if (row.containsKey("HAND")) {
                conditionValue = row.get("HAND");
                key = positionId + "_" + ruleId + "_HAND_" + (conditionValue != null ? conditionValue.toString() : "");
            } else if (row.containsKey("M2_RISK_LEVEL")) {
                conditionValue = row.get("M2_RISK_LEVEL");
                key = positionId + "_" + ruleId + "_M2_" + (conditionValue != null ? conditionValue.toString() : "");
            } else if (row.containsKey("OVERDUE_STAGE")) {
                conditionValue = row.get("OVERDUE_STAGE");
                key = positionId + "_" + ruleId + "_OVERDUE_STAGE_COUNT_" + (conditionValue != null ? conditionValue.toString() : "");
            } else {
                key = positionId + "_" + ruleId;
            }
            Integer count = ((Number) row.get("COUNT")).intValue();
            countMap.put(key, count);
        }

    }

    /**
     * 填充外包金额统计Map (positionId + ruleId + OVERDUE_STAGE_SUM + overdueStage 作为key)
     */
    private void populateOverdueStageAmountCountMap(SQL sql, Map<String, BigDecimal> amountMap) {
        try {
            List<?> results = JdbcTemplateEx.getInstance().find(sql);
            for (Object result : results) {
                Map<String, Object> row = (Map<String, Object>) result;
                String positionId = String.valueOf(row.get("POSITION_ID"));
                String ruleId = row.get("RULE_ID") != null ? String.valueOf(row.get("RULE_ID")) : "";
                String overdueStage = String.valueOf(row.get("OVERDUE_STAGE"));
                String key = positionId + "_" + ruleId + "_OVERDUE_STAGE_SUM_" + overdueStage;
                // 使用BigDecimal保持精度
                BigDecimal amount = new BigDecimal(row.get("SUM_ASSIGN_ET_AMT").toString());
                amountMap.put(key, amount);
            }
        } catch (Exception e) {
            logger.error("填充逾期阶段金额统计数据失败: " + e.getMessage(), e);
        }
    }

    /**
     * 填充默认金额统计Map (positionId + ruleId 作为key)
     */
    private void populateDefaultAmountCountMap(SQL sql, Map<String, BigDecimal> amountMap) {
        try {
            List<?> results = JdbcTemplateEx.getInstance().find(sql);
            for (Object result : results) {
                Map<String, Object> row = (Map<String, Object>) result;
                String positionId = String.valueOf(row.get("POSITION_ID"));
                String ruleId = row.get("RULE_ID") != null ? String.valueOf(row.get("RULE_ID")) : "";
                String key = positionId + "_" + ruleId;
                // 使用BigDecimal保持精度
                BigDecimal amount = new BigDecimal(row.get("SUM_ASSIGN_ET_AMT").toString());
                amountMap.put(key, amount);
            }
        } catch (Exception e) {
            logger.error("填充默认金额统计数据失败: " + e.getMessage(), e);
        }
    }

    /**
     * 填充简单统计数据映射表
     */
    private void populateCountMap(SQL sql, Map<String, Integer> countMap) {
        List<?> queryResults = JdbcTemplateEx.getInstance().find(sql);

        for (Object result : queryResults) {
            @SuppressWarnings("unchecked")
            Map<String, Object> row = (Map<String, Object>) result;
            String positionId = (String) row.get("POSITION_ID");
            Object countObj = row.get("COUNT");
            Integer count = countObj != null ? ((Number) countObj).intValue() : 0;
            countMap.put(positionId, count);
        }
    }

    /**
     * 清理所有缓存数据
     */
    public void clearAllCaches() {
        logger.info("开始清理缓存数据");
        
        // 清理基础数据缓存
        taskCategoryMap.clear();
        agentInfomationMap.clear();
        
        // 清理当月统计缓存
        monthlyHandTypeCountMap.clear();
        monthlyRiskLevelCountMap.clear();
        monthlyOutsrcCntCountMap.clear();
        monthlyOutsrcAmtCountMap.clear();
        monthlyDefaultCountMap.clear();
        monthlyDefaultAmountMap.clear();
        
        // 清理当日统计缓存
        dailyHandTypeCountMap.clear();
        dailyRiskLevelCountMap.clear();
        dailyOutsrcCntCountMap.clear();
        dailyOutsrcAmtCountMap.clear();
        dailyDefaultCountMap.clear();
        dailyDefaultAmountMap.clear();

        logger.info("缓存数据清理完成");
    }

    /**
     * 构建当月存量各逾期阶段统计派案量SQL
     */
    private SQL buildMonthlyOverdueStageCountSQL() {
        return SQL.begin().sql(
                "SELECT TEMP_TABLE.POSITION_ID AS POSITION_ID,\n" +
                        "TEMP_TABLE.RULE_ID AS RULE_ID,\n" +
                        "CASE WHEN TEMP_TABLE.ASSIGN_OVERDUE_DD = 0 THEN 1 ELSE CEIL(TEMP_TABLE.ASSIGN_OVERDUE_DD / 30) END AS OVERDUE_STAGE,\n" +
                        "count(TEMP_TABLE.TASK_ID) AS COUNT FROM " +
                        this.buildCurrentMonthDetailSql() +
                        "GROUP BY TEMP_TABLE.POSITION_ID, TEMP_TABLE.RULE_ID, CASE WHEN TEMP_TABLE.ASSIGN_OVERDUE_DD = 0 THEN 1 ELSE CEIL(TEMP_TABLE.ASSIGN_OVERDUE_DD / 30) END"
        ).end();
    }

    /**
     * 构建当月存量各逾期阶段统计派案总金额SQL
     */
    private SQL buildMonthlyOverdueStageSumSQL() {
        return SQL.begin().sql(
                "SELECT TEMP_TABLE.POSITION_ID AS POSITION_ID,\n" +
                        "TEMP_TABLE.RULE_ID AS RULE_ID,\n" +
                        "CASE WHEN TEMP_TABLE.ASSIGN_OVERDUE_DD = 0 THEN 1 ELSE CEIL(TEMP_TABLE.ASSIGN_OVERDUE_DD / 30) END AS OVERDUE_STAGE,\n" +
                        "SUM(nvl(TEMP_TABLE.ASSIGN_ET_AMT,0)) AS SUM_ASSIGN_ET_AMT FROM " +
                        this.buildCurrentMonthDetailSql() +
                        "GROUP BY TEMP_TABLE.POSITION_ID, TEMP_TABLE.RULE_ID, CASE WHEN TEMP_TABLE.ASSIGN_OVERDUE_DD = 0 THEN 1 ELSE CEIL(TEMP_TABLE.ASSIGN_OVERDUE_DD / 30) END"
        ).end();
    }
    
    /**
     * 构建当月手别统计SQL
     */
    private SQL buildMonthlyHandTypeCountSQL() {
        return SQL.begin().sql(
                "SELECT TEMP_TABLE.POSITION_ID AS POSITION_ID,TEMP_TABLE.RULE_ID AS RULE_ID,TEMP_TABLE.HAND AS HAND,count(TEMP_TABLE.TASK_ID) AS COUNT FROM " +
                        this.buildCurrentMonthDetailSql() +
                        "GROUP BY TEMP_TABLE.POSITION_ID, TEMP_TABLE.RULE_ID, TEMP_TABLE.HAND "
        ).end();
    }
    
    /**
     * 构建当月风险等级统计SQL
     */
    private SQL buildMonthlyRiskLevelCountSQL() {
        return SQL.begin().sql(
                "SELECT TEMP_TABLE.POSITION_ID AS POSITION_ID,TEMP_TABLE.RULE_ID AS RULE_ID,TEMP_TABLE.ASSIGN_M2_RISK_LEVEL AS M2_RISK_LEVEL,count(TEMP_TABLE.TASK_ID) AS COUNT FROM  " +
                        this.buildCurrentMonthDetailSql() +
                        "GROUP BY TEMP_TABLE.POSITION_ID, TEMP_TABLE.RULE_ID, TEMP_TABLE.ASSIGN_M2_RISK_LEVEL"
        ).end();
    }
    
    /**
     * 构建当月默认统计SQL
     */
    private SQL buildMonthlyDefaultCountSQL() {
        return SQL.begin().sql(
                "SELECT TEMP_TABLE.POSITION_ID AS POSITION_ID,TEMP_TABLE.RULE_ID AS RULE_ID,count(TEMP_TABLE.TASK_ID) AS COUNT FROM " +
                        this.buildCurrentMonthDetailSql() +
                        "GROUP BY TEMP_TABLE.POSITION_ID, TEMP_TABLE.RULE_ID"
        ).end();
    }

    /**
     * 构建当月默认金额统计SQL
     */
    private SQL buildMonthlyDefaultAmountSQL() {
        return SQL.begin().sql(
                "SELECT TEMP_TABLE.POSITION_ID AS POSITION_ID,TEMP_TABLE.RULE_ID AS RULE_ID," +
                        "SUM(nvl(TEMP_TABLE.ASSIGN_ET_AMT,0)) AS SUM_ASSIGN_ET_AMT FROM " +
                        this.buildCurrentMonthDetailSql() +
                        "GROUP BY TEMP_TABLE.POSITION_ID, TEMP_TABLE.RULE_ID"
        ).end();
    }

    /**
     * 查询当月存量派案记录明细sql
     *
     * @return
     */
    private String buildCurrentMonthDetailSql() {
        // 获取当月第一天和最后一天
        Calendar cal = Calendar.getInstance();
        cal.setTime(DateUtils.getBusinessDate("0001"));

        // 当月第一天
        cal.set(Calendar.DAY_OF_MONTH, 1);
        String monthStart = DateUtils.getBusinessDate("yyyy-MM-dd", "0001").substring(0, 8) + "01";

        // 当月最后一天
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String monthEnd = sdf.format(cal.getTime());

        return "(\n" +
                "SELECT\n" +
                "    RU_TASK.TASK_ID ,RU_TASK.TASK_CATEGORY_ID ,RU_TASK.CLOSED_TIME ,RU_TASK.CREATE_TIME ,RU_TASK.POSITION_ID ,RU_TASK.CASE_ID,\n" +
                "    CASE WHEN RU_TASK.CREATE_TIME >= TO_DATE('" + monthStart + "', 'YYYY-MM-DD') THEN poc.ASSIGN_ET_AMT ELSE snap.ET_AMT END AS ASSIGN_ET_AMT,\n" +
                "    CASE WHEN RU_TASK.CREATE_TIME >= TO_DATE('" + monthStart + "', 'YYYY-MM-DD') THEN poc.HAND ELSE snap.HAND END AS HAND,\n" +
                "    CASE WHEN RU_TASK.CREATE_TIME >= TO_DATE('" + monthStart + "', 'YYYY-MM-DD') THEN poc.ASSIGN_OVERDUE_DD ELSE snap.OVERDUE_DD END AS ASSIGN_OVERDUE_DD,\n" +
                "    CASE WHEN RU_TASK.CREATE_TIME >= TO_DATE('" + monthStart + "', 'YYYY-MM-DD') THEN poc.ASSIGN_M2_RISK_LEVEL ELSE snap.M2_RISK_LEVEL END AS ASSIGN_M2_RISK_LEVEL,\n" +
                "    poac.ID AS RULE_ID\n" +
                "FROM (\n" +
                "SELECT CASE_ID, TASK_ID ,TASK_CATEGORY_ID ,CLOSED_TIME ,CREATE_TIME ,POSITION_ID \n" +
                "FROM\n" +
                "    TH_RU_TASK \n" +
                "WHERE\n" +
                "    TASK_CATEGORY_ID IN ('OUTSOC_ONE', 'OUTSOC_TWO', 'OUTSOC_THR', 'OUTSOC_FOR', 'OUTSOC_FIV')\n" +
                "    AND (\n" +
                "        CLOSED_TIME IS NULL\n" +
                "        OR (CLOSED_TIME BETWEEN TO_DATE('" + monthStart + "', 'YYYY-MM-DD') AND TO_DATE('" + monthEnd + "', 'YYYY-MM-DD'))\n" +
                "    )\n" +
                "UNION ALL\n" +
                "SELECT CASE_ID, TASK_ID ,TASK_CATEGORY_ID ,CLOSED_TIME ,CREATE_TIME ,POSITION_ID \n" +
                "FROM\n" +
                "    TH_HI_TASK\n" +
                "WHERE\n" +
                "    TASK_CATEGORY_ID IN ('OUTSOC_ONE', 'OUTSOC_TWO', 'OUTSOC_THR', 'OUTSOC_FOR', 'OUTSOC_FIV')\n" +
                "    AND (\n" +
                "        CLOSED_TIME IS NULL\n" +
                "        OR (CLOSED_TIME BETWEEN TO_DATE('" + monthStart + "', 'YYYY-MM-DD') AND TO_DATE('" + monthEnd + "', 'YYYY-MM-DD'))\n" +
                "    )\n" +
                ") RU_TASK \n" +
                "LEFT JOIN (\n" +
                "SELECT CASE_ID,TASK_ID,HAND,ASSIGN_OVERDUE_DD ,ASSIGN_M2_RISK_LEVEL ,ASSIGN_ET_AMT\n" +
                "FROM PM_OUTSOURCE_CASE WHERE STATUS = 'A' \n" +
                "UNION ALL\n" +
                "SELECT CASE_ID,TASK_ID,HAND,ASSIGN_OVERDUE_DD ,ASSIGN_M2_RISK_LEVEL ,ASSIGN_ET_AMT\n" +
                "FROM PM_OUTSOURCE_CASE_HS \n" +
                ") poc ON RU_TASK.TASK_ID = poc.TASK_ID \n" +
                "LEFT JOIN CM_CASE_SUM ccs ON ccs.CASE_ID= poc.CASE_ID \n" +
                "LEFT JOIN PM_OUT_AUTOASSIGN_MONTH_SNAP snap ON poc.CASE_ID = snap.CASE_ID \n" +
                "LEFT JOIN PM_OUT_AUTOASSIGN_CONF poac ON (CASE WHEN RU_TASK.CREATE_TIME >= TO_DATE('" + monthStart + "', 'YYYY-MM-DD') THEN poc.ASSIGN_OVERDUE_DD ELSE snap.OVERDUE_DD END) BETWEEN poac.overdue_dd_start AND poac.overdue_dd_end\n" +
                "WHERE ccs.SME_FLAG ='N'\n" +
                ") TEMP_TABLE \n";
    }

    /**
     * 构建当日手别统计SQL
     */
    private SQL buildDailyHandTypeCountSQL() {
        return SQL.begin().sql(
                "SELECT TEMP_TABLE.POSITION_ID, TEMP_TABLE.RULE_ID, TEMP_TABLE.HAND, COUNT(0) AS COUNT \n" +
                        "FROM " + this.buildDailyMetricBaseDetailSql() +
                        "GROUP BY TEMP_TABLE.POSITION_ID, TEMP_TABLE.RULE_ID, TEMP_TABLE.HAND"
        ).end();
    }
    
    /**
     * 构建当日风险等级统计SQL
     */
    private SQL buildDailyRiskLevelCountSQL() {
        return SQL.begin().sql(
                "SELECT TEMP_TABLE.POSITION_ID, TEMP_TABLE.RULE_ID, TEMP_TABLE.ASSIGN_M2_RISK_LEVEL AS M2_RISK_LEVEL, COUNT(0) AS COUNT \n" +
                        "FROM " + this.buildDailyMetricBaseDetailSql() +
                        "GROUP BY TEMP_TABLE.POSITION_ID, TEMP_TABLE.RULE_ID, TEMP_TABLE.ASSIGN_M2_RISK_LEVEL"
        ).end();
    }
    
    /**
     * 构建当日外包数量统计SQL
     */
    private SQL buildDailyOverdueStageCountSQL() {
        return SQL.begin().sql(
                "SELECT TEMP_TABLE.POSITION_ID, TEMP_TABLE.RULE_ID, \n" +
                        "CASE WHEN TEMP_TABLE.ASSIGN_OVERDUE_DD = 0 THEN 1 ELSE CEIL(TEMP_TABLE.ASSIGN_OVERDUE_DD / 30) END AS OVERDUE_STAGE,\n" +
                        "COUNT(*) AS COUNT " +
                        "FROM " + this.buildDailyMetricBaseDetailSql() +
                        "GROUP BY TEMP_TABLE.POSITION_ID, TEMP_TABLE.RULE_ID, \n" +
                        "CASE WHEN TEMP_TABLE.ASSIGN_OVERDUE_DD = 0 THEN 1 ELSE CEIL(TEMP_TABLE.ASSIGN_OVERDUE_DD / 30) END"
        ).end();
    }
    
    /**
     * 构建当日外包金额统计SQL
     */
    private SQL buildDailyOverdueStageSumSQL() {
        return SQL.begin().sql(
                "SELECT TEMP_TABLE.POSITION_ID, TEMP_TABLE.RULE_ID, \n" +
                        "CASE WHEN TEMP_TABLE.ASSIGN_OVERDUE_DD = 0 THEN 1 ELSE CEIL(TEMP_TABLE.ASSIGN_OVERDUE_DD / 30) END AS OVERDUE_STAGE,\n" +
                        "SUM(NVL(TEMP_TABLE.ASSIGN_ET_AMT,0)) AS SUM_ASSIGN_ET_AMT \n" +
                        "FROM " + this.buildDailyMetricAmountDetailSql() +
                        "GROUP BY TEMP_TABLE.POSITION_ID, TEMP_TABLE.RULE_ID, \n" +
                        "CASE WHEN TEMP_TABLE.ASSIGN_OVERDUE_DD = 0 THEN 1 ELSE CEIL(TEMP_TABLE.ASSIGN_OVERDUE_DD / 30) END"
        ).end();
    }
    
    /**
     * 构建当日默认统计SQL
     */
    private SQL buildDailyDefaultCountSQL() {
        return SQL.begin().sql(
                "SELECT TEMP_TABLE.POSITION_ID AS POSITION_ID, TEMP_TABLE.RULE_ID AS RULE_ID, COUNT(0) AS COUNT \n" +
                        "FROM " + this.buildDailyMetricBaseDetailSql() +
                        "GROUP BY TEMP_TABLE.POSITION_ID, TEMP_TABLE.RULE_ID"
        ).end();
    }

    /**
     * 构建当日默认金额统计SQL
     */
    private SQL buildDailyDefaultAmountSQL() {
        return SQL.begin().sql(
                "SELECT TEMP_TABLE.POSITION_ID AS POSITION_ID, TEMP_TABLE.RULE_ID AS RULE_ID, " +
                        "SUM(NVL(TEMP_TABLE.ASSIGN_ET_AMT,0)) AS SUM_ASSIGN_ET_AMT \n" +
                        "FROM " + this.buildDailyMetricAmountDetailSql() +
                        "GROUP BY TEMP_TABLE.POSITION_ID, TEMP_TABLE.RULE_ID"
        ).end();
    }

    /**
     * 构建当日统计基础明细SQL
     */
    private String buildDailyMetricBaseDetailSql() {
        return "(\n" +
                "SELECT poc.POSITION_ID,\n" +
                "       poc.HAND,\n" +
                "       t2.OVERDUE_DD AS ASSIGN_OVERDUE_DD,\n" +
                "       t2.M2_RISK_LEVEL AS ASSIGN_M2_RISK_LEVEL,\n" +
                "       poac.ID AS RULE_ID\n" +
                "FROM PM_OUTSOURCE_CASE poc\n" +
                "LEFT JOIN CM_CASE_SUM t2 ON t2.CASE_ID = poc.CASE_ID\n" +
                "LEFT JOIN PM_OUT_AUTOASSIGN_CONF poac ON t2.OVERDUE_DD BETWEEN poac.overdue_dd_start AND poac.overdue_dd_end\n" +
                "WHERE poc.POSITION_ID IS NOT NULL AND poc.STATUS ='A'\n" +
                ") TEMP_TABLE \n";
    }

    /**
     * 构建当日金额统计明细SQL
     * ET_AMT
     */
    private String buildDailyMetricAmountDetailSql() {
        return "(\n" +
                "SELECT poc.POSITION_ID,\n" +
                "       CASE WHEN t1.WRITE_OFF_FLAG = 'Y' THEN (\n" +
                "            NVL(bw.PACKAGE_PRINCIPAL,0) + NVL(bw.PACKAGE_INTEREST,0) + NVL(bw.WCS_INTEREST,0)\n" +
                "       ) ELSE (\n" +
                "            NVL(t1.ET_CHARGE,0) +\n" +
                "            NVL((SELECT CASE WHEN ras.interest_amt IS NULL THEN 0 ELSE ras.interest_amt END\n" +
                "                 FROM rental_amortization_schedule ras\n" +
                "                 WHERE ras.contract_id = t1.contract_id\n" +
                "                   AND ras.rental_id = (\n" +
                "                       SELECT CASE\n" +
                "                              WHEN TO_NUMBER(t1.payment_dd) = TO_NUMBER(TO_CHAR(sm.curr_date, 'dd')) THEN t1.curr_rental_id + 1\n" +
                "                              ELSE t1.curr_rental_id\n" +
                "                              END\n" +
                "                       FROM sm_cutover sm WHERE sm.case_type_id = '0001')),0) +\n" +
                "            NVL(t2.TOTAL_OD_AMT,0) +\n" +
                "            NVL(t2.UNDUE_PRINCIPAL_AMT,0) -\n" +
                "            NVL((SELECT SUM(rp.unallocated_amt)\n" +
                "                 FROM receivable_paid rp\n" +
                "                 WHERE NVL(rp.RECEIPT_STS, 'XXXXX') <> UPPER('C')\n" +
                "                   AND NVL(rp.RECEIPT_TYP, 'XXXXX') NOT IN ('7')\n" +
                "                   AND ((rp.RECEIPT_TYP IN ('R','E') AND rp.CONTRACT_REFERENCE_ID = t1.contract_id)\n" +
                "                        OR (rp.RECEIPT_TYP NOT IN ('R','E') AND rp.CONTRACT_ID = t1.contract_id))),0)\n" +
                "       ) END AS ASSIGN_ET_AMT,\n" +
                "       t2.OVERDUE_DD AS ASSIGN_OVERDUE_DD,\n" +
                "       t2.M2_RISK_LEVEL AS ASSIGN_M2_RISK_LEVEL,\n" +
                "       poac.ID AS RULE_ID\n" +
                "FROM PM_OUTSOURCE_CASE poc\n" +
                "LEFT JOIN CM_CONTRACT_SUM t1 ON t1.CASE_ID = poc.CASE_ID\n" +
                "LEFT JOIN CM_CASE_SUM t2 ON t2.CASE_ID = poc.CASE_ID\n" +
                "LEFT JOIN BD_WRITEOFFS bw ON bw.CONTRACTNO = poc.CONTRACT_NO\n" +
                "LEFT JOIN PM_OUT_AUTOASSIGN_CONF poac ON t2.OVERDUE_DD BETWEEN poac.overdue_dd_start AND poac.overdue_dd_end\n" +
                "WHERE poc.POSITION_ID IS NOT NULL AND poc.STATUS ='A'\n" +
                ") TEMP_TABLE \n";
    }

    // Getter methods for basic data maps
    public Map<String, TaskCategory> getTaskCategoryMap() {
        return taskCategoryMap;
    }

    public Map<String, AgentInfomation> getAgentInfomationMap() {
        return agentInfomationMap;
    }

    // 派案成功缓存管理方法

    /**
     * 添加成功派案案例到缓存
     */
    public synchronized void addSuccessfulAssignment(String positionId, OutsourceCase outsourceCase) {
        if (!successfulAssignments.containsKey(positionId)) {
            successfulAssignments.put(positionId, new ArrayList<OutsourceCase>());
        }
        successfulAssignments.get(positionId).add(outsourceCase);
        logger.debug("添加成功派案案例到缓存，positionId: " + positionId + ", caseId: " + outsourceCase.getCaseId());
    }

    /**
     * 获取成功派案缓存
     */
    public synchronized Map<String, List<OutsourceCase>> getSuccessfulAssignments() {
        return successfulAssignments;
    }

    /**
     * 清空成功派案缓存
     */
    public synchronized void clearSuccessfulAssignments() {
        successfulAssignments.clear();
        logger.info("成功派案缓存已清空");
    }

    /**
     * 获取成功派案统计信息
     */
    public synchronized Map<String, Integer> getSuccessfulAssignmentStats() {
        Map<String, Integer> stats = new HashMap<String, Integer>();
        for (Map.Entry<String, List<OutsourceCase>> entry : successfulAssignments.entrySet()) {
            stats.put(entry.getKey(), entry.getValue().size());
        }
        return stats;
    }
}
