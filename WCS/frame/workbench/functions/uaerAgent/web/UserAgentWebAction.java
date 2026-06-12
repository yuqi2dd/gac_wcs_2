package workbench.functions.uaerAgent.web;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;


import workbench.apps.css.entities.generated.UserAgent;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.java.util.GenericBean;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.model.view.Pager;
import workbench.core.web.CodeTableWebAction;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.DateUtils;

public class UserAgentWebAction extends CodeTableWebAction{

 public Object actAdd(){
	// super.actAdd();
	// super.actViewDetail();
	 DataSourceMeta dsMeta = loadDsMeta();
		List addableFields = dsMeta.getAddableFieldNames();
		Map vars = requestExistingVars(addableFields);
		String agentUser = request("userId").stringValue();
		SQL sql = SQL.begin().sql(" from UserAgent ua where ua.userId = ?",agentUser).end();
		UserAgent ua = (UserAgent) HibernateTemplateEx.getInstance().findOneByHql(sql);
		if(ua != null){
			throw Exceptions.code("userAgentExists");
		}
		vars = mapFieldNames(vars);
		vars.put("modifyUser", getHttpSession().getAttribute("username"));
		vars.put("modifyDatetime", DateUtils.getSysTimestamp());
		Object entity = entityDao.newEntity();
		if (entityDao.isDynamicMap()) {
			GenericBean bean = wrapBean(entity);
			vars = bean.convertValues(vars, entityDao.getPropClasses());
			((Map) entity).putAll(vars);
		} else {
			GenericBean bean = wrapBean(entity);
			bean.setPropertyValues(vars);
		}
		
		Object pkValue = entityDao.saveEntity(entity);
		if (flushSession)
			entityDao.flushSession();
		
//	    String pkValue = requestPkValue();
//		Object entity = request(RECORD_NAME);
//		if (entity == null) {
//			boolean allowEmpty = request("allowEmpty").booleanValue(false);
//			if (allowEmpty) {
//				setTransientVar(PK_VALUE_NAME, pkValue);
//				return success();
//			}
//			throw Exceptions.code("ds.err_missing_entity").param(
//					getEntityName()).param(pkValue);
//		}

		setTransientVar(RECORD_NAME, entity);
		syncItemPos();
	 return actQuery();
 }

 public Object actRemove(){
	 super.actRemove();
	
			Pager pager = getPager();
			if (pager != null) {
				pager.refresh();
				return finish();
			}
		
	 return success();
 }
public Object actPreAdd()
{
	SQL sql = SQL.begin()
	.sql(" select USER_ID as id, user_id as value from sm_user  where user_Id  not in (select user_id from sm_user_agent) ")
	.end();
	List AllUserNoneList = JdbcTemplateEx.getInstance().find(sql);
	setTransientVar("AllUserNoneList", AllUserNoneList);
	return success();
}

 
 public Object actUpdate(){
	 super.actUpdate();
	  String pkValue = requestPkValue();
		Object entity = request(RECORD_NAME);
		if (entity == null) {
			boolean allowEmpty = request("allowEmpty").booleanValue(false);
			if (allowEmpty) {
				setTransientVar(PK_VALUE_NAME, pkValue);
				return success();
			}
			throw Exceptions.code("ds.err_missing_entity").param(
					getEntityName()).param(pkValue);
		}

		

		syncItemPos();
		return success();
 }
 
 
}
