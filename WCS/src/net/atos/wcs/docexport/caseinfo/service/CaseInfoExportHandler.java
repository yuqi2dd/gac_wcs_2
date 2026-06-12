package net.atos.wcs.docexport.caseinfo.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;

import net.atos.wcs.outsorc.helper.AgentDataLoadExportHandler;

import org.apache.commons.collections.map.ListOrderedMap;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFRichTextString;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.CellStyle;
import org.springframework.context.i18n.LocaleContextHolder;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.reui.ISortAble;

public class CaseInfoExportHandler extends EntityDao{
CellStyle titleStyle = null;
CellStyle conditionStyle = null;
CellStyle resultStyle = null;
private static CaseInfoExportHandler _inst;
private static Object _obj = new Object();
public static CaseInfoExportHandler getInstance(){
	if(_inst == null){
		synchronized (_obj) {
			if(_inst == null)
				_inst = new CaseInfoExportHandler();
		}
	}
	return _inst;
}

private List<List<String>> splitCaseIds(List<String> caseIdList){
	/*caseIdList = new ArrayList<String>();
	caseIdList.add("aa");
	caseIdList.add("bb");
	caseIdList.add("cc");
	caseIdList.add("dd");
	caseIdList.add("ee");
	caseIdList.add("ff");
	caseIdList.add("gg");
	caseIdList.add("hh");
	caseIdList.add("ii");*/
	List<List<String>> batchList = new ArrayList<List<String>>();
	List subList =new ArrayList();
	for (Iterator iterator = caseIdList.iterator(); iterator.hasNext();) {
		String caseId = (String) iterator.next();
		subList.add(caseId);
		if(subList.size()>=999) {
			batchList.add(subList);
			subList=new ArrayList();
		}
	}
	if(subList.size()>0)
		batchList.add(subList);
	return batchList;
}

public ByteArrayOutputStream export(List<String> caseIdList) throws IOException{
	List<List<String>> batchList = this.splitCaseIds(caseIdList);
		
	HSSFWorkbook book = new HSSFWorkbook();

	titleStyle = book.createCellStyle();
	titleStyle.setAlignment(HSSFCellStyle.ALIGN_CENTER);
	titleStyle.setFillForegroundColor(HSSFColor.YELLOW.index);

	ByteArrayOutputStream out = new ByteArrayOutputStream();
	int i = 0;
	List rsList = getContratList(batchList);
	HSSFSheet sheet = book.createSheet("基本信息");
	generateContractSheet(sheet, rsList);

	List connectList = getConnectInfoList(batchList);
	HSSFSheet sheet2 = book.createSheet("联系信息");
	generateConnectSheet(sheet2, connectList);

	List litiList = getLitiInfoList(batchList);
	HSSFSheet sheet3 = book.createSheet("诉讼信息");
	generateLitiSheet(sheet3, litiList);

	List courtList = getCourtList(batchList);
	HSSFSheet sheet4 = book.createSheet("法院信息");
	generateCourtSheet(sheet4, courtList);

	List feeList = getFeeList(batchList);
	HSSFSheet sheet5 = book.createSheet("费用信息");
	generateFeeSheet(sheet5, feeList);

	book.write(out);
	out.flush();
	return out;
}

public ByteArrayOutputStream SMEExport(List<String> caseIdList) throws IOException{
	List<List<String>> batchList = this.splitCaseIds(caseIdList);
	
	HSSFWorkbook book = new HSSFWorkbook();
	
	titleStyle = book.createCellStyle();
	titleStyle.setAlignment(HSSFCellStyle.ALIGN_CENTER);
	titleStyle.setFillForegroundColor(HSSFColor.YELLOW.index);
	
	ByteArrayOutputStream out = new ByteArrayOutputStream();
	int i = 0;
	List rsList = getSMEContratList(batchList);
	HSSFSheet sheet = book.createSheet("基本信息");
	generateSMEContractSheet(sheet, rsList);
	
	List connectList = getConnectInfoList(batchList);
	HSSFSheet sheet2 = book.createSheet("联系信息");
	generateConnectSheet(sheet2, connectList);
	
	List litiList = getLitiInfoList(batchList);
	HSSFSheet sheet3 = book.createSheet("诉讼信息");
	generateLitiSheet(sheet3, litiList);
	
	List courtList = getCourtList(batchList);
	HSSFSheet sheet4 = book.createSheet("法院信息");
	generateCourtSheet(sheet4, courtList);
	
	List feeList = getFeeList(batchList);
	HSSFSheet sheet5 = book.createSheet("费用信息");
	generateFeeSheet(sheet5, feeList);
	
	book.write(out);
	out.flush();
	return out;
}

	private void generateContractSheet(HSSFSheet sheet,List rsList){
		ResourceBundle bundle = ResourceBundle.getBundle("workbench_strings", LocaleContextHolder.getLocale());
		int seq = 0;
		//创建表头
		HSSFRow hssfRow = sheet.createRow((short) 0);
		String[] contractsheetList={"合同申请号","合同号","逾期天数","贷款金额","首付比例","当期期数","贷款发放日","贷款期限","未到期本金",
				"到期利息","罚息","其他费用","逾期应收款项(RMB)","全部应收款项(RMB)","省","城市","车牌号","车型","车架号","车辆品牌","经销商名称",
				"收车费","到期本金","未偿催收工本费","次期应收利息","5%提前还款手续费","委托日期","到期日期","委托事项"}; 
		for(int i=0;i<contractsheetList.length;i++){
			HSSFCell cell = hssfRow.createCell((short) seq++);
			cell.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell.setCellValue(new HSSFRichTextString(contractsheetList[i]));
		}
		int rowIndex = 1;
		for (Iterator iter = rsList.iterator(); iter.hasNext();) {
			ListOrderedMap cCell = (ListOrderedMap) iter.next();
			hssfRow = sheet.createRow((short) rowIndex++);
			generateContractRow(hssfRow, cCell);
		}
	}
	
	private void generateSMEContractSheet(HSSFSheet sheet,List rsList){
		ResourceBundle bundle = ResourceBundle.getBundle("workbench_strings", LocaleContextHolder.getLocale());
		int seq = 0;
		//创建表头
		HSSFRow hssfRow = sheet.createRow((short) 0);
		String[] contractsheetList={"车辆拥有人","合同号","逾期天数","贷款金额","首付比例","当期期数","贷款发放日","贷款期限","未到期本金",
				"到期利息","罚息","其他费用","逾期应收款项(RMB)","全部应收款项(RMB)","省","城市","车牌号","车型","车架号","车辆品牌","经销商名称",
				"收车费","到期本金","未偿催收工本费","次期应收利息","5%提前还款手续费","委托日期","到期日期","委托事项"}; 
		for(int i=0;i<contractsheetList.length;i++){
			HSSFCell cell = hssfRow.createCell((short) seq++);
			cell.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell.setCellValue(new HSSFRichTextString(contractsheetList[i]));
		}
		int rowIndex = 1;
		for (Iterator iter = rsList.iterator(); iter.hasNext();) {
			ListOrderedMap cCell = (ListOrderedMap) iter.next();
			hssfRow = sheet.createRow((short) rowIndex++);
			generateContractRow(hssfRow, cCell);
		}
	}
	
	
	
	//创建表头
	private void generateConnectSheet(HSSFSheet sheet,List rsList){
		ResourceBundle bundle = ResourceBundle.getBundle("workbench_strings", LocaleContextHolder.getLocale());
		int seq = 0;
		
		HSSFRow hssfRow = sheet.createRow((short) 0);
		String[] connectsheetList={"合同号","联系人类型","姓名","身份证号","银行卡号","手机号码","办公电话","家庭电话","催收电话","其他电话","家庭地址","Mailing地址","办公地址","户口地址","其他地址"};
		for(int i=0;i<connectsheetList.length;i++){
			HSSFCell cell = hssfRow.createCell((short) seq++);
			cell.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell.setCellValue(new HSSFRichTextString(connectsheetList[i]));
		}
		int rowIndex = 1;
		for (Iterator iter = rsList.iterator(); iter.hasNext();) {
			ListOrderedMap cCell = (ListOrderedMap) iter.next();
			hssfRow = sheet.createRow((short) rowIndex++);
			generateConnectRow(hssfRow, cCell);
		}
	}
	
	
	private void generateLitiSheet(HSSFSheet sheet,List rsList){
		ResourceBundle bundle = ResourceBundle.getBundle("workbench_strings", LocaleContextHolder.getLocale());
		int seq = 0;
		HSSFRow hssfRow = sheet.createRow((short) 0);
		String[] litisheetList={"合同号","提交债权主张时间","债权主张结果日期","	提交收款材料日期","款项到达GSAFC账户日期","款项收入系统日期","债权主张结果","	合同是否约定仲裁","一审案号",
				"诉讼/仲裁材料提交法院/仲裁委员会日期","诉讼/仲裁标的额","诉讼/仲裁本金","诉讼/仲裁利息","诉讼/仲裁罚息","诉讼/仲裁费用","取数日期","案件受理日期","第一次开庭时间（一审）","第一次开庭地点（一审）",
				"第二次开庭时间（一审）","第二次开庭地点（一审）","判决/裁决时间","调解时间","其他裁定日期","判决/裁决结果","调解结果","其他裁定内容","调解最后还款日期","调解第一次还款日期","裁判文书生效日期",
				"签收裁判文书日期","一审/仲结果明细","二审案号","上诉人","提交上诉状日期","收到上诉状日期","第一次开庭日期（二审）","第一次开庭地点（二审）","第二次开庭日期（二审）","第二次开庭地点（二审）","裁判文书生效日期","裁判签收日期",
				"判决内容","再审案号","再审申请人","提交/收到再审申请书日期","判决后需退诉讼费金额","退费申请提交法院时间","诉讼费退费入账时间","第一次开庭日期（再审）","第一次开庭地点（再审）","第二次开庭日期（再审）","第二次开庭地点",
				"再审裁决生效日期","再审裁决签收日期","再审结果明细","	裁决我司承担的公告费","	裁决我司承担的评估费","	裁决我司承担的诉讼/仲裁费","	裁决我司承担的鉴定费","裁决我司承担的保全费","裁决我司承担的其他费用",
				"裁决我司承担的执行费","裁决我司胜诉金额","申请财产保全日期","财产保全类型","采取保全措施时间","申请财产保全情况","车辆是否已被我司控制","财产保全开始日期","财产保全结束日期",
				"执行案号","执行回款入对公账户日期","裁决书申请强制执行日期","执行裁定日期","执行和解最后还款日期","执行回款调入借款人账户日期","执行和解内容","执行结果","外包公司/实际跟进人",
				"是否有贷款合同(原件)","是否有贷款合同(扫描件)","是否有车辆登记证(原件)","是否有车辆登记证(扫描件)","是否有划款凭证(原件)"};
		for(int i=0;i<litisheetList.length;i++){
			HSSFCell cell = hssfRow.createCell((short) seq++);
			cell.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell.setCellValue(new HSSFRichTextString(litisheetList[i]));
		}
		int rowIndex = 1;
		for (Iterator iter = rsList.iterator(); iter.hasNext();) {
			ListOrderedMap cCell = (ListOrderedMap) iter.next();
			hssfRow = sheet.createRow((short) rowIndex++);
			generateLitiRow(hssfRow, cCell);
		}
	}
	
	private void generateCourtSheet(HSSFSheet sheet,List rsList){
		ResourceBundle bundle = ResourceBundle.getBundle("workbench_strings", LocaleContextHolder.getLocale());
		int seq = 0;
		//创建表头
		HSSFRow hssfRow = sheet.createRow((short) 0);
		String[] courtsheetList={"合同号","法院名称","法院类型","法官名称","联系电话","法院地址","城市","区域","添加用户","添加时间","备注","法官类型","书记员/办案秘书"};
		for(int i=0;i<courtsheetList.length;i++){
			HSSFCell cell = hssfRow.createCell((short) seq++);
			cell.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell.setCellValue(new HSSFRichTextString(courtsheetList[i]));
		}
		int rowIndex = 1;
		for (Iterator iter = rsList.iterator(); iter.hasNext();) {
			ListOrderedMap cCell = (ListOrderedMap) iter.next();
			hssfRow = sheet.createRow((short) rowIndex++);
			generateCourtRow(hssfRow, cCell);
		}
	}
	private void generateFeeSheet(HSSFSheet sheet,List rsList){
		ResourceBundle bundle = ResourceBundle.getBundle("workbench_strings", LocaleContextHolder.getLocale());
		int seq = 0;
		//创建表头
		String[] feesheetList={"合同号","费用类别","金额",	"缴纳时间","缴费人","支付方式","报销状态","发票递交状态","发票递交财务时间","是否已退款","退款金额","退款时间","是否可回款","备注"};
		HSSFRow hssfRow = sheet.createRow((short) 0);
		for(int i=0;i<feesheetList.length;i++){
			HSSFCell cell = hssfRow.createCell((short) seq++);
			cell.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell.setCellValue(new HSSFRichTextString(feesheetList[i]));
		}
		int rowIndex = 1;
		for (Iterator iter = rsList.iterator(); iter.hasNext();) {
			ListOrderedMap cCell = (ListOrderedMap) iter.next();
			hssfRow = sheet.createRow((short) rowIndex++);
			generateFeeRow(hssfRow, cCell);
		}
	}
	
	/**
	 * 确定各Sheet表中的数据取值字段
	 * */
		private void generateContractRow(HSSFRow hssfRow,ListOrderedMap rsMap){
			int seq = 0;
			String[] contractContent={"BUSINESS_PARTNER_NME","CONTRACT_NO","OVERDUE_DD","FINANCED_AMT","CASH_DEPOSIT_PCT","CURR_RENTAL_ID","CONTRACT_START_DATE",
					"CONTRACT_END_DATE","UNDUE_PRINCIPAL_AMT","OD_INTEREST_AMT","OD_PENALTY_AMT","OD_CHARGE_AMT","TOTAL_OD_AMT","RESIDUAL_TOTAL_AMT",
					"STATE_NME","CITY_NME","VEHICLE_REG_NBR","ASSET_MODEL_DSC","VIN_NBR","ASSET_BRAND_DSC","DEALER_NME",
					"PRKING_FEE","OD_PRICIPAL_AMT","COLL_FEE_AMT","INTEREST_AMT","ET_CHARGE","PLAC_DATE","DUE_DATE","PLAC_TYPE"};
			for(int i=0;i<contractContent.length;i++){
				HSSFCell cell = hssfRow.createCell((short) seq++);
				cell.setCellType(HSSFCell.CELL_TYPE_STRING);
				
					cell.setCellValue(new HSSFRichTextString(object2String(rsMap.get(contractContent[i]))));
			}
				
		}
	private void generateConnectRow(HSSFRow hssfRow,ListOrderedMap rsMap){
		
		int seq = 0;
		String[] connectContent={"CONTRACT_NO","ROLE_CDE","BUSINESS_PARTNER_NME","BUSINESS_PARTNER_NBR","ACCOUNT_NBR","P_SHOUJI","P_BANGONG","P_JIATING",
				"P_CUISHOU","P_QITA","A_JIATING","A_MAIL","A_BANGONG","A_HUKOU","A_QITA"};
		for(int i=0;i<connectContent.length;i++){
			HSSFCell cell = hssfRow.createCell((short) seq++);
			cell.setCellType(HSSFCell.CELL_TYPE_STRING);
			if(connectContent[i].equals("ROLE_CDE"))
				cell.setCellValue(new HSSFRichTextString(convertRoleType(rsMap.get(connectContent[i]))));
			else
				cell.setCellValue(new HSSFRichTextString(object2String(rsMap.get(connectContent[i]))));
		}
	}
	
	private void generateLitiRow(HSSFRow hssfRow,ListOrderedMap rsMap){
		int seq = 0;
		String[] liticontentList={"CONTRACT_NO","ADVOCATE_TIME","ADVOCATE_RESULT_TIME","COLL_DOC_TIME","FEE2_MY_ACCOUNT_TIME","FEE2_SYSTEM_TIME",
				"ADVOCATE_RESULT","APPOINT_ARBITRATION","CASE_NBR_FST","DOCS2_COURT_TIME","ARBITRATION_MONEY","ARBITRATION_PRINCIPAL",
				"ARBITRATION_INTEREST","ARBITRATION_PENALTY","ARBITRATION_FEE","CASE_DATA_TIME","CASE_ACCEPTED_TIME","COURT_OPENTIME_FST",
				"COURT_OPENTIME_FST2","COURT_OPEN_ADDRESS_FST","COURT_OPEN_ADDRESS_FST2","JUDGMENT_TIME","ADJUST_TIME",
				"OTHER_ARBITRATION_TIME","JUDGMENT_RESULT","ADJUST_RESULT","OTHER_ARBITRATION_RESULT","ADJUST_FINAL_PAYMENT_TIME",
				"ADJUST_FIRST_PAYMENT_TIME","FILE_EFFECT_TIME","FILE_SIGNED_TIME","ARBITRATION_RESULT_FST","CASE_NBR_SEC",
				"APPELLOR","AP_SUBMITED_TIME","AP_RECEIVED_TIME","COURT_OPENTIME_SEC","COURT_OPEN_ADDRESS_SEC","COURT_OPENTIME_SEC2",
				"COURT_OPEN_ADDRESS_SEC2","FILE_EFFECT_TIME_SEC","FILE_SIGNED_TIME_SEC","ARBITRATION_RESULT_SEC","CASE_NBR_RETRIAL",
				"RETRIAL_APPELLOR","RETRIAL_AP_SUBMITED_TIME","FEE_RETURNED_AFTER_JUDGMENT","FEE_RETURNED_DOC2_COURT_TIME",
				"FEE2_ACCOUNT_TIME","COURT_OPENTIME_RETRIAL","COURT_OPEN_ADDRESS_RETRIAL","COURT_OPENTIME_RETRIAL2",
				"COURT_OPEN_ADDRESS_RETRIAL2","FILE_EFFECT_TIME_RETRIAL","FILE_SIGNED_TIME_RETRIAL","ARBITRATION_RESULT_RETRIAL",
				"ABAM_MY_NOTE_FEE","ABAM_MY_EVALUATE_FEE","ABAM_MY_JUDGEMENT_FEE","ABAM_MY_APF","ABAM_MY_HOLD_FEE",
				"ABAM_MY_OTHER_FEE","ABAM_MY_EXECUTE_FEE","ABAM_MY_WIN_FEE","APPLY_PROPERTY_PROTECT_TIME","PROPERTY_PROTECT_TYPE",
				"TAKE_PROPERTY_PROTECT_TIME","APPLY_PROPERTY_PROTECT_STATUS","PP_CAR_UNDER_CONTROL","PP_START_TIME","PP_END_TIME",
				"EXECUTE_CASE_NBR","EXE_MONEY2_ACCOUNT_TIME","EXE_ARBITRATION_FORCE_TIME","EXE_JUDGEMENT_TIME","EXE_ADJUST_PAYMENT_TIME",
				"EXE_PAYMENT_2_BOWACC_TIME","EXE_ADJUST_CONTENT","EXE_RESULT","FOLLOWNAME","HAS_CONTRACT_ORIG","HAS_CONTRACT_COPY","HAS_VEHICLE_CERT_ORIG","HAS_VEHICLE_CERT_COPY","HAS_TRANSFER_VOUCHER"};
		for(int i=0;i<liticontentList.length;i++){
			HSSFCell cell = hssfRow.createCell((short) seq++);
			cell.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell.setCellValue(new HSSFRichTextString(object2String(rsMap.get(liticontentList[i]))));
		}
	}
	
	private void generateCourtRow(HSSFRow hssfRow,ListOrderedMap rsMap){
		int seq = 0;
		String[] courtcontentList={"CONTRACT_NO","COURT_NAME","COURT_TYPE_NAME","JUSTICE","PHONE","COURT_ADDRESS",
				"CITY","DISTRICT","ENTER_USER_ID","ENTER_TIME","MEMO","JUDGES_TYPE_NAME","CLERK_NAME"};
		for(int i=0;i<courtcontentList.length;i++){
			HSSFCell cell = hssfRow.createCell((short) seq++);
			cell.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell.setCellValue(new HSSFRichTextString(object2String(rsMap.get(courtcontentList[i]))));
		}
	}
	
	private void generateFeeRow(HSSFRow hssfRow,ListOrderedMap rsMap){
		int seq = 0;
		String[] feecontentList={"CONTRACT_NO","fee_type_name","FEE_AMOUNT","FEE_DATE","PAYMENT_USER","PAYMENT_METHOD_NAME","REIMBURSEMENT_STATUS",
				"INVOICE_SUBMITED_STATUS","INVOICE2_FINANCE_DATE","REFOUND_STATUS","REFOUND_AMOUNT","REFOUND_DATE","CAN_RETURN_MONEY","MEMO"};
		for(int i=0;i<feecontentList.length;i++){
			HSSFCell cell = hssfRow.createCell((short) seq++);
			cell.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell.setCellValue(new HSSFRichTextString(object2String(rsMap.get(feecontentList[i]))));
		}
	}
	
	/*
	 * 查询各sheet的数据
	 * 
	 * */
	private List getContratList(List<List<String>> batchList){

		List returnList = new ArrayList();

		List<String> subList =new ArrayList();
		List sqlResultList = new ArrayList();
		for(Iterator<List<String>> it=batchList.iterator(); it.hasNext();){
			subList = it.next();

			SQL sqlStr = SQL.begin().sql("SELECT con.proposal_nbr,c.CONTRACT_NO,c.OVERDUE_DD,c.FINANCED_AMT,c.CASH_DEPOSIT_PCT,c.CURR_RENTAL_ID,c.CONTRACT_START_DATE,")
					.sql("c.CONTRACT_END_DATE,c.UNDUE_PRINCIPAL_AMT,c.OD_INTEREST_AMT,c.OD_PENALTY_AMT,c.OD_CHARGE_AMT,")
					.sql("c.TOTAL_OD_AMT,c.RESIDUAL_TOTAL_AMT,c.STATE_NME,c.CITY_NME,c.VEHICLE_REG_NBR,c.ASSET_MODEL_DSC,c.VIN_NBR,vehicle.asset_brand_dsc,c.DEALER_NME,")
					.sql("bre.parking_fee,c.OD_PRICIPAL_AMT,c.COLL_FEE_AMT,ras.interest_amt,nvl(ras.principal_outstanding_amt,0)*0.05 as et_charge,")
					.sql("poc.plac_date,poc.due_date,decode(poc.plac_type,'A','外包收全款','C','外包收车','O','外包收逾期款') as plac_type ")
					.sql("FROM CM_CASE_SUM c left join (select abc.asset_brand_dsc,ca.contract_id  from vehicle_information vi , asset_brand_code abc ,contract_asset ca ")
					.sql("where  abc.asset_brand_cde=vi.asset_brand_cde and  vi.asset_id=ca.asset_id) vehicle  on c.contract_id = vehicle.contract_id  ")
					.sql("left join contract con on con.contract_id=c.contract_id left join bd_reposs_entry bre ")
					.sql("on bre.case_id=c.case_id " +
							"left join (select case when  extract(day  from sc.curr_date) != cc.payment_dd then cc.curr_rental_id else  cc.curr_rental_id+1 end as curr_rental_id,cc.case_id " +
							"from  sm_cutover sc, cm_case_sum cc where sc.case_type_id='0001'  ) rental " +
							"on  rental.case_id = c.case_id " +
							"left join rental_amortization_schedule ras " +
							"on (ras.contract_id=c.contract_id and ras.rental_id=rental.curr_rental_id) " +
							"left join pm_outsource_case poc " +
							"on poc.case_id=c.case_id " +
							"where c.case_id ").in(subList.toArray(new String[subList.size()])).end();
			sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);

			returnList.addAll(sqlResultList);
		}
		return returnList;
	}
	
	/*
	 * 查询各sheet的数据
	 * 
	 * */
	private List getSMEContratList(List<List<String>> batchList){

		List returnList = new ArrayList();

		List<String> subList =new ArrayList();
		List sqlResultList = new ArrayList();
		for(Iterator<List<String>> it=batchList.iterator(); it.hasNext();){
			subList = it.next();

			SQL sqlStr = SQL.begin().sql("SELECT distinct con.BUSINESS_PARTNER_NME,con.CONTRACT_NO,con.OVERDUE_DD,con.FINANCED_AMT,con.CASH_DEPOSIT_PCT,con.CURR_RENTAL_ID,con.CONTRACT_START_DATE,")
				.sql("con.CONTRACT_END_DATE,con.UNDUE_PRINCIPAL_AMT,con.OD_INTEREST_AMT,con.OD_PENALTY_AMT,con.OD_CHARGE_AMT,")
				.sql("con.TOTAL_OD_AMT,con.RESIDUAL_TOTAL_AMT,con.STATE_NME,con.CITY_NME,con.VEHICLE_REG_NBR,con.ASSET_MODEL_DSC,con.VIN_NBR,vehicle.asset_brand_dsc,con.DEALER_NME,")
				.sql("bre.parking_fee,con.OD_PRICIPAL_AMT,con.COLL_FEE_AMT,ras.interest_amt,nvl(ras.principal_outstanding_amt,0)*0.05 as et_charge,")
				.sql("poc.plac_date,poc.due_date,decode(poc.plac_type,'A','外包收全款','C','外包收车','O','外包收逾期款') as plac_type ")
				.sql("FROM CM_CASE_SUM c left join (select abc.asset_brand_dsc,ca.contract_id  from vehicle_information vi , asset_brand_code abc ,contract_asset ca ")
				.sql("where  abc.asset_brand_cde=vi.asset_brand_cde and  vi.asset_id=ca.asset_id) vehicle  on c.contract_id = vehicle.contract_id  ")
				.sql("left join CM_CONTRACT_SUM con on con.contract_id=c.contract_id left join bd_reposs_entry bre ")
				.sql("on bre.case_id=c.case_id " +
						"left join (select case when  extract(day  from sc.curr_date) != cc.payment_dd then cc.curr_rental_id else  cc.curr_rental_id+1 end as curr_rental_id,cc.case_id " +
						"from  sm_cutover sc, cm_case_sum cc where sc.case_type_id='0001'  ) rental " +
						"on  rental.case_id = c.case_id " +
						"left join rental_amortization_schedule ras " +
						"on (ras.contract_id=c.contract_id and ras.rental_id=rental.curr_rental_id) " +
						"left join pm_outsource_case poc " +
						"on poc.contract_no=c.contract_no " +
						"where c.case_id ").in(subList.toArray(new String[subList.size()])).end();
			sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);

			returnList.addAll(sqlResultList);
		}
		return returnList;
	}

	private List getConnectInfoList(List<List<String>> batchList){

	List returnList = new ArrayList();

	List<String> subList =new ArrayList();
	List sqlResultList = new ArrayList();
	for(Iterator<List<String>> it=batchList.iterator(); it.hasNext();){
		subList = it.next();

		SQL sqlStr = SQL.begin().sql("SELECT A1.BUSINESS_PARTNER_NME,A1.BUSINESS_PARTNER_NBR,A1.BUSINESS_PARTNER_ID,A1.ROLE_CDE,A1.CONTRACT_NO,A1.ACCOUNT_NBR,A2.P_SHOUJI,")
		.sql(" A2.P_BANGONG,A2.P_JIATING,A2.P_CUISHOU,A2.P_QITA,A3.A_JIATING,A3.A_MAIL,A3.A_BANGONG,A3.A_HUKOU,A3.A_QITA FROM (")
		.sql(" SELECT BM.BUSINESS_PARTNER_NME,BM.BUSINESS_PARTNER_NBR,BB.ACCOUNT_NBR,CC.* FROM BP_MAIN BM, (")
		.sql(" SELECT CB.BUSINESS_PARTNER_ID,CB.ROLE_CDE,CCS.CONTRACT_NO FROM CONTRACT_BP CB,CM_CASE_SUM CCS ")
		.sql(" WHERE CB.CONTRACT_ID = CCS.CONTRACT_ID AND CB.ROLE_CDE IN('00003','00004','00005') AND CCS.CASE_ID ").in(subList.toArray(new String[subList.size()]))
		.sql(" ) CC left join BP_BANK BB on  (bb.business_partner_id=cc.business_partner_id and bb.account_nbr is not null) ")
		.sql(" WHERE BM.BUSINESS_PARTNER_ID = CC.BUSINESS_PARTNER_ID ) A1,")
		.sql(" (select business_partner_id,")
		.sql(" max(decode(phone_type_cde,'00003',phone_nbr,null)) as P_SHOUJI,")
		.sql(" max(decode(phone_type_cde,'00001',phone_nbr,null)) as P_BANGONG,")
		.sql(" max(decode(phone_type_cde,'00002',phone_nbr,null)) as P_JIATING,")
		.sql(" max(decode(phone_type_cde,'00008',phone_nbr,null)) as P_CUISHOU,")
		.sql(" max(decode(phone_type_cde,'00009',phone_nbr,null)) as P_QITA")
		.sql(" from BP_PHONE where phone_type_cde in ('00003','00001','00002','00008','00009') and business_partner_id IN ")
		.sql(" (SELECT CB.BUSINESS_PARTNER_ID FROM CONTRACT_BP CB,CM_CASE_SUM CCS ")
		.sql(" WHERE CB.CONTRACT_ID = CCS.CONTRACT_ID AND CB.ROLE_CDE IN('00003','00004','00005') AND CCS.CASE_ID ").in(subList.toArray(new String[subList.size()]))
		.sql(" ) group by business_partner_id) A2,(select business_partner_id,")
		.sql(" max(decode(address_type_cde,'00002',building_nme,null)) as A_JIATING,")
		.sql(" max(decode(address_type_cde,'00001',building_nme,null)) as A_MAIL,")
		.sql(" max(decode(address_type_cde,'00003',building_nme,null)) as A_BANGONG,")
		.sql(" max(decode(address_type_cde,'00006',building_nme,null)) as A_HUKOU,")
		.sql(" max(decode(address_type_cde,'00007',building_nme,null)) as A_QITA")
		.sql(" from BP_ADDRESS where address_type_cde in ('00002','00001','00003','00006','00007') and ")
		.sql("  business_partner_id IN (SELECT CB.BUSINESS_PARTNER_ID FROM CONTRACT_BP CB,CM_CASE_SUM CCS ")
		.sql(" WHERE CB.CONTRACT_ID = CCS.CONTRACT_ID AND CB.ROLE_CDE IN('00003','00004','00005') AND CCS.CASE_ID ").in(subList.toArray(new String[subList.size()]))
		.sql(" ) group by business_partner_id) A3 WHERE A1.BUSINESS_PARTNER_ID = A2.BUSINESS_PARTNER_ID AND ")
		.sql(" A2.BUSINESS_PARTNER_ID = A3.BUSINESS_PARTNER_ID").end();
		sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);

		returnList.addAll(sqlResultList);
	}
		return returnList;
	}

	private List getLitiInfoList(List<List<String>> batchList) {

		List returnList = new ArrayList();

		List<String> subList =new ArrayList();
		List sqlResultList = new ArrayList();
		for(Iterator<List<String>> it=batchList.iterator(); it.hasNext();){
			subList = it.next();

			SQL sqlStr = SQL.begin().sql("SELECT DISTINCT * FROM ( SELECT c.CONTRACT_NO,").sql("       pld.*,").sql("       (case").sql("         when plc.task_category_id = 'OUT_LAWYER' then")
				.sql("          bainfo.agent_name").sql("         else").sql("          suser.user_name_cn").sql("       end) FOLLOWNAME").sql("  FROM PM_LITIGA_CASE plc")
				.sql("  left join th_ru_task trt").sql("    on trt.case_id = plc.case_id").sql("   and plc.task_category_id = trt.task_category_id")
				.sql("  left join sm_user suser").sql("    on trt.user_id = suser.user_id").sql("").sql("  left join BD_AGENT_INFOMATION bainfo")
				.sql("    on bainfo.agent_id = plc.agent_code, PM_LITIGA_DETAIL pld, CM_CASE_SUM C").sql("").sql(" WHERE C.CASE_ID = pld.CASE_ID")
				.sql("   and plc.case_id = pld.case_id").sql("   AND PLD.CASE_ID ").in(subList.toArray(new String[subList.size()])).sql(" )").end();
			sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);

			returnList.addAll(sqlResultList);
		}
		return returnList;
	}

	private List getCourtList(List<List<String>> batchList){

		List returnList = new ArrayList();

		List<String> subList =new ArrayList();
		List sqlResultList = new ArrayList();
		for(Iterator<List<String>> it=batchList.iterator(); it.hasNext();){
			subList = it.next();

			SQL sqlStr = SQL.begin().sql("SELECT DISTINCT * FROM (select pl.*, ct.court_type_name, jt.JUDGES_TYPE_NAME from Pm_litiga_court pl left join court_type ct on pl.court_type=ct.court_type_id left join JUDGES_TYPE jt on PL.JUDGES_TYPE = jt.JUDGES_TYPE_ID where pl.CASE_ID ").in(subList.toArray(new String[subList.size()])).sql(" )").end();
			sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);

			returnList.addAll(sqlResultList);
		}
		return returnList;
	}

	private List getFeeList(List<List<String>> batchList){

		List returnList = new ArrayList();

		List<String> subList =new ArrayList();
		List sqlResultList = new ArrayList();
		for(Iterator<List<String>> it=batchList.iterator(); it.hasNext();){
			subList = it.next();

			SQL sqlStr = SQL.begin().sql("select pl.*, lft.fee_type_name, lpm.PAYMENT_METHOD_NAME, decode(INVOICE_REIMBURSEMENT_STATUS,'Y','已报销','未报销') as REIMBURSEMENT_STATUS from Pm_litiga_fee pl  left join LAWSUIT_FEE_TYPE lft on PL.FEE_TYPE = lft.fee_type_id left join LAWSUIT_PAYMENT_METHOD lpm on PL.PAYment_method=lpm.PAYMENT_METHOD_ID where  pl.CASE_ID ").in(subList.toArray(new String[subList.size()])).end();
			sqlResultList = JdbcTemplateEx.getInstance().find(sqlStr);

			returnList.addAll(sqlResultList);
		}
		return returnList;
	}
	
	
	/*
	 * 操作工具
	 * */
	private String replace(String value){
		if(value == null) return "";
		if(value.startsWith("&lt;")) return value.replaceAll("&lt;", "<");
		else if(value.startsWith("&gt;")) return value.replaceAll("&gt;", ">");
		return value;
	}
	
	private String object2String(Object o){
		return o != null ? o.toString() : null;
	}
	
	private String convertRoleType(Object o){
		String roleCode = object2String(o).trim();
		if("00003".equals(roleCode)){
			return "贷款人";
		}else if("00004".equals(roleCode)){
			return "共同借款人";
		}else if("00005".equals(roleCode)){
			return "担保人";
		}
		return null;
	}
	
	private static class RuleComparator implements Comparator{
		public int compare(Object o1, Object o2) {
			return(new Integer(((ISortAble)o1).getSeq())).compareTo(new Integer(((ISortAble) o2).getSeq()));
		}
	}
	
	public String getCashDeposit(Object all,Object percent){
		Double allAmt = all != null ? new Double(all.toString()) : 0;
		Double pcent = percent != null ? new Double(percent.toString()) : 0;
		return new Double(allAmt * pcent * 0.01).toString();
	}
}
