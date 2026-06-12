package workbench.apps.cc.functions.infmodule.mainframe;


import java.util.Map;

import workbench.app.cc.entities.generated.BillApply;

import workbench.apps.cc.entity.constants.MainFrameConstants;
import workbench.apps.cc.functions.cases.billapply.BillApplyHandler;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.infmodule.MessageHeader;
import workbench.functions.infmodule.MessageHeaderHelper;
import workbench.functions.infmodule.OnlineManager;
import workbench.functions.infmodule.online.mainframe.MessageEntity;


public class OnlineModifyWebAction extends DaoWebAction implements MainFrameConstants{
	//String CUST_INFO_CHANGE_TRANSCODE="4204";
	public Object actPreModifyCustInfo(){
		 //String custEntityId=request("custEntityId").stringValue();
		   String applySysId=request("applySysId").stringValue();
		   BillApply billCase=(BillApply)EntityManager.get(BillApply.class,applySysId);
		   if(billCase==null){
			   throw Exceptions.code("invalid_entity_id").param(applySysId);
		   }
		   this.setTransientVar("billCase",billCase);
		   this.setTransientVar("meta",DataSourceMeta.loadByName("BillApply"));
		return success();
	}
	/**
	 * 持卡人资料修改
	 * @return
	 */
	public Object actModifyCustInfo(){
		   String applySysId=request("applySysId").stringValue();
		   if(applySysId==null){
			   throw Exceptions.code("applySysId_is_null");
		   }
		   BillApply billCase=(BillApply)EntityManager.get(BillApply.class,applySysId);
		   if(billCase==null){
			   throw Exceptions.code("no_such_BillApply_with_id").param(applySysId);
		   }
		 
		   MessageEntity me= OnlineManager.getInstance().getMessageEntityByName(CUST_INFO_CHANGE_TRANSCODE);
		   Map paras=BillApplyHandler.formOnlineModifyValueMap(billCase,me);
		   
		   Map mshParas=MessageHeaderHelper.getInstance().forMessageValueMap(CUST_INFO_CHANGE_TRANSCODE,this.getUserId());
		   MessageHeader msh=OnlineManager.getInstance().getMessageHeaderByName("_0000_",mshParas);
		   String resCode=OnlineManager.getInstance().modifyCustomer(CUST_INFO_CHANGE_TRANSCODE,paras,msh);
		
		   
		   if(resCode==null){
			      BillApplyHandler.updateCustomer(billCase);
	    	      BillApplyHandler.approveBill(billCase,this.getUserId());
	    	      setTransientVar("isYes","Y");
		   }else{
			   setTransientVar("isYes",resCode);
		   }
		return success();
	}
	public Object actModify(){
		  
		return success();
	}
	/*public Map forMessageValueMap(String transCode){
		Map paras=new HashMap();
	    paras.put("OperatorID",this.getUserId());
	    paras.put("TransCode",transCode);
	    String time=DateUtils.getBusinessTime(CCaseConstants.BUSINESS_TIME_ID);
	    paras.put("LocalTransactionDate",DateUtils.getBusinessDate("yyyyMMdd",CCaseConstants.BUSINESS_TIME_ID));
	    paras.put("LocalTransactionTime",time);
	    paras.put("TraceNumber",this.getUserId()+time);
	    paras.put("TerminalID",this.getUserId().substring(0,8));
	    return paras;
	}*/
	
}
