package net.atos.wcs.accountEvent.web;

import net.atos.wcs.entity.accountEventCode.AccountEventCode;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class AccountEventCodeWebAction extends DaoWebAction{
	
	public Object actViewList() {
		SQL sql = SQL.begin().sql("select ac from AccountEventCode ac order by ac.mainEventType asc,ac.amountCode asc").end();
		this.makePager(sql);
		
		return success();
	}

	public Object actViewDetail() {
        String eventKey = this.request("eventKey").stringValue();
 		AccountEventCode ac = (AccountEventCode)HibernateTemplateEx.getInstance().get(AccountEventCode.class, eventKey);
 		this.setTransientVar("accEventCode", ac);
		setTransientVar("eventKey", eventKey);
		return success();
	}
	
     public Object actAdd(){
		
		String eventKey=request("eventKey").stringValue();
		String mainEventType=request("mainEventType").stringValue();
		String mainEventDec=request("mainEventDec").stringValue();
		String subEventType=request("subEventType").stringValue();
		String subEventDec=request("subEventDec").stringValue();
		String amountCode=request("amountCode").stringValue();
		String amountDec=request("amountDec").stringValue();
		try{
			AccountEventCode ac = new AccountEventCode();
			ac.setEventKey(eventKey);
			ac.setMainEventType(mainEventType);
			ac.setMainEventDec(mainEventDec);
			ac.setSubEventType(subEventType);
			ac.setSubEventDec(subEventDec);
			ac.setAmountCode(amountCode);
			ac.setAmountDec(amountDec);
			ac.setUpdateUserId(this.getUserId());
			ac.setUpdateDt(DateUtils.getBusinessTimestamp("0001"));
			HibernateTemplateEx.getInstance().save(ac);
			HibernateTemplateEx.getInstance().flush(); 
			AccEventCache.getInstance().addAccEvent(eventKey, ac); //保存到缓存中
			this.setTransientVar("accEventCode", ac);
			
			return success();
		}catch(Exception e){
			e.printStackTrace();
			throw Exceptions.code("AccountEventCodeSaving_Error").param(eventKey);
		}
		
	}
     
     public Object actPreUpdate(){
 		String eventKey = this.request("eventKey").stringValue();
 		
 		AccountEventCode ac = (AccountEventCode)HibernateTemplateEx.getInstance().get(AccountEventCode.class, eventKey);
 		this.setTransientVar("accEventCode", ac);
 		
 		return success();
 	}
     
     public Object actUpdate(){
    	 String eventKey=request("eventKey").stringValue();
 		String mainEventType=request("mainEventType").stringValue();
 		String mainEventDec=request("mainEventDec").stringValue();
 		String subEventType=request("subEventType").stringValue();
 		String subEventDec=request("subEventDec").stringValue();
 		String amountCode=request("amountCode").stringValue();
 		String amountDec=request("amountDec").stringValue();
 		try{
 			AccountEventCode ac = (AccountEventCode)HibernateTemplateEx.getInstance().get(AccountEventCode.class, eventKey);
 			ac.setEventKey(eventKey);
 			ac.setMainEventType(mainEventType);
 			ac.setMainEventDec(mainEventDec);
 			ac.setSubEventType(subEventType);
 			ac.setSubEventDec(subEventDec);
 			ac.setAmountCode(amountCode);
 			ac.setAmountDec(amountDec);
 			ac.setUpdateUserId(this.getUserId());
			ac.setUpdateDt(DateUtils.getBusinessTimestamp("0001"));
 			HibernateTemplateEx.getInstance().save(ac);
 			HibernateTemplateEx.getInstance().flush();
 			AccEventCache.getInstance().addAccEvent(eventKey, ac);//保存到缓存中
 			this.setTransientVar("accEventCode", ac);
 	 		
 	 		return success();
 	 		
		} catch (Exception e) {
			e.printStackTrace();
			throw Exceptions.code("AccountEventCodeUpdate_Error").param(eventKey);
		}
 		
 	}
     
     
     public Object actRemove(){
    	String eventKey = this.request("eventKey").stringValue();
    	try 
    	{
    		AccountEventCode ac = (AccountEventCode)HibernateTemplateEx.getInstance().get(AccountEventCode.class, eventKey);
     		HibernateTemplateEx.getInstance().delete(ac);
     		HibernateTemplateEx.getInstance().flush();
     		AccEventCache.getInstance().removeAccEvent(eventKey);
     		return actViewList();
		} catch (Exception e) {
			e.printStackTrace();
			throw Exceptions.code("AccountEventCodeRemove_Error").param(eventKey);
		}
    	
 		
 	}
     
    
  
	
}
