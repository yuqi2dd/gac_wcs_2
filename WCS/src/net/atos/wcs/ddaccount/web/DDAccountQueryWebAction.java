package net.atos.wcs.ddaccount.web;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.ecs.html.Col;

import net.atos.wcs.entity.pboc.PbocQueryConditionInfo;
import net.atos.wcs.entity.pboc.PbocReturnInfo;
import net.atos.wcs.entity.proc.ProcessDef;
import net.atos.wcs.proc.service.ProcessRuntimeService;
import net.atos.wcs.webservice.callDDAccountWebService.CallDDAccountWebService;
import net.atos.wcs.webservice.callDDAccountWebService.DDAccountInfo;
import net.atos.wcs.webservice.callETQueryWebService.CallETQueryWebService;
import net.atos.wcs.webservice.callETQueryWebService.ETQueryInfo;
import net.atos.wcs.webservice.callPBOCWebService.CallPBOCWebService;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.ext.hibernate.SqlPageViewer;
import workbench.core.model.view.IPageViewer;
import workbench.core.model.view.Pager;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.User;
import workbench.functions.quartznew.SchedulerService;
import workbench.functions.query.QueryDefinition;
import workbench.functions.user.services.UserHandler;

public class DDAccountQueryWebAction extends DaoWebAction{

	public Object actQuery(){					
		//初始化下拉列表值
		initSelectVal("","");
		setTransientVar("returnBack", "");
		return success();
	}
	public Object actView() throws Exception{
		//进行PBOC查询时需NO序号、申请件编号applicationNumber、查询序列号Query_Sequence_Number、
		//查询目标总人数Query_Target_Number、贷款人类型lenderType、姓名Customer_Name、证件类型idCardType、idCardNo证件号码、当前用户账户User_Account

		String contractNo=(String) this.getRequest().getParameter("contractNo");
		contractNo=URLDecoder.decode(contractNo,"utf8");
		String comment=(String) this.getRequest().getParameter("comment");
		comment=URLDecoder.decode(comment,"utf8");
		setTransientVar("contractNo", contractNo);
		setTransientVar("memo", comment);
	    //获取PBOC查询序列编号，从统计表中查询。		
			SQL sqlStr = SQL.begin().sql("select REQUEST_NO from BD_DD_QUERY_STAT bps  where bps.CONTRACT_NO='"+contractNo+"'").end();
			List listStr = JdbcTemplateEx.getInstance().find(sqlStr);
			String seq;
			String totalSeqId="";
			if(listStr==null||listStr.size()==0){
				 seq="0";
			}else{
				Map map=(Map) listStr.get(0);
				 seq=map.get("REQUEST_NO")+"";	
			}	
	   int	requestNo=(Integer.parseInt(seq)+1);
		//获取当前用户账户
		String userAccount=getUserId();
		String note="DD Account information query";
		Date currentTime = new Date();
		SimpleDateFormat formatterTime = new SimpleDateFormat("HHmmss");
		SimpleDateFormat formatterDate = new SimpleDateFormat("yyyyMMdd");
		Date bizDate = SchedulerService.getBizDate("0001");
		DDAccountInfo ddAccountQueryInfo=new DDAccountInfo(note,requestNo+"",contractNo,userAccount,userAccount,formatterDate.format(bizDate).toString(), 
				formatterTime.format(currentTime).toLowerCase(),comment);
		//封装查询条件请求参数
		
		CallDDAccountWebService callWebService=new CallDDAccountWebService();
		//调用PBOC查询接口
		try {
			ddAccountQueryInfo=callWebService.callInterface(ddAccountQueryInfo);
		} catch (RuntimeException e) {
			e.printStackTrace();
			setTransientVar("returnInfo", new DDAccountInfo());
			setTransientVar("returnBack", e);
			return finish();
		}
		/*测试专用
		ddAccountQueryInfo.setResult("1");
		ddAccountQueryInfo.setMessage("success");
		ddAccountQueryInfo.setAccountName("test");
		ddAccountQueryInfo.setBankName("AAAA");
		ddAccountQueryInfo.setBankCode("00001");
		ddAccountQueryInfo.setBranchName("其他支行");
		ddAccountQueryInfo.setBsbCode("00012");
		ddAccountQueryInfo.setAccountNo("123456");
		ddAccountQueryInfo.setAgreementNo("1");
		ddAccountQueryInfo.setAccountNameNative("bbbcc");
		*/
		setTransientVar("returnInfo", ddAccountQueryInfo);
		setTransientVar("returnBack","query success");
		//更新单个合同查询统计次数
		if(listStr==null||listStr.size()==0){
			String sqlStr2 = "insert into  BD_DD_QUERY_STAT (CONTRACT_NO,REQUEST_NO) values ('"+contractNo+"','1') ";
			 JdbcTemplateEx.getInstance().execute(sqlStr2);
		}else{
				String sqlStr2 = "update  BD_DD_QUERY_STAT set  REQUEST_NO ='"+requestNo+"' where CONTRACT_NO ='"+contractNo+"'";
			 JdbcTemplateEx.getInstance().execute(sqlStr2);	
		}	
		
		
		return finish();
	}
	/**
	 * 复写翻页获取页数查询，如果在select中的字段中有?,则会截取
	 */
	protected void makePager_SQL(SQL cond) {
		SQL getCountSql = SQL.begin().sql("select count(1) from (").sql(cond).sql(")").end();
		IPageViewer viewer = new SqlPageViewer(this.getEntityDao().getSessionFactory(), getCountSql, cond);
		Pager pager = new Pager(viewer, getPageSize());
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
	}
	public void initSelectVal(String isChargeWaive ,String isPernaltyWaive){
		List chargeWaiveMapList=new ArrayList();		
		List penaltyWaiveMapList=new ArrayList();	
		//是否费用减免
		if("".equals(isChargeWaive)||isChargeWaive==null){
			isChargeWaive="0";
		}
		if("".equals(isPernaltyWaive)||isPernaltyWaive==null){
			isPernaltyWaive="0";
		}
			Map chargeWaiveMap = new HashMap();
			chargeWaiveMap.put("id", "0");
			chargeWaiveMap.put("value","waive");
			if("0".equals(isChargeWaive)){
				chargeWaiveMap.put("selected","selected");
			}else{
				chargeWaiveMap.put("selected","");
			}
			chargeWaiveMapList.add(chargeWaiveMap);
			Map chargeWaiveMap1 = new HashMap();
			chargeWaiveMap1.put("id", "1");
			chargeWaiveMap1.put("value","no waive");
			if("1".equals(isChargeWaive)){
				chargeWaiveMap1.put("selected","selected");
			}else{
				chargeWaiveMap1.put("selected","");
			}
			chargeWaiveMapList.add(chargeWaiveMap1);
			
			setTransientVar("chargeWaiveList", chargeWaiveMapList);		
		//是否罚息减免
			Map penaltyWaiveMap = new HashMap();
			penaltyWaiveMap.put("id", "0");
			penaltyWaiveMap.put("value","waive");
			if("0".equals(isPernaltyWaive)){
				penaltyWaiveMap.put("selected","selected");
			}else{
				penaltyWaiveMap.put("selected","");
			}
			penaltyWaiveMapList.add(penaltyWaiveMap);
			Map penaltyWaiveMap1 = new HashMap();
			penaltyWaiveMap1.put("id", "1");
			penaltyWaiveMap1.put("value","no waive");
			if("1".equals(isPernaltyWaive)){
				penaltyWaiveMap1.put("selected","selected");
			}else{
				penaltyWaiveMap1.put("selected","");
			}
			penaltyWaiveMapList.add(penaltyWaiveMap1);
			
			setTransientVar("penaltyWaiveList", penaltyWaiveMapList);		
	}
}
