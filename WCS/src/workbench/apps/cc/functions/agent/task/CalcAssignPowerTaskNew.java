/*
 * Created on Mar 23, 2007
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.apps.cc.functions.agent.task;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;
import org.springframework.util.Assert;

import workbench.app.cc.entities.generated.AgentPaymentRate;
import workbench.app.cc.entities.generated.BranchMonthWeight;
import workbench.app.cc.entities.generated.CalcAssignWeight;
import workbench.app.cc.entities.generated.TaskTypeBranch;
import workbench.apps.cc.entity.constants.CCParamConstants;
import workbench.apps.cc.functions.agent.services.AgentConstant;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.entities.generated.PositionTaskType;
import workbench.functions.quartznew.JobTask;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.DateUtils;

/**
 * 计算分配权重
 * Existing data:
 * agentId
 * branch
 * batchId
 * hand
 * 
 * Note: this job should run the same biz Date with CalcPaymentRateTask.class
 * 
 * 
 * if no history data, use default value :@see code.
 * 
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2007-5-16
 */
public class CalcAssignPowerTaskNew extends JobTask implements AgentConstant {

	protected final Log logger = LogFactory.getLog(getClass());

	public static final BigDecimal ZERO = new BigDecimal("0.0000");
	
	public static final String MONTH_FORMAT = "yyyyMM"; //format for the month column.used to convert date.

	public static final String DEFAULT_CALC_ASSIGN_WEIGHT_KEY = "0000|0|0";
	
	public static final int CALC_DATE_OF_MONTH = 1;// the date of month to calculate.

	public BigDecimal defaultOneMonthAgoPaybackRate = null;
	public BigDecimal defaultTwoMonthAgoPaybackRate = null;
	public BigDecimal defaultTheeeMonthAgoPaybackRate = null;
	
	public static final Integer HAND_ONE = new Integer(1);
	public static final Integer HAND_TWO = new Integer(2);
	public static final Integer HAND_THREE = new Integer(3);
	
	public static final int SCALE = 4;
	public static final int SCALE_8 = 8;
	/**
	 * 
	 * @see workbench.functions.quartznew.Task#run(org.quartz.JobExecutionContext)
	 */

	public void run(JobExecutionContext context) throws Exception {
		
		defaultOneMonthAgoPaybackRate = new BigDecimal(SysParamHandler.getInstance().getParamValue(CCParamConstants.SYS_PARAM_AGT_ONE_AGO_RATE));
		defaultTwoMonthAgoPaybackRate = new BigDecimal(SysParamHandler.getInstance().getParamValue(CCParamConstants.SYS_PARAM_AGT_TWO_AGO_RATE));
		defaultTheeeMonthAgoPaybackRate = new BigDecimal(SysParamHandler.getInstance().getParamValue(CCParamConstants.SYS_PARAM_AGT_THREE_AGO_RATE));
		
		Assert.notNull(defaultOneMonthAgoPaybackRate, "defaultOneMonthAgoPaybackRate is null");
		Assert.notNull(defaultTwoMonthAgoPaybackRate, "defaultTwoMonthAgoPaybackRate is null");
		Assert.notNull(defaultTheeeMonthAgoPaybackRate, "defaultTheeeMonthAgoPaybackRate is null");
		
		List list = getCurBizDates();
		
		for (Iterator iter = list.iterator(); iter.hasNext();) {
			Date bizDate = (Date) iter.next();
			if (DateUtils.getCalendar(bizDate).get(Calendar.DAY_OF_MONTH)==CalcAssignPowerTaskNew.CALC_DATE_OF_MONTH)
				this.calcAssignPower(bizDate);
		}
	}
	
	/**
	 * Calc Assign Power in session.
	 * @param bizDate
	 * @throws Exception
	 */
	public void calcAssignPower(final Date bizDate) throws Exception{
		
		String oneMonthAgoStr = CalcAssignPowerHelper.getMonthStr(bizDate, -1);
		String twoMonthAgoStr = CalcAssignPowerHelper.getMonthStr(bizDate, -2);
		String threeMonthAgoStr = CalcAssignPowerHelper.getMonthStr(bizDate, -3);
		
		/*
		 * HashMap paybackRate
		 * 				|
		 * 				+ KEY: branch|hand|agentId|month
		 * 				|
		 * 				+ VALUE: BigDecimal paybackRate
		 */
		HashMap paybackRateMap = generatePaybackRateMap(oneMonthAgoStr, twoMonthAgoStr, threeMonthAgoStr);
		
		
		/*
		 * HashMap avgPaybackRateMap
		 * 			|
		 * 			+ Key String branch|hand
		 * 			|
		 * 			+ Value HashMap
		 * 						|
		 * 						+ Key String agentId
		 * 						|
		 * 						+ Value BigDecimal avgPaybackRate
		 */
		HashMap avgPaybackRateMap = generateAvgPaybackRateMap(oneMonthAgoStr, twoMonthAgoStr, threeMonthAgoStr, paybackRateMap);
		
		
		/*
		 * HashMap calcAssignWeightMap
		 * 			|
		 * 			+ Key String branch|assignHand|hand
		 * 			|
		 * 			+ Value BigDecimal calcAssignWeight
		 */
		HashMap calcAssignWeightMap = generateCalcAssignWeightMap();
		
		/*
		 * 获得所有的计算列表
		 */
		String hql = "select t, p from TaskTypeBranch t, PositionTaskType p, Agent a" +
				" where t.taskTypeId = p.id.taskTypeId " +
				" and a.agentId = p.id.positionId";
		List list = HibernateTemplateEx.getInstance().find(hql);
		
		/*
		 * 计算分配权重
		 */
		final List saveList = new ArrayList();
		
		Object[] array = null;
		TaskTypeBranch taskTypeBranch = null;
		PositionTaskType positionTaskType = null;
		for (Iterator iter = list.iterator(); iter.hasNext();) {
			array = (Object[]) iter.next();
			taskTypeBranch = (TaskTypeBranch) array[0];
			positionTaskType = (PositionTaskType) array[1];
			BigDecimal weight = new BigDecimal(0);
			
			weight = weight.add(calcAssignWeightByHand(taskTypeBranch.getBranch(), taskTypeBranch.getHandCount(), HAND_ONE, positionTaskType.getId().getPositionId(), avgPaybackRateMap, calcAssignWeightMap));
			weight = weight.add(calcAssignWeightByHand(taskTypeBranch.getBranch(), taskTypeBranch.getHandCount(), HAND_TWO, positionTaskType.getId().getPositionId(), avgPaybackRateMap, calcAssignWeightMap));
			weight = weight.add(calcAssignWeightByHand(taskTypeBranch.getBranch(), taskTypeBranch.getHandCount(), HAND_THREE, positionTaskType.getId().getPositionId(), avgPaybackRateMap, calcAssignWeightMap));
			
			positionTaskType.setPower(new Integer(weight.movePointRight(4).intValue()));
		}
		
		/*
		 * 保存
		 */
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable(){
			public Object doInHibernate(Session session) throws HibernateException {
				for (Iterator iter = saveList.iterator(); iter.hasNext();) {
					HibernateTemplateEx.getInstance().save(iter.next());
				}
				return null;
			}
		});
		
	}

	private BigDecimal calcAssignWeightByHand(String branch, Integer assignHand, Integer hand, String agentId, HashMap avgPaybackRateMap, HashMap calcAssignWeightMap){
		
		String key = CalcAssignPowerHelper.generateKey(branch, hand);
		HashMap tempMap = (HashMap) avgPaybackRateMap.get(key);
		BigDecimal avgPaybackRate = (BigDecimal) tempMap.get(agentId);
		BigDecimal totalPaybackRate = CalcAssignPowerHelper.calcTotalWeight(tempMap.values().iterator());
		key = CalcAssignPowerHelper.generateKey(branch, assignHand, hand);
		BigDecimal calcAssignWeight = (BigDecimal) calcAssignWeightMap.get(key);
		
		if(calcAssignWeight == null){
			calcAssignWeight = (BigDecimal) calcAssignWeightMap.get(DEFAULT_CALC_ASSIGN_WEIGHT_KEY);
			logger.error("use default calcAssignWeight! B|A|H:" + key);
			if(calcAssignWeight==null){
				calcAssignWeight=ZERO;
			}
			
		}
		
		//Assert.notNull(calcAssignWeight, "Default calcAssignWeight is null! B|A|H:" + key);
		
		if(totalPaybackRate.equals(ZERO)) return ZERO;
		BigDecimal weight = avgPaybackRate.divide(totalPaybackRate, BigDecimal.ROUND_HALF_UP).multiply(calcAssignWeight).setScale(SCALE_8, BigDecimal.ROUND_HALF_UP);
		
		return weight;
	}
	
	/**
	 * 统计前1,2,3月的回款率
	 * 
	 * @param oneMonthAgoStr
	 * @param twoMonthAgoStr
	 * @param threeMonthAgoStr
	 * @return
	 */
	private HashMap generatePaybackRateMap(String oneMonthAgoStr, String twoMonthAgoStr, String threeMonthAgoStr){
		HashMap paybackRateMap = new HashMap();

		BigDecimal zero = new BigDecimal(0);
		
		/*
		 * 获取前三个月的所有回款信息
		 */
		String hql = "from AgentPaymentRate a where a.id.month in ('" + oneMonthAgoStr + "', '" + twoMonthAgoStr + "', '" + threeMonthAgoStr + "')";
		List list = HibernateTemplateEx.getInstance().find(hql);
		
		/*
		 * 按照分行、手别、委外机构、月份的纬度累计待催金额与回款金额
		 */
		String key = null;
		AgentPaymentRate agentPaymentRate = null;
		AgentPaymentRate tempAgentPaymentRate = null;
		for (Iterator iter = list.iterator(); iter.hasNext();) {
			agentPaymentRate = (AgentPaymentRate) iter.next();
			key = CalcAssignPowerHelper.generateKey(agentPaymentRate.getId().getBranch(), agentPaymentRate.getId().getHand(), agentPaymentRate.getId().getAgentId(), agentPaymentRate.getId().getMonth());
			tempAgentPaymentRate = (AgentPaymentRate) paybackRateMap.get(key);
			if(tempAgentPaymentRate == null){
				tempAgentPaymentRate = new AgentPaymentRate();
				tempAgentPaymentRate.setPayment(new BigDecimal(0));
				tempAgentPaymentRate.setPendingAmt(new BigDecimal(0));
				paybackRateMap.put(key, tempAgentPaymentRate);
			}
			tempAgentPaymentRate.setPayment(tempAgentPaymentRate.getPayment().add(agentPaymentRate.getPayment()));
			tempAgentPaymentRate.setPendingAmt(tempAgentPaymentRate.getPendingAmt().add(agentPaymentRate.getPendingAmt()));
		}
		
		list.clear();
		/*
		 * 根据待催金额与回款金额计算回款率
		 */
		for (Iterator iter = paybackRateMap.keySet().iterator(); iter.hasNext();) {
			key = (String) iter.next();
			tempAgentPaymentRate = (AgentPaymentRate) paybackRateMap.get(key);
			if(tempAgentPaymentRate.getPendingAmt().setScale(SCALE).equals(ZERO))
				paybackRateMap.put(key, zero);
			else
				paybackRateMap.put(key, tempAgentPaymentRate.getPayment().divide(tempAgentPaymentRate.getPendingAmt(), SCALE, BigDecimal.ROUND_HALF_UP));
		}
		
		return paybackRateMap;
	}

	/**
	 * 根据前1,2,3月的回款率计算平均回款率
	 * 
	 * @param oneMonthAgoStr
	 * @param twoMonthAgoStr
	 * @param threeMonthAgoStr
	 * @return
	 */
	private HashMap generateAvgPaybackRateMap(String oneMonthAgoStr, String twoMonthAgoStr, String threeMonthAgoStr, HashMap paybackRateMap){
		
		/*
		 * HashMap avgPaybackRateMap
		 * 			|
		 * 			+ Key String branch|hand
		 * 			|
		 * 			+ Value HashMap
		 * 						|
		 * 						+ Key String agentId
		 * 						|
		 * 						+ Value BigDecimal avgPaybackRate
		 */
		HashMap avgPaybackRateMap = new HashMap();
		
		/*
		 * 获得各个分行平均回款率计算权重 
		 */
		String hql = "from BranchMonthWeight";
		List list = HibernateTemplateEx.getInstance().find(hql);
		HashMap branchMonthWeightMap = new HashMap();
		
		BranchMonthWeight branchMonthWeight = null;
		for (Iterator iter = list.iterator(); iter.hasNext();) {
			branchMonthWeight = (BranchMonthWeight) iter.next();
			branchMonthWeightMap.put(branchMonthWeight.getBranch(), branchMonthWeight);
		}
		
		BranchMonthWeight defaultWeb = (BranchMonthWeight) branchMonthWeightMap.get(DEFAULT_BRANCH);
		if(defaultWeb==null){
			logger.error("Default BranchMonthWeight is null!");
			
			defaultWeb=new BranchMonthWeight();
			defaultWeb.setBranch("0000");
			defaultWeb.setMonth1Weight(new BigDecimal(30));
			defaultWeb.setMonth2Weight(new BigDecimal(30));
			defaultWeb.setMonth3Weight(new BigDecimal(40));
		}
		
		
		list.clear();
		
		
		/*
		 * 获得所有的计算列表
		 */
		hql = "select t.branch, t.handCount, p.id.positionId from TaskTypeBranch t, PositionTaskType p " +
				" where t.taskTypeId = p.id.taskTypeId";
		list = HibernateTemplateEx.getInstance().find(hql);
		
		/*
		 * 计算平均回款率
		 */
		Object[] array = null;
		String branch = null;
		Integer hand = null;
		String agentId = null;
		
		HashMap tempMap = null;
		String key = null;
		
		BigDecimal oneMonthAgoRate = null;
		BigDecimal twoMonthAgoRate = null;
		BigDecimal threeMonthAgoRate = null;
		
		BigDecimal avgPaybackRate = null;
		
		for (Iterator iter = list.iterator(); iter.hasNext();) {
			array = (Object[]) iter.next();
			branch = array[0].toString().trim();
			hand = (Integer) array[1];
			agentId = array[2].toString().trim();
			
			/*
			 * 如果指定机构没有设置权重信息则使用默认的全辖的默认参数
			 */
			branchMonthWeight = (BranchMonthWeight) branchMonthWeightMap.get(branch);
			if(branchMonthWeight==null) {
				branchMonthWeight=(BranchMonthWeight) branchMonthWeightMap.get(AgentConstant.DEFAULT_BRANCH);
			}
			Assert.notNull(branchMonthWeight);
			
			oneMonthAgoRate = (BigDecimal) paybackRateMap.get(CalcAssignPowerHelper.generateKey(branch, hand, agentId, oneMonthAgoStr));
			twoMonthAgoRate = (BigDecimal) paybackRateMap.get(CalcAssignPowerHelper.generateKey(branch, hand, agentId, twoMonthAgoStr));
			threeMonthAgoRate = (BigDecimal) paybackRateMap.get(CalcAssignPowerHelper.generateKey(branch, hand, agentId, threeMonthAgoStr));
			
			avgPaybackRate = calcAvgPaybackRate(branchMonthWeight, oneMonthAgoRate, twoMonthAgoRate, threeMonthAgoRate);

			/*
			 * add to Map
			 */
			key = CalcAssignPowerHelper.generateKey(branch, hand);
			tempMap = (HashMap) avgPaybackRateMap.get(key);
			if(tempMap == null){
				tempMap = new HashMap();
				avgPaybackRateMap.put(key, tempMap);
			}
			tempMap.put(agentId, avgPaybackRate);
		}
		
			
		return avgPaybackRateMap;
	}
	
	
	/**
	 * 计算平均回款率
	 * 
	 * 平均回款率 = a*三月前(9月)+b*二月前(10月)+c*一月前(11月)
	 * a/b/c需要满足a+b+c=1这个条件；
	 * 
	 * @param branchMonthWeight
	 * @param oneMonthAgoRate
	 * @param twoMonthAgoRate
	 * @param threeMonthAgoRate
	 * @return
	 */
	private BigDecimal calcAvgPaybackRate(BranchMonthWeight branchMonthWeight, BigDecimal oneMonthAgoRate, BigDecimal twoMonthAgoRate, BigDecimal threeMonthAgoRate){
		BigDecimal totalWeight = branchMonthWeight.getMonth1Weight().add(branchMonthWeight.getMonth2Weight()).add(branchMonthWeight.getMonth3Weight());
		if(! totalWeight.equals(new BigDecimal("1.0000")))
			throw new IllegalArgumentException("Illegal BranchWeight! branch:" + branchMonthWeight.getBranch());
		
		BigDecimal month1Weight = branchMonthWeight.getMonth1Weight().movePointLeft(2);
		BigDecimal month2Weight = branchMonthWeight.getMonth2Weight().movePointLeft(2);
		BigDecimal month3Weight = branchMonthWeight.getMonth3Weight().movePointLeft(2);
		
		BigDecimal avgPaybackRate = new BigDecimal(0);
		
		if(oneMonthAgoRate == null) oneMonthAgoRate = defaultOneMonthAgoPaybackRate;
		if(twoMonthAgoRate == null) twoMonthAgoRate = defaultTwoMonthAgoPaybackRate;
		if(threeMonthAgoRate == null) threeMonthAgoRate = defaultTheeeMonthAgoPaybackRate;
		
		avgPaybackRate = avgPaybackRate.add(oneMonthAgoRate.multiply(month1Weight).setScale(SCALE_8, BigDecimal.ROUND_HALF_UP));
		avgPaybackRate = avgPaybackRate.add(twoMonthAgoRate.multiply(month2Weight).setScale(SCALE_8, BigDecimal.ROUND_HALF_UP));
		avgPaybackRate = avgPaybackRate.add(threeMonthAgoRate.multiply(month3Weight).setScale(SCALE_8, BigDecimal.ROUND_HALF_UP));
		
		return avgPaybackRate;
	}
	
	private HashMap generateCalcAssignWeightMap(){
		HashMap map = new HashMap();
		String hql = "from CalcAssignWeight";
		List list = HibernateTemplateEx.getInstance().find(hql);
		CalcAssignWeight calcAssignWeight = null;
		String key = null;
		for (Iterator iter = list.iterator(); iter.hasNext();) {
			calcAssignWeight = (CalcAssignWeight) iter.next();
			key = CalcAssignPowerHelper.generateKey(calcAssignWeight.getId().getBranch(), calcAssignWeight.getId().getAssignHand(), calcAssignWeight.getId().getHand());
			map.put(key, calcAssignWeight.getCalcWeight());
		}
		return map;
	}

	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		
	}
	
}
