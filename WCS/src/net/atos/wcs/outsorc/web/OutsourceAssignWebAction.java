package net.atos.wcs.outsorc.web;

import java.io.*;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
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
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Message;
import workbench.entities.generated.Position;
import workbench.entities.generated.User;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.message.MessageManager;
import workbench.utils.DateUtils;

import javax.servlet.http.HttpServletResponse;

public class OutsourceAssignWebAction extends DaoWebAction{
	private static final Log logger = LogFactory.getLog(OutsourceAssignWebAction.class);

	// 专用锁对象
	private static final Object ASSIGN_LOCK = new Object();

	public Object actQuery(){
		String preTaskCat = TaskConstant.PRE_OUTSOURCE_CATEGORY;
		List list = OutSourceHelper.getInstance().getOutSourceList(this.getUserId(), this.getPositionId(), preTaskCat, false);
		this.setTransientVar("caseList", list);
		//将按岗位统计预派案数量改为按区域统计预派案数量
		/*SQL sqlCount = SQL.begin().sql("select count(0) from PM_OUTSOURCE_CASE po LEFT JOIN TH_RU_TASK tt ON po.TASK_ID =tt.TASK_ID WHERE tt.CLOSED_TIME IS NULL and po.OPERATE_POSITION=?", this.getPositionId())
			.sql(" and po.STATUS=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
			.end();*/
		
		Integer count =OutSourceHelper.getInstance().getOutSourceCount(this.getUserId(), this.getPositionId(), false);;
		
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
		
		List<AssignError> errorList = OutSourceHelper.getInstance().preAssign(regionCode,this.getPositionId(),this.getUserId(),dueDate);
		
		this.setTransientVar("errorList", errorList);
		return actViewAssignResult(regionCode);
	}
	/**
	 * 派案前的检查：检查是否外包公司已经合同有效期是否到期
	 */
	public Object actCheckAssign(){
		String[] caseIds = request("caseIds").stringArrayValue();
		String type = request("type").stringValue();
		SqlBuilder sb = SQL.begin().sql("select cs, oc, t ,ai from CaseSumNew cs, OutsourceCase oc, RuTask t ,AgentInfomation ai where cs.caseId=oc.caseId and oc.taskId=t.taskId  and ai.positionId=oc.positionId")		
		.sql(" and t.caseId not in ( select rt.caseId from RuTask rt where rt.taskCategoryId=?  and rt.closedTime is null)",TaskConstant.PRE_LITIGAT_CATEGORY);
		
		OutSourceHelper.addRegionCndt(sb, true, false,"cs", "t", 1, this.getUserId(), this.getUserId(), this.getPositionId());
		
		sb.sql(" and oc.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
		.sql(" and t.closedTime is null");
		
		if(type.equals("PART")){
			sb.sql(" and oc.caseId").in(caseIds);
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
		synchronized(ASSIGN_LOCK) {//为防止同一登录用户过于频繁操作外包派案而引起并发问题
			String[] caseIds = request("chkCaseId").stringArrayValue();
			String type = request("type").stringValue();

			SqlBuilder sb = SQL.begin().sql("select cs, oc, t from CaseSumNew cs, OutsourceCase oc, RuTask t where cs.caseId=oc.caseId and oc.taskId=t.taskId")
					.sql(" and t.caseId not in ( select rt.caseId from RuTask rt where rt.taskCategoryId=?  and rt.closedTime is null)", TaskConstant.PRE_LITIGAT_CATEGORY);

			OutSourceHelper.addRegionCndt(sb, true, false, "cs", "t", 1, this.getUserId(), this.getUserId(), this.getPositionId());

			sb.sql(" and oc.status=?", OutsourceConstant.OUTSOURCE_STATUS_PRE)
					.sql(" and t.closedTime is null");

			if (type.equals("PART")) {
				sb.sql(" and oc.caseId").in(caseIds);
			}
			SQL sql = sb.end();

			List<?> caseList = HibernateTemplateEx.getInstance().findByHQL(sql);

			StringBuilder caseIdsBuilder = new StringBuilder();
			caseIdsBuilder.append(" and o.caseId in (");

			//当全选时,选出这次派案的caseIds
			if (type.equals("ALL")) {
				for (Iterator<?> it = caseList.iterator(); it.hasNext(); ) {
					Object[] o = (Object[]) it.next();
					CaseSumNew caseSum = (CaseSumNew) o[0];
					caseIdsBuilder.append(caseSum.getCaseId()).append(",");
				}
			} else {
				for (String caseId : caseIds)
					caseIdsBuilder.append(caseId).append(",");
			}
			caseIdsBuilder.deleteCharAt(caseIdsBuilder.lastIndexOf(","));
			caseIdsBuilder.append(")");

			List<AbstractAgentCase> errorCaseList = OutSourceHelper.getInstance().assign(this.getUserId(), caseList);

			this.setTransientVar("caseList", errorCaseList);

			//当全选时,选出这次派案的caseIds从pm_temp_outsource_litiga中清除
			if (type.equals("ALL")) {
				for (Iterator<?> it = caseList.iterator(); it.hasNext(); ) {
					Object[] o = (Object[]) it.next();
					CaseSumNew caseSum = (CaseSumNew) o[0];
					if (caseSum != null) {
						String sqlDel = "delete from pm_temp_outsource_litiga te  where te.case_id='" + caseSum.getCaseId() + "'";
						JdbcTemplateEx.getInstance().execute(sqlDel);
					}

				}
			} else {
				for (String caseId : caseIds) {
					String sqlDel = "delete from pm_temp_outsource_litiga te  where te.case_id='" + caseId + "'";
					JdbcTemplateEx.getInstance().execute(sqlDel);
				}

			}
			SQL resultSql = SQL.begin().sql("select o,p.positionName,csn.stateNme as stateNme,csn.businessPartnerName ")
					.sql(" from OutsourceCase o,Position p,RuTask task,CaseSumNew csn")
					.sql(" where o.taskId=task.taskId and task.caseId=csn.caseId and task.closedTime is null and o.positionId=p.positionId")
					.sql(caseIdsBuilder.toString())
					.end();

			String from = request("from").stringValue();
			if ("batch".equals(from)) {//从【批量外包派案】发起的派案，完成派案后会：1、发送提醒消息；
				this.sendMessage(caseList, errorCaseList);
			}
			//用于下载结果文件
			getHttpSession().setAttribute("resultSql", resultSql);

			this.makePager(resultSql);
			getInfo();
		}
		return finish();
	}

	public Object actDownloadAssignResult(){// 导出Excel文件
		SQL sql2 = SQL.begin().sql("select o from TaskCategory o where o.caseTypeId=?",TaskConstant.CASE_TYPE_OUTSRC)
				.sql(" or o.caseTypeId=?", TaskConstant.CASE_TYPE_LITIG ).end();
		List<?> categoryList = HibernateTemplateEx.getInstance().findByHQL(sql2);
		Map<String, TaskCategory> categoryMap = new HashMap<String, TaskCategory>();
		for(Iterator<?> it=categoryList.iterator();it.hasNext();){
			TaskCategory cat = (TaskCategory)it.next();
			categoryMap.put(cat.getTaskCategoryId(), cat);
		}

		Map placTypeMap = EnumLoader.getInstance().loadByName("outTypeList").getDataMap();


		List<Object[]> dataList = HibernateTemplateEx.getInstance().findByHQL(
				(SQL) getHttpSession().getAttribute("resultSql"));
		String[] headers = new String[]{"合同号", "省份", "客户姓名", "任务队列ID", "外包类型", "外包金额", "岗位ID", "是否成功"};
		String fileName = "批量派案结果_" + new SimpleDateFormat("yyyy-MM-dd").format(DateUtils.getSysDate()) + ".xls";

		HttpServletResponse response = getResponse();
		try {
			HSSFWorkbook wb = new HSSFWorkbook();
			HSSFSheet sheet = wb.createSheet("批量派案结果");

			// 创建表头
			HSSFRow headerRow = sheet.createRow(0);
			for(int i=0; i<headers.length; i++) {
				headerRow.createCell(i).setCellValue(headers[i]);
			}

			// 填充数据
			int rowNum = 1;
			for(Object[] row : dataList) {
				OutsourceCase outCase = (OutsourceCase)row[0];
				HSSFRow dataRow = sheet.createRow(rowNum++);
				dataRow.createCell(0).setCellValue(outCase.getContractNo());
				dataRow.createCell(1).setCellValue(row[2].toString());
				dataRow.createCell(2).setCellValue(row[3].toString());
				dataRow.createCell(3).setCellValue(categoryMap.get(outCase.getTaskCategoryId()).getTaskCategoryNameCn());
				dataRow.createCell(4).setCellValue(placTypeMap.get(outCase.getPlacType())+"");
				dataRow.createCell(5).setCellValue(outCase.getPlacAmount().toString());
				dataRow.createCell(6).setCellValue(row[1].toString());
				dataRow.createCell(7).setCellValue("A".equals(outCase.getStatus()) ? "Y" : "N");
			}

			// 输出Excel文件
			response.setContentType("application/vnd.ms-excel");
			response.setHeader("Content-Disposition", "attachment;filename=" +
					new String(fileName.getBytes("gb2312"), "ISO8859-1"));
			wb.write(response.getOutputStream());
			response.getOutputStream().flush();
			response.getOutputStream().close();
		} catch(Exception e) {
			e.printStackTrace();
		}
		return finish();
	}

	private void sendMessage(List<?> caseList, List<AbstractAgentCase> errorCaseList){
		// 1. 从caseList中提取oc对象到ocList
		List<OutsourceCase> ocList = new ArrayList<OutsourceCase>();
		for(Object obj : caseList) {
			Object[] o = (Object[])obj;
			OutsourceCase oc = (OutsourceCase)o[1];
			ocList.add(oc);
		}

		// 2. 从ocList中去除errorCaseList中的元素
		List<OutsourceCase> newOcList = new ArrayList<OutsourceCase>();
		for(OutsourceCase oc : ocList) {
			boolean found = false;
			for(AbstractAgentCase errorCase : errorCaseList) {
				if(oc.getCaseId().equals(errorCase.getCaseId())) {
					found = true;
					break;
				}
			}
			if(!found) {
				newOcList.add(oc);
			}
		}

		// 3. 按positionId分组统计
		Map<String, Integer> positionStats = new HashMap<String, Integer>();
		for(OutsourceCase oc : newOcList) {
			String positionId = oc.getPositionId();
			positionStats.put(positionId, positionStats.get(positionId)==null ? new Integer(0) : positionStats.get(positionId) + 1);
		}
		for(Map.Entry<String, Integer> entry : positionStats.entrySet()) {
			String positionId = entry.getKey();
			Integer count = entry.getValue();

			SQL sql = SQL.begin().sql("SELECT AGENT_NAME FROM BD_AGENT_INFOMATION WHERE POSITION_ID = ?",positionId).end();
			List<?> list = JdbcTemplateEx.getInstance().find(sql);
			String agentName="";
			if(list!=null&&list.size()>0){
				Map map=(Map) list.get(0);
				agentName=map.get("AGENT_NAME")+"";
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

				Position position = (Position) EntityManager.get(Position.class, positionId);
				Set users = position.getUsers();
				Set<String> receiverIds = new HashSet();
				for(Object objects : users){
					User puser = (User) objects;
					receiverIds.add(puser.getUserId());
				}

				User user = (User) EntityManager.get(User.class, this.getUserId());
				Message m = new Message();
				m.setMessageTitle("批量委案跟进！");
				m.setSender(user);
				m.setMessageBody(agentName+"："+sdf.format(DateUtils.getSysDate())+"批量委案申请（合计"+ count +"个），烦请跟进！");
				m.setCreateTime(DateUtils.getSysTimestamp());

				MessageManager.getInstance().insertMessage(this.getUserId(), receiverIds,m);
			}else{
				logger.error("there is no AGENT_INFOMATION,POSITION_ID=" + positionId);
			}
		}

	}
	
	public Object actViewAssignResult(){
		SQL sql = OutSourceHelper.getInstance().getAssignResult(this.getUserId(), this.getPositionId(),null, false);

		this.makePager(sql);
		getInfo();
		return finish();
	}

	//专用于【批量外包派案】中的确认派案
	public Object actViewAssignResultBatch(){
		this.validateAuth_forBatch();
		//区域
		SQL sqlRegion = new SQL("select o from CityRegion o");
		List<?> regionList = HibernateTemplateEx.getInstance().findByHQL(sqlRegion);
		this.setTransientVar("regionList", regionList);
		//省份
		SQL sqlState = new SQL("select state_cde CODE,state_nme NAME from state_code order by CODE");
		List<?> stateList = JdbcTemplateEx.getInstance().find(sqlState);
		this.setTransientVar("stateList", stateList);
		//城市
		SQL sqlCity = new SQL("select state_cde STATECDE, city_cde CODE,city_nme NAME from city_code order by STATECDE,CODE");
		List<?> cityList = JdbcTemplateEx.getInstance().find(sqlCity);
		this.setTransientVar("cityList", cityList);

		SQL sql = OutSourceHelper.getInstance().getAssignResult(this.getUserId(), this.getPositionId(),null, false);

		SqlBuilder sqlBuilder = new SqlBuilder(sql.getText().replaceAll("order by csn.overdueDD desc","").replaceAll("order by o.contractNo",""),sql.getParams());
		sqlBuilder.sql(this.getConditionClause());
		sqlBuilder.sql(" order by csn.overdueDD desc");

		sql = sqlBuilder.end();

		this.makePager(sql);
		getInfo();
		return finish();
	}

	private String getConditionClause(){
		StringBuilder conditionBuilder=new StringBuilder();

		//区域
		String regionCde=request("regionCde").stringValue();
		if(regionCde!=null&&!("".equals(regionCde))){
			conditionBuilder.append(" and csn.regionCde = '").append(regionCde.trim()).append("' ");
			this.setTransientVar("regionCde", regionCde);
		}
		//省份
		String state=request("state").stringValue();
		if(state!=null&&!("".equals(state))){
			conditionBuilder.append(" and csn.stateCde = '").append(state.trim()).append("' ");
		}
		//城市
		String city=request("city").stringValue();
		if(city!=null&&!("".equals(city))){
			conditionBuilder.append(" and csn.cityCde = '").append(city.trim()).append("' ");
		}
		//手别--改为筛选“将要派发的目标队列”的手别
		String lastHand=request("lastHand").stringValue();
		if(lastHand!=null&&!("".equals(lastHand))){
			conditionBuilder.append(" and o.hand = '").append(lastHand.trim()).append("' ");
			this.setTransientVar("lastHand", lastHand);
		}
		//外包类型
		String placType=request("placType").stringValue();
		if(placType!=null&&!("".equals(placType))){
			conditionBuilder.append(" and o.placType = '").append(placType.trim()).append("' ");
			this.setTransientVar("placType", placType);
		}
		//逾期天数区间
		String overdueDD1=request("overdueDD1").stringValue();
		String overdueDD2=request("overdueDD2").stringValue();
		if(overdueDD1==null||overdueDD1.trim().equals(""))
			overdueDD1="0";
		if(overdueDD2==null||overdueDD2.trim().equals(""))
			overdueDD2="999999";
		conditionBuilder.append(" and csn.overdueDD between ").append(overdueDD1.trim()).append(" and ").append(overdueDD2.trim());
		this.setTransientVar("overdueDD1", overdueDD1);
		this.setTransientVar("overdueDD2", overdueDD2);
		//逾期金额区间
		String placAmount1=request("placAmount1").stringValue();
		String placAmount2=request("placAmount2").stringValue();
		if(placAmount1==null||placAmount1.equals(""))
			placAmount1="0";
		if(placAmount2==null||placAmount2.equals(""))
			placAmount2="9999999";
		conditionBuilder.append(" and o.placAmount between ").append(placAmount1.trim()).append(" and ").append(placAmount2.trim());
		this.setTransientVar("placAmount1", placAmount1);
		this.setTransientVar("placAmount2", placAmount2);
		//欺诈标识
		String fraudCode=request("fraudCode").stringValue();
		if(fraudCode!=null&&!("".equals(fraudCode))){//0-是，1-否
			if("0".equals(fraudCode)){
				conditionBuilder.append(" and exists (select fraudId from FraudFlag where orderId is not null AND INSTR(csn.fraudCode,FRAUD_ID)>0)");
			}else if("1".equals(fraudCode)){
				conditionBuilder.append(" and not exists (select fraudId from FraudFlag where orderId is not null AND INSTR(csn.fraudCode,FRAUD_ID)>0)");
			}
			this.setTransientVar("fraudCode", fraudCode);
		}
		//核销标识
		String writeOffFlag=request("writeOffFlag").stringValue();
		if(writeOffFlag!=null&&!("".equals(writeOffFlag))){//0-是，1-否
			if("0".equals(writeOffFlag)){
				conditionBuilder.append(" and csn.writeOffFlag='Y'");
			}else if("1".equals(writeOffFlag)){
				conditionBuilder.append(" and (csn.writeOffFlag<>'Y' or csn.writeOffFlag is null)");
			}
			this.setTransientVar("writeOffFlag", writeOffFlag);
		}
		//VPS标识
		String vpsFlag=request("vpsFlag").stringValue();
		if(vpsFlag!=null&&!("".equals(vpsFlag))){
			if("T".equals(vpsFlag)){
				conditionBuilder.append(" and csn.vpsFlag='T'");
			}else if("F".equals(vpsFlag)){
				conditionBuilder.append(" and (csn.vpsFlag='F' or csn.vpsFlag is null)");
			}
			this.setTransientVar("vpsFlag", vpsFlag);
		}
		//ABS标识
		String absFlag=request("absFlag").stringValue();
		if(absFlag!=null&&!("".equals(absFlag))){
			if("Y".equals(absFlag)){
				conditionBuilder.append(" and csn.absFlag='Y'");
			}else if("N".equals(absFlag)){
				conditionBuilder.append(" and csn.absFlag is null");
			}
			this.setTransientVar("absFlag", absFlag);
		}
		//收车标识
		String repossStatus=request("repossStatus").stringValue();
		if(repossStatus!=null&&!("".equals(repossStatus))){
			conditionBuilder.append(" and csn.repossStatus = '").append(repossStatus.trim()).append("' ");
			this.setTransientVar("repossStatus", repossStatus);
		}
		//免抵押标识
		String mortageFlag=request("mortageFlag").stringValue();
		if(mortageFlag!=null&&!("".equals(mortageFlag))){
			if("Y".equals(mortageFlag)){
				conditionBuilder.append(" and csn.mortageFlag='Y'");
			}else if("N".equals(mortageFlag)){
				conditionBuilder.append(" and (csn.mortageFlag='N' or csn.mortageFlag is null)");
			}
			this.setTransientVar("mortageFlag", mortageFlag);
		}
		//风险标识
		String riskLevel=request("riskLevel").stringValue();
		if(riskLevel!=null&&!("".equals(riskLevel))){
			conditionBuilder.append(" and csn.riskLevel = '").append(riskLevel.trim()).append("' ");
			this.setTransientVar("riskLevel", riskLevel);
		}

		return conditionBuilder.toString();
	}
	
	public Object actViewAssignResult(String regionCode){
		SQL sql = OutSourceHelper.getInstance().getAssignResult(this.getUserId(), this.getPositionId(),regionCode, false);
		
		this.makePager(sql);
		getInfo();
		return finish();
	}

/*	public Object actAssignedResult(String caseIdsStr){
		SQL sql = SQL.begin().sql("select o,p.positionName,csn.stateNme as stateNme,csn.businessPartnerName ")
				.sql(" from OutsourceCase o,Position p,RuTask task,CaseSumNew csn")
				.sql(" where o.taskId=task.taskId and task.caseId=csn.caseId and task.closedTime is null and o.positionId=p.positionId")
				.sql(caseIdsStr)
				.end();		
		this.makePager(sql);
		getInfo();
		return finish();
	}*/

	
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
		//OutsourceCase outCase = (OutsourceCase)HibernateTemplateEx.getInstance().get(OutsourceCase.class, caseId);
		OutsourceCase outCase = OutSourceHelper.getInstance().getOutsourceCaseByCaseId(caseId);
		outCase.setPositionId(positionId);
		outCase.setAgentCode(agentId);
		HibernateTemplateEx.getInstance().update(outCase);
		HibernateTemplateEx.getInstance().flush();
		this.setTransientVar("ajaxString", "OK");
		return finish();
	}

	public Object actUpdatePositionBatch() throws Exception{
		this.validateAuth_forBatch();
		String[] caseIds = request("chkCaseId").stringArrayValue();
		final String positionBatch = request("positionBatch").stringValue();
		SQL sql0 = SQL.begin().sql("select agent_id AGENTID from bd_agent_infomation where position_id=?",positionBatch).end();
		List list = JdbcTemplateEx.getInstance().find(sql0);
		Map m = (Map)list.get(0);
		final String agentId  = (String)m.get("AGENTID");
		if(agentId == null || agentId.equals("")){
			throw new Exception("actUpdatePositionBatch--该岗位未对应外包公司");
		}
		SQL sqlRepeat = SQL.begin().sql("SELECT CASE_ID,CONTRACT_NO FROM (")
				.sql(" SELECT CASE_ID, CONTRACT_NO ,AGENT_CODE, ROW_NUMBER() OVER (PARTITION BY CASE_ID ORDER BY SYS_PLAC_DATE DESC) AS rn")
				.sql(" FROM PM_OUTSOURCE_CASE_HS ) subquery")
				.sql(" WHERE rn = 1 AND AGENT_CODE =? AND CASE_ID",agentId)
				.in(caseIds).end();
		List repeatList = JdbcTemplateEx.getInstance().find(sqlRepeat);
		
		// 将caseIds分为两个数组
		List<String> repeatedContractNos = new ArrayList<String>(); // 包含重复的值
		List<String> nonRepeatedCaseIds = new ArrayList<String>(); // 包含剩余的值
		
		for(String caseId : caseIds) {
			boolean isRepeated = false;
			for(Object obj : repeatList) {
				Map map = (Map)obj;
				if(caseId.equals(map.get("CASE_ID"))) {
					repeatedContractNos.add(map.get("CONTRACT_NO").toString());
					isRepeated = true;
					break;
				}
			}
			if(!isRepeated) {
				nonRepeatedCaseIds.add(caseId);
			}
		}

		if(nonRepeatedCaseIds.size()>0){
			SQL sql = SQL.begin().sql("select oc from OutsourceCase oc where oc.caseId").in(nonRepeatedCaseIds).end();
			final List<?> caseList = HibernateTemplateEx.getInstance().findByHQL(sql);
			HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {

				@Override
				public Object doInHibernate(Session session) throws HibernateException {
					for(Iterator<?> it=caseList.iterator();it.hasNext();){
						OutsourceCase outCase = (OutsourceCase)it.next();
						outCase.setPositionId(positionBatch);
						outCase.setAgentCode(agentId);
						HibernateTemplateEx.getInstance().update(outCase);
					}
					return null;
				}
			});
		}

		this.setTransientVar("repeatedContractNos", repeatedContractNos);
		this.setTransientVar("selectedCaseIds", nonRepeatedCaseIds);//成功修改的（即不重复）的记录返回前端时才会保持勾选
		this.setTransientVar("positionBatch", positionBatch);
		return this.actViewAssignResultBatch();
	}
	
	public Object actUpdateDueDate(){
		String dueDate = request("dueDate").stringValue();
		String caseId = request("caseId").stringValue();
		OutsourceCase outCase = OutSourceHelper.getInstance().getOutsourceCaseByCaseId(caseId);
		//OutsourceCase outCase = (OutsourceCase)HibernateTemplateEx.getInstance().get(OutsourceCase.class, caseId);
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

	public Object actUpdateDueDateBatch() throws Exception{
		this.validateAuth_forBatch();
		String[] caseIds = request("chkCaseId").stringArrayValue();
		final String dueDateBatch = request("dueDateBatch").stringValue();
		SQL sql = SQL.begin().sql("select oc from OutsourceCase oc where oc.caseId").in(caseIds).end();
		final List<?> caseList = HibernateTemplateEx.getInstance().findByHQL(sql);
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {

			@Override
			public Object doInHibernate(Session session) throws HibernateException {
				for(Iterator<?> it=caseList.iterator();it.hasNext();){
					OutsourceCase outCase = (OutsourceCase)it.next();
					try{
						outCase.setDueDate(DateUtils.parse(dueDateBatch, DateUtils.DATE_PATTERN_S));
					}catch(Exception e){
						// 包装成业务异常并添加上下文信息
						throw new RuntimeException("actUpdateDueDateBatch--"+ outCase.getContractNo() +",更新到期日期失败: " + dueDateBatch, e);
					}
					HibernateTemplateEx.getInstance().update(outCase);
				}
				return null;
			}
		});
		this.setTransientVar("selectedCaseIds", caseIds);
		this.setTransientVar("dueDateBatch", dueDateBatch);

		//测试用，需要删除
		SQL resultSql = SQL.begin().sql("select o,p.positionName,csn.stateNme as stateNme,csn.businessPartnerName ")
				.sql(" from OutsourceCase o,Position p,RuTask task,CaseSumNew csn")
				.sql(" where o.taskId=task.taskId and task.caseId=csn.caseId and task.closedTime is null and o.positionId=p.positionId")
				.sql(" and o.caseId ='10000000000001220477'")
				.end();
		getHttpSession().setAttribute("resultSql", resultSql);
		//测试用，需要删除


		return this.actViewAssignResultBatch();
	}
	
	public Object actUpdatePlacType(){
		String placType = request("placType").stringValue();
		String caseId = request("caseId").stringValue();
		BigDecimal placAmount = null;
		String json = "{result:'false'}";
		//OutsourceCase outCase = (OutsourceCase)HibernateTemplateEx.getInstance().get(OutsourceCase.class, caseId);
		OutsourceCase outCase = OutSourceHelper.getInstance().getOutsourceCaseByCaseId(caseId);
		CaseSumNew caseSumNew = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		List<ContractSum> l =ContractSumHander.getInstance().getContractSumList(caseId);
		
		outCase.setPlacType(placType);
		if(placType.equals("O")){
			placAmount = caseSumNew.getTotalOdAmt();
		} else {
			//OutSourceHelper outSourceHelper=OutSourceHelper.getInstance();
			if(l!=null&&!l.isEmpty()&&OutSourceHelper.getInstance().getCasePlacAmount(l.get(0))!=null)
			placAmount = OutSourceHelper.getInstance().getCasePlacAmount(l.get(0));
		}
		outCase.setPlacAmount(placAmount);
		HibernateTemplateEx.getInstance().update(outCase);
		HibernateTemplateEx.getInstance().flush();
		json = "{result:'true', placAmount:'"+placAmount.toString()+"'}";
		this.setTransientVar("ajaxString", json);
		return finish();
	}

	public Object actUpdatePlacTypeBatch(){
		this.validateAuth_forBatch();
		String[] caseIds = request("chkCaseId").stringArrayValue();
		final String placTypeBatch = request("placTypeBatch").stringValue();
		SQL sql = SQL.begin().sql("select csn, oc, cs from CaseSumNew csn, OutsourceCase oc, ContractSum cs where csn.caseId=oc.caseId and oc.caseId=cs.caseId")
				.sql(" and csn.caseId").in(caseIds).end();
		final List<?> caseList = HibernateTemplateEx.getInstance().findByHQL(sql);

		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {

			@Override
			public Object doInHibernate(Session session) throws HibernateException {
				for(Iterator<?> it=caseList.iterator();it.hasNext();){
					Object[] o = (Object[])it.next();
					CaseSumNew caseSum = (CaseSumNew)o[0];
					OutsourceCase outCase = (OutsourceCase)o[1];
					ContractSum contractSum = (ContractSum)o[2];
					BigDecimal placAmount = null;

					outCase.setPlacType(placTypeBatch);
					if(placTypeBatch.equals("O")){
						placAmount = caseSum.getTotalOdAmt();
					} else {
						placAmount = OutSourceHelper.getInstance().getCasePlacAmount(contractSum);
					}
					if(placAmount != null){
						outCase.setPlacAmount(placAmount);
					}
					HibernateTemplateEx.getInstance().update(outCase);
				}
				return null;
			}
		});

		this.setTransientVar("selectedCaseIds", caseIds);
		this.setTransientVar("placTypeBatch", placTypeBatch);
		return this.actViewAssignResultBatch();
	}
	
	public Object actCancleAssign(){
		String[] caseIds = request("chkCaseId").stringArrayValue();
		SQL sql = SQL.begin().sql("select o from OutsourceCase o where o.status = ?",OutsourceConstant.OUTSOURCE_STATUS_PRE)
				.sql(" and o.caseId").in(caseIds).end();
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
			.sql("select p from Position p,AgentInfomation a where p.positionId=a.positionId and a.partnerShip=? and p.isOutsource=? ","合作中正常派案","Y")
			.sql("and p.positionId not in (select tcp.id.positionId  from TaskCategoryPosition tcp,TaskCategory tc where tcp.id.taskCategoryId = tc.taskCategoryId and tc.caseTypeId = ? ",TaskConstant.CASE_TYPE_LITIG)
			.sql("and tc.taskCategoryId not in  (?,?)) ",TaskConstant.LITIGA_INTERNAL_CATEGORY,TaskConstant.PRE_LITIGAT_CATEGORY)
			//外包派案岗位中文排序
			.sql(" order by nlssort(p.positionName,'NLS_SORT=SCHINESE_PINYIN_M') ").end();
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
				
		OutSourceHelper.addRegionCndt(sqlBuilder, false, false,"cc", "tt", 3, this.getUserId(), this.getUserId(), this.getPositionId());
				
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
		OutSourceHelper.addRegionCndt(sqlBuilder, false, false,"cc","tt", 3, this.getUserId(), this.getUserId(), this.getPositionId());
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
		
		OutSourceHelper.addRegionCndt(sqlBuilder, true,false, "c","task", 3, this.getUserId(), this.getUserId(), this.getPositionId());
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
				//OutsourceCase outCase = (OutsourceCase)HibernateTemplateEx.getInstance().get(OutsourceCase.class, caseId);
				OutsourceCase outCase = OutSourceHelper.getInstance().getOutsourceCaseByCaseId(caseId);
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
	public Object actAssignOutLit(){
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
	}
	
	public Object actCheckAssignOutLitSelected(){
		String[] caseIds = request("caseIds").stringArrayValue();
		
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
		
		sb1.sql(" and oc.caseId").in(caseIds);
		sb2.sql(" and lc.caseId").in(caseIds);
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
	
	public Object actAssignOutLitSelected(){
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
	}
	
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
		OutSourceHelper.addRegionCndt(sb, true,false, "cs","tt", 3, this.getUserId(), this.getUserId(), this.getPositionId());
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

	//对【批量外包派案】栏目下相关操作接口做权限校验
	private void validateAuth_forBatch(){
		SQL validSql = SQL.begin().sql("SELECT model_id FROM SM_ROLE_MODEL srm ,SM_ROLE_POSITION srp WHERE srm.ROLE_ID = srp.ROLE_ID AND srp.POSITION_ID = ? and srm.model_id = '2011122217' ", this.getPositionId()).end();
		List validList = JdbcTemplateEx.getInstance().find(validSql);
		if(validList != null && validList.size()>0){

		}else{
			try {
				this.getResponse().getWriter().print("<b><font color='#FF0000'>警告：禁止越权访问[批量外包派案]</font></b>");
				throw Exceptions.code("越权访问-[批量外包派案]！");
			} catch (IOException e) {
				e.printStackTrace();
				success();
			}
		}

	}
}
