package workbench.apps.cc.functions.cases.billapply;

import java.util.List;

import workbench.app.cc.entities.generated.BillApply;
import workbench.app.cc.entities.generated.EditEntity;
import workbench.app.cc.entities.generated.ModifyEntity;
import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.model.ds.FieldMeta;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class BillApplyWebAction extends DaoWebAction{
	
	public Object actTaskSummary(){
	   List tasksummaryList = BillApplyHandler.getInstance().getTaskList();
	   this.setTransientVar("summaryList",tasksummaryList);
	  // importData();
	   //this.testImportNewCase();

	   return finish();
	}
//	public Object actQueryActiveList(){
//		   List tasksummaryList = BillApplyHandler.getInstance().getTaskList();
//		   this.setTransientVar("summaryList",tasksummaryList);
//		   return finish();
//		}
	public synchronized Object actGetBillCaseById(){
		   String userId=getUserId();
		   if(userId==null){
			   throw Exceptions.code("invalid_user_id");
		   }
		   String billCaseId=requestPkValue();
		   BillApply billCase=(BillApply)EntityManager.get(BillApply.class,billCaseId);
		   if(billCase==null){
			   throw Exceptions.code("no_entity_with_id").param(billCaseId);
		   }
		   String mode=this.getMode(billCase,userId);
		 
		  // this.getHttpSession().removeAttribute("billCase");
		   this.setTransientVar("billCase",billCase);
		   this.setTransientVar("mode",mode);
		   return finish();
	}
	public synchronized String getMode(BillApply billCase,String userId){
		    String mode="view";
		   if(billCase.getLockUser()==null||billCase.getLockUser().equals(userId)){
			   BillApplyHandler.getInstance().UnLockTask(userId);
			   billCase.setLockUser(userId);
			   mode="operation";
			   EntityManager.getInstance().saveOrUpdate(billCase);
		   }
		   
		   return mode;
	}
	public synchronized Object actQueryTaskToGo(){
		
		   String userId=getUserId();
		   if(userId==null){
			   throw Exceptions.code("invalid_user_id");
		   }
		   BillApply billCase=BillApplyHandler.getInstance().QueryBillCaseToGo(userId);
		   if(billCase!=null){
		         String mode=this.getMode(billCase,userId);
		   //this.getHttpSession().setAttribute("billCase",billCase);
		   this.setTransientVar("billCase",billCase);
		   
		   
		   this.setTransientVar("mode",mode);
		   }
		   return finish();
	}
//	public void testImportNewCase(){
//		   MyCase cc=(MyCase)EntityManager.get(MyCase.class,"10000000000000000000");
//		   CCFlow.getInstance().importNewCase("wb_wf",cc);
//	}
	public Object actPreModifyBill(){
		   String userId=getUserId();
		   if(userId==null){
			   throw Exceptions.code("invalid_user_id");
		   }
		   String editNo=request("editNo").stringValue();
		   EditEntity editObj=(EditEntity)EntityManager.get(EditEntity.class,editNo);
		   if(editObj==null){
			   throw Exceptions.code("invalid_entity_id").param(editNo);
		   }
		   this.setTransientVar("editObj",editObj);
		   DataSourceMeta dsMeta=DataSourceMeta.loadByName("EditEntity");
		   FieldMeta fm=dsMeta.getField("modifyValue");
		   DataSourceMeta custMeta=DataSourceMeta.loadByName("Customer");
		   FieldMeta em=custMeta.getField(editObj.getColumnName());
		   fm.setMaxLength(em.getMaxLength());
		   dsMeta.getFieldsMap().put("modifyValue",fm);
		   this.setTransientVar("dsMeta_e",dsMeta);
		   
		   return finish();
	}
	public Object actModifyBill(){
		   String userId=getUserId();
		   if(userId==null){
			   throw Exceptions.code("invalid_user_id");
		   }
		   String editNo=request("editNo").stringValue();
		  
		   EditEntity editObj=(EditEntity)EntityManager.get(EditEntity.class,editNo);
		   if(editObj==null){
			   throw Exceptions.code("invalid_entity_id").param(editNo);
		   }
		   String modifyValue=request("modifyValue").stringValue();
		   String modifyNote=request("modifyNote").stringValue();
		 
		   ModifyEntity mObj= BillApplyHandler.newModifyEntity(editObj,userId);
		  
		   mObj.setColumnValue(modifyValue);
		   mObj.setNote(modifyNote);
		   editObj.setPreviousValue(editObj.getPreviousValue());
		   editObj.setFinalValue(modifyValue);
		   EntityManager.getInstance().save(mObj);
		   //this.setTransientVar("editObj",editObj);
		   //this.setTransientVar("dsMeta_e",DataSourceMeta.loadByName("EditEntity"));
		   return finish();
	}
	public Object actViewBillDetail(){
		   String userId=getUserId();
		   if(userId==null){
			   throw Exceptions.code("invalid_user_id");
		   }
		   String applySysId=request("applySysId").stringValue();
		   BillApply billCase=(BillApply)EntityManager.get(BillApply.class,applySysId);
		   if(billCase==null){
			   throw Exceptions.code("invalid_entity_id").param(applySysId);
		   }
		   this.setTransientVar("billCase",billCase);
		   return finish();
	}
	public Object actApprove(){
		   String applySysId=request("applySysId").stringValue();
		   BillApply billCase=(BillApply)EntityManager.get(BillApply.class,applySysId);
		   if(billCase==null){
			   throw Exceptions.code("invalid_entity_id").param(applySysId);
		   }
		   billCase.setApproverId(this.getUserId());
		   billCase.setApproveTime(DateUtils.getBusinessTimestamp(CCaseConstants.BUSINESS_TIME_ID));
		   billCase.setApproveResult("Y");
		   return success();
	}
	public Object actReject(){
		   String applySysId=request("applySysId").stringValue();
		   BillApply billCase=(BillApply)EntityManager.get(BillApply.class,applySysId);
		   if(billCase==null){
			   throw Exceptions.code("invalid_entity_id").param(applySysId);
		   }
		   billCase.setApproverId(this.getUserId());
		   billCase.setApproveTime(DateUtils.getBusinessTimestamp(CCaseConstants.BUSINESS_TIME_ID));
		   billCase.setApproveResult("N");
		   return success();
	}
	
//	public void generatorDsmeta(){
//		File dstPath = new File("d:/meta");
//		dstPath.mkdirs();
//		SessionFactory sessionFactory = (SessionFactory)WorkbenchContextLoaderServlet.getBean("sessionFactory");
//		DsMetaGenerator generator = new DsMetaGenerator();
//		generator.setDstPath(dstPath);
//		generator.setSessionFactory(sessionFactory);
//		generator.generateAll();
//	}

		
}
