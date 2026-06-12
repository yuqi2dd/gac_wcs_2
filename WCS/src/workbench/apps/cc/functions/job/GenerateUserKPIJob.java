package workbench.apps.cc.functions.job;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.quartz.JobExecutionContext;

import workbench.app.cc.entities.generated.EfficiencyTotal;
import workbench.app.cc.entities.generated.UserKpiHelper;
import workbench.apps.cc.functions.mainleader.service.KpiHelperForUser;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.Position;
import workbench.functions.quartznew.JobTask;
import workbench.utils.DateUtils;



/**
 * 
 * 新增GenerateUserKPIJob用于定时更新用户绩效汇总信息
 * 更新的表：
 *     CM_USER_KPIHELPER        //存储用户绩效汇总信息	
 *     CM_KPI_EFFICIENCY_TIME   //记录用户绩效汇总信息记录表CM_USER_KPIHELPER的最新更新时间，只有一条记录
 *     
 * @author 
 *
 */
public class GenerateUserKPIJob extends JobTask {
	protected final Log logger = LogFactory.getLog(getClass());
	private final long INTERVAL_TIME = 2 * 60 * 60 * 24 * 1000 ;
	private Map<String,HashSet> lastPositionUser = new HashMap<String,HashSet>();
	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	@Override
	public void run(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		
		clearUserKPIHelper();
		
		//logger.info("*******************************");
		lastPositionUser.clear();
		SQL sql = SQL.begin().sql("from Position as p ").end();
		List list = HibernateTemplateEx.getInstance().findByHQL(sql);
		Timestamp currentTime= new Timestamp(System.currentTimeMillis());
		for(Iterator it=list.iterator();it.hasNext();) {
			Position p=(Position)it.next();
			List<EfficiencyTotal> listEff=getUserKpiInfor(p.getPositionId());
			List<KpiHelperForUser> listHelper=getUserModelKpiList(listEff,false,p.getPositionId());
			for(Iterator<KpiHelperForUser> itKpi=listHelper.iterator();itKpi.hasNext();) {
		        //save to temp 		
				UserKpiHelper ukh = new UserKpiHelper(currentTime,itKpi.next());
				HibernateTemplateEx.getInstance().saveOrUpdate(ukh); 
			}
		}
		
		SQL sqlCount = SQL.begin().sql("select count(*) as count from cm_kpi_effectable_time").end();
		int count = JdbcTemplateEx.getInstance().findInt(sqlCount);
	    
		if(count>0){
			SQL sqlUpdateEffectableTime = SQL.begin().sql("update cm_kpi_effectable_time set effectable_time = ?",currentTime).end();
			JdbcTemplateEx.getInstance().update(sqlUpdateEffectableTime);
		}
		else {
			SQL sqlUpdateEffectableTime = SQL.begin().sql("insert into cm_kpi_effectable_time values( ? , ? )",1,currentTime).end();
			JdbcTemplateEx.getInstance().update(sqlUpdateEffectableTime);
		}

	}

	private void clearUserKPIHelper() {
		Calendar start = Calendar.getInstance();
		start.set( Calendar.HOUR_OF_DAY,0);
		start.set( Calendar.MINUTE, 0);
		start.set( Calendar.SECOND,0);
		
		Timestamp currentDayTime = new Timestamp(start.getTime().getTime()-INTERVAL_TIME );

		SQL clearUserKPIHelperSQL = SQL.begin().sql("delete from CM_USER_KPIHELPER where KPIHELPER_CREATE_TIME < ?",currentDayTime).end();
		JdbcTemplateEx.getInstance().update(clearUserKPIHelperSQL);
	}
	
	private List getUserKpiInfor(String positionId){
		SQL sql = SQL.begin().sql("from EfficiencyTotal as et where et.positionId=?",positionId).sql(" and et.userId is not null and " +
				"et.userId!='' and et.statDate = ?",DateUtils.getBusinessDate("0001")).end();
		List<EfficiencyTotal> list = HibernateTemplateEx.getInstance().findByHQL(sql);
		SQL sql2 = SQL.begin().sql("select up.user.userId from UserPosition as up where up.position.positionId = ?",positionId).end();
		List list2 = HibernateTemplateEx.getInstance().findByHQL(sql2);
		for(Iterator it = list.iterator();it.hasNext();){
			EfficiencyTotal efficiencyTotal = (EfficiencyTotal)it.next();
			if(lastPositionUser.containsKey(efficiencyTotal.getPositionId())){
				HashSet set = lastPositionUser.get(efficiencyTotal.getPositionId());
				if(efficiencyTotal.getUserId()==null||"".equals(efficiencyTotal.getUserId().trim()))
					continue;
				set.add(efficiencyTotal.getUserId());
			}
			else{
				HashSet set = new HashSet();
				set.add(efficiencyTotal.getUserId());
				lastPositionUser.put(efficiencyTotal.getPositionId(), set);
			}
			list2.remove(efficiencyTotal.getUserId());
		}
		for(Iterator it = list2.iterator();it.hasNext();){
			String userId = (String)it.next();
			
			EfficiencyTotal efficiencyTotal = new EfficiencyTotal();
			efficiencyTotal.setUserId(userId);
			efficiencyTotal.setPositionId(positionId);
			list.add(efficiencyTotal);
			if(lastPositionUser.containsKey(efficiencyTotal.getPositionId())){
				HashSet set = lastPositionUser.get(efficiencyTotal.getPositionId());
				if(efficiencyTotal.getUserId()==null||"".equals(efficiencyTotal.getUserId().trim()))
					continue;
				set.add(efficiencyTotal.getUserId());
			}
			else{
				HashSet set = new HashSet();
				set.add(efficiencyTotal.getUserId());
				lastPositionUser.put(efficiencyTotal.getPositionId(), set);
			}
		}
		return list;
	}
	
	public List getUserModelKpiList(List list,boolean isGroup,String positionId){
		List helperList = new ArrayList(list.size());
		Map caseCountAndAmountMap = new HashMap();
		Map noDealCountAndAmountMap = new HashMap();
		Map<String,Integer> acctCountMap = new HashMap<String,Integer>();
		Map<String,Integer> noDealAcctCountMap = new HashMap<String,Integer>();
		if(!isGroup){
//			for(Iterator<String> it = lastPositionUser.keySet().iterator();it.hasNext();){
//				String key = it.next();
				HashSet userIds = lastPositionUser.get(positionId);
				if(userIds!=null&&userIds.size()>0){
					caseCountAndAmountMap = getCaseAndAmountCount(userIds,positionId);
					noDealCountAndAmountMap = getNoDealCountAndAmount(userIds,positionId);
					acctCountMap = getAcctCount(userIds, positionId);
					noDealAcctCountMap = getNoDealAcct(userIds, positionId);
				}
		}
		else{
				caseCountAndAmountMap = getCaseCountAmountGroup(positionId);
				noDealCountAndAmountMap = getCaseCountAmountGroup(positionId);
				acctCountMap = getCaseCountAmountGroup(positionId);
				caseCountAndAmountMap = getCaseCountAmountGroup(positionId);
		}
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMM");
		String month = simpleDateFormat.format(DateUtils.getBusinessDate("0001"));
		for(Iterator it = list.iterator();it.hasNext();){
			//同岗位同用户可能多个队列，因此可能多个efficiency， 用户的案件层总数，总金额，账户层总数，总金额只需统计一次
			//用户的案件层未处理总数，总金额，账户层未处理总数，总金额只需统计一次
			EfficiencyTotal efficiency = (EfficiencyTotal)it.next();
			String userId = efficiency.getUserId();
			KpiHelperForUser kpiHelperForUser;
			kpiHelperForUser=getKpiHelperForUser(helperList,userId);
			if(kpiHelperForUser==null) {
			   kpiHelperForUser= new KpiHelperForUser();
			   
			   if(caseCountAndAmountMap.containsKey(userId)){
					Map caseCountAndAmount = (Map)caseCountAndAmountMap.get(userId);
					if(caseCountAndAmount.containsKey("caseCount"))
						kpiHelperForUser.setCaseCount((Integer)caseCountAndAmount.get("caseCount"));
					else
						kpiHelperForUser.setCaseCount(0);
					if(caseCountAndAmount.containsKey("currBalance"))
						kpiHelperForUser.setCaseAmount((BigDecimal)caseCountAndAmount.get("currBalance"));
					else
						kpiHelperForUser.setCaseAmount(BigDecimal.ZERO);
				}
				if(noDealCountAndAmountMap.containsKey(userId)){
					Map noDealCountAndAmount = (Map)noDealCountAndAmountMap.get(userId);
					if(noDealCountAndAmount.containsKey("noDealCount"))
						kpiHelperForUser.setUnDealCount((Integer)noDealCountAndAmount.get("noDealCount"));
					else
						kpiHelperForUser.setUnDealCount(0);
					if(noDealCountAndAmount.containsKey("currBalance"))
						kpiHelperForUser.setUnDealAmount((BigDecimal)noDealCountAndAmount.get("currBalance"));
					else
						kpiHelperForUser.setUnDealAmount(BigDecimal.ZERO);
				}
				kpiHelperForUser.setUserId(userId);
				kpiHelperForUser.setPositionId(efficiency.getPositionId());
				
				//账户层
				int accountCount = 0;
				if(acctCountMap.containsKey(userId))
					accountCount = acctCountMap.get(userId);
				kpiHelperForUser.setAccountCount(accountCount);
				
				int noDealAcctCount = 0;
				if(noDealAcctCountMap.containsKey(userId))
					noDealAcctCount = noDealAcctCountMap.get(userId);
				kpiHelperForUser.setNoDealAcctCount(noDealAcctCount);
				
				kpiHelperForUser.setNoDealAcctAmount(kpiHelperForUser.getUnDealAmount());
				//当月案件层信息
				Object[] object = null;
				if(userId!=null&&!"".equals(userId)){
					object = getKpiThisMonth4User(userId,efficiency.getPositionId(),month);
				}
				if(object!=null&&object.length>0){
					if(object[0]!=null)
						kpiHelperForUser.addDealAmountOfMonth((BigDecimal)object[0]);
					if(object[1]!=null)
						kpiHelperForUser.addDealCountOfMonth((Integer)object[1]);
					if(object[2]!=null)
						kpiHelperForUser.setEffectableCaseCountOfMonth((Integer)object[2]);
					if(object[3]!=null)
						kpiHelperForUser.setPayAmountOfMonth((BigDecimal)object[3]);
					if(object[4]!=null)
						kpiHelperForUser.setPayCountOfMonth((Integer)object[4]);
				}
				//当月账户层信息
				if(object!=null){
					if(object[5]!=null)
						kpiHelperForUser.setDealAcctCountOfMonth((Integer)object[5]);
					if(object[6]!=null)
						kpiHelperForUser.setDealAcctAmountOfMonth((BigDecimal)object[6]);
					if(object[7]!=null)
						kpiHelperForUser.setEffectableAcctCountOfMonth((Integer)object[7]);
					if(object[8]!=null)
						kpiHelperForUser.setPayAcctCountOfMonth((Integer)object[8]);
					if(object[9]!=null)
						kpiHelperForUser.setPayAcctAmountOfMonth((BigDecimal)object[9]);
				}
				helperList.add(kpiHelperForUser);
			}
			//已处理案件层数量金额， 总的，有效的，及无效的
			kpiHelperForUser.setDealAmount(kpiHelperForUser.getDealAmount().add(efficiency.getDealAmount()));
			kpiHelperForUser.setDealCount(kpiHelperForUser.getDealCount()+efficiency.getDealCount());
//			kpiHelperForUser.setUnDealCount(efficiency.getUnsettledCount());
//			kpiHelperForUser.setUnDealAmount(efficiency.getUnsettledAmount());
			/*
			 * 组模式需用到字段
			 */
			kpiHelperForUser.setEffectableCount(kpiHelperForUser.getEffectableCount()+efficiency.getEffectableCount());
			kpiHelperForUser.setNoneffectiveCount(kpiHelperForUser.getNoneffectiveCount()+efficiency.getNoneffectiveCount());
			kpiHelperForUser.setDealEffectableAmount(kpiHelperForUser.getDealEffectableAmount().add(efficiency.getDealEffectableAmount()));
			kpiHelperForUser.setDealNoneffectiveAmount(kpiHelperForUser.getDealNoneffectiveAmount().add(efficiency.getDealNoneffectiveAmount()));
			
			
			/**
			 * 20100909绩效信息查看新增字段
			 */
		    //已处理账户层数量，金额
			kpiHelperForUser.setDealAcctCount(kpiHelperForUser.getDealAcctCount()+efficiency.getDealAcctCount());
			kpiHelperForUser.setDealAcctAmount(kpiHelperForUser.getDealAcctAmount().add(efficiency.getDealAcctAmount()));
			

			
		}
		return helperList;
	}
	/**
	 * 取案件数、案件总金额
	 * @param userIds
	 * @param key
	 * @return
	 */
	public Map getCaseAndAmountCount(HashSet userIds,String key){
		Map caseCountAndAmountMap = new HashMap();
		SQL sql = SQL.begin().sql("select count(caseSum.case_id) as caseCount,sum(caseSum.TOTAL_OD_AMT) as currBalance," +
				"caseSum.curr_user_id as userId " +
				" from cm_case_sum as caseSum where " +
				"caseSum.curr_user_id ").in(userIds)
				.sql(" and caseSum.curr_Position_Id =?",key)
				.sql(" and caseSum.UPDATE_FLAG <> ?","D")
				.sql(" group by caseSum.curr_user_id").end();
		List caseCountAndAmount = JdbcTemplateEx.getInstance().find(sql);
		for(Iterator it1 = caseCountAndAmount.iterator();it1.hasNext();){
			Map map =(Map) it1.next();
			String userId = (String)map.get("userId");
			Map map1 = new HashMap (2);
			map1.put("caseCount", map.get("caseCount"));
			map1.put("currBalance", map.get("currBalance"));
			caseCountAndAmountMap.put(userId, map1);
		}
		return caseCountAndAmountMap;
	}
	
	/**
	 * 取未被处理案件数、案件金额
	 * @param userIds
	 * @param key
	 * @return
	 */
	public Map getNoDealCountAndAmount(HashSet userIds,String key){
		Map noDealCountAndAmountMap = new HashMap();
		Date nowBussinessDate = DateUtils.getBusinessDate("0001");
		SQL sql1 = SQL.begin().sql("select count(caseSum.case_id) as noDealCount,sum(caseSum.TOTAL_OD_AMT) as currBalance, " +
				" caseSum.curr_user_id as userId from cm_case_sum as caseSum " +
				"where caseSum.curr_user_id ").in(userIds)
				            .sql(" and caseSum.UPDATE_FLAG <> ?","D")
							.sql(" and caseSum.curr_Position_Id =?",key)
							.sql(" and (caseSum.act_To_Work_Date<=?",nowBussinessDate)
							.sql(" or caseSum.act_to_work_date is null) group by caseSum.curr_user_id").end();
		List noDealCountAndAmounts = JdbcTemplateEx.getInstance().find(sql1);

		for(Iterator it2 = noDealCountAndAmounts.iterator();it2.hasNext();){
			Map map =(Map) it2.next();
			String userId = (String)map.get("userId");
			Map map1 = new HashMap (2);
			map1.put("noDealCount", map.get("noDealCount"));
			map1.put("currBalance", map.get("currBalance"));
			noDealCountAndAmountMap.put(userId, map1);
		}
		return noDealCountAndAmountMap;
	}
	/**
	 * 取账户数
	 * @param userIds 用户ID
	 * @param positionId	岗位ID
	 * @return
	 */
	public Map<String,Integer> getAcctCount(HashSet userIds,String positionId){
		Map<String,Integer> acctCountMap = new HashMap<String, Integer>();
		SQL sql = SQL.begin().sql("select count(acct_entity_id) as acctCount,curr_user_id as userId from ")
							 .sql(" (select acct_entity_id,case_id from cm_account)  account left join ")
							 .sql("(select case_id,curr_user_id ,update_flag from cm_case_sum ")
							 .sql("where curr_user_id ").in(userIds)							 
							 .sql(" and curr_position_id =?",positionId).sql(") caseSum")
							 .sql(" on (account.case_id = caseSum.case_id) where caseSum.case_id is not null ")
							 .sql(" and caseSum.UPDATE_FLAG <> ?","D")
							 .sql("group by curr_user_id").end();
		List acctCountAndAmount = JdbcTemplateEx.getInstance().find(sql);
		for(Iterator it = acctCountAndAmount.iterator();it.hasNext();){
			Map map =(Map) it.next();
			String userId = (String)map.get("userId");
			Integer acctCount = (Integer)map.get("acctCount");
			acctCountMap.put(userId, acctCount);
		}
		return acctCountMap;
	}
	
	/**
	 * 取未被处理账户数、账户金额
	 * @param userIds
	 * @param key
	 */
	public Map<String,Integer> getNoDealAcct(HashSet userIds,String positionId){
		Map<String,Integer> noDealAcctCountAndMap = new HashMap<String, Integer>();
		Date nowBussinessDate = DateUtils.getBusinessDate("0001");
		SQL sql = SQL.begin().sql("select count(acct_entity_id) as acctCount,curr_user_id as userId from ")
		 .sql(" (select acct_entity_id,case_id from cm_account)  account left join ")
		 .sql("(select case_id,curr_user_id ,update_flag from cm_case_sum ")
		 .sql("where curr_user_id ").in(userIds)
		 .sql(" and curr_position_id =?",positionId)
		 .sql(" and (act_To_Work_Date<=?",nowBussinessDate)
		 .sql(" or act_to_work_date is null)")
		 .sql(") caseSum")
		 .sql(" on (account.case_id = caseSum.case_id) where caseSum.case_id is not null ")
		 .sql(" and caseSum.UPDATE_FLAG <> ?","D")
		 .sql("group by curr_user_id").end();
		List acctCountAndAmount = JdbcTemplateEx.getInstance().find(sql);
		for(Iterator it = acctCountAndAmount.iterator();it.hasNext();){
			Map map =(Map) it.next();
			String userId = (String)map.get("userId");
			noDealAcctCountAndMap.put(userId, (Integer)map.get("acctCount"));
		}
		return noDealAcctCountAndMap;
	}
	/**
	 * 
	 * @param positionId
	 * @return
	 */
	public Map getCaseCountAmountGroup(String positionId){
		Map<String, Map> groupKpiInfo = new HashMap<String, Map>();
		String userId = positionId+"_GROUP";
		SQL sql = SQL.begin().sql("select count(*),sum(currBalance) from CaseSum where currUserId is null and currPositionId=?",positionId)
							.sql(" and updateFlag!=?","D").end();
		Object[] caseCountAmount = (Object[])HibernateTemplateEx.getInstance().findOneByHql(sql);
		Map map = new HashMap();
		map.put("caseCount", caseCountAmount[0]);
		map.put("currBalance", caseCountAmount[1]);
		groupKpiInfo.put(userId, map);
		return groupKpiInfo;
	}
	
	private Object[] getKpiThisMonth4User(String userId,String positionId,String month) {
		SQL sql = SQL.begin().sql("select sum(dealAmount),sum(dealCount)," +
				"sum(effectableCount),sum(payAmount),sum(payCount)" )
				.sql(" ,sum(dealAcctCount), sum(dealAcctAmount), sum(effectableAcctCount) ,sum(payAcctCount)")
				.sql(" ,sum(payAcctAmount)")
				.sql(" from EfficiencyTotal" +
				" where periodSign=?",month).end();
		if(userId==null){
			sql = sql.extend().sql(" and userId is null and positionId = ?",positionId).end();
		}
		else{
			sql = sql.extend().sql(" and positionId = ?",positionId).sql(" and userId=?",userId).end();
		}
		Object[] object = (Object[])HibernateTemplateEx.getInstance().findOneByHql(sql);
		return object;
	}
	
	/**
	 * @param list
	 * @param userId
	 * @return
	 */
	public KpiHelperForUser getKpiHelperForUser(List list, String userId) {
		KpiHelperForUser kpiHelperForUser;
		for(Iterator it=list.iterator();it.hasNext();) {
			kpiHelperForUser=(KpiHelperForUser)it.next();
			if(kpiHelperForUser.getUserId().equals(userId)) {
				return kpiHelperForUser;
			}
		}
		return null;
	}

}
