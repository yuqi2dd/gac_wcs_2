package workbench.apps.cc.functions.cases.billapply;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import workbench.app.cc.entities.generated.BillApply;
import workbench.app.cc.entities.generated.Customer;
import workbench.app.cc.entities.generated.EditEntity;
import workbench.app.cc.entities.generated.ModifyEntity;
import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.apps.cc.entity.constants.MainFrameConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.java.util.GenericBean;
import workbench.core.services.BeanLoader;
import workbench.core.services.EntityManager;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.infmodule.online.mainframe.MessageEntity;
import workbench.functions.infmodule.online.query.FieldItem;
import workbench.utils.DateUtils;

public class BillApplyHandler extends EntityDao {
 /**
	 * 
	 */
	private static final long serialVersionUID = 1485623671657989226L;
	public static BillApplyHandler getInstance(){
		if(BeanLoader.containsBean(BillApplyHandler.class))
			return (BillApplyHandler)BeanLoader.getBean(BillApplyHandler.class);
		else
			return new BillApplyHandler();
	}
	
public List getTaskList(){
	  String sql="select  '待审批工单数' as name,count(1) as pendingNum  from cm_bill_apply where approve_result='P' ";
	  return this.getJdbcTemplateEx().queryForList(sql);
 }
public List getTaskToDoList(){
	  //String sql="from cm_bill_apply where approve_result='P' ";
	  SQL hql=SQL.begin().sql("from BillApply where approveResult='P'").end();
	  //return this.getJdbcTemplateEx().queryForList(sql);
	  return this.getHibernateTemplateEx().findByHQL(hql);
}


public synchronized static void LockTask(BillApply billCase,String userId){
	if(userId.equals(billCase.getLockUser()))
	   {
		 if("P".equals(billCase.getApproveResult())){
			 billCase.setLockUser(userId);
		 }
	   }
	
}
public synchronized BillApply QueryBillCaseById(String appSysId,String userId){
	
	BillApply billCase=null;
	billCase=(BillApply)EntityManager.get(BillApply.class,appSysId);
	UnLockTask(userId);
	billCase.setLockUser(userId);
	return billCase;
}
public synchronized void  UnLockTask(String userId){
	  String billApplyClass=BillApply.class.getName();
      SQL sql=SQL.begin().sql("update ").sql(billApplyClass+" set lockUser=null where lockUser=?",userId).end();
      this.getHibernateTemplateEx().executeUpdate(sql);;
}
public  BillApply QueryBillCaseToGo(String userId){
	String sql="from "+BillApply.class.getName()+" o "
	            +" where o.approveResult='P' and (o.lockUser is null or o.lockUser=?)";
	SQL hql=SQL.begin().sql(sql,userId).end();
	BillApply billCase=(BillApply)this.getHibernateTemplateEx().findOneByHql(hql);
//	if(billCase!=null)
//	{
//		UnLockTask(userId);
//	    billCase.setLockUser(userId);
//	  }
	return billCase;
	
}
public static ModifyEntity newModifyEntity(EditEntity e,String userId){
	ModifyEntity me=new ModifyEntity();
	me.setApplySysId(e.getBillApply().getApplySysId());
	//me.setBillApply(e.getBillApply());
	me.setColumnName(e.getColumnName());
	me.setEntityName(e.getEntityName());
	me.setEditEntity(e);
	me.setModifierId(userId);
	me.setModifyTime(DateUtils.getBusinessTimestamp(CCaseConstants.BUSINESS_TIME_ID));
	return me;
}
public void produceBillApply(String entityName,Map newValueMap,Map oldValueMap,Map paras){
	if(newValueMap.isEmpty()){
		return ;
	}
	String caseId=(String)paras.get("caseId");
	String taskId=(String)paras.get("taskId");
	String custEntityId=(String)paras.get("custEntityId");
	String userId=(String)paras.get("userId");
	String caseTypeId=(String)paras.get("caseTypeId");
	
	BillApply ba=new BillApply(caseId,taskId,custEntityId,userId,DateUtils.getBusinessTimestamp(caseTypeId));
	ba.setApproveResult("P");
	EntityManager.getInstance().save(ba);
	Set edits=new HashSet();
	Set keyset=newValueMap.keySet();
	Iterator it=keyset.iterator();
	while(it.hasNext()){
		String key=(String)it.next();
		String value=(String)newValueMap.get(key);
		String oldValue=(String)oldValueMap.get(key);
		EditEntity ee=new EditEntity(ba,entityName,key,oldValue,value,value);
	    //EntityManager.getInstance().save(ee);
		 edits.add(ee);
	}
	this.getHibernateTemplateEx().saveOrUpdateAll(edits);
//	return ba;
	
}
public static Map formOnlineModifyValueMap(BillApply billCase,MessageEntity me){
	if(billCase.getEditEntities()==null||billCase.getEditEntities().size()==0){
		return null;
	}
	Map paras=new HashMap();
    Map indexMap=getIndexMap(me.getFieldMetaList());
    char[] space=new char[50];
    for(int i=0;i<50;i++)
       space[i]='0';
	Iterator it=billCase.getEditEntities().iterator();
	while(it.hasNext()){
		EditEntity ee=(EditEntity)it.next();
		String name=ee.getColumnName();
		String value=ee.getFinalValue();
		String indexStr=(String)indexMap.get(name);
		space[Integer.valueOf(indexStr).intValue()-4]='1';
		paras.put(name,value);
	}
	 String spaceStr=new String(space);
	 paras.put(MainFrameConstants.VAR_FlAG_TABLE,spaceStr);
	 
	   Customer customer=(Customer)EntityManager.get(Customer.class,billCase.getCustomerId());
	   String custBank=customer.getCustbank();
	   String custNbr=customer.getCustnbr();
	   paras.put("custbank",custBank);
	   paras.put("custnbr",custNbr);
	return paras;
	
}
private static Map getIndexMap(List fieldMetaList){
	Iterator it=fieldMetaList.iterator();
	Map indexMap=new HashMap(fieldMetaList.size());
	int i=0;
	while(it.hasNext()){
		FieldItem fi=(FieldItem)it.next();
		if(!fi.getName().equals("_$FLGH")){
			indexMap.put(fi.getName(),String.valueOf(++i));
		}
	}
	return indexMap;
}
public static boolean updateCustomer(BillApply billCase){
   Set set= billCase.getEditEntities();
   Iterator it=null;
   if(set!=null){
	   it=set.iterator();
   }
   Customer cu=(Customer)EntityManager.get(Customer.class,billCase.getCustomerId()) ;
   if(cu==null){
	   return false;
	 //  throw Exceptions.code("Customer_no_found").param(billCase.getCustomerId());
   }
   GenericBean cuObj=new GenericBean(cu);
   Map values=new HashMap();
   while(it.hasNext()){
	   EditEntity ee=(EditEntity)it.next();
	   String columnName=ee.getColumnName();
	   String columnValue=ee.getFinalValue();
	   values.put(columnName,columnValue);
   }
   if(values.size()!=0){
	   cuObj.convertValuesTo(values);
	   cuObj.setPropertyValues(values);
   }
  
	return true;
}
public static boolean approveBill(BillApply billCase,String userId){
	 if(billCase==null){
		   throw Exceptions.code("billCase_is_null");
	   }
	   billCase.setApproverId(userId);
	   billCase.setApproveTime(DateUtils.getBusinessTimestamp(CCaseConstants.BUSINESS_TIME_ID));
	   billCase.setApproveResult("Y");
	  return true;
}

}
