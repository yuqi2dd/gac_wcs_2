package net.atos.wcs.remind.web;

import java.util.Arrays;
import java.util.List;

import net.atos.wcs.entity.remind.RemindInfo;
import net.atos.wcs.remind.web.helper.RemindInfoHelper;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.SqlPageViewer;
import workbench.core.model.view.IPageViewer;
import workbench.core.model.view.Pager;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;

public class RemindInfoWebAction extends DaoWebAction {
	
	public Object actQueryRemind(){
		String userId = this.getUserId();
		String positionId = this.getPositionId();
		
		SQL sqlStr = SQL.begin().sql("SELECT CCS.CONTRACT_NO,CCS.BUSINESS_PARTNER_NME,CCS.OVERDUE_DD,CCS.TOTAL_OD_AMT,")
		.sql(" CR.QUE_CATEGORY_NME,BRI.REMIND_ID,BRI.STATUS,BRI.CREATE_DATE,SP.POSITION_NAME")
		.sql(" FROM BD_REMIND_INFO BRI,CM_CASE_SUM CCS,CT_REMIND CR,SM_POSITION SP WHERE BRI.CASE_ID = CCS.CASE_ID")
		.sql(" AND BRI.TASK_CATEGORY_ID = CR.QUE_CATEGORY AND BRI.TASK_POSITION_ID = SP.POSITION_ID AND ((BRI.MODULE_TYPE = 'user' AND BRI.USER_ID = ? and BRI.POSITION_ID = ?) ",userId,positionId)
		.sql(" OR  (BRI.MODULE_TYPE = 'group' AND BRI.POSITION_ID = ?)) order by bri.create_date,bri.status desc",positionId)
		.sql("").end();
		//List remindList = RemindInfoHelper.getInstance().getRemindInfoList(userId, positionId);
		//this.setTransientVar("remindList", remindList);
		makePager_SQL(sqlStr);
		return finish();
	}
	
	public Object actClose(){
		this.setTransientVar("type", "close");
		return finish();
	}
	
	protected void makePager_SQL(SQL cond) {
		SQL getCountSql = SQL.begin().sql("select count(1) from (").sql(cond).sql(")").end();
		IPageViewer viewer = new SqlPageViewer(this.getEntityDao().getSessionFactory(), getCountSql, cond);
		Pager pager = new Pager(viewer, getPageSize());
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
	}
	
	public Object actViewRemind(){
		String remindId = request("remindId").stringValue();
		RemindInfo remindInfo = (RemindInfo) HibernateTemplateEx.getInstance().get(RemindInfo.class, remindId);
		if(!"Y".equals(remindInfo.getStatus())){
			remindInfo.setStatus("Y");
			EntityManager.getInstance().saveOrUpdate(remindInfo);
		}
		this.setTransientVar("remindInfo", remindInfo);
		return finish();
	}
	
	public Object actDeleteRemind(){
		String selectAll=request("selectAll").stringValue();
		String taskIds=this.request("sendData").stringValue();
		
		List<String> taskList=null;
		if(selectAll==null||"_page".equals(selectAll)||"_cancel".equals(selectAll)||selectAll==""){//Select part not all
			taskIds=this.request("sendData").stringValue();
			if(taskIds!=null){
				taskList=Arrays.asList(taskIds.split(";"));
				}
		}
		SQL sqlStr = SQL.begin().sql(" from  RemindInfo rInfo where rInfo.remindId").in(taskList).end();
		List<RemindInfo> list = HibernateTemplateEx.getInstance().findByHQL(sqlStr);
		HibernateTemplateEx.getInstance().deleteAll(list);
		HibernateTemplateEx.getInstance().flush();
		return actQueryRemind();
	}
}
