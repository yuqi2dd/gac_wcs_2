package net.atos.wcs.remind.web.helper;

import java.util.List;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;



public class RemindInfoHelper{
	private static RemindInfoHelper _inst;
	private static Object _obj = new Object();
	
	public static RemindInfoHelper getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new RemindInfoHelper();
			}
		}
		return _inst;
	}
	
	public List getRemindInfoList(String userId,String positionId){
		SQL sqlStr = SQL.begin().sql("SELECT CCS.CONTRACT_NO,CCS.BUSINESS_PARTNER_NME,CCS.OVERDUE_DD,CCS.TOTAL_OD_AMT,")
		.sql(" CR.QUE_CATEGORY_NME,BRI.REMIND_ID,BRI.STATUS,BRI.CREATE_DATE")
		.sql(" FROM BD_REMIND_INFO BRI,CM_CASE_SUM CCS,CT_REMIND CR WHERE BRI.CASE_ID = CCS.CASE_ID")
		.sql(" AND BRI.TASK_CATEGORY_ID = CR.QUE_CATEGORY AND ((BRI.MODULE_TYPE = 'user' AND BRI.USER_ID = ?) ",userId)
		.sql(" OR  (BRI.MODULE_TYPE = 'group' AND BRI.POSITION_ID = ?))",positionId)
		.sql("").end();
		List remindInfoList = JdbcTemplateEx.getInstance().find(sqlStr);
		return remindInfoList;
	}
	
	
}
