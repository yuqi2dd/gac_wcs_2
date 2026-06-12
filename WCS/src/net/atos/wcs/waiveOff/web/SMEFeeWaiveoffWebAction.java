package net.atos.wcs.waiveOff.web;

import java.sql.Timestamp;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;

import net.atos.wcs.contract.web.service.ContractSumHander;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.proc.NodeDef;
import net.atos.wcs.entity.proc.WfProcInst;
import net.atos.wcs.entity.waiveOff.FeeWaiveoff;
import net.atos.wcs.entity.waiveOff.WaiveOffCancel;
import net.atos.wcs.proc.ProcConstraint;
import net.atos.wcs.proc.service.ProcessRuntimeService;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.waiveOff.WaiveOffConstant;
import net.atos.wcs.waiveOff.service.SMEFeeWaiveOffHandler;

import org.apache.commons.collections.map.ListOrderedMap;
import org.apache.commons.lang.StringUtils;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.java.util.Coercions;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Position;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

@SuppressWarnings("rawtypes")
public class SMEFeeWaiveoffWebAction extends DaoWebAction {
	String approveStatus = "";
	private SMEFeeWaiveOffHandler SMEfeeWaiveOffHandler;

	public Object actWaiveOffList(){
		String caseId = request("caseId").stringValue();
		//String contractNo = request("contractNo").stringValue();
		String taskId = request("taskId").stringValue();
		String isview = request("isCaseView").stringValue();
		String writeOffType = request("writeOffType").stringValue();
		String positionId = this.getPositionId();
		Position position = (Position) EntityManager.get(Position.class, positionId);
		//根据caseid和合同号查询汇总信息
		//SQL hql = SQL.begin().sql("from ContractSum where caseId=?",caseId).sql(" and contractNo=?",contractNo).end();
		//ContractSum caseSum = (ContractSum)HibernateTemplateEx.getInstance().findOneByHql(hql);
		//判断核销状态
		String writeOffStatus = (writeOffType==null&&writeOffType=="")?"N":writeOffType;
		if("Y".equals(writeOffStatus)){
			ListOrderedMap writeOffFee = SMEfeeWaiveOffHandler.getWriteOffFee(caseId);
			setTransientVar("writeOffFee",writeOffFee);
		}else{
			Map<String,List> feeResult = SMEfeeWaiveOffHandler.getContactFeesInfo(caseId);
			setTransientVar("feeResult",feeResult);
		}
		
		SMEFeeWaiveOffHandler SMEfeeWaiveOffHandler = this.getSMEfeeWaiveOffHandler();
		
		List waiveOffList = SMEfeeWaiveOffHandler.getWaiveOffList(caseId);
		List waiveOffMainList = SMEfeeWaiveOffHandler.getWaiveOffMainList(caseId);//获取减免汇总信息
		Map waiveOffHisMap = SMEfeeWaiveOffHandler.getWaiveOffHisMap(caseId);
		Map waiveOffHisMainMap = SMEfeeWaiveOffHandler.getWaiveOffHisMainMap(caseId);
		//设置外部人员不能执行减免操作
		if(taskId != null && !"".equals(taskId)){
			String category = SMEfeeWaiveOffHandler.getTaskCategory(taskId);
			if(TaskConstant.CASE_TYPE_OUTSRC.equals(category)  && "Y".equals(position.getIsOutsource()) ){
				isview = "Y";
			}else if(TaskConstant.CASE_TYPE_LITIG.equals(category)  && "Y".equals(position.getIsOutsource())){
				isview = "Y";
			}else if(TaskConstant.PRE_SME_WRTOFF_CATEGORY.equals(category)){
				isview = "Y";
			}
		}
		//LITIG_COLL
		//OUTSR_COLL
		//PRE-WRTOFF
		setTransientVar("waiveOffList", waiveOffList);
		setTransientVar("waiveOffMainList", waiveOffMainList);//减免汇总信息
		setTransientVar("waiveOffHisMap",waiveOffHisMap);
		setTransientVar("waiveOffHisMainMap",waiveOffHisMainMap);
		setTransientVar("caseId", caseId);
		setTransientVar("taskId", taskId);//
		setTransientVar("writeOffFlag", writeOffStatus);
		setTransientVar("isCaseView", isview);
		//setTransientVar("absFlag", caseSum.getAbsFlag());
		setTransientVar("HWTYPES", SMEfeeWaiveOffHandler.getHandleWaiveFee(caseId));//获取已经申请过减免并未审批通过的费用类型
		String crtypes = SMEfeeWaiveOffHandler.getHandleCurrentDayWaiveFee(caseId);
		setTransientVar("CRTYPES", crtypes);//获取当天业务日期和审批时间是否是同一天

		//屏蔽【催收案件查询】进入催收减免页面的“批量减免”按钮。【催收案件查询】的taskId为""，【车辆处置】的taskId为null
		if(taskId != null && "".equals(taskId)){
			setTransientVar("notShowButton", "Y");
		}
		
		return finish();
	}
	
	public Object actPreFeeWaiveOff(){
		String caseId = request("caseId").stringValue();
		String taskId = request("taskId").stringValue();
		String contractId = request("contractId").stringValue();
		String chargeCde = request("chargeCde").stringValue();
		String chargeSeq = request("chargeSeq").stringValue();
		String isFirstCIF = "";
		//核销前首次减免费用类型为催收工本费无需审核，同步CMS、type 00121
		if("00121".equals(chargeCde)){
			boolean isFirst = SMEfeeWaiveOffHandler.isFirstCIF(caseId, chargeCde, "1");
			if(isFirst)
				isFirstCIF = "Y";
		}
		
		//核销后首次减免类型为催收工本费无需审核不同步CMS
		//String positionId = (String) this.getHttpSession().getAttribute("positionId");
		ListOrderedMap map = SMEfeeWaiveOffHandler.getFeeChargeReceivable(contractId, chargeCde, chargeSeq);
		
		List userList = SMEfeeWaiveOffHandler.approveUsers(taskId, WaiveOffConstant.USER_TYPE_CHECK);
		this.setTransientVar("userList", userList);
		setTransientVar("caseId",caseId);
		setTransientVar("taskId", taskId);
		setTransientVar("contractId", contractId);
		setTransientVar("chargeFee",map);
		setTransientVar("isFirstCIF", isFirstCIF);
		setTransientVar("noHandlerFlag", SMEfeeWaiveOffHandler.checkHavingNoHandler(contractId, chargeCde, chargeSeq));
		return finish();
	}
	
	public Object actFeeWaiveOffFirst(){
		final HashMap<String,Object> map = new HashMap<String,Object>();
		final String caseId = request("caseId").stringValue();
		String contractId = request("contractId").stringValue();
		ContractSum caseSum = ContractSumHander.getInstance().getContractSumById(contractId);
		
		String waiveType = request("waiveType").stringValue();
		//CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		map.put("contractId", caseSum.getContractId());
		map.put("contractNo", caseSum.getContractNo());
		map.put("comment", request("waiveReason").stringValue());
		map.put("chargeCde", request("chargeCde").stringValue());
		map.put("chargeSeq", request("chargeSeq").intValue());
		map.put("waivePercent", request("waivePercent").stringValue());
		map.put("waiveType", waiveType);
		map.put("caseId", caseId);
		map.put("taskId", request("taskId").stringValue());
		map.put("waiveAmt", request("waiveAmt").stringValue());
		map.put("approver", request("approver").stringValue());
		map.put("isApprove", "2");//无需审批
		map.put("writeOffStatus", "1");
		map.put("approveDt", DateUtils.getBusinessDate("0001"));
		map.put("currentUser", this.getUserId());
		map.put("proposerPosId", this.getPositionId());
		
		if(!SMEfeeWaiveOffHandler.checkWaiveExsits(map)){
		
		FeeWaiveoff Waiveoff = SMEfeeWaiveOffHandler.saveFeeWaive(map);
		String requestNo = "";
		try{
			requestNo = SMEfeeWaiveOffHandler.synToCms(Waiveoff);
			if(requestNo == null){//同步失败
				//return finish();
				Exceptions.code("错误：同步CMS失败");
				Waiveoff.setIsSyn("N");
				EntityManager.getInstance().saveOrUpdate(Waiveoff);
				this.setTransientVar("type", "saved");
				return finish();
			}
		}catch (Exception e) {
			Exceptions.code("错误：同步CMS失败");
			this.setTransientVar("type", "saved");
			Waiveoff.setIsSyn("N");
			Waiveoff.setSynMsg("同步CMS失败: " + e.toString());
			EntityManager.getInstance().saveOrUpdate(Waiveoff);
			return finish();
		}
		Waiveoff.setRequestNo(new Integer(requestNo));
		Waiveoff.setIsSyn("Y");
		EntityManager.getInstance().saveOrUpdate(Waiveoff);
		this.setTransientVar("type", "saved");
			
		}else{
			this.setTransientVar("type", "exsits");
		}
		return finish();
	}
	
//	public Object actFeeWaiveOffApp(){
//		String caseId = request("caseId").stringValue();
//		String contractId = request("contractId").stringValue();
//		
//		String waiveType = request("waiveType").stringValue();
//		String userInfo = request("approver").stringValue();
//		String approver = userInfo.substring(0, userInfo.indexOf(":"));
//		String appPosition = userInfo.substring(userInfo.indexOf(":")+1, userInfo.length());
//		//CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
//		ContractSum caseSum = ContractSumHander.getInstance().getContractSumById(contractId);
//		final HashMap<String,Object> map = new HashMap<String,Object>();
//		if("1".equals(waiveType)){
//			map.put("procKey",ProcConstraint.WAIVEOFF_FEE);
//			map.put("title","关于["+caseSum.getBusinessPartnerName()+"]费用减免的申请");
//		}else if("2".equals(waiveType)){
//			map.put("procKey",ProcConstraint.WAIVEOFF_OVDUE);
//			map.put("title","关于["+caseSum.getBusinessPartnerName()+"]逾期利息减免的申请");
//		}else if("3".equals(waiveType)){
//			map.put("procKey",ProcConstraint.WAIVEOFF_RENT);
//			map.put("title","关于["+caseSum.getBusinessPartnerName()+"]月供利息减免的申请");
//		}else if("4".equals(waiveType)){
//			map.put("procKey",ProcConstraint.WAIVEOFF_AFTER);
//			map.put("title","关于["+caseSum.getBusinessPartnerName()+"]核销后打包本金减免的申请");
//		}else if("5".equals(waiveType)){
//			map.put("procKey",ProcConstraint.WAIVEOFF_AFTER);
//			map.put("title","关于["+caseSum.getBusinessPartnerName()+"]核销后打包利息减免的申请");
//		}else if("6".equals(waiveType)){
//			map.put("procKey",ProcConstraint.WAIVEOFF_AFTER);
//			map.put("title","关于核销后打包费用减免的申请");
//		}else if("7".equals(waiveType)){
//			map.put("procKey",ProcConstraint.WAIVEOFF_AFTER);
//			map.put("title","关于["+caseSum.getBusinessPartnerName()+"]核销后WCS产生利息减免的申请");
//		}else if("8".equals(waiveType)){
//			map.put("procKey",ProcConstraint.WAIVEOFF_AFTER);
//			map.put("title","关于["+caseSum.getBusinessPartnerName()+"]核销后WCS产生费用减免的申请");
//		}
//		map.put("contractId", caseSum.getContractId());
//		map.put("contractNo", caseSum.getContractNo());
//		map.put("comment", request("waiveReason").stringValue());
//		map.put("chargeCde", request("chargeCde").stringValue());
//		map.put("chargeSeq", request("chargeSeq").intValue() < 0 ? null : request("chargeSeq").intValue());
//		map.put("waivePercent", request("waivePercent").stringValue());
//		map.put("waiveType", waiveType);
//		map.put("caseId", caseId);
//		map.put("taskId", request("taskId").stringValue());
//		map.put("waiveAmt", request("waiveAmt").stringValue());
//		map.put("approver", approver);
//		map.put("approverPosition", appPosition);
//		map.put("currentUser", this.getUserId());
//		map.put("rentalId", request("waiveRental").intValue() < 0 ? null : request("waiveRental").intValue());
//		map.put("fromDate", request("odiFromdte").dateValue());
//		map.put("toDate", request("odiTodte").dateValue());
//		map.put("isApprove", "3");
//		map.put("proposerPosId", this.getPositionId());
//		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
//			
//			@Override
//			public Object doInHibernate(Session session) throws HibernateException {
//				String procId = ProcessRuntimeService.getInstance().startProcess(map);
//				map.put("procId", procId);
//				SMEfeeWaiveOffHandler.saveFeeWaive(map);
//				return null;
//			}
//		});
//		this.setTransientVar("type", "saved");
//		return finish();
//	}
//	
//	public Object actPreFeeApprove(){
//		String procId = request("procInstId").stringValue();
//		FeeWaiveoff waiveOff = SMEfeeWaiveOffHandler.getFeeWaiveOff(procId);
//		ListOrderedMap map = SMEfeeWaiveOffHandler.getFeeChargeReceivable(waiveOff.getContractId(), waiveOff.getChargeCode(), waiveOff.getChargeSeq().toString());
//		//List<String> positionList = SMEfeeWaiveOffHandler.postionList(waiveOff);
//		//List userList = PositionHandler.getInstance().findUsersByPositions(positionList);
//		
//		Double waiveAmt=waiveOff.getWaiveAmt();
//		WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procId);
//		//获取当前级别的最大减免金额
//		NodeDef currNode = ProcessRuntimeService.getInstance().getCurrNode(procInst.getProcDefKey(),procInst.getCurrNodeDefKey());
//		if("Check".equals(currNode.getNodeDefNameEn())){
//			this.setTransientVar("isCheck","Y");
//		}else{
//			this.setTransientVar("isCheck","N");
//		}
//		Double maxWaiveAmt=SMEfeeWaiveOffHandler.getMaxWaiveAmt(waiveOff.getTaskId(), currNode.getNodeDefDesc(), this.getPositionId());
//		if(waiveAmt>maxWaiveAmt){//比较岗位是否超过减免上限
//			//获取上一级是第几级
//			NodeDef nextNode = ProcessRuntimeService.getInstance().getNextNode(procInst.getProcDefKey(),procInst.getCurrNodeDefKey());
//			//获取当前级别的用户
//			if(nextNode!=null){
//				List userList = SMEfeeWaiveOffHandler.approveUsers(waiveOff.getTaskId(), nextNode.getNodeDefDesc());
//				this.setTransientVar("userList", userList);
//			}
//			this.setTransientVar("overMaxWaiveAmt","Y");
//		}
//		else{
//			this.setTransientVar("overMaxWaiveAmt","N");
//		}
//
//		String contractNo = "";
//		String customerName = "";
//		if(waiveOff!=null){
//			ContractSum sum = ContractSumHander.getInstance().getContractSumById(waiveOff.getContractId()); 
//		//SQL sqlStr = SQL.begin().sql("select * from cm_case_sum ccs where ccs.case_id='"+waiveOff.getCaseId()+"'").end();
//			contractNo=sum.getContractNo();
//			 customerName=sum.getBusinessPartnerName();
//		}
//		this.setTransientVar("contractNo", contractNo);
//		this.setTransientVar("customerName", customerName);
//		
//		setTransientVar("waiveOff",waiveOff);
//		setTransientVar("chargeFee",map);
//		return finish();
//	}
	
	
	
	public Object actPreWaiveInterest(){
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String contractId = request("contractId").stringValue();
		String rentalId = request("rentalId").stringValue();
		String seq = request("seq").stringValue();
		
		//String positionId = (String) this.getHttpSession().getAttribute("positionId");
		ListOrderedMap map = SMEfeeWaiveOffHandler.getRentalOverAmt(contractId,seq,rentalId);
		//List userList = PositionHandler.getInstance().findUsersByPosition(positionId,this.getUserId());
		List userList = SMEfeeWaiveOffHandler.approveUsers(taskId, WaiveOffConstant.USER_TYPE_CHECK);
		String contractNo = "";
		String customerName = "";
		if(contractId!=null){
			SQL sqlStr = SQL.begin().sql("select * from cm_case_sum ccs where ccs.contract_id='"+contractId+"'").end();
			
			List listStr = JdbcTemplateEx.getInstance().find(sqlStr);
			if(listStr!=null&&listStr.size()>0){
				Map mapCase=(Map) listStr.get(0);
				contractNo=mapCase.get("contract_no")+"";
				 customerName=mapCase.get("business_partner_nme")+"";
			}
			}
			this.setTransientVar("contractNo", contractNo);
			this.setTransientVar("customerName", customerName);
		this.setTransientVar("userList", userList);
		setTransientVar("caseId",caseId);

		setTransientVar("taskId",taskId);
		setTransientVar("contractId",contractId);
		setTransientVar("rentalOverAmt",map);
		setTransientVar("noHandFlag", SMEfeeWaiveOffHandler.checkNoHandlerInterest(contractId, rentalId, seq));
		return finish();
	}
	
	public Object actPreOvdueApprove(){
		String procId = request("procInstId").stringValue();
		FeeWaiveoff waiveOff = SMEfeeWaiveOffHandler.getFeeWaiveOff(procId);
		ListOrderedMap map = SMEfeeWaiveOffHandler.getRentalOverAmt(waiveOff.getContractId(),waiveOff.getChargeSeq().toString(),waiveOff.getWaiveRental().toString());
		//List<String> positionList = SMEfeeWaiveOffHandler.postionList(waiveOff);
		//List userList = PositionHandler.getInstance().findUsersByPositions(positionList);
		
		Double waiveAmt=waiveOff.getWaiveAmt();
		WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procId);
		//获取当前级别的最大减免金额
		NodeDef currNode = ProcessRuntimeService.getInstance().getCurrNode(procInst.getProcDefKey(),procInst.getCurrNodeDefKey());
		if("Check".equals(currNode.getNodeDefNameEn())){
			this.setTransientVar("isCheck","Y");
		}else{
			this.setTransientVar("isCheck","N");
		}
		Double maxWaiveAmt=SMEfeeWaiveOffHandler.getMaxWaiveAmt(waiveOff.getTaskId(), currNode.getNodeDefDesc(), this.getPositionId());
		if(waiveAmt>maxWaiveAmt){//比较岗位是否超过减免上限
			//获取上一级是第几级
			NodeDef nextNode = ProcessRuntimeService.getInstance().getNextNode(procInst.getProcDefKey(),procInst.getCurrNodeDefKey());
			//获取当前级别的用户
			if(nextNode!=null){
				List userList = SMEfeeWaiveOffHandler.approveUsers(waiveOff.getTaskId(), nextNode.getNodeDefDesc());
				this.setTransientVar("userList", userList);
			}
			this.setTransientVar("overMaxWaiveAmt","Y");
		}
		else{
			this.setTransientVar("overMaxWaiveAmt","N");
		}
		String contractNo = "";
		String customerName = "";
		if(waiveOff!=null){
			SQL sqlStr = SQL.begin().sql("select * from cm_case_sum ccs where ccs.case_id='"+waiveOff.getCaseId()+"'").end();
			List listStr = JdbcTemplateEx.getInstance().find(sqlStr);
			if(listStr!=null&&listStr.size()>0){
				Map mapCase=(Map) listStr.get(0);
				contractNo=mapCase.get("contract_no")+"";
				 customerName=mapCase.get("business_partner_nme")+"";
			}
			}
			this.setTransientVar("contractNo", contractNo);
			this.setTransientVar("customerName", customerName);
		
		setTransientVar("rentalOverAmt",map);
		setTransientVar("waiveOff",waiveOff);
		return finish();
	}
	
	
	
	public Object actPreWaiveRentalInst(){
		String caseId = request("caseId").stringValue();
		String taskId = request("taskId").stringValue();
		String contractId = request("contractId").stringValue();
		String rentalId = request("rentalId").stringValue();
		
		//String positionId = (String) this.getHttpSession().getAttribute("positionId");
		ListOrderedMap map = SMEfeeWaiveOffHandler.getRentalInterest(contractId,rentalId);
		//List userList = PositionHandler.getInstance().findUsersByPosition(positionId,this.getUserId());
		List userList = SMEfeeWaiveOffHandler.approveUsers(taskId, WaiveOffConstant.USER_TYPE_CHECK);
		this.setTransientVar("userList", userList);
		setTransientVar("caseId",caseId);
		setTransientVar("taskId",taskId);
		setTransientVar("contractId",contractId);
		setTransientVar("rentalInterest",map);
		setTransientVar("noHandFlag",SMEfeeWaiveOffHandler.checkNoHandlerRentalInst(contractId, rentalId));
		return finish();
	}
	
//	public Object actPreRentApprove(){
//		String procId = request("procInstId").stringValue();
//		FeeWaiveoff waiveOff = SMEfeeWaiveOffHandler.getFeeWaiveOff(procId);
//		ListOrderedMap map = SMEfeeWaiveOffHandler.getRentalInterest(waiveOff.getContractId(),waiveOff.getWaiveRental().toString());
//		//List<String> positionList = SMEfeeWaiveOffHandler.postionList(waiveOff);
//		//List userList = PositionHandler.getInstance().findUsersByPositions(positionList);
//		
//		Double waiveAmt=waiveOff.getWaiveAmt();
//		WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procId);
//		//获取当前级别的最大减免金额
//		NodeDef currNode = ProcessRuntimeService.getInstance().getCurrNode(procInst.getProcDefKey(),procInst.getCurrNodeDefKey());
//		if("Check".equals(currNode.getNodeDefNameEn())){
//			this.setTransientVar("isCheck","Y");
//		}else{
//			this.setTransientVar("isCheck","N");
//		}
//		Double maxWaiveAmt=SMEfeeWaiveOffHandler.getMaxWaiveAmt(waiveOff.getTaskId(), currNode.getNodeDefDesc(), this.getPositionId());
//		if(waiveAmt>maxWaiveAmt){//比较岗位是否超过减免上限
//			//获取上一级是第几级
//			NodeDef nextNode = ProcessRuntimeService.getInstance().getNextNode(procInst.getProcDefKey(),procInst.getCurrNodeDefKey());
//			//获取当前级别的用户
//			if(nextNode!=null){
//				List userList = SMEfeeWaiveOffHandler.approveUsers(waiveOff.getTaskId(), nextNode.getNodeDefDesc());
//				this.setTransientVar("userList", userList);
//			}
//			this.setTransientVar("overMaxWaiveAmt","Y");
//		}
//		else{
//			this.setTransientVar("overMaxWaiveAmt","N");
//		}
//
//		String contractNo = "";
//		String customerName = "";
//		if(waiveOff!=null){
//			SQL sqlStr = SQL.begin().sql("select * from cm_case_sum ccs where ccs.case_id='"+waiveOff.getCaseId()+"'").end();
//			
//			List listStr = JdbcTemplateEx.getInstance().find(sqlStr);
//			if(listStr!=null&&listStr.size()>0){
//				Map mapCase=(Map) listStr.get(0);
//				contractNo=mapCase.get("contract_no")+"";
//				 customerName=mapCase.get("business_partner_nme")+"";
//			}
//			}
//			this.setTransientVar("contractNo", contractNo);
//			this.setTransientVar("customerName", customerName);
//		setTransientVar("rentalInterest",map);
//		setTransientVar("waiveOff",waiveOff);
//		return finish();
//	}
//	
//	public Object actFeeWaiveOffApprove(){
//		String approveInfo = request("approver").stringValue() == null ? this.getUserId()+":"+this.getPositionId() : request("approver").stringValue();
//		final String approver = approveInfo.substring(0, approveInfo.indexOf(":"));
//		final String appPosition = approveInfo.substring(approveInfo.indexOf(":")+1, approveInfo.length());
//		final String procInstId = request("procInstId").stringValue();
//		final String comments = request("comments").stringValue();
//		//final String overdueAmtNet = request("overdueAmtNet").stringValue();
//		final Date odiTodte = request("odiTodte").dateValue();
//		final Double waiveamt = request("waiveAmt").doubleValue();
//		String waiveType = request("waiveType").stringValue();
//		final String overMaxWaiveAmt=request("overMaxWaiveAmt").stringValue();//是否超过审批上限
//		
//		//boolean status = false;
//		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
//			
//			@Override
//			public Object doInHibernate(Session session) throws HibernateException {
//				FeeWaiveoff waiveOff = SMEfeeWaiveOffHandler.getFeeWaiveOff(procInstId);
//				boolean status = ProcessRuntimeService.getInstance().approveWaive(procInstId, approver, comments,appPosition,overMaxWaiveAmt);
//				
//				//审批完成
//				if(status){
//					waiveOff.setApproveDt(DateUtils.getBusinessDate("0001"));
//					waiveOff.setIsApprove("0");//0通过，1拒绝
//					//判断是是否核销,核销后不同步cms
//					//boolean isWriteOf = SMEfeeWaiveOffHandler.checkCaseIsWriteOff(waiveOff.getCaseId());
//					//调用cms费用减免接口
//					waiveOff.setWriteoffStatus("1");//1审批完成
//					waiveOff.setIsSyn("N");
//					waiveOff.setApproveStage("2");
//					if("2".equals(waiveOff.getWaiveType())){
////						Double waiveAmt = overdueAmtNet == null ? 0 : new Double(overdueAmtNet);
////						DecimalFormat df = new DecimalFormat("0.00");
//						waiveOff.setWaiveAmt(waiveamt);
//						waiveOff.setOdiTodte(odiTodte);
//					}
//					EntityManager.getInstance().saveOrUpdate(waiveOff);
//					setStatus("Y");
//				}else{
//					waiveOff.setApproveStage("1");
//					EntityManager.getInstance().saveOrUpdate(waiveOff);
//				}
//				return null;
//			}
//		});
//		
//		//判断是否掉接口成功
//		if("Y".equals(approveStatus)){
//			
//			FeeWaiveoff waiveOff = SMEfeeWaiveOffHandler.getFeeWaiveOff(procInstId);
//			//判断是否核销后
//			if(new Integer("4") > new Integer(waiveType)){
//				String requestNo = null;
//				try{
//					requestNo = SMEfeeWaiveOffHandler.synToCms(waiveOff);
//					if(requestNo == null){//同步失败
//						Exceptions.code("错误：同步CMS失败");
//					}else{
//						waiveOff.setRequestNo(new Integer(requestNo));
//						waiveOff.setIsSyn("Y");
//					}
//				}catch (Exception e) {
//					Exceptions.code("错误：同步CMS失败");
//					waiveOff.setSynMsg("同步CMS失败: " + e.toString());
//				}
//			}else{
//				String retStr=SMEfeeWaiveOffHandler.synGl(waiveOff,this.getUserId());
//				if("Y".equals(retStr)){
//					waiveOff.setIsSyn("Y");
//				}else{
//					waiveOff.setSynMsg("金额减免失败");
//				}
//			}
//			
//			
//			EntityManager.getInstance().saveOrUpdate(waiveOff);
//		}
//		//更新状态
//		if("1".equals(waiveType)){
//			return actPreFeeApprove();
//		}else if("2".equals(waiveType)){
//			return actPreOvdueApprove();
//		}else if("3".equals(waiveType)){
//			return actPreRentApprove();
//		}else{
//			return actPreAfterApprove();
//		}
//	}
	
//	public Object actFeeWaiveOffReject(){
//		final String currUser = this.getUserId();
//		final String procInstId = request("procInstId").stringValue();
//		final String comments = request("comments").stringValue();
//		String waiveType = request("waiveType").stringValue();
//		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
//			
//			@Override
//			public Object doInHibernate(Session session) throws HibernateException {
//				ProcessRuntimeService.getInstance().reject(procInstId, currUser, comments);
//				FeeWaiveoff waiveOff = SMEfeeWaiveOffHandler.getFeeWaiveOff(procInstId);
//				waiveOff.setApproveDt(DateUtils.getBusinessDate("0001"));
//				waiveOff.setIsApprove("1");//0通过，1拒绝
//				waiveOff.setWriteoffStatus("1");//1审批完成
//				EntityManager.getInstance().saveOrUpdate(waiveOff);
//				
//				return null;
//			}
//		});
//		if("1".equals(waiveType)){
//			return actPreFeeApprove();
//		}else if("2".equals(waiveType)){
//			return actPreOvdueApprove();
//		}else if("3".equals(waiveType)){
//			return actPreRentApprove();
//		}
//		return finish();
//	}
//	
	public Object actPreAfterApply(){
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String contractId = request("contractId").stringValue();
		String typeId = request("typeId").stringValue();
		String amt = request("amt").stringValue();
		//String positionId = this.getPositionId();
		//List userList = PositionHandler.getInstance().findUsersByPosition(positionId,this.getUserId());
		List userList = SMEfeeWaiveOffHandler.approveUsers(taskId, WaiveOffConstant.USER_TYPE_CHECK);
		this.setTransientVar("userList", userList);
		setTransientVar("caseId",caseId);
		setTransientVar("taskId",taskId);
		setTransientVar("contractId",contractId);
		setTransientVar("typeId",typeId);
		setTransientVar("amt", amt);
		setTransientVar("noHandFlag",SMEfeeWaiveOffHandler.checkNoHandlerWriteOff(caseId, typeId));
		return finish();
	}
	
//	public Object actPreAfterApprove(){
//		String procId = request("procInstId").stringValue();
//		FeeWaiveoff waiveOff = SMEfeeWaiveOffHandler.getFeeWaiveOff(procId);
//		//List<String> positionList = SMEfeeWaiveOffHandler.postionList(waiveOff);
//		//List userList = PositionHandler.getInstance().findUsersByPositions(positionList);
//		
//		Double waiveAmt=waiveOff.getWaiveAmt();
//		WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procId);
//		//获取当前级别的最大减免金额
//		NodeDef currNode = ProcessRuntimeService.getInstance().getCurrNode(procInst.getProcDefKey(),procInst.getCurrNodeDefKey());
//		if("Check".equals(currNode.getNodeDefNameEn())){
//			this.setTransientVar("isCheck","Y");
//		}else{
//			this.setTransientVar("isCheck","N");
//		}
//		Double maxWaiveAmt=SMEfeeWaiveOffHandler.getMaxWaiveAmt(waiveOff.getTaskId(), currNode.getNodeDefDesc(), this.getPositionId());
//		if(waiveAmt>maxWaiveAmt){//比较岗位是否超过减免上限
//			//获取上一级是第几级
//			NodeDef nextNode = ProcessRuntimeService.getInstance().getNextNode(procInst.getProcDefKey(),procInst.getCurrNodeDefKey());
//			//获取当前级别的用户
//			if(nextNode!=null){
//				List userList = SMEfeeWaiveOffHandler.approveUsers(waiveOff.getTaskId(), nextNode.getNodeDefDesc());
//				this.setTransientVar("userList", userList);
//			}
//			this.setTransientVar("overMaxWaiveAmt","Y");
//			
//		}
//		else{
//			this.setTransientVar("overMaxWaiveAmt","N");
//		}
//
//		String contractNo = "";
//		String customerName = "";
//		if(waiveOff!=null){
//			SQL sqlStr = SQL.begin().sql("select * from cm_case_sum ccs where ccs.case_id='"+waiveOff.getCaseId()+"'").end();
//			
//			List listStr = JdbcTemplateEx.getInstance().find(sqlStr);
//			if(listStr!=null&&listStr.size()>0){
//				Map mapCase=(Map) listStr.get(0);
//				contractNo=mapCase.get("contract_no")+"";
//				 customerName=mapCase.get("business_partner_nme")+"";
//			}
//		}
//		this.setTransientVar("contractNo", contractNo);
//		this.setTransientVar("customerName", customerName);
//		SQL sqlwf = SQL.begin().sql("select w from Writeoffs w where w.caseId = ?",waiveOff.getCaseId()).end();
//		List wfList = HibernateTemplateEx.getInstance().findByHQL(sqlwf);
//		if(wfList!=null && wfList.size()>0){
//			Writeoffs wf =(Writeoffs)wfList.get(0);
//			this.setTransientVar("writeoffs", wf);
//		}
//		setTransientVar("waiveOff",waiveOff);
//		return finish();
//	}
	
//	public Object actSingleSyn(){
//		String id = request("id").stringValue();
//		FeeWaiveoff waiveOff = (FeeWaiveoff)HibernateTemplateEx.getInstance().get(FeeWaiveoff.class, id);
//		
//		//判断是否核销后
//		if(new Integer("4") > new Integer(waiveOff.getWaiveType())){
//			String requestNo = null;
//			try{
//				requestNo = SMEfeeWaiveOffHandler.synToCms(waiveOff);
//				if(requestNo == null){//同步失败
//					Exceptions.code("错误：同步CMS失败");
//					this.setTransientVar("ajaxString", "N");
//				}else{
//					waiveOff.setRequestNo(new Integer(requestNo));
//					waiveOff.setIsSyn("Y");
//					this.setTransientVar("ajaxString", "Y");
//				}
//			}catch (Exception e) {
//				Exceptions.code("错误：同步CMS失败");
//				this.setTransientVar("ajaxString", "N");
//				waiveOff.setSynMsg("同步CMS失败: " + e.toString());
//				EntityManager.getInstance().saveOrUpdate(waiveOff);
//				return finish();
//			}
//		}else{
//			String retStr = SMEfeeWaiveOffHandler.synGl(waiveOff,this.getUserId());
//			if("Y".equals(retStr)){
//				waiveOff.setIsSyn("Y");
//				this.setTransientVar("ajaxString", "Y");
//			}else{
//				waiveOff.setSynMsg("金额减免失败");
//				this.setTransientVar("ajaxString", "N");
//			}
//		}
//		EntityManager.getInstance().saveOrUpdate(waiveOff);
//		
//		return finish();
//	}
//	
//	public Object actAfterApply(){
//		
//		return finish();
//	}
	
	public void setStatus(String status){
		approveStatus = "";
		approveStatus = status;
	}
	
	public SMEFeeWaiveOffHandler getSMEfeeWaiveOffHandler() {
		return SMEfeeWaiveOffHandler;
	}

	public void setSMEfeeWaiveOffHandler(SMEFeeWaiveOffHandler sMEfeeWaiveOffHandler) {
		SMEfeeWaiveOffHandler = sMEfeeWaiveOffHandler;
	}

	/**
	 * 准备申请批量减免
	 * @return
	 */
	public Object actPreBatchWaiver() {
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		
		List userList = SMEfeeWaiveOffHandler.approveUsers(taskId,
				WaiveOffConstant.USER_TYPE_CHECK);
		
		
		CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		
		//判断核销状态
		String writeOffFlag = request("writeOffFlag").stringValue();
		if(StringUtils.equals("Y", writeOffFlag)){
			String packagePrincipal = request("paraPrincipalToWaive").stringValue();
			String packageInterest = request("paraInterestToWaive").stringValue();
			String packageCharge = request("paraChargeToWaive").stringValue();
			String wcsInterest = request("paraWcsInterestToWaive").stringValue();
			String wcsCharge = request("paraWcsChargeToWaive").stringValue();
			
			setTransientVar("packagePrincipal", packagePrincipal);
			setTransientVar("packageInterest", packageInterest);
			setTransientVar("packageCharge", packageCharge);
			setTransientVar("wcsInterest", wcsInterest);
			setTransientVar("wcsCharge", wcsCharge);
			setTransientVar("totalSelAmt", request("totalSelAmts").stringValue());
		}else{
			// 选中的费用减免项
			String paraChargeToWaive = request("paraChargeToWaive").stringValue();
			String paraOdIntToWaive = request("paraOdIntToWaive").stringValue();
			String paraMIntToWaive = request("paraMIntToWaive").stringValue();

			// 选中的总减免金额
			String totalSelAmt = request("totalSelAmt").stringValue();

			setTransientVar("paraChargeToWaive", paraChargeToWaive);
			setTransientVar("paraOdIntToWaive", paraOdIntToWaive);
			setTransientVar("paraMIntToWaive", paraMIntToWaive);
			setTransientVar("totalSelAmt", totalSelAmt);
		}

		//this.setTransientVar("contractNo", caseSum.getContractNo());
		this.setTransientVar("customerName", caseSum.getBusinessPartnerName());
		this.setTransientVar("userList", userList);
		setTransientVar("caseId", caseId);
		setTransientVar("taskId", taskId);
		setTransientVar("writeOffFlag", writeOffFlag);

		return finish();
	}
	
	/**
	 * 根据客户FS描述的核销前批量减免逻辑计算减免金额和百分比
	 */
	private double batchWaiveLogic(List waiverlist, double pAmtToWaive){
		double amtToWaive = pAmtToWaive;
		
		if(amtToWaive<=0){
			return 0;
		}
		
		for(int i=0; i<waiverlist.size();i++){
			if(amtToWaive<=0){
				break;
			}
			
			FeeWaiveoff waiveOff = (FeeWaiveoff) waiverlist
					.get(i);
			
			if(amtToWaive > waiveOff.getAmtWhenWaive()){
				waiveOff.setWaiveAmt(waiveOff.getAmtWhenWaive());
				waiveOff.setWaivePercent(new Double(100));
				
				amtToWaive = amtToWaive - waiveOff.getWaiveAmt();
			}
			else{
				waiveOff.setWaiveAmt(amtToWaive);
				waiveOff.setWaivePercent(new Double(amtToWaive / waiveOff.getAmtWhenWaive() * 100));
				
				amtToWaive = 0;
			}
			
			HibernateTemplateEx.getInstance().update(waiveOff);
		}
		
		return amtToWaive;
	}
	
	/**
	 * 保存核销前批量费用减免选中的项
	 */
	private void saveBatchWaiverItems(final HashMap<String,Object> map, double totalWaiveAmt){
		// 选中的费用减免项
		String paraChargeToWaive = request("paraChargeToWaive").stringValue();
		// 选中的逾期利息减免项
		String paraOdIntToWaive = request("paraOdIntToWaive").stringValue();
		// 选中的月供利息减免项
		String paraMIntToWaive = request("paraMIntToWaive").stringValue();
		
		StringTokenizer stParams;
		String delimit = "_";
		
		// 保存费用减免项
		if(StringUtils.isNotBlank(paraChargeToWaive)){
			stParams = new StringTokenizer(paraChargeToWaive, delimit);
			
			while(stParams.hasMoreTokens()){
				String chargeAmt = stParams.nextToken();
				String chargeCde = stParams.nextToken();
				String chargeSeq = stParams.nextToken();
				String contractId = stParams.nextToken();
				String t1  = stParams.nextToken();
				String t2 = stParams.nextToken();
				String t3 = stParams.nextToken();
				
				chargeAmt = String.valueOf(new Double(chargeAmt).doubleValue() -  new Double(t1).doubleValue()  - new Double(t2).doubleValue() - new Double(t3).doubleValue());
				
				map.put("contractId", contractId);
				map.put("amtWhenWaive", chargeAmt);
				map.put("chargeCde", chargeCde);
				map.put("chargeSeq", new Integer(chargeSeq));
				map.put("waiveType", "1");
				
				SMEfeeWaiveOffHandler.saveFeeWaive(map);
			}
		}
		
		// 保存逾期利息减免项
		if(StringUtils.isNotBlank(paraOdIntToWaive)){
            stParams = new StringTokenizer(paraOdIntToWaive, delimit);
			
			while(stParams.hasMoreTokens()){
				String netOverdueAmt = stParams.nextToken();
				String rentalId = stParams.nextToken();
				String rentalOverdueSeq = stParams.nextToken();
				map.put("amtWhenWaive", netOverdueAmt);
				map.put("rentalId", new Integer(rentalId));
				map.put("chargeSeq", new Integer(rentalOverdueSeq));
				map.put("waiveType", "2");
				
				//保存开始结束日期
				String fromDate = stParams.nextToken();//开始时间
				String toDate = stParams.nextToken();//结束时间
				try {
					map.put("chargeCde", "");//chargeCde空值，逾期利息减免无须chargeCde值
					
					map.put("fromDate",Coercions.toDate(fromDate,null));//TODO test
					map.put("toDate", Coercions.toDate(toDate,null));//TODO test
					
				} catch (Exception e) {
					System.out.println("逾期利息减免,开始和结束时间转换有问题，请确认!!!!!!");
					e.printStackTrace();
				}
				String contractId = stParams.nextToken();
				map.put("contractId", contractId);
				
				SMEfeeWaiveOffHandler.saveFeeWaive(map);
			}
		}
		
		// 保存月供利息减免项
		if(StringUtils.isNotBlank(paraMIntToWaive)){
			stParams = new StringTokenizer(paraMIntToWaive, delimit);
			map.remove("chargeSeq");
			while(stParams.hasMoreTokens()){
				String interestAmt = stParams.nextToken();
				String rentalId = stParams.nextToken();
				String contractId = stParams.nextToken();
				map.put("contractId", contractId);
				map.put("amtWhenWaive", interestAmt);
				map.put("rentalId", new Integer(rentalId));
				map.put("waiveType", "3");
				
				SMEfeeWaiveOffHandler.saveFeeWaive(map);
			}
		}
		
		// 根据客户FS描述的减免逻辑计算减免金额和百分比
		double amtToWaive = totalWaiveAmt;
		String procInstId  = (String)map.get("procId");
		// 费用减免类
		SQL sql = SQL
				.begin()
				.sql(" from FeeWaiveoff fw where fw.procInstId=? and fw.waiveType='1' order by fw.chargeSeq asc",procInstId
						).end();

		List waiverlist = HibernateTemplateEx.getInstance()
				.findByHQL(sql);
		
		// 计算并更新减免金额和百分比
		amtToWaive = batchWaiveLogic(waiverlist, amtToWaive);
		
		// 逾期利息类
		sql = SQL
				.begin()
				.sql(" from FeeWaiveoff fw where fw.procInstId=? and fw.waiveType='2' order by fw.waiveRental",procInstId
						).end();

		waiverlist = HibernateTemplateEx.getInstance()
				.findByHQL(sql);
		
		// 计算并更新减免金额和百分比
		amtToWaive = batchWaiveLogic(waiverlist, amtToWaive);
		
		// 月供利息类
		sql = SQL
				.begin()
				.sql(" from FeeWaiveoff fw where fw.procInstId=? and fw.waiveType='3' order by fw.waiveRental",procInstId
						).end();

		waiverlist = HibernateTemplateEx.getInstance()
				.findByHQL(sql);
		
		// 计算并更新减免金额和百分比
		amtToWaive = batchWaiveLogic(waiverlist, amtToWaive);
	}
	
	private void saveWOFeeWaive(String feeString,String waiveType,HashMap<String,Object>  map){
		String delimit = "_";
		StringTokenizer stParams;
		
		if(StringUtils.isNotBlank(feeString)){
			stParams = new StringTokenizer(feeString, delimit);
			
			while(stParams.hasMoreTokens()){
				String chargeAmt = stParams.nextToken();
				String contractId = stParams.nextToken();
				map.put("contractId", contractId);
				map.put("amtWhenWaive", chargeAmt);
				map.put("waiveType", waiveType);
				
				SMEfeeWaiveOffHandler.saveFeeWaive(map);
			}
		}
	}
	/**
	 * 保存核销后批量费用减免选中的项
	 * @param map  存储一些字段的值
	 * @param totalWaiveAmt 总共要减免的费用值
	 */
	private void saveWOBatchWaiverItems(final HashMap<String,Object> map, double totalWaiveAmt){
		String packagePrincipal = request("packagePrincipal").stringValue();
		String packageInterest = request("packageInterest").stringValue();
		String packageCharge = request("packageCharge").stringValue();
		String wcsInterest = request("wcsInterest").stringValue();
		String wcsCharge = request("wcsCharge").stringValue();
		
		double amtToWaive = totalWaiveAmt;
		saveWOFeeWaive(packagePrincipal,"4",map);

		saveWOFeeWaive(packageInterest,"5",map);

		saveWOFeeWaive(packageCharge,"6",map);

		saveWOFeeWaive(wcsInterest,"7",map);

		saveWOFeeWaive(wcsCharge,"8",map);
		
		String procInstId  = (String)map.get("procId");
		// 费用减免类
		SQL sql = SQL
				.begin()
				.sql(" from FeeWaiveoff fw where fw.procInstId=? order by fw.contractId asc",procInstId ).end();
		List waiverlist = HibernateTemplateEx.getInstance()
				.findByHQL(sql);
		
		// 计算并更新减免金额和百分比
		amtToWaive = batchWaiveLogic(waiverlist, amtToWaive);
//		amtToWaive = saveAWoBatchWaiverItem(map, "8", Double.valueOf(wcsCharge), amtToWaive);		
//		amtToWaive = saveAWoBatchWaiverItem(map, "7", Double.valueOf(wcsInterest), amtToWaive);		
//		amtToWaive = saveAWoBatchWaiverItem(map, "6", Double.valueOf(packageCharge), amtToWaive);
//		amtToWaive = saveAWoBatchWaiverItem(map, "5", Double.valueOf(packageInterest), amtToWaive);			
//		amtToWaive = saveAWoBatchWaiverItem(map, "4", Double.valueOf(packagePrincipal), amtToWaive);	
	}
	
	/**
	 * 申请批量减免
	 * @return
	 */
	public Object actBatchWaiverApply() {
		String caseId = request("caseId").stringValue();
		
		String userInfo = request("approver").stringValue();
		String approver = userInfo.substring(0, userInfo.indexOf(":"));
		String appPosition = userInfo.substring(userInfo.indexOf(":")+1, userInfo.length());
		CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		
		final HashMap<String,Object> map = new HashMap<String,Object>();
		map.put("procKey",ProcConstraint.WAIVE_BATCH);		
		
		//判断核销状态
		final String writeOffFlag =  request("writeOffFlag").stringValue();
		if(StringUtils.equals("Y", writeOffFlag)){
			map.put("title","关于["+caseSum.getBusinessPartnerName()+"]核销后批量费用减免的申请");
		}
		else{
			map.put("title","关于["+caseSum.getBusinessPartnerName()+"]批量费用减免的申请");
		}
		
	//	map.put("contractId", caseSum.getContractId());
		map.put("contractNo", caseSum.getContractNo());
		map.put("comment", request("waiveReason").stringValue());
		map.put("chargeCde", request("chargeCde").stringValue());
		map.put("chargeSeq", request("chargeSeq").intValue() < 0 ? null : request("chargeSeq").intValue());
		//map.put("waivePercent", request("waivePercent").stringValue());
		// 建议减免总金额占所选金额的百分比
		map.put("sggstWaivePercent", request("waivePercent").stringValue());
		// 建议减免的总金额
		final Double totalWaiveAmt = request("waiveAmt").doubleValue();
		
		map.put("caseId", caseId);
		map.put("taskId", request("taskId").stringValue());
		//map.put("waiveAmt", request("waiveAmt").stringValue());
		
		map.put("approver", approver);
		map.put("approverPosition", appPosition);
		map.put("currentUser", this.getUserId());
		map.put("rentalId", request("waiveRental").intValue() < 0 ? null : request("waiveRental").intValue());
		map.put("fromDate", request("odiFromdte").dateValue());
		map.put("toDate", request("odiTodte").dateValue());
		map.put("isApprove", "3");
		map.put("proposerPosId", this.getPositionId());
		
		// 保存批量减免申请项
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			@Override
			public Object doInHibernate(Session session) throws HibernateException {
				String procId = ProcessRuntimeService.getInstance().startProcess(map);
				
				map.put("procId", procId);
				
				//判断核销状态				
				if(StringUtils.equals("Y", writeOffFlag)){
					saveWOBatchWaiverItems( map, totalWaiveAmt);
				}
				else{
					saveBatchWaiverItems(map, totalWaiveAmt);
				}
				
				return null;
			}
		});
		
		this.setTransientVar("type", "saved");
		return finish();
	}
//	
//	/**
//	 * 批量减免 复核/审批
//	 * @return
//	 */
//	public Object actPreBatchWaiverApprove() {
//		String procInstId = request("procInstId").stringValue();
//		SQL sql=SQL.begin().sql(" from FeeWaiveoff fw where fw.procInstId=? and fw.waiveAmt>0",procInstId).end();
//		
//		List waiverlist = HibernateTemplateEx.getInstance().findByHQL(sql);	
//		double totalWaiveAmt = 0;
//		for(int i=0;i<waiverlist.size();i++){
//			FeeWaiveoff waiveOffItem = (FeeWaiveoff)waiverlist.get(i);
//			totalWaiveAmt = totalWaiveAmt + waiveOffItem.getWaiveAmt();
//		}
//		if (waiverlist != null && waiverlist.size() > 0) {
//			FeeWaiveoff waiveOff = (FeeWaiveoff) waiverlist.get(0);
//
//			// 合同号，借款人
//			String contractNo = "";
//			String customerName = "";
//		    
//			SQL sqlStr = SQL
//					.begin()
//					.sql("select * from cm_case_sum ccs where ccs.case_id='"
//							+ waiveOff.getCaseId() + "'").end();
//
//			List listStr = JdbcTemplateEx.getInstance().find(sqlStr);
//			if (listStr != null && listStr.size() > 0) {
//				Map mapCase = (Map) listStr.get(0);
//				contractNo = mapCase.get("contract_no") + "";
//				customerName = mapCase.get("business_partner_nme") + "";
//			}
//
//			// 批核人列表
//			WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procInstId);
//			//获取当前级别的最大减免金额
//			NodeDef currNode = ProcessRuntimeService.getInstance().getCurrNode(procInst.getProcDefKey(),procInst.getCurrNodeDefKey());
//			if("Check".equals(currNode.getNodeDefNameEn())){
//				this.setTransientVar("isCheck","Y");
//			}else{
//				this.setTransientVar("isCheck","N");
//			}
//			Double maxWaiveAmt=SMEfeeWaiveOffHandler.getMaxWaiveAmt(waiveOff.getTaskId(), currNode.getNodeDefDesc(), this.getPositionId());
//			if(totalWaiveAmt>maxWaiveAmt){//比较岗位是否超过减免上限
//				//获取上一级是第几级
//				NodeDef nextNode = ProcessRuntimeService.getInstance().getNextNode(procInst.getProcDefKey(),procInst.getCurrNodeDefKey());
//				//获取当前级别的用户
//				if(nextNode!=null){
//					List userList = SMEfeeWaiveOffHandler.approveUsers(waiveOff.getTaskId(), nextNode.getNodeDefDesc());
//					System.out.println("userlist:"+userList);
//					logger.info("userlist:"+userList);
//					this.setTransientVar("userList", userList);
//				}
//				this.setTransientVar("overMaxWaiveAmt","Y");
//			}
//			else{
//				this.setTransientVar("overMaxWaiveAmt","N");
//			}
//
//			this.setTransientVar("contractNo", contractNo);
//			this.setTransientVar("customerName", customerName);
//			
//			// 减免原因和阶段(这两个值各个减免项一样)
//			this.setTransientVar("waiveReason", waiveOff.getWaiveReason());
//			this.setTransientVar("approveStage", waiveOff.getApproveStage());
//			this.setTransientVar("isApprove", waiveOff.getIsApprove());
//			
//			this.setTransientVar("totalWaiveAmt", totalWaiveAmt);
//		}
//		
//		this.setTransientVar("waiverlist", waiverlist);
//		this.setTransientVar("procInstId", procInstId);
//		this.setTransientVar("type", "saved");
//		return finish();
//	}
//	
//	/**
//	 * 批量减免复核/审批 通过
//	 * @return
//	 */
//	public Object actBatchWaiverApprove() {
//		String approveInfo = request("approver").stringValue() == null ? this
//				.getUserId() + ":" + this.getPositionId() : request("approver")
//				.stringValue();
//		final String approver = approveInfo.substring(0,
//				approveInfo.indexOf(":"));
//		final String appPosition = approveInfo.substring(
//				approveInfo.indexOf(":") + 1, approveInfo.length());
//		final String procInstId = request("procInstId").stringValue();
//		final String comments = request("comments").stringValue();
//		final String overMaxWaiveAmt=request("overMaxWaiveAmt").stringValue();
//
//		SQL sql = SQL
//				.begin()
//				.sql(" from FeeWaiveoff fw where fw.procInstId=? and fw.waiveAmt>0",
//						procInstId).end();
//
//		// 各减免项
//		final List waiverlist = HibernateTemplateEx.getInstance()
//				.findByHQL(sql);
//		
//		HibernateTemplateEx.getInstance().runInTransaction(
//				new HibernateRunnable() {
//
//					@Override
//					public Object doInHibernate(Session session)
//							throws HibernateException {
//
//						boolean status = ProcessRuntimeService.getInstance()
//								.approveWaive(procInstId, approver, comments,
//										appPosition,overMaxWaiveAmt);
//
//						
//						for (int i=0; i<waiverlist.size();i++) {
//							FeeWaiveoff waiveOff = (FeeWaiveoff) waiverlist
//									.get(i);
//							// 审批完成
//							if (status) {
//								waiveOff.setApproveDt(DateUtils
//										.getBusinessDate("0001"));
//								waiveOff.setIsApprove("0");// 0通过，1拒绝
//								
//								waiveOff.setWriteoffStatus("1");// 1审批完成
//								waiveOff.setIsSyn("N");
//								waiveOff.setApproveStage("2");
//
//								EntityManager.getInstance().saveOrUpdate(
//										waiveOff);
//								setStatus("Y");
//							} else {
//								waiveOff.setApproveStage("1");
//								EntityManager.getInstance().saveOrUpdate(
//										waiveOff);
//							}
//
//						}
//						return null;
//					}
//				});
//
//		// 判断是否掉接口成功
//		if ("Y".equals(approveStatus)) {
//
//			for (int i = 0; i < waiverlist.size(); i++) {
//
//				FeeWaiveoff waiveOff = (FeeWaiveoff) waiverlist
//						.get(i);
//				
//				// 判断是否核销后
//				if (new Integer("4") > new Integer(waiveOff.getWaiveType())) {
//					String requestNo = null;
//					try {
//						requestNo = SMEfeeWaiveOffHandler.synToCms(waiveOff);
//						if (requestNo == null) {// 同步失败
//							Exceptions.code("错误：同步CMS失败");
//						} else {
//							waiveOff.setRequestNo(new Integer(requestNo));
//							waiveOff.setIsSyn("Y");
//						}
//					} catch (Exception e) {
//						Exceptions.code("错误：同步CMS失败");
//						waiveOff.setSynMsg("同步CMS失败: " + e.toString());
//					}
//				} else {
//					String retStr = SMEfeeWaiveOffHandler.synGl(waiveOff,this.getUserId());
//					if("Y".equals(retStr)){
//						waiveOff.setIsSyn("Y");
//					}else{
//						waiveOff.setSynMsg("金额减免失败");
//					}
//				}
//
//				EntityManager.getInstance().saveOrUpdate(waiveOff);
//			}
//		}
//
//		this.setTransientVar("type", "saved");
//		// 取数据显示页面
//		return actPreBatchWaiverApprove();
//	}
	
//	/**
//	 * 批量减免复核/审批 拒绝
//	 * @return
//	 */
//	public Object actBatchWaiverReject() {
//		final String currUser = this.getUserId();
//		final String procInstId = request("procInstId").stringValue();
//		final String comments = request("comments").stringValue();
//
//		HibernateTemplateEx.getInstance().runInTransaction(
//				new HibernateRunnable() {
//
//					@Override
//					public Object doInHibernate(Session session)
//							throws HibernateException {
//						ProcessRuntimeService.getInstance().reject(procInstId,
//								currUser, comments);
//
//						SQL sql = SQL
//								.begin()
//								.sql(" from FeeWaiveoff fw where fw.procInstId=? and fw.waiveAmt>0",
//										procInstId).end();
//
//						// 各减免项
//						final List waiverlist = HibernateTemplateEx
//								.getInstance().findByHQL(sql);
//
//						for (int i = 0; i < waiverlist.size(); i++) {
//							FeeWaiveoff waiveOff = (FeeWaiveoff) waiverlist
//									.get(i);
//
//							waiveOff.setApproveDt(DateUtils
//									.getBusinessDate("0001"));
//							waiveOff.setIsApprove("1");// 0通过，1拒绝
//							waiveOff.setWriteoffStatus("1");// 1审批完成
//							EntityManager.getInstance().saveOrUpdate(waiveOff);
//						}
//						return null;
//					}
//				});
//
//		// 取数据显示页面
//		return actPreBatchWaiverApprove();
//	}
	
	/**
	 * 查看减免历史
	 * @return
	 */
	public Object actWaiverHistory(){
		String procInstId = request("procInstId").stringValue();
		SQL sql = SQL
				.begin()
				.sql(" from FeeWaiveoff fw where fw.procInstId=?",
						procInstId).end();

		// 当前的一条减免项
		FeeWaiveoff curWaiveroff = (FeeWaiveoff)HibernateTemplateEx
				.getInstance().findOneByHql(sql);
		
		if(curWaiveroff == null){
			return finish();
		}
		
		// 查历史减免项
		sql = SQL
				.begin()
				.sql(" from FeeWaiveoff fw where fw.caseId=? and fw.procInstId=?  and fw.waiveAmt>0 order by fw.createDt desc",curWaiveroff.getCaseId(), curWaiveroff.getProcInstId()).end();
		
		List waiveOffList = HibernateTemplateEx.getInstance().findByHQL(sql);

		setTransientVar("waiveOffList", waiveOffList);
		
	   return finish();
	}
	/**
	 * 预取消减免
	 * 
	 * 
	 */
	public Object actPreWaiveOffCancel(){
		final String procInstId = request("procInstId").stringValue();//获取费用减免ID
		final String caseId = request("caseId").stringValue();
		setTransientVar("procInstId", procInstId);
		setTransientVar("caseId", caseId);
		return finish();
	}
	
	
	/**
	 * 取消减免
	 * @return
	 * 
	 */
	public Object actWaiveOffCancel(){
		final String procInstId = request("procInstId").stringValue();//获取费用减免ID
		final String caseId = request("caseId").stringValue();
		final String cancelReason = request("cancelReason").stringValue();
		final String cancelUser = this.getUserId();
		final Timestamp cancelTime = DateUtils.getSysTimestamp();
		
		SQL sql = SQL
				.begin()
				.sql(" from FeeWaiveoff fw where fw.caseId=? and fw.procInstId=?  and fw.waiveAmt>0  " +
						"and (fw.isSyn !=? or fw.isSyn is null) " +
						"and (fw.cancelStatus !=? or fw.cancelStatus is null) " +
						"order by fw.createDt desc",
						caseId, procInstId,"Y","Y").end();//查询出该条审批 ，没有同步且没有取消申请的减免记录
		
		List waiveOffList = HibernateTemplateEx.getInstance().findByHQL(sql);
		
		if(waiveOffList!=null&&waiveOffList.size()>0){
			for (int i = 0; i < waiveOffList.size(); i++) {

				final FeeWaiveoff feeWaiveoff = (FeeWaiveoff) waiveOffList.get(i);
						
				HibernateTemplateEx.getInstance().runInTransaction(
					new HibernateRunnable() {
						public Object doInHibernate(Session session)
								throws HibernateException {
						feeWaiveoff.setCancelStatus("Y");//费用减免记录表的取消状态为Y
						
						//新增取消申请记录   new
						WaiveOffCancel wc = new WaiveOffCancel();
						wc.setCaseId(caseId);
						wc.setWaiveoffId(feeWaiveoff.getId());
						wc.setProcInstId(procInstId);
						wc.setCancelTime(cancelTime);
						wc.setCancelUser(cancelUser);
						wc.setCancelReason(cancelReason);
						
						HibernateTemplateEx.getInstance().save(wc);
						HibernateTemplateEx.getInstance().save(feeWaiveoff);
						
						return null;
						}
					}
				);
			}
			if(procInstId!=null&&!"".equals(procInstId)){
				WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procInstId);
				if(procInst!=null){
					procInst.setStatus(ProcConstraint.PROC_CANCEL);//申请记录表的取消状态为2
					HibernateTemplateEx.getInstance().save(procInst);
				}
			}
			HibernateTemplateEx.getInstance().flush();
		}
		this.setTransientVar("type", "saved");
		return actWaiveOffList();
	}
	
	/**
	 * 查看取消减免申请信息
	 * @return
	 * 
	 */
	public Object actViewCancel(){
		String waiveoffId = request("waiveoffId").stringValue();//获取费用减免ID
		
		SQL sql = SQL
				.begin()
				.sql(" from WaiveOffCancel wc where wc.waiveoffId=?", waiveoffId).end();
		
		List waiveOffCancelList = HibernateTemplateEx.getInstance().findByHQL(sql);
		WaiveOffCancel waiveOffCancel = null;
		
		if(waiveOffCancelList!=null&&waiveOffCancelList.size()>0){

			waiveOffCancel = (WaiveOffCancel) waiveOffCancelList.get(0);
		}		
		this.setTransientVar("waiveOffCancel", waiveOffCancel);
		return finish();
	}
	/**
	 * 查看费用减免是否已经减免申请，用户在发起减免审批前的判断
	 * @return
	 * */
	public Object actCheckIsCancel(){
		String procInstId = request("procInstId").stringValue();//获取申请ID
		SQL sql = SQL
				.begin()
				.sql(" from WaiveOffCancel wc where wc.procInstId=?", procInstId).end();
		
		List waiveOffCancelList = HibernateTemplateEx.getInstance().findByHQL(sql);
		if(waiveOffCancelList!=null&&waiveOffCancelList.size()>0){
			this.setTransientVar("ajaxString", "Y");
		}
		else{
			this.setTransientVar("ajaxString", "N");
		}
		return finish();
	}
	/**
	 * 查看费用减免是否已经取消或者审批（审批通过或者审批拒绝），用户取消减免前判断是否能够取消
	 * @return
	 * */
	public Object actCheckState(){
		String procInstId = request("procInstId").stringValue();//获取申请ID
		SQL sql = SQL
				.begin()
				.sql(" from WfProcInst wc where wc.procInstId=? and (wc.status ='1' or wc.status ='2' )", procInstId).end();
		
		List waiveOffCancelList = HibernateTemplateEx.getInstance().findByHQL(sql);
		String ajaxString = "N";
		if(waiveOffCancelList!=null&&waiveOffCancelList.size()>0){
			WfProcInst s =(WfProcInst) waiveOffCancelList.get(0);
			//存在流程已经结束或者取消的
			if(s!=null){
				String state = s.getStatus();
				if(ProcConstraint.PROC_FINISHED.equals(state)){
					String instResult = s.getInstResult();
					if(ProcConstraint.APPROVED.equals(instResult)){
						//审批通过但是没同步
						SQL wSql = SQL.begin().sql(" from FeeWaiveoff fw where fw.procInstId= ? and (fw.isSyn is null or  fw.isSyn != 'Y') " ,procInstId).end();
						List waiveoffs =HibernateTemplateEx.getInstance().findByHQL(wSql);
						if(waiveoffs!=null&&waiveoffs.size()>0){
							//审批通过并且存在没有同步的减免
							ajaxString = "N";
						}else{
							ajaxString = "Y";//审批通过并且已经同步
						}
					}else{
						ajaxString = "Y";//审批拒绝
					}
				}else{
					ajaxString = "Y";//取消
				}
			}
		}
		this.setTransientVar("ajaxString",ajaxString);
		return finish();
	}
}
