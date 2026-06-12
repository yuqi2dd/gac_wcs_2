package workbench.functions.infmodule.online;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import workbench.core.web.WebContext;
import workbench.exceptions.Debug;
import workbench.functions.infmodule.MessageHeader;
import workbench.functions.infmodule.online.query.InputItem;
import workbench.functions.infmodule.online.query.OLQueryEntity;
import workbench.functions.infmodule.online.query.ResultSet;
/**
 * 接受在线查询页面请求，处理数据，返回结果给页面
 * @author cn01350
 *
 */
public class OnlineSearchWebAction extends WebContext{
	String queryEntity="queryEntity";
	/**
	 * 在线查询请求页面
	 * @return
	 */
	public Object actPreQuery(){
		String queryName=request("queryName").stringValue();
	    OLQueryEntity ol= OnlineSearchManager.getInstance().getQueryByName(queryName);
		setTransientVar("queryEntity",ol);
	    return finish();
	}
	/**
	 * 在线查询请求结果返回页面
	 * @return
	 */
	public Object actQuery(){
		String queryId=request("queryId").stringValue();
		//this.requestAllVar();
		//OLQueryEntity ol=OnlineSearchManager.getInstance().getQueryByName(queryId,requestParasMap());
		OLQueryEntity ol=OnlineSearchManager.getInstance().getQueryByName(queryId,this.requestAllVar());
		Map paras=new HashMap();
	    paras.put("OperatorID",this.getUserId());
	    MessageHeader msh=OnlineSearchManager.getInstance().getMessageHeaderByName("_0000_.xml",paras);
	    ResultSet rs=OnlineSearchManager.getInstance()
	                 .Query(ol,msh);
	    getHttpSession().setAttribute("rs",rs);
		return finish();
	}
	/**
	 * 结果查看明细，相应请求
	 * @return
	 */
	public Object actQueryDetail(){
		int recordId=request("rId").intValue();
		ResultSet rs=(ResultSet) getHttpSession().getAttribute("rs");
		this.setTransientVar("rs",rs.getRecordById(recordId));
		return finish();
	}
	/**
	 * 从httpRequest请求中获取ol中定义的输入域的值。
	 * 空值不放入
	 * @param ol
	 * @return
	 */
	private List fillInputMap(OLQueryEntity ol){
		//List list=ol.
		List list=ol.getInputList();
	    List inputList=new ArrayList(list.size());
	    Map requestMap=requestParasMap();
	    
		for(int i=0;i<list.size();i++)
		{
			InputItem item=(InputItem) list.get(i);
			String name=item.getName();
			String value=(String)requestMap.get(name);
			item.setValue(value);
			inputList.add(item);
		}
			return inputList;
	}
	/**
	 * 从httpRequest请求中获取ol中定义的输入域的值。
	 * 空值不放入
	 * @param ol
	 * @return
	 */
	private void fillInputList(OLQueryEntity ol){
		//List list=ol.
		List list=ol.getInputList();
	    //List inputList=new ArrayList(list.size());
	    Map requestMap=requestParasMap();
	    
		for(int i=0;i<list.size();i++)
		{
			InputItem item=(InputItem) list.get(i);
			String name=item.getName();
			String value=(String)requestMap.get(name);
			item.setValue(value);
			//list.add(item);
		}
	}
	public static void testOnlineQuery(){
		String  queryName="4006";
		Map paras=new HashMap();
		paras.put("OperatorID","0000");
		paras.put("TraceNumber","123456789012345");
		paras.put("TransCode","4006");
		paras.put("ProcessingCode","00000000");
		paras.put("LocalTransactionDate","20061120");
		paras.put("LocalTransactionTime","12:00:00");
		paras.put("TerminalID","00000000");
		MessageHeader mh=OnlineSearchManager.getInstance().getMessageHeaderByName("_0000_.xml",paras);
		OLQueryEntity ol= OnlineSearchManager.getInstance().getQueryByName(queryName);
		 ResultSet rs=OnlineSearchManager.getInstance()
         .Query(ol,mh);
		 Debug.check(rs);
	}
}
