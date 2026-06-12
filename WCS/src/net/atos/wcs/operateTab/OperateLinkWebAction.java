package net.atos.wcs.operateTab;

import java.util.List;

import net.atos.wcs.entity.operate.CaseOperate;
import net.atos.wcs.entity.operate.CaseOperateLink;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;

/**
 * 功能按钮配置 Action类
 * */
public class OperateLinkWebAction extends DaoWebAction{
	
	/**
	 * 查询功能按钮配置列表
	 * */
	public Object actQuery(){
		
		//查询条件
		String type = this.request("type").stringValue();
		String caseTypeId = this.request("caseTypeId").stringValue();
		String taskCategoryId = this.request("taskCategoryId").stringValue();
		String operateCode = this.request("operateCode").stringValue();
		String position = this.request("position").stringValue();
		
		SqlBuilder sqlBuilder =  SQL.begin().sql(
				"select ccol.id," +
				"       tct.case_type_name_cn,                                        "+
				"       cco.operate_name,                              "+
				"       sp.position_name,                                  "+
				"       ttc.task_category_name_cn, "+
				"       decode(ccol.type, 'C', '案件类型', 'T', '任务类型' ) type_name_cn, " +
				"		ccol.case_type_id,                       "+
				"       ccol.operate_code,                              "+
				"       ccol.position_id,                                  "+
				"       ccol.is_sme,                                  "+
				"       ccol.type, " +
				"       ccol.operate_order " +
				"	from ct_case_operate_link ccol           "+
				"       left join th_case_type tct on tct.case_type_id = ccol.case_type_id         "+
				"       left join ct_case_operate cco on ccol.operate_code = cco.operate_code           "+
				"       left join sm_position sp on sp.position_id = ccol.position_id       "+
				"       left join th_task_category ttc on ttc.task_category_id =  ccol.task_category_id where 1=1 "
				);
		
		//查询条件判断
		if(type!=null&&!"".equals(type)){
			sqlBuilder.sql(" and ccol.type =?",type);
		}
		if(caseTypeId!=null&&!"".equals(caseTypeId)){
			sqlBuilder.sql(" and ccol.case_Type_Id =?",caseTypeId);
		}
		if(taskCategoryId!=null&&!"".equals(taskCategoryId)){
			sqlBuilder.sql(" and ccol.task_category_id =?",taskCategoryId);
		}
		if(operateCode!=null&&!"".equals(operateCode)){
			sqlBuilder.sql(" and ccol.operate_Code =?",operateCode);
		}
		if(position!=null&&!"".equals(position)){
			sqlBuilder.sql(
					" and (ccol.position_Id = ? " +
					"		or (ccol.position_Id is null                                                                            "+
					"			and ccol.task_category_id in (select task_category_id                                              "+
					"                                            from th_task_category_position tp                                 "+
					" 											where tp.position_id = ?))                                          "+
					" 		or (ccol.position_Id is  null                                                                       "+
					"				and ccol.task_category_id is null                                                          "+
					"				and ccol.case_type_id in (select case_type_id                                                  "+
					"                                            from th_task_category                                             "+
					"                                           where task_category_id in (select task_category_id                 "+
					"                                                                         from th_task_category_position tp    "+
					" 																			where tp.position_id = ?)))" +
					"       or (ccol.position_Id is  null                                                                       "+
					"				and ccol.task_category_id is null                                                          "+
					"				and ccol.case_type_id is null))",  
					position,position,position);
		}
		sqlBuilder.sql("order by decode(ccol.type, 'C',1,2) ,cco.operate_code,ccol.case_type_id,ccol.task_category_id,ccol.position_id ");
		
		this.makePagerNew_SQL(sqlBuilder.end());
		
		actPreAdd();
		
		//返回查询条件
		setTransientVar("type",type);
		setTransientVar("caseTypeId",caseTypeId);
		setTransientVar("operateCode",operateCode);
		setTransientVar("position",position);
		setTransientVar("taskCategoryId",taskCategoryId);
		return finish();
		
	}
	
	/**
	 * 查询功能按钮配置列表
	 * */
	public Object actQuery2(){
		
		
		SqlBuilder sqlBuilder =  SQL.begin().sql(
				"select ccol.id," +
				"       tct.case_type_name_cn,                                        "+
				"       cco.operate_name,                              "+
				"       sp.position_name,                                  "+
				"       ttc.task_category_name_cn, "+
				"       decode(ccol.type, 'C', '案件类型', 'T', '任务类型' ) type_name_cn, " +
				"		ccol.case_type_id,                       "+
				"       ccol.operate_code,                              "+
				"       ccol.position_id,                                  "+
				"       ccol.type, " +
				"       ccol.operate_order " +
				"	from ct_case_operate_link ccol           "+
				"       left join th_case_type tct on tct.case_type_id = ccol.case_type_id         "+
				"       left join ct_case_operate cco on ccol.operate_code = cco.operate_code           "+
				"       left join sm_position sp on sp.position_id = ccol.position_id       "+
				"       left join th_task_category ttc on ttc.task_category_id =  ccol.task_category_id where 1=1 "
						);
		sqlBuilder.sql("order by decode(ccol.type, 'C',1,2) ,cco.operate_code,ccol.case_type_id,ccol.task_category_id,ccol.position_id ");
		
		this.makePagerNew_SQL(sqlBuilder.end());
		
		actPreAdd();
		
		return finish();
		
	}
	
	/**
	 * 功能按钮配置 新增页面
	 * */
	public Object actPreAdd(){
		
		//阶段
		SQL caseTypeSql= SQL.begin().sql("select  * from  th_case_type ").end();
		
		List<?> caseTypeList = JdbcTemplateEx.getInstance().find(caseTypeSql);
		
		//队列
		SQL taskCategorySql= SQL.begin().sql("select  task_category_id,task_category_name_cn from  th_task_category ").end();
		
		List<?> taskCategoryList = JdbcTemplateEx.getInstance().find(taskCategorySql);
		
		//功能按钮
		SQL operateSql= SQL.begin().sql("select  * from  ct_case_operate ").end();
		
		List<?> operateList = JdbcTemplateEx.getInstance().find(operateSql);
		
		//岗位
		SQL positionSql= SQL.begin().sql("select  position_id,position_name from  sm_position").end();
		
		List<?> positionList = JdbcTemplateEx.getInstance().find(positionSql);
		
		
		setTransientVar("caseTypeList",caseTypeList);
		setTransientVar("operateList",operateList);
		setTransientVar("positionList",positionList);
		setTransientVar("taskCategoryList",taskCategoryList);

		return success();
		
	}
	
	/**
	 * 新增功能按钮配置 
	 * */
	public Object actAdd(){
		int operateOrder = this.request("operateOrder").intValue();
		String type = this.request("type").stringValue();
		String operateCode = this.request("operateCode").stringValue();
		String position = this.request("position").stringValue();
		String isSME = this.request("isSME").stringValue();
		CaseOperateLink col = new CaseOperateLink();
		if(OperateLinkHandler.TASK_TYPE.equals(type)){
			String caseTypeId = this.request("caseTypeId").stringValue();
			String taskCategoryId = this.request("taskCategoryId").stringValue();
			col.setCaseTypeId(caseTypeId);
			col.setTaskCategoryId(taskCategoryId);
		}
		col.setIsSME(isSME);
		col.setOperateCode(operateCode);
		col.setPosition(position);
		col.setType(type);
		col.setOperateOrder(operateOrder);
		
		HibernateTemplateEx.getInstance().save(col);
		HibernateTemplateEx.getInstance().flush();
		
		actQuery2();
		
		OperateLinkHandler.initial();
		return success();
		
	}
	
	/**
	 * 删除功能按钮配置 
	 * */
	public Object actDelete(){
		
		String id =this.request("id").stringValue();
		
		if(id!=null&&!"".equals(id)){
			CaseOperateLink col= (CaseOperateLink) HibernateTemplateEx.getInstance().get(CaseOperateLink.class, id);
			HibernateTemplateEx.getInstance().delete(col);
			HibernateTemplateEx.getInstance().flush();
		}
		actQuery2();
		OperateLinkHandler.initial();
		return success();
		
	}
	
	
	/**
	 * 新增功能按钮配置时检查是否已经存在记录
	 * */
	public Object actCheckAdd(){
		
		String type = this.request("type").stringValue();
		String operateCode = this.request("operateCode").stringValue();
		String position = this.request("position").stringValue();
		String isSME = this.request("isSME").stringValue();
		
		if(OperateLinkHandler.CASE_TYPE.equals(type)){
			//第一步，如果岗位值不为空
			if(position!=null&&!"".equals(position)){
				
				SQL sql= SQL.begin().sql("select * from  ct_case_operate_link " +
						"where type=? and case_Type_Id is null and operate_code=? and task_Category_Id is null and position_id is null and is_sme=? ",
						type,operateCode, isSME).end();
				List<?> result=JdbcTemplateEx.getInstance().find(sql);
				//判断上一级的配置是否存在
				if(result.size()>0){//如果存在，则不能添加
					setTransientVar("ajaxString","A");
					return finish();
				}else{//如果不存在，则继续判断当前配置是否存在				
					SQL sql2= SQL.begin().sql("select * from  ct_case_operate_link " +
							"where type=? and case_Type_Id is null and operate_code=? and task_Category_Id is null and position_id =? and is_sme=? ",
							type,operateCode,position, isSME).end();
					List<?> result2=JdbcTemplateEx.getInstance().find(sql2);
					if(result2.size()>0){//如果当前配置信息存在，则不能添加
						setTransientVar("ajaxString","B");
						return finish();
					}
				}
				
			}
			else{
				SQL sql= SQL.begin().sql("select * from  ct_case_operate_link " +
						"where type=? and case_Type_Id is null and operate_code=? and task_Category_Id is null and position_id is null and is_sme=? ",
						type,operateCode, isSME).end();
				List<?> result=JdbcTemplateEx.getInstance().find(sql);
				if(result.size()>0){
					setTransientVar("ajaxString","B");
					return finish();
				}
			}
		}
		if(OperateLinkHandler.TASK_TYPE.equals(type)){
			String caseTypeId = this.request("caseTypeId").stringValue();
			String taskCategoryId = this.request("taskCategoryId").stringValue();
			//第一步，如果岗位值不为空
			if(position!=null&&!"".equals(position)){
				
				SQL sql= SQL.begin().sql("select * from  ct_case_operate_link " +
						"where type=? and case_Type_Id=? and operate_code=? and task_Category_Id=? and position_id is null and is_sme=? ",
						type,caseTypeId,operateCode,taskCategoryId, isSME).end();
				List<?> result=JdbcTemplateEx.getInstance().find(sql);
				//判断上一级的配置是否存在
				if(result.size()>0){//如果存在，则不能添加
					setTransientVar("ajaxString","A");
					return finish();
				}else{//如果不存在，则继续判断当前配置是否存在				
					SQL sql2= SQL.begin().sql("select * from  ct_case_operate_link " +
							"where type=? and case_Type_Id=? and operate_code=? and task_Category_Id=? and position_id =? and is_sme=? ",
							type,caseTypeId,operateCode,taskCategoryId,position, isSME).end();
					List<?> result2=JdbcTemplateEx.getInstance().find(sql2);
					if(result2.size()>0){//如果当前配置信息存在，则不能添加
						setTransientVar("ajaxString","B");
						return finish();
					}
				}
				
			}
			else if(taskCategoryId!=null&&!"".equals(taskCategoryId)){
				SQL sql= SQL.begin().sql("select * from  ct_case_operate_link " +
						"where type=? and case_Type_Id=? and operate_code=? and task_Category_Id is null and position_id is null and is_sme=? ",
						type,caseTypeId,operateCode, isSME).end();
				List<?> result=JdbcTemplateEx.getInstance().find(sql);
				if(result.size()>0){
					setTransientVar("ajaxString","A");
					return finish();
				}else{
					SQL sql2= SQL.begin().sql("select * from  ct_case_operate_link " +
							"where type=? and case_Type_Id=? and operate_code=? and task_Category_Id=? and position_id is null and is_sme=? ",
							type,caseTypeId,operateCode,taskCategoryId, isSME).end();
					List<?> result2=JdbcTemplateEx.getInstance().find(sql2);
					if(result2.size()>0){
						setTransientVar("ajaxString","B");
						return finish();
					}
				}
				
			}
			else if(caseTypeId!=null&&!"".equals(caseTypeId)){
				
				SQL sql= SQL.begin().sql("select * from  ct_case_operate_link " +
						"where type=? and case_Type_Id is null and operate_code=? and task_Category_Id is null and position_id is null and is_sme=? ",
						type,operateCode,isSME).end();
				List<?> result=JdbcTemplateEx.getInstance().find(sql);
				if(result.size()>0){
					setTransientVar("ajaxString","A");
					return finish();
				}else{
					SQL sql2= SQL.begin().sql("select * from  ct_case_operate_link " +
							"where type=? and case_Type_Id=? and operate_code=? and task_Category_Id is null and position_id is null and is_sme=? ",
							type,caseTypeId,operateCode, isSME).end();
					List<?> result2=JdbcTemplateEx.getInstance().find(sql2);
					if(result2.size()>0){
						setTransientVar("ajaxString","B");
						return finish();
					}
				}
				
			}
			else{
				SQL sql= SQL.begin().sql("select * from  ct_case_operate_link " +
						"where type=? and case_Type_Id is null and operate_code=? and task_Category_Id is null and position_id is null and is_sme=? ",
						type,operateCode, isSME).end();
				List<?> result=JdbcTemplateEx.getInstance().find(sql);
				if(result.size()>0){
					setTransientVar("ajaxString","B");
					return finish();
				}
			}
		}
		
		return finish();
		
	}
	

}
