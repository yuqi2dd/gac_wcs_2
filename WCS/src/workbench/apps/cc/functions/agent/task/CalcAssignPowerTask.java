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
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;
import org.springframework.util.Assert;

import workbench.app.cc.entities.generated.AgentPaymentRate;
import workbench.app.cc.entities.generated.AgentPaymentRateId;
import workbench.app.cc.entities.generated.BranchMonthWeight;
import workbench.app.cc.entities.generated.CalcAssignWeight;
import workbench.app.cc.entities.generated.TaskTypeBranch;
import workbench.apps.cc.entity.constants.CCParamConstants;
import workbench.apps.cc.functions.agent.services.AgentConstant;
import workbench.apps.cc.functions.agent.task.CalcAssignPowerTask.AgentPaymentRateTable.AgentPaymentRateItem;
import workbench.core.db.SQL;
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
 * Generate a table,structure:
 * branch,hand,agentId, 3month ago, 2month ago, 1month ago, avg(payback rate)
 * 
 * if no history data, use default value :@see code.
 * 
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2007-5-16
 */
public class CalcAssignPowerTask extends JobTask implements AgentConstant {

	protected final Log logger = LogFactory.getLog(getClass());

	public static final String MONTH_FORMAT = "yyyyMM"; //format for the month column.used to convert date.

	public static final int CALC_DATE_OF_MONTH=3;// the date of month to calculate.

	public static final double DEFAULT_PAYBACK_RATE=10.0;// default value for non history column.

	/**
	 * 
	 * @see workbench.functions.quartznew.Task#run(org.quartz.JobExecutionContext)
	 */

	public void run(JobExecutionContext context) throws Exception {
		List list = getBizDates();
		
		for (Iterator iter = list.iterator(); iter.hasNext();) {
			Date bizDate = (Date) iter.next();
			if (bizDate.getDate()==CalcAssignPowerTask.CALC_DATE_OF_MONTH)
				this.calcAssignPowerInSession(bizDate);
		}
	}
	
	/**
	 * Calc Assign Power in session.
	 * @param bizDate
	 * @throws Exception
	 */
	public void calcAssignPowerInSession(final Date bizDate) throws Exception{
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable(){
			public Object doInHibernate(Session session) throws HibernateException {
				HibernateTemplateEx.getInstance().clear();
				AgentPaymentRateTable agentPaymentRateTable= generatePaymentRateTable(bizDate);
				logger.debug(agentPaymentRateTable);
				Map branchHandAgentPositionTaskTypePowerMap = generateBranchHandAgentPositionTaskTypePowerMap();
				logger.debug(branchHandAgentPositionTaskTypePowerMap);
				calcAssignWeight(branchHandAgentPositionTaskTypePowerMap,agentPaymentRateTable);
				return null;
			}
		});
	}

	/**
	 * Calc Assign Weight for each agent,
	 * @param branchHandAgentPositionTaskTypePowerMap
	 * @param agentPaymentRateTable
	 */
	void calcAssignWeight(Map branchHandAgentPositionTaskTypePowerMap, AgentPaymentRateTable agentPaymentRateTable) {
		for (Iterator iter = branchHandAgentPositionTaskTypePowerMap.keySet().iterator(); iter.hasNext();) {
			String branch = (String) iter.next();
			Map branchMap = (Map) branchHandAgentPositionTaskTypePowerMap.get(branch);
			for (Iterator iterator = branchMap.keySet().iterator(); iterator.hasNext();) {
				Integer hand = (Integer) iterator.next();
				Map handMap = (Map) branchMap.get(hand);
				for (Iterator iterator2 = handMap.keySet().iterator(); iterator2
						.hasNext();) {
					String agentId = (String) iterator2.next();
					List positionTaskTypeList = (List) handMap.get(agentId);
					double power = this.formula(agentId, branch, hand, agentPaymentRateTable);
					if(power==0)
						continue;
					for (Iterator iterator3 = positionTaskTypeList.iterator(); iterator3
							.hasNext();) {
						PositionTaskType positionTaskType = (PositionTaskType) iterator3.next();
						positionTaskType.setPower(new Integer((int)Math.ceil(power*100)));
					}
				}
			}
		}
	}

	/**
	 * Create a MonthWeight entity for manual maintained configure.
	 * Structure: branch ,month1weight, month2weight , month3weight.
	 * A default monthNweight for unconfigured branch. 
	 * 
	 * 
	 * Load the configure here.
	 * @return
	 */
	List findBranchMonthWeight() {
		String sql = "from BranchMonthWeight";
		return HibernateTemplateEx.getInstance().find(sql);
	}

	/**
	 *  Compose a map info for branch,hand,position, and corresponding positionTaskType.
	 *  
	 * 	Map Structure:
	 * 	key:	String 	branchId
	 *  value:  branchMap
	 *  		key:	Integer handcount
	 *  		value:	handMap
	 *  				key:	String positionId
	 *  				value:	positionTaskTypeList
	 * @return
	 */
	Map generateBranchHandAgentPositionTaskTypePowerMap() {
		List taskTypeBranch = this.findTaskTypeBranch();
		List positionTaskTypeList= this.findPositionTaskType();
		return generateBranchHandAgentPositionTaskTypePowerMap(taskTypeBranch,positionTaskTypeList);
	}
	
	/**
	 * @param taskTypeBranchList
	 * @param positionTaskTypeList
	 * @return
	 */
	Map generateBranchHandAgentPositionTaskTypePowerMap(List taskTypeBranchList, List positionTaskTypeList) {
		Map powerMap = new HashMap();
		for (Iterator iter = taskTypeBranchList.iterator(); iter.hasNext();) {
			TaskTypeBranch taskTypeBranch = (TaskTypeBranch) iter.next();
			Map branchMap = (Map) powerMap.get(taskTypeBranch.getBranch());
			if(branchMap==null) {
				branchMap = new HashMap();
				powerMap.put(taskTypeBranch.getBranch(), branchMap);
			}
			
			Map handMap = (Map) branchMap.get(taskTypeBranch.getHandCount());
			if (handMap == null) {
				handMap = new HashMap();
				branchMap.put(taskTypeBranch.getHandCount(), handMap);
			}
			
			for (Iterator iterator = positionTaskTypeList.iterator(); iterator
					.hasNext();) {
				PositionTaskType positionTaskType = (PositionTaskType) iterator.next();
				if(positionTaskType.getId().getTaskTypeId().equals(taskTypeBranch.getTaskTypeId())) {
					List agentPositionTaskTypeList = (List) handMap.get(positionTaskType.getId().getPositionId());
					if (agentPositionTaskTypeList == null) {
						agentPositionTaskTypeList = new ArrayList();
						handMap.put(positionTaskType.getId().getPositionId(), agentPositionTaskTypeList);
					}
					agentPositionTaskTypeList.add(positionTaskType);
				}
			}
		}
		return powerMap;
	}

	/**
	 * the formulaItem of calc assign power.
	 * TODO describe the formulaItem
	 * 
	 * @param agentId
	 * @param branch
	 * @param hand
	 * @param table
	 * @param calcAssignWeightList
	 */
	double formulaItem(String agentId,String branch,Integer hand,AgentPaymentRateTable agentPaymentRateTable) {
		Map handMap = agentPaymentRateTable.getHandMap(branch, hand);
//		
		AgentPaymentRateItem item = (AgentPaymentRateItem) handMap.get(agentId);
		
		double agentAvgRate = item.getAvgRate();
		double totalAvgRate=0;
		for (Iterator iter = handMap.values().iterator(); iter.hasNext();) {
			AgentPaymentRateItem agentPaymentRateItem = (AgentPaymentRateItem) iter.next();
			totalAvgRate+=agentPaymentRateItem.getAvgRate();
		}
		Assert.isTrue(agentAvgRate!=0);
		Assert.isTrue(totalAvgRate!=0);
		
		return agentAvgRate/totalAvgRate;
	}
	
	/**
	 * Whole formula, 
	 * TODO describe the whole formula.
	 * 
	 * @param agentId
	 * @param branch
	 * @param hand
	 * @param agentPaymentRateTable
	 * @return
	 */
	double formula(String agentId,String branch,Integer hand,AgentPaymentRateTable agentPaymentRateTable) {
		Assert.notNull(agentId);
		Assert.notNull(branch);
		Assert.notNull(hand);
		Assert.notNull(agentPaymentRateTable);
		
		double assignWeight=0;
		double totalCalcWeight=0;
		Map branchMap = agentPaymentRateTable.getBranchInfo(branch);
		for (Iterator iter = branchMap.keySet().iterator(); iter.hasNext();) {
			Integer handKey = (Integer) iter.next();
			Map handMap = (Map) branchMap.get(handKey);
			if(handMap.containsKey(agentId)) {
				double calcWeight = agentPaymentRateTable.getCalcAssignWeight(branch, handKey);
				double itemResult = formulaItem(agentId, branch, handKey, agentPaymentRateTable);
				assignWeight+=itemResult*calcWeight;
				totalCalcWeight+=calcWeight;
			}
		}
		
		logger.debug("branch:"+branch +";"+ "hand:"+hand+";"+"agentId:"+agentId);
		logger.debug("assignWeight:"+assignWeight+";totalCalcWeight:"+totalCalcWeight);
		
		
//		Assert.isTrue(assignWeight!=0);
//		Assert.isTrue(totalCalcWeight!=0);
		
		return assignWeight/totalCalcWeight;
		
	}
	
	/**
	 *  Gather last 3 month info and compose a table:
	 *  branch,hand,agentId, 3month ago, 2month ago, 1month ago, avg(payback rate)
	 * 
	 * @return
	 */
	private AgentPaymentRateTable generatePaymentRateTable(Date bizDate) {
//		String thisMonthStr=this.getMonthStr(bizDate, MONTH_FORMAT, 0);
		AgentPaymentRateTable agentPaymentRateTable = new AgentPaymentRateTable();
		String threeMonthAgoStr= this.getMonthStr(bizDate, MONTH_FORMAT, -2);
		String twoMonthAgoStr=this.getMonthStr(bizDate, MONTH_FORMAT, -1);
		String oneMonthAgoStr=this.getMonthStr(bizDate, MONTH_FORMAT, 0);
		
		List oneMonthAgoList = this.findPayBackRateMonth(oneMonthAgoStr);
		List twoMonthAgoList = this.findPayBackRateMonth(twoMonthAgoStr);
		List threeMonthAgoList = this.findPayBackRateMonth(threeMonthAgoStr);

		
		agentPaymentRateTable.setOneMonthAgoStr(oneMonthAgoStr);
		agentPaymentRateTable.setOneMonthAgoList(oneMonthAgoList);
		agentPaymentRateTable.setTwoMonthAgoStr(twoMonthAgoStr);
		agentPaymentRateTable.setTwoMonthAgoList(twoMonthAgoList);
		agentPaymentRateTable.setThreeMonthAgoStr(threeMonthAgoStr);
		agentPaymentRateTable.setThreeMonthAgoList(threeMonthAgoList);
		
		String defaultAvgrateParam = SysParamHandler.getInstance().getParamValue(CCParamConstants.SYS_PARAM_DEFAULT_AVG_VALUE);
		double defaultAvgrate= Double.parseDouble(defaultAvgrateParam);
		agentPaymentRateTable.setDefaultAvgRate(defaultAvgrate);
		
		List calcAssignWeightList = this.findCalcAssignWeight();
		List branchMonthWeightList= this.findBranchMonthWeight();
		List taskTypeBranchList = this.findTaskTypeBranch();
		List positionTaskTypeList = this.findPositionTaskType();
		
		agentPaymentRateTable.addBranchMonthWeight(branchMonthWeightList);
		agentPaymentRateTable.addCalcAssignWeight(calcAssignWeightList);
		agentPaymentRateTable.setTaskTypeBranchList(taskTypeBranchList);
		agentPaymentRateTable.setPositionTaskTypeList(positionTaskTypeList);
		
		agentPaymentRateTable.generateTable();
		return agentPaymentRateTable;
	}
	
	/**
	 * Gather payback rate info of the monthStr
	 * @param monthStr: formatted Date  "yyyyMM"
	 * @return Map structure
	 * 		branch, hand, agentId, month payback rate.
	 */
	private List findPayBackRateMonth(String monthStr) {
		SQL sql = SQL.begin().sql(" from AgentPaymentRate rate where rate.id.month=?",monthStr).end();
		List list= HibernateTemplateEx.getInstance().findByHQL(sql);
		return list;
		
	}
	
	List findCalcAssignWeight() {
		return HibernateTemplateEx.getInstance().find(" from CalcAssignWeight");
	}

	
	List findTaskTypeBranch() {
		return HibernateTemplateEx.getInstance().find(" from TaskTypeBranch");
	}
	List findPositionTaskType() {
		return HibernateTemplateEx.getInstance().find(" from PositionTaskType");
	}
	
	/**
	 * Change the date to specific month before or after, and then formatted to specific dateStr, 
	 * For example,
	 * Date :		2007-01-01
	 * Format: 		"yyyyMM"
	 * MonthDiff: 	1
	 * Result:   	2007-02
	 * 
	 * @param date
	 * @param format
	 * @param monthDiff
	 * @return
	 */
	private String getMonthStr(Date date,String format,int monthDiff) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.add(Calendar.MONTH, monthDiff);
		return DateUtils.format(cal.getTime(), format);
	}
	
	public void rollBack(JobExecutionContext context) throws Exception {
		logger.info(" rollback ");
	}
	
	/**
	 * 
	 * calc and hold agent payment rate structure and data,
	 * branch, hand, agentId, AgentPaymentRateItem
	 * 
	 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2007-5-16
	 */
	class AgentPaymentRateTable{
		
		/**
		 *  key:	branch
		 *  value:	Map
		 *  		 |-key:		hand
		 *  		 |-value:	weight
		 */
		private Map calcAssignWeight= new HashMap();

		private List taskTypeBranchList=new ArrayList();

		private List positionTaskTypeList= new ArrayList();
		
		
		public AgentPaymentRateTable() {
			super();
		}
		
		public void setPositionTaskTypeList(List positionTaskTypeList) {
			this.positionTaskTypeList= positionTaskTypeList;
		}

		public void setTaskTypeBranchList(List taskTypeBranchList) {
			this.taskTypeBranchList = taskTypeBranchList;
			
		}

		/**
		 * TODO think of default value. Default BranchId.
		 * 
		 * 	Key:	String branchId
		 * 	Value:	BranchMonthWeight
		 * 
		 */
		private Map branchMonthWeightMap= new HashMap();
		
		//default avg rate for each agent? or , just a default value now.
		private double defaultAvgRate;
		
		private String oneMonthAgoStr;
		private List oneMonthAgoList=new ArrayList();
		private String twoMonthAgoStr;
		private List twoMonthAgoList=new ArrayList();
		private String threeMonthAgoStr;
		private List threeMonthAgoList=new ArrayList();
		
		/**
		 * Mapped by branchId
		 * 
		 */
		private Map agentPaymentRateItemMap=new HashMap();
		
		/**
		 *  key:	branch
		 *  value:	Map
		 *  		 |-key:	hand
		 *  		 |-value:	Map
		 *  					 |-key:		agentId
		 *  					 |-value:	AgentPaymentRateItem
		 */
		Map infoTable= new HashMap(0);
		
		public void clear() {
			this.oneMonthAgoList.clear();
			this.twoMonthAgoList.clear();
			this.threeMonthAgoList.clear();
			this.infoTable.clear();
		}
		
		public Map getHandMap(String branch, Integer hand) {
			return  (Map) ((Map) getInfoTable().get(branch)).get(hand);
		}
		
		public void addBranchMonthWeight(List branchMonthWeightList) {
			for (Iterator iter = branchMonthWeightList.iterator(); iter.hasNext();) {
				BranchMonthWeight branchMonthWeight = (BranchMonthWeight) iter.next();
				branchMonthWeight.getBranch();
				branchMonthWeightMap.put(branchMonthWeight.getBranch(), branchMonthWeight);
			}
		}

		public Map getBranchInfo(String branch) {
			if(infoTable==null|| infoTable.get(branch)==null)
				return new HashMap();
			return (Map) infoTable.get(branch);
		}
		
		public void addCalcAssignWeight(List calcAssignWeightList) {
			this.calcAssignWeight.clear();
			for (Iterator iter = calcAssignWeightList.iterator(); iter
					.hasNext();) {
				CalcAssignWeight weight = (CalcAssignWeight) iter.next();
				Map branchMap = (Map) this.calcAssignWeight.get(weight.getBranch());
				if(branchMap==null) {
					branchMap = new HashMap();
					calcAssignWeight.put(weight.getBranch(),branchMap);
				}
				branchMap.put(weight.getHand(), weight.getCalcWeight());
			}
		}
		
		public double getCalcAssignWeight(String branch, Integer hand) {
			if(calcAssignWeight.get(branch)==null||((Map) calcAssignWeight.get(branch)).get(hand)==null) {
				logger.error("Undefined CalcAssignWeight!"+" branch:"+branch+";hand:"+hand);
//				return AgentConstant.DEFAULT_CALC_ASSIGN_WEIGHT.doubleValue();
			}
			return ((BigDecimal) ((Map) this.calcAssignWeight.get(branch)).get(hand)).doubleValue();
		}
		
		/**
		 * Generate the info table with given monthAgentPaymentRate
		 */
		public void generateTable() {
			generateInfoTable();
			//TODO 
			for (Iterator iter = oneMonthAgoList.iterator(); iter.hasNext();) {
				AgentPaymentRate agentPaymentRate = (AgentPaymentRate) iter.next();
				this.add(agentPaymentRate, 1);
			}
			
			for (Iterator iter = twoMonthAgoList.iterator(); iter.hasNext();) {
				AgentPaymentRate agentPaymentRate = (AgentPaymentRate) iter.next();
				this.add(agentPaymentRate, 2);
			}
			
			for (Iterator iter = threeMonthAgoList.iterator(); iter.hasNext();) {
				AgentPaymentRate agentPaymentRate = (AgentPaymentRate) iter.next();
				this.add(agentPaymentRate, 3);
			}
			
			this.calcAvgPaymentRate();
		}
		
		void generateInfoTable() {
			for (Iterator iter = taskTypeBranchList.iterator(); iter.hasNext();) {
				TaskTypeBranch taskTypeBranch = (TaskTypeBranch) iter.next();
				Map branchMap = (Map) infoTable.get(taskTypeBranch.getBranch());
				if(branchMap==null) {
					branchMap = new HashMap();
					infoTable.put(taskTypeBranch.getBranch(), branchMap);
				}
				
				Map handMap = (Map) branchMap.get(taskTypeBranch.getHandCount());
				if (handMap == null) {
					handMap = new HashMap();
					branchMap.put(taskTypeBranch.getHandCount(), handMap);
				}
				
				for (Iterator iterator = positionTaskTypeList.iterator(); iterator
				.hasNext();) {
					PositionTaskType positionTaskType = (PositionTaskType) iterator.next();
					if(positionTaskType.getId().getTaskTypeId().equals(taskTypeBranch.getTaskTypeId())) {
						AgentPaymentRateItem item = new AgentPaymentRateItem();
						handMap.put(positionTaskType.getId().getPositionId(), item);
						List itemList = (List) this.agentPaymentRateItemMap.get(taskTypeBranch.getBranch());
						if(itemList ==null) {
							itemList = new ArrayList();
							this.agentPaymentRateItemMap.put(taskTypeBranch.getBranch(), itemList);
						}
						itemList.add(item);
					}
				}
			}
		}

		void calcAvgPaymentRate() {
			for (Iterator iter = this.agentPaymentRateItemMap.keySet().iterator(); iter.hasNext();) {
				String branch = (String) iter.next();
				List itemList = (List) agentPaymentRateItemMap.get(branch);
				BranchMonthWeight branchMonthWeight = this.getBranchMonthWeight(branch);
				for (Iterator iterator = itemList.iterator(); iterator.hasNext();) {
					AgentPaymentRateItem agentPaymentRateItem = (AgentPaymentRateItem) iterator.next();
					this.calcItemAvgPaymentRate(agentPaymentRateItem,branchMonthWeight);
				}
			}
		}
		
		BranchMonthWeight getBranchMonthWeight(String branch) {
			Assert.notNull(branch);
			BranchMonthWeight branchMonthWeight = (BranchMonthWeight) this.branchMonthWeightMap.get(branch);
			if(branchMonthWeight==null) {
				branchMonthWeight=(BranchMonthWeight) this.branchMonthWeightMap.get(AgentConstant.DEFAULT_BRANCH);
			}
			Assert.notNull(branchMonthWeight);
			return branchMonthWeight;
		}
		
		/**
		 * Calc avg payment rate for the agentPaymentRateItem, 
		 * The month rate with default value should be treated specially, ignored here.
		 * 
		 * 
		 * @param agentPaymentRateItem
		 */
		void calcItemAvgPaymentRate(AgentPaymentRateItem agentPaymentRateItem,BranchMonthWeight branchMonthWeight) {
			double totalWeight=0;
			double totalWeightRate=0;
			//for each month rate, ignore the default value.
			if(!isDefaultRate(agentPaymentRateItem.getMonth1Rate())) {
				totalWeight+=branchMonthWeight.getMonth1Weight().doubleValue();
				totalWeightRate+=branchMonthWeight.getMonth1Weight().doubleValue()*agentPaymentRateItem.getMonth1Rate();
				Assert.isTrue(totalWeight!=0);
			}
			if(!isDefaultRate(agentPaymentRateItem.getMonth2Rate())) {
				totalWeight+=branchMonthWeight.getMonth2Weight().doubleValue();
				totalWeightRate+=branchMonthWeight.getMonth2Weight().doubleValue()*agentPaymentRateItem.getMonth2Rate();
				Assert.isTrue(totalWeight!=0);
			}
			if(!isDefaultRate(agentPaymentRateItem.getMonth3Rate())) {
				totalWeight+=branchMonthWeight.getMonth3Weight().doubleValue();
				totalWeightRate+=branchMonthWeight.getMonth3Weight().doubleValue()*agentPaymentRateItem.getMonth3Rate();
				Assert.isTrue(totalWeight!=0);
			}
			//no result all these month. set a default value.
			if(totalWeight==0||totalWeightRate==0) {
				agentPaymentRateItem.setAvgRate(defaultAvgRate);
			}else {
				agentPaymentRateItem.setAvgRate(totalWeightRate/totalWeight);
			}
			
		}
		
		private boolean isDefaultRate(double rate) {
			if(rate==DEFAULT_PAYBACK_RATE)
				return true;
			return false;
		}
		

		/**
		 * Add AgentpaymentRate to infoTable's corresponding month ago column.
		 * @param agentPaymentRate
		 * @param monthAgo
		 */
		void add(AgentPaymentRate agentPaymentRate,int monthAgo) {
			Assert.notNull(agentPaymentRate);
			AgentPaymentRateId id = agentPaymentRate.getId();
			Map branchMap = (Map) this.infoTable.get(id.getBranch());
			if(branchMap ==null) {
				branchMap = new HashMap();
				this.infoTable.put(id.getBranch(), branchMap);
			}
			Map handMap= (Map) branchMap.get(id.getHand());
			if (handMap == null) {
				handMap = new HashMap();
				branchMap.put(id.getHand(), handMap);
			}
			AgentPaymentRateItem item= (AgentPaymentRateItem) handMap.get(id.getAgentId());
			if (item == null) {
				item = new AgentPaymentRateItem();
				handMap.put(id.getAgentId(), item);
				//store agentpaymentrateitem in the list.
				List itemList = (List) this.agentPaymentRateItemMap.get(id.getBranch());
				if(itemList ==null) {
					itemList = new ArrayList();
					this.agentPaymentRateItemMap.put(id.getBranch(), itemList);
				}
				itemList.add(item);
			}
			
			if(monthAgo==1) {
				item.setMonth1Rate(agentPaymentRate.getPaymentRate().doubleValue());
			}else if (monthAgo==2) {
				item.setMonth2Rate(agentPaymentRate.getPaymentRate().doubleValue());
			}else if (monthAgo==3) {
				item.setMonth3Rate(agentPaymentRate.getPaymentRate().doubleValue());
			} else {
				throw new IllegalArgumentException("param monthAgo"+" illegal value:"+monthAgo);
			}
		}
		

		/**
		 * hold payment rate data.
		 * 
		 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2007-5-16
		 */
		class AgentPaymentRateItem{
			private double month3Rate=DEFAULT_PAYBACK_RATE;
			private double month2Rate=DEFAULT_PAYBACK_RATE;
			private double month1Rate=DEFAULT_PAYBACK_RATE;
			private double avgRate=0;
			
			public double getAvgRate() {
				return avgRate;
			}
			public void setAvgRate(double avgRate) {
				this.avgRate = avgRate;
			}
			public double getMonth1Rate() {
				return month1Rate;
			}
			public double getMonth2Rate() {
				return month2Rate;
			}
			public double getMonth3Rate() {
				return month3Rate;
			}
			public void setMonth1Rate(double month1Rate) {
				this.month1Rate = month1Rate;
			}
			public void setMonth2Rate(double month2Rate) {
				this.month2Rate = month2Rate;
			}
			public void setMonth3Rate(double month3Rate) {
				this.month3Rate = month3Rate;
			}
			
			public String toString() {
				StringBuffer sb = new StringBuffer(getClass().getName() + ": ");
				sb.append("month1Rate='" + month1Rate + "';\n ");
				sb.append("month2Rate='" + month2Rate + "'; \n");
				sb.append("month3Rate='" + month3Rate + "'; \n");
				sb.append("avgRate='" + avgRate + "'; \n");
				sb.append(" systemHashCode=" + System.identityHashCode(this));
				return sb.toString();
			}
			
		}

		public Map getInfoTable() {
			return infoTable;
		}

		public void setInfoTable(Map infoTable) {
			this.infoTable = infoTable;
		}

		public List getOneMonthAgoList() {
			return oneMonthAgoList;
		}

		public String getOneMonthAgoStr() {
			return oneMonthAgoStr;
		}

		public List getThreeMonthAgoList() {
			return threeMonthAgoList;
		}

		public String getThreeMonthAgoStr() {
			return threeMonthAgoStr;
		}

		public List getTwoMonthAgoList() {
			return twoMonthAgoList;
		}

		public String getTwoMonthAgoStr() {
			return twoMonthAgoStr;
		}

		public void setOneMonthAgoList(List oneMonthAgoList) {
			this.oneMonthAgoList = oneMonthAgoList;
		}

		public void setOneMonthAgoStr(String oneMonthAgoStr) {
			this.oneMonthAgoStr = oneMonthAgoStr;
		}

		public void setThreeMonthAgoList(List threeMonthAgoList) {
			this.threeMonthAgoList = threeMonthAgoList;
		}

		public void setThreeMonthAgoStr(String threeMonthAgoStr) {
			this.threeMonthAgoStr = threeMonthAgoStr;
		}

		public void setTwoMonthAgoList(List twoMonthAgoList) {
			this.twoMonthAgoList = twoMonthAgoList;
		}

		public void setTwoMonthAgoStr(String twoMonthAgoStr) {
			this.twoMonthAgoStr = twoMonthAgoStr;
		}

		public double getDefaultAvgRate() {
			return defaultAvgRate;
		}

		public void setDefaultAvgRate(double defaultAvgRate) {
			this.defaultAvgRate = defaultAvgRate;
		}
		
	}
	
}
