package net.atos.wcs.batch.remind;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import net.atos.wcs.entity.remind.RemindInfo;
import net.atos.wcs.sms.service.CCSMSService;

import org.apache.commons.collections.map.ListOrderedMap;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.entities.generated.User;
import workbench.utils.DateUtils;

public class TaskRemindHandler extends EntityDao{
	protected final Log logger = LogFactory.getLog(getClass());
	
	private static TaskRemindHandler _inst;
	private static Object _obj = new Object();
	
	public static TaskRemindHandler getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new TaskRemindHandler();
			}
		}
		return _inst;
	}
	
	public List prepareFiledTaskInfo(){
		SQL taskSql = SQL.begin()
		.sql("select task,ccs.overdueDD,ccs.contractNo,ccs.stateNme,ccs.cityNme,ccs.businessPartnerName,ccs.regionCde,ccs.riskLevel from RuTask task ,TaskCategory tc,  ")
		.sql(" CaseSumNew ccs where task.caseId = ccs.caseId and task.taskCategoryId = tc.taskCategoryId and task.closedTime is null and tc.caseTypeId = 'FIELD_COLL'").end();
		List queryList = HibernateTemplateEx.getInstance().findByHQL(taskSql);
		return queryList;
	}
	
	public List prepareOutsorceTaskInfo(){
		SQL taskSql = SQL.begin()
		.sql("select outCase,casesum.overdueDD,casesum.contractNo,casesum.stateNme,casesum.cityNme,casesum.regionCde,casesum.businessPartnerName from OutsourceCase outCase, CaseSumNew casesum where outCase.caseId = casesum.caseId ")
		.sql(" and outCase.status = 'A'").end();
		List queryList = HibernateTemplateEx.getInstance().findByHQL(taskSql);
		return queryList;
	}
	
	public List prepareLitigTaskInfo(){
		SQL taskSql = SQL.begin()
		.sql("select liti,casesum.overdueDD,casesum.contractNo,casesum.stateNme,casesum.cityNme,casesum.regionCde,casesum.businessPartnerName,casesum.repossDate from LitigaCase liti, CaseSumNew casesum where liti.caseId = casesum.caseId ")
		.sql(" and liti.status = 'A'").end();
		List queryList = HibernateTemplateEx.getInstance().findByHQL(taskSql);
		return queryList;
	}
	
	public List getAreaCSUser(String taskCategory){
		HashMap<String,String> csArea = new HashMap<String, String>();
		SQL sql = SQL
		.begin()
		.sql("select USER_ID,AREA_CODE,POSITION_ID from CT_CSUSER_AREA WHERE TASK_CATEGORY =?",taskCategory).end();
		List list = getJdbcTemplateEx().find(sql);
//		for (Iterator iter = list.iterator(); iter.hasNext();) {
//			ListOrderedMap orderedMap = (ListOrderedMap) iter.next();
//			csArea.put(orderedMap.get("AREA_CODE").toString(), orderedMap.get("USER_ID").toString()+"$"+orderedMap.get("POSITION_ID").toString());
//		}
		return list;
	}
	
	public HashMap<String,String> getCsPosition(){
		HashMap<String,String> csPositon = new HashMap<String, String>();
		SQL sql = SQL
		.begin()
		.sql("SELECT PARAM_NAME,PARAM_VALUE FROM SM_SYSTEM_PARAM WHERE PARAM_NAME IN(?,?) AND ISVALID = 'Y'",RemindConstant.OUT_CS_POSITION,RemindConstant.LIT_CS_POSITION).end();
		List list = getJdbcTemplateEx().find(sql);
		for (Iterator iter = list.iterator(); iter.hasNext();) {
			ListOrderedMap orderedMap = (ListOrderedMap) iter.next();
			csPositon.put(orderedMap.get("PARAM_NAME").toString(), orderedMap.get("PARAM_VALUE").toString());
		}
		return csPositon;
	}
	
	public List getRoleChannel() {
		SQL roleChannelSql = SQL.begin().sql(
				" from PositionChannel rc ").end();
		List queryList = HibernateTemplateEx.getInstance().findByHQL(
				roleChannelSql);
		return queryList;
	}
	
	public HashMap<String,String> getRemindContent(){
		HashMap<String,String> remindMap = new HashMap<String, String>();
		SQL remindSql = SQL.begin().sql(" select QUE_CATEGORY,REMIND_INFO from ct_remind where REMIND_INFO is not null ").end();
		List queryList = JdbcTemplateEx.getInstance().find(remindSql);
		for (Iterator iter = queryList.iterator(); iter.hasNext();) {
			ListOrderedMap orderedMap = (ListOrderedMap) iter.next();
			remindMap.put(orderedMap.get("QUE_CATEGORY").toString(), orderedMap.get("REMIND_INFO").toString());
		}
		return remindMap;
	}
	
	public HashMap<String,String> genarateRemind(HashMap<String,Object> paramMap,HashMap<String,String> remindListMap){
		HashMap<String,String> remindMap  = new HashMap<String, String>();
		StringBuffer content = new StringBuffer();
		content.append("合同号为");
		content.append(paramMap.get("contractNo").toString());
		content.append("客户为"+paramMap.get("custName").toString()+"的");
		//content.append("所在地为"+paramMap.get("stateNme").toString()+paramMap.get("cityNme").toString());
		//content.append(" 的案件已逾期"+paramMap.get("overdueDD").toString()+"天，");
		String remindcontent = genarateEndRemind(paramMap.get("remindQue").toString(),content.toString(),remindListMap);
		remindMap.put("userRemind", remindcontent);
		remindMap.put("csRemind", remindcontent+"请跟进催收员提交报告！");
		return remindMap;
	}
	
	public String genarateEndRemind(String remindQue,String remind,HashMap<String,String> remindListMap){
		String endRemind = "";
		endRemind = remindListMap.get(remindQue);
		if(endRemind != null)
			endRemind = endRemind.replaceAll("XX", remind);
		return endRemind;
	}
	
	public void genarateSms(){
		String currentDt = DateUtils.getBusinessDate("yyyy-MM-dd", "0001");
		SQL taskSql = SQL.begin()
		.sql(" from RemindInfo rinfo where rinfo.moduleType = 'user' and rinfo.remindType = '1'")
		.sql("  and to_char(rinfo.createDate,'yyyy-mm-dd') =? ",currentDt).end();
		List smsRemindList = HibernateTemplateEx.getInstance().findByHQL(taskSql);
		for (Iterator iter = smsRemindList.iterator(); iter.hasNext();) {
			final RemindInfo rmInfo = (RemindInfo) iter.next();
			try{
				HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
					public Object doInHibernate(Session session) throws HibernateException {
						synSms(rmInfo);
						rmInfo.setSmsIssend("Y");
						EntityManager.getInstance().saveOrUpdate(rmInfo);
						return null;
					}
				});
			}catch (Exception e) {
				logger.error("remind sms send error",e);
			}
		}
	}
	
	public boolean synSms(RemindInfo remindInfo){
		CCSMSService smsService = new CCSMSService();
		User user = (User) HibernateTemplateEx.getInstance().load(User.class, remindInfo.getUserId());
		if(user.getPhoneNum() != null && !"".equals(user.getPhoneNum())){
			smsService.actRemindSendSMS(remindInfo.getContent(), user.getPhoneNum(), user.getUserNameCn(),remindInfo.getCaseId());
			return true;
		}else{
			return false;
		}
	}
	
	public List<String> getReginCS(List csList,String reginCode){
		ArrayList reginCs = new ArrayList();
		if(csList == null)
			return null;
		for (Iterator iter = csList.iterator(); iter.hasNext();) {
			ListOrderedMap orderedMap = (ListOrderedMap) iter.next();
			if(reginCode.equals(orderedMap.get("AREA_CODE").toString())){
				reginCs.add(orderedMap);
			}
			//csArea.put(orderedMap.get("AREA_CODE").toString(), orderedMap.get("USER_ID").toString()+"$"+orderedMap.get("POSITION_ID").toString());
		}
		
		return reginCs;
	}
	
}
