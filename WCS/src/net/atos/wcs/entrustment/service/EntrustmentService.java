package net.atos.wcs.entrustment.service;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.collectioncode.CollectionCode;
import net.atos.wcs.entity.collectioncode.SysCollection;
import net.atos.wcs.entity.entrustment.CaseEntrustment;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.task.TaskConstant;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Restrictions;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;

/**
 * @author Administrator
 *
 */

public class EntrustmentService{
	
	//代管处理员查询任务列表
	public static SQL getUserTaskSQL(String taskCategoryId,String isentrustment,String regionCode,String []phoneNbr,String []businessPartnerNme,String []businessPartnerId,String []contractNo,String []dueDate,String []dueDate2,String []rentalTerms,String []od1DueDays,String []stateNme,String etStatus,String balloonResCode,String ptpBroken,String []rentalUnPaid,String paymentStatus,String []vehicleRegistrationNbr,String []mandataryUser) {
		SqlBuilder sb = SQL.begin();
		sb.sql("SELECT task.TASK_ID as taskId,(SELECT min(CET.NEWUSER_ID) FROM BD_CASE_ENTRUSTMENT cet WHERE cet.ARTCANCEL_DATE is NULL AND CET.TASK_ID= TASK.TASK_ID) as entrustmentUser,task.IS_ENTRUSTMENT as isentrustment,task.TASK_CATEGORY_ID as taskCategoryId, cc.CASE_ID as caseId, '0000' as statusID" +
				",cc.BUSINESS_PARTNER_NME as bpName,cc.TOTAL_OD_AMT as totalODAmt" +
				",contract.EXTERNAL_CONTRACT_NBR as contractNbr,cc.OVERDUE_DD as overdueDD,' ' as lstActionStatus" +
				",' ' as cityNme,task.user_id as userId,'XXX' as taskType,CC.STATE_NME as stateNme, CC.CITY_NME as cityNme,(SELECT REGION_NAME FROM CT_REGION WHERE REGION_CODE=cc.REGION_CDE) as cityRegion from TH_RU_TASK task LEFT JOIN CM_CASE_SUM cc ON task.case_id=cc.case_id");
		if(phoneNbr[1]!=null && !"".equals(phoneNbr[1])){
			sb.sql(" LEFT JOIN PHONE_VIEW BV ON CC.BUSINESS_PARTNER_ID = BV.BUSINESS_PARTNER_ID");
		}
		sb.sql(" ,CONTRACT contract,BP_INDIVIDUAL bl where task.case_id=cc.case_id and cc.CONTRACT_ID=contract.CONTRACT_ID AND cc.BUSINESS_PARTNER_ID=bl.BUSINESS_PARTNER_ID and task.closed_time is null");
		sb.sql(" and task.IS_ENTRUSTMENT=?",isentrustment);
		if(regionCode!=null && !"".equals(regionCode)){
			sb.sql(" and cc.REGION_CDE=?",regionCode);
		}
		if(taskCategoryId!=null && !"".equals(taskCategoryId)){
			String[] taskCategoryIds = taskCategoryId.split(",");
//			if(taskCategoryId.indexOf("'")==-1){
//				sb.sql(" and task.task_category_id=?",taskCategoryId);
//			}else{
//				sb.sql(" and task.task_category_id in ("+ taskCategoryId +")");
//			}
			sb.sql("and task.task_category_id ").in(taskCategoryIds);
		}else{
			sb.sql(" and task.task_category_id is null");
		}
		if(phoneNbr[1]!=null && !"".equals(phoneNbr[1])){
			if("like".equals(phoneNbr[0])){
				sb.sql(" and BV.PHONE_NBR like ?","%"+phoneNbr[1]+"%");
			}else{
				sb.sql(" and BV.PHONE_NBR=?",phoneNbr[1]);
			}
		}
		if(businessPartnerNme[1]!=null && !"".equals(businessPartnerNme[1])){
			if("like".equals(businessPartnerNme[0])){
				sb.sql(" and cc.BUSINESS_PARTNER_NME like ?","%"+businessPartnerNme[1]+"%");
			}else{
				sb.sql(" and cc.BUSINESS_PARTNER_NME=?",businessPartnerNme[1]);
			}
		}
		if(businessPartnerId[1]!=null && !"".equals(businessPartnerId[1])){
			if("like".equals(businessPartnerId[0])){
				sb.sql(" and bl.NID_NBR like ?","%"+businessPartnerId[1]+"%");
			}
			if("in".equals(businessPartnerId[0])){
				sb.sql(" and bl.NID_NBR in "+getInStr(businessPartnerId[1]));
			}
			else{
				sb.sql(" and bl.NID_NBR=?",businessPartnerId[1]);
			}
		}
		if(contractNo[1]!=null && !"".equals(contractNo[1])){
			if("in".equals(contractNo[0])){
				
				sb.sql(" and cc.CONTRACT_NO in "+getInStr(contractNo[1]));
			}else{
				sb.sql(" and cc.CONTRACT_NO=?",contractNo[1]);
			}
		}
		if(dueDate[1]!=null && !"".equals(dueDate[1])){
			if("=".equals(dueDate[0])){
				sb.sql(" and cc.OVERDUE_DD =?",dueDate[1]);
			}else{
				sb.sql(" and cc.OVERDUE_DD>=?",dueDate[1]);
			}
		}
		if(dueDate2[1]!=null && !"".equals(dueDate2[1])){
			if("".equals(dueDate2[0])){
				sb.sql(" and cc.OVERDUE_DD =?",dueDate2[1]);
			}else{
				sb.sql(" and cc.OVERDUE_DD<=?",dueDate2[1]);
			}
		}
		if(rentalTerms[1]!=null && !"".equals(rentalTerms[1])){
			sb.sql(" and cc.RENTAL_TERMS "+ rentalTerms[0] +" ?",rentalTerms[1]);
		}
		if(od1DueDays[1]!=null && !"".equals(od1DueDays[1])){
			sb.sql(" and contract.PAYMENT_DD "+od1DueDays[0]+" ?",od1DueDays[1]);
		}
		if(stateNme[1]!=null && !"".equals(stateNme[1])){
			sb.sql(" and cc.STATE_NME=?",stateNme[1]);
		}
		if(etStatus!=null && !"".equals(etStatus)){
			sb.sql(" and cc.ET_STATUS=?",etStatus);
		}
		if(balloonResCode!=null && !"".equals(balloonResCode)){
			sb.sql(" and cc.RESTRUCTURE_STATUS=?",balloonResCode);
		}
		if(ptpBroken!=null && !"".equals(ptpBroken)){
			sb.sql(" and cc.PTP_RESULT=?",ptpBroken);
		}
		if(rentalUnPaid[1]!=null && !"".equals(rentalUnPaid[1])){
			sb.sql(" and cc.RENTAL_UN_PAID "+ rentalUnPaid[0] +" ?",rentalUnPaid[1]);
		}
		if(paymentStatus!=null && !"".equals(paymentStatus)){
			sb.sql(" and cc.REQUEST_STATUS_CDE=?",ptpBroken);
		}
		if(vehicleRegistrationNbr[1]!=null && !"".equals(vehicleRegistrationNbr[1])){
			if("like".equals(vehicleRegistrationNbr[0])){
				sb.sql(" and cc.VEHICLE_REG_NBR like ?","%"+stateNme[1]+"%");
			}
			if("in".equals(vehicleRegistrationNbr[0])){
				sb.sql(" and cc.VEHICLE_REG_NBR in "+getInStr(vehicleRegistrationNbr[1]));
			}
			else{
				sb.sql(" and cc.VEHICLE_REG_NBR=?",vehicleRegistrationNbr[1]);
			}
		}
		if(mandataryUser[1]!=null&&!"".equals(mandataryUser[1])){
			if("in".equals(mandataryUser[0])){
				sb.sql(" and task.user_id in "+getInStr(mandataryUser[1]));
			}else{
				sb.sql(" and task.user_id =?",mandataryUser[1]);
			}
		}
		SQL sqlUserStr = sb.end();
		return sqlUserStr;
	}
	
	public static SQL getUsereNntrustemntSQL(String userId,String positionId) {
		SqlBuilder sb = SQL.begin();
		sb.sql("SELECT rownum,decode(task.IS_ENTRUSTMENT,'Y',CET.NEWUSER_ID,'') as entrustmentUser,task.TASK_ID as taskId,task.IS_ENTRUSTMENT as isentrustment,task.TASK_CATEGORY_ID as taskCategoryId, cc.CASE_ID as caseId, '0000' as statusID,cc.BUSINESS_PARTNER_NME as bpName,cc.TOTAL_OD_AMT as totalODAmt,contract.EXTERNAL_CONTRACT_NBR as contractNbr,contract.CONTRACT_ID as contractId,cc.OVERDUE_DD as overdueDD,' ' as lstActionStatus,' ' as cityNme,task.user_id as userId,'XXX' as taskType,CC.STATE_NME as stateNme, CC.CITY_NME as cityNme,(SELECT REGION_NAME FROM CT_REGION WHERE REGION_CODE=cc.REGION_CDE) as cityRegion from TH_RU_TASK task LEFT JOIN BD_CASE_ENTRUSTMENT cet ON TASK.TASK_ID= CET.TASK_ID,PHONE_VIEW BV, CM_CASE_SUM cc,CONTRACT contract,BP_INDIVIDUAL bl where task.case_id=cc.case_id AND CC.BUSINESS_PARTNER_ID = BV.BUSINESS_PARTNER_ID and cc.CONTRACT_ID=contract.CONTRACT_ID AND cc.BUSINESS_PARTNER_ID=bl.BUSINESS_PARTNER_ID AND task.CLOSED_TIME IS NULL AND task.IS_ENTRUSTMENT='Y' AND CET.VALID='Y' and cet.POSITION_ID=? AND cet.NEWUSER_ID=?",positionId,userId);
		SQL sqlUserStr = sb.end();
		return sqlUserStr;
	}
	public static SQL getRownumSQL(String userId,String positionId) {
		SqlBuilder sb = SQL.begin();
		sb.sql("SELECT rownum,task.TASK_ID as taskId from TH_RU_TASK task LEFT JOIN BD_CASE_ENTRUSTMENT cet ON TASK.TASK_ID= CET.TASK_ID,PHONE_VIEW BV, CM_CASE_SUM cc,CONTRACT contract,BP_INDIVIDUAL bl where task.case_id=cc.case_id AND CC.BUSINESS_PARTNER_ID = BV.BUSINESS_PARTNER_ID and cc.CONTRACT_ID=contract.CONTRACT_ID AND cc.BUSINESS_PARTNER_ID=bl.BUSINESS_PARTNER_ID AND task.CLOSED_TIME IS NULL AND task.IS_ENTRUSTMENT='Y' AND CET.VALID='Y' and cet.POSITION_ID=? AND cet.NEWUSER_ID=?",positionId,userId);
		SQL sqlUserStr = sb.end();
		return sqlUserStr;
	}
	
	public static SQL getUsereNntrustemntConditionSQL(String userId) {
		SqlBuilder sb = SQL.begin();
		sb.sql(" from TH_RU_TASK task LEFT JOIN BD_CASE_ENTRUSTMENT cet ON TASK.TASK_ID= CET.TASK_ID,PHONE_VIEW BV, CM_CASE_SUM cs,CONTRACT contract,BP_INDIVIDUAL bl where task.case_id=cs.case_id AND cs.BUSINESS_PARTNER_ID = BV.BUSINESS_PARTNER_ID and cs.CONTRACT_ID=contract.CONTRACT_ID AND cs.BUSINESS_PARTNER_ID=bl.BUSINESS_PARTNER_ID AND task.CLOSED_TIME IS NULL AND task.IS_ENTRUSTMENT='Y' AND cet.NEWUSER_ID='"+userId+"' and (task.status='"+TaskConstant.TASK_STATUS_NEW+"' or task.status='"+TaskConstant.TASK_STATUS_UNHANDLED+"')");
		SQL sqlUserStr = sb.end();
		return sqlUserStr;
	}
	
	
	//获取系统所有可做代管的催收员
	public List findUserList(String users){
		String sql = "SELECT user_id,user_Name_Cn from SM_USER u where (u.IS_ENTRUSTMENT IS NULL OR u.IS_ENTRUSTMENT <>'Y') and user_ID not in("+ users +")";
		SQL sqlStr = SQL.begin().sql(sql).end();
		List list = JdbcTemplateEx.getInstance().find(sqlStr);
		return list;
	}
	
	//根据案件号查找代管案件
	public CaseEntrustment findEntrustmentObj(String taskid){
		DetachedCriteria dc= DetachedCriteria.forClass(CaseEntrustment.class);
		dc.add(Restrictions.eq("ruTask.taskId", taskid));
		dc.add(Restrictions.eq("valid", "Y"));
		List list = HibernateTemplateEx.getInstance().findByCriteria(dc);
		if(list!=null && list.size()>0){
			CaseEntrustment cet = (CaseEntrustment)list.get(0);
			return cet;
		}
		return null;
	}
	
	//保存代管记录
	public void saveEntrustmentTask(final String task[],final String[] userids,final int days,final String remark,final Timestamp begintimes,final Timestamp endtimes,final String currentUser,final String positionId,final CollectionCode cc,final String newusers,final String newPositionId){
		try {
			HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable(){
				public Object doInHibernate(final Session session) throws HibernateException {
					String sql = "update SM_USER set IS_ENTRUSTMENT='Y' where USER_ID IN ("+ newusers +")";
					JdbcTemplateEx.getInstance().execute(sql);
					int k =0;
					int num = userids.length;
					for (int i = 0; i < task.length; i++) {
						String taskid = task[i];
						RuTask rtask = (RuTask)HibernateTemplateEx.getInstance().get(RuTask.class, taskid);
						if(rtask!=null){
							SysCollection sc = new SysCollection();
							sc.setCaseId(rtask.getCaseId());
							if(cc!=null){
								sc.setCollectionCodeComment(cc.getCollectionCodeComment());
								sc.setCollectionCodeName(cc.getCollectionCodeName());
								sc.setCollectionCodeId(cc.getCollectionCodeId());
							}
							sc.setCollectionUser(currentUser);
							sc.setTaskId(rtask.getTaskId());
							sc.setPositionId(positionId);
							sc.setContractNo("");
							sc.setCommitDate(new Date());
								
							String userid = userids[k%num];
							if(userids.length>1&&rtask.getUserId().equals(userid)){
								k++;
								userid = userids[k%num];
							}
							if(!rtask.getUserId().equals(userid)){
								CaseEntrustment cet = new CaseEntrustment();
								cet.setCaseSumNew(new CaseSumNew(rtask.getCaseId()));
								cet.setEntrustmentDate(begintimes);
								cet.setEntrustmentEndDate(endtimes);
								cet.setOlduserId(rtask.getUserId());
								cet.setNewuserId(userid);
								cet.setValid("Y");
								cet.setUserId(currentUser);
								cet.setRemark(remark);
								cet.setPositionId(newPositionId);
								rtask.setIsentrustment("Y");
								HibernateTemplateEx.getInstance().update(rtask);
								cet.setRuTask(rtask);
								HibernateTemplateEx.getInstance().save(cet);
								if(cc!=null){
									HibernateTemplateEx.getInstance().save(sc);
								}
							}
						}
						k++;
					}
					return null;
				}
			});
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	//取消代管记录
	public void updateEntrustmentTask(final CaseEntrustment cet,final RuTask rtask){
		try {
			HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable(){
				public Object doInHibernate(final Session session) throws HibernateException {
					HibernateTemplateEx.getInstance().update(cet);
					HibernateTemplateEx.getInstance().update(rtask);
					return null;
				}
			});
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	// add by yuqi ,20141009 ，为了满足SQL语句的In 查询方式，对录入查询条件拆分。
	public static String getInStr(String  inValueStr){
	String[] inValue= inValueStr.split(",");
	String inStr="(";
	for(int i=0;i<inValue.length;i++){
		
		if(i==(inValue.length-1)){
			inStr=inStr+"'" + inValue[i]+"'";
		}
		else {
			inStr=inStr + "'"+inValue[i]+"',";
		}
	}
	  return inStr=inStr+")";
	}
}
