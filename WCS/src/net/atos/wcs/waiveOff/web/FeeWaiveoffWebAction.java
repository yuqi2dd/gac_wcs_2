package net.atos.wcs.waiveOff.web;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;

import org.apache.commons.collections.map.ListOrderedMap;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRichTextString;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import com.oreilly.servlet.MultipartRequest;

import net.atos.wcs.contract.web.service.ContractSumHander;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.proc.NodeDef;
import net.atos.wcs.entity.proc.WfProcInst;
import net.atos.wcs.entity.waiveOff.FeeWaiveoff;
import net.atos.wcs.entity.waiveOff.WaiveOffCancel;
import net.atos.wcs.entity.writeoff.Writeoffs;
import net.atos.wcs.proc.ProcConstraint;
import net.atos.wcs.proc.service.ProcessRuntimeService;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.waiveOff.WaiveOffConstant;
import net.atos.wcs.waiveOff.service.FeeWaiveOffHandler;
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
import workbench.entities.generated.Position;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

@SuppressWarnings("rawtypes")
public class FeeWaiveoffWebAction extends DaoWebAction {
	String approveStatus = "";
	private FeeWaiveOffHandler feeWaiveOffHandler;

	public Object actWaiveOffList() {
		String caseId = request("caseId").stringValue();
		String taskId = request("taskId").stringValue();
		String isview = request("isCaseView").stringValue();
		String positionId = this.getPositionId();
		Position position = (Position) EntityManager.get(Position.class, positionId);
		CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		Long contractId = caseSum.getContractId();
		// 判断核销状态
		String writeOffStatus = caseSum.getWriteOffFlag();
		if ("Y".equals(writeOffStatus)) {
			ListOrderedMap writeOffFee = feeWaiveOffHandler.getWriteOffFee(caseId);
			setTransientVar("writeOffFee", writeOffFee);
		} else {
			Map<String, List> feeResult = feeWaiveOffHandler.getContactFeesInfo(contractId);
			setTransientVar("feeResult", feeResult);
		}

		FeeWaiveOffHandler feeWaiveOffHandler = this.getFeeWaiveOffHandler();

		List waiveOffList = feeWaiveOffHandler.getWaiveOffList(caseId);
		List waiveOffMainList = feeWaiveOffHandler.getWaiveOffMainList(caseId);// 获取减免汇总信息
		Map waiveOffHisMap = feeWaiveOffHandler.getWaiveOffHisMap(caseId);
		Map waiveOffHisMainMap = feeWaiveOffHandler.getWaiveOffHisMainMap(caseId);
		// 设置外部人员不能执行减免操作
		if (taskId != null && !"".equals(taskId)) {
			String category = feeWaiveOffHandler.getTaskCategory(taskId);
			if (TaskConstant.CASE_TYPE_OUTSRC.equals(category) && "Y".equals(position.getIsOutsource())) {
				isview = "Y";
			} else if (TaskConstant.CASE_TYPE_LITIG.equals(category) && "Y".equals(position.getIsOutsource())) {
				isview = "Y";
			} else if (TaskConstant.CASE_TYPE_WRITE.equals(category)) {
				isview = "Y";
			}
		}
		// LITIG_COLL
		// OUTSR_COLL
		// PRE-WRTOFF
		setTransientVar("waiveOffList", waiveOffList);
		setTransientVar("waiveOffMainList", waiveOffMainList);// 减免汇总信息
		setTransientVar("waiveOffHisMap", waiveOffHisMap);
		setTransientVar("waiveOffHisMainMap", waiveOffHisMainMap);
		setTransientVar("caseId", caseId);
		setTransientVar("taskId", taskId);
		setTransientVar("contractId", contractId);
		setTransientVar("writeOffFlag", writeOffStatus);
		setTransientVar("isCaseView", isview);
		setTransientVar("absFlag", caseSum.getAbsFlag());

		setTransientVar("HWTYPES", feeWaiveOffHandler.getHandleWaiveFee(caseId));// 获取已经申请过减免并未审批通过的费用类型
		String crtype = feeWaiveOffHandler.getHandleCurrentDayWaiveFee(caseId, contractId);
		setTransientVar("CRTYPES", crtype);// 获取已经申请过减免并未审批通过的费用类型

		// 屏蔽【催收案件查询】进入催收减免页面的“批量减免”按钮。【催收案件查询】的taskId为""，【车辆处置】的taskId为null
		if (taskId != null && "".equals(taskId)) {
			setTransientVar("notShowButton", "Y");
		}

		return finish();
	}

	public Object actPreFeeWaiveOff() {
		String caseId = request("caseId").stringValue();
		String taskId = request("taskId").stringValue();
		String contractId = request("contractId").stringValue();
		String chargeCde = request("chargeCde").stringValue();
		String chargeSeq = request("chargeSeq").stringValue();
		String isFirstCIF = "";
		// 核销前首次减免费用类型为催收工本费无需审核，同步CMS、type 00121
		if ("00121".equals(chargeCde)) {
			boolean isFirst = feeWaiveOffHandler.isFirstCIF(caseId, chargeCde, "1");
			if (isFirst)
				isFirstCIF = "Y";
		}

		// 核销后首次减免类型为催收工本费无需审核不同步CMS
		// String positionId = (String)
		// this.getHttpSession().getAttribute("positionId");
		ListOrderedMap map = feeWaiveOffHandler.getFeeChargeReceivable(contractId, chargeCde, chargeSeq);

		List userList = feeWaiveOffHandler.approveUsers(taskId, WaiveOffConstant.USER_TYPE_CHECK);
		this.setTransientVar("userList", userList);
		setTransientVar("caseId", caseId);
		setTransientVar("taskId", taskId);
		setTransientVar("contractId", contractId);
		setTransientVar("chargeFee", map);
		setTransientVar("isFirstCIF", isFirstCIF);
		setTransientVar("noHandlerFlag", feeWaiveOffHandler.checkHavingNoHandler(contractId, chargeCde, chargeSeq));
		return finish();
	}

	public Object actFeeWaiveOffFirst() {
		final HashMap<String, Object> map = new HashMap<String, Object>();
		final String caseId = request("caseId").stringValue();
		String waiveType = request("waiveType").stringValue();
		String contractId = request("contractId").stringValue();

		ContractSum caseSum = ContractSumHander.getInstance().getContractSumById(contractId);

		// CaseSumNew caseSum =
		// (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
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
		map.put("isApprove", "2");// 无需审批
		map.put("writeOffStatus", "1");
		map.put("approveDt", DateUtils.getBusinessDate("0001"));
		map.put("currentUser", this.getUserId());
		map.put("proposerPosId", this.getPositionId());

		if (!feeWaiveOffHandler.checkWaiveExsits(map)) {

			FeeWaiveoff Waiveoff = feeWaiveOffHandler.saveFeeWaive(map);
			String requestNo = "";
			try {
				requestNo = feeWaiveOffHandler.synToCms(Waiveoff);
				if (requestNo == null) {// 同步失败
					// return finish();
					Exceptions.code("错误：同步CMS失败");
					Waiveoff.setIsSyn("N");
					EntityManager.getInstance().saveOrUpdate(Waiveoff);
					this.setTransientVar("type", "saved");
					return finish();
				}
			} catch (Exception e) {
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

		} else {
			this.setTransientVar("type", "exsits");
		}
		return finish();
	}

	public Object actFeeWaiveOffApp() {
		String caseId = request("caseId").stringValue();
		String contractId = request("contractId").stringValue();

		String waiveType = request("waiveType").stringValue();
		String userInfo = request("approver").stringValue();
		String approver = userInfo.substring(0, userInfo.indexOf(":"));
		String appPosition = userInfo.substring(userInfo.indexOf(":") + 1, userInfo.length());
		// CaseSumNew caseSum =
		// (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		ContractSum caseSum = ContractSumHander.getInstance().getContractSumById(contractId);

		final HashMap<String, Object> map = new HashMap<String, Object>();
		if ("1".equals(waiveType)) {
			map.put("procKey", ProcConstraint.WAIVEOFF_FEE);
			map.put("title", "关于[" + caseSum.getBusinessPartnerName() + "]费用减免的申请");
		} else if ("2".equals(waiveType)) {
			map.put("procKey", ProcConstraint.WAIVEOFF_OVDUE);
			map.put("title", "关于[" + caseSum.getBusinessPartnerName() + "]逾期利息减免的申请");
		} else if ("3".equals(waiveType)) {
			map.put("procKey", ProcConstraint.WAIVEOFF_RENT);
			map.put("title", "关于[" + caseSum.getBusinessPartnerName() + "]月供利息减免的申请");
		} else if ("4".equals(waiveType)) {
			map.put("procKey", ProcConstraint.WAIVEOFF_AFTER);
			map.put("title", "关于[" + caseSum.getBusinessPartnerName() + "]核销后打包本金减免的申请");
		} else if ("5".equals(waiveType)) {
			map.put("procKey", ProcConstraint.WAIVEOFF_AFTER);
			map.put("title", "关于[" + caseSum.getBusinessPartnerName() + "]核销后打包利息减免的申请");
		} else if ("6".equals(waiveType)) {
			map.put("procKey", ProcConstraint.WAIVEOFF_AFTER);
			map.put("title", "关于核销后打包费用减免的申请");
		} else if ("7".equals(waiveType)) {
			map.put("procKey", ProcConstraint.WAIVEOFF_AFTER);
			map.put("title", "关于[" + caseSum.getBusinessPartnerName() + "]核销后WCS产生利息减免的申请");
		} else if ("8".equals(waiveType)) {
			map.put("procKey", ProcConstraint.WAIVEOFF_AFTER);
			map.put("title", "关于[" + caseSum.getBusinessPartnerName() + "]核销后WCS产生费用减免的申请");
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
		this.setTransientVar("type", "saved");
		return finish();
	}

	public Object actPreFeeApprove() {
		String procId = request("procInstId").stringValue();
		FeeWaiveoff waiveOff = feeWaiveOffHandler.getFeeWaiveOff(procId);
		ListOrderedMap map = feeWaiveOffHandler.getFeeChargeReceivable(waiveOff.getContractId(),
				waiveOff.getChargeCode(), waiveOff.getChargeSeq().toString());

		// 调用公共方法处理审批前逻辑
		handleApproveLogic(waiveOff, procId);

		setTransientVar("waiveOff", waiveOff);
		setTransientVar("chargeFee", map);
		return finish();
	}

	public Object actPreWaiveInterest() {
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String contractId = request("contractId").stringValue();
		String rentalId = request("rentalId").stringValue();
		String seq = request("seq").stringValue();

		// String positionId = (String)
		// this.getHttpSession().getAttribute("positionId");
		ListOrderedMap map = feeWaiveOffHandler.getRentalOverAmt(contractId, seq, rentalId);
		// List userList =
		// PositionHandler.getInstance().findUsersByPosition(positionId,this.getUserId());
		List userList = feeWaiveOffHandler.approveUsers(taskId, WaiveOffConstant.USER_TYPE_CHECK);
		String contractNo = "";
		String customerName = "";
		if (contractId != null) {
			ContractSum caseSum = ContractSumHander.getInstance().getContractSumById(contractId);
			if (caseSum != null) {
				contractNo = caseSum.getContractNo();
				customerName = caseSum.getBusinessPartnerName();
			}
		}
		this.setTransientVar("contractNo", contractNo);
		this.setTransientVar("customerName", customerName);
		this.setTransientVar("userList", userList);
		setTransientVar("caseId", caseId);
		setTransientVar("taskId", taskId);
		setTransientVar("contractId", contractId);
		setTransientVar("rentalOverAmt", map);
		setTransientVar("noHandFlag", feeWaiveOffHandler.checkNoHandlerInterest(contractId, rentalId, seq));
		return finish();
	}

	public Object actPreOvdueApprove() {
		String procId = request("procInstId").stringValue();
		FeeWaiveoff waiveOff = feeWaiveOffHandler.getFeeWaiveOff(procId);
		ListOrderedMap map = feeWaiveOffHandler.getRentalOverAmt(waiveOff.getContractId(),
				waiveOff.getChargeSeq().toString(), waiveOff.getWaiveRental().toString());

		// 调用公共方法处理审批前逻辑
		handleApproveLogic(waiveOff, procId);

		setTransientVar("rentalOverAmt", map);
		setTransientVar("waiveOff", waiveOff);
		return finish();
	}

	public Object actPreWaiveRentalInst() {
		String caseId = request("caseId").stringValue();
		String taskId = request("taskId").stringValue();
		String contractId = request("contractId").stringValue();
		String rentalId = request("rentalId").stringValue();

		// String positionId = (String)
		// this.getHttpSession().getAttribute("positionId");
		ListOrderedMap map = feeWaiveOffHandler.getRentalInterest(contractId, rentalId);
		// List userList =
		// PositionHandler.getInstance().findUsersByPosition(positionId,this.getUserId());
		List userList = feeWaiveOffHandler.approveUsers(taskId, WaiveOffConstant.USER_TYPE_CHECK);
		this.setTransientVar("userList", userList);
		setTransientVar("caseId", caseId);
		setTransientVar("taskId", taskId);
		setTransientVar("contractId", contractId);

		setTransientVar("rentalInterest", map);
		setTransientVar("noHandFlag", feeWaiveOffHandler.checkNoHandlerRentalInst(contractId, rentalId));
		return finish();
	}

	public Object actPreRentApprove() {
		String procId = request("procInstId").stringValue();
		FeeWaiveoff waiveOff = feeWaiveOffHandler.getFeeWaiveOff(procId);
		ListOrderedMap map = feeWaiveOffHandler.getRentalInterest(waiveOff.getContractId(),
				waiveOff.getWaiveRental().toString());

		// 调用公共方法处理审批前逻辑
		handleApproveLogic(waiveOff, procId);

		setTransientVar("rentalInterest", map);
		setTransientVar("waiveOff", waiveOff);
		return finish();
	}

	public Object actFeeWaiveOffApprove() {
		String approveInfo = request("approver").stringValue() == null ? this.getUserId() + ":" + this.getPositionId()
				: request("approver").stringValue();
		final String approver = approveInfo.substring(0, approveInfo.indexOf(":"));
		final String appPosition = approveInfo.substring(approveInfo.indexOf(":") + 1, approveInfo.length());
		final String procInstId = request("procInstId").stringValue();
		final String comments = request("comments").stringValue();
		// final String overdueAmtNet = request("overdueAmtNet").stringValue();
		final Date odiTodte = request("odiTodte").dateValue();
		final Double waiveamt = request("waiveAmt").doubleValue();
		String waiveType = request("waiveType").stringValue();
		final String overMaxWaiveAmt = request("overMaxWaiveAmt").stringValue();// 是否超过审批上限
		final String currUser = this.getPositionId();

		// boolean status = false;
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {

			@Override
			public Object doInHibernate(Session session) throws HibernateException {
				FeeWaiveoff waiveOff = feeWaiveOffHandler.getFeeWaiveOff(procInstId);
				boolean status = ProcessRuntimeService.getInstance().approveWaive(procInstId, approver, comments,
						appPosition, overMaxWaiveAmt, currUser);

				// 审批完成
				if (status && waiveOff.getIsApprove().equals("3")) {
					waiveOff.setApproveDt(DateUtils.getBusinessDate("0001"));
					waiveOff.setIsApprove("0");// 0通过，1拒绝
					// 判断是是否核销,核销后不同步cms
					// boolean isWriteOf =
					// feeWaiveOffHandler.checkCaseIsWriteOff(waiveOff.getCaseId());
					// 调用cms费用减免接口
					waiveOff.setWriteoffStatus("1");// 1审批完成
					waiveOff.setIsSyn("N");
					waiveOff.setApproveStage("2");
					if ("2".equals(waiveOff.getWaiveType())) {
						// Double waiveAmt = overdueAmtNet == null ? 0 : new Double(overdueAmtNet);
						// DecimalFormat df = new DecimalFormat("0.00");
						waiveOff.setWaiveAmt(waiveamt);
						waiveOff.setOdiTodte(odiTodte);
					}
					EntityManager.getInstance().saveOrUpdate(waiveOff);
					setStatus("Y");
				} else {
					waiveOff.setApproveStage("1");
					EntityManager.getInstance().saveOrUpdate(waiveOff);
				}
				return null;
			}
		});

		// 判断是否掉接口成功
		if ("Y".equals(approveStatus)) {

			FeeWaiveoff waiveOff = feeWaiveOffHandler.getFeeWaiveOff(procInstId);
			// 判断是否核销后
			if (new Integer("4") > new Integer(waiveType)) {
				String requestNo = null;
				try {
					requestNo = feeWaiveOffHandler.synToCms(waiveOff);
					if (requestNo == null) {// 同步失败
						Exceptions.code("错误：同步CMS失败");
					} else {
						waiveOff.setSynSuccessDt(DateUtils.getBusinessDate("0001"));
						waiveOff.setRequestNo(new Integer(requestNo));
						waiveOff.setIsSyn("Y");
					}
				} catch (Exception e) {
					Exceptions.code("错误：同步CMS失败");
					waiveOff.setSynMsg("同步CMS失败: " + e.toString());
				}
			} else {
				String retStr = feeWaiveOffHandler.synGl(waiveOff, this.getUserId());
				if ("Y".equals(retStr)) {
					waiveOff.setIsSyn("Y");
				} else {
					waiveOff.setSynMsg("金额减免失败");
				}
			}

			EntityManager.getInstance().saveOrUpdate(waiveOff);
		}
		// 更新状态
		if ("1".equals(waiveType)) {
			return actPreFeeApprove();
		} else if ("2".equals(waiveType)) {
			return actPreOvdueApprove();
		} else if ("3".equals(waiveType)) {
			return actPreRentApprove();
		} else {
			return actPreAfterApprove();
		}
	}

	public Object actFeeWaiveOffReject() {
		final String currUser = this.getUserId();
		final String procInstId = request("procInstId").stringValue();
		final String comments = request("comments").stringValue();
		String waiveType = request("waiveType").stringValue();
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {

			@Override
			public Object doInHibernate(Session session) throws HibernateException {
				ProcessRuntimeService.getInstance().reject(procInstId, currUser, comments);
				FeeWaiveoff waiveOff = feeWaiveOffHandler.getFeeWaiveOff(procInstId);
				if (waiveOff.getIsApprove().equals("3")) {
					waiveOff.setApproveDt(DateUtils.getBusinessDate("0001"));
					waiveOff.setIsApprove("1");// 0通过，1拒绝
					waiveOff.setWriteoffStatus("1");// 1审批完成
					EntityManager.getInstance().saveOrUpdate(waiveOff);
				}
				return null;
			}
		});
		if ("1".equals(waiveType)) {
			return actPreFeeApprove();
		} else if ("2".equals(waiveType)) {
			return actPreOvdueApprove();
		} else if ("3".equals(waiveType)) {
			return actPreRentApprove();
		}
		return finish();
	}

	public Object actPreAfterApply() {
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();
		String contractId = request("contractId").stringValue();
		String typeId = request("typeId").stringValue();
		String amt = request("amt").stringValue();
		// String positionId = this.getPositionId();
		// List userList =
		// PositionHandler.getInstance().findUsersByPosition(positionId,this.getUserId());
		List userList = feeWaiveOffHandler.approveUsers(taskId, WaiveOffConstant.USER_TYPE_CHECK);
		this.setTransientVar("userList", userList);
		setTransientVar("caseId", caseId);
		setTransientVar("taskId", taskId);
		setTransientVar("contractId", contractId);
		setTransientVar("typeId", typeId);
		setTransientVar("amt", amt);
		setTransientVar("noHandFlag", feeWaiveOffHandler.checkNoHandlerWriteOff(caseId, typeId));
		return finish();
	}

	public Object actPreAfterApprove() {
		String procId = request("procInstId").stringValue();
		FeeWaiveoff waiveOff = feeWaiveOffHandler.getFeeWaiveOff(procId);

		// 调用公共方法处理审批前逻辑
		handleApproveLogic(waiveOff, procId);

		// 处理核销后的特殊逻辑
		SQL sqlwf = SQL.begin().sql("select w from Writeoffs w where w.contractId = ?", waiveOff.getContractId()).end();
		List wfList = HibernateTemplateEx.getInstance().findByHQL(sqlwf);
		if (wfList != null && wfList.size() > 0) {
			Writeoffs wf = (Writeoffs) wfList.get(0);
			this.setTransientVar("writeoffs", wf);
		}

		setTransientVar("waiveOff", waiveOff);
		return finish();
	}

	public Object actSingleSyn() {
		String id = request("id").stringValue();
		FeeWaiveoff waiveOff = (FeeWaiveoff) HibernateTemplateEx.getInstance().get(FeeWaiveoff.class, id);

		// 判断是否核销后
		if (new Integer("4") > new Integer(waiveOff.getWaiveType())) {
			String requestNo = null;
			try {
				requestNo = feeWaiveOffHandler.synToCms(waiveOff);
				if (requestNo == null) {// 同步失败
					Exceptions.code("错误：同步CMS失败");
					this.setTransientVar("ajaxString", "N");
				} else {
					waiveOff.setRequestNo(new Integer(requestNo));
					waiveOff.setSynSuccessDt(DateUtils.getBusinessDate("0001"));
					waiveOff.setIsSyn("Y");
					this.setTransientVar("ajaxString", "Y");
				}
			} catch (Exception e) {
				Exceptions.code("错误：同步CMS失败");
				this.setTransientVar("ajaxString", "N");
				waiveOff.setSynMsg("同步CMS失败: " + e.toString());
				EntityManager.getInstance().saveOrUpdate(waiveOff);
				return finish();
			}
		} else {
			String retStr = feeWaiveOffHandler.synGl(waiveOff, this.getUserId());
			if ("Y".equals(retStr)) {
				waiveOff.setIsSyn("Y");
				this.setTransientVar("ajaxString", "Y");
			} else {
				waiveOff.setSynMsg("金额减免失败");
				this.setTransientVar("ajaxString", "N");
			}
		}
		EntityManager.getInstance().saveOrUpdate(waiveOff);

		return finish();
	}

	public Object actAfterApply() {

		return finish();
	}

	public void setStatus(String status) {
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
	 * 
	 * @return
	 */
	public Object actPreBatchWaiver() {
		String taskId = request("taskId").stringValue();
		String caseId = request("caseId").stringValue();

		List userList = feeWaiveOffHandler.approveUsers(taskId,
				WaiveOffConstant.USER_TYPE_CHECK);

		CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);

		// 判断核销状态
		String writeOffStatus = caseSum.getWriteOffFlag();
		if (StringUtils.equals("Y", writeOffStatus)) {
			String packagePrincipal = request("packagePrincipal").stringValue();
			String packageInterest = request("packageInterest").stringValue();
			String packageCharge = request("packageCharge").stringValue();
			String wcsInterest = request("wcsInterest").stringValue();
			String wcsCharge = request("wcsCharge").stringValue();

			setTransientVar("packagePrincipal", packagePrincipal);
			setTransientVar("packageInterest", packageInterest);
			setTransientVar("packageCharge", packageCharge);
			setTransientVar("wcsInterest", wcsInterest);
			setTransientVar("wcsCharge", wcsCharge);
			setTransientVar("totalSelAmt", request("totalSelAmts").stringValue());
		} else {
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

		this.setTransientVar("contractNo", caseSum.getContractNo());
		this.setTransientVar("customerName", caseSum.getBusinessPartnerName());
		this.setTransientVar("userList", userList);
		setTransientVar("caseId", caseId);
		setTransientVar("taskId", taskId);

		return finish();
	}

	/**
	 * 根据客户FS描述的核销前批量减免逻辑计算减免金额和百分比
	 */
	private double batchWaiveLogic(List waiverlist, double pAmtToWaive) {
		double amtToWaive = pAmtToWaive;

		if (amtToWaive <= 0) {
			return 0;
		}

		for (int i = 0; i < waiverlist.size(); i++) {
			if (amtToWaive <= 0) {
				break;
			}

			FeeWaiveoff waiveOff = (FeeWaiveoff) waiverlist
					.get(i);

			if (amtToWaive > waiveOff.getAmtWhenWaive()) {
				waiveOff.setWaiveAmt(waiveOff.getAmtWhenWaive());
				waiveOff.setWaivePercent(new Double(100));

				amtToWaive = amtToWaive - waiveOff.getWaiveAmt();
			} else {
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
	private void saveBatchWaiverItems(final HashMap<String, Object> map, double totalWaiveAmt) {
		// 选中的费用减免项
		String paraChargeToWaive = request("paraChargeToWaive").stringValue();
		// 选中的逾期利息减免项
		String paraOdIntToWaive = request("paraOdIntToWaive").stringValue();
		// 选中的月供利息减免项
		String paraMIntToWaive = request("paraMIntToWaive").stringValue();

		StringTokenizer stParams;
		String delimit = "_";

		// 保存费用减免项
		if (StringUtils.isNotBlank(paraChargeToWaive)) {
			stParams = new StringTokenizer(paraChargeToWaive, delimit);

			while (stParams.hasMoreTokens()) {
				String chargeAmt = stParams.nextToken();
				String chargeCde = stParams.nextToken();
				String chargeSeq = stParams.nextToken();
				String t1 = stParams.nextToken();
				String t2 = stParams.nextToken();
				String t3 = stParams.nextToken();

				chargeAmt = String.valueOf(new Double(chargeAmt).doubleValue() - new Double(t1).doubleValue()
						- new Double(t2).doubleValue() - new Double(t3).doubleValue());

				map.put("amtWhenWaive", chargeAmt);
				map.put("chargeCde", chargeCde);
				map.put("chargeSeq", new Integer(chargeSeq));
				map.put("waiveType", "1");

				feeWaiveOffHandler.saveFeeWaive(map);
			}
		}

		// 保存逾期利息减免项
		if (StringUtils.isNotBlank(paraOdIntToWaive)) {
			stParams = new StringTokenizer(paraOdIntToWaive, delimit);

			while (stParams.hasMoreTokens()) {
				String netOverdueAmt = stParams.nextToken();
				String rentalId = stParams.nextToken();
				String rentalOverdueSeq = stParams.nextToken();

				map.put("amtWhenWaive", netOverdueAmt);
				map.put("rentalId", new Integer(rentalId));
				map.put("chargeSeq", new Integer(rentalOverdueSeq));
				map.put("waiveType", "2");

				// 保存开始结束日期
				String fromDate = stParams.nextToken();// 开始时间
				String toDate = stParams.nextToken();// 结束时间
				try {
					map.put("chargeCde", "");// chargeCde空值，逾期利息减免无须chargeCde值

					map.put("fromDate", Coercions.toDate(fromDate, null));
					map.put("toDate", Coercions.toDate(toDate, null));

				} catch (Exception e) {
					logger.error("逾期利息减免,开始和结束时间转换有问题，请确认!!!!!!");
				}

				feeWaiveOffHandler.saveFeeWaive(map);
			}
		}

		// 保存月供利息减免项
		if (StringUtils.isNotBlank(paraMIntToWaive)) {
			stParams = new StringTokenizer(paraMIntToWaive, delimit);
			map.remove("chargeSeq");
			while (stParams.hasMoreTokens()) {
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
		String procInstId = (String) map.get("procId");
		// 费用减免类
		SQL sql = SQL
				.begin()
				.sql(" from FeeWaiveoff fw where fw.procInstId=? and fw.waiveType='1' order by fw.chargeSeq asc",
						procInstId)
				.end();

		List waiverlist = HibernateTemplateEx.getInstance()
				.findByHQL(sql);

		// 计算并更新减免金额和百分比
		amtToWaive = batchWaiveLogic(waiverlist, amtToWaive);

		// 逾期利息类
		sql = SQL
				.begin()
				.sql(" from FeeWaiveoff fw where fw.procInstId=? and fw.waiveType='2' order by fw.waiveRental",
						procInstId)
				.end();

		waiverlist = HibernateTemplateEx.getInstance()
				.findByHQL(sql);

		// 计算并更新减免金额和百分比
		amtToWaive = batchWaiveLogic(waiverlist, amtToWaive);

		// 月供利息类
		sql = SQL
				.begin()
				.sql(" from FeeWaiveoff fw where fw.procInstId=? and fw.waiveType='3' order by fw.waiveRental",
						procInstId)
				.end();

		waiverlist = HibernateTemplateEx.getInstance()
				.findByHQL(sql);

		// 计算并更新减免金额和百分比
		amtToWaive = batchWaiveLogic(waiverlist, amtToWaive);
	}

	/**
	 * 保存核销后批量费用减免中的某一项
	 * 
	 * @param map            存储一些字段的值
	 * @param waiveType      减免类型: 4, 5, 6, 7,8
	 * @param amtWhenWaive   执行减免时该费用的值
	 * @param paraAmtToWaive 要减免的金额
	 * @return
	 */
	private double saveAWoBatchWaiverItem(final HashMap<String, Object> map, String waiveType, double amtWhenWaive,
			double paraAmtToWaive) {
		double amtToWaive = paraAmtToWaive;

		if (amtWhenWaive > 0) {
			map.put("amtWhenWaive", amtWhenWaive);
			map.put("waiveType", waiveType);

			if (amtToWaive > amtWhenWaive) {
				map.put("waiveAmt", amtWhenWaive);
				map.put("waivePercent", "100");

				amtToWaive = amtToWaive - amtWhenWaive;
			} else {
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
	 * 
	 * @param map           存储一些字段的值
	 * @param totalWaiveAmt 总共要减免的费用值
	 */
	private void saveWOBatchWaiverItems(final HashMap<String, Object> map, double totalWaiveAmt) {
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
	 * 
	 * @return
	 */
	public Object actBatchWaiverApply() {
		String caseId = request("caseId").stringValue();

		String userInfo = request("approver").stringValue();
		String approver = userInfo.substring(0, userInfo.indexOf(":"));
		String appPosition = userInfo.substring(userInfo.indexOf(":") + 1, userInfo.length());
		CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);

		final HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("procKey", ProcConstraint.WAIVE_BATCH);

		// 判断核销状态
		final String writeOffStatus = caseSum.getWriteOffFlag();
		if (StringUtils.equals("Y", writeOffStatus)) {
			map.put("title", "关于[" + caseSum.getBusinessPartnerName() + "]核销后批量费用减免的申请");
		} else {
			map.put("title", "关于[" + caseSum.getBusinessPartnerName() + "]批量费用减免的申请");
		}

		map.put("contractId", caseSum.getContractId());
		map.put("contractNo", caseSum.getContractNo());
		map.put("comment", request("waiveReason").stringValue());
		map.put("chargeCde", request("chargeCde").stringValue());
		map.put("chargeSeq", request("chargeSeq").intValue() < 0 ? null : request("chargeSeq").intValue());
		// map.put("waivePercent", request("waivePercent").stringValue());
		// 建议减免总金额占所选金额的百分比
		map.put("sggstWaivePercent", request("waivePercent").stringValue());
		// 建议减免的总金额
		final Double totalWaiveAmt = request("waiveAmt").doubleValue();

		map.put("caseId", caseId);
		map.put("taskId", request("taskId").stringValue());
		// map.put("waiveAmt", request("waiveAmt").stringValue());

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

				// 判断核销状态
				if (StringUtils.equals("Y", writeOffStatus)) {
					saveWOBatchWaiverItems(map, totalWaiveAmt);
				} else {
					saveBatchWaiverItems(map, totalWaiveAmt);
				}

				return null;
			}
		});

		this.setTransientVar("type", "saved");
		return finish();
	}

	/**
	 * 单合同 -- 批量减免 复核/审批
	 * 
	 * @return
	 */
	public Object actPreBatchWaiverApprove() {
		String isImport = request("isImport").stringValue();
		String procInstId = request("procInstId").stringValue();
		SQL sql = SQL.begin().sql(
				"select fw ,s.contractNo from FeeWaiveoff fw,ContractSum s where s.contractId= fw.contractId and fw.procInstId=? and fw.waiveAmt>0",
				procInstId).end();

		List waiverlist = HibernateTemplateEx.getInstance().findByHQL(sql);
		double totalWaiveAmt = 0;
		FeeWaiveoff waiveOff = null;
		if (waiverlist != null && waiverlist.size() > 0) {
			for (int i = 0; i < waiverlist.size(); i++) {
				Object[] o = (Object[]) waiverlist.get(i);
				FeeWaiveoff waiveOffItem = (FeeWaiveoff) o[0];
				totalWaiveAmt = totalWaiveAmt + waiveOffItem.getWaiveAmt();
			}
			Object[] o = (Object[]) waiverlist.get(0);
			waiveOff = (FeeWaiveoff) o[0];

			// 使用带有3个参数的handleApproveLogic方法
			handleApproveLogic(waiveOff, procInstId, totalWaiveAmt);

			// 减免原因和阶段(这两个值各个减免项一样)
			this.setTransientVar("waiveReason", waiveOff.getWaiveReason());
			this.setTransientVar("approveStage", waiveOff.getApproveStage());
			this.setTransientVar("isApprove", waiveOff.getIsApprove());

			this.setTransientVar("totalWaiveAmt", totalWaiveAmt);
		}

		// 如果是批量导入，强制设置overMaxWaiveAmt为N
		if ("Y".equals(isImport)) {
			this.setTransientVar("isImport", "Y");
			this.setTransientVar("overMaxWaiveAmt", "N");
			this.setTransientVar("userList", null);
		}

		this.setTransientVar("waiverlist", waiverlist);
		this.setTransientVar("procInstId", procInstId);
		this.setTransientVar("type", "saved");
		return finish();
	}

	/**
	 * 单合同 -- 批量减免复核/审批 -- 通过
	 * 
	 * @return
	 */
	public Object actBatchWaiverApprove() {
		String approveInfo = request("approver").stringValue() == null ? this
				.getUserId() + ":" + this.getPositionId()
				: request("approver")
						.stringValue();
		final String approver = approveInfo.substring(0,
				approveInfo.indexOf(":"));
		final String appPosition = approveInfo.substring(
				approveInfo.indexOf(":") + 1, approveInfo.length());
		final String procInstId = request("procInstId").stringValue();
		final String comments = request("comments").stringValue();
		final String overMaxWaiveAmt = request("overMaxWaiveAmt").stringValue();
		final String currUser = this.getUserId();

		SQL sql = SQL
				.begin()
				.sql(" from FeeWaiveoff fw where fw.procInstId=? and fw.waiveAmt>0",
						procInstId)
				.end();

		// 各减免项
		final List waiverlist = HibernateTemplateEx.getInstance()
				.findByHQL(sql);

		this.doApprove(approver, appPosition, procInstId, comments, overMaxWaiveAmt, waiverlist, currUser);

		this.setTransientVar("type", "saved");
		// 取数据显示页面
		return actPreBatchWaiverApprove();
	}

	private void doApprove(final String approver, final String appPosition, final String procInstId,
			final String comments, final String overMaxWaiveAmt, final List waiverlist, final String currUser) {
		HibernateTemplateEx.getInstance().runInTransaction(
				new HibernateRunnable() {

					@Override
					public Object doInHibernate(Session session)
							throws HibernateException {

						boolean status = ProcessRuntimeService.getInstance()
								.approveWaive(procInstId, approver, comments,
										appPosition, overMaxWaiveAmt, currUser);

						for (int i = 0; i < waiverlist.size(); i++) {
							FeeWaiveoff waiveOff = (FeeWaiveoff) waiverlist
									.get(i);
							// 审批完成
							if (status && waiveOff.getIsApprove().equals("3")) {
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

			for (int i = 0; i < waiverlist.size(); i++) {

				FeeWaiveoff waiveOff = (FeeWaiveoff) waiverlist
						.get(i);

				// 判断是否核销后
				if (new Integer("4") > new Integer(waiveOff.getWaiveType())) {
					String requestNo = null;
					try {
						requestNo = feeWaiveOffHandler.synToCms(waiveOff);
						if (requestNo == null) {// 同步失败
							Exceptions.code("错误：同步CMS失败");
						} else {
							waiveOff.setRequestNo(new Integer(requestNo));
							waiveOff.setIsSyn("Y");
						}
					} catch (Exception e) {
						Exceptions.code("错误：同步CMS失败");
						waiveOff.setSynMsg("同步CMS失败: " + e.toString());
					}
				} else {
					String retStr = feeWaiveOffHandler.synGl(waiveOff, this.getUserId());
					if ("Y".equals(retStr)) {
						waiveOff.setIsSyn("Y");
					} else {
						waiveOff.setSynMsg("金额减免失败");
					}
				}

				EntityManager.getInstance().saveOrUpdate(waiveOff);
			}
		}
	}

	/**
	 * 单合同 -- 批量减免复核/审批 -- 拒绝
	 * 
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
										procInstId)
								.end();

						// 各减免项
						final List waiverlist = HibernateTemplateEx
								.getInstance().findByHQL(sql);

						for (int i = 0; i < waiverlist.size(); i++) {
							FeeWaiveoff waiveOff = (FeeWaiveoff) waiverlist
									.get(i);

							if (waiveOff.getIsApprove().equals("3")) {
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
	 * 多合同 -- 批量减免复核/审批
	 * 
	 * @return
	 */
	public Object actPreBatchWaiverImportApprove() {
		String[] procInstIdList = request("procInstIdList").stringArrayValue();
		StringBuffer procInstIds = new StringBuffer();
		for (int i = 0; i < procInstIdList.length; i++) {
			if (i == 0) {
				procInstIds.append("'" + procInstIdList[i] + "'");
			} else {
				procInstIds.append(",'" + procInstIdList[i] + "'");
			}
		}
		getHttpSession().setAttribute("appProcInstIds", procInstIds.toString());

		return finish();
	}

	/**
	 * 多合同 -- 查看费用减免是否已经取消申请，用户在发起减免审批前的判断
	 * 
	 * @return
	 */
	public Object actImportCheckIsCancel() {
		String procInstIds = (String) getHttpSession().getAttribute("appProcInstIds");
		SQL sql = SQL
				.begin()
				.sql("SELECT * FROM BD_WAIVEOFF_CANCEL WHERE PROC_INST_ID IN (" + procInstIds + ")").end();

		List waiveOffCancelList = JdbcTemplateEx.getInstance().find(sql);
		if (waiveOffCancelList != null && waiveOffCancelList.size() > 0) {
			this.setTransientVar("ajaxString", "Y");
		} else {
			this.setTransientVar("ajaxString", "N");
		}
		return finish();
	}

	/**
	 * 多合同 -- 批量减免复核/审批 -- 通过
	 * 
	 * @return
	 */
	public Object actBatchWaiverImportApprove() {
		final String approver = this.getUserId();
		final String appPosition = this.getPositionId();
		final String comments = request("comments").stringValue();
		final String overMaxWaiveAmt = "N";
		int approveTotalNum = 0;
		int approveSuccessNum = 0;
		int approveFailNum = 0;

		String procInstIds = (String) getHttpSession().getAttribute("appProcInstIds");
		String[] procInstIdList = procInstIds.split(",");
		approveTotalNum = procInstIdList.length;
		List<Map> detailRsList = new ArrayList<Map>();
		Map detailMap = null;
		for (String tempId : procInstIdList) {
			try {
				detailMap = new HashMap();
				final String procInstId = tempId.replaceAll("'", "");
				SQL sql = SQL
						.begin()
						.sql(" from FeeWaiveoff fw where fw.procInstId=? and fw.waiveAmt>0",
								procInstId)
						.end();

				// 各减免项
				final List waiverlist = HibernateTemplateEx.getInstance()
						.findByHQL(sql);

				this.doApprove(approver, appPosition, procInstId, comments, overMaxWaiveAmt, waiverlist, approver);
				approveSuccessNum++;
			} catch (Exception e) {
				e.printStackTrace();
				approveFailNum++;
			}
		}

		setTransientVar("approveTotalNum", approveTotalNum);
		setTransientVar("approveSuccessNum", approveSuccessNum);
		setTransientVar("approveFailNum", approveFailNum);
		return finish();
	}

	/**
	 * 多合同 -- 批量减免复核/审批 -- 拒绝
	 * 
	 * @return
	 */
	public Object actBatchWaiverImportReject() {
		final String currUser = this.getUserId();
		final String comments = request("comments").stringValue();
		int approveTotalNum = 0;
		int approveSuccessNum = 0;
		int approveFailNum = 0;

		String procInstIds = (String) getHttpSession().getAttribute("appProcInstIds");
		String[] procInstIdList = procInstIds.split(",");
		approveTotalNum = procInstIdList.length;
		for (String tempId : procInstIdList) {
			try {
				final String procInstId = tempId.replaceAll("'", "");

				this.doReject(currUser, procInstId, comments);
				approveSuccessNum++;
			} catch (Exception e) {
				e.printStackTrace();
				approveFailNum++;
			}
		}

		setTransientVar("approveTotalNum", approveTotalNum);
		setTransientVar("approveSuccessNum", approveSuccessNum);
		setTransientVar("approveFailNum", approveFailNum);
		return finish();
	}

	public Object actExportByCondition() {
		String applyMan = request("applyMan").stringValue();
		String createTime = request("createTime").stringValue();

		try {

			SQL resultSql_init = SQL.begin().sql(
					"SELECT PROC_INST_ID,CONTRACT_NO, INST_RESULT, a+b+c+d+e AS TOTAL ,a AS WCS_CHARGE,b AS WCS_INTEREST,c AS PACKAGE_CHARGE,d AS PACKAGE_INTEREST,e AS PACKAGE_PRINCIPAL FROM ")
					.sql("(SELECT PROC_INST_ID,CONTRACT_NO, INST_RESULT,nvl(SUM(WCS_CHARGE),0) a,nvl(SUM(WCS_INTEREST),0) b,nvl(SUM(PACKAGE_CHARGE),0) c,nvl(SUM(PACKAGE_INTEREST),0) d,nvl(SUM(PACKAGE_PRINCIPAL),0) e FROM ")
					.sql("(SELECT w.PROC_INST_ID,w.CONTRACT_NO,w.INST_RESULT,")
					.sql("case when b.WAIVE_TYPE ='8' then b.WAIVE_AMT else null end WCS_CHARGE, ")
					.sql("case when b.WAIVE_TYPE ='7' then b.WAIVE_AMT else null end WCS_INTEREST, ")
					.sql("case when b.WAIVE_TYPE ='6' then b.WAIVE_AMT else null end PACKAGE_CHARGE, ")
					.sql("case when b.WAIVE_TYPE ='5' then b.WAIVE_AMT else null end PACKAGE_INTEREST, ")
					.sql("case when b.WAIVE_TYPE ='4' then b.WAIVE_AMT else null end PACKAGE_PRINCIPAL ")
					.sql("FROM WF_PROC_INST w LEFT JOIN BD_FEE_WAIVEOFF b ON w.PROC_INST_ID = b.PROC_INST_ID WHERE w.CURRENT_USER='SYSTEM' AND w.APPLY_MAN = ? AND TO_CHAR(w.CREATE_DATE ,'yyyy-mm-dd') = ?)",
							applyMan, createTime)
					.sql("GROUP BY PROC_INST_ID,CONTRACT_NO,INST_RESULT)").end();
			List resultList_init = JdbcTemplateEx.getInstance().find(resultSql_init);

			SQL resultSql_syn = SQL.begin().sql(
					"SELECT PROC_INST_ID,CONTRACT_NO, INST_RESULT, a+b+c+d+e AS TOTAL ,a AS WCS_CHARGE,b AS WCS_INTEREST,c AS PACKAGE_CHARGE,d AS PACKAGE_INTEREST,e AS PACKAGE_PRINCIPAL FROM ")
					.sql("(SELECT PROC_INST_ID,CONTRACT_NO, INST_RESULT,nvl(SUM(WCS_CHARGE),0) a,nvl(SUM(WCS_INTEREST),0) b,nvl(SUM(PACKAGE_CHARGE),0) c,nvl(SUM(PACKAGE_INTEREST),0) d,nvl(SUM(PACKAGE_PRINCIPAL),0) e FROM ")
					.sql("(SELECT w.PROC_INST_ID,w.CONTRACT_NO,w.INST_RESULT,")
					.sql("case when b.WAIVE_TYPE ='8' then b.WAIVE_AMT else null end WCS_CHARGE, ")
					.sql("case when b.WAIVE_TYPE ='7' then b.WAIVE_AMT else null end WCS_INTEREST, ")
					.sql("case when b.WAIVE_TYPE ='6' then b.WAIVE_AMT else null end PACKAGE_CHARGE, ")
					.sql("case when b.WAIVE_TYPE ='5' then b.WAIVE_AMT else null end PACKAGE_INTEREST, ")
					.sql("case when b.WAIVE_TYPE ='4' then b.WAIVE_AMT else null end PACKAGE_PRINCIPAL ")
					.sql("FROM WF_PROC_INST w LEFT JOIN BD_FEE_WAIVEOFF b ON w.PROC_INST_ID = b.PROC_INST_ID WHERE w.CURRENT_USER='SYSTEM' AND b.IS_SYN ='Y' AND w.APPLY_MAN = ? AND TO_CHAR(w.CREATE_DATE ,'yyyy-mm-dd') = ?)",
							applyMan, createTime)
					.sql("GROUP BY PROC_INST_ID,CONTRACT_NO,INST_RESULT)").end();
			List resultList_syn = JdbcTemplateEx.getInstance().find(resultSql_syn);
			Map totalAmtSyn = new HashMap<String, String>();
			Map resultMapSyn = null;
			for (int i = 0; i < resultList_syn.size(); i++) {
				resultMapSyn = (Map) resultList_syn.get(i);
				totalAmtSyn.put(resultMapSyn.get("PROC_INST_ID").toString(), resultMapSyn.get("TOTAL").toString());
			}

			this.doExport(totalAmtSyn, resultList_init);
		} catch (Exception ex) {
			ex.printStackTrace();
		}

		return finish();
	}

	// 导出批量审批结果明细，在批量修正后自动调用
	public Object actExportApproveRs() {
		String procInstIds = (String) getHttpSession().getAttribute("appProcInstIds");
		try {

			SQL resultSql_init = SQL.begin().sql(
					"SELECT PROC_INST_ID,CONTRACT_NO, INST_RESULT, a+b+c+d+e AS TOTAL ,a AS WCS_CHARGE,b AS WCS_INTEREST,c AS PACKAGE_CHARGE,d AS PACKAGE_INTEREST,e AS PACKAGE_PRINCIPAL FROM ")
					.sql("(SELECT PROC_INST_ID,CONTRACT_NO, INST_RESULT,nvl(SUM(WCS_CHARGE),0) a,nvl(SUM(WCS_INTEREST),0) b,nvl(SUM(PACKAGE_CHARGE),0) c,nvl(SUM(PACKAGE_INTEREST),0) d,nvl(SUM(PACKAGE_PRINCIPAL),0) e FROM ")
					.sql("(SELECT w.PROC_INST_ID,w.CONTRACT_NO,w.INST_RESULT,")
					.sql("case when b.WAIVE_TYPE ='8' then b.WAIVE_AMT else null end WCS_CHARGE, ")
					.sql("case when b.WAIVE_TYPE ='7' then b.WAIVE_AMT else null end WCS_INTEREST, ")
					.sql("case when b.WAIVE_TYPE ='6' then b.WAIVE_AMT else null end PACKAGE_CHARGE, ")
					.sql("case when b.WAIVE_TYPE ='5' then b.WAIVE_AMT else null end PACKAGE_INTEREST, ")
					.sql("case when b.WAIVE_TYPE ='4' then b.WAIVE_AMT else null end PACKAGE_PRINCIPAL ")
					.sql("FROM WF_PROC_INST w LEFT JOIN BD_FEE_WAIVEOFF b ON w.PROC_INST_ID = b.PROC_INST_ID WHERE w.PROC_INST_ID IN ("
							+ procInstIds + "))")
					.sql("GROUP BY PROC_INST_ID,CONTRACT_NO,INST_RESULT)").end();
			List resultList_init = JdbcTemplateEx.getInstance().find(resultSql_init);

			SQL resultSql_syn = SQL.begin().sql(
					"SELECT PROC_INST_ID,CONTRACT_NO, INST_RESULT, a+b+c+d+e AS TOTAL ,a AS WCS_CHARGE,b AS WCS_INTEREST,c AS PACKAGE_CHARGE,d AS PACKAGE_INTEREST,e AS PACKAGE_PRINCIPAL FROM ")
					.sql("(SELECT PROC_INST_ID,CONTRACT_NO, INST_RESULT,nvl(SUM(WCS_CHARGE),0) a,nvl(SUM(WCS_INTEREST),0) b,nvl(SUM(PACKAGE_CHARGE),0) c,nvl(SUM(PACKAGE_INTEREST),0) d,nvl(SUM(PACKAGE_PRINCIPAL),0) e FROM ")
					.sql("(SELECT w.PROC_INST_ID,w.CONTRACT_NO,w.INST_RESULT,")
					.sql("case when b.WAIVE_TYPE ='8' then b.WAIVE_AMT else null end WCS_CHARGE, ")
					.sql("case when b.WAIVE_TYPE ='7' then b.WAIVE_AMT else null end WCS_INTEREST, ")
					.sql("case when b.WAIVE_TYPE ='6' then b.WAIVE_AMT else null end PACKAGE_CHARGE, ")
					.sql("case when b.WAIVE_TYPE ='5' then b.WAIVE_AMT else null end PACKAGE_INTEREST, ")
					.sql("case when b.WAIVE_TYPE ='4' then b.WAIVE_AMT else null end PACKAGE_PRINCIPAL ")
					.sql("FROM WF_PROC_INST w LEFT JOIN BD_FEE_WAIVEOFF b ON w.PROC_INST_ID = b.PROC_INST_ID WHERE b.IS_SYN ='Y' AND w.PROC_INST_ID IN ("
							+ procInstIds + "))")
					.sql("GROUP BY PROC_INST_ID,CONTRACT_NO,INST_RESULT)").end();
			List resultList_syn = JdbcTemplateEx.getInstance().find(resultSql_syn);
			Map totalAmtSyn = new HashMap<String, String>();
			Map resultMapSyn = null;
			for (int i = 0; i < resultList_syn.size(); i++) {
				resultMapSyn = (Map) resultList_syn.get(i);
				totalAmtSyn.put(resultMapSyn.get("PROC_INST_ID").toString(), resultMapSyn.get("TOTAL").toString());
			}

			this.doExport(totalAmtSyn, resultList_init);
		} catch (Exception ex) {
			ex.printStackTrace();
		}

		return finish();
	}

	private void doExport(Map totalAmtInit, List resultList_syn) throws IOException {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		HSSFWorkbook book = new HSSFWorkbook();
		HSSFSheet sheet = book.createSheet("核销后批量修正审批结果");
		int rowIndex = 0;
		int cellIndex = 0;
		HSSFRow titleRow = sheet.createRow(rowIndex++);
		HSSFCell cell0 = titleRow.createCell(cellIndex++);
		cell0.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell0.setCellValue(new HSSFRichTextString("合同号"));

		HSSFCell cell1 = titleRow.createCell(cellIndex++);
		cell1.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell1.setCellValue(new HSSFRichTextString("修正总金额"));

		HSSFCell cell2 = titleRow.createCell(cellIndex++);
		cell2.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell2.setCellValue(new HSSFRichTextString("修正本金"));

		HSSFCell cell3 = titleRow.createCell(cellIndex++);
		cell3.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell3.setCellValue(new HSSFRichTextString("修正冲账后利息"));

		HSSFCell cell4 = titleRow.createCell(cellIndex++);
		cell4.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell4.setCellValue(new HSSFRichTextString("修正冲账后费用"));

		HSSFCell cell5 = titleRow.createCell(cellIndex++);
		cell5.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell5.setCellValue(new HSSFRichTextString("修正WCS产生利息"));

		HSSFCell cell6 = titleRow.createCell(cellIndex++);
		cell6.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell6.setCellValue(new HSSFRichTextString("修正WCS产生费用"));

		HSSFCell cell7 = titleRow.createCell(cellIndex++);
		cell7.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell7.setCellValue(new HSSFRichTextString("修正结果"));

		Map resultMap = null;
		String synTotalAmt = null;
		for (int i = 0; i < resultList_syn.size(); i++) {
			cellIndex = 0;
			resultMap = (Map) resultList_syn.get(i);
			HSSFRow contentRow = sheet.createRow(rowIndex++);
			HSSFCell cell_0 = contentRow.createCell(cellIndex++);
			cell_0.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell_0.setCellValue(new HSSFRichTextString(resultMap.get("CONTRACT_NO").toString()));

			HSSFCell cell_1 = contentRow.createCell(cellIndex++);
			cell_1.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell_1.setCellValue(new HSSFRichTextString(resultMap.get("TOTAL").toString()));

			HSSFCell cell_2 = contentRow.createCell(cellIndex++);
			cell_2.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell_2.setCellValue(new HSSFRichTextString(resultMap.get("PACKAGE_PRINCIPAL").toString()));

			HSSFCell cell_3 = contentRow.createCell(cellIndex++);
			cell_3.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell_3.setCellValue(new HSSFRichTextString(resultMap.get("PACKAGE_INTEREST").toString()));

			HSSFCell cell_4 = contentRow.createCell(cellIndex++);
			cell_4.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell_4.setCellValue(new HSSFRichTextString(resultMap.get("PACKAGE_CHARGE").toString()));

			HSSFCell cell_5 = contentRow.createCell(cellIndex++);
			cell_5.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell_5.setCellValue(new HSSFRichTextString(resultMap.get("WCS_INTEREST").toString()));

			HSSFCell cell_6 = contentRow.createCell(cellIndex++);
			cell_6.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell_6.setCellValue(new HSSFRichTextString(resultMap.get("WCS_CHARGE").toString()));

			HSSFCell cell_7 = contentRow.createCell(cellIndex++);
			cell_7.setCellType(HSSFCell.CELL_TYPE_STRING);
			if (resultMap.get("INST_RESULT") == null || StringUtils.isBlank(resultMap.get("INST_RESULT").toString())) {
				cell_7.setCellValue(new HSSFRichTextString("待审批"));
			} else if (ProcConstraint.REJECTED.equals(resultMap.get("INST_RESULT").toString())) {
				cell_7.setCellValue(new HSSFRichTextString("拒绝"));
			} else if (ProcConstraint.APPROVED.equals(resultMap.get("INST_RESULT").toString())) {
				synTotalAmt = resultMap.get("TOTAL").toString();
				if (totalAmtInit.get(resultMap.get("PROC_INST_ID").toString()) != null
						&& synTotalAmt.equals(totalAmtInit.get(resultMap.get("PROC_INST_ID").toString()))) {
					cell_7.setCellValue(new HSSFRichTextString("修正成功"));
				} else {
					cell_7.setCellValue(new HSSFRichTextString("修正失败"));
					HSSFCell cell_8 = contentRow.createCell(cellIndex++);
					cell_8.setCellType(HSSFCell.CELL_TYPE_STRING);
					cell_8.setCellValue(new HSSFRichTextString(
							totalAmtInit.get(resultMap.get("PROC_INST_ID").toString()).toString()));// 如果修正失败，把申请时的总金额在后面一列显示出来
				}
			}
		}
		sheet.autoSizeColumn((short) 0);
		sheet.autoSizeColumn((short) 1);
		sheet.autoSizeColumn((short) 2);
		sheet.autoSizeColumn((short) 3);
		sheet.autoSizeColumn((short) 4);
		sheet.autoSizeColumn((short) 5);
		sheet.autoSizeColumn((short) 6);
		sheet.autoSizeColumn((short) 7);

		book.write(out);
		out.flush();
		ByteArrayInputStream in = new ByteArrayInputStream(out.toByteArray());
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		this.setContentType("application/vnd.ms-excel;charset=GBK");
		this.setHeader("Content-disposition",
				"attachment;filename=" + "batchdatarevise_" + sdf.format(Calendar.getInstance().getTime()) + ".xls");
		OutputStream ops = null;
		try {
			byte[] b = new byte[1024];
			int cnt = 0;
			ops = getResponse().getOutputStream();
			while (true) {
				cnt = in.read(b);
				if (cnt == -1)
					break;
				ops.write(b, 0, cnt);
			}
		} finally {
			if (in != null)
				in.close();
			if (ops != null)
				ops.close();
		}
	}

	/**
	 * 查看减免历史
	 * 
	 * @return
	 */
	public Object actWaiverHistory() {
		String procInstId = request("procInstId").stringValue();
		SQL sql = SQL
				.begin()
				.sql(" from FeeWaiveoff fw where fw.procInstId=?",
						procInstId)
				.end();

		// 当前的一条减免项
		FeeWaiveoff curWaiveroff = (FeeWaiveoff) HibernateTemplateEx
				.getInstance().findOneByHql(sql);

		if (curWaiveroff == null) {
			return finish();
		}

		// 查历史减免项
		sql = SQL
				.begin()
				.sql(" from FeeWaiveoff fw where fw.caseId=? and fw.procInstId=?  and fw.waiveAmt>0 order by fw.createDt desc",
						curWaiveroff.getCaseId(), curWaiveroff.getProcInstId())
				.end();

		List waiveOffList = HibernateTemplateEx.getInstance().findByHQL(sql);

		setTransientVar("waiveOffList", waiveOffList);

		return finish();
	}

	/**
	 * 预取消减免
	 * 
	 * 
	 */
	public Object actPreWaiveOffCancel() {
		final String procInstId = request("procInstId").stringValue();// 获取费用减免ID
		final String caseId = request("caseId").stringValue();
		setTransientVar("procInstId", procInstId);
		setTransientVar("caseId", caseId);
		return finish();
	}

	/**
	 * 取消减免
	 * 
	 * @return
	 * 
	 */
	public Object actWaiveOffCancel() {
		final String procInstId = request("procInstId").stringValue();// 获取费用减免ID
		final String caseId = request("caseId").stringValue();
		final String cancelReason = request("cancelReason").stringValue();
		final String cancelUser = this.getUserId();
		final Timestamp cancelTime = DateUtils.getSysTimestamp();

		SqlBuilder sql = SQL
				.begin()
				.sql(" from FeeWaiveoff fw where fw.caseId=?  and fw.waiveAmt>0  ", caseId);// 查询出该条审批 ，没有同步且没有取消申请的减免记录
		if (workbench.utils.StringUtils.isNullOrEmpty(procInstId)) {
			sql.sql(" and fw.procInstId is null ");
		} else {
			sql.sql(" and fw.procInstId=? ", procInstId);
		}
		sql.sql(" and (fw.isSyn !=? or fw.isSyn is null) and (fw.cancelStatus !=? or fw.cancelStatus is null) order by fw.createDt desc",
				"Y", "Y");
		List waiveOffList = HibernateTemplateEx.getInstance().findByHQL(sql.end());

		if (waiveOffList != null && waiveOffList.size() > 0) {
			for (int i = 0; i < waiveOffList.size(); i++) {

				final FeeWaiveoff feeWaiveoff = (FeeWaiveoff) waiveOffList.get(i);

				HibernateTemplateEx.getInstance().runInTransaction(
						new HibernateRunnable() {
							public Object doInHibernate(Session session)
									throws HibernateException {
								feeWaiveoff.setCancelStatus("Y");// 费用减免记录表的取消状态为Y

								// 新增取消申请记录 new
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
						});
			}
			if (procInstId != null && !"".equals(procInstId)) {
				WfProcInst procInst = (WfProcInst) HibernateTemplateEx.getInstance().get(WfProcInst.class, procInstId);
				if (procInst != null) {
					procInst.setStatus(ProcConstraint.PROC_CANCEL);// 申请记录表的取消状态为2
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
	 * 
	 * @return
	 * 
	 */
	public Object actViewCancel() {
		String waiveoffId = request("waiveoffId").stringValue();// 获取费用减免ID

		SQL sql = SQL
				.begin()
				.sql(" from WaiveOffCancel wc where wc.waiveoffId=?", waiveoffId).end();

		List waiveOffCancelList = HibernateTemplateEx.getInstance().findByHQL(sql);
		WaiveOffCancel waiveOffCancel = null;

		if (waiveOffCancelList != null && waiveOffCancelList.size() > 0) {

			waiveOffCancel = (WaiveOffCancel) waiveOffCancelList.get(0);
		}
		this.setTransientVar("waiveOffCancel", waiveOffCancel);
		return finish();
	}

	/**
	 * 查看费用减免是否已经取消申请，用户在发起减免审批前的判断
	 * 
	 * @return
	 */
	public Object actCheckIsCancel() {
		String procInstId = request("procInstId").stringValue();// 获取申请ID
		SQL sql = SQL
				.begin()
				.sql(" from WaiveOffCancel wc where wc.procInstId=?", procInstId).end();

		List waiveOffCancelList = HibernateTemplateEx.getInstance().findByHQL(sql);
		if (waiveOffCancelList != null && waiveOffCancelList.size() > 0) {
			this.setTransientVar("ajaxString", "Y");
		} else {
			this.setTransientVar("ajaxString", "N");
		}
		return finish();
	}

	/**
	 * 查看费用减免是否已经取消或者审批（审批通过或者审批拒绝），用户取消减免前判断是否能够取消
	 * 
	 * @return
	 */
	public Object actCheckState() {
		String procInstId = request("procInstId").stringValue();// 获取申请ID
		SQL sql = SQL
				.begin()
				.sql(" from WfProcInst wc where wc.procInstId=? and (wc.status ='1' or wc.status ='2' )", procInstId)
				.end();

		List waiveOffCancelList = HibernateTemplateEx.getInstance().findByHQL(sql);
		String ajaxString = "N";
		if (waiveOffCancelList != null && waiveOffCancelList.size() > 0) {
			WfProcInst s = (WfProcInst) waiveOffCancelList.get(0);
			// 存在流程已经结束或者取消的
			if (s != null) {
				String state = s.getStatus();
				if (ProcConstraint.PROC_FINISHED.equals(state)) {
					String instResult = s.getInstResult();
					if (ProcConstraint.APPROVED.equals(instResult)) {
						// 审批通过但是没同步
						SQL wSql = SQL.begin().sql(
								" from FeeWaiveoff fw where fw.procInstId= ? and (fw.isSyn is null or  fw.isSyn != 'Y') ",
								procInstId).end();
						List waiveoffs = HibernateTemplateEx.getInstance().findByHQL(wSql);
						if (waiveoffs != null && waiveoffs.size() > 0) {
							// 审批通过并且存在没有同步的减免
							ajaxString = "N";
						} else {
							ajaxString = "Y";// 审批通过并且已经同步
						}
					} else {
						ajaxString = "Y";// 审批拒绝
					}
				} else {
					ajaxString = "Y";// 取消
				}
			}
		}
		this.setTransientVar("ajaxString", ajaxString);
		return finish();
	}

	public Object actPreImport() {
		return finish();
	}

	public Object actImportWoBatchWaiveOff() throws Exception {
		String curUserId = this.getUserId();
		String path = AttachmentHandler.getInstance().getAttachmentPath("feeWaiveOffImport");
		String fileNameBody = "importWaiveOff";
		try {
			int maxPostSize = 800 * 1024 * 1024;
			MultipartRequest multi = new MultipartRequest(getRequest(), path,
					maxPostSize, "GBK", new CSSFileUploadRenamePolicy(fileNameBody));
			List<HashMap> rsList = importWaiveOff(multi, path);
			int importTotalNum = rsList.size();
			int importSuccessNum = 0;
			int importFailNum = 0;
			Map importMap = null;
			for (int i = 0; i < rsList.size(); i++) {
				importMap = rsList.get(i);
				if (importMap.get("exception") == null) {
					importSuccessNum++;
				} else {
					importFailNum++;
				}
			}

			setTransientVar("importTotalNum", importTotalNum);
			setTransientVar("importSuccessNum", importSuccessNum);
			setTransientVar("importFailNum", importFailNum);
			setTransientVar("rsList", rsList);
			getHttpSession().setAttribute("impRsList", rsList);
		} catch (Exception e) {
			setTransientVar("result", "error");
			e.printStackTrace();
			logger.error("批量导入修正申请异常", e);
		}
		return actPreImport();
	}

	private List<HashMap> importWaiveOff(MultipartRequest multi, String path) throws Exception {
		File importFile = multi.getFile("file1");
		File approveFile = multi.getFile("file2");
		final Attachment commonAtt = new Attachment();
		commonAtt.setAtmtType("0015");
		commonAtt.setUploadTime(DateUtils.getSysCalendar().getTime());
		commonAtt.setUploadPosition(this.getPositionId());
		commonAtt.setUploadUserId(this.getUserId());
		commonAtt.setRealName(
				new String(getRequest().getParameter("approveFileName").toString().getBytes("8859_1"), "UTF-8"));
		commonAtt.setFileLocation(path);
		commonAtt.setFileName(approveFile.getName());

		List<HashMap> importList = feeWaiveOffHandler.parseFile(importFile);
		Map importMap = null;
		CaseSumNew caseSum = null;
		List<String> finishList = new ArrayList<String>();

		for (int i = 0; i < importList.size(); i++) {
			importMap = importList.get(i);
			if (importMap.get("exception") == null) {
				String contractNo = importMap.get("contractNo").toString();
				if (finishList.contains(contractNo)) {
					importMap.put("exception", "该合同号【" + contractNo + "】导入重复！");
					continue;
				} else {
					finishList.add(contractNo);
				}

				SQL sql = SQL.begin().sql("select c from CaseSumNew c where c.contractNo=?", contractNo).end();
				List<?> caseList = HibernateTemplateEx.getInstance().findByHQL(sql);
				if (caseList == null || caseList.size() == 0) {
					importMap.put("exception", "该合同号【" + contractNo + "】不存在对应的案件信息！");
					continue;
				} else if (caseList.size() > 1) {
					importMap.put("exception", "该合同号【" + contractNo + "】存在多条案件信息！");
					continue;
				} else {
					try {
						caseSum = (CaseSumNew) caseList.get(0);
						String writeOffStatus = caseSum.getWriteOffFlag();
						if (!"Y".equals(writeOffStatus)) {
							importMap.put("exception", "该合同未核销！");
							continue;
						}
						BigDecimal waivePrincipal = (BigDecimal) importMap.get("principal");
						BigDecimal waiveInterest = (BigDecimal) importMap.get("interest");
						BigDecimal waiveCharge = (BigDecimal) importMap.get("charge");
						BigDecimal waiveWcsInterest = (BigDecimal) importMap.get("wcsInterest");
						BigDecimal waiveWcsCharge = (BigDecimal) importMap.get("wcsCharge");
						BigDecimal waiveAmt = waivePrincipal.add(waiveInterest).add(waiveCharge).add(waiveWcsInterest)
								.add(waiveWcsCharge);
						if (waiveAmt.doubleValue() == 0) {
							importMap.put("exception", "修正总金额为0！");
							continue;
						}
						ListOrderedMap writeOffFee = feeWaiveOffHandler.getWriteOffFee(caseSum.getCaseId());
						BigDecimal packagePrincipal = new BigDecimal(writeOffFee.get("PACKAGE_PRINCIPAL") == null ? "0"
								: writeOffFee.get("PACKAGE_PRINCIPAL").toString());
						BigDecimal packageInterest = new BigDecimal(writeOffFee.get("PACKAGE_INTEREST") == null ? "0"
								: writeOffFee.get("PACKAGE_INTEREST").toString());
						BigDecimal packageCharge = new BigDecimal(writeOffFee.get("PACKAGE_CHARGE") == null ? "0"
								: writeOffFee.get("PACKAGE_CHARGE").toString());
						BigDecimal wcsInterest = new BigDecimal(writeOffFee.get("WCS_INTEREST") == null ? "0"
								: writeOffFee.get("WCS_INTEREST").toString());
						BigDecimal wcsCharge = new BigDecimal(
								writeOffFee.get("WCS_CHARGE") == null ? "0" : writeOffFee.get("WCS_CHARGE").toString());
						BigDecimal totalAmt = new BigDecimal(0);// 需修正的可减免费用类别总金额
						if (waivePrincipal.subtract(packagePrincipal).doubleValue() > 0) {
							importMap.put("exception",
									"【修正本金】大于【可修正本金】！修正本金=" + waivePrincipal + "，可修正本金=" + packagePrincipal);
							continue;
						} else if (waiveInterest.subtract(packageInterest).doubleValue() > 0) {
							importMap.put("exception",
									"【修正利息】大于【可修正利息】！修正利息=" + waiveInterest + "，可修正利息=" + packageInterest);
							continue;
						} else if (waiveCharge.subtract(packageCharge).doubleValue() > 0) {
							importMap.put("exception",
									"【修正费用】大于【可修正费用】！修正费用=" + waiveCharge + "，可修正费用=" + packageCharge);
							continue;
						} else if (waiveWcsInterest.subtract(wcsInterest).doubleValue() > 0) {
							importMap.put("exception", "【修正WCS产生利息】大于【可修正WCS产生利息】！修正WCS产生利息=" + waiveWcsInterest
									+ "，可修正WCS产生利息=" + wcsInterest);
							continue;
						} else if (waiveWcsCharge.subtract(wcsCharge).doubleValue() > 0) {
							importMap.put("exception", "【修正WCS产生费用】大于【可修正WCS产生费用】！修正WCS产生费用=" + waiveWcsCharge
									+ "，可修正WCS产生费用=" + wcsCharge);
							continue;
						}

						String hasApplyTypes = feeWaiveOffHandler.getHandleWaiveFee(caseSum.getCaseId());// 获取已经申请过减免并未审批通过的费用类型
						if (waivePrincipal.doubleValue() > 0) {
							totalAmt = totalAmt.add(packagePrincipal);
							if (hasApplyTypes.indexOf(",4,") != -1) {
								importMap.put("exception", "该合同【冲账后本金】已申请减免，且未审批！");
								continue;
							}
						} else if (waiveInterest.doubleValue() > 0) {
							totalAmt = totalAmt.add(packageInterest);
							if (hasApplyTypes.indexOf(",5,") != -1) {
								importMap.put("exception", "该合同【冲账后利息】已申请减免，且未审批！");
								continue;
							}
						} else if (waiveCharge.doubleValue() > 0) {
							totalAmt = totalAmt.add(packageCharge);
							if (hasApplyTypes.indexOf(",6,") != -1) {
								importMap.put("exception", "该合同【冲账后费用】已申请减免，且未审批！");
								continue;
							}
						} else if (waiveWcsInterest.doubleValue() > 0) {
							totalAmt = totalAmt.add(wcsInterest);
							if (hasApplyTypes.indexOf(",7,") != -1) {
								importMap.put("exception", "该合同【WCS产生利息】已申请减免，且未审批！");
								continue;
							}
						} else if (waiveWcsCharge.doubleValue() > 0) {
							totalAmt = totalAmt.add(wcsCharge);
							if (hasApplyTypes.indexOf(",8,") != -1) {
								importMap.put("exception", "该合同【WCS产生费用】已申请减免，且未审批！");
								continue;
							}
						}

						if (totalAmt.doubleValue() == 0) {
							importMap.put("exception", "可修正总金额为0！");
							continue;
						}

						// BigDecimal packagePrincipal = new BigDecimal("83168.62");
						// BigDecimal packageInterest = new BigDecimal("19401.75");
						// BigDecimal packageCharge = new BigDecimal("1987.69");
						// BigDecimal wcsInterest = new BigDecimal("219078.02");
						// BigDecimal wcsCharge = new BigDecimal("1020");

						final HashMap<String, BigDecimal> amtMap = new HashMap<String, BigDecimal>();
						amtMap.put("waivePrincipal", waivePrincipal);
						amtMap.put("waiveInterest", waiveInterest);
						amtMap.put("waiveCharge", waiveCharge);
						amtMap.put("waiveWcsInterest", waiveWcsInterest);
						amtMap.put("waiveWcsCharge", waiveWcsCharge);
						amtMap.put("packagePrincipal", packagePrincipal);
						amtMap.put("packageInterest", packageInterest);
						amtMap.put("packageCharge", packageCharge);
						amtMap.put("wcsInterest", wcsInterest);
						amtMap.put("wcsCharge", wcsCharge);

						final HashMap<String, Object> waiveMap = new HashMap<String, Object>();
						waiveMap.put("procKey", ProcConstraint.WAIVE_BATCH);
						waiveMap.put("title", "关于[" + caseSum.getBusinessPartnerName() + "]核销后批量费用修正的申请");

						waiveMap.put("contractId", caseSum.getContractId());
						waiveMap.put("contractNo", caseSum.getContractNo());
						waiveMap.put("comment", "批量导入减免");
						waiveMap.put("chargeCde", null);
						waiveMap.put("chargeSeq", null);
						double waivePercent = new Double(waiveAmt.doubleValue() / totalAmt.doubleValue() * 100);

						// 建议减免总金额占所选金额的百分比
						waiveMap.put("sggstWaivePercent", String.format("%.2f", waivePercent));

						waiveMap.put("caseId", caseSum.getCaseId());
						waiveMap.put("taskId", null);
						waiveMap.put("approver", "SYSTEM");
						waiveMap.put("approverPosition", "SYSTEM");
						waiveMap.put("currentUser", this.getUserId());
						waiveMap.put("rentalId", null);
						waiveMap.put("fromDate", null);
						waiveMap.put("toDate", null);
						waiveMap.put("isApprove", "3");
						waiveMap.put("proposerPosId", this.getPositionId());
						waiveMap.put("memo", waiveAmt + "");

						// 保存批量减免申请项
						HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {

							@Override
							public Object doInHibernate(Session session) throws HibernateException {
								String procId = ProcessRuntimeService.getInstance().startProcess(waiveMap);
								waiveMap.put("procId", procId);

								if (amtMap.get("wcsCharge").doubleValue() > 0
										&& amtMap.get("waiveWcsCharge").doubleValue() > 0) {
									saveAWoBatchWaiverItem(waiveMap, "8", amtMap.get("wcsCharge").doubleValue(),
											amtMap.get("waiveWcsCharge").doubleValue());
								}
								if (amtMap.get("wcsInterest").doubleValue() > 0
										&& amtMap.get("waiveWcsInterest").doubleValue() > 0) {
									saveAWoBatchWaiverItem(waiveMap, "7", amtMap.get("wcsInterest").doubleValue(),
											amtMap.get("waiveWcsInterest").doubleValue());
								}
								if (amtMap.get("packageCharge").doubleValue() > 0
										&& amtMap.get("waiveCharge").doubleValue() > 0) {
									saveAWoBatchWaiverItem(waiveMap, "6", amtMap.get("packageCharge").doubleValue(),
											amtMap.get("waiveCharge").doubleValue());
								}
								if (amtMap.get("packageInterest").doubleValue() > 0
										&& amtMap.get("waiveInterest").doubleValue() > 0) {
									saveAWoBatchWaiverItem(waiveMap, "5", amtMap.get("packageInterest").doubleValue(),
											amtMap.get("waiveInterest").doubleValue());
								}
								if (amtMap.get("packagePrincipal").doubleValue() > 0
										&& amtMap.get("waivePrincipal").doubleValue() > 0) {
									saveAWoBatchWaiverItem(waiveMap, "4", amtMap.get("packagePrincipal").doubleValue(),
											amtMap.get("waivePrincipal").doubleValue());
								}

								// 给每个成功修正的合同绑定修正审批表
								Attachment atmt = new Attachment();
								atmt.setAtmtType("0015");
								atmt.setUploadTime(commonAtt.getUploadTime());
								atmt.setUploadPosition(commonAtt.getUploadPosition());
								atmt.setUploadUserId(commonAtt.getUploadUserId());
								atmt.setRealName(commonAtt.getRealName());
								atmt.setFileLocation(commonAtt.getFileLocation());
								atmt.setFileName(commonAtt.getFileName());
								atmt.setCaseId(waiveMap.get("caseId").toString());
								HibernateTemplateEx.getInstance().save(atmt);
								HibernateTemplateEx.getInstance().flush();

								return null;
							}
						});
					} catch (Exception e) {
						importMap.put("exception", "程序处理异常！请联系管理员。" + e.getStackTrace());
						logger.error("批量修正申请处理异常，合同号【" + contractNo + "】。" + e.getStackTrace());
						e.printStackTrace();
					}
				}
			}
		}

		return importList;
	}

	// 导出批量申请结果明细
	public Object actExportApplyRs() {
		List resultList = (List) getHttpSession().getAttribute("impRsList");

		try {
			ByteArrayOutputStream out = new ByteArrayOutputStream();
			HSSFWorkbook book = new HSSFWorkbook();
			// 导出成功记录sheet
			HSSFSheet successSheet = book.createSheet("成功记录");
			int rowIndex = 0;
			int cellIndex = 0;
			HSSFRow titleRow = successSheet.createRow(rowIndex++);
			HSSFCell cell0 = titleRow.createCell(cellIndex++);
			cell0.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell0.setCellValue(new HSSFRichTextString("行号"));

			HSSFCell cell1 = titleRow.createCell(cellIndex++);
			cell1.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell1.setCellValue(new HSSFRichTextString("合同号"));

			Map resultMap = null;
			for (int i = 0; i < resultList.size(); i++) {
				resultMap = (Map) resultList.get(i);
				if (resultMap.get("exception") == null || StringUtils.isBlank((String) resultMap.get("exception"))) {
					cellIndex = 0;
					HSSFRow contentRow = successSheet.createRow(rowIndex++);
					HSSFCell cell_0 = contentRow.createCell(cellIndex++);
					cell_0.setCellType(HSSFCell.CELL_TYPE_STRING);
					cell_0.setCellValue(new HSSFRichTextString(resultMap.get("row").toString()));

					HSSFCell cell_1 = contentRow.createCell(cellIndex++);
					cell_1.setCellType(HSSFCell.CELL_TYPE_STRING);
					cell_1.setCellValue(new HSSFRichTextString(resultMap.get("contractNo").toString()));
				}
			}
			successSheet.autoSizeColumn((short) 0);
			successSheet.autoSizeColumn((short) 1);
			// 导出失败记录sheet
			HSSFSheet failSheet = book.createSheet("失败记录");
			rowIndex = 0;
			cellIndex = 0;
			titleRow = failSheet.createRow(rowIndex++);
			cell0 = titleRow.createCell(cellIndex++);
			cell0.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell0.setCellValue(new HSSFRichTextString("行号"));

			cell1 = titleRow.createCell(cellIndex++);
			cell1.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell1.setCellValue(new HSSFRichTextString("合同号"));

			HSSFCell cell2 = titleRow.createCell(cellIndex++);
			cell2.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell2.setCellValue(new HSSFRichTextString("失败原因"));

			for (int i = 0; i < resultList.size(); i++) {
				resultMap = (Map) resultList.get(i);
				if (resultMap.get("exception") != null && StringUtils.isNotBlank((String) resultMap.get("exception"))) {
					cellIndex = 0;
					HSSFRow contentRow = failSheet.createRow(rowIndex++);
					HSSFCell cell_0 = contentRow.createCell(cellIndex++);
					cell_0.setCellType(HSSFCell.CELL_TYPE_STRING);
					cell_0.setCellValue(new HSSFRichTextString(resultMap.get("row").toString()));

					HSSFCell cell_1 = contentRow.createCell(cellIndex++);
					cell_1.setCellType(HSSFCell.CELL_TYPE_STRING);
					cell_1.setCellValue(new HSSFRichTextString(resultMap.get("contractNo").toString()));

					HSSFCell cell_2 = contentRow.createCell(cellIndex++);
					cell_2.setCellType(HSSFCell.CELL_TYPE_STRING);
					cell_2.setCellValue(new HSSFRichTextString(resultMap.get("exception").toString()));
				}
			}
			failSheet.autoSizeColumn((short) 0);
			failSheet.autoSizeColumn((short) 1);
			failSheet.autoSizeColumn((short) 2);

			book.write(out);
			out.flush();
			ByteArrayInputStream in = new ByteArrayInputStream(out.toByteArray());
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

			this.setContentType("application/vnd.ms-excel;charset=GBK");
			this.setHeader("Content-disposition",
					"attachment;filename=" + "batchdataapply_" + sdf.format(Calendar.getInstance().getTime()) + ".xls");
			OutputStream ops = null;
			try {
				byte[] b = new byte[1024];
				int cnt = 0;
				ops = getResponse().getOutputStream();
				while (true) {
					cnt = in.read(b);
					if (cnt == -1)
						break;
					ops.write(b, 0, cnt);
				}
			} finally {
				if (in != null)
					in.close();
				if (ops != null)
					ops.close();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return finish();
	}

	/**
	 * 处理审批前的通用逻辑
	 * 
	 * @param waiveOff 减免对象
	 * @param procId   流程实例ID
	 */
	private void handleApproveLogic(FeeWaiveoff waiveOff, String procId) {
		handleApproveLogic(waiveOff, procId, waiveOff.getWaiveAmt());
	}

	/**
	 * 处理审批前的通用逻辑（支持自定义金额）
	 * 
	 * @param waiveOff 减免对象
	 * @param procId   流程实例ID
	 * @param waiveAmt 减免金额
	 */
	private void handleApproveLogic(FeeWaiveoff waiveOff, String procId, Double waiveAmt) {
		WfProcInst procInst = (WfProcInst) HibernateTemplateEx.getInstance().get(WfProcInst.class, procId);

		// 获取当前级别的最大减免金额
		NodeDef currNode = ProcessRuntimeService.getInstance().getCurrNode(procInst.getProcDefKey(),
				procInst.getCurrNodeDefKey());

		// 设置是否为Check节点
		if ("Check".equals(currNode.getNodeDefNameEn())) {
			this.setTransientVar("isCheck", "Y");
		} else {
			this.setTransientVar("isCheck", "N");
		}

		// 检查当前是否“银行审批”节点，是的话则为终审
		if ("bankApprove".equals(currNode.getNodeDefNameEn())) {
			this.setTransientVar("overMaxWaiveAmt", "N");
		} else {
			// 检查减免金额是否超过上限
			Double maxWaiveAmt = feeWaiveOffHandler.getMaxWaiveAmt(waiveOff.getTaskId(), currNode.getNodeDefDesc(),
					this.getPositionId());
			if (waiveAmt > maxWaiveAmt) {
				// 获取下一审批节点
				NodeDef nextNode = ProcessRuntimeService.getInstance().getNextNode(procInst.getProcDefKey(),
						procInst.getCurrNodeDefKey());
				if (nextNode != null) {
					List userList = feeWaiveOffHandler.approveUsers(waiveOff.getTaskId(), nextNode.getNodeDefDesc());
					this.setTransientVar("userList", userList);
				}
				this.setTransientVar("overMaxWaiveAmt", "Y");
			} else {
				// 针对联合贷合同，广汽领导审批通过后，还需判断减免金额是否达到银行审批金额。若达到，则流转至银行审批岗
				CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance().get(CaseSumNew.class,
						procInst.getCaseId());
				if ("Y".equals(caseSum.getJlFlag())
						&& feeWaiveOffHandler.needBankApprove(waiveOff.getTaskId(), waiveAmt)) {
					List userList = feeWaiveOffHandler.approveUsers(waiveOff.getTaskId(), "bankApprove");
					this.setTransientVar("userList", userList);
					this.setTransientVar("overMaxWaiveAmt", "B");// B-BANK，表示需要流转到“银行审批”节点
				} else {
					this.setTransientVar("overMaxWaiveAmt", "N");
				}
			}
		}

		// 设置合同和客户信息
		setContractAndCustomerInfo(waiveOff);
	}

	/**
	 * 设置合同号和客户名称信息
	 * 
	 * @param waiveOff 减免对象
	 */
	private void setContractAndCustomerInfo(FeeWaiveoff waiveOff) {
		String contractNo = "";
		String customerName = "";
		if (waiveOff != null) {
			ContractSum caseSum = ContractSumHander.getInstance().getContractSumById(waiveOff.getContractId());
			if (caseSum != null) {
				contractNo = caseSum.getContractNo();
				customerName = caseSum.getBusinessPartnerName();
			}
		}
		this.setTransientVar("contractNo", contractNo);
		this.setTransientVar("customerName", customerName);
		this.setTransientVar("contractId", waiveOff.getContractId());
	}

	/**
	 * 查询
	 */
	public Object actQuery() {
		String contractNo = request("contractNo").stringValue();
		String jlFlag = request("jlFlag").stringValue();
		String applyMan = request("applyMan").stringValue();
		String applyTime1 = request("applyTime1").stringValue();
		String applyTime2 = request("applyTime2").stringValue();
		String realQuery = request("realQuery").stringValue();
		SQL sqlData = feeWaiveOffHandler.getQuerySql(contractNo, jlFlag, applyMan, applyTime1, applyTime2, realQuery);
		getHttpSession().setAttribute("expQuerySql", sqlData);
		this.makePager_SQL(sqlData);
		return finish();
	}

	// 导出查询结果
	public Object actExportQueryRs() {
		SQL expQuerySql = (SQL) getHttpSession().getAttribute("expQuerySql");
		List waiveOffList = JdbcTemplateEx.getInstance().find(expQuerySql);
		try {
			ByteArrayOutputStream out = new ByteArrayOutputStream();
			HSSFWorkbook book = new HSSFWorkbook();
			// 导出成功记录sheet
			HSSFSheet successSheet = book.createSheet("费用减免记录");
			int rowIndex = 0;
			int cellIndex = 0;
			HSSFRow titleRow = successSheet.createRow(rowIndex++);
			cellIndex = 0;
			String[] headers = {
					"合同号", // CONTRACT_NO
					"姓名", // CLINET_NAME
					"联合贷标识", // JL_FLAG
					"合作银行", // BANK_NAME
					"出资比例", // JNT_FINC_SHRG_PCNT
					"减免类型", // WAIVE_TYPE
					"减免金额", // WAIVE_AMT
					"减免百分比", // WAIVE_PERCENT
					"月供期数", // WAIVE_RENTAL
					"审批状态", // IS_APPROVE
					"申请人", // PROPOSER
					"申请时间" // CREATE_DT
			};
			String[] keys = {
					"CONTRACT_NO",
					"CLINET_NAME",
					"JL_FLAG",
					"BANK_NAME",
					"JNT_FINC_SHRG_PCNT",
					"WAIVE_TYPE",
					"WAIVE_AMT",
					"WAIVE_PERCENT",
					"WAIVE_RENTAL",
					"IS_APPROVE",
					"PROPOSER",
					"CREATE_DT"
			};

			// 用于记录每列的最大宽度（以字符数为单位）
			int[] maxColumnWidths = new int[headers.length];

			// 先写表头，并初始化最大宽度为表头长度
			for (int i = 0; i < headers.length; i++) {
				HSSFCell cell = titleRow.createCell(i);
				cell.setCellType(HSSFCell.CELL_TYPE_STRING);
				cell.setCellValue(new HSSFRichTextString(headers[i]));
				maxColumnWidths[i] = headers[i].getBytes().length; // 以字节长度为初始宽度
			}

			Map resultMap = null;
			for (int i = 0; i < waiveOffList.size(); i++) {
				resultMap = (Map) waiveOffList.get(i);
				cellIndex = 0;
				HSSFRow contentRow = successSheet.createRow(rowIndex++);
				for (int j = 0; j < keys.length; j++) {
					HSSFCell cell = contentRow.createCell(cellIndex++);
					cell.setCellType(HSSFCell.CELL_TYPE_STRING);
					Object value = resultMap.get(keys[j]);
					String strValue = value == null ? "" : value.toString();
					cell.setCellValue(new HSSFRichTextString(strValue));
					// 计算最大宽度（以字节长度为准，兼容中文）
					int cellWidth = strValue.getBytes().length;
					if (cellWidth > maxColumnWidths[j]) {
						maxColumnWidths[j] = cellWidth;
					}
				}
			}

			// 设置自适应列宽（HSSF单位为1/256字符宽度，适当加1字符宽度以防止被截断）
			for (int i = 0; i < maxColumnWidths.length; i++) {
				// 乘256为excel列宽单位，加2字符宽度余量
				int width = (maxColumnWidths[i] + 1) * 256;
				// 限制最大宽度，防止异常数据导致过宽
				if (width > 10000)
					width = 10000;
				successSheet.setColumnWidth(i, width);
			}

			book.write(out);
			out.flush();
			ByteArrayInputStream in = new ByteArrayInputStream(out.toByteArray());
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

			this.setContentType("application/vnd.ms-excel;charset=GBK");
			this.setHeader("Content-disposition",
					"attachment;filename=" + "feeWaiveoffQuery_" + sdf.format(Calendar.getInstance().getTime())
							+ ".xls");
			OutputStream ops = null;
			try {
				byte[] b = new byte[1024];
				int cnt = 0;
				ops = getResponse().getOutputStream();
				while (true) {
					cnt = in.read(b);
					if (cnt == -1)
						break;
					ops.write(b, 0, cnt);
				}
			} finally {
				if (in != null)
					in.close();
				if (ops != null)
					ops.close();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return finish();
	}
}
