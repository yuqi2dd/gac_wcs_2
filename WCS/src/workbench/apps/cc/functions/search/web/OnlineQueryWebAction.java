package workbench.apps.cc.functions.search.web;


import java.util.Map;

import workbench.core.web.DaoWebAction;
import workbench.entities.constants.QueryConstants;
import workbench.functions.infmodule.MessageHeader;
import workbench.functions.infmodule.MessageHeaderHelper;
import workbench.functions.infmodule.online.OnlineSearchManager;

import workbench.functions.infmodule.online.query.OLQueryEntity;
import workbench.functions.infmodule.online.query.OnlineQueryUtil;
import workbench.functions.infmodule.online.query.ResultSet;

public class OnlineQueryWebAction extends DaoWebAction implements QueryConstants{

	//private OLQueryEntity olQueryEntity;
	public Object actGetQueryTemplate()
	{
		String queryId = request("queryId").stringValue();
		OLQueryEntity queryEntity= OnlineSearchManager.getInstance().getQueryByName(queryId);
		//olQueryEntity = queryEntity;
		Integer size = new Integer(queryEntity.getInputList().size());
		
		//setTransientVar("queryEntity",queryEntity);
		getHttpSession().setAttribute("queryEntity",queryEntity);
		
		setTransientVar("size",size);
		return success();
	}

	
	/*
	 * 点击【查询】按钮，向主机发送查询条件
	 * @conditionMap 存放查询条件键值对
	 */
	public Object actQuery()
	{
		
		String queryId=request("queryId").stringValue();
		OLQueryEntity ol=OnlineSearchManager.getInstance().getQueryByName(queryId,requestParasMap());
	/*	Map paras=new HashMap();
	    paras.put("OperatorID",this.getUserId());
	    paras.put("TransCode",ol.getId());
	    String time=DateUtils.getBusinessTime(CCaseConstants.BUSINESS_TIME_ID);
	    paras.put("LocalTransactionDate",DateUtils.getBusinessDate("yyyyMMdd",CCaseConstants.BUSINESS_TIME_ID));
	    paras.put("LocalTransactionTime",time);
	    paras.put("TraceNumber",this.getUserId()+time);
	    paras.put("TerminalID",this.getUserId().substring(0,8));*/
		Map paras=MessageHeaderHelper.getInstance().forMessageValueMap(ol.getId(),this.getUserId());
	    MessageHeader msh=OnlineSearchManager.getInstance().getMessageHeaderByName("_0000_",paras);
	    ResultSet rs=OnlineSearchManager.getInstance()
	                 .Query(ol,msh);
	    getHttpSession().setAttribute("rs",rs);
//	    OLQueryEntity queryEntity= (OLQueryEntity) getHttpSession().getAttribute("queryEntity");
//	    if(queryEntity==null)
//		     queryEntity=OnlineSearchManager.getInstance().getQueryByName(queryId);
//	    //setTransientVar("queryEntity",queryEntity);
//	    getHttpSession().setAttribute("queryEntity",queryEntity);
	    setTransientVar("msh",msh);
		return finish();
	}
	/*public Map forMessageValueMap(String transCode){
		Map paras=new HashMap();
	    paras.put("OperatorID",this.getUserId().substring(0,4));
	    paras.put("TransCode",transCode);
	    String time=DateUtils.getBusinessTime(CCaseConstants.BUSINESS_TIME_ID);
	    paras.put("LocalTransactionDate",DateUtils.getSysDate("yyyyMMdd"));
	    paras.put("LocalTransactionTime",time);
	    paras.put("TraceNumber",this.getUserId()+time);
	    paras.put("TerminalID",this.getUserId().substring(0,8));
	    return paras;
	}*/
	/*public Object actQuery()
	{
		String searchPart = request("searchPart").stringValue();
		String queryId = request("queryId").stringValue();
		OLQueryEntity queryEntity = new OnlineQueryUtil().loadConfigByName(queryId);
		
		List inputItemList = new ArrayList();
		List itemList;
		Map paraMap = new HashMap();
		if(queryEntity != null)
		{
			Map inputMap = queryEntity.getIutputFieldMap();
			
		    //取得页面上所选的查询条件
			OLQueryInput input = (OLQueryInput)inputMap.get(searchPart);
			
			
			//取得查询条件的详细内容
			itemList = input.getInputItemList();
			Iterator it = itemList.iterator();
			while(it.hasNext())
			{
				InputItem item =(InputItem)it.next();
				String itemName = item.getName() ;
				String value = request(itemName).stringValue();
				paraMap.put(itemName,value);				
			}	
			// MessageHeader msh=OnlineSearchManager.getInstance().getMessageHeaderByName("_0000_.xml",paraMap);
			  //  ResultSet rs=OnlineSearchManager.getInstance()
			             //    .Query(ol,msh);
			//调用接口方法发送查询条件并返回ResultSet
			ResultSet result = this.makeCorpAccountResult();
			setTransientVar("resultSet",result);
			setTransientVar("queryEntity",queryEntity);
			getHttpSession().setAttribute("rs",result);
		}

		return success();
	}
	*/
	
	/**
	 * 结果查看明细，相应请求
	 * @return
	 */
	public Object actQueryDetail(){
		int recordId=request("rId").intValue()-1;
		ResultSet rs=(ResultSet) getHttpSession().getAttribute("rs");
				
		String queryId = request("queryId").stringValue();
		OLQueryEntity queryEntity = new OnlineQueryUtil().loadConfigByName(queryId);
		setTransientVar("queryEntity",queryEntity);
		setTransientVar("result",rs.getRecordById(recordId));
		return finish();
	}
	
	

}
