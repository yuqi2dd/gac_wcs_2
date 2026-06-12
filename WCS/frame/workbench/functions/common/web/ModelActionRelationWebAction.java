package workbench.functions.common.web;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.StringUtils;

public class ModelActionRelationWebAction extends DaoWebAction{
	
	public Object actQuery(){
		String model_action_relation_searchid=request("model_action_relation_searchid").stringValue();
		model_action_relation_searchid=StringUtils.isNullOrEmpty(model_action_relation_searchid)?null:model_action_relation_searchid.trim();
		String model_action_relation_userid=request("model_action_relation_userid").stringValue();
		model_action_relation_userid=StringUtils.isNullOrEmpty(model_action_relation_userid)?null:model_action_relation_userid.trim();
		String model_action_relation_updatedate=request("model_action_relation_updatedate").stringValue();
		model_action_relation_updatedate=StringUtils.isNullOrEmpty(model_action_relation_updatedate)?null:model_action_relation_updatedate.trim();
		
		SqlBuilder sql=new SqlBuilder().sql("select sm.model_name modelName,mar.model_id modelId,mar.jsp"
				+ ",mar.action,mar.method,mar.updator,mar.update_time updateTime "
				+ "from MODEL_ACTION_RELATION mar,sm_model sm where mar.model_id=sm.model_id ");
		
		if(model_action_relation_searchid!=null){
			sql.sql(" and mar.model_id=?",model_action_relation_searchid);
		}
		if(model_action_relation_userid!=null){
			sql.sql(" and upper(mar.updator) like ?","%"+model_action_relation_userid.toUpperCase()+"%");
		}
		if(model_action_relation_updatedate!=null){
			sql.sql(" and to_char(mar.update_time,'yyyy-mm-dd') = ?",model_action_relation_updatedate);
		}
		
		sql.sql("order by sm.model_name,mar.jsp,mar.action,mar.method");
		this.makePagerNew_SQL(sql.end());
		
		this.getRequest().getSession().setAttribute("model_action_relation_searchid", model_action_relation_searchid);
		this.setTransientVar("model_action_relation_searchid", model_action_relation_searchid);
		this.getRequest().getSession().setAttribute("model_action_relation_userid", model_action_relation_userid);
		this.setTransientVar("model_action_relation_userid", model_action_relation_userid);
		this.getRequest().getSession().setAttribute("model_action_relation_updatedate", model_action_relation_updatedate);
		this.setTransientVar("model_action_relation_updatedate", model_action_relation_updatedate);
		
		List model_id_name_li=EnumLoader.getInstance().loadByName("model_id_name").getData();
		this.setTransientVar("model_id_name_li", model_id_name_li);
		return finish();
	}
	
	public Object actAdd(){
		String modelId=request("modelId").stringValue();
		modelId=StringUtils.isNullOrEmpty(modelId)?null:modelId.trim();
		String jsp=request("jsp").stringValue();
		jsp=StringUtils.isNullOrEmpty(jsp)?null:jsp.trim();
		String action=request("action").stringValue();
		action=StringUtils.isNullOrEmpty(action)?null:action.trim();
		String method=request("method").stringValue();
		method=StringUtils.isNullOrEmpty(method)?null:method.trim();
		
		SqlBuilder sqlBuilder=new SqlBuilder().sql("insert into MODEL_ACTION_RELATION (model_id,jsp,action,method,updator) VALUES (?,?,?,?,?)",modelId,jsp,action,method,this.getUserId());
		try {
			JdbcTemplateEx.getInstance().update(sqlBuilder.end());
		} catch (Exception e) {
			throw Exceptions.code(e.getMessage());
		}
		return actQuery();
	}
	
	public Object actPreUpdate(){
		String modelId=request("modelId").stringValue();
		modelId=StringUtils.isNullOrEmpty(modelId)?null:modelId.trim();
		String jsp=request("jsp").stringValue();
		jsp=StringUtils.isNullOrEmpty(jsp)?null:jsp.trim();
		String action=request("action").stringValue();
		action=StringUtils.isNullOrEmpty(action)?null:action.trim();
		String method=request("method").stringValue();
		method=StringUtils.isNullOrEmpty(method)?null:method.trim();
		
		SqlBuilder sql=new SqlBuilder().sql("select sm.model_name,mar.model_id,mar.jsp,mar.action,mar.method from MODEL_ACTION_RELATION mar,sm_model sm where mar.model_id=sm.model_id and mar.model_id=? and mar.jsp=? ",modelId,jsp);
		
		if (null==action||"".equals(action)) {
			sql.sql(" and mar.action is null ");
		}else{
			sql.sql(" and mar.action=? ",action);
		}
		
		if (null==method||"".equals(method)) {
			sql.sql(" and mar.method is null ");
		}else{
			sql.sql(" and mar.method=? ",method);
		}
		
		Map<String, String> modelActionMap=JdbcTemplateEx.getInstance().findFirst(sql.end());
		
		this.setTransientVar("modelActionMap", modelActionMap);
		
		return finish();
	}
	
	public Object actUpdate(){
		String modelIdOld=request("modelIdOld").stringValue();
		modelIdOld=StringUtils.isNullOrEmpty(modelIdOld)?null:modelIdOld.trim();
		String jspOld=request("jspOld").stringValue();
		jspOld=StringUtils.isNullOrEmpty(jspOld)?null:jspOld.trim();
		String actionOld=request("actionOld").stringValue();
		actionOld=StringUtils.isNullOrEmpty(actionOld)?null:actionOld.trim();
		String methodOld=request("methodOld").stringValue();
		methodOld=StringUtils.isNullOrEmpty(methodOld)?null:methodOld.trim();
		
		String modelId=request("modelId").stringValue();
		modelId=StringUtils.isNullOrEmpty(modelId)?null:modelId.trim();
		String jsp=request("jsp").stringValue();
		jsp=StringUtils.isNullOrEmpty(jsp)?null:jsp.trim();
		String action=request("action").stringValue();
		action=StringUtils.isNullOrEmpty(action)?null:action.trim();
		String method=request("method").stringValue();
		method=StringUtils.isNullOrEmpty(method)?null:method.trim();
		
		SqlBuilder sql=new SqlBuilder().sql("update MODEL_ACTION_RELATION set updator=?,update_time=?,jsp=?",this.getUserId(),new Timestamp(new Date().getTime()),jsp);
		
		if (null==action||"".equals(action)) {
			sql.sql(" ,action=null ");
		}else{
			sql.sql(" ,action=? ",action);
		}
		
		if (null==method||"".equals(method)) {
			sql.sql(" ,method=null ");
		}else{
			sql.sql(" ,method=? ",method);
		}
		
		sql.sql(" where model_id=? and jsp=?",modelIdOld,jspOld);
		
		if (null==actionOld||"".equals(actionOld)) {
			sql.sql(" and action is null ");
		}else{
			sql.sql(" and action=? ",actionOld);
		}
		
		if (null==methodOld||"".equals(methodOld)) {
			sql.sql(" and method is null ");
		}else{
			sql.sql(" and method=? ",methodOld);
		}
		
		try {
			JdbcTemplateEx.getInstance().update(sql.end());
		} catch (Exception e) {
			throw Exceptions.code(e.getMessage());
		}
		
		return actQuery();
	}
	
	public Object actDelete(){
		String modelId=request("modelId").stringValue();
		modelId=StringUtils.isNullOrEmpty(modelId)?null:modelId.trim();
		String jsp=request("jsp").stringValue();
		jsp=StringUtils.isNullOrEmpty(jsp)?null:jsp.trim();
		String action=request("action").stringValue();
		action=StringUtils.isNullOrEmpty(action)?null:action.trim();
		String method=request("method").stringValue();
		method=StringUtils.isNullOrEmpty(method)?null:method.trim();
		
		SqlBuilder sql=new SqlBuilder().sql("delete from MODEL_ACTION_RELATION where model_id=? and jsp=?",modelId,jsp);
		
		if (null==action||"".equals(action)) {
			sql.sql(" and action is null ");
		}else{
			sql.sql(" and action=? ",action);
		}
		
		if (null==method||"".equals(method)) {
			sql.sql(" and method is null ");
		}else{
			sql.sql(" and method=? ",method);
		}
		
		JdbcTemplateEx.getInstance().update(sql.end());
		return actQuery();
	}
	
	public Object actPageMoveNext() {
		super.actPageMoveNext();
		setModelId();
		return finish();
	}

	public Object actPageMovePrev() {
		super.actPageMovePrev();
		setModelId();
		return finish();
	}

	public Object actPageMoveTo() {
		super.actPageMoveTo();
		setModelId();
		return finish();
	}
	
	public void setModelId() {
		String model_action_relation_searchid=(String) this.getRequest().getSession().getAttribute("model_action_relation_searchid");
		this.setTransientVar("model_action_relation_searchid",model_action_relation_searchid);
		String model_action_relation_userid=(String) this.getRequest().getSession().getAttribute("model_action_relation_userid");
		this.setTransientVar("model_action_relation_userid",model_action_relation_userid);
		String model_action_relation_updatedate=(String) this.getRequest().getSession().getAttribute("model_action_relation_updatedate");
		this.setTransientVar("model_action_relation_updatedate",model_action_relation_updatedate);
		List model_id_name_li=EnumLoader.getInstance().loadByName("model_id_name").getData();
		this.setTransientVar("model_id_name_li", model_id_name_li);
	}
	
	public void actGetAuthorizationGateStatus(){
		SQL sql=SQL.begin().sql("select PARAM_VALUE from SM_SYSTEM_PARAM where PARAM_NAME='authorization_gate'").end();
		Map m=JdbcTemplateEx.getInstance().findFirst(sql);
		if (m!=null&&"Y".equals(m.get("PARAM_VALUE"))) {
			this.setTransientVar("ajaxString","Y");
		}else {
			this.setTransientVar("ajaxString","N");
		}
		
	}
	
	public void actChangeAuthorizationGateStatus(){
		String authorizationGateStatus=request("authorizationStatus").stringValue();
		SQL sql=SQL.begin().sql("update SM_SYSTEM_PARAM set PARAM_VALUE=? where PARAM_NAME='authorization_gate'",authorizationGateStatus).end();
		JdbcTemplateEx.getInstance().update(sql);
		this.setTransientVar("ajaxString","ÐÞ¸Ä³É¹¦");
	}
}
