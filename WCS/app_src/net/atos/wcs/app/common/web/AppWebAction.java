package net.atos.wcs.app.common.web;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;



import net.atos.wcs.app.common.utils.AESUtil;
import net.atos.wcs.app.common.utils.JsonDateValueProcessor;
import net.atos.wcs.app.common.utils.JsonPager;
import net.atos.wcs.app.common.utils.JsonPropertyFilter;
import net.atos.wcs.app.operation.service.SensitiveHisHandler;
import net.atos.wcs.entity.appinfo.AppSensitiveConfig;
import net.sf.json.JSONArray;
import net.sf.json.JsonConfig;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.SqlPageViewer;
import workbench.core.model.view.IPageViewer;
import workbench.core.model.view.Pager;
import workbench.core.web.DaoWebAction;
import workbench.core.web.RequestVariant;
import workbench.exceptions.global.exceptions.Exceptions;

@SuppressWarnings("unchecked")
public class AppWebAction extends DaoWebAction{
	 
	private String format ="yyyy-MM-dd HH:mm:ss";  
	protected static final String STATUS_SUCC = "001";
	protected static final String STATUS_FAILED = "000";
	private boolean encrypt = false;

	public void setEncrypt(boolean encrypt){
		this.encrypt = encrypt;
	}
	public void paraseJson(Map result) {
		paraseJson(result,null);
	}

	public void paraseJsonDateFormatDefaultFilter(Map result,List filter){
		JsonConfig jsonConfig = new JsonConfig();
		JsonPropertyFilter f = new JsonPropertyFilter();
		f.setObjs(filter);
		jsonConfig.setJsonPropertyFilter(f);
		paraseJsonDateFormat(result,jsonConfig,format);
	}
	public void paraseJsonDateFormatDefault(Map result){
		paraseJsonDateFormat(result,format);
	}

	public void paraseJsonDateFormat(Map result,JsonConfig jsonConfig,String format){
		jsonConfig.registerJsonValueProcessor(Date.class,new JsonDateValueProcessor(format));
		jsonConfig.registerJsonValueProcessor(java.sql.Date.class,new JsonDateValueProcessor(format));
		jsonConfig.registerJsonValueProcessor(java.sql.Timestamp.class,new JsonDateValueProcessor(format));
		paraseJson(result,jsonConfig);
	}
	
	public void paraseJsonDateFormat(Map result,String format){
		JsonConfig jsonConfig = new JsonConfig();
		paraseJsonDateFormat( result, jsonConfig, format);
	}
	
	public void paraseJson(Map result,JsonConfig jsonConfig){
		JSONArray jsonArray  =null;
		if(jsonConfig!=null){
			jsonArray = JSONArray.fromObject(result,jsonConfig);
		}else{
			jsonArray = JSONArray.fromObject(result);
		}
		String json = jsonArray.toString();
		if(encrypt){
			try{
				json =AESUtil.encrypt(json);
			}catch(Exception e){
				logger.error("加密失败："+e.getMessage(),e);
			}
			this.setTransientVar("ajaxString",json);
		}else{
			this.setTransientVar("ajaxString", json);
		}
	}
	
	public JsonPager pager(SQL sql){
		JsonPager pa = new JsonPager();
		this.pageSize = 20;
		SQL getCountSql = SQL.begin().sql("select count(1) from (").sql(sql).sql(")").end();
		IPageViewer viewer = new SqlPageViewer(this.getEntityDao()
				.getSessionFactory(), getCountSql, sql);
		Pager pager = new Pager(viewer, getPageSize());
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
		pa.initData(pager);
		return pa;
	}

	public void refreshPager() {
		Pager pager = getPager();
		if (pager != null)
			pager.refresh();
	}

	public Object actPageMoveFirst() {
		Map result   = new HashMap();
		try{
			JsonPager pa = new JsonPager();
			result.put("state", STATUS_SUCC);
			Pager pager = getPager();
			if (pager != null){
				pager.moveFirst();
				pa.initData(pager);
				result.put("pager", pa);
			}else{
				result.put("state", STATUS_FAILED);
				result.put("msg", "notFind");
			}
		}catch(Exception e){
			result.put("state", STATUS_FAILED);
			result.put("msg", "查询异常:"+e.getMessage());
			logger.error("查询异常"+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		
		return finish();
	}

	public Object actPageMoveLast() {
		Map result   = new HashMap();
		try{
			JsonPager pa = new JsonPager();
			result.put("state", STATUS_SUCC);
			
			Pager pager = getPager();
			if (pager != null){
				pager.moveLast();
				pa.initData(pager);
				result.put("pager", pa);
			}else{
				result.put("state", STATUS_FAILED);
				result.put("msg", "notFind");
			}
		}catch(Exception e){
			result.put("state", STATUS_FAILED);
			result.put("msg", "查询异常:"+e.getMessage());
			logger.error("查询异常"+e.getMessage(),e);
		}	
		paraseJsonDateFormatDefault(result);
		return finish();
	}

	public Object actPageMoveNext() {
		Map result   = new HashMap();
		try{
			JsonPager pa = new JsonPager();
			
			Pager pager = getPager();
			if (pager != null){
				pager.moveNext();
			
				pa.initData(pager);
				result.put("pager", pa);
				result.put("state", STATUS_SUCC);
			}else{
				result.put("state", STATUS_FAILED);
				result.put("msg", "notFind");
			}
		}catch(Exception e){
			result.put("state", STATUS_FAILED);
			result.put("msg", "查询异常:"+e.getMessage());
			logger.error("查询异常"+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
	
		return finish();
	}

	public Object actPageMovePrev() {
		Map result   = new HashMap();
		try{
			JsonPager pa = new JsonPager();
			result.put("state", STATUS_SUCC);
		
			Pager pager = getPager();
			if (pager != null){
				pager.movePrev();
				pa.initData(pager);
				result.put("pager", pa);
			}else{
				result.put("state", STATUS_FAILED);
				result.put("msg", "notFind");
			}
		}catch(Exception e){
			result.put("state", STATUS_FAILED);
			result.put("msg", "查询异常:"+e.getMessage());
			logger.error("查询异常"+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
	
		return finish();
	}

	public Object actPageMoveTo() {
		Map result   = new HashMap();
		try{
			JsonPager pa = new JsonPager();
			result.put("state", STATUS_SUCC);
		
			Pager pager = getPager();
			int page = request(MOVE_TO_PAGE_NAME).intValue(1);
			if (pager != null){
				pager.moveTo(page);
				pa.initData(pager);
				result.put("pager", pa);
			}else{
				result.put("state", STATUS_FAILED);
				result.put("msg", "notFind");
			}
		}catch(Exception e){
			result.put("state", STATUS_FAILED);
			result.put("msg", "查询异常:"+e.getMessage());
			logger.error("查询异常"+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
	
		return finish();
	}
	public RequestVariant requestDaoWeb(String name){
		return super.request(name);
	}
	public RequestVariant request(String name) {
		if(this.encrypt){
			String[] values =getRequest().getParameterValues(name);
			String[] aesValues = paramAES(values,name);
			return new RequestVariant(aesValues);
		}else{
			return super.request(name);
		}
	}
	private String[] paramAES(String[] values,String name) {
		if(values==null){
			return null;
		}
		List<String> a = new ArrayList(); 
		for (String string : values) {
			try{
				if(AESUtil.isAES(string)){
					String aes = AESUtil.decrypt(string);
					a.add(aes);
				}else{
					throw Exceptions.code("EncryptException");
				}
			}catch(Exception e){
				logger.info("参数解密失败,参数:"+name+",value:"+string,e);
				throw Exceptions.code("EncryptException");
			}
			
		}
		return (String[]) a.toArray(new String[a.size()]);
	}
	
	public Object finish( ){
		try{
			doLog( null);
		}catch(Exception e){
			logger.info("敏感日志记录失败:"+e.getMessage(),e);
		}
		return super.finish();
	}
	public Object success( ){
		try{
			doLog( null);
		}catch(Exception e){
			logger.info("敏感日志记录失败:"+e.getMessage(),e);
		}
		return super.success();
	}
	public Object finish(Map result){
		try{
			doLog( result);
		}catch(Exception e){
			logger.info("敏感日志记录失败:"+e.getMessage(),e);
		}
		return super.finish();
	}
	public Object success(Map result){
		try{
			doLog( result);
		}catch(Exception e){
			logger.info("敏感日志记录失败:"+e.getMessage(),e);
		}
		return super.success();
	}
	
	public void doLog(Map result) throws Exception{
		String objectName = super.request("objectName").stringValue();
		String objectEvent = super.request("objectEvent").stringValue();
		AppSensitiveConfig c = SensitiveHisHandler.getInstance().getSensitiveConfig(objectName,objectEvent);
		if(c!= null){
			String taskId = null;
			String caseId  = null;
			String contractId = null;
			String contractNo = null;
			String othRecord = null;
			if(c.getRequest()!=null&&c.getRequest().equals("T")){
				taskId = SensitiveHisHandler.getInstance().getRequestValue(requestParasMap(),"taskid");
			    caseId = SensitiveHisHandler.getInstance().getRequestValue(requestParasMap(),"caseid");
			    contractId = SensitiveHisHandler.getInstance().getRequestValue(requestParasMap(),"contractid");
			    contractNo = SensitiveHisHandler.getInstance().getRequestValue(requestParasMap(),"contractno");
			    othRecord = SensitiveHisHandler.getInstance().getRequestValue(requestParasMap(),c.getOthRecord());
			}
			String resultString = "";
		    if(result!= null && result.containsKey("state")){
		    	resultString = result.get("state").equals(STATUS_SUCC)?"success":"fail";
		    }
		    SensitiveHisHandler.getInstance().saveLog(getUserId(), c.getModleType(), c.getOperateType(),resultString, 
		    				c.getEncrypt().equals("F")||taskId == null?taskId:AESUtil.decrypt(taskId), 
		    				c.getEncrypt().equals("F")||caseId == null?caseId:AESUtil.decrypt(caseId), 
		    				c.getEncrypt().equals("F")||contractId == null?contractId:AESUtil.decrypt(contractId), 
		    				c.getEncrypt().equals("F")||contractNo == null?contractNo:AESUtil.decrypt(contractNo),
		    				c.getEncrypt().equals("F")||othRecord == null?othRecord:AESUtil.decrypt(othRecord));
		}
	}
}
