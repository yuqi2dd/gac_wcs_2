package workbench.apps.cc.functions.agent.web;





import java.util.Date;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;


import workbench.core.db.SQL;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;


public class PendingAmtHistoryWebAction extends DaoWebAction {
	protected Log logger = LogFactory.getLog(this.getClass());

	public void afterInit() {
		super.afterInit();
		if (!thisObj.containsKey(DS_META_NAME)) {
			DataSourceMeta dsMeta = DataSourceMeta.loadByName("PendingAmtHistory");
			thisObj.put(DS_META_NAME, dsMeta);
		}
	}
	public void reloadDsMeta(String dsMetaName){
		if (!thisObj.containsKey(DS_META_NAME)) {
			DataSourceMeta dsMeta = DataSourceMeta.loadByName(dsMetaName);
			thisObj.put(DS_META_NAME, dsMeta);
		}
	}
	public Object actViewDetail() {
		String pkValue = requestPkValue();
		Object entity = getEntityDao().getEntity(pkValue);
		if (entity == null) {
			boolean allowEmpty = request("allowEmpty").booleanValue(false);
			if (allowEmpty) {
				setTransientVar(PK_VALUE_NAME, pkValue);
				return success();
			}
			throw Exceptions.code("ds.err_missing_entity").param(
					getEntityName()).param(pkValue);
		}
		setTransientVar(PK_VALUE_NAME, pkValue);
		setTransientVar(RECORD_NAME, entity);
		syncItemPos();
		return success();
	}
  
	public Object actQueryById() {
		String queryField = request(QUERY_FIELD_NAME).stripedStringValue();
		String queryValue = request(QUERY_VALUE_NAME).stripedStringValue();
		String acctEntityId=null;
		String recordDate=null;
		String rebackDate=null;
		Date rebackDateObj=null;
	   if("id".equals(queryField)){
		   acctEntityId=queryValue.split("\\|")[0];
		   recordDate=queryValue.split("\\|")[1];
		   rebackDate=queryValue.split("\\|")[2];
		   if("N".equals(rebackDate)){
			   rebackDate=null;
			   rebackDateObj=DateUtils.getBusinessDate("0001");
		   }else{
			   try{
				   rebackDateObj= DateUtils.parse(rebackDate,"yyyy-MM-dd");
			   }catch(Exception e){
				   throw Exceptions.code("parseRebackDateError").param(acctEntityId).param(rebackDate);
			   }
		   }
		  try{
		   makePager(getAppendCond(acctEntityId,
				   DateUtils.parse(recordDate,"yyyy-MM-dd"),
				   rebackDateObj));
		  }catch(Exception e){
			  logger.error("makePage_error",e);
			  throw Exceptions.code("makePage_error").param(acctEntityId).param(recordDate).param(rebackDate);
		  }
	   }
			return success();

	}

	protected SQL getAppendCond(String acctEntityId,Date recordDate) {
		  return SQL.begin().sql("select o from PendingAmtHistory o where o.id.acctEntityId=? and o.id.recordDate=?",
				   acctEntityId,recordDate).end();
			
	}
	protected SQL getAppendCond(String acctEntityId,Date recordDate,Date rebackDate) {
		  return SQL.begin().sql("select o from PendingAmtHistory o " +
		  		" where o.id.acctEntityId=? and o.id.recordDate>=? and o.id.recordDate<=?",
				   acctEntityId,recordDate,rebackDate).end();
			
	}
	
}
