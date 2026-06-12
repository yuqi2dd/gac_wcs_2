package net.atos.wcs.litiga.web;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.agent.AbstractAgentCase;
import net.atos.wcs.agent.AssignError;
import net.atos.wcs.entity.agent.AgentInfomation;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.litiga.LitigaCase;
import net.atos.wcs.entity.outsource.OutsourceCase;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.litiga.helper.LitigaCaseHelper;
import net.atos.wcs.outsorc.OutsourceConstant;
import net.atos.wcs.outsorc.helper.OutSourceHelper;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.helper.TaskQueryHandler;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Position;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class LitigaCaseAssignWebAction extends DaoWebAction{
	public Object actQuery(){
		String preTaskCat = TaskConstant.PRE_LITIGAT_CATEGORY;
		SqlBuilder sqlBuilder = SQL.begin().sql("select region_cde REGION,count(0) COUNT, sum(cc.total_od_amt) as AMOUNT from cm_case_sum cc, th_ru_task tt where cc.case_id=tt.case_id and tt.task_category_id=?",preTaskCat);
				
		OutSourceHelper.addRegionCndt(sqlBuilder, false, false,"cc", "tt", 2, this.getUserId(), this.getUserId(), this.getPositionId());
		SQL sql = sqlBuilder.sql( "and tt.closed_time is null group by region_cde").end();
		List<?> list = JdbcTemplateEx.getInstance().find(sql);
		this.setTransientVar("caseList", list);
		//将按岗位统计预派案数量改为按区域统计预派案数量
		/*SQL sqlCount = SQL.begin().sql("select count(0) from PM_LITIGA_CASE pl LEFT JOIN TH_RU_TASK tt ON pl.TASK_ID =tt.TASK_ID WHERE tt.CLOSED_TIME IS NULL and pl.OPERATE_POSITION=? ", this.getPositionId())
			.sql(" and pl.STATUS=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
			.end();*/
		sqlBuilder = SQL.begin().sql("select count(0) from PM_LITIGA_CASE pl , TH_RU_TASK tt,cm_case_sum cc WHERE   pl.TASK_ID =tt.TASK_ID  and pl.case_id=cc.case_id");
				
		OutSourceHelper.addRegionCndt(sqlBuilder, false, false,"cc", "tt", 2, this.getUserId(), this.getUserId(), this.getPositionId());
		SQL sqlCount = sqlBuilder.sql(" and tt.CLOSED_TIME IS NULL  and pl.STATUS=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
                                  .end();
		Integer count = JdbcTemplateEx.getInstance().findInt(sqlCount);

		this.setTransientVar("preAssignedCount", count);
		return finish();
	}
	
	public Object actViewPreAssignCases(){
		String regionCde = request("regionCde").stringValue();
		String signJurisdictionFlag = request("signJurisdictionFlag").stringValue();
		String repossStatus = request("repossStatus").stringValue();
		SQL sqlOne = SQL.begin().sql("SELECT SP.POSITION_ID,SP.POSITION_NAME FROM TH_TASK_CATEGORY_POSITION tp LEFT JOIN SM_POSITION sp ON tp.POSITION_ID=sp.POSITION_ID  WHERE tp.TASK_CATEGORY_ID = ?",TaskConstant.LITIGA_INTERNAL_CATEGORY).end();
		List positionList = JdbcTemplateEx.getInstance().find(sqlOne);
		this.setTransientVar("regionCde", regionCde);
		this.setTransientVar("litigaPosList", positionList);
		
		SqlBuilder sb = SQL.begin();
		sb.sql("select task.taskId,cs from CaseSumNew cs, RuTask task, CsUserArea cca, TaskCaseType tct, TaskCategory ttc where cs.caseId=task.caseId and task.taskCategoryId=? and task.closedTime is null and cs.regionCde=?", TaskConstant.PRE_LITIGAT_CATEGORY, regionCde)
		.sql(TaskQueryHandler.getRegionCdt(true,false,"cs", "task", "cca","tct", "ttc"), this.getUserId(), this.getUserId(), this.getPositionId());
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
		sb.sql(" order by DECODE(cs.repossStatus,'Y',1,'N',2,'',3,'P',4),DECODE(cs.signJurisdictionFlag,'Y',1,'N',2,'',3),cs.contractNo");
		SQL sql = sb.end();
		this.makePager(sql);
		return finish();
	}
	
	public Object actTransferInternal(){
		
		String[] taskIds = request("taskId").stringArrayValue();
		String selPosition = request("selPosition").stringValue();
		String selUser = request("selUser").stringValue();
		if(taskIds.length >0){
			LitigaCaseHelper.getInstance().transferInternal(taskIds, this.getUserId(),selUser,selPosition);
			
		}
		return actViewPreAssignCases();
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
		//SQL sql = SQL.begin().sql("update pm_litiga_case set status = '?' where status = 'P' and operator = '?' and operate_position = '?'",OutsourceConstant.OUTSOURCE_STATUS_CANCEL,this.getUserId(),this.getPositionId()).end();
		//JdbcTemplateEx.getInstance().execute(sql.toString());		
		
		List<AssignError> errorList = LitigaCaseHelper.getInstance().preAssign(regionCode, this.getPositionId(),this.getUserId(),dueDate);
		
		this.setTransientVar("errorList", errorList);
		return actViewAssignResult();
	}
	
	public Object actViewAssignResult(){
	/*	SQL sql = SQL.begin().sql("select o,p.positionName,csn.businessPartnerName from LitigaCase o,Position p,RuTask task,CaseSumNew csn where o.positionId=p.positionId and o.taskId=task.taskId and csn.caseId=o.caseId and task.closedTime is null")
			.sql(" and o.operatePosition=?",this.getPositionId())
			.sql(" and o.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE).end();*/
		SqlBuilder sqlBuilder = SQL.begin().sql("select o,p.positionName,csn.businessPartnerName,csn.repossStatus,csn.overdueDD,csn.absFlag,csn.prePositionId from LitigaCase o,Position p,RuTask task,CaseSumNew csn where o.positionId=p.positionId and o.taskId=task.taskId and csn.caseId=o.caseId and task.closedTime is null");
				
		OutSourceHelper.addRegionCndt(sqlBuilder, true,false, "csn", "task", 2, this.getUserId(), this.getUserId(), this.getPositionId());
		SQL sql = sqlBuilder.sql(" and o.status=? order by csn.overdueDD desc", OutsourceConstant.OUTSOURCE_STATUS_PRE).end();

	
		this.makePager(sql);
		getInfo();
		return finish();
	}
	/**
	 * 派案前的检查：检查是否外包公司已经合同有效期是否到期
	 */
	public Object actCheckAssign(){
		String[] caseIds = request("caseIds").stringArrayValue();
		String type = request("type").stringValue();
		
		//如果选中案件派案并且提交的案件为空时,返回错误提示
		if(type.equals("PART") && (caseIds==null || caseIds.length==0)){
			logger.info("LitigaCaseAssign caseId is null");
			final List<AssignError> errorList = new ArrayList<AssignError>();
			AssignError error = new AssignError();
			error.setErrorCode("assignResult");
			error.setErrorData("派案提示信息:未选中案件，案件编号为空！");
			errorList.add(error);
			this.setTransientVar("errorList", errorList);
			return finish();
		}
		
		SqlBuilder sb = SQL.begin().sql("select cs, lc, t,ai from CaseSumNew cs, LitigaCase lc, RuTask t ,AgentInfomation ai " +
				"where cs.caseId=lc.caseId and lc.taskId=t.taskId and ai.positionId=lc.positionId ");
		OutSourceHelper.addRegionCndt(sb, true,false, "cs", "t", 2, this.getUserId(), this.getUserId(), this.getPositionId());			
		
		sb.sql(" and lc.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
		.sql(" and t.closedTime is null");
		
			if(type.equals("PART")){
				sb.sql(" and lc.caseId").in(caseIds);
			}
			SQL sql = sb.end();
		
			List<?> caseList = HibernateTemplateEx.getInstance().findByHQL(sql);
		
		StringBuilder checkResult = new StringBuilder();
		checkResult.append("以下合同号：");
		for(Iterator<?> it=caseList.iterator();it.hasNext();){
			Object[] o = (Object[])it.next();
			CaseSumNew caseSum = (CaseSumNew)o[0];
			LitigaCase osc = (LitigaCase)o[1];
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
		String[] caseIds = request("chkCaseId").stringArrayValue();
		String type = request("type").stringValue();
		
		//如果选中案件派案并且提交的案件为空时,返回错误提示
		if(type.equals("PART") && (caseIds==null || caseIds.length==0)){
			logger.info("LitigaCaseAssign caseId is null");
			final List<AssignError> errorList = new ArrayList<AssignError>();
			AssignError error = new AssignError();
			error.setErrorCode("assignResult");
			error.setErrorData("派案提示信息:未选中案件，案件编号为空！");
			errorList.add(error);
			this.setTransientVar("errorList", errorList);
			return finish();
		}
			
	/*		SqlBuilder sb = SQL.begin().sql("select cs, lc, t from CaseSumNew cs, LitigaCase lc, RuTask t where cs.caseId=lc.caseId and lc.taskId=t.taskId")
				.sql(" and lc.operatePosition=? ",this.getPositionId())
				.sql(" and lc.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
				.sql(" and t.closedTime is null");*/
		SqlBuilder sb = SQL.begin().sql("select cs, lc, t from CaseSumNew cs, LitigaCase lc, RuTask t where cs.caseId=lc.caseId and lc.taskId=t.taskId");
		OutSourceHelper.addRegionCndt(sb, true,false, "cs", "t", 2, this.getUserId(), this.getUserId(), this.getPositionId());			
		
		sb.sql(" and lc.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
		.sql(" and t.closedTime is null");
		
			if(type.equals("PART")){
				sb.sql(" and lc.caseId").in(caseIds);
			}
			SQL sql = sb.end();
		
			List<?> caseList = HibernateTemplateEx.getInstance().findByHQL(sql);
			
			List<AbstractAgentCase> errorCaseList = LitigaCaseHelper.getInstance().assign(this.getUserId(),caseList);
			this.setTransientVar("caseList", errorCaseList);
			
			StringBuilder caseIdsBuilder = new StringBuilder();
			if(caseList != null && caseList.size() > 0){
			caseIdsBuilder.append(" and o.caseId in (");
			//当全选时,选出这次派案的caseIds
			if(type.equals("ALL")){
				for(Iterator<?> it=caseList.iterator();it.hasNext();){
					Object[] o = (Object[])it.next();
					CaseSumNew caseSum = (CaseSumNew)o[0];
					if(caseSum!=null){
						String sqlDel="delete from pm_temp_outsource_litiga te  where te.case_id='"+caseSum.getCaseId()+"'";
						JdbcTemplateEx.getInstance().execute(sqlDel);
					} 
					
					caseIdsBuilder.append(caseSum.getCaseId()).append(",");
				}
			} else {
				for(String caseId:caseIds){
					String sqlDel="delete from pm_temp_outsource_litiga te  where te.case_id='"+caseId+"'";
					JdbcTemplateEx.getInstance().execute(sqlDel);
					caseIdsBuilder.append(caseId).append(",");
				}
			}
			caseIdsBuilder.deleteCharAt(caseIdsBuilder.lastIndexOf(","));
			caseIdsBuilder.append(")");
			} else {
				//当没有案件可派却按全选派案时,加入否定的条件时使派案记录为0
				caseIdsBuilder.append(" and 1=2");	
			}
			
			return actAssignedResult(caseIdsBuilder.toString());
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
		
		LitigaCase litigaCase = (LitigaCase)HibernateTemplateEx.getInstance().get(LitigaCase.class, caseId);
		litigaCase.setPositionId(positionId);
		litigaCase.setAgentCode(agentId);
		HibernateTemplateEx.getInstance().update(litigaCase);
		HibernateTemplateEx.getInstance().flush();
		this.setTransientVar("ajaxString", "OK");
		return finish();
	}

	public Object actUpdateAllPosition(){
		String caseIds = request("caseIds").stringValue();
		String positionId = request("positionId").stringValue();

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
		for(String caseId : caseIds.split(",")){
			LitigaCase litigaCase = (LitigaCase)HibernateTemplateEx.getInstance().get(LitigaCase.class, caseId);
			litigaCase.setPositionId(positionId);
			litigaCase.setAgentCode(agentId);
			HibernateTemplateEx.getInstance().update(litigaCase);
		}
		HibernateTemplateEx.getInstance().flush();

		this.setTransientVar("ajaxString", "OK");
		return finish();
	}
	
	public Object actUpdateDueDate(){
		String dueDate = request("dueDate").stringValue();
		String caseId = request("caseId").stringValue();
		
		LitigaCase litigaCase = (LitigaCase)HibernateTemplateEx.getInstance().get(LitigaCase.class, caseId);
		try{
			litigaCase.setDueDate(DateUtils.parse(dueDate, DateUtils.DATE_PATTERN_S));
			HibernateTemplateEx.getInstance().update(litigaCase);
			HibernateTemplateEx.getInstance().flush();
			this.setTransientVar("ajaxString", "OK");
		}catch(Exception e){
			this.setTransientVar("ajaxString", "ERROE");
		}
		return finish();
		
	}
	
	public Object actCancleAssign(){
		String[] caseIds = request("chkCaseId").stringArrayValue();
		SQL sql = SQL.begin().sql("select o from LitigaCase o where o.status = ?",OutsourceConstant.OUTSOURCE_STATUS_PRE)
				.sql(" and o.caseId").in(caseIds).end();
		final List<?> litigaCaseList = HibernateTemplateEx.getInstance().findByHQL(sql);
		
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			@Override
			public Object doInHibernate(Session session) throws HibernateException {

				for(Iterator<?> it=litigaCaseList.iterator();it.hasNext();){
					LitigaCase litCase = (LitigaCase)it.next();
					
					litCase.setStatus(OutsourceConstant.OUTSOURCE_STATUS_CANCEL);
					HibernateTemplateEx.getInstance().update(litCase);
				}
				return null;
			}
		});
		
		return this.actViewAssignResult();
	}
	
	private void getInfo(){
		SQL sql2 = SQL.begin().sql("select o from TaskCategory o where o.caseTypeId=?",TaskConstant.CASE_TYPE_LITIG).end();
		List<?> categoryList = HibernateTemplateEx.getInstance().findByHQL(sql2);
		Map<String, TaskCategory> categoryMap = new HashMap<String, TaskCategory>();
		for(Iterator<?> it=categoryList.iterator();it.hasNext();){
			TaskCategory cat = (TaskCategory)it.next();
			categoryMap.put(cat.getTaskCategoryId(), cat);
		}
		this.setTransientVar("categoryMap", categoryMap);
		Map placTypeMap = EnumLoader.getInstance().loadByName("outTypeList").getDataMap();
		this.setTransientVar("placTypeMap", placTypeMap);
		
		SQL sql3 = SQL.begin().sql("select p from Position p where p.positionId in (select tcp.id.positionId  from TaskCategoryPosition tcp,TaskCategory tc where tcp.id.taskCategoryId = tc.taskCategoryId and tc.caseTypeId = ? ",TaskConstant.CASE_TYPE_LITIG)
										.sql("and tc.taskCategoryId not in  (?,?))",TaskConstant.LITIGA_INTERNAL_CATEGORY,TaskConstant.PRE_LITIGAT_CATEGORY).end();
		List<?> positionList = HibernateTemplateEx.getInstance().findByHQL(sql3);
		this.setTransientVar("positionList", positionList);
		
		SQL sqlOne = SQL.begin().sql("SELECT SP.POSITION_ID,SP.POSITION_NAME FROM TH_TASK_CATEGORY_POSITION tp LEFT JOIN SM_POSITION sp ON tp.POSITION_ID=sp.POSITION_ID  WHERE tp.TASK_CATEGORY_ID = ?",TaskConstant.LITIGA_INTERNAL_CATEGORY).end();
		List litigaPositionList = JdbcTemplateEx.getInstance().find(sqlOne);
		this.setTransientVar("litigaPosList", litigaPositionList);

		SQL allPSql = SQL.begin().sql("select p from Position p").end();
		List<?> allPositionList = HibernateTemplateEx.getInstance().findByHQL(allPSql);
		Map<String, String> allPositionMap = new HashMap<String, String>();
		for(Iterator<?> it=allPositionList.iterator();it.hasNext();){
			Position p = (Position)it.next();
			allPositionMap.put(p.getPositionId(), p.getPositionName());
		}
		this.setTransientVar("allPositionMap", allPositionMap);
	}
	
	public Object actAssignedResult(String caseIdsStr){
		SQL sql = SQL.begin().sql("select o,p.positionName,csn.stateNme as stateNme,csn.businessPartnerName ")
				.sql(" from LitigaCase o,Position p,RuTask task,CaseSumNew csn")
				.sql(" where o.taskId=task.taskId and task.caseId=csn.caseId and task.closedTime is null and o.positionId=p.positionId")
				.sql(caseIdsStr)
				.end();		
		this.makePager(sql);
		getInfo();
		return finish();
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
}
