package net.atos.wcs.outsorc.smeweb;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import net.atos.wcs.agent.AbstractAgentCase;
import net.atos.wcs.agent.AssignError;
import net.atos.wcs.contract.web.service.ContractSumHander;
import net.atos.wcs.entity.agent.AgentInfomation;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.litiga.LitigaCase;
import net.atos.wcs.entity.outsource.OutsourceCase;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.outsorc.OutsourceConstant;
import net.atos.wcs.outsorc.helper.OutSourceHelper;
import net.atos.wcs.task.TaskConstant;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.HqlPageViewer;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.core.model.view.IPageViewer;
import workbench.core.model.view.Pager;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class SMEOutsourceAssignWebAction extends DaoWebAction{

	public Object actQuery(){
		String preTaskCat = TaskConstant.OUT_PRE_SME_CATEGORY;
		List list = OutSourceHelper.getInstance().getOutSourceList(this.getUserId(), this.getPositionId(), preTaskCat, true);
		
		this.setTransientVar("caseList", list);
		//将按岗位统计预派案数量改为按区域统计预派案数量
		/*SQL sqlCount = SQL.begin().sql("select count(0) from PM_OUTSOURCE_CASE po LEFT JOIN TH_RU_TASK tt ON po.TASK_ID =tt.TASK_ID WHERE tt.CLOSED_TIME IS NULL and po.OPERATE_POSITION=?", this.getPositionId())
			.sql(" and po.STATUS=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
			.end();*/
		Integer count =OutSourceHelper.getInstance().getOutSourceCount(this.getUserId(), this.getPositionId(), true);;
		
		this.setTransientVar("preAssignedCount", count);
		return finish();
	}
	
	public Object actPreAssign(){
		String regionCode = request("regionCde").stringValue();
		String dueDateStr = request("dueDate").stringValue();
		Date dueDate = null;
		try{
			dueDate = DateUtils.parse(dueDateStr, DateUtils.DATE_PATTERN_S);;
		}catch (Exception e) {
			Exceptions.code("DueDate parse error");
		}
		
		//caogy052 预派案前先将当前岗位当前用户的预派案状态的案件还原
		//SQL sql = SQL.begin().sql("update pm_outsource_case set status = '?' where status = 'P' and operator = '?' and operate_position = '?'",OutsourceConstant.OUTSOURCE_STATUS_CANCEL,this.getUserId(),this.getPositionId()).end();
		//JdbcTemplateEx.getInstance().execute(sql.toString());
		
		List<AssignError> errorList = OutSourceHelper.getInstance().preAssignSME(regionCode,this.getPositionId(),this.getUserId(),dueDate);
		
		this.setTransientVar("errorList", errorList);
		return actViewAssignResult(regionCode);
	}
	/**
	 * 派案前的检查：检查是否外包公司已经合同有效期是否到期
	 */
	public Object actCheckAssign(){
		String[] contractNos = request("contractNos").stringArrayValue();
		String type = request("type").stringValue();
		SqlBuilder sb = SQL.begin().sql("select cs, oc, t ,ai from CaseSumNew cs, OutsourceCase oc, RuTask t ,AgentInfomation ai where cs.caseId=oc.caseId and oc.taskId=t.taskId  and ai.positionId=oc.positionId")		
		.sql(" and t.caseId not in ( select rt.caseId from RuTask rt where rt.taskCategoryId=?  and rt.closedTime is null)",TaskConstant.PRE_LITIGAT_CATEGORY);
		
		OutSourceHelper.addRegionCndt(sb, true,true, "cs", "t", 1, this.getUserId(), this.getUserId(), this.getPositionId());
		
		sb.sql(" and oc.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
		.sql(" and t.closedTime is null");
		
		if(type.equals("PART")){
			sb.sql(" and oc.contractNo").in(contractNos);
		}
		SQL sql = sb.end();
	
		List<?> caseList = HibernateTemplateEx.getInstance().findByHQL(sql);
		
		StringBuilder checkResult = new StringBuilder();
		checkResult.append("以下合同号：");
		for(Iterator<?> it=caseList.iterator();it.hasNext();){
			Object[] o = (Object[])it.next();
			CaseSumNew caseSum = (CaseSumNew)o[0];
			OutsourceCase osc = (OutsourceCase)o[1];
			AgentInfomation  ai= (AgentInfomation)o[3];
			//如果退案日期在  不在合同有效日期内，即小于 有效起始日期  或者大于有效终止日期
			if(osc.getDueDate().compareTo(ai.getPartnerStartDate())<0||osc.getDueDate().compareTo(ai.getPartnerEndDate())>0){
				checkResult.append(caseSum.getContractNo()+";");
			}
		}
		
		if(checkResult.toString().equals("以下合同号：")){//如果没有在合同有效外派案的
			this.setTransientVar("ajaxString","Y");
		}
		else{
			this.setTransientVar("ajaxString", checkResult.toString()+"退案日期不在对应外包公司签约的合同有效日期内，请更改退案日期，或者更改合同有效日期！");
		}
		return success();
	}
	
	public Object actAssign(){
		String[] contractNos = request("chkContractNo").stringArrayValue();
		String type = request("type").stringValue();
		
		/*SqlBuilder sb = SQL.begin().sql("select cs, oc, t from CaseSumNew cs, OutsourceCase oc, RuTask t where cs.caseId=oc.caseId and oc.taskId=t.taskId")
			.sql(" and oc.operatePosition=?",this.getPositionId())
			.sql(" and oc.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
			.sql(" and t.closedTime is null");*/
		SqlBuilder sb = SQL.begin().sql("select cs, oc, t from CaseSumNew cs, OutsourceCase oc, RuTask t where cs.caseId=oc.caseId and oc.taskId=t.taskId")		
		.sql(" and cs.smeFlag = 'Y' and t.caseId not in ( select rt.caseId from RuTask rt where rt.taskCategoryId=?  and rt.closedTime is null)",TaskConstant.PRE_LITIGAT_CATEGORY);
		//.sql(" and oc.status != ? )",OutsourceConstant.OUTSOURCE_STATUS_ASSIGNING);

		OutSourceHelper.addRegionCndt(sb, true, true,"cs", "t", 1, this.getUserId(), this.getUserId(), this.getPositionId());
		
		sb.sql(" and oc.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
		.sql(" and t.closedTime is null");
		
		if(type.equals("PART")){
			sb.sql(" and oc.contractNo").in(contractNos);
		}
		SQL sql = sb.end();
	
		List<?> caseList = HibernateTemplateEx.getInstance().findByHQL(sql);
		
		StringBuilder contractNosBuilder = new StringBuilder();
		contractNosBuilder.append(" and o.contractNo in (");
		
		//当全选时,选出这次派案的caseIds
		if(type.equals("ALL")){
			for(Iterator<?> it=caseList.iterator();it.hasNext();){
				Object[] o = (Object[])it.next();
				OutsourceCase cutsourceCase = (OutsourceCase)o[1];
				contractNosBuilder.append("'").append(cutsourceCase.getContractNo()).append("',");
			}
		} else {
			for(String contractNo:contractNos)
				contractNosBuilder.append("'").append(contractNo).append("',");
		}
		contractNosBuilder.deleteCharAt(contractNosBuilder.lastIndexOf(","));
		contractNosBuilder.append(")");
		
		List<AbstractAgentCase> errorCaseList = OutSourceHelper.getInstance().assignSME(this.getUserId(),caseList);
		
		this.setTransientVar("caseList", errorCaseList);
		
		//当全选时,选出这次派案的caseIds从pm_temp_outsource_litiga中清除
		if(type.equals("ALL")){
//			for(Iterator<?> it=caseList.iterator();it.hasNext();){
//				Object[] o = (Object[])it.next();
//				OutsourceCase cutsourceCase = (OutsourceCase)o[1];
//				if(cutsourceCase!=null){
//					String sqlDel="delete from pm_temp_outsource_litiga te  where te.contract_no='"+cutsourceCase.getContractNo()+"'";
//					JdbcTemplateEx.getInstance().execute(sqlDel);
//				}
//				
//			}
		} else {
//			for(String contractNo:contractNos){
//				String sqlDel="delete from pm_temp_outsource_litiga te  where te.contract_no='"+contractNo+"'";
//				JdbcTemplateEx.getInstance().execute(sqlDel);
//			}
			
		}
		return actAssignedResult(contractNosBuilder.toString());
	}
	
	public Object actViewAssignResult(){
	/*	SQL sql = SQL.begin().sql("select o,p.positionName,csn.stateNme as stateNme,csn.businessPartnerName from OutsourceCase o,Position p,RuTask task,CaseSumNew csn where o.taskId=task.taskId and task.caseId=csn.caseId and task.closedTime is null and o.positionId=p.positionId and o.operatePosition=? ",this.getPositionId())
			.sql(" and o.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
			.end();*/
        
		SQL sql = OutSourceHelper.getInstance().getAssignResult(this.getUserId(), this.getPositionId(),null, true);
		SQL countSql =  OutSourceHelper.getInstance().getAssignResultCount(this.getUserId(), this.getPositionId(),null, true);
		IPageViewer viewer = new HqlPageViewer(this.getEntityDao().getSessionFactory(),countSql,sql);
		Pager pager = new Pager(viewer, getPageSize());
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
		getInfo();
		return finish();
	}
	
	public Object actViewAssignResult(String regionCode){
		SQL sql = OutSourceHelper.getInstance().getAssignResult(this.getUserId(), this.getPositionId(),null, true);
		SQL countSql =  OutSourceHelper.getInstance().getAssignResultCount(this.getUserId(), this.getPositionId(),null, true);
		IPageViewer viewer = new HqlPageViewer(this.getEntityDao().getSessionFactory(),countSql,sql);
		Pager pager = new Pager(viewer, getPageSize());
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
		getInfo();
		return finish();
	}
	
	public Object actAssignedResult(String caseIdsStr){
		SQL sql = SQL.begin().sql("select o,p.positionName,csn.stateNme as stateNme,csn.businessPartnerName ")
				.sql(" from OutsourceCase o,Position p,RuTask task,CaseSumNew csn")
				.sql(" where o.taskId=task.taskId and task.caseId=csn.caseId and task.closedTime is null and o.positionId=p.positionId")
				.sql(caseIdsStr)
				.end();		
		this.makePager(sql);
		getInfo();
		return finish();
	}
	
	public Object actUpdatePosition(){
		String positionId = request("positionId").stringValue();
		String caseId = request("caseId").stringValue();
		
		SQL sql = SQL.begin().sql("select agent_id AGENTID from bd_agent_infomation where position_id=?",positionId).end();
		List list = JdbcTemplateEx.getInstance().find(sql);
		String agentId = null;
		if(list.size()>0){
			Map m = (Map)list.get(0);
			agentId = (String)m.get("AGENTID");
		}
		if(agentId == null || agentId.equals("")){
			this.setTransientVar("ajaxString", "该岗位未对应外包公司");
			return finish();
		}
//		OutsourceCase outCase = (OutsourceCase)HibernateTemplateEx.getInstance().get(OutsourceCase.class, caseId);
//		outCase.setPositionId(positionId);
//		outCase.setAgentCode(agentId);
//		HibernateTemplateEx.getInstance().update(outCase);
//		HibernateTemplateEx.getInstance().flush();
		try{
			OutSourceHelper.getInstance().updateOutsourceCasePosition(caseId, positionId, agentId);
			this.setTransientVar("ajaxString", "OK");
		}catch(Exception e){
			logger.error("更新岗位异常："+e.getMessage(),e);
			this.setTransientVar("ajaxString", e.getMessage());
		}
		
		return finish();
	}
	
	public Object actUpdateDueDate(){
		String dueDate = request("dueDate").stringValue();
		String contractNo = request("contractNo").stringValue();
		
		//OutsourceCase outCase = (OutsourceCase)HibernateTemplateEx.getInstance().get(OutsourceCase.class, caseId);
		OutsourceCase outCase = OutSourceHelper.getInstance().getOutsourceCaseByContractNo(contractNo);
		try{
			outCase.setDueDate(DateUtils.parse(dueDate, DateUtils.DATE_PATTERN_S));
			HibernateTemplateEx.getInstance().update(outCase);
			HibernateTemplateEx.getInstance().flush();
			this.setTransientVar("ajaxString", "OK");
		}catch(Exception e){
			this.setTransientVar("ajaxString", "ERROE");
		}
		return finish();
		
	}
	
	public Object actUpdatePlacType(){
		String placType = request("placType").stringValue();
		String contractNo = request("contractNo").stringValue();
		BigDecimal placAmount = null;
		String json = "{result:'false'}";
		//OutsourceCase outCase = (OutsourceCase)HibernateTemplateEx.getInstance().get(OutsourceCase.class, caseId);
		OutsourceCase outCase = OutSourceHelper.getInstance().getOutsourceCaseByContractNo(contractNo);
		//CaseSumNew caseSumNew = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		ContractSum contractSum =ContractSumHander.getInstance().getContractSumByNo(contractNo);
		outCase.setPlacType(placType);
		if(placType.equals("O")){
			placAmount = contractSum.getTotalOdAmt();
		} else {
			if(OutSourceHelper.getInstance().getCasePlacAmount(contractSum)!=null)
				placAmount = OutSourceHelper.getInstance().getCasePlacAmount(contractSum);
		}
		outCase.setPlacAmount(placAmount);
		HibernateTemplateEx.getInstance().update(outCase);
		HibernateTemplateEx.getInstance().flush();
		json = "{result:'true', placAmount:'"+placAmount.toString()+"'}";
		this.setTransientVar("ajaxString", json);
		return finish();
	}
	
	public Object actCancleAssign(){
		String[] contractNos = request("chkContractNo").stringArrayValue();
		SQL sql = SQL.begin().sql("select o from OutsourceCase o where o.status = ?",OutsourceConstant.OUTSOURCE_STATUS_PRE)
				.sql(" and not exists (select 1 from OutsourceCase poc where o.contractNo = poc.contractNo and poc.status = ? )",OutsourceConstant.OUTSOURCE_STATUS_ASSIGNING)
				.sql(" and o.contractNo").in(contractNos).end();
		final List<?> outsourceCaseList = HibernateTemplateEx.getInstance().findByHQL(sql);
		
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			@Override
			public Object doInHibernate(Session session) throws HibernateException {

				for(Iterator<?> it=outsourceCaseList.iterator();it.hasNext();){
					OutsourceCase outCase = (OutsourceCase)it.next();
					
					outCase.setStatus(OutsourceConstant.OUTSOURCE_STATUS_CANCEL);
					HibernateTemplateEx.getInstance().update(outCase);
				}
				return null;
			}
		});
		
		return this.actViewAssignResult();
	}
	
	private void getInfo(){
		SQL sql2 = SQL.begin().sql("select o from TaskCategory o where o.caseTypeId=?",TaskConstant.CASE_TYPE_OUTSRC)
			.sql(" or o.caseTypeId=?", TaskConstant.CASE_TYPE_LITIG ).end();
		List<?> categoryList = HibernateTemplateEx.getInstance().findByHQL(sql2);
		Map<String, TaskCategory> categoryMap = new HashMap<String, TaskCategory>();
		for(Iterator<?> it=categoryList.iterator();it.hasNext();){
			TaskCategory cat = (TaskCategory)it.next();
			categoryMap.put(cat.getTaskCategoryId(), cat);
		}
		this.setTransientVar("categoryMap", categoryMap);
		Map placTypeMap = EnumLoader.getInstance().loadByName("outTypeList").getDataMap();
		this.setTransientVar("placTypeMap", placTypeMap);
		List placTypeList = EnumLoader.getInstance().loadByName("List","outTypeList").getData();
		
		SQL sql3 = SQL.begin()
			.sql("select p from Position p where p.isOutsource=? ","Y")
			.sql("and p.positionId not in (select tcp.id.positionId  from TaskCategoryPosition tcp,TaskCategory tc where tcp.id.taskCategoryId = tc.taskCategoryId and tc.caseTypeId = ? ",TaskConstant.CASE_TYPE_LITIG)
			.sql("and tc.taskCategoryId not in  (?,?))",TaskConstant.LITIGA_INTERNAL_CATEGORY,TaskConstant.PRE_LITIGAT_CATEGORY).end();
		List<?> positionList = HibernateTemplateEx.getInstance().findByHQL(sql3);
		
		SQL sql4 = SQL.begin().sql("select p from Position p where p.positionId in (select tcp.id.positionId  from TaskCategoryPosition tcp,TaskCategory tc where tcp.id.taskCategoryId = tc.taskCategoryId and tc.caseTypeId = ? ",TaskConstant.CASE_TYPE_LITIG)
				.sql("and tc.taskCategoryId not in  (?,?))",TaskConstant.LITIGA_INTERNAL_CATEGORY,TaskConstant.PRE_LITIGAT_CATEGORY).end();
		List<?> litPositionList = HibernateTemplateEx.getInstance().findByHQL(sql4);
		
		this.setTransientVar("positionList", positionList);
		this.setTransientVar("litPositionList", litPositionList);
		this.setTransientVar("placTypeList", placTypeList);
	}
	
	//外包诉讼派案下拉选择诉讼岗位
	private void getOutSourceLitInfo(){
		SQL sql2 = SQL.begin().sql("select o from TaskCategory o where o.caseTypeId=?",TaskConstant.CASE_TYPE_OUTSRC)
			.sql(" or o.caseTypeId=?", TaskConstant.CASE_TYPE_LITIG ).end();
		List<?> categoryList = HibernateTemplateEx.getInstance().findByHQL(sql2);
		Map<String, TaskCategory> categoryMap = new HashMap<String, TaskCategory>();
		for(Iterator<?> it=categoryList.iterator();it.hasNext();){
			TaskCategory cat = (TaskCategory)it.next();
			categoryMap.put(cat.getTaskCategoryId(), cat);
		}
		this.setTransientVar("categoryMap", categoryMap);
		Map placTypeMap = EnumLoader.getInstance().loadByName("outTypeList").getDataMap();
		this.setTransientVar("placTypeMap", placTypeMap);
		List placTypeList = EnumLoader.getInstance().loadByName("List","outTypeList").getData();
		
		SQL sql3 = SQL.begin().sql("select p from Position p where p.positionId in (select tcp.id.positionId  from TaskCategoryPosition tcp,TaskCategory tc where tcp.id.taskCategoryId = tc.taskCategoryId and tc.caseTypeId = ? ",TaskConstant.CASE_TYPE_LITIG)
				.sql("and tc.taskCategoryId not in  (?,?))",TaskConstant.LITIGA_INTERNAL_CATEGORY,TaskConstant.PRE_LITIGAT_CATEGORY).end();
		List<?> positionList = HibernateTemplateEx.getInstance().findByHQL(sql3);
		
		this.setTransientVar("positionList", positionList);
		this.setTransientVar("placTypeList", placTypeList);
	}
	
	public Object actPageMoveNext(){
		super.actPageMoveNext();
		this.getInfo();
		
		return finish();
	}
	
	public Object actPageMovePrev(){
		
		super.actPageMovePrev();
		this.getInfo();
		
		return finish();
	}
	
	public Object actPageMoveTo(){
		super.actPageMoveTo();
		this.getInfo();
		
		return finish();
		
	}
	
	public Object actQueryOutLit(){
		SqlBuilder sqlBuilder = SQL.begin().sql("select region_cde REGION,count(0) COUNT,  sum(cc.total_od_amt) as AMOUNT from cm_case_sum cc, th_ru_task tt where cc.case_id=tt.case_id ");
				
		OutSourceHelper.addRegionCndt(sqlBuilder, false, true,"cc", "tt", 3, this.getUserId(), this.getUserId(), this.getPositionId());
				
		SQL sql= sqlBuilder	
				.sql(" and ((tt.task_category_id=? and tt.closed_time is null) and ",TaskConstant.PRE_LITIGAT_CATEGORY)
			.sql(" cc.case_id in (select case_id from th_ru_task where task_category_id =?  and closed_time is null)) group by region_cde",TaskConstant.PRE_OUTSOURCE_CATEGORY)
			.end();
		List<?> list = JdbcTemplateEx.getInstance().find(sql);
		this.setTransientVar("caseList", list);
		//将案岗位统计预派案数量改为按区域统计
		/*
		SQL sql2 = SQL.begin().sql("select count(0) from PM_OUTSOURCE_CASE o,pm_litiga_case p, PM_temp_outsource_litiga tem  WHERE o.case_id=p.case_id and tem.case_id=p.case_id")
			.sql(" and p.OPERATE_POSITION=? ", this.getPositionId())
			.sql(" and o.STATUS=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
			.sql(" and p.STATUS=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
			.end();*/
		sqlBuilder = SQL.begin().sql("select count(0) from PM_OUTSOURCE_CASE o,pm_litiga_case p, PM_temp_outsource_litiga tem ,cm_case_sum cc, th_ru_task tt WHERE o.case_id=p.case_id and tem.case_id=p.case_id and p.case_id=cc.case_id and o.task_id=tt.task_id ");
		OutSourceHelper.addRegionCndt(sqlBuilder, false,true, "cc","tt", 3, this.getUserId(), this.getUserId(), this.getPositionId());
		SQL sql2= sqlBuilder
		.sql(" and o.STATUS=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
		.sql(" and p.STATUS=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
		.sql(" and tt.closed_time is null")
		.end();
		
		Integer count = JdbcTemplateEx.getInstance().findInt(sql2);
		this.setTransientVar("preAssignedCount", count);
		return finish();
	}
	
	public Object actViewOutLitigaCases(){
		SqlBuilder sb = SQL.begin();
		String regionCde = request("regionCde").stringValue();
		sb.sql("select task.taskId,cs from RuTask task,CaseSumNew cs where cs.caseId=task.caseId and (task.task_category_id=? OR task.task_category_id=?) and task.closedTime is null AND task.POSITION_ID =? and cs.regionCde=?",TaskConstant.PRE_OUTSOURCE_CATEGORY,TaskConstant.PRE_LITIGAT_CATEGORY,this.getPositionId(), regionCde);
		SQL sql = sb.end();
		this.makePager(sql);
		return finish();
	}
	
	public Object actPreAssignOutLit(){
		String regionCode = request("regionCde").stringValue();
		String dueDateStr = request("outsourceDueDate").stringValue();
		Date outsourceDueDate = null;
		try{
			outsourceDueDate = DateUtils.parse(dueDateStr, DateUtils.DATE_PATTERN_S);;
		}catch (Exception e) {
			Exceptions.code("DueDate parse error");
		}
		dueDateStr = request("litigaDueDate").stringValue();
		Date litigaDueDate = null;
		try{
			litigaDueDate = DateUtils.parse(dueDateStr, DateUtils.DATE_PATTERN_S);;
		}catch (Exception e) {
			Exceptions.code("DueDate parse error");
		}
		List<AssignError> errorList = OutSourceHelper.getInstance().preAssignOutLit(regionCode,this.getPositionId(), this.getUserId(), outsourceDueDate, litigaDueDate);
		
		this.setTransientVar("errorList", errorList);
		return actViewAssignResultOutLit();
	}
	public Object actViewAssignResultOutLit(){
		
		/*SQL sql = SQL.begin().sql("select o,p.positionName,l,c.stateNme,c.businessPartnerName,taskCategory.taskCategoryId from OutsourceCase o,LitigaCase l,TempOutsourceLitiga te,Position p,RuTask task,CaseSumNew c,TaskCategory taskCategory")
			.sql(" where c.caseId=o.caseId and o.taskId=task.taskId and task.closedTime is null and o.positionId=p.positionId and o.caseId=l.caseId and te.caseId=o.caseId")
			.sql(" and l.operatePosition=? ",this.getPositionId())
			.sql(" and taskCategory.hand = o.hand and taskCategory.caseTypeId = ?",TaskConstant.CASE_TYPE_OUTSRC)
			.sql(" and o.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
			.sql(" and l.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
			.end();*/
		SqlBuilder sqlBuilder = SQL.begin().sql("select o,p.positionName,l,c.stateNme,c.businessPartnerName,taskCategory.taskCategoryId,c.repossStatus,c.overdueDD,c.absFlag from OutsourceCase o,LitigaCase l,TempOutsourceLitiga te,Position p,RuTask task,CaseSumNew c,TaskCategory taskCategory")
		.sql(" where c.caseId=o.caseId and o.taskId=task.taskId and task.closedTime is null and o.positionId=p.positionId and o.caseId=l.caseId and te.caseId=o.caseId");
		
		OutSourceHelper.addRegionCndt(sqlBuilder, true,true, "c","task", 3, this.getUserId(), this.getUserId(), this.getPositionId());
		SQL sql = sqlBuilder
		.sql(" and taskCategory.taskCategoryId = o.taskCategoryId and taskCategory.caseTypeId = ?",TaskConstant.CASE_TYPE_OUTSRC)
		.sql(" and o.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
		.sql(" and l.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
		.sql(" order by o.contractNo")
		.end();
		this.makePager(sql);
		this.getInfo();
		return finish();
	}
	
	public Object actViewAssignedResultOutLit(String caseIdsStr){
		
		SQL sql = SQL.begin().sql("select o,p.positionName,l,c.stateNme,c.businessPartnerName,taskCategory.taskCategoryId from OutsourceCase o,LitigaCase l,Position p,RuTask task,CaseSumNew c,TaskCategory taskCategory")
			.sql(" where c.caseId=o.caseId and o.taskId=task.taskId and task.closedTime is null and o.positionId=p.positionId and o.caseId=l.caseId")
			.sql(" and l.operatePosition=? ",this.getPositionId())
			.sql(" and taskCategory.taskCategoryId = o.taskCategoryId and taskCategory.caseTypeId = ?",TaskConstant.CASE_TYPE_OUTSRC)
			.sql(caseIdsStr)
			.sql(" order by o.contractNo")
			.end();
		this.makePager(sql);
		this.getInfo();
		return finish();
	}
	
	public Object actUpdatePositionOutLit(){
		final String positionId = request("positionId").stringValue();
		final String caseId = request("caseId").stringValue();
		SQL sql = SQL.begin().sql("select agent_id AGENTID from bd_agent_infomation where position_id=?",positionId).end();
		List list = JdbcTemplateEx.getInstance().find(sql);
		String agentId = null;
		if(list.size()>0){
			Map m = (Map)list.get(0);
			agentId = (String)m.get("AGENTID");
		}
		if(agentId == null || agentId.equals("")){
			this.setTransientVar("ajaxString", "该岗位未对应外包公司");
			return finish();
		}
		final String agentCode = agentId;
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			public Object doInHibernate(Session session) throws HibernateException {
				OutsourceCase outCase = (OutsourceCase)HibernateTemplateEx.getInstance().get(OutsourceCase.class, caseId);
				outCase.setPositionId(positionId);
				outCase.setAgentCode(agentCode);
				HibernateTemplateEx.getInstance().update(outCase);
				
				LitigaCase litigaCase = (LitigaCase)HibernateTemplateEx.getInstance().get(LitigaCase.class, caseId);
				litigaCase.setPositionId(positionId);
				litigaCase.setAgentCode(agentCode);
				HibernateTemplateEx.getInstance().update(litigaCase);
				return null;
			}
		});
		
		this.setTransientVar("ajaxString", "OK");
		return finish();
	}
	/*public Object actAssignOutLit(){
		String[] caseIds = request("chkCaseId").stringArrayValue();
		String type = request("type").stringValue();
		
		String currPositionId = this.getPositionId();
		String currUserId = this.getUserId();
		SqlBuilder sb1 = SQL.begin().sql("select cs, oc, t from CaseSumNew cs, OutsourceCase oc, RuTask t,TempOutsourceLitiga temp where cs.caseId=oc.caseId and oc.taskId=t.taskId and t.taskId=temp.outsourceTaskId")
			.sql(" and oc.operatePosition=? ",currPositionId)
			.sql(" and oc.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
			.sql(" and t.closedTime is null");
		
		SqlBuilder sb2 = SQL.begin().sql("select lc,t,temp from RuTask t,LitigaCase lc,TempOutsourceLitiga temp where t.taskId=lc.taskId and t.taskId=temp.litigaTaskId")
			.sql(" and lc.operatePosition=? ",currPositionId)
			.sql(" and lc.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
			.sql(" and t.closedTime is null");
		
		if(type.equals("PART")){
			sb1.sql(" and oc.caseId").in(caseIds);
			sb2.sql(" and lc.caseId").in(caseIds);
		}
		SQL sql = sb1.end();
		SQL sql2 = sb2.end();
		final List<?> caseList = HibernateTemplateEx.getInstance().findByHQL(sql);
		
		List<?> litigaTaskList = HibernateTemplateEx.getInstance().findByHQL(sql2);
		
		OutSourceHelper.getInstance().assignOutLit(currPositionId,currUserId, caseList,litigaTaskList);
		return finish();
	}*/
	
	public Object actCheckAssignOutLitSelected(){
		String[] contractNos = request("contractNos").stringArrayValue();
		
		String currPositionId = this.getPositionId();
		String currUserId = this.getUserId();
		SqlBuilder sb1 = SQL.begin().sql("select cs, oc, ai,t,taskCategory from CaseSumNew cs, OutsourceCase oc, RuTask t,TempOutsourceLitiga temp,TaskCategory taskCategory,LitigaCase lc,AgentInfomation ai where cs.caseId=oc.caseId and oc.taskId=t.taskId and t.taskId=temp.outsourceTaskId")
			.sql(" and oc.operatePosition=? ",currPositionId)
			.sql(" and oc.caseId = lc.caseId")
			.sql(" and taskCategory.taskCategoryId = oc.taskCategoryId and taskCategory.caseTypeId = ?",TaskConstant.CASE_TYPE_OUTSRC)
			.sql(" and oc.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
			.sql(" and lc.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
			.sql(" and t.closedTime is null")
			.sql(" and ai.positionId = oc.positionId ");
		
		SqlBuilder sb2 = SQL.begin().sql("select cs,lc,ai,t,temp from RuTask t,CaseSumNew cs,LitigaCase lc,TempOutsourceLitiga temp,AgentInfomation ai where t.taskId=lc.taskId and t.taskId=temp.litigaTaskId")
			.sql(" and lc.operatePosition=? ",currPositionId)
			.sql(" and cs.caseId = lc.caseId")
			.sql(" and lc.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
			.sql(" and t.closedTime is null")
			.sql(" and ai.positionId = lc.positionId ");
		
		sb1.sql(" and oc.contractNo").in(contractNos);
		sb2.sql(" and lc.contractNo").in(contractNos);
		SQL sql = sb1.end();
		SQL sql2 = sb2.end();
		final List<?> caseList = HibernateTemplateEx.getInstance().findByHQL(sql);
		
		List<?> litigaTaskList = HibernateTemplateEx.getInstance().findByHQL(sql2);
		
		StringBuilder checkResult = new StringBuilder();
		checkResult.append("以下合同号：");
		for(Iterator<?> it=caseList.iterator();it.hasNext();){
			Object[] o = (Object[])it.next();
			CaseSumNew caseSum = (CaseSumNew)o[0];
			OutsourceCase osc = (OutsourceCase)o[1];
			AgentInfomation  ai= (AgentInfomation)o[2];
			//如果退案日期在  不在合同有效日期内，即小于 有效起始日期  或者大于有效终止日期
			if(osc.getDueDate().compareTo(ai.getPartnerStartDate())<0||osc.getDueDate().compareTo(ai.getPartnerEndDate())>0){
				checkResult.append(caseSum.getContractNo()+";");
			}
			
		}
		for(Iterator<?> it=litigaTaskList.iterator();it.hasNext();){
			Object[] o = (Object[])it.next();
			CaseSumNew caseSum = (CaseSumNew)o[0];
			LitigaCase osc = (LitigaCase)o[1];
			AgentInfomation  ai= (AgentInfomation)o[2];
			//如果退案日期在  不在合同有效日期内，即小于 有效起始日期  或者大于有效终止日期
			if(osc.getDueDate().compareTo(ai.getPartnerStartDate())<0||osc.getDueDate().compareTo(ai.getPartnerEndDate())>0){
				checkResult.append(caseSum.getContractNo()+";");
			}
			
		}
		
		if(checkResult.toString().equals("以下合同号：")){//如果没有在合同有效外派案的
			this.setTransientVar("ajaxString","Y");
		}
		else{
			this.setTransientVar("ajaxString", checkResult.toString()+"退案日期不在对应外包公司签约的合同有效日期内，请更改退案日期，或者更改合同有效日期！");
		}
		return success();
	}
	
	/*public Object actAssignOutLitSelected(){
		String[] caseIds = request("chkCaseId").stringArrayValue();
		String selectAll=request("selectAll").stringValue();
		String caseIdsString=this.request("sendData").stringValue();
		
		if("_cancel".equals(selectAll)){
			selectAll = null;
		}
		
		String currPositionId = this.getPositionId();
		String currUserId = this.getUserId();
		SqlBuilder sb1 = SQL.begin().sql("select cs, oc, t,taskCategory from CaseSumNew cs, OutsourceCase oc, RuTask t,TempOutsourceLitiga temp,TaskCategory taskCategory,LitigaCase lc where cs.caseId=oc.caseId and oc.taskId=t.taskId and t.taskId=temp.outsourceTaskId")
			.sql(" and oc.operatePosition=? ",currPositionId)
			.sql(" and oc.caseId = lc.caseId")
			.sql(" and taskCategory.taskCategoryId = oc.taskCategoryId and taskCategory.caseTypeId = ?",TaskConstant.CASE_TYPE_OUTSRC)
			.sql(" and oc.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
			.sql(" and lc.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
			.sql(" and t.closedTime is null");
		
		SqlBuilder sb2 = SQL.begin().sql("select lc,t,temp from RuTask t,LitigaCase lc,TempOutsourceLitiga temp where t.taskId=lc.taskId and t.taskId=temp.litigaTaskId")
			.sql(" and lc.operatePosition=? ",currPositionId)
			.sql(" and lc.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
			.sql(" and t.closedTime is null");
		
		if(selectAll==null||"_page".equals(selectAll)){//Select part not all
			if(caseIdsString!=null){
			caseIds=caseIdsString.split(";");
			sb1.sql(" and oc.caseId").in(caseIds);
			sb2.sql(" and lc.caseId").in(caseIds);
			}
		}
		SQL sql = sb1.end();
		SQL sql2 = sb2.end();
		final List<?> caseList = HibernateTemplateEx.getInstance().findByHQL(sql);
		
		List<?> litigaTaskList = HibernateTemplateEx.getInstance().findByHQL(sql2);
		
		StringBuilder caseIdsBuilder = new StringBuilder();
		caseIdsBuilder.append(" and o.caseId in (");
		//当全选时,选出这次派案的caseIds
		if(selectAll!=null && "_all".equals(selectAll)){
			for(Iterator<?> it=caseList.iterator();it.hasNext();){
				Object[] o = (Object[])it.next();
				CaseSumNew caseSum = (CaseSumNew)o[0];
				caseIdsBuilder.append(caseSum.getCaseId()).append(",");
			}
		} else {
			for(String caseId:caseIds)
				caseIdsBuilder.append(caseId).append(",");
		}
		caseIdsBuilder.deleteCharAt(caseIdsBuilder.lastIndexOf(","));
		caseIdsBuilder.append(")");
		
		OutSourceHelper.getInstance().assignOutLit(currPositionId,currUserId, caseList,litigaTaskList);
		return actViewAssignedResultOutLit(caseIdsBuilder.toString());
	}*/
	
	/**
	 * 外包诉讼同时派案，查看预派案列表(点击金额时)
	 * @return
	 */
	public Object actViewPreAssignCases(){
		String regionCde = request("regionCde").stringValue();
		String signJurisdictionFlag = request("signJurisdictionFlag").stringValue();
		String repossStatus = request("repossStatus").stringValue();
		SQL sqlOne = SQL.begin().sql("SELECT SP.POSITION_ID,SP.POSITION_NAME FROM TH_TASK_CATEGORY_POSITION tp LEFT JOIN SM_POSITION sp ON tp.POSITION_ID=sp.POSITION_ID  WHERE tp.TASK_CATEGORY_ID = ?",TaskConstant.LITIGA_INTERNAL_CATEGORY).end();
		List positionList = JdbcTemplateEx.getInstance().find(sqlOne);
		this.setTransientVar("regionCde", regionCde);
		this.setTransientVar("litigaPosList", positionList);
		
		SqlBuilder sb = SQL.begin();
		sb.sql("select 1,cs from CaseSumNew cs, RuTask tt")
		.sql(" where cs.caseId=tt.caseId ")
		.sql(" and ((tt.taskCategoryId=? and tt.closedTime is null)", TaskConstant.PRE_LITIGAT_CATEGORY)
		.sql("   and  cs.caseId in (select caseId from RuTask where taskCategoryId =?  and closedTime is null))", TaskConstant.PRE_OUTSOURCE_CATEGORY);
		OutSourceHelper.addRegionCndt(sb, true,true, "cs","tt", 3, this.getUserId(), this.getUserId(), this.getPositionId());
		if(signJurisdictionFlag!=null && !"".equals(signJurisdictionFlag)){
			sb.sql(" and cs.signJurisdictionFlag=?",signJurisdictionFlag);
		}
		//取消收车进内部诉讼的限制
		if(repossStatus!=null && !"".equals(repossStatus)){
			if("N".equals(repossStatus)){
				sb.sql(" and (cs.repossStatus='N' or cs.repossStatus is NULL)");
			}else{
				sb.sql(" and cs.repossStatus=?",repossStatus);
			}
		}      	
		sb.sql(" order by DECODE(cs.repossStatus,'Y',1,'N',2,'',3,'P',4),DECODE(cs.signJurisdictionFlag,'Y',1,'N',2,'',3)");
		
		SQL sql = sb.end();
		this.makePager(sql);
		return finish();
	}
}
