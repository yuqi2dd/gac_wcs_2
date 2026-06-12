package net.atos.wcs.infoRepair.service;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.collectioncode.CollectionCode;
import net.atos.wcs.entity.collectioncode.CustCollection;
import net.atos.wcs.entity.collectioncode.SysCollection;

import org.apache.commons.collections.map.ListOrderedMap;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.entities.generated.Message;
import workbench.entities.generated.Position;
import workbench.entities.generated.User;
import workbench.functions.message.MessageManager;
import workbench.utils.DateUtils;
import workbench.utils.StringUtils;

public class OutInfRepairHandler extends EntityDao {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public static String CATEGORY_TYPE = "INF_REPAIR_OUT";
	public static String PRE_OUT_CATEGORY = "PRE_OUTINF";
	public static String COLLECTION_CODE_QUIT = "OSQT";
	public static String INFO_REVIEW_CATEGORY =	"INFO_REVI";
	public static String INFO_REC_PORISIONT = "INFO_REC_POSITION";
	private static OutInfRepairHandler _inst;
	private static Object _obj = new Object();
	
	public static OutInfRepairHandler getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new OutInfRepairHandler();
			}
		}
		return _inst;
	}
	
	//不在专员管理的区域代码
		public String csUserManagerArea(String userId,String positionId){
			StringBuffer areaCode = new StringBuffer();
			SQL sql = SQL
			.begin()
			.sql("select REGION_CODE FROM CT_REGION CR WHERE CR.REGION_CODE NOT IN (SELECT AREA_CODE FROM CT_CSUSER_AREA WHERE TASK_CATEGORY = ? AND USER_ID = ? AND POSITION_ID = ?",OutInfRepairHandler.CATEGORY_TYPE,userId,positionId)
			.sql(")").end();
			List sqlResultList = JdbcTemplateEx.getInstance().find(sql);
			for (Iterator iter = sqlResultList.iterator(); iter.hasNext();) {
				ListOrderedMap aCode = (ListOrderedMap) iter.next();
				areaCode.append(aCode.get("REGION_CODE").toString());
				areaCode.append(";");
			}
			return areaCode.toString();
		}
		
		
		public void doSysCollection(CollectionCode collectionCode,String userId,String positionId,String caseId,String taskId,String contractNo){
			SysCollection sysCollection = new SysCollection();
			sysCollection.setCollectionCodeId(collectionCode.getCollectionCodeId());
			sysCollection.setCollectionCodeName(collectionCode.getCollectionCodeName());
			sysCollection.setCollectionCodeComment(collectionCode.getCollectionCodeComment());
			sysCollection.setCollectionUser(userId);
			sysCollection.setContractNo(contractNo);
			sysCollection.setPositionId(positionId);
			sysCollection.setCaseId(caseId);
			sysCollection.setTaskId(taskId);
			sysCollection.setCommitDate(DateUtils.getSysDate());
			HibernateTemplateEx.getInstance().save(sysCollection);
		}
		
		public CollectionCode getCollection(String cCode){
			SQL sql = SQL
			.begin()
			.sql(" from CollectionCode cc where cc.collectionCodeName = ?",cCode).end();
			return (CollectionCode) HibernateTemplateEx.getInstance().findOneByHql(sql);
		}
		
		//信息修复成功推送消息通知
		public String infRepairSendMsg(CaseSumNew casesum,CustCollection custCollection){
			User user = (User) HibernateTemplateEx.getInstance().get(User.class, "SYSTEM");
			//1. 根据caseId去th_ru_task查找任务负责人
			SQL sql = SQL.begin().sql("select user_id,position_id,task_id from th_ru_task  where case_id=? and task_category_id not in ('SKIP_TRACE','INFO_REVI') and closed_time is null", casesum.getCaseId()).end();
			List<Map> list = JdbcTemplateEx.getInstance().find(sql);
			Set<String> uniqueReceiverIds = new HashSet();
			for (Object object : list) {
				Map<?, ?> map = (Map<?, ?>) object;
				String userId = map.get("user_id") != null ? map.get("user_id").toString() : null;
				String positionId = map.get("position_id").toString();
				String taskId = map.get("task_id").toString();
				if(userId != null && !"".equals(userId)){
					uniqueReceiverIds.add(userId);
				}else{
					//获取岗位下的用户
					Position positions = (Position)EntityManager.get(Position.class, positionId);
					Set userSet = positions.getUsers();
					for (Object objects : userSet) {
						User puser = (User) objects;
						uniqueReceiverIds.add(puser.getUserId());
					}
				}
			}
			//发送给信息修复岗--发送根据配置的岗位
			String p = getValidValue(INFO_REC_PORISIONT);
			if(!StringUtils.isNullOrEmpty(p)){
				String[] ps = p.split(",");
				for (String string : ps) {
					Position positions = (Position)EntityManager.get(Position.class, string);
					if(positions!=null){
						Set userSet = positions.getUsers();
						for (Object objects : userSet) {
							User puser = (User) objects;
							uniqueReceiverIds.add(puser.getUserId());
						}
					}
				}
			}
			if(!uniqueReceiverIds.isEmpty() && list.size() > 0){
					Message m = new Message();
					m.setMessageTitle("信息修复提醒");
					m.setSender(user);
					m.setMessageBody("合同号："+ casesum.getContractNo() + "，车主姓名：" + casesum.getBusinessPartnerName() + "，日期：" +custCollection.getCreateDatetime() + "，内容：" + custCollection.getCollectionUser()  + "，" +  custCollection.getCollectionComment());
					m.setCreateTime(DateUtils.getSysTimestamp());
					//adjust.g
					MessageManager.getInstance().insertMessage("SYSTEM", uniqueReceiverIds,m);
			}
			return "";
		}
		
		
		public String getValidValue(String name){
			SQL sql = SQL.begin().sql("select PARAM_VALUE value from  sm_system_param  ssp where isvalid = 'Y' and param_name = ?" ,name).end();
			
			Map m = JdbcTemplateEx.getInstance().findFirst(sql);
			
			return m==null?"":(m.get("value")==null?"":(String)m.get("value"));
			
		}
}
