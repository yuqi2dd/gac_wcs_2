package net.atos.wcs.rule.help;

import java.util.*;

import com.atos.batch.ApplicationInstance;

import net.atos.wcs.CommonUtils;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.litiga.LitigaCase;
import net.atos.wcs.entity.outsource.OutsourceCase;
import net.atos.wcs.entity.task.RuTask;

import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.task.TaskConstant;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.apps.cc.functions.rules.rulebean.CaseSumNewWrapper;
import workbench.apps.cc.functions.rules.rulebean.LitigaCaseWrapper;
import workbench.apps.cc.functions.rules.rulebean.OutsourceCaseWrapper;
import workbench.apps.cc.functions.rules.rulebean.RuTaskWrapper;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.core.services.BeanLoader;
import workbench.functions.rule.IRuleManager;
import workbench.functions.rule.RuleInput;
import workbench.utils.DateUtils;

public class RuleExecuteHelper {
	protected final Log logger = LogFactory.getLog(getClass());

	private static String RULESET_CASE_RISK = "calcRiskRule";

	private static String RULESET_CASE_RISK_M2 = "calcRiskM2Rule";

	private static String RULESET_PHONE_TASK = "calcPhoneTaskRule";

	private static String RULESET_FILED_TASK = "calcFiledTaskRule";

	private static String RULESET_OUTSOURCING_TASK = "calcOutTaskRule";

	private static String RULESET_PHONE_TASK_M2 = "calcPhoneTaskM2Rule";

	private static String RULESET_FILED_TASK_M2 = "calcFiledTaskM2Rule";

	private static String RULESET_OUTSOURCING_TASK_M2 = "calcOutTaskM2Rule";

	private static String RULESET_LITIGATION_TASK = "calcLitTaskRule";

	private static String RULESET_WRITEOF_TASK = "calcWriteOfTaskRule";

	private static String RULESET_FILED_REMIND_TASK = "calcFiledRemindRule";

	private static String RULESET_OCA_REMIND_TASK = "calcOcaRemindTaskRule";

	private static String RULESET_ORA_REMIND_TASK = "calcOraRemindTaskRule";

	private static String RULESET_OUT_REMIND_TASK = "calcOutRemindRule";

	private static String RULESET_OLF_REMIND_TASK = "calcOlfRemindRule";

	private static String RULESET_OUT_DIST_TASK = "calcOutDistCaseRule";

	private static String RULESET_OUT_TYPE_TASK = "calcOutTypeRule";

	private static String RULESET_LIT_DIST_TASK = "calcLitDistCaseRule";

	private static String RULESET_CAR_REPOSS_TASK = "calcRepossTaskRule";

	private static String RULESET_INF_REPAIR_TASK = "calcInfRepairRule";

	private static String RULESET_OUT_LIT_FLAG = "calcOutLitFlagRule";

	private static Map<String,TaskCategory> cfvTaskCategoryMap = new HashMap<String, TaskCategory>();


	IRuleManager ruleManager;

	static  RuleExecuteHelper _instance = null;

	public static RuleExecuteHelper getInstance(){
		if (_instance==null){
			List<TaskCategory> cfvTaskCategoryList = HibernateTemplateEx.getInstance().find(
					"from TaskCategory tc where tc.caseTypeId=?", TaskConstant.CASE_TYPE_FIELD);
			// 转换成map，提高查询效率
			for (TaskCategory tc : cfvTaskCategoryList) {
				cfvTaskCategoryMap.put(tc.getTaskCategoryId(), tc);
			}

			if(CommonUtils.isWebApp()){
				RuleExecuteHelper._instance=(RuleExecuteHelper) BeanLoader.getBean(RuleExecuteHelper.class);
			}
			else{
				RuleExecuteHelper._instance = (RuleExecuteHelper) ApplicationInstance.ctx.getBean("ruleExecuteHelper");
			}
		}
		return _instance;
	}

	public static String fireRule(){
		//TODO
		return "PC_H_RISK";
	}

	public IRuleManager getRuleManager() {
		return ruleManager;
	}

	public void setRuleManager(IRuleManager ruleManager) {
		this.ruleManager = ruleManager;
	}

	public void  execute(RuleInput input) {
		this.getRuleManager().execute(input);
	}


	public CaseSumNewWrapper wrapCaseSum(CaseSumNew caseSum) {
		CaseSumNewWrapper wrapper = new CaseSumNewWrapper(caseSum);
		wrapper.setCurrentDate(DateUtils.getBusinessDate(CCaseConstants.CASE_TYPE_COLLECTION_CASE));
		return wrapper;
	}

	public RuTaskWrapper wrapRuTask(RuTask ruTask,Integer overdueDD,String riskLevel){
		RuTaskWrapper wrapper = new RuTaskWrapper(ruTask,overdueDD,riskLevel);
		wrapper.setCurrentDate(DateUtils.getBusinessDate(CCaseConstants.CASE_TYPE_COLLECTION_CASE));
		return wrapper;
	}

	public RuTaskWrapper wrapRuTask(RuTask ruTask){
		RuTaskWrapper wrapper = new RuTaskWrapper(ruTask);
		wrapper.setCurrentDate(DateUtils.getBusinessDate(CCaseConstants.CASE_TYPE_COLLECTION_CASE));
		return wrapper;
	}

	public OutsourceCaseWrapper wrapOutsourceCase(OutsourceCase outcase,Integer overdueDD){
		OutsourceCaseWrapper wrapper = new OutsourceCaseWrapper(outcase,overdueDD);
		wrapper.setCurrentDate(DateUtils.getBusinessDate(CCaseConstants.CASE_TYPE_COLLECTION_CASE));
		return wrapper;
	}

	public LitigaCaseWrapper wrapLitigaCase(LitigaCase litigaCase,Integer overdueDD,Date repossInDate){
		LitigaCaseWrapper wrapper = new LitigaCaseWrapper(litigaCase,overdueDD,repossInDate);
		wrapper.setCurrentDate(DateUtils.getBusinessDate(CCaseConstants.CASE_TYPE_COLLECTION_CASE));
		return wrapper;
	}

	/**
	 * case risk
	 * @param caseSum
	 * @return
	 */
	public String calcRiskRule(CaseSumNew caseSum){
		CaseSumNewWrapper wrapper = this.wrapCaseSum(caseSum);
		RuleInput input = new RuleInput(RULESET_CASE_RISK);
		input.addInput(wrapper);
		this.execute(input);
		return wrapper.getRiskLevelCheck();
	}

	/**
	 * 执行M2风险规则
	 * @param caseSum
	 * @return M2风险等级
	 */
	public String calcRiskM2Rule(CaseSumNew caseSum) {
		CaseSumNewWrapper wrapper = this.wrapCaseSum(caseSum);
		RuleInput input = new RuleInput(RULESET_CASE_RISK_M2);
		input.addInput(wrapper);
		this.execute(input);
		if(StringUtils.isNotBlank(wrapper.getM2RiskLevelCheck())){
			logger.info(caseSum.getContractNo() + " ,命中M2风险规则，M2风险等级: " + wrapper.getM2RiskLevelCheck());
		}

		return wrapper.getM2RiskLevelCheck();
	}

	/**
	 * phone task
	 *
	 * @param caseSum
	 * @return
	 */
	private String calcPhoneTask(CaseSumNew caseSum) {
		//优化电催规则模块逻辑：优先执行M2规则，如果M2命中结果则跳过M1规则，否则执行M1规则
		CaseSumNewWrapper wrapperM2 = this.wrapCaseSum(caseSum);
		RuleInput inputM2 = new RuleInput(RULESET_PHONE_TASK_M2);
		inputM2.addInput(wrapperM2);
		this.execute(inputM2);
		String taskType = wrapperM2.getTaskType();
		if (StringUtils.isBlank(taskType)) {
			CaseSumNewWrapper wrapper = this.wrapCaseSum(caseSum);
			RuleInput input = new RuleInput(RULESET_PHONE_TASK);
			input.addInput(wrapper);
			this.execute(input);
			return wrapper.getTaskType();
		} else {
			return taskType;
		}
	}

	/**
	 * filed task
	 * @param caseSum
	 * @return
	 */
	private String calcFiledTask(CaseSumNew caseSum) {
		//优化实地规则模块逻辑：优先执行M2规则，如果M2命中结果则跳过M1规则，否则执行M1规则
		CaseSumNewWrapper wrapperM2 = this.wrapCaseSum(caseSum);
		RuleInput inputM2 = new RuleInput(RULESET_FILED_TASK_M2);
		inputM2.addInput(wrapperM2);
		this.execute(inputM2);
		String taskType = wrapperM2.getTaskType();
		if (StringUtils.isBlank(taskType)) {
			CaseSumNewWrapper wrapper = this.wrapCaseSum(caseSum);
			RuleInput input = new RuleInput(RULESET_FILED_TASK);
			input.addInput(wrapper);
			this.execute(input);
			return wrapper.getTaskType();
		} else {
			return taskType;
		}
	}

	private String calcCarRepossTask(CaseSumNew caseSum){
		CaseSumNewWrapper wrapper = this.wrapCaseSum(caseSum);
		RuleInput input = new RuleInput(RULESET_CAR_REPOSS_TASK);
		input.addInput(wrapper);
		this.execute(input);
		return wrapper.getTaskType();
	}

	/**
	 * add by 20151104
	 * @param caseSum
	 * @return
	 */
	private String calcInfRepairTask(CaseSumNew caseSum){
		CaseSumNewWrapper wrapper = this.wrapCaseSum(caseSum);
		RuleInput input = new RuleInput(RULESET_INF_REPAIR_TASK);
		input.addInput(wrapper);
		this.execute(input);
		return wrapper.getTaskType();
	}

	/**
	 * outsourcing task
	 * @param caseSum
	 * @return
	 */
	private String calcOutsourcingTask(CaseSumNew caseSum) {
		//优化外包规则模块逻辑：优先执行M2规则，如果M2命中结果则跳过M1规则，否则执行M1规则
		CaseSumNewWrapper wrapperM2 = this.wrapCaseSum(caseSum);
		RuleInput inputM2 = new RuleInput(RULESET_OUTSOURCING_TASK_M2);
		inputM2.addInput(wrapperM2);
		this.execute(inputM2);
		String taskType = wrapperM2.getTaskType();
		if (StringUtils.isBlank(taskType)) {
			CaseSumNewWrapper wrapper = this.wrapCaseSum(caseSum);
			RuleInput input = new RuleInput(RULESET_OUTSOURCING_TASK);
			input.addInput(wrapper);
			this.execute(input);
			return wrapper.getTaskType();
		} else {
			return taskType;
		}
	}

	/**
	 * litigation task
	 * @param caseSum
	 * @return
	 */
	private String calcLitigationTask(CaseSumNew caseSum){
		CaseSumNewWrapper wrapper = this.wrapCaseSum(caseSum);
		RuleInput input = new RuleInput(RULESET_LITIGATION_TASK);
		input.addInput(wrapper);
		this.execute(input);
		return wrapper.getTaskType();
	}

	public String calcLitDistCase(CaseSumNew caseSum){
		CaseSumNewWrapper wrapper = this.wrapCaseSum(caseSum);
		RuleInput input = new RuleInput(RULESET_LIT_DIST_TASK);
		input.addInput(wrapper);
		this.execute(input);
		return wrapper.getTaskType();
	}

	/**
	 * wirteof task
	 * @param caseSum
	 * @return
	 */
	private String calcWriteOfTask(CaseSumNew caseSum){
		CaseSumNewWrapper wrapper = this.wrapCaseSum(caseSum);
		RuleInput input = new RuleInput(RULESET_WRITEOF_TASK);
		input.addInput(wrapper);
		this.execute(input);
		return wrapper.getTaskType();
	}


	/**
	 * caseTaskClassify
	 * @param caseSum
	 * @return
	 */
	public ArrayList<String> caseTaskClassify(CaseSumNew caseSum){
		ArrayList<String> taskQue = new ArrayList<String>();
		//核销后不再追偿标识则关掉所有自动任务，并进入不匹配队列
		if("Y".equals(caseSum.getNcaWriteoffFlag())){
			return taskQue;
		}
		String taskId;
		taskId = calcPhoneTask(caseSum);
		if (taskId != null && taskId.length() > 0) {
			logger.info(caseSum.getContractNo() + ", calcPhoneTask：" + taskId);
			taskQue.add(taskId);
		}

		//如果电催规则跑出来的队列，不属于实地催收阶段的队列，则继续跑实地规则集
		if (!cfvTaskCategoryMap.isEmpty() && cfvTaskCategoryMap.containsKey(taskId)) {
			logger.info(caseSum.getContractNo() + ", 电催规则命中队列：" + taskId + ",属于实地催收阶段的队列，跳过执行实地规则集");
		} else {
			taskId = calcFiledTask(caseSum);
			if (taskId != null && taskId.length() > 0) {
				taskQue.add(taskId);
                logger.info(caseSum.getContractNo() + ", calcFiledTask：" + taskId);
			}
		}
		taskId = calcOutsourcingTask(caseSum);
		if(taskId != null && taskId.length() > 0){
			taskQue.add(taskId);
            logger.info(caseSum.getContractNo() + ", calcOutsourcingTask：" + taskId);
		}
		taskId = calcLitigationTask(caseSum);
		if(taskId != null && taskId.length() > 0){
			taskQue.add(taskId);
            logger.info(caseSum.getContractNo() + ", calcLitigationTask：" + taskId);
		}
		taskId = calcCarRepossTask(caseSum);
		if(taskId != null && taskId.length() > 0){
			taskQue.add(taskId);
            logger.info(caseSum.getContractNo() + ", calcCarRepossTask：" + taskId);
		}
		taskId = calcInfRepairTask(caseSum);
		if(taskId != null && taskId.length() > 0){
			taskQue.add(taskId);
            logger.info(caseSum.getContractNo() + ", calcInfRepairTask：" + taskId);
		}
		//核销后不再跑核销规则
		if(!"Y".equals(caseSum.getWriteOffFlag())){
			taskId = calcWriteOfTask(caseSum);
			if(taskId != null && taskId.length() > 0){
				taskQue.add(taskId);
                logger.info(caseSum.getContractNo() + ", calcWriteOfTask：" + taskId);
			}
		}
		return taskQue;
	}

	public String calcOutDistCase(CaseSumNew caseSum){
		CaseSumNewWrapper wrapper = this.wrapCaseSum(caseSum);
		RuleInput input = new RuleInput(RULESET_OUT_DIST_TASK);
		input.addInput(wrapper);
		this.execute(input);
		return wrapper.getTaskType();
	}

	public String calcOutTypeTask(CaseSumNew caseSum){
		CaseSumNewWrapper wrapper = this.wrapCaseSum(caseSum);
		RuleInput input = new RuleInput(RULESET_OUT_TYPE_TASK);
		input.addInput(wrapper);
		this.execute(input);
		return wrapper.getTaskType();
	}

	/**
	 * filed remind task
	 * @return
	 */
	public String calcFiledRemindTask(RuTask ruTask,Integer overdueDD,String riskLevel){
		RuTaskWrapper wrapper = this.wrapRuTask(ruTask,overdueDD,riskLevel);
		RuleInput input = new RuleInput(RULESET_FILED_REMIND_TASK);
		input.addInput(wrapper);
		this.execute(input);
		return wrapper.getTaskType();
	}

	/**
	 * filed remind task
	 * @return
	 */
	public String calcFiledRemindTask(RuTask ruTask){
		RuTaskWrapper wrapper = this.wrapRuTask(ruTask);
		RuleInput input = new RuleInput(RULESET_FILED_REMIND_TASK);
		input.addInput(wrapper);
		this.execute(input);
		return wrapper.getTaskType();
	}

	public String calcOutcaseRemindTask(OutsourceCase outCase,Integer overdueDD){
		OutsourceCaseWrapper wrapper = this.wrapOutsourceCase(outCase, overdueDD);
		RuleInput input = new RuleInput(RULESET_OUT_REMIND_TASK);
		input.addInput(wrapper);
		this.execute(input);
		return wrapper.getTaskType();
	}

//	public String calcOcaRemindTask(RuTask ruTask){
//		RuTaskWrapper wrapper = this.wrapRuTask(ruTask);
//		RuleInput input = new RuleInput(RULESET_OCA_REMIND_TASK);
//		input.addInput(wrapper);
//		this.execute(input);
//		return wrapper.getTaskType();
//	}
//
//	public String calcOraRemindTask(RuTask ruTask){
//		RuTaskWrapper wrapper = this.wrapRuTask(ruTask);
//		RuleInput input = new RuleInput(RULESET_ORA_REMIND_TASK);
//		input.addInput(wrapper);
//		this.execute(input);
//		return wrapper.getTaskType();
//	}

	public String calcLitigaCaseRemindTask(LitigaCase litiCase,Integer overdueDD,Date repossInDate){

		LitigaCaseWrapper wrapper = this.wrapLitigaCase(litiCase, overdueDD,repossInDate);
		RuleInput input = new RuleInput(RULESET_OLF_REMIND_TASK);
		input.addInput(wrapper);
		this.execute(input);
		return wrapper.getTaskType();
	}

	/**
	 * case risk
	 * @param caseSum
	 * @return
	 */
	public String calcOutLitFlagRule(CaseSumNew caseSum){
		CaseSumNewWrapper wrapper = this.wrapCaseSum(caseSum);
		RuleInput input = new RuleInput(RULESET_OUT_LIT_FLAG);
		input.addInput(wrapper);
		this.execute(input);
		return wrapper.getOutsourceLitigaFlag();
	}
}
