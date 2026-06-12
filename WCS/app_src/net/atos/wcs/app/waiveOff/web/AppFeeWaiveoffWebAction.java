package net.atos.wcs.app.waiveOff.web;

import com.oreilly.servlet.MultipartRequest;
import net.atos.wcs.app.common.utils.JsonPager;
import net.atos.wcs.app.common.web.AppWebAction;
import net.atos.wcs.contract.web.service.ContractSumHander;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.proc.NodeDef;
import net.atos.wcs.entity.proc.ProcessDef;
import net.atos.wcs.entity.proc.WfProcInst;
import net.atos.wcs.entity.waiveOff.FeeWaiveoff;
import net.atos.wcs.entity.waiveOff.WaiveOffCancel;
import net.atos.wcs.entity.writeoff.Writeoffs;
import net.atos.wcs.proc.ProcConstraint;
import net.atos.wcs.proc.service.ProcessRuntimeService;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.waiveOff.WaiveOffConstant;
import net.atos.wcs.waiveOff.service.FeeWaiveOffHandler;
import org.apache.commons.collections.map.ListOrderedMap;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.hssf.usermodel.*;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import workbench.apps.css.entities.generated.Attachment;
import workbench.apps.css.functions.attachment.service.AttachmentHandler;
import workbench.apps.css.functions.attachment.web.CSSFileUploadRenamePolicy;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.java.util.Coercions;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Message;
import workbench.entities.generated.Position;
import workbench.entities.generated.User;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.message.MessageManager;
import workbench.utils.DateUtils;

import java.io.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.*;

@SuppressWarnings("rawtypes")
public class AppFeeWaiveoffWebAction extends AppWebAction {
	String approveStatus = "";
	private FeeWaiveOffHandler feeWaiveOffHandler;

	public Object actQueryProcessInst(){
		Map<String, Object> result = new HashMap<String, Object>();
		try{
		String currUser = this.getUserId();
		String positionId = this.getPositionId();//因为APP端岗位是在绑定终端的时候就固定死了，不能切换。所以这里把岗位过滤条件去掉
		SQL sql =  SQL.begin().sql("SELECT * FROM WF_PROC_INST WHERE (PROC_DEF_KEY = ? OR PROC_DEF_KEY = ? OR PROC_DEF_KEY = ? OR PROC_DEF_KEY = ? ) AND CURRENT_USER = ? ",ProcConstraint.WAIVEOFF_OVDUE,ProcConstraint.WAIVEOFF_RENT,ProcConstraint.WAIVEOFF_FEE,ProcConstraint.WAIVE_BATCH,currUser)
				.sql(" and status=? order by CONTRACT_NO,APPLY_MAN",ProcConstraint.PROC_ALIVE).end();
		JsonPager pager = pager(sql);
		result.put("pager", pager);
		Map procDefMap = new HashMap();
		procDefMap.put("WAIVE_BATCH","PreBatchWaiverApprove");
		procDefMap.put("WAIVEOFF_FEE","PreFeeApprove");
		procDefMap.put("WAIVEOFF_OVDUE","PreOvdueApprove");
		procDefMap.put("WAIVEOFF_RENT","PreRentApprove");
		result.put("procDefMap", procDefMap);
		result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常："+e.getMessage());
			logger.error("查询异常：+"+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return finish();
	}

	private Map<String, ProcessDef> getInfo(){

		Map<String, ProcessDef> procDefMap = ProcessRuntimeService.getInstance().getProcDefMap();
		return procDefMap;
	}

	public Object actWaiveOffList(){
		Map result = new HashMap();
		try{
			String caseId = request("caseId").stringValue();
			String taskId = request("taskId").stringValue();
			CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
			Long contractId = caseSum.getContractId();
			//判断核销状态，app端只实现未核销的减免
			String writeOffStatus = caseSum.getWriteOffFlag();
			if("Y".equals(writeOffStatus)){
				ListOrderedMap writeOffFee = feeWaiveOffHandler.getWriteOffFee(caseId);
				result.put("writeOffFee",writeOffFee);
			}else{
				Map<String,List> feeResult = feeWaiveOffHandler.getContactFeesInfo(contractId);
				result.put("feeResult",feeResult);
			}

			FeeWaiveOffHandler feeWaiveOffHandler = this.getFeeWaiveOffHandler();

			List waiveOffList = feeWaiveOffHandler.getWaiveOffList(caseId);
			List waiveOffMainList = feeWaiveOffHandler.getWaiveOffMainList(caseId);//获取减免汇总信息
			Map waiveOffHisMap = feeWaiveOffHandler.getWaiveOffHisMap(caseId);
			Map waiveOffHisMainMap = feeWaiveOffHandler.getWaiveOffHisMainMap(caseId);

			result.put("waiveOffList", waiveOffList);
			result.put("waiveOffMainList", waiveOffMainList);//减免汇总信息
			result.put("waiveOffHisMap",waiveOffHisMap);
			result.put("waiveOffHisMainMap",waiveOffHisMainMap);
			result.put("caseId", caseId);
			result.put("taskId", taskId);
			result.put("contractId", contractId);
			result.put("writeOffFlag", writeOffStatus);
			result.put("absFlag", caseSum.getAbsFlag());

			result.put("HWTYPES", feeWaiveOffHandler.getHandleWaiveFee(caseId));//获取已经申请过减免并未审批通过的费用类型
			String crtype = feeWaiveOffHandler.getHandleCurrentDayWaiveFee(caseId, contractId);
			result.put("CRTYPES", crtype);//获取已经申请过减免并未审批通过的费用类型

			//屏蔽【催收案件查询】进入催收减免页面的“批量减免”按钮。【催收案件查询】的taskId为""，【车辆处置】的taskId为null
			if(taskId != null && "".equals(taskId)){
				result.put("notShowButton", "Y");
			}
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常。");
			logger.error("查询异常："+e.getMessage(),e);
			e.printStackTrace();
		}
		paraseJsonDateFormatDefault(result);

		return success();
	}
	
	public Object actPreFeeWaiveOff(){
		Map result = new HashMap();
		try{
			String caseId = request("caseId").stringValue();
			String taskId = request("taskId").stringValue();
			String contractId = request("contractId").stringValue();
			String chargeCde = request("chargeCde").stringValue();
			String chargeSeq = request("chargeSeq").stringValue();
			String isFirstCIF = "";
			//核销前首次减免费用类型为催收工本费无需审核，同步CMS、type 00121
			if("00121".equals(chargeCde)){
				boolean isFirst = feeWaiveOffHandler.isFirstCIF(caseId, chargeCde, "1");
				if(isFirst)
					isFirstCIF = "Y";
			}

			//核销后首次减免类型为催收工本费无需审核不同步CMS
			//String positionId = (String) this.getHttpSession().getAttribute("positionId");
			ListOrderedMap map = feeWaiveOffHandler.getFeeChargeReceivable(contractId, chargeCde, chargeSeq);

			List userList = feeWaiveOffHandler.approveUsers(taskId, WaiveOffConstant.USER_TYPE_CHECK);
			List newUserList = new ArrayList();
			List tempList = null;
			Object[] objs = null;
			for(int i=0; i<userList.size(); i++){
				tempList = new ArrayList();
				objs = (Object[])userList.get(i);
				User user = (User)(objs[0]);
				String positionId = (String)(objs[1]);
				tempList.add(user.getUserId());
				tempList.add(positionId);
				tempList.add(user.getUserNameI18N());
				newUserList.add(tempList);
			}
			result.put("userList", newUserList);
			result.put("caseId",caseId);
			result.put("taskId", taskId);
			result.put("contractId", contractId);
			result.put("chargeFee",map);
			result.put("isFirstCIF", isFirstCIF);
			result.put("noHandlerFlag", feeWaiveOffHandler.checkHavingNoHandler(contractId, chargeCde, chargeSeq));

			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常。");
			logger.error("查询异常："+e.getMessage(),e);
			e.printStackTrace();
		}
		paraseJsonDateFormatDefault(result);

		return success();
	}
	
	public Object actFeeWaiveOffFirst(){
		Map result = new HashMap();
		try{
			final HashMap<String,Object> map = new HashMap<String,Object>();
			final String caseId = request("caseId").stringValue();
			String waiveType = request("waiveType").stringValue();
			String contractId = request("contractId").stringValue();

			ContractSum caseSum = ContractSumHander.getInstance().getContractSumById(contractId);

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

			if(!feeWaiveOffHandler.checkWaiveExsits(map)){
				FeeWaiveoff Waiveoff = feeWaiveOffHandler.saveFeeWaive(map);
				String requestNo = "";
				WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, Waiveoff.getProcInstId());
				String msg = "合同【"+ procInst.getContractNo() +"】的【" + procInst.getTitle() + "】审批结果同步CMS失败！";
				try{
					requestNo = feeWaiveOffHandler.synToCms(Waiveoff);
					if(requestNo == null){//同步失败
						//return finish();
						this.insertMsg(this.getUserId(), msg, procInst.getApplyMan());
						Exceptions.code("错误：同步CMS失败");
						Waiveoff.setIsSyn("N");
						EntityManager.getInstance().saveOrUpdate(Waiveoff);
						result.put("type", "saved");
						return finish();
					}
				}catch (Exception e) {
					this.insertMsg(this.getUserId(), msg, procInst.getApplyMan());
					Exceptions.code("错误：同步CMS失败");
					result.put("type", "saved");
					Waiveoff.setIsSyn("N");
					Waiveoff.setSynMsg("同步CMS失败: " + e.toString());
					EntityManager.getInstance().saveOrUpdate(Waiveoff);
					return finish();
				}
				Waiveoff.setRequestNo(new Integer(requestNo));
				Waiveoff.setIsSyn("Y");
				EntityManager.getInstance().saveOrUpdate(Waiveoff);
				result.put("type", "saved");
			}else{
				result.put("type", "exsits");
			}
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常。");
			logger.error("查询异常："+e.getMessage(),e);
			e.printStackTrace();
		}
		paraseJsonDateFormatDefault(result);

		return success();
	}
	
	public Object actFeeWaiveOffApp(){
		Map result = new HashMap();
		try{
			String caseId = request("caseId").stringValue();
			String contractId = request("contractId").stringValue();

			String waiveType = request("waiveType").stringValue();
			String userInfo = request("approver").stringValue();
			String approver = userInfo.substring(0, userInfo.indexOf(":"));
			String appPosition = userInfo.substring(userInfo.indexOf(":")+1, userInfo.length());
			ContractSum caseSum = ContractSumHander.getInstance().getContractSumById(contractId);

			final HashMap<String,Object> map = new HashMap<String,Object>();
			if("1".equals(waiveType)){
				map.put("procKey",ProcConstraint.WAIVEOFF_FEE);
				map.put("title","关于["+caseSum.getBusinessPartnerName()+"]费用减免的申请");
			}else if("2".equals(waiveType)){
				map.put("procKey",ProcConstraint.WAIVEOFF_OVDUE);
				map.put("title","关于["+caseSum.getBusinessPartnerName()+"]逾期利息减免的申请");
			}else if("3".equals(waiveType)){
				map.put("procKey",ProcConstraint.WAIVEOFF_RENT);
				map.put("title","关于["+caseSum.getBusinessPartnerName()+"]月供利息减免的申请");
			}else if("4".equals(waiveType)){
				map.put("procKey",ProcConstraint.WAIVEOFF_AFTER);
				map.put("title","关于["+caseSum.getBusinessPartnerName()+"]核销后打包本金减免的申请");
			}else if("5".equals(waiveType)){
				map.put("procKey",ProcConstraint.WAIVEOFF_AFTER);
				map.put("title","关于["+caseSum.getBusinessPartnerName()+"]核销后打包利息减免的申请");
			}else if("6".equals(waiveType)){
				map.put("procKey",ProcConstraint.WAIVEOFF_AFTER);
				map.put("title","关于核销后打包费用减免的申请");
			}else if("7".equals(waiveType)){
				map.put("procKey",ProcConstraint.WAIVEOFF_AFTER);
				map.put("title","关于["+caseSum.getBusinessPartnerName()+"]核销后WCS产生利息减免的申请");
			}else if("8".equals(waiveType)){
				map.put("procKey",ProcConstraint.WAIVEOFF_AFTER);
				map.put("title","关于["+caseSum.getBusinessPartnerName()+"]核销后WCS产生费用减免的申请");
			}
			map.put("contractId", caseSum.getContractId());
			map.put("contractNo", caseSum.getContractNo());
			map.put("comment", request("waiveReason").stringValue());
			map.put("chargeCde", request("chargeCde").stringValue());
			map.put("chargeSeq", request("chargeSeq").intValue() < 0 ? null : request("chargeSeq").intValue());
			map.put("waivePercent", request("waivePercent").stringValue());
			map.put("waiveType", waiveType);
			map.put("caseId", caseId);
			map.put("taskId", request("taskId").stringValue());
			map.put("waiveAmt", request("waiveAmt").stringValue());
			map.put("approver", approver);
			map.put("approverPosition", appPosition);
			map.put("currentUser", this.getUserId());
			map.put("rentalId", request("waiveRental").intValue() < 0 ? null : request("waiveRental").intValue());
			map.put("fromDate", request("odiFromdte").dateValue());
			map.put("toDate", request("odiTodte").dateValue());
			map.put("isApprove", "3");
			map.put("proposerPosId", this.getPositionId());
			HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {

				@Override
				public Object doInHibernate(Session session) throws HibernateException {
					String procId = ProcessRuntimeService.getInstance().startProcess(map);
					map.put("procId", procId);
					feeWaiveOffHandler.saveFeeWaive(map);
					return null;
				}
			});
			result.put("type", "saved");
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常。");
			logger.error("查询异常："+e.getMessage(),e);
			e.printStackTrace();
		}
		paraseJsonDateFormatDefault(result);

		return success();
	}
	
	public Object actPreFeeApprove(){
		Map result = new HashMap();
		try{
			String procId = request("procInstId").stringValue();
			FeeWaiveoff waiveOff = feeWaiveOffHandler.getFeeWaiveOff(procId);
			ListOrderedMap map = feeWaiveOffHandler.getFeeChargeReceivable(waiveOff.getContractId(), waiveOff.getChargeCode(), waiveOff.getChargeSeq().toString());

			Double waiveAmt=waiveOff.getWaiveAmt();
			WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procId);
			//获取当前级别的最大减免金额
			NodeDef currNode = ProcessRuntimeService.getInstance().getCurrNode(procInst.getProcDefKey(),procInst.getCurrNodeDefKey());
			if("Check".equals(currNode.getNodeDefNameEn())){
				result.put("isCheck","Y");
			}else{
				result.put("isCheck","N");
			}
			Double maxWaiveAmt=feeWaiveOffHandler.getMaxWaiveAmt(waiveOff.getTaskId(), currNode.getNodeDefDesc(), this.getPositionId());
			if(waiveAmt>maxWaiveAmt){//比较岗位是否超过减免上限
				//获取上一级是第几级
				NodeDef nextNode = ProcessRuntimeService.getInstance().getNextNode(procInst.getProcDefKey(),procInst.getCurrNodeDefKey());
				//获取当前级别的用户
				if(nextNode!=null){
					List userList = feeWaiveOffHandler.approveUsers(waiveOff.getTaskId(), nextNode.getNodeDefDesc());
					List newUserList = new ArrayList();
					List tempList = null;
					Object[] objs = null;
					for(int i=0; i<userList.size(); i++){
						tempList = new ArrayList();
						objs = (Object[])userList.get(i);
						User user = (User)(objs[0]);
						String positionId = (String)(objs[1]);
						tempList.add(user.getUserId());
						tempList.add(positionId);
						tempList.add(user.getUserNameI18N());
						newUserList.add(tempList);
					}
					result.put("userList", newUserList);
				}
				result.put("overMaxWaiveAmt","Y");
			}
			else{
				result.put("overMaxWaiveAmt","N");
			}

			String contractNo = "";
			String contractId = "";
			String customerName = "";
			if(waiveOff!=null){
				ContractSum caseSum = ContractSumHander.getInstance().getContractSumById(waiveOff.getContractId());
				if(caseSum!=null ){
					contractNo=caseSum.getContractNo();
					customerName=caseSum.getBusinessPartnerName();
				}
				contractId =waiveOff.getContractId();
			}

			result.put("contractNo", contractNo);
			result.put("customerName", customerName);
			result.put("contractId", contractId);
			result.put("waiveOff",waiveOff);
			result.put("chargeFee",map);
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常。");
			logger.error("查询异常："+e.getMessage(),e);
			e.printStackTrace();
		}
		paraseJsonDateFormatDefault(result);

		return success();
	}
	
	public Object actPreWaiveInterest(){
		Map result = new HashMap();
		try{
			String taskId = request("taskId").stringValue();
			String caseId = request("caseId").stringValue();
			String contractId = request("contractId").stringValue();
			String rentalId = request("rentalId").stringValue();
			String seq = request("seq").stringValue();

			//String positionId = (String) this.getHttpSession().getAttribute("positionId");
			ListOrderedMap map = feeWaiveOffHandler.getRentalOverAmt(contractId,seq,rentalId);
			//List userList = PositionHandler.getInstance().findUsersByPosition(positionId,this.getUserId());
			List userList = feeWaiveOffHandler.approveUsers(taskId, WaiveOffConstant.USER_TYPE_CHECK);
			List newUserList = new ArrayList();
			List tempList = null;
			Object[] objs = null;
			for(int i=0; i<userList.size(); i++){
				tempList = new ArrayList();
				objs = (Object[])userList.get(i);
				User user = (User)(objs[0]);
				String positionId = (String)(objs[1]);
				tempList.add(user.getUserId());
				tempList.add(positionId);
				tempList.add(user.getUserNameI18N());
				newUserList.add(tempList);
			}

			String contractNo = "";
			String customerName = "";
			if(contractId!=null){
				ContractSum caseSum = ContractSumHander.getInstance().getContractSumById(contractId);
				if(caseSum!=null ){
					contractNo=caseSum.getContractNo();
					customerName=caseSum.getBusinessPartnerName();
				}
			}
			result.put("contractNo", contractNo);
			result.put("customerName", customerName);
			result.put("userList", newUserList);
			result.put("caseId",caseId);
			result.put("taskId",taskId);
			result.put("contractId",contractId);
			result.put("rentalOverAmt",map);
			result.put("noHandFlag", feeWaiveOffHandler.checkNoHandlerInterest(contractId, rentalId, seq));

			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常。");
			logger.error("查询异常："+e.getMessage(),e);
			e.printStackTrace();
		}
		paraseJsonDateFormatDefault(result);

		return success();
	}
	
	public Object actPreOvdueApprove(){
		Map result = new HashMap();
		try{
			String procId = request("procInstId").stringValue();
			FeeWaiveoff waiveOff = feeWaiveOffHandler.getFeeWaiveOff(procId);
			ListOrderedMap map = feeWaiveOffHandler.getRentalOverAmt(waiveOff.getContractId(),waiveOff.getChargeSeq().toString(),waiveOff.getWaiveRental().toString());

			Double waiveAmt=waiveOff.getWaiveAmt();
			WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procId);
			//获取当前级别的最大减免金额
			NodeDef currNode = ProcessRuntimeService.getInstance().getCurrNode(procInst.getProcDefKey(),procInst.getCurrNodeDefKey());
			if("Check".equals(currNode.getNodeDefNameEn())){
				result.put("isCheck","Y");
			}else{
				result.put("isCheck","N");
			}
			Double maxWaiveAmt=feeWaiveOffHandler.getMaxWaiveAmt(waiveOff.getTaskId(), currNode.getNodeDefDesc(), this.getPositionId());
			if(waiveAmt>maxWaiveAmt){//比较岗位是否超过减免上限
				//获取上一级是第几级
				NodeDef nextNode = ProcessRuntimeService.getInstance().getNextNode(procInst.getProcDefKey(),procInst.getCurrNodeDefKey());
				//获取当前级别的用户
				if(nextNode!=null){
					List userList = feeWaiveOffHandler.approveUsers(waiveOff.getTaskId(), nextNode.getNodeDefDesc());
					List newUserList = new ArrayList();
					List tempList = null;
					Object[] objs = null;
					for(int i=0; i<userList.size(); i++){
						tempList = new ArrayList();
						objs = (Object[])userList.get(i);
						User user = (User)(objs[0]);
						String positionId = (String)(objs[1]);
						tempList.add(user.getUserId());
						tempList.add(positionId);
						tempList.add(user.getUserNameI18N());
						newUserList.add(tempList);
					}
					result.put("userList", newUserList);
				}
				result.put("overMaxWaiveAmt","Y");
			}
			else{
				result.put("overMaxWaiveAmt","N");
			}
			String contractNo = "";
			String customerName = "";
			if(waiveOff!=null){
				ContractSum caseSum = ContractSumHander.getInstance().getContractSumById(waiveOff.getContractId());
				if(caseSum!=null ){
					contractNo=caseSum.getContractNo();
					customerName=caseSum.getBusinessPartnerName();
				}
			}
			result.put("contractNo", contractNo);
			result.put("customerName", customerName);

			result.put("rentalOverAmt",map);
			result.put("waiveOff",waiveOff);
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常。");
			logger.error("查询异常："+e.getMessage(),e);
			e.printStackTrace();
		}
		paraseJsonDateFormatDefault(result);

		return success();
	}
	
	
	
	public Object actPreWaiveRentalInst(){
		Map result = new HashMap();
		try{
			String caseId = request("caseId").stringValue();
			String taskId = request("taskId").stringValue();
			String contractId = request("contractId").stringValue();
			String rentalId = request("rentalId").stringValue();

			//String positionId = (String) this.getHttpSession().getAttribute("positionId");
			ListOrderedMap map = feeWaiveOffHandler.getRentalInterest(contractId,rentalId);
			//List userList = PositionHandler.getInstance().findUsersByPosition(positionId,this.getUserId());
			List userList = feeWaiveOffHandler.approveUsers(taskId, WaiveOffConstant.USER_TYPE_CHECK);
			List newUserList = new ArrayList();
			List tempList = null;
			Object[] objs = null;
			for(int i=0; i<userList.size(); i++){
				tempList = new ArrayList();
				objs = (Object[])userList.get(i);
				User user = (User)(objs[0]);
				String positionId = (String)(objs[1]);
				tempList.add(user.getUserId());
				tempList.add(positionId);
				tempList.add(user.getUserNameI18N());
				newUserList.add(tempList);
			}
			result.put("userList", newUserList);
			result.put("caseId",caseId);
			result.put("taskId",taskId);
			result.put("contractId",contractId);

			result.put("rentalInterest",map);
			result.put("noHandFlag",feeWaiveOffHandler.checkNoHandlerRentalInst(contractId, rentalId));

			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常。");
			logger.error("查询异常："+e.getMessage(),e);
			e.printStackTrace();
		}
		paraseJsonDateFormatDefault(result);

		return success();
	}
	
	public Object actPreRentApprove(){
		Map result = new HashMap();
		try{
			String procId = request("procInstId").stringValue();
			FeeWaiveoff waiveOff = feeWaiveOffHandler.getFeeWaiveOff(procId);
			ListOrderedMap map = feeWaiveOffHandler.getRentalInterest(waiveOff.getContractId(),waiveOff.getWaiveRental().toString());

			Double waiveAmt=waiveOff.getWaiveAmt();
			WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procId);
			//获取当前级别的最大减免金额
			NodeDef currNode = ProcessRuntimeService.getInstance().getCurrNode(procInst.getProcDefKey(),procInst.getCurrNodeDefKey());
			if("Check".equals(currNode.getNodeDefNameEn())){
				result.put("isCheck","Y");
			}else{
				result.put("isCheck","N");
			}
			Double maxWaiveAmt=feeWaiveOffHandler.getMaxWaiveAmt(waiveOff.getTaskId(), currNode.getNodeDefDesc(), this.getPositionId());
			if(waiveAmt>maxWaiveAmt){//比较岗位是否超过减免上限
				//获取上一级是第几级
				NodeDef nextNode = ProcessRuntimeService.getInstance().getNextNode(procInst.getProcDefKey(),procInst.getCurrNodeDefKey());
				//获取当前级别的用户
				if(nextNode!=null){
					List userList = feeWaiveOffHandler.approveUsers(waiveOff.getTaskId(), nextNode.getNodeDefDesc());
					List newUserList = new ArrayList();
					List tempList = null;
					Object[] objs = null;
					for(int i=0; i<userList.size(); i++){
						tempList = new ArrayList();
						objs = (Object[])userList.get(i);
						User user = (User)(objs[0]);
						String positionId = (String)(objs[1]);
						tempList.add(user.getUserId());
						tempList.add(positionId);
						tempList.add(user.getUserNameI18N());
						newUserList.add(tempList);
					}
					result.put("userList", newUserList);
				}
				result.put("overMaxWaiveAmt","Y");
			}
			else{
				result.put("overMaxWaiveAmt","N");
			}

			String contractNo = "";
			String customerName = "";
			if(waiveOff!=null){
				ContractSum caseSum = ContractSumHander.getInstance().getContractSumById(waiveOff.getContractId());
				if(caseSum!=null ){
					contractNo=caseSum.getContractNo();
					customerName=caseSum.getBusinessPartnerName();
				}
			}
			result.put("contractNo", waiveOff.getContractId());
			result.put("contractNo", contractNo);
			result.put("customerName", customerName);
			result.put("rentalInterest",map);
			result.put("waiveOff",waiveOff);
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常。");
			logger.error("查询异常："+e.getMessage(),e);
			e.printStackTrace();
		}
		paraseJsonDateFormatDefault(result);

		return success();
	}
	
	public Object actFeeWaiveOffApprove(){
		String approveInfo = request("approver").stringValue() == null ? this.getUserId()+":"+this.getPositionId() : request("approver").stringValue();
		final String approver = approveInfo.substring(0, approveInfo.indexOf(":"));
		final String appPosition = approveInfo.substring(approveInfo.indexOf(":")+1, approveInfo.length());
		final String procInstId = request("procInstId").stringValue();
		final String comments = request("comments").stringValue();
		//final String overdueAmtNet = request("overdueAmtNet").stringValue();
		final Date odiTodte = request("odiTodte").dateValue();
		final Double waiveamt = request("waiveAmt").doubleValue();
		String waiveType = request("waiveType").stringValue();
		final String overMaxWaiveAmt=request("overMaxWaiveAmt").stringValue();//是否超过审批上限
		final String currUser = this.getPositionId();
		
		//boolean status = false;
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			@Override
			public Object doInHibernate(Session session) throws HibernateException {
				FeeWaiveoff waiveOff = feeWaiveOffHandler.getFeeWaiveOff(procInstId);
				boolean status = ProcessRuntimeService.getInstance().approveWaive(procInstId, approver, comments,appPosition,overMaxWaiveAmt,currUser);
				
				//审批完成
				if(status&&waiveOff.getIsApprove().equals("3")){
					waiveOff.setApproveDt(DateUtils.getBusinessDate("0001"));
					waiveOff.setIsApprove("0");//0通过，1拒绝
					//判断是是否核销,核销后不同步cms
					//boolean isWriteOf = feeWaiveOffHandler.checkCaseIsWriteOff(waiveOff.getCaseId());
					//调用cms费用减免接口
					waiveOff.setWriteoffStatus("1");//1审批完成
					waiveOff.setIsSyn("N");
					waiveOff.setApproveStage("2");
					if("2".equals(waiveOff.getWaiveType())){
//						Double waiveAmt = overdueAmtNet == null ? 0 : new Double(overdueAmtNet);
//						DecimalFormat df = new DecimalFormat("0.00");
						waiveOff.setWaiveAmt(waiveamt);
						waiveOff.setOdiTodte(odiTodte);
					}
					EntityManager.getInstance().saveOrUpdate(waiveOff);
					setStatus("Y");
				}else{
					waiveOff.setApproveStage("1");
					EntityManager.getInstance().saveOrUpdate(waiveOff);
				}
				return null;
			}
		});
		
		//判断是否掉接口成功
		if("Y".equals(approveStatus)){
			
			FeeWaiveoff waiveOff = feeWaiveOffHandler.getFeeWaiveOff(procInstId);
			//判断是否核销后
			if(new Integer("4") > new Integer(waiveType)){
				WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procInstId);
				String msg = "合同【"+ procInst.getContractNo() +"】的【" + procInst.getTitle() + "】审批结果同步CMS失败！";
				String requestNo = null;
				try{
					requestNo = feeWaiveOffHandler.synToCms(waiveOff);
					if(requestNo == null){//同步失败
						this.insertMsg(this.getUserId(), msg, procInst.getApplyMan());
						Exceptions.code("错误：同步CMS失败");
					}else{
						waiveOff.setSynSuccessDt(DateUtils.getBusinessDate("0001"));
						waiveOff.setRequestNo(new Integer(requestNo));
						waiveOff.setIsSyn("Y");
					}
				}catch (Exception e) {
					this.insertMsg(this.getUserId(), msg, procInst.getApplyMan());
					Exceptions.code("错误：同步CMS失败");
					waiveOff.setSynMsg("同步CMS失败: " + e.toString());
				}
			}else{
				String retStr=feeWaiveOffHandler.synGl(waiveOff,this.getUserId());
				if("Y".equals(retStr)){
					waiveOff.setIsSyn("Y");
				}else{
					waiveOff.setSynMsg("金额减免失败");
				}
			}
			
			
			EntityManager.getInstance().saveOrUpdate(waiveOff);
		}
		//更新状态
		if("1".equals(waiveType)){
			return actPreFeeApprove();
		}else if("2".equals(waiveType)){
			return actPreOvdueApprove();
		}else if("3".equals(waiveType)){
			return actPreRentApprove();
		}else{
			return actPreAfterApprove();
		}
	}
	
	public Object actFeeWaiveOffReject(){
		final String currUser = this.getUserId();
		final String procInstId = request("procInstId").stringValue();
		final String comments = request("comments").stringValue();
		String waiveType = request("waiveType").stringValue();
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			@Override
			public Object doInHibernate(Session session) throws HibernateException {
				ProcessRuntimeService.getInstance().reject(procInstId, currUser, comments);
				FeeWaiveoff waiveOff = feeWaiveOffHandler.getFeeWaiveOff(procInstId);
				if(waiveOff.getIsApprove().equals("3")){
					waiveOff.setApproveDt(DateUtils.getBusinessDate("0001"));
					waiveOff.setIsApprove("1");//0通过，1拒绝
					waiveOff.setWriteoffStatus("1");//1审批完成
					EntityManager.getInstance().saveOrUpdate(waiveOff);
				}
				return null;
			}
		});
		if("1".equals(waiveType)){
			return actPreFeeApprove();
		}else if("2".equals(waiveType)){
			return actPreOvdueApprove();
		}else if("3".equals(waiveType)){
			return actPreRentApprove();
		}
		return finish();
	}
	
	public Object actPreAfterApply(){
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String contractId = request("contractId").stringValue();
		String typeId = request("typeId").stringValue();
		String amt = request("amt").stringValue();
		//String positionId = this.getPositionId();
		//List userList = PositionHandler.getInstance().findUsersByPosition(positionId,this.getUserId());
		List userList = feeWaiveOffHandler.approveUsers(taskId, WaiveOffConstant.USER_TYPE_CHECK);
		this.setTransientVar("userList", userList);
		setTransientVar("caseId",caseId);
		setTransientVar("taskId",taskId);
		setTransientVar("contractId",contractId);
		setTransientVar("typeId",typeId);
		setTransientVar("amt", amt);
		setTransientVar("noHandFlag",feeWaiveOffHandler.checkNoHandlerWriteOff(caseId, typeId));
		return finish();
	}
	
	public Object actPreAfterApprove(){
		String procId = request("procInstId").stringValue();
		FeeWaiveoff waiveOff = feeWaiveOffHandler.getFeeWaiveOff(procId);
		//List<String> positionList = feeWaiveOffHandler.postionList(waiveOff);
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
		Double maxWaiveAmt=feeWaiveOffHandler.getMaxWaiveAmt(waiveOff.getTaskId(), currNode.getNodeDefDesc(), this.getPositionId());
		if(waiveAmt>maxWaiveAmt){//比较岗位是否超过减免上限
			//获取上一级是第几级
			NodeDef nextNode = ProcessRuntimeService.getInstance().getNextNode(procInst.getProcDefKey(),procInst.getCurrNodeDefKey());
			//获取当前级别的用户
			if(nextNode!=null){
				List userList = feeWaiveOffHandler.approveUsers(waiveOff.getTaskId(), nextNode.getNodeDefDesc());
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
			ContractSum caseSum = ContractSumHander.getInstance().getContractSumById(waiveOff.getContractId());
			if(caseSum!=null ){
				contractNo=caseSum.getContractNo();
				customerName=caseSum.getBusinessPartnerName();
			}
		}
		this.setTransientVar("contractNo", contractNo);
		this.setTransientVar("customerName", customerName);
		this.setTransientVar("contractId", waiveOff.getContractId());
		SQL sqlwf = SQL.begin().sql("select w from Writeoffs w where w.contractId = ?",waiveOff.getContractId()).end();
		List wfList = HibernateTemplateEx.getInstance().findByHQL(sqlwf);
		if(wfList!=null && wfList.size()>0){
			Writeoffs wf =(Writeoffs)wfList.get(0);
			this.setTransientVar("writeoffs", wf);
		}
		setTransientVar("waiveOff",waiveOff);
		return finish();
	}
	
	public Object actSingleSyn(){
		Map result = new HashMap();
		try{
			String id = request("id").stringValue();
			FeeWaiveoff waiveOff = (FeeWaiveoff)HibernateTemplateEx.getInstance().get(FeeWaiveoff.class, id);

			//判断是否核销后
			if(new Integer("4") > new Integer(waiveOff.getWaiveType())){
				String requestNo = null;
				try{
					requestNo = feeWaiveOffHandler.synToCms(waiveOff);
					if(requestNo == null){//同步失败
						Exceptions.code("错误：同步CMS失败");
						result.put("synSuccess", "N");
					}else{
						waiveOff.setRequestNo(new Integer(requestNo));
						waiveOff.setSynSuccessDt(DateUtils.getBusinessDate("0001"));
						waiveOff.setIsSyn("Y");
						result.put("synSuccess", "Y");
					}
				}catch (Exception e) {
					Exceptions.code("错误：同步CMS失败");
					result.put("synSuccess", "N");
					waiveOff.setSynMsg("同步CMS失败: " + e.toString());
					EntityManager.getInstance().saveOrUpdate(waiveOff);
					return finish();
				}
			}else{
				String retStr = feeWaiveOffHandler.synGl(waiveOff,this.getUserId());
				if("Y".equals(retStr)){
					waiveOff.setIsSyn("Y");
					result.put("synSuccess", "Y");
				}else{
					waiveOff.setSynMsg("金额减免失败");
					result.put("synSuccess", "N");
				}
			}
			EntityManager.getInstance().saveOrUpdate(waiveOff);

			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常。");
			logger.error("查询异常："+e.getMessage(),e);
			e.printStackTrace();
		}
		paraseJsonDateFormatDefault(result);

		return success();
	}
	
	public Object actAfterApply(){
		
		return finish();
	}
	
	public void setStatus(String status){
		approveStatus = "";
		approveStatus = status;
	}
	
	public FeeWaiveOffHandler getFeeWaiveOffHandler() {
		return feeWaiveOffHandler;
	}

	public void setFeeWaiveOffHandler(FeeWaiveOffHandler feeWaiveOffHandler) {
		this.feeWaiveOffHandler = feeWaiveOffHandler;
	}
	
	/**
	 * 准备申请批量减免
	 * @return
	 */
	public Object actPreBatchWaiver() {

		Map result = new HashMap();
		try{
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		
		List userList = feeWaiveOffHandler.approveUsers(taskId,
				WaiveOffConstant.USER_TYPE_CHECK);
		List newUserList = new ArrayList();
		List tempList = null;
		Object[] objs = null;
		for(int i=0; i<userList.size(); i++){
			tempList = new ArrayList();
			objs = (Object[])userList.get(i);
			User user = (User)(objs[0]);
			String positionId = (String)(objs[1]);
			tempList.add(user.getUserId());
			tempList.add(positionId);
			tempList.add(user.getUserNameI18N());
			newUserList.add(tempList);
		}

		CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);

		// 选中的费用减免项
		String paraChargeToWaive = request("paraChargeToWaive").stringValue();
		String paraOdIntToWaive = request("paraOdIntToWaive").stringValue();
		String paraMIntToWaive = request("paraMIntToWaive").stringValue();

		// 选中的总减免金额
		String totalSelAmt = request("totalSelAmt").stringValue();

		result.put("paraChargeToWaive", paraChargeToWaive);
		result.put("paraOdIntToWaive", paraOdIntToWaive);
		result.put("paraMIntToWaive", paraMIntToWaive);
		result.put("totalSelAmt", totalSelAmt);

		result.put("contractNo", caseSum.getContractNo());
		result.put("customerName", caseSum.getBusinessPartnerName());
		result.put("userList", newUserList);
		result.put("caseId", caseId);
		result.put("taskId", taskId);
		result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常。");
			logger.error("查询异常："+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);

		return success();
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
				String t1  = stParams.nextToken();
				String t2 = stParams.nextToken();
				String t3 = stParams.nextToken();
						
				chargeAmt = String.valueOf(new Double(chargeAmt).doubleValue() -  new Double(t1).doubleValue()  - new Double(t2).doubleValue() - new Double(t3).doubleValue());
				
				map.put("amtWhenWaive", chargeAmt);
				map.put("chargeCde", chargeCde);
				map.put("chargeSeq", new Integer(chargeSeq));
				map.put("waiveType", "1");
				
				feeWaiveOffHandler.saveFeeWaive(map);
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
					logger.error("逾期利息减免,开始和结束时间转换有问题，请确认!!!!!!");
				}
				
				feeWaiveOffHandler.saveFeeWaive(map);
			}
		}
		
		// 保存月供利息减免项
		if(StringUtils.isNotBlank(paraMIntToWaive)){
			stParams = new StringTokenizer(paraMIntToWaive, delimit);
			map.remove("chargeSeq");
			while(stParams.hasMoreTokens()){
				String interestAmt = stParams.nextToken();
				String rentalId = stParams.nextToken();
				
				map.put("amtWhenWaive", interestAmt);
				map.put("rentalId", new Integer(rentalId));
				map.put("waiveType", "3");
				
				feeWaiveOffHandler.saveFeeWaive(map);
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
	
	/**
	 * 保存核销后批量费用减免中的某一项
	 * @param map  存储一些字段的值
	 * @param waiveType  减免类型: 4, 5, 6, 7,8
	 * @param amtWhenWaive  执行减免时该费用的值
	 * @param paraAmtToWaive  要减免的金额
	 * @return
	 */
	private double saveAWoBatchWaiverItem(final HashMap<String,Object> map, String waiveType, double amtWhenWaive, double paraAmtToWaive){
        double amtToWaive = paraAmtToWaive;
		
		if(amtWhenWaive>0){
			map.put("amtWhenWaive", amtWhenWaive);
			map.put("waiveType", waiveType);
			
			
			if(amtToWaive > amtWhenWaive){
				map.put("waiveAmt", amtWhenWaive);
				map.put("waivePercent", "100");
				
				amtToWaive = amtToWaive - amtWhenWaive;
			}
			else{
				map.put("waiveAmt", amtToWaive);
				map.put("waivePercent", new Double(amtToWaive / amtWhenWaive * 100));
				
				amtToWaive = 0;
			}
			
			feeWaiveOffHandler.saveFeeWaive(map);
		}
		
		return amtToWaive;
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
		
		amtToWaive = saveAWoBatchWaiverItem(map, "8", Double.valueOf(wcsCharge), amtToWaive);		
		amtToWaive = saveAWoBatchWaiverItem(map, "7", Double.valueOf(wcsInterest), amtToWaive);		
		amtToWaive = saveAWoBatchWaiverItem(map, "6", Double.valueOf(packageCharge), amtToWaive);
		amtToWaive = saveAWoBatchWaiverItem(map, "5", Double.valueOf(packageInterest), amtToWaive);			
		amtToWaive = saveAWoBatchWaiverItem(map, "4", Double.valueOf(packagePrincipal), amtToWaive);	
	}
	
	/**
	 * 申请批量减免
	 * @return
	 */
	public Object actBatchWaiverApply() {

		Map result = new HashMap();
		try{
			String caseId = request("caseId").stringValue();

			String userInfo = request("approver").stringValue();
			String approver = userInfo.substring(0, userInfo.indexOf(":"));
			String appPosition = userInfo.substring(userInfo.indexOf(":")+1, userInfo.length());
			CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);

			final HashMap<String,Object> map = new HashMap<String,Object>();
			map.put("procKey",ProcConstraint.WAIVE_BATCH);

			//判断核销状态
			final String writeOffStatus = caseSum.getWriteOffFlag();
			if(StringUtils.equals("Y", writeOffStatus)){
				map.put("title","关于["+caseSum.getBusinessPartnerName()+"]核销后批量费用减免的申请");
			}
			else{
				map.put("title","关于["+caseSum.getBusinessPartnerName()+"]批量费用减免的申请");
			}

			map.put("contractId", caseSum.getContractId());
			map.put("contractNo", caseSum.getContractNo());
			map.put("comment", request("waiveReason").stringValue());
				map.put("chargeCde", request("chargeCde").stringValue());
				map.put("chargeSeq", request("chargeSeq").intValue() < 0 ? null : request("chargeSeq").intValue());
			// 建议减免总金额占所选金额的百分比
			map.put("sggstWaivePercent", request("waivePercent").stringValue());
			// 建议减免的总金额
			final Double totalWaiveAmt = request("waiveAmt").doubleValue();

			map.put("caseId", caseId);
			map.put("taskId", request("taskId").stringValue());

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
					if(StringUtils.equals("Y", writeOffStatus)){
						saveWOBatchWaiverItems( map, totalWaiveAmt);
					}
					else{
						saveBatchWaiverItems(map, totalWaiveAmt);
					}

					return null;
				}
			});

			result.put("type", "saved");
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常。");
			logger.error("查询异常："+e.getMessage(),e);
			e.printStackTrace();
		}
		paraseJsonDateFormatDefault(result);

		return success();
	}
	
	/**
	 * 单合同 -- 批量减免 复核/审批
	 * @return
	 */
	public Object actPreBatchWaiverApprove() {

		Map result = new HashMap();
		try{
			String procInstId = request("procInstId").stringValue();
			SQL sql=SQL.begin().sql("select fw ,s.contractNo from FeeWaiveoff fw,ContractSum s where s.contractId= fw.contractId and fw.procInstId=? and fw.waiveAmt>0",procInstId).end();

			List waiverlist = HibernateTemplateEx.getInstance().findByHQL(sql);
			double totalWaiveAmt = 0;
			for(int i=0;i<waiverlist.size();i++){
				Object[] o  = (Object[]) waiverlist.get(i);
				FeeWaiveoff waiveOffItem = (FeeWaiveoff)o[0];
				totalWaiveAmt = totalWaiveAmt + waiveOffItem.getWaiveAmt();
			}
			if (waiverlist != null && waiverlist.size() > 0) {
				Object[] o  = (Object[]) waiverlist.get(0);
				FeeWaiveoff waiveOff = (FeeWaiveoff)o[0];
				//FeeWaiveoff waiveOff = (FeeWaiveoff) waiverlist.get(0);
				// 合同号，借款人
				//String contractNo = "";
				String customerName = "";

				SQL sqlStr = SQL
						.begin()
						.sql("select * from cm_case_sum ccs where ccs.case_id='"
								+ waiveOff.getCaseId() + "'").end();

				List listStr = JdbcTemplateEx.getInstance().find(sqlStr);
				if (listStr != null && listStr.size() > 0) {
					Map mapCase = (Map) listStr.get(0);
				//	contractNo = mapCase.get("contract_no") + "";
					customerName = mapCase.get("business_partner_nme") + "";
				}

				// 批核人列表
				WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procInstId);
				//获取当前级别的最大减免金额
				NodeDef currNode = ProcessRuntimeService.getInstance().getCurrNode(procInst.getProcDefKey(),procInst.getCurrNodeDefKey());
				if("Check".equals(currNode.getNodeDefNameEn())){
					result.put("isCheck","Y");
				}else{
					result.put("isCheck","N");
				}
				Double maxWaiveAmt=feeWaiveOffHandler.getMaxWaiveAmt(waiveOff.getTaskId(), currNode.getNodeDefDesc(), this.getPositionId());
				if(totalWaiveAmt>maxWaiveAmt){//比较岗位是否超过减免上限,批量导入的减免审批不涉及下一轮
					//获取上一级是第几级
					NodeDef nextNode = ProcessRuntimeService.getInstance().getNextNode(procInst.getProcDefKey(),procInst.getCurrNodeDefKey());
					//获取当前级别的用户
					if(nextNode!=null){
						List userList = feeWaiveOffHandler.approveUsers(waiveOff.getTaskId(), nextNode.getNodeDefDesc());
						List newUserList = new ArrayList();
						List tempList = null;
						Object[] objs = null;
						for(int i=0; i<userList.size(); i++){
							tempList = new ArrayList();
							objs = (Object[])userList.get(i);
							User user = (User)(objs[0]);
							String positionId = (String)(objs[1]);
							tempList.add(user.getUserId());
							tempList.add(positionId);
							tempList.add(user.getUserNameI18N());
							newUserList.add(tempList);
						}
						result.put("userList", newUserList);
					}
					result.put("overMaxWaiveAmt","Y");
				}
				else{
					result.put("overMaxWaiveAmt","N");
				}

				//this.setTransientVar("contractNo", contractNo);
				result.put("customerName", customerName);

				// 减免原因和阶段(这两个值各个减免项一样)
				result.put("waiveReason", waiveOff.getWaiveReason());
				result.put("approveStage", waiveOff.getApproveStage());
				result.put("isApprove", waiveOff.getIsApprove());

				result.put("totalWaiveAmt", totalWaiveAmt);
			}

			result.put("waiverlist", waiverlist);
			result.put("procInstId", procInstId);
			result.put("type", "saved");
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常。");
			logger.error("查询异常："+e.getMessage(),e);
			e.printStackTrace();
		}
		paraseJsonDateFormatDefault(result);

		return success();
	}
	
	/**
	 * 单合同 -- 批量减免复核/审批 -- 通过
	 * @return
	 */
	public Object actBatchWaiverApprove() {
		String approveInfo = request("approver").stringValue() == null ? this
				.getUserId() + ":" + this.getPositionId() : request("approver")
				.stringValue();
		final String approver = approveInfo.substring(0,
				approveInfo.indexOf(":"));
		final String appPosition = approveInfo.substring(
				approveInfo.indexOf(":") + 1, approveInfo.length());
		final String procInstId = request("procInstId").stringValue();
		final String comments = request("comments").stringValue();
		final String overMaxWaiveAmt=request("overMaxWaiveAmt").stringValue();
		final String currUser = this.getUserId();

		SQL sql = SQL
				.begin()
				.sql(" from FeeWaiveoff fw where fw.procInstId=? and fw.waiveAmt>0",
						procInstId).end();

		// 各减免项
		final List waiverlist = HibernateTemplateEx.getInstance()
				.findByHQL(sql);

		this.doApprove(approver, appPosition, procInstId, comments, overMaxWaiveAmt, waiverlist, currUser);

		this.setTransientVar("type", "saved");
		// 取数据显示页面
		return actPreBatchWaiverApprove();
	}

	private void doApprove(final String approver, final String appPosition, final String procInstId, final String comments, final String overMaxWaiveAmt, final List waiverlist, final String currUser) {
		HibernateTemplateEx.getInstance().runInTransaction(
				new HibernateRunnable() {

					@Override
					public Object doInHibernate(Session session)
							throws HibernateException {

						boolean status = ProcessRuntimeService.getInstance()
								.approveWaive(procInstId, approver, comments,
										appPosition,overMaxWaiveAmt, currUser);


						for (int i=0; i<waiverlist.size();i++) {
							FeeWaiveoff waiveOff = (FeeWaiveoff) waiverlist
									.get(i);
							// 审批完成
							if (status&&waiveOff.getIsApprove().equals("3")) {
								waiveOff.setApproveDt(DateUtils
										.getBusinessDate("0001"));
								waiveOff.setIsApprove("0");// 0通过，1拒绝

								waiveOff.setWriteoffStatus("1");// 1审批完成
								waiveOff.setIsSyn("N");
								waiveOff.setApproveStage("2");

								EntityManager.getInstance().saveOrUpdate(
										waiveOff);
								setStatus("Y");
							} else {
								waiveOff.setApproveStage("1");
								EntityManager.getInstance().saveOrUpdate(
										waiveOff);
							}

						}
						return null;
					}
				});

		// 判断是否掉接口成功
		if ("Y".equals(approveStatus)) {
			boolean hasInsertMsg = false;
			for (int i = 0; i < waiverlist.size(); i++) {

				FeeWaiveoff waiveOff = (FeeWaiveoff) waiverlist.get(i);

				// 判断是否核销后
				if (new Integer("4") > new Integer(waiveOff.getWaiveType())) {
					WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, waiveOff.getProcInstId());
					String msg = "合同【"+ procInst.getContractNo() +"】的【" + procInst.getTitle() + "】审批结果同步CMS失败！";
					String requestNo = null;
					try {
						requestNo = feeWaiveOffHandler.synToCms(waiveOff);
						if (requestNo == null) {// 同步失败
							this.insertMsg(this.getUserId(), msg, procInst.getApplyMan());
							Exceptions.code("错误：同步CMS失败");
						} else {
							waiveOff.setRequestNo(new Integer(requestNo));
							waiveOff.setIsSyn("Y");
						}
					} catch (Exception e) {
						this.insertMsg(this.getUserId(), msg, procInst.getApplyMan());
						Exceptions.code("错误：同步CMS失败");
						waiveOff.setSynMsg("同步CMS失败: " + e.toString());
					}
				} else {
					String retStr = feeWaiveOffHandler.synGl(waiveOff,this.getUserId());
					if("Y".equals(retStr)){
						waiveOff.setIsSyn("Y");
					}else{
						waiveOff.setSynMsg("金额减免失败");
					}
				}

				EntityManager.getInstance().saveOrUpdate(waiveOff);
			}
		}
	}

	/**
	 * 单合同 -- 批量减免复核/审批 -- 拒绝
	 * @return
	 */
	public Object actBatchWaiverReject() {
		final String currUser = this.getUserId();
		final String procInstId = request("procInstId").stringValue();
		final String comments = request("comments").stringValue();

		this.doReject(currUser, procInstId, comments);

		// 取数据显示页面
		return actPreBatchWaiverApprove();
	}

	private void doReject(final String currUser, final String procInstId, final String comments) {
		HibernateTemplateEx.getInstance().runInTransaction(
				new HibernateRunnable() {

					@Override
					public Object doInHibernate(Session session)
							throws HibernateException {
						ProcessRuntimeService.getInstance().reject(procInstId,
								currUser, comments);

						SQL sql = SQL
								.begin()
								.sql(" from FeeWaiveoff fw where fw.procInstId=? and fw.waiveAmt>0",
										procInstId).end();

						// 各减免项
						final List waiverlist = HibernateTemplateEx
								.getInstance().findByHQL(sql);

						for (int i = 0; i < waiverlist.size(); i++) {
							FeeWaiveoff waiveOff = (FeeWaiveoff) waiverlist
									.get(i);

							if(waiveOff.getIsApprove().equals("3")){
								waiveOff.setApproveDt(DateUtils
										.getBusinessDate("0001"));
								waiveOff.setIsApprove("1");// 0通过，1拒绝
								waiveOff.setWriteoffStatus("1");// 1审批完成
								EntityManager.getInstance().saveOrUpdate(waiveOff);
							}
						}
						return null;
					}
				});
	}

	/**
	 * 查看减免历史
	 * @return
	 */
	public Object actWaiverHistory(){
		Map result = new HashMap();
		try{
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

			result.put("waiveOffList", waiveOffList);

			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常。");
			logger.error("查询异常："+e.getMessage(),e);
			e.printStackTrace();
		}
		paraseJsonDateFormatDefault(result);

		return success();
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
		Map result = new HashMap();
		try{
			final String procInstId = request("procInstId").stringValue();//获取费用减免ID
			final String caseId = request("caseId").stringValue();
			final String cancelReason = request("cancelReason").stringValue();
			final String cancelUser = this.getUserId();
			final Timestamp cancelTime = DateUtils.getSysTimestamp();

			SqlBuilder sql = SQL
					.begin()
					.sql(" from FeeWaiveoff fw where fw.caseId=?  and fw.waiveAmt>0  " ,caseId);//查询出该条审批 ，没有同步且没有取消申请的减免记录
			if(workbench.utils.StringUtils.isNullOrEmpty(procInstId)){
				sql.sql(" and fw.procInstId is null ");
			}else{
				sql.sql(" and fw.procInstId=? ",procInstId);
			}
			sql.sql(" and (fw.isSyn !=? or fw.isSyn is null) and (fw.cancelStatus !=? or fw.cancelStatus is null) order by fw.createDt desc","Y","Y");
			List waiveOffList = HibernateTemplateEx.getInstance().findByHQL(sql.end());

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

			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常。");
			logger.error("查询异常："+e.getMessage(),e);
			e.printStackTrace();
		}
		paraseJsonDateFormatDefault(result);

		return success();
	}
	
	/**
	 * 查看取消减免申请信息
	 * @return
	 * 
	 */
	public Object actViewCancel(){
		Map result = new HashMap();
		try{
			String waiveoffId = request("waiveoffId").stringValue();//获取费用减免ID

			SQL sql = SQL
					.begin()
					.sql(" from WaiveOffCancel wc where wc.waiveoffId=?", waiveoffId).end();

			List waiveOffCancelList = HibernateTemplateEx.getInstance().findByHQL(sql);
			WaiveOffCancel waiveOffCancel = null;

			if(waiveOffCancelList!=null&&waiveOffCancelList.size()>0){

				waiveOffCancel = (WaiveOffCancel) waiveOffCancelList.get(0);
			}
			result.put("waiveOffCancel", waiveOffCancel);
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常。");
			logger.error("查询异常："+e.getMessage(),e);
			e.printStackTrace();
		}
		paraseJsonDateFormatDefault(result);

		return success();
	}
	/**
	 * 查看费用减免是否已经取消申请，用户在发起减免审批前的判断
	 * @return
	 * */
	public Object actCheckIsCancel(){
		Map result = new HashMap();
		try{
			String procInstId = request("procInstId").stringValue();//获取申请ID
			SQL sql = SQL
					.begin()
					.sql(" from WaiveOffCancel wc where wc.procInstId=?", procInstId).end();

			List waiveOffCancelList = HibernateTemplateEx.getInstance().findByHQL(sql);
			if(waiveOffCancelList!=null&&waiveOffCancelList.size()>0){
				result.put("isCancel", "Y");
			}
			else{
				result.put("isCancel", "N");
			}
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常。");
			logger.error("查询异常："+e.getMessage(),e);
			e.printStackTrace();
		}
		paraseJsonDateFormatDefault(result);

		return success();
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

	private void insertMsg(String senderId,String msg, String receiverId){
		try{
			User user = (User) EntityManager.get(User.class, senderId);//发送人
			Message m = new Message();
			m.setMessageTitle("费用减免审批同步结果");
			m.setSender(user);
			m.setMessageBody(msg);
			m.setCreateTime(DateUtils.getSysTimestamp());
			Set<String> uniqueReceiverIds = new HashSet<String>();
			uniqueReceiverIds.add(receiverId);
			MessageManager.getInstance().insertMessage(senderId, uniqueReceiverIds,m);
		}catch(Exception e){
			logger.info("移动距离--站内消息失败",e);
		}
	}
}
