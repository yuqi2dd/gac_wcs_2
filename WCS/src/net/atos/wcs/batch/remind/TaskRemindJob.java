package net.atos.wcs.batch.remind;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.entity.litiga.LitigaCase;
import net.atos.wcs.entity.outsource.OutsourceCase;
import net.atos.wcs.entity.remind.PositionChannel;
import net.atos.wcs.entity.remind.RemindInfo;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.rule.help.RuleExecuteHelper;

import org.apache.commons.collections.map.ListOrderedMap;
import org.apache.commons.httpclient.util.DateUtil;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.Message;
import workbench.entities.generated.Position;
import workbench.entities.generated.User;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.message.MessageManager;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.utils.DateUtils;
import workbench.utils.StringUtils;

import com.atos.batch.BatchRunListener;

/**
 * 
 * 提醒批处理
 *
 */
public class TaskRemindJob extends JobTask implements GacBatchConstants{

	protected final Log logger = LogFactory.getLog(getClass());
	RuleExecuteHelper ruleExecute = null;
	
	List roleChanneList = null;
	TaskRemindHandler taskRemindHandler = null;
	HashMap<String,String> csPositon = null;
	HashMap<String,String> remindMap = null;
	//EnumMeta remindInfoList = EnumLoader.getInstance().loadByName("remindInfoList");
	Date currdate = null;
	
	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void taskRemindJob(ApplicationContext ctx) throws Exception{
		this.setSeq(3111);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_TASK_REMIND);
		this.setTaskName(GacBatchConstants.JOB_TASK_REMIND);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_TASK_REMIND,
				 SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_TASK_REMIND,
				 SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	
	@Override
	public void run(JobExecutionContext context) throws Exception {
		currdate = getBizDate("0001");
		ruleExecute = RuleExecuteHelper.getInstance();
		taskRemindHandler = TaskRemindHandler.getInstance();
		roleChanneList = taskRemindHandler.getRoleChannel();
		csPositon = taskRemindHandler.getCsPosition();
		remindMap = taskRemindHandler.getRemindContent();
		addMessage("开始生成提醒。。。。");
		
		//实地提醒
		addMessage("开始生成实地催收提醒。。。。");
		
		handlerFiledRemind();
		//外包提醒
		addMessage("开始生成外包催收提醒。。。。");
		
		handlerOutsorceRemind();
		//诉讼提醒
		addMessage("开始生成外包催收提醒。。。。");
		
		handlerLitigRemind();
//		//发送短信
		addMessage("开始生成提醒短信。。。。");
		
		taskRemindHandler.genarateSms();
		addMessage("提醒生成完成");
		addMessage("开始生成外包公司申请上月的服务费结算提醒。。。。");
		handlerAgentRemind();
		addMessage("外包公司申请上月的服务费结算提醒完成");
		
	}
	
	
	
	private void handlerAgentRemind() {
		// TODO Auto-generated method stub
		SQL paramSql = SQL.begin().sql("select  ssp.param_value from sm_system_param ssp where ssp.param_name ='AGENT_REMIND_DAY' ").end();
		List paramList = JdbcTemplateEx.getInstance().find(paramSql);
		String remindDay = "";
		if(paramList!=null&&paramList.size()>0){
			Map map=(Map) paramList.get(0);
			remindDay=map.get("param_value")==null?null:(String)map.get("param_value");
		}
		if(!StringUtils.isNullOrEmpty(remindDay)){
			java.util.Calendar c = DateUtils.getCalendar(getBizDate("0001"));
			int day = c.get(java.util.Calendar.DAY_OF_MONTH);
			
			if(remindDay.equals(""+day)){//业务日期为配置的每月几号，则发送站内消息
				c.add(java.util.Calendar.MONTH, -1);
				String month =DateUtil.formatDate(c.getTime(), "yyyy-MM");
				SQL sql= SQL.begin().sql("select to_char(fee.settle_date,'yyyy-MM') ,info.agent_name AGENTNAME,info.position_id POSITIONID from pm_agent_commission_fee fee left join bd_agent_infomation info on info.agent_id = fee.agent_code where fee.settle_state ='N' ")
						            .sql(" and to_char(fee.settle_date,'yyyy-MM')= ? and fee.state ='T' group by to_char(fee.settle_date,'yyyy-MM'),info.position_id ,info.agent_name",month).end();
			
				List l = JdbcTemplateEx.getInstance().find(sql);
				if(l!=null&&!l.isEmpty()){
					
					for (Iterator iter = l.iterator(); iter.hasNext();) {
						Set<String> uniqueReceiverIds = new HashSet();
						ListOrderedMap orderedMap = (ListOrderedMap) iter.next();
						String positionId = orderedMap.get("POSITIONID")==null?null:orderedMap.get("POSITIONID").toString();
						String agentName = orderedMap.get("AGENTNAME")==null?null:orderedMap.get("AGENTNAME").toString();
						if(!StringUtils.isNullOrEmpty(positionId)&&!StringUtils.isNullOrEmpty(agentName)){
							SQL userSql = SQL.begin().sql("select USER_ID from SM_USER_POSITION p where exists (select 1 from sm_user u where u.user_id = p.user_id) and p.POSITION_ID = ? ",positionId).end();
							List<Map> userIds =JdbcTemplateEx.getInstance().find(userSql);
							for(Map receiverId : userIds){
								uniqueReceiverIds.add(receiverId.get("USER_ID").toString());
							}
							if(!uniqueReceiverIds.isEmpty()){
								User user = (User) HibernateTemplateEx.getInstance().get(User.class, "SYSTEM");
								Message m = new Message();
								m.setMessageTitle("服务费结算申请提醒");
								m.setSender(user);
								m.setMessageBody(agentName+"公司，您在"+month+"的服务费尚未提交核对申请，请尽快提交，谢谢！");
								m.setCreateTime(DateUtils.getSysTimestamp());
							//adjust.g
								MessageManager.getInstance().insertMessage("SYSTEM", uniqueReceiverIds,m);
							}
						}
						
						uniqueReceiverIds.clear();
					}
					
				}
			}
		}
	}

	public void handlerFiledRemind(){
		List filedList = taskRemindHandler.prepareFiledTaskInfo();
		try{
			List fieldCsList = taskRemindHandler.getAreaCSUser(RemindConstant.FIELD_CATEGORY);
			RuTask ruTask = null;
			Integer overdueDD = null;
			String contractNo;
			String stateNme;
			String cityNme;
			String remindQue;
			String partnerName;
			String regionCde;
			String riskLevel;
			List reginCs = new ArrayList(); 
			for (Iterator iterator = filedList.iterator(); iterator.hasNext();) {
				
				Object[] o = (Object[]) iterator.next();
				ruTask = (RuTask) o[0];
				overdueDD = (Integer) o[1];
				contractNo = (String) o[2];
				stateNme = (String) o[3];
				cityNme = (String) o[4];
				partnerName = (String) o[5];
				regionCde = (String) o[6];
				riskLevel = (String)o[7];
				remindQue = ruleExecute.calcFiledRemindTask(ruTask, overdueDD,riskLevel);
				
				if(remindQue != null && remindQue != ""){
					reginCs = taskRemindHandler.getReginCS(fieldCsList, regionCde);
					HashMap<String,Object> map = new HashMap<String, Object>();
					map.put("taskId", ruTask.getTaskId());
					map.put("caseId", ruTask.getCaseId());
					map.put("overdueDD", overdueDD);
					map.put("contractNo", contractNo);
					map.put("stateNme", stateNme);
					map.put("cityNme", cityNme);
					map.put("remindQue", remindQue);
					map.put("userPosition", ruTask.getPositionId());
					map.put("userId", ruTask.getUserId());
					map.put("custName", partnerName);
					map.put("csInfo", reginCs);
					saveRemind(map);
				}
			}
		}catch (Exception e) {
			
			addMessage("生成实地催收提醒异常");
			
			logger.error("生成实地催收提醒异常",e);
			throw Exceptions.source(e);
		}
		filedList.clear();
	}
	
	public void handlerOutsorceRemind(){
		List outsorceList = taskRemindHandler.prepareOutsorceTaskInfo();
		try{
			//String csPositionId = csPositon.get(RemindConstant.OUT_CS_POSITION);
			List outCSList = taskRemindHandler.getAreaCSUser(RemindConstant.OUT_CATEGORY);
			OutsourceCase outCase = null;
			Integer overdueDD = null;
			String contractNo;
			String stateNme;
			String cityNme;
			String remindQue;
			String regionCde;
			String partnerName;
			List reginCs = new ArrayList(); 
			
			for (Iterator iterator = outsorceList.iterator(); iterator.hasNext();) {
				Object[] o = (Object[]) iterator.next();
				outCase = (OutsourceCase) o[0];
				overdueDD = (Integer) o[1];
				contractNo = (String) o[2];
				stateNme = (String) o[3];
				cityNme = (String) o[4];
				regionCde = (String) o[5];
				partnerName = (String) o[6];
				remindQue = ruleExecute.calcOutcaseRemindTask(outCase, overdueDD);
				
				if(remindQue != null && remindQue != ""){
					reginCs = taskRemindHandler.getReginCS(outCSList, regionCde);
					HashMap<String,Object> map = new HashMap<String, Object>();
					map.put("taskId", outCase.getTaskId());
					map.put("caseId", outCase.getCaseId());
					map.put("overdueDD", overdueDD);
					map.put("contractNo", contractNo);
					map.put("stateNme", stateNme);
					map.put("cityNme", cityNme);
					map.put("remindQue", remindQue);
					map.put("userPosition", outCase.getPositionId());
					map.put("custName", partnerName);
					map.put("csInfo", reginCs);
					//map.put("csPositon", csPositionId);
					saveRemind(map);
				}
			}
		}catch (Exception e) {
			addMessage("生成外包催收提醒异常");
			logger.error("生成外包催收提醒异常",e);
			throw Exceptions.source(e);
		}
		outsorceList.clear();
	}
	
	public void handlerLitigRemind(){
		List litCaseList = taskRemindHandler.prepareLitigTaskInfo();
		try{
			//String csPositionId = csPositon.get(RemindConstant.LIT_CS_POSITION);
			List litCSList = taskRemindHandler.getAreaCSUser(RemindConstant.LIT_CATEGORY);
			LitigaCase litCase = null;
			Integer overdueDD = null;
			String remindQue = null;
			String contractNo;
			String stateNme;
			String cityNme;
			String regionCde;
			String partnerName;
			Date repossInDate;
			List reginCs = new ArrayList();
			
			for (Iterator iterator = litCaseList.iterator(); iterator.hasNext();) {
				Object[] o = (Object[]) iterator.next();
				litCase = (LitigaCase) o[0];
				overdueDD = (Integer) o[1];
				contractNo = (String) o[2];
				stateNme = (String) o[3];
				cityNme = (String) o[4];
				regionCde = (String) o[5];
				partnerName = (String) o[6];
				repossInDate = (Date) o[7];
				remindQue = ruleExecute.calcLitigaCaseRemindTask(litCase, overdueDD,repossInDate);
				
				if(remindQue != null && remindQue != ""){
					reginCs = taskRemindHandler.getReginCS(litCSList, regionCde);
					HashMap<String,Object> map = new HashMap<String, Object>();
					map.put("taskId", litCase.getTaskId());
					map.put("caseId", litCase.getCaseId());
					map.put("overdueDD", overdueDD);
					map.put("contractNo", contractNo);
					map.put("stateNme", stateNme);
					map.put("cityNme", cityNme);
					map.put("remindQue", remindQue);
					map.put("userPosition", litCase.getPositionId());
					map.put("custName", partnerName);
					map.put("csInfo", reginCs);
					//map.put("csPositon", csPositionId);
					saveRemind(map);
				}
			}
		}catch (Exception e) {
			addMessage("生成诉讼催收提醒异常");
			
			logger.error("生成诉讼催收提醒异常",e);
			throw Exceptions.source(e);
		}
		litCaseList.clear();
	}
	
	
	private void saveRemind(final HashMap<String,Object> map) {
		final HashMap<String,String> remindContent = 
			taskRemindHandler.genarateRemind(map,remindMap);
		HibernateTemplateEx.getInstance().runInTransaction(
				new HibernateRunnable() {
					public Object doInHibernate(Session session)
							throws HibernateException {
						
						String csRemind = remindContent.get("csRemind");
						String userRemind = remindContent.get("userRemind");
						String userId = map.get("userId") == null ? null : map.get("userId").toString();
						List csInfo = map.get("csInfo") == null? null : (List)map.get("csInfo");
						String ccPosition = map.get("userPosition") == null ? "" : map.get("userPosition").toString();
						for (Iterator iterator = roleChanneList.iterator(); iterator
								.hasNext();) {
							PositionChannel psChannel = (PositionChannel) iterator
									.next();
							
							//催收员提醒
							if(ccPosition.equals(psChannel.getPositionId())){
								RemindInfo remindInfo = new RemindInfo();
								remindInfo.setCaseId(map.get("caseId").toString());
								remindInfo.setStatus("N");
								remindInfo.setTaskId(map.get("taskId").toString());
								remindInfo.setTaskCategoryId(map.get("remindQue").toString());
								remindInfo.setContent(userRemind);
								remindInfo.setRemindType(psChannel.getChannel());
								remindInfo.setCreateDate(currdate);
								remindInfo.setTaskPositionId(ccPosition);
								if(userId == null){
									remindInfo.setModuleType("group");
								}else{
									remindInfo.setUserId(userId);
									remindInfo.setModuleType("user");
								}
								remindInfo.setPositionId(ccPosition);
								HibernateTemplateEx.getInstance().save(remindInfo);
							}
							//专员提醒
							if(csInfo == null )
								continue;
							for (Iterator iter = csInfo.iterator(); iter.hasNext();) {
								ListOrderedMap orderedMap = (ListOrderedMap) iter.next();
								if(orderedMap.get("POSITION_ID").toString().equals(psChannel.getPositionId())){
									RemindInfo remindInfo = new RemindInfo();
									remindInfo.setCaseId(map.get("caseId").toString());
									remindInfo.setStatus("N");
									remindInfo.setTaskId(map.get("taskId").toString());
									remindInfo.setTaskCategoryId(map.get("remindQue").toString());
									remindInfo.setContent(csRemind);
									remindInfo.setRemindType(psChannel.getChannel());
									remindInfo.setCreateDate(currdate);
									remindInfo.setUserId(orderedMap.get("USER_ID").toString());
									remindInfo.setModuleType("user");
									remindInfo.setTaskPositionId(ccPosition);
									remindInfo.setPositionId(orderedMap.get("POSITION_ID").toString());
									HibernateTemplateEx.getInstance().save(remindInfo);
								}
							}
						}
						return null;
					}
				});
	}

}
