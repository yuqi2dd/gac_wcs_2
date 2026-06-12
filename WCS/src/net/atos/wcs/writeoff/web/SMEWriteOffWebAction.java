package net.atos.wcs.writeoff.web;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.atos.wcs.accountEvent.web.AccEventCodeService;
import net.atos.wcs.docexport.SMEContentMapGenerator;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.dataselector.DataSelectorTable;
import net.atos.wcs.entity.repayentrywriteoff.RepayEntryDetail;
import net.atos.wcs.entity.repayentrywriteoff.RepayEntryWriteOff;
import net.atos.wcs.entity.repossessionentry.RepossEntry;
import net.atos.wcs.entity.waiveOff.FeeWaiveoff;
import net.atos.wcs.entity.writeoff.Writeoffs;
import net.atos.wcs.entity.writeoff.WriteoffsHis;
import net.atos.wcs.entity.writeoff.WriteoffsLog;
import net.atos.wcs.entity.writeoffAmt.WriteoffAmtHis;
import net.atos.wcs.repossession.service.RepossHelper;
import net.atos.wcs.sms.help.Helper;
import net.atos.wcs.task.helper.TaskHelper;
import net.atos.wcs.writeoff.service.WriteoffExportHandler;
import net.atos.wcs.writeoff.service.WriteoffService;
import net.atos.wcs.writeoff.service.WriteoffsHisHandler;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.apps.css.csshx.helper.ChargeOffHelper;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.java.util.WorkbenchConfig;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.quartznew.SchedulerService;
import workbench.utils.CSVWriter;
import workbench.utils.DateUtils;
import workbench.utils.StringUtils;

public class SMEWriteOffWebAction extends DaoWebAction {

	private WriteoffService writeoffService;

	public WriteoffService getWriteoffService() {
		return writeoffService;
	}

	public void setWriteoffService(WriteoffService writeoffService) {
		this.writeoffService = writeoffService;
	}

	public Object actQuery() {
		String contractNo = request("contractNo").stringValue();
		String writeOffFlag = request("writeOffFlag").stringValue();
		String customName = request("customName").stringValue();
		String loanClassificationDsc = request("loanClassificationDsc").stringValue();

		String cityRegion = request("cityRegion").stringValue();
		String stateNme = request("stateNme").stringValue();
		String cityNme = request("cityNme").stringValue();
		String lnclsOverdue = request("lnclsOverdue").stringValue();
		String lnclsOperator = request("lnclsOperator").stringValue();
		String createDateOperator = request("createDateOperator").stringValue();
		String writeOffCreateDate = request("writeOffCreateDate").stringValue();


		SQL sqlData = WriteoffService.getSMEPreWriteoffSQL(contractNo,writeOffFlag,customName,loanClassificationDsc,cityRegion,stateNme,cityNme,lnclsOverdue,lnclsOperator,createDateOperator,writeOffCreateDate);

		this.makePager_SQL(sqlData);

		this.loadDsMeta();
		return finish();
	}

	public Object actQueryDetail() {
		String caseId = request("caseId").stringValue();

		SQL sqlwf = SQL.begin().sql("select w from Writeoffs w where w.caseId = ?",caseId).end();
		List wfList = HibernateTemplateEx.getInstance().findByHQL(sqlwf);
		if(wfList!=null && wfList.size()>0){
			Writeoffs wf =(Writeoffs)wfList.get(0);
			this.setTransientVar("writeoffs", wf);
			SQL sqlfa = SQL.begin().sql("select f.ACTUAL_RTE from FINANCIAL_AGREEMENT f where f.CONTRACT_ID=?",wf.getContractId()).end();
			List faList = JdbcTemplateEx.getInstance().find(sqlfa);
			this.setTransientVar("interest_rte", faList.get(0));
		}
		SQL sqlrepay = SQL.begin().sql("select o from Interest o where o.caseId = ? order by o.wcsDate desc",caseId).end();
		this.makePager(sqlrepay);
		this.setTransientVar("caseId", caseId);
		return success();
	}

	public Object actPreAdd() {
		String token = Helper.genToken(this.getUserId(), "AddObDataSelector");
		setTransientVar("token", token);
		return success();
	}

	public Object actAdd() {
		final Double approvedPrincipal = request("approvedPrincipal").doubleValue();
		final Double approvedInterest = request("approvedInterest").doubleValue();
		final Double approvedODI = request("approvedODI").doubleValue();
		final Double approvedCharge = request("approvedCharge").doubleValue();
		final String approvedDate = request("approvedDate").stringValue();
		final String caseid = request("caseid").stringValue();
		final String contractNo = request("contractNo").stringValue();
		final String ncaWriteoffFlag = request("ncaWriteoffFlag").stringValue();
		final String writeOffReason = request("writeOffReason").stringValue();
		final String strApprovedDate = approvedDate.replaceAll("-", "");
		final String requestUserID = this.getUserId();
		final String reqeustUserName = this.getUserName();
		final String remark=request("remark").stringValue();

		try{
			HibernateTemplateEx.getInstance().runInTransaction(
					new HibernateRunnable() {
						public Object doInHibernate(Session session)
								throws HibernateException {
							writeoffService.SMEwriteOff(caseid,contractNo, requestUserID,
									reqeustUserName, approvedPrincipal,
									approvedInterest, approvedODI,
									approvedCharge, strApprovedDate,
									ncaWriteoffFlag, writeOffReason, remark);
							return null;
						}
					});
		}
		catch (Exception e) {
			logger.error("处理异常："+e.getMessage(), e);
			this.setTransientVar("type", "fail");
			return success();
		}
		this.setTransientVar("type", "save");
		return success();
	}

	// 更新前方法进入
	public Object actPreUpdate() {
		String token = Helper.genToken(this.getUserId(), "AddObDataSelector");
		setTransientVar("token", token);
		String tableId = request("tableId").stringValue();
		DataSelectorTable selTable = (DataSelectorTable) HibernateTemplateEx
				.getInstance().get(DataSelectorTable.class, tableId);

		this.setTransientVar("table", selTable);
		return success();
	}

	// 查找核销材料
	public void actFindUpload() {
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
		String strSql = "select CASE_ID from CM_ATTACHMENT where CASE_ID = '"+ caseId +"' and CONTRACT_NO ='"+contractNo+"' and ATMT_TYPE='0018'";
		SQL sql = SQL.begin().sql(strSql).end();
		List list = JdbcTemplateEx.getInstance().find(sql);
		if(list!=null && list.size()>0){
			setTransientVar("ajaxString",true);
		}else{
			setTransientVar("ajaxString",false);
		}
	}

	public Object actUpdate() {
		String pageToken = request("token").stringValue();
		if (!Helper
				.isTokenOk(pageToken, this.getUserId() + "AddObDataSelector"))
			throw Exceptions.code("PageTokenError");

		return actQuery();
	}

	public Object actCmsWriterOff() {
		String caseId = request("caseid").stringValue();
		String contractNo = request("contractNo").stringValue();
		if(caseId!=null && !"".equals(caseId)){
			//根据caseid和合同号查询汇总信息
			SQL hql = SQL.begin().sql("from ContractSum where caseId=?",caseId)
					.sql(" and contractNo=?",contractNo).end();
			ContractSum csn = (ContractSum)HibernateTemplateEx.getInstance().findOneByHql(hql);
			if(csn!=null){
				this.setTransientVar("caseSum", csn);
				/**
				 * 核销前费用改为：核销前费用 = 催收工本费		by wusj 【核销收费计算逻辑调整需求】 2022年2月
				 */
				/*String businessDate = DateUtils.getBusinessDate("dd","0001");
				BigDecimal eTCharge = TaskHelper.getContractEtCharge(csn);//提前还款手续费
				BigDecimal litiFee = new SMEContentMapGenerator(caseId,contractNo).getLitiFee();// 诉讼费
				//根据caseid和合同号查询收车登记信息
//				SQL repossEntryhql = SQL.begin().sql("from RepossEntry where caseId=?",caseId)
//						.sql(" and contractNo=?",contractNo).end();
				RepossEntry ry = RepossHelper.getInstance().getRepossByContractNo(caseId, contractNo);
						//(RepossEntry)HibernateTemplateEx.getInstance().findOneByHql(repossEntryhql);
				BigDecimal parkingFee=new BigDecimal(0);//停车费
				if(ry!=null && ry.getParkingFee()!= null){
					parkingFee = new BigDecimal(ry.getParkingFee());
				}


				BigDecimal chargeAmt  = parkingFee.add(csn.getOdChargeAmt()).add(litiFee).add(eTCharge);
				chargeAmt = chargeAmt.setScale(2, BigDecimal.ROUND_HALF_UP);
				this.setTransientVar("ChargeAmt", chargeAmt);*/
			}
		}

		Date bizDate = SchedulerService.getBizDate("0001");
		String bizDateStr = DateUtils.format(bizDate, "yyyy-MM-dd");
		this.setTransientVar("bizDateStr",bizDateStr);

		return success();
	}

	public Object actRemove() {
		final String tableId = request("tableId").stringValue();

		return actQuery();
	}

	public Object actExportWriteOff() throws UnsupportedEncodingException {
		String contractNo = request("contractNo").stringValue();
		String customName = URLDecoder.decode(getRequest().getParameter("customName"),"UTF-8");
		String writeOffFlag = request("writeOffFlag").stringValue();
		String loanClassificationDsc = request("loanClassificationDsc").stringValue();
		String cityRegion = request("cityRegion").stringValue();
		String stateNme = URLDecoder.decode(getRequest().getParameter("stateNme"),"UTF-8");
		String cityNme = URLDecoder.decode(getRequest().getParameter("cityNme"),"UTF-8");
		String lnclsOverdue = request("lnclsOverdue").stringValue();
		String lnclsOperator = request("lnclsOperator").stringValue();
		String createDateOperator = request("createDateOperator").stringValue();
		String writeOffCreateDate = request("writeOffCreateDate").stringValue();
		SQL sql = writeoffService.getSMEWriteOffDataSQL(contractNo,writeOffFlag,customName,loanClassificationDsc,cityRegion,stateNme,cityNme,lnclsOverdue,lnclsOperator,createDateOperator,writeOffCreateDate);
		List caseList = JdbcTemplateEx.getInstance().find(sql);
		String businessDate = DateUtils.getBusinessDate("dd","0001");
		for (int i = 0; i < caseList.size(); i++) {
			Map caseMap = (Map) caseList.get(i);
			String cn = caseMap.get("contractNo").toString();
			Object tc= caseMap.get("total_collection_charge");
			String hql ="from ContractSum cs where cs.contractNo = '"+ cn +"'";
			List<ContractSum> cList = HibernateTemplateEx.getInstance().find(hql);
			if(cList!=null && cList.size()>0){
				ContractSum csn = (ContractSum)cList.get(0);
				/*BigDecimal eTCharge = new BigDecimal(0);		// 00016 Early Payout Charges
				BigDecimal litiFee = new SMEContentMapGenerator(csn.getCaseId(),csn.getContractNo()).getLitiFee();
				Double parkingFee=0D;
				if(tc!=null && !"".equals(tc)){
					parkingFee = Double.parseDouble(tc+"");
				}
				double cChage = parkingFee+csn.getOdChargeAmt().doubleValue()+litiFee.doubleValue();*/
				if(!"24".equals(csn.getRequestStatusCde())&&!"25".equals(csn.getRequestStatusCde())){
					/*if(csn.getCurrRentalId()!=null){
						SQL ETChargesql = null;
						if(businessDate.equals(csn.getPaymentDD())){
					        ETChargesql = SQL.begin().sql("SELECT ras.principal_outstanding_amt amount")
					                .sql(" FROM rental_amortization_schedule ras")
					                .sql(" WHERE ras.contract_id=?", csn.getContractId())
					                .sql(" and ras.rental_id=?",csn.getCurrRentalId()+1).end();
					    }else{
					    	ETChargesql = SQL.begin().sql("SELECT ras.principal_outstanding_amt amount")
							        .sql(" FROM rental_amortization_schedule ras")
							        .sql(" WHERE ras.contract_id=?", csn.getContractId())
							        .sql(" and ras.rental_id=?",csn.getCurrRentalId()).end();
					    }
					    Map ETChargeMap = JdbcTemplateEx.getInstance().findFirst(ETChargesql);
					    if (ETChargeMap != null) {
					        eTCharge = ((BigDecimal) ETChargeMap.get("amount")).multiply(new BigDecimal(0.05));
					    }
					    eTCharge=eTCharge.setScale(2, BigDecimal.ROUND_HALF_UP);
					}*/
				}else{
					caseMap.put("od_Penalty_Amt", 0);
				}
				/*caseMap.put("total_et_charge", eTCharge);
				caseMap.put("total_collection_charge", cChage);*/
			}
		}
		List<String> titleList = new ArrayList<String>();
		titleList.add("合同号");
		titleList.add("损失本金");
		titleList.add("进入待核销日期");
		titleList.add("到期利息");
		titleList.add("逾期罚息");

		titleList.add("提前结清补偿金");
		titleList.add("催收费用");
		titleList.add("合同手续费");
		titleList.add("核销原因");
		titleList.add("是否建议停止核销以后的催收行动");
		titleList.add("申请号");
		titleList.add("借款人");
		titleList.add("逾期天数");
		titleList.add("五级分类");
		titleList.add("收车状态");
		titleList.add("ABS标识");
		titleList.add("放款日期");
		titleList.add("放款金额");
		titleList.add("五级分类逾期天数");
		/*titleList.add("本批次申请核销本金金额数据");
		titleList.add("本月累计以及通过核销申请的本金金额");
		titleList.add("申请日期");
		titleList.add("预留位置给资产处置委员会");
		*/
		try {
			exportPreChargeListFile(this, titleList, caseList,"WriteOffList_");
		} catch (Exception e) {
			Exceptions.source(e);
			e.printStackTrace();
		}

		return success();
	}

	/*// 导出核销管理台账
	public Object actExportAccount() {
		String currentDate = DateUtils.getBusinessDate("0001").toString();
		String[] caseIds = request("caseIdList").stringArrayValue();
		SQL sql = writeoffService.getWriteoffExport(currentDate);
		if(caseIds != null && caseIds.length > 0){
		StringBuilder sBuilder = new StringBuilder();
		sBuilder.append(" where WO.CASE_ID in (");
		for(String caseId:caseIds){
			sBuilder.append(",").append(caseId);
		}
		sBuilder.append(")");
		String caseIdString = sBuilder.toString();
		caseIdString = caseIdString.replaceFirst(",", "");
		sql = SQL.begin().sql(sql).sql(caseIdString).end();
		}
		
		List caseList = JdbcTemplateEx.getInstance().find(sql);
		List<String> titleList = new ArrayList<String>();
		titleList.add("合同号");
		titleList.add("借款人/公司名称");
		titleList.add("贷款发放日");
		titleList.add("贷款期限（月）");
		titleList.add("贷款逾期日");
		titleList.add("核准的核销日");
		titleList.add("核准的核销本金");
		titleList.add("核准的核销应收利息");
		titleList.add("核准的手续费收入");
		titleList.add("至核销日已计提的贷款损失准备");
		titleList.add("核销类型");
		titleList.add("逾期日至报告日的天数");
		titleList.add("至报告日/回收日，核销后应收表外利息余额");
		titleList.add("至报告日已发生的催收费用");
		titleList.add("核销后欠款回收日");
		titleList.add("核销后回收金额");
		titleList.add("本金");
		titleList.add("利息");
		titleList.add("手续费");
		titleList.add("其它收入");
		titleList.add("减免类型");
		titleList.add("减免金额");
		titleList.add("减免时间");
		titleList.add("减免百分比(%)");
		titleList.add("申请人");
		titleList.add("月供ID");
		titleList.add("费用类型");
		titleList.add("审批状态");
		titleList.add("同步状态");
		

		try {
			exportPreChargeListFile(this, titleList, caseList,"WriteOffAccount_");
		} catch (Exception e) {
			Exceptions.source(e);
			e.printStackTrace();
		}

		return success();
	}
	*/

	//导出核销台帐
	public Object actExportAccount() {
		String[] caseIds = request("caseIdList").stringArrayValue();
		String writeOffStartDate = request("writeOffStartDate").stringValue();
		String writeOffEndDate = request("writeOffEndDate").stringValue();
		try{
			ByteArrayOutputStream out = WriteoffExportHandler.getInstance().export(caseIds,writeOffStartDate,writeOffEndDate);//核销台帐文件生成
			ByteArrayInputStream in = new ByteArrayInputStream(out.toByteArray());
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			downLoadFileToPC(in, "WriteOffAccount_"+sdf.format(Calendar.getInstance().getTime())+".xls");
			this.setTransientVar("type","save");
		}
		catch(Exception ex){
			ex.printStackTrace();
			this.setTransientVar("type","fail");
		}

		return finish();
	}
	private void downLoadFileToPC(InputStream in, String fileName) throws IOException{

		this.setContentType("application/vnd.ms-excel;charset=GBK");
		this.setHeader("Content-disposition", "attachment;filename=" + fileName);
		OutputStream out=null;
		try {
			byte[]  b=new byte[1024];
			int cnt =0;
			out=getResponse().getOutputStream();
			while(true){
				cnt = in.read(b);
				if(cnt == -1) break;
				out.write(b, 0, cnt);
			}
		} finally {
			if(in != null) in.close();
			if(out!=null)
				out.close();
		}

	}

	public static synchronized void exportPreChargeListFile(
			SMEWriteOffWebAction webAction, List titleList, List contentList,String fileTitle)
			throws Exception {
		File pathFile = new File(WorkbenchConfig
				.getWorkbenchPath(ChargeOffHelper.EXPORT_FILE_PATH));
		if (!pathFile.isDirectory() || !pathFile.exists())
			pathFile.mkdirs();
		File caseFile = null;
		try {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			String fileName = fileTitle+ sdf.format(Calendar.getInstance().getTime()) + ".csv";
			caseFile = new File(pathFile, fileName);

			if (caseFile.exists())
				caseFile.delete();

			writeFile(caseFile, titleList, contentList);
			downloadToPC(webAction, caseFile);
		} catch (Exception e) {
			logger.error(e);
			throw e;
		} finally {
			if (caseFile != null && caseFile.exists()) {
				try {
					caseFile.delete();
				} catch (Exception ex) {
					logger.error(ex);
				}
			}
		}
	}

	public static synchronized void exportCollRec(SMEWriteOffWebAction webAction,
												  List contentList) throws Exception {
		File pathFile = new File(WorkbenchConfig
				.getWorkbenchPath(ChargeOffHelper.EXPORT_FILE_PATH2));
		if (!pathFile.isDirectory() || !pathFile.exists())
			pathFile.mkdirs();
		File caseFile = null;
		try {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			String fileName = "collRecords_"
					+ sdf.format(Calendar.getInstance().getTime()) + ".csv";
			caseFile = new File(pathFile, fileName);

			if (caseFile.exists())
				caseFile.delete();

			writeFile(caseFile, null, contentList);
			downloadToPC(webAction, caseFile);
		} catch (Exception e) {
			logger.error(e);
			throw e;
		} finally {
			if (caseFile != null && caseFile.exists()) {
				try {
					caseFile.delete();
				} catch (Exception ex) {
					logger.error(ex);
				}
			}
		}
	}

	public static void writeFile(File file, List titleList, List contentList)
			throws Exception {
		FileWriter fw = null;
		CSVWriter write = null;
		try {
			fw = new FileWriter(file);
			write = new CSVWriter(fw);

			if (titleList != null)
				write.writeln(titleList);
			for (Iterator iter = contentList.iterator(); iter.hasNext();) {
				Object row = iter.next();
				if (row instanceof Map) {
					Map map = (Map) row;
					write.writeln(StringUtils.MapToStringArr(map));
				} else if (row instanceof String) {
					String line = (String) row;
					write.writeln(line);
				}
			}
		} catch (Exception e) {
			throw e;
		} finally {
			if (write != null) {
				try {
					write.close();
				} catch (Exception ex) {
					logger.error(ex);
				}
			}
			if (fw != null) {
				try {
					fw.close();
				} catch (Exception ex) {
					logger.error(ex);
				}
			}
		}
	}

	public static void downloadToPC(SMEWriteOffWebAction webAction, File caseFile)
			throws Exception {
		webAction.setContentType("text/plain;charset=GBK");
		webAction.setHeader("Content-disposition", "attachment;filename="
				+ caseFile.getName());
		FileInputStream in = null;
		OutputStream out = null;
		try {
			in = new FileInputStream(caseFile);
			byte[] b = new byte[1024];
			int cnt = 0;
			out = webAction.getResponse().getOutputStream();
			while (true) {
				cnt = in.read(b);
				if (cnt == -1)
					break;
				out.write(b, 0, cnt);
			}
		} finally {
			if (in != null)
				in.close();
			if (out != null)
				out.close();
		}
	}

	public Object actExportRecords() throws IOException {
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
		//根据caseid和合同号查询汇总信息
		SQL hql = SQL.begin().sql("from ContractSum where caseId=?",caseId)
				.sql(" and contractNo=?",contractNo).end();
		ContractSum caseSum = (ContractSum)HibernateTemplateEx.getInstance().findOneByHql(hql);
		WriteoffService ws = new WriteoffService();
		List collectActionList = ws.getCollectRecords(caseId);
		List collectList = this.formatCollectionRecord(collectActionList);
		if (collectList == null) {
			collectList = new ArrayList();
		}
		List wcsList = ws.getWCSCollectRecords(caseSum.getContractId());
		List wcsContentList = this.formatCollectionRecord(wcsList);

		Map titleMap = new LinkedHashMap();
		titleMap.put("title", "催收记录、诉讼事件、外包行动记录");
		collectList.add(0, titleMap);
		Map nameMap = new LinkedHashMap();
		nameMap.put("title", "客户姓名:");
		//TODO 
		//nameMap.put("客户姓名", caseSum.getBpMain().getBusinessPartnerNme());
		collectList.add(1, nameMap);
		Map contactMap = new LinkedHashMap();
		contactMap.put("title", "合同号:");
		contactMap.put("合同号", caseSum.getContractNo());
		collectList.add(2, contactMap);
		Map collectTitleMap = new LinkedHashMap();
		collectTitleMap.put("催收记录", "催收记录:");
		collectList.add(3, collectTitleMap);
		if (wcsContentList != null && wcsContentList.size() > 0) {
			Map agentTitleMap = new LinkedHashMap();
			collectList.add(new LinkedHashMap());
			agentTitleMap.put("CMS历史记录", "CMS历史记录");
			collectList.add(agentTitleMap);

			collectList.addAll(wcsContentList);
		}

		try {
			exportCollRec(this, collectList);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return success();
	}

	private List<String> formatCollectionRecord(List collectionRecords) {
		List formatedList = new ArrayList<String>();
		if (collectionRecords != null && collectionRecords.size() > 0) {
			Map title = getMapTitle(collectionRecords);
			collectionRecords.add(0, title);
			String titleStr = (String) title.get("0");
			formatedList.add(titleStr);
			for (int i = 1; i < collectionRecords.size(); i++) {
				Map row = (Map) collectionRecords.get(i);

				String rowStr = (String) row.get(titleStr);
				while (rowStr.length() > 50) {
					String row1Str = org.apache.commons.lang.StringUtils.left(
							rowStr, 50);
					Map row1 = new HashMap<String, String>();
					row1.put(titleStr, rowStr);
					formatedList.add(row1Str);
					rowStr = org.apache.commons.lang.StringUtils.right(rowStr,
							rowStr.length() - 50);
				}
				Map rowlast = new HashMap<String, String>();
				rowlast.put(titleStr, rowStr);
				formatedList.add(rowStr);
			}
		}
		return formatedList;
	}

	// 把各个标题提取出来作为记录的标题行
	private Map getMapTitle(List list) {
		Map map = null;
		if (list != null && list.size() > 0) {
			map = (Map) list.get(0);
		} else {
			return new LinkedHashMap();
		}
		Iterator iterator = map.keySet().iterator();
		Map titleMap = new LinkedHashMap();
		String title = null;
		int i = 0;
		while (iterator.hasNext()) {
			title = (String) iterator.next();
			if ("".equals(title.trim()) || "NONE".equals(title.trim()))
				if (titleMap.containsKey("'")) {
					title = "' ";
				} else {
					title = "'";
				}
			titleMap.put(String.valueOf(i), title);
			i++;
		}
		return titleMap;
	}

	// TODO 核销台账导出页面
	public Object actPreExportAccount() {
		String contractNo = request("contractNo").stringValue();
		String customName = request("customName").stringValue();

		SQL sqlData = writeoffService.getSMEWriteoffSQL(contractNo,customName);
		this.makePager_SQL(sqlData);

		this.loadDsMeta();
		return finish();
	}

	// TODO 核销台账导出页面
	public Object actPreSelectAccount() {

		return finish();
	}


	// TODO 核销台账导出页面
	public Object actPreExportAccountForgoback() {
		String contractNo = request("contractNo").stringValue();
		String customName = request("customName").stringValue();

		SqlBuilder sb = SQL.begin();
		sb.sql("SELECT wo.writeoff_id writeoffId,wo.status status,cc.CASE_ID as caseId,decode(wo.WRITE_OFF_FLAG,'Y','已核销') as writeOffFlag,wo.NCA_WRITEOFF_FLAG as ncaWriteoffFlag,cc.write_off_reason as writeOffReason,cc.display_flag as collectionStatus, " +
				"wo.contractNo,wo.customerName,cc.REGION_CDE as CityRegion,cc.STATE_NME AS stateNme,cc.city_nme AS cityNme," +
				"CC.FINANCED_AMT as FinancedAmt,CC.OVERDUE_DD as overdueDD,wo.CMS_PACKAGE_PRINCIPAL as cmsPackagePrincipal,wo.CMS_PACKAGE_INTEREST as cmsPackageInterest," +
				"wo.CMS_PACKAGE_CHARGE as cmsPackageCharge,wo.PACKAGE_PRINCIPAL as packagePrincipal,wo.PACKAGE_INTEREST as packageInterest,wo.PACKAGE_CHARGE as packageCharge," +
				"wo.WCS_INTEREST wcsInterest,wo.WCS_CHARGE as wcsCharge from BD_WRITEOFFS wo " +
				"LEFT JOIN CM_CASE_SUM cc ON wo.case_id=cc.case_id " +
				" WHERE wo.write_off_flag ='Y' and cc.DISPLAY_FLAG!='N'  and cc.SME_FLAG = 'Y' and wo.case_id in (select case_id from BD_WRITEOFFS_HIS) ");
		if(contractNo!=null && !"".equals(contractNo)){
			sb.sql(" and wo.contractNo like ?","%"+contractNo.trim()+"%");
		}
		if(customName!=null && !"".equals(customName)){
			sb.sql(" and wo.customerName like ?","%"+customName.trim()+"%");
		}
		sb.sql(" order by wo.CMSWRITEOFFDATE desc");

		SQL sqlUserStr = sb.end();
		this.makePager_SQL(sqlUserStr);

		this.loadDsMeta();
		return finish();
	}

	public Object actUpdateStatus() {
		String writeoffId = request("writeoffId").stringValue();
		Writeoffs writeoff = (Writeoffs) EntityManager.get(Writeoffs.class,
				writeoffId);
		writeoff.setStatus(request("writeoffStatus").stringValue());
		this.setTransientVar("type", "saved");

		return success();
	}

	public Object actPreUpdateStatus() {
		String writeoffId = request("writeoffId").stringValue();
		Writeoffs writeoff = (Writeoffs) EntityManager.get(Writeoffs.class,
				writeoffId);
		String status = writeoff.getStatus();
		this.setTransientVar("status", status);
		return finish();
	}

	//查询核销待复核案件
	public Object actGetCheckList(){
		String sqlStr="select bw.writeoff_id writeoffId,bw.case_id caseId,bw.contractno contractNo,bw.customername customerName,bw.write_off_flag writeoffFlag,bw.remark remark," +
				"bw.approved_date approvedDate,bw.apply_pricipal applyPricipal,bw.apply_interest applyInterest,bw.apply_penalty applyPenalty,bw.apply_charge applyCharge," +
				"bw.userid userId,bw.NCA_WRITEOFF_FLAG ncaWriteoffFlag,ccs.write_off_reason writeoffReason,ccs.overdue_dd overdueDD,lc.LOAN_CLASSIFICATION_DSC loanClassificationDsc,ccs.abs_flag absFlag " +
				"from BD_WRITEOFFS bw join th_ru_task  trt  on trt.case_id=bw.case_id and trt.task_category_id='PRE_SMEOFF' and trt.closed_time is null and bw.write_off_flag='P' " +
				"LEFT JOIN CM_CASE_SUM ccs ON bw.case_id=ccs.case_id LEFT JOIN CONTRACT ct ON ccs.CONTRACT_ID=CT.CONTRACT_ID LEFT JOIN LOAN_CLASSIFICATION_CODE lc ON ct.LOAN_CLASSIFICATION_CDE=LC.LOAN_CLASSIFICATION_CDE WHERE CCs.DISPLAY_FLAG!='N' and CCS.SME_FLAG = 'Y'";
		SQL sql=SQL.begin().sql(sqlStr).end();
		List list = JdbcTemplateEx.getInstance().find(sql);
		this.setTransientVar("checkList", list);
		return finish();
	}
	//按查询条件查询 核销案件
	public Object actQueryCheck(){
		String customName = request("customName").stringValue();
		String contractNo = request("contractNo").stringValue();
		String writeoffReason = request("writeoffReason").stringValue();
		SQL sqlData = WriteoffService.getSMECheckWriteoffSQL(contractNo,customName,writeoffReason);
		List list = JdbcTemplateEx.getInstance().find(sqlData);
		this.setTransientVar("checkList", list);
		this.setTransientVar("customName", customName);
		this.setTransientVar("contractNo", contractNo);
		this.setTransientVar("writeoffReason", writeoffReason);
		return finish();
	}
	//复核拒绝
	public Object actCheckReject(){
		String writeoffIds=this.request("sendData").stringValue();
		String selectAll=request("selectAll").stringValue();
		String rejectReason=request("rejectReason").stringValue();
		if("_cancel".equals(selectAll)){
			selectAll = null;
		}

		String currUserId = this.getUserId();
		List<String> writeoffIdList=null;
		if(selectAll==null||"_page".equals(selectAll)){//Select part not all
			writeoffIds=this.request("sendData").stringValue();
			if(writeoffIds!=null){
				writeoffIdList=Arrays.asList(writeoffIds.split(";"));
			}
		}
		List<String> errorlist=WriteoffService.SMEbatchRejectCheck(writeoffIdList, currUserId,rejectReason);
		this.setTransientVar("errorlist", errorlist);
		return actGetCheckList();
	}
	//复核通过
	public Object actCheckPass(){
		String writeoffIds=this.request("sendData").stringValue();
		String selectAll=request("selectAll").stringValue();
		if("_cancel".equals(selectAll)){
			selectAll = null;
		}

		String currUserId = this.getUserId();
		List<String> writeoffIdList=null;
		if(selectAll==null||"_page".equals(selectAll)){//Select part not all
			writeoffIds=this.request("sendData").stringValue();
			if(writeoffIds!=null){
				writeoffIdList=Arrays.asList(writeoffIds.split(";"));
			}
		}
		List<String> errorlist=WriteoffService.SMEbatchPassCheck(writeoffIdList, currUserId);
		this.setTransientVar("errorlist", errorlist);
		return actGetCheckList();
	}

	public Object actRepayAndBreakList(){
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();

		SQL sqlwf = SQL.begin().sql("select w from Writeoffs w where w.caseId = ? and contractno = ? ",caseId,contractNo).end();
		List wfList = HibernateTemplateEx.getInstance().findByHQL(sqlwf);
		if(wfList!=null && wfList.size()>0){
			Writeoffs wf = (Writeoffs)wfList.get(0);
			this.setTransientVar("writeoffs", wf);
			SQL sqlfa = SQL.begin().sql("select f.ACTUAL_RTE*1.5 as INTEREST_RTE from FINANCIAL_AGREEMENT f where f.CONTRACT_ID=?",wf.getContractId()).end();
			List faList = JdbcTemplateEx.getInstance().find(sqlfa);
			if(faList!=null && faList.size()>0){
				this.setTransientVar("interest_rte", faList.get(0));
			}
		}
		SQL sqlrepay = SQL.begin().sql("select t.*,rownum from (")
				.sql(" select cs.case_id as case_id, fw.id as id ,fw.waive_amt as amt,fw.proposer as user_id,fw.writeoff_status as flag,wh.operate_time as tme,cs.business_partner_nme as nme,wh.ID as hisId,'减免' as type,'JM' as typeEN,wh.status as status,wh.goback_user as goback_user,wh.goback_time as goback_time ")
				.sql(" from BD_WRITEOFFS_HIS wh,BD_FEE_WAIVEOFF fw,CM_CASE_SUM cs where wh.case_id=cs.case_id and fw.case_id=cs.case_id and WH.WAIVEOFF_ID=FW.ID and cs.case_id=?",caseId).sql(" and cs.contract_no=?",contractNo)
				.sql(" union " )
				.sql(" select cs1.case_id as case_id,RE.ENTRY_ID as id,RE.REPAYMENT_AMT as amt,re.user_id as user_id,re.entry_flag as flag,wh1.operate_time as tme,repayment_pnme as nme,wh1.ID as hisId,'入账' as type,'RZ' as typeEN,wh1.status as status,wh1.goback_user as goback_user,wh1.goback_time as goback_time " )
				.sql(" from bd_repay_entry re,CM_CASE_SUM cs1,bd_writeoffs_his wh1 where wh1.case_id=CS1.CASE_ID and re.case_id = cs1.case_id and WH1.WAIVEOFF_ID=RE.ENTRY_ID and cs1.case_id=?",caseId ).sql(" and cs1.contract_no=?",contractNo)
				.sql(" ) t order by tme").end();
		List repayList = JdbcTemplateEx.getInstance().find(sqlrepay);



		//获取write of info
		this.setTransientVar("repayList", repayList);
		this.setTransientVar("caseId", caseId);
		return success();

	}

	public Object actGoback(){
		String arrHisId = request("arrHisId").stringValue();
		final String userId = this.getUserId();
		String hisId="";
		String [] arrHisIdArr = null;
		if(arrHisId!=null){
			hisId = arrHisId.split(";")[0];
			arrHisIdArr = arrHisId.split(";");
		}
		final String hisIdFinal = hisId;
		SQL sql = SQL.begin().sql("select * from BD_WRITEOFFS_HIS where id=?",hisId).end();
		List writeOffsHisList = JdbcTemplateEx.getInstance().find(sql);
		if(writeOffsHisList==null||writeOffsHisList.size()==0){
			return success();
		}

		Map map = (Map) writeOffsHisList.get(0);
		final String caseId = (String)map.get("case_id");

		final Double  packagePrincipal = Double.parseDouble(((BigDecimal )map.get("package_principal")).toString());
		final Double  packageInterest = Double.parseDouble(((BigDecimal )map.get("package_interest")).toString());
		final Double  packageCharge = Double.parseDouble(((BigDecimal )map.get("package_charge")).toString());
		final Double  wcsInterest =Double.parseDouble(( (BigDecimal )map.get("wcs_interest")).toString());
		final Double  wcsCharge=Double.parseDouble(((BigDecimal )map.get("wcs_charge")).toString());
		final String contractId = ((BigDecimal)map.get("contract_id")).toString();
		final long contractIdLong = Long.parseLong(contractId);
		final Date revDate = (Date)map.get("operate_time");

		String arrIdStr = request("arrId").stringValue();
		String arrTypeEnStr = request("arrTypeEn").stringValue();
		String [] arrId = null;
		String [] arrTypeEn = null;
		if(arrIdStr!=null){
			arrId = arrIdStr.split(";");
		}
		if(arrTypeEnStr!=null){
			arrTypeEn = arrTypeEnStr.split(";");
		}
		final String [] arrTypeEnFinal = arrTypeEn;
		final String [] arrIdFinal = arrId;
		final String [] arrHisIdFinal = arrHisIdArr;
		final Date bizDate = DateUtils.getBusinessDate("0001");
		final Date preBizDate = DateUtils.getPreBusinessDate("0001");
		HibernateTemplateEx.getInstance().runInTransaction(
				new HibernateRunnable() {
					public Object doInHibernate(Session session)
							throws HibernateException {


						for(int i = 0;i<arrTypeEnFinal.length;i++){
							if("RZ".equals(arrTypeEnFinal[i])){
								RepayEntryWriteOff repayEntry = (RepayEntryWriteOff) HibernateTemplateEx.getInstance().get(RepayEntryWriteOff.class, arrIdFinal[i]);
								String entryId = repayEntry.getEntryId();
								SQL  sql = SQL.begin().sql("from RepayEntryDetail where entryId=?",entryId).end();
								List list = HibernateTemplateEx.getInstance().findByHQL(sql);
								for(int j=0;j<list.size();j++){
									RepayEntryDetail red = (RepayEntryDetail)list.get(j);
									String eventKey = "";
									if("1".equals(red.getRepaymentType())){
										eventKey = "RECEIPTSREVERSALBJ";
									}else if("2".equals(red.getRepaymentType())){
										eventKey = "RECEIPTSREVERSALPLX";
									}else if("3".equals(red.getRepaymentType())){
										eventKey = "RECEIPTSREVERSALHXLX";
									}else if("4".equals(red.getRepaymentType())){
										eventKey = "RECEIPTSREVERSALPFEE";
									}else if("5".equals(red.getRepaymentType())){
										eventKey = "RECEIPTSREVERSALHXFEE";
									}

									//产生撤销减免的会计事件
									AccEventCodeService.getInstance().glInterface(Long.parseLong(contractId),bizDate , null, red.getRepaymentAmt(), eventKey, null);
								}
								//产生会计事件
							}else if("JM".equals(arrTypeEnFinal[i])){
								FeeWaiveoff feeWaiveoff = (FeeWaiveoff)HibernateTemplateEx.getInstance().get(FeeWaiveoff.class, arrIdFinal[i]);
								String eventKey = "";
								if("4".equals(feeWaiveoff.getWaiveType())){
									eventKey="WAIVEOFFCANCELBJ";
								}else if("5".equals(feeWaiveoff.getWaiveType())){
									eventKey="WAIVEOFFCANCELPLX";
								}else if("6".equals(feeWaiveoff.getWaiveType())){
									eventKey="WAIVEOFFCANCELPFEE";
								}else if("7".equals(feeWaiveoff.getWaiveType())){
									eventKey="WAIVEOFFCANCELHXLX";
								}else if("8".equals(feeWaiveoff.getWaiveType())){
									eventKey="WAIVEOFFCANCELHXFEE";
								}
								//产生撤销减免的会计事件
								AccEventCodeService.getInstance().glInterface(Long.parseLong(feeWaiveoff.getContractId()),bizDate , null, feeWaiveoff.getWaiveAmt(), eventKey, null);
							}
							//更新历史状态
							WriteoffsHis writeoffsHis = (WriteoffsHis)HibernateTemplateEx.getInstance().get(WriteoffsHis.class, arrHisIdFinal[i]);
							writeoffsHis.setStatus("Y");
							writeoffsHis.setGobackUser(userId);
							writeoffsHis.setGobackTime(DateUtils.getBusinessTimestamp("0001"));
							WriteoffAmtHis writeoffAmtHis = (WriteoffAmtHis)HibernateTemplateEx.getInstance().get(WriteoffAmtHis.class, arrHisIdFinal[i]);
							writeoffAmtHis.setStatus("Y");
							HibernateTemplateEx.getInstance().saveOrUpdate(writeoffsHis);
							HibernateTemplateEx.getInstance().saveOrUpdate(writeoffAmtHis);
/*								SQL sqlStr = SQL.begin().sql("update BD_WRITEOFFS_HIS set status='Y' where id=?",arrHisIdFinal[i]).end();
								
								jdbcInstance.update(sqlStr);*/
						}
						//插入log
/*							SQL sql1 = SQL.begin().sql("insert into WRITEOFFS_LOG values (?,?,?,?)",caseId,hisIdFinal,userId,bizDate).end();
							jdbcInstance.update(sql1);*/
						WriteoffsLog writeoffsLog = new WriteoffsLog();
						writeoffsLog.setCaseId(caseId);
						writeoffsLog.setWaiveoffId(hisIdFinal);
						writeoffsLog.setUserId(userId);
						writeoffsLog.setOperateTime(DateUtils.getBusinessTimestamp("0001"));
						HibernateTemplateEx.getInstance().save(writeoffsLog);
//							int a=1/0;
						//利息补算
/*							sql1 = SQL.begin().sql("select * from BD_WRITEOFFS where case_id=?",caseId).end();
							List list = jdbcInstance.find(sql1);*/
						SQL sql1 = SQL.begin().sql("from Writeoffs where caseId=? and contract_id = ? ",caseId,contractId).end();
						List list = HibernateTemplateEx.getInstance().findByHQL(sql1);
						Writeoffs writeoffs = (Writeoffs)list.get(0);
//							Map mapwos = (Map)list.get(0);
						WriteoffService ws = new WriteoffService();

						Double insterest = ws.calcIntreast(contractIdLong, packagePrincipal, packageInterest, wcsInterest, bizDate, revDate,writeoffs.getNcaWriteoffDate(),writeoffs.getNcaWriteoffFlag(),arrTypeEnFinal[0]);
						//利息入账会计事件生成
						if(insterest>0){
							AccEventCodeService.getInstance().glInterface(Long.parseLong(contractId),bizDate , null, insterest, "WRITEOFFINTEREST", null);
						}
						//insterest = insterest + wcsInterest;
						//记录利息计算历史
						ws.addIntreastHis(caseId, Long.parseLong(contractId), packageCharge, packageInterest, packagePrincipal, insterest, preBizDate, wcsInterest);
							
							/*sql1 = SQL.begin().sql("update BD_WRITEOFFS set package_principal=? ", packagePrincipal)
									.sql(",package_interest=? ", packageInterest)
									.sql(",package_charge=? ",packageCharge )
									.sql(",wcs_interest=? " ,insterest)
									.sql(",wcs_charge=? ",wcsCharge )
									.sql("where case_id=? ",caseId).end();
							jdbcInstance.update(sql1);*/
						writeoffs.setPackagePrincipal(packagePrincipal);
						writeoffs.setPackageInterest(packageInterest);
						writeoffs.setPackageCharge(packageCharge);
						writeoffs.setWcsInterest(insterest);
						writeoffs.setWcsCharge(wcsCharge);
						HibernateTemplateEx.getInstance().saveOrUpdate(writeoffs);

						WriteoffsHisHandler.gobackRepayWriteoffsAmtHis(hisIdFinal,caseId,writeoffs.getContractno());

						return null;
					}
				});

		return actRepayAndBreakList();
	}
}
