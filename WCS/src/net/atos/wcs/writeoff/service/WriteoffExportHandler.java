package net.atos.wcs.writeoff.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.ResourceBundle;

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
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.DateUtils;

public class WriteoffExportHandler {
	private static WriteoffExportHandler _inst;
	private static Object _obj = new Object();
	private static final int version2003 = 2003;
    private static final int version2007 = 2007;
    private static int version = version2007;
	
	public static WriteoffExportHandler getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new WriteoffExportHandler();
			}
		}
		return _inst;
	}
	CellStyle titleStyle = null;
	CellStyle conditionStyle = null;
	CellStyle resultStyle = null;
	
	public ByteArrayOutputStream export(String[] caseIds,String writeOffStartDate,String writeOffEndDate) throws IOException{
			
			HSSFWorkbook book = new HSSFWorkbook();
			
			titleStyle = book.createCellStyle();
			titleStyle.setAlignment(HSSFCellStyle.ALIGN_CENTER);
			titleStyle.setFillForegroundColor(HSSFColor.YELLOW.index);
			
			ByteArrayOutputStream out = new ByteArrayOutputStream();
			int i = 0;
			List writeoffList = getWriteoffList(caseIds,writeOffStartDate,writeOffEndDate,"writeoff");
			HSSFSheet sheet = book.createSheet("所有已核销合同的台账");
			generateContractSheet(sheet, writeoffList,"writeoff");
			
			List connectList = getWriteoffList(caseIds,writeOffStartDate,writeOffEndDate,"entry");
			HSSFSheet sheet2 = book.createSheet("所有有入账的合同信息");
			generateContractSheet(sheet2, connectList,"entry");
			
			List rsList = getWriteoffList(caseIds,writeOffStartDate,writeOffEndDate,"waiveoff");
			HSSFSheet sheet3 = book.createSheet("显示所有减免的合同信息");
			generateContractSheet(sheet3, rsList,"waiveoff");
			
			book.write(out);
			out.flush();
			return out;
	}
	
	public List getWriteoffList(String[] caseIds,String writeOffStartDate,String writeOffEndDate,String type){
		//所有已核销合同的台账
		String writeoffsql=
				"SELECT                                                                                                   "+
				"   WO.contractno AS CONTRACT_NO,                                                                         "+
				"   WO.BUSINESS_PARTNER_NME AS BUSINESS_PARTNER_NME,                                                      "+
				"   to_char(wo.CONTRACT_START_DTE, 'yyyy-mm-dd') AS CONTRACT_START_DTE,                                   "+
				"   WO.CONTRACT_TRM AS CONTRACT_TRM,                                                                      "+
				"   caseSum.JL_FLAG,                                                                                      "+
				"   ca.JNT_FINC_SHRG_PCNT,                                                                                "+
				"   (100-ca.JNT_FINC_SHRG_PCNT) AS gac_pcnt,                                                              "+
				"   bm.BUSINESS_PARTNER_NME AS BANK_NAME,                                                                              "+
				"   to_char(WO.due_dte, 'yyyy-mm-dd') AS DUE_DTE,                                                         "+
				"   to_char(wo.CMSWRITEOFFDATE, 'yyyy-mm-dd') AS CMSWRITEOFFDATE,                                         "+
				"   (WO.CMS_PACKAGE_PRINCIPAL*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS CMS_PACKAGE_PRINCIPAL_GAC,     "+
				"   (WO.Apply_Interest*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS APPLY_INTEREST_GAC,                   "+
				"   (WO.penalty_interest*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS CMS_PACKAGE_OVINTEREST_GAC,         "+
				"   (WO.CMS_PACKAGE_CHARGE*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS CMS_PACKAGE_CHARGE_GAC,           "+
				"   (WO.SPECIFIC_PROVISION_AMT*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS SPECIFIC_PROVISION_AMT_GAC,   "+
				"   WO.CMS_PACKAGE_PRINCIPAL AS CMS_PACKAGE_PRINCIPAL,                                                    "+
				"   WO.Apply_Interest AS APPLY_INTEREST,                                                                  "+
				"   WO.penalty_interest AS CMS_PACKAGE_OVINTEREST,                                                        "+
				"   WO.CMS_PACKAGE_CHARGE AS CMS_PACKAGE_CHARGE,                                                          "+
				"   WO.SPECIFIC_PROVISION_AMT AS SPECIFIC_PROVISION_AMT,                                                  "+
				"   WO.STATUS AS STATUS,                                                                                  "+
				"   wo.dates AS DAYS,                                                                                     "+
				"   (WO.WCS_INTEREST*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS WCS_INTEREST_GAC,                       "+
				"   (WO.WCS_CHARGE*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS WCS_CHARGE_GAC,                           "+
				"   WO.WCS_INTEREST AS WCS_INTEREST,                                                                      "+
				"   WO.WCS_CHARGE AS WCS_CHARGE,                                                                          "+
				"   to_char(EY.ENTRY_TIME, 'yyyy-mm-dd') AS ENTRY_TIME,                                                   "+
				"   (EY.REPAYMENT_AMT*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS REPAYMENT_AMT_GAC,                     "+
				"   (EY.PRINCIPAL*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS PRINCIPAL_GAC,                             "+
				"   ((NVL(EY.PACKAGE_INTEREST1, 0) + NVL(EY.PACKAGE_INTEREST2, 0))*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS INTEREST_GAC, "+
				"   ((NVL(EY.PACKAGE_CHARGE1, 0) + NVL(EY.PACKAGE_CHARGE2, 0))*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS CHARGE_GAC,     "+
				"   (EY.OTHER_CHARGE*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS OTHER_CHARGE_GAC,                       "+
				"   EY.REPAYMENT_AMT AS REPAYMENT_AMT,                                                                    "+
				"   EY.PRINCIPAL AS PRINCIPAL,                                                                            "+
				"   NVL(EY.PACKAGE_INTEREST1, 0) + NVL(EY.PACKAGE_INTEREST2, 0) AS INTEREST,                              "+
				"   NVL(EY.PACKAGE_CHARGE1, 0) + NVL(EY.PACKAGE_CHARGE2, 0) AS CHARGE,                                    "+
				"   EY.OTHER_CHARGE AS OTHER_CHARGE,                                                                      "+
				"   caseSum.abs_flag AS ABS_FLAG                                                                           "+
				"  from WRITEOFFVIEW2 wo                                                             "+
				"  left JOIN ENTRYVIEW ey                                                              "+
				"    ON WO.CASE_ID = EY.CASE_ID                                                         "+
				"  left JOIN CM_CASE_SUM caseSum                                                              "+
				"    ON WO.CASE_ID = caseSum.CASE_ID                                                         "+
				"  LEFT JOIN CONTRACT_ASSET ca ON caseSum.CONTRACT_ID = ca.CONTRACT_ID               "+
				"  LEFT JOIN contract ct ON ct.contract_Id = caseSum.contract_Id                     "+
				"  LEFT JOIN BP_MAIN bm ON ct.JNT_FNCR_BP_ID = bm.BUSINESS_PARTNER_ID                "+
				" where ey.entry_id not in                                                              "+
				"       (select bwh.waiveoff_id                                                         "+
				"          from bd_writeoffs_his bwh                                                    "+
				"         where bwh.status = 'Y'                                                        "+
				"           and bwh.case_id = ey.CASE_ID                                                "+
				"           and bwh.operate_flag = '2')                                                 ";
		//所有有入账的合同信息
		String entrysql=
				"SELECT                                                                                                   "+
				"   WO.contractno AS CONTRACT_NO,                                                                         "+
				"   WO.BUSINESS_PARTNER_NME AS BUSINESS_PARTNER_NME,                                                      "+
				"   to_char(wo.CONTRACT_START_DTE, 'yyyy-mm-dd') AS CONTRACT_START_DTE,                                   "+
				"   WO.CONTRACT_TRM AS CONTRACT_TRM,                                                                      "+
				"   caseSum.JL_FLAG,                                                                                      "+
				"   ca.JNT_FINC_SHRG_PCNT,                                                                                "+
				"   (100-ca.JNT_FINC_SHRG_PCNT) AS gac_pcnt,                                                              "+
				"   bm.BUSINESS_PARTNER_NME AS BANK_NAME,                                                                              "+
				"   to_char(WO.due_dte, 'yyyy-mm-dd') AS DUE_DTE,                                                         "+
				"   to_char(wo.CMSWRITEOFFDATE, 'yyyy-mm-dd') AS CMSWRITEOFFDATE,                                         "+
				"   (WO.CMS_PACKAGE_PRINCIPAL*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS CMS_PACKAGE_PRINCIPAL_GAC,     "+
				"   (WO.Apply_Interest*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS APPLY_INTEREST_GAC,                   "+
				"   (WO.penalty_interest*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS CMS_PACKAGE_OVINTEREST_GAC,         "+
				"   (WO.CMS_PACKAGE_CHARGE*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS CMS_PACKAGE_CHARGE_GAC,           "+
				"   (WO.SPECIFIC_PROVISION_AMT*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS SPECIFIC_PROVISION_AMT_GAC,   "+
				"   WO.CMS_PACKAGE_PRINCIPAL AS CMS_PACKAGE_PRINCIPAL,                                                    "+
				"   WO.Apply_Interest AS APPLY_INTEREST,                                                                  "+
				"   WO.penalty_interest AS CMS_PACKAGE_OVINTEREST,                                                        "+
				"   WO.CMS_PACKAGE_CHARGE AS CMS_PACKAGE_CHARGE,                                                          "+
				"   WO.SPECIFIC_PROVISION_AMT AS SPECIFIC_PROVISION_AMT,                                                  "+
				"   WO.STATUS AS STATUS,                                                                                  "+
				"   wo.dates AS DAYS,                                                                                     "+
				"   (WO.WCS_INTEREST*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS WCS_INTEREST_GAC,                       "+
				"   (WO.WCS_CHARGE*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS WCS_CHARGE_GAC,                           "+
				"   WO.WCS_INTEREST AS WCS_INTEREST,                                                                      "+
				"   WO.WCS_CHARGE AS WCS_CHARGE,                                                                          "+
				"   to_char(EY.ENTRY_TIME, 'yyyy-mm-dd') AS ENTRY_TIME,                                                   "+
				"   (EY.REPAYMENT_AMT*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS REPAYMENT_AMT_GAC,                     "+
				"   (EY.PRINCIPAL*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS PRINCIPAL_GAC,                             "+
				"   ((NVL(EY.PACKAGE_INTEREST1, 0) + NVL(EY.PACKAGE_INTEREST2, 0))*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS INTEREST_GAC, "+
				"   ((NVL(EY.PACKAGE_CHARGE1, 0) + NVL(EY.PACKAGE_CHARGE2, 0))*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS CHARGE_GAC,     "+
				"   (EY.OTHER_CHARGE*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS OTHER_CHARGE_GAC,                       "+
				"   EY.REPAYMENT_AMT AS REPAYMENT_AMT,                                                                    "+
				"   EY.PRINCIPAL AS PRINCIPAL,                                                                            "+
				"   NVL(EY.PACKAGE_INTEREST1, 0) + NVL(EY.PACKAGE_INTEREST2, 0) AS INTEREST,                              "+
				"   NVL(EY.PACKAGE_CHARGE1, 0) + NVL(EY.PACKAGE_CHARGE2, 0) AS CHARGE,                                    "+
				"   EY.OTHER_CHARGE AS OTHER_CHARGE                                                                       "+
				"  from WRITEOFFVIEW2 wo                                                             "+
				"  right JOIN ENTRYVIEW ey  ON WO.CASE_ID = EY.CASE_ID                               "+
				"  LEFT JOIN CM_CASE_SUM caseSum ON WO.CASE_ID = caseSum.CASE_ID                     "+
				"  LEFT JOIN CONTRACT_ASSET ca ON caseSum.CONTRACT_ID = ca.CONTRACT_ID               "+
				"  LEFT JOIN contract ct ON ct.contract_Id = caseSum.contract_Id                     "+
				"  LEFT JOIN BP_MAIN bm ON ct.JNT_FNCR_BP_ID = bm.BUSINESS_PARTNER_ID                "+
				" where ey.entry_id not in                                                              "+
				"       (select bwh.waiveoff_id                                                         "+
				"          from bd_writeoffs_his bwh                                                    "+
				"         where bwh.status = 'Y'                                                        "+
				"           and bwh.case_id = ey.CASE_ID                                                "+
				"           and bwh.operate_flag = '2')                                                 ";
		//显示所有减免的合同信息
		String writeoffAndWaivesql=
				"SELECT                                                                                                   "+
				"   WO.contractno AS CONTRACT_NO,                                                                         "+
				"   WO.BUSINESS_PARTNER_NME AS BUSINESS_PARTNER_NME,                                                      "+
				"   to_char(wo.CONTRACT_START_DTE, 'yyyy-mm-dd') AS CONTRACT_START_DTE,                                   "+
				"   WO.CONTRACT_TRM AS CONTRACT_TRM,                                                                      "+
				"   caseSum.JL_FLAG,                                                                                      "+
				"   ca.JNT_FINC_SHRG_PCNT,                                                                                "+
				"   (100-ca.JNT_FINC_SHRG_PCNT) AS gac_pcnt,                                                              "+
				"   bm.BUSINESS_PARTNER_NME AS BANK_NAME,                                                                              "+
				"   to_char(WO.due_dte, 'yyyy-mm-dd') AS DUE_DTE,                                                         "+
				"   to_char(wo.CMSWRITEOFFDATE, 'yyyy-mm-dd') AS CMSWRITEOFFDATE,                                         "+
				"   (WO.CMS_PACKAGE_PRINCIPAL*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS CMS_PACKAGE_PRINCIPAL_GAC,     "+
				"   (WO.Apply_Interest*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS APPLY_INTEREST_GAC,                   "+
				"   (WO.penalty_interest*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS CMS_PACKAGE_OVINTEREST_GAC,         "+
				"   (WO.CMS_PACKAGE_CHARGE*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS CMS_PACKAGE_CHARGE_GAC,           "+
				"   (WO.SPECIFIC_PROVISION_AMT*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS SPECIFIC_PROVISION_AMT_GAC,   "+
				"   WO.CMS_PACKAGE_PRINCIPAL AS CMS_PACKAGE_PRINCIPAL,                                                    "+
				"   WO.Apply_Interest AS APPLY_INTEREST,                                                                  "+
				"   WO.penalty_interest AS CMS_PACKAGE_OVINTEREST,                                                        "+
				"   WO.CMS_PACKAGE_CHARGE AS CMS_PACKAGE_CHARGE,                                                          "+
				"   WO.SPECIFIC_PROVISION_AMT AS SPECIFIC_PROVISION_AMT,                                                  "+
				"   WO.STATUS AS STATUS,                                                                                  "+
				"   wo.dates AS DAYS,                                                                                     "+
				"   (WO.WCS_INTEREST*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS WCS_INTEREST_GAC,                       "+
				"   (WO.WCS_CHARGE*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS WCS_CHARGE_GAC,                           "+
				"   WO.WCS_INTEREST AS WCS_INTEREST,                                                                      "+
				"   WO.WCS_CHARGE AS WCS_CHARGE,                                                                          "+
				"   to_char(EY.ENTRY_TIME, 'yyyy-mm-dd') AS ENTRY_TIME,                                                   "+
				"   (EY.REPAYMENT_AMT*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS REPAYMENT_AMT_GAC,                     "+
				"   (EY.PRINCIPAL*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS PRINCIPAL_GAC,                             "+
				"   ((NVL(EY.PACKAGE_INTEREST1, 0) + NVL(EY.PACKAGE_INTEREST2, 0))*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS INTEREST_GAC, "+
				"   ((NVL(EY.PACKAGE_CHARGE1, 0) + NVL(EY.PACKAGE_CHARGE2, 0))*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS CHARGE_GAC,     "+
				"   (EY.OTHER_CHARGE*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS OTHER_CHARGE_GAC,                       "+
				"   EY.REPAYMENT_AMT AS REPAYMENT_AMT,                                                                    "+
				"   EY.PRINCIPAL AS PRINCIPAL,                                                                            "+
				"   NVL(EY.PACKAGE_INTEREST1, 0) + NVL(EY.PACKAGE_INTEREST2, 0) AS INTEREST,                              "+
				"   NVL(EY.PACKAGE_CHARGE1, 0) + NVL(EY.PACKAGE_CHARGE2, 0) AS CHARGE,                                    "+
				"   EY.OTHER_CHARGE AS OTHER_CHARGE,                                                                      "+
				"       fee.waive_type,                                                                 "+
				"       fee.waive_amt,                                                                  "+
				"       fee.approve_dt,                                                                 "+
				"       fee.waive_percent,                                                              "+
				"       fee.proposer,                                                                   "+
				"       fee.waive_rental,                                                               "+
				"       fee.charge_code,                                                                "+
				"       fee.is_approve,                                                                 "+
				"       fee.is_syn                                                                      "+
				"  from WRITEOFFVIEW2 wo                                                                "+
				"  left JOIN ENTRYVIEW ey                                                               "+
				"    ON WO.CASE_ID = EY.CASE_ID                                                         "+
				"  inner join FEEVIEW FEE                                                                "+
				"    on FEE.case_id = WO.case_id                                                        "+
				"  LEFT JOIN CM_CASE_SUM caseSum ON WO.CASE_ID = caseSum.CASE_ID                     "+
				"  LEFT JOIN CONTRACT_ASSET ca ON caseSum.CONTRACT_ID = ca.CONTRACT_ID               "+
				"  LEFT JOIN contract ct ON ct.contract_Id = caseSum.contract_Id                     "+
				"  LEFT JOIN BP_MAIN bm ON ct.JNT_FNCR_BP_ID = bm.BUSINESS_PARTNER_ID                "+
				" where ey.entry_id not in                                                              "+
				"       (select bwh.waiveoff_id                                                         "+
				"          from bd_writeoffs_his bwh                                                    "+
				"         where bwh.status = 'Y'                                                        "+
				"           and bwh.case_id = ey.CASE_ID                                                "+
				"           and bwh.operate_flag = '2')                                                 "+
				"   and fee.id not in (select bwh.waiveoff_id                                           "+
				"                        from bd_writeoffs_his bwh                                      "+
				"                       where bwh.status = 'Y'                                          "+
				"                         and bwh.case_id = fee.CASE_ID                                 "+
				"                         and bwh.operate_flag = '1')                                   ";
		
		SQL sql=null;
		if("writeoff".equals(type)){
			sql = SQL.begin().sql(writeoffsql).end();
		}
		if("entry".equals(type)){
			sql = SQL.begin().sql(entrysql).end();
		}
		if("waiveoff".equals(type)){
			sql = SQL.begin().sql(writeoffAndWaivesql).end();
		}
		
		 
		 
		if(caseIds != null && caseIds.length > 0){
			StringBuilder sBuilder = new StringBuilder();
			if("writeoff".equals(type)){
				sBuilder.append(" and WO.CASE_ID in (");
			}
			if("entry".equals(type)){
				sBuilder.append(" and EY.CASE_ID in (");
			}
			if("waiveoff".equals(type)){
				sBuilder.append(" and FEE.CASE_ID in (");
			}
			for(String caseId:caseIds){
				sBuilder.append(",").append(caseId);
			}
			sBuilder.append(")");
			String caseIdString = sBuilder.toString();
			caseIdString = caseIdString.replaceFirst(",", "");
			sql = SQL.begin().sql(sql).sql(caseIdString).end();
		}
		if(writeOffStartDate!=null){
			String startDate=" and to_date(to_char(wo.cmswriteoffdate,'yyyy-mm-dd'),'yyyy-mm-dd')>=to_date(?,'yyyy-mm-dd')";
			sql = SQL.begin().sql(sql).sql(startDate,writeOffStartDate).end();
		}
		if(writeOffEndDate!=null){
			String endDate=" and to_date(to_char(wo.cmswriteoffdate,'yyyy-mm-dd'),'yyyy-mm-dd')<=to_date(?,'yyyy-mm-dd')";
			sql = SQL.begin().sql(sql).sql(endDate,writeOffEndDate).end();
		}
		List writeoffList = JdbcTemplateEx.getInstance().find(sql);
		return writeoffList;
	}
	
	
	private void generateContractSheet(HSSFSheet sheet,List rsList,String type){
		int seq = 0;
		//创建表头
		HSSFRow hssfRow = sheet.createRow( 0);
		HSSFCell cell0 = hssfRow.createCell( seq++);
		cell0.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell0.setCellValue(new HSSFRichTextString("合同号"));
		
		HSSFCell cell1 = hssfRow.createCell( seq++);
		cell1.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell1.setCellValue(new HSSFRichTextString("借款人/公司名称"));
		
		HSSFCell cell2 = hssfRow.createCell( seq++);
		cell2.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell2.setCellValue(new HSSFRichTextString("贷款发放日"));
		
		HSSFCell cell3 = hssfRow.createCell( seq++);
		cell3.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell3.setCellValue(new HSSFRichTextString("贷款期限（月）"));

		HSSFCell cell3_1 = hssfRow.createCell( seq++);
		cell3_1.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell3_1.setCellValue(new HSSFRichTextString("联合贷标识"));

		HSSFCell cell3_2 = hssfRow.createCell( seq++);
		cell3_2.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell3_2.setCellValue(new HSSFRichTextString("合作银行出资比例(%)"));

		HSSFCell cell3_3 = hssfRow.createCell( seq++);
		cell3_3.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell3_3.setCellValue(new HSSFRichTextString("自营部分出资比例(%)"));

		HSSFCell cell3_4 = hssfRow.createCell( seq++);
		cell3_4.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell3_4.setCellValue(new HSSFRichTextString("合作银行"));
		
		HSSFCell cell4 = hssfRow.createCell( seq++);
		cell4.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell4.setCellValue(new HSSFRichTextString("贷款逾期日"));
		
		HSSFCell cell5 = hssfRow.createCell( seq++);
		cell5.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell5.setCellValue(new HSSFRichTextString("核准的核销日"));

		HSSFCell cell5_1 = hssfRow.createCell( seq++);
		cell5_1.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell5_1.setCellValue(new HSSFRichTextString("自营部分核准的核销本金"));

		HSSFCell cell5_2 = hssfRow.createCell( seq++);
		cell5_2.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell5_2.setCellValue(new HSSFRichTextString("自营部分核准的核销应收利息"));

		HSSFCell cell5_3 = hssfRow.createCell( seq++);
		cell5_3.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell5_3.setCellValue(new HSSFRichTextString("自营部分核准的核销逾期利息"));

		HSSFCell cell5_4 = hssfRow.createCell( seq++);
		cell5_4.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell5_4.setCellValue(new HSSFRichTextString("自营部分核准的手续费收入"));

		HSSFCell cell5_5 = hssfRow.createCell( seq++);
		cell5_5.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell5_5.setCellValue(new HSSFRichTextString("自营部分至核销日已计提的贷款损失准备"));
		
		HSSFCell cell6 = hssfRow.createCell( seq++);
		cell6.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell6.setCellValue(new HSSFRichTextString("汇总核准的核销本金"));
		
		HSSFCell cell7 = hssfRow.createCell( seq++);
		cell7.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell7.setCellValue(new HSSFRichTextString("汇总核准的核销应收利息"));
		
		HSSFCell cell8 = hssfRow.createCell( seq++);
		cell8.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell8.setCellValue(new HSSFRichTextString("汇总核准的核销逾期利息"));
		
		HSSFCell cell9 = hssfRow.createCell( seq++);
		cell9.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell9.setCellValue(new HSSFRichTextString("汇总核准的手续费收入"));
		
		HSSFCell cell10 = hssfRow.createCell( seq++);
		cell10.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell10.setCellValue(new HSSFRichTextString("汇总至核销日已计提的贷款损失准备"));
		
		HSSFCell cell11 = hssfRow.createCell( seq++);
		cell11.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell11.setCellValue(new HSSFRichTextString("核销类型"));
		
		HSSFCell cell12 = hssfRow.createCell( seq++);
		cell12.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell12.setCellValue(new HSSFRichTextString("逾期日至报告日的天数"));

		HSSFCell cell12_1 = hssfRow.createCell( seq++);
		cell12_1.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell12_1.setCellValue(new HSSFRichTextString("自营部分至报告日/回收日，核销后应收表外利息余额"));

		HSSFCell cell12_2 = hssfRow.createCell( seq++);
		cell12_2.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell12_2.setCellValue(new HSSFRichTextString("自营部分至报告日已发生的催收费用"));
		
		HSSFCell cell13 = hssfRow.createCell( seq++);
		cell13.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell13.setCellValue(new HSSFRichTextString("汇总-至报告日/回收日，核销后应收表外利息余额"));
		
		HSSFCell cell14 = hssfRow.createCell( seq++);
		cell14.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell14.setCellValue(new HSSFRichTextString("汇总-至报告日已发生的催收费用"));
		
		HSSFCell cell15 = hssfRow.createCell( seq++);
		cell15.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell15.setCellValue(new HSSFRichTextString("核销后欠款回收日"));

		HSSFCell cell15_1 = hssfRow.createCell( seq++);
		cell15_1.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell15_1.setCellValue(new HSSFRichTextString("自营部分核销后回收金额"));

		HSSFCell cell15_2 = hssfRow.createCell( seq++);
		cell15_2.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell15_2.setCellValue(new HSSFRichTextString("自营部分本金"));

		HSSFCell cell15_3 = hssfRow.createCell( seq++);
		cell15_3.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell15_3.setCellValue(new HSSFRichTextString("自营部分利息"));

		HSSFCell cell15_4 = hssfRow.createCell( seq++);
		cell15_4.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell15_4.setCellValue(new HSSFRichTextString("自营部分手续费"));

		HSSFCell cell15_5 = hssfRow.createCell( seq++);
		cell15_5.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell15_5.setCellValue(new HSSFRichTextString("自营部分其它收入"));
		
		HSSFCell cell16 = hssfRow.createCell( seq++);
		cell16.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell16.setCellValue(new HSSFRichTextString("汇总核销后回收金额"));
		
		HSSFCell cell17 = hssfRow.createCell( seq++);
		cell17.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell17.setCellValue(new HSSFRichTextString("汇总本金"));
		
		HSSFCell cell18 = hssfRow.createCell( seq++);
		cell18.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell18.setCellValue(new HSSFRichTextString("汇总利息"));
		
		HSSFCell cell19 = hssfRow.createCell( seq++);
		cell19.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell19.setCellValue(new HSSFRichTextString("汇总手续费"));
		
		HSSFCell cell20 = hssfRow.createCell( seq++);
		cell20.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell20.setCellValue(new HSSFRichTextString("汇总其它收入"));
		
		if("waiveoff".equals(type)){
			HSSFCell cell21 = hssfRow.createCell( seq++);
			cell21.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell21.setCellValue(new HSSFRichTextString("减免类型"));
			
			HSSFCell cell22 = hssfRow.createCell( seq++);
			cell22.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell22.setCellValue(new HSSFRichTextString("减免金额"));
			
			HSSFCell cell23 = hssfRow.createCell( seq++);
			cell23.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell23.setCellValue(new HSSFRichTextString("减免时间"));
			
			HSSFCell cell24 = hssfRow.createCell( seq++);
			cell24.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell24.setCellValue(new HSSFRichTextString("减免百分比(%)"));
			
			HSSFCell cell25 = hssfRow.createCell( seq++);
			cell25.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell25.setCellValue(new HSSFRichTextString("申请人"));
			
			HSSFCell cell26 = hssfRow.createCell( seq++);
			cell26.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell26.setCellValue(new HSSFRichTextString("月供ID"));
			
			HSSFCell cell27 = hssfRow.createCell( seq++);
			cell27.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell27.setCellValue(new HSSFRichTextString("费用类型"));
			
			HSSFCell cell28 = hssfRow.createCell( seq++);
			cell28.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell28.setCellValue(new HSSFRichTextString("审批状态"));
			
			HSSFCell cell29 = hssfRow.createCell( seq++);
			cell29.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell29.setCellValue(new HSSFRichTextString("同步状态"));
		}
		
		if("writeoff".equals(type)){
			HSSFCell cell21 = hssfRow.createCell( seq++);
			cell21.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell21.setCellValue(new HSSFRichTextString("ABS标识"));
		}
		
		int rowIndex = 1;
		for (Iterator iter = rsList.iterator(); iter.hasNext();) {
			ListOrderedMap cCell = (ListOrderedMap) iter.next();
			hssfRow = sheet.createRow( rowIndex++);
			generateContractRow(hssfRow, cCell,type);
		}
	}
	
	private void generateContractRow(HSSFRow hssfRow,ListOrderedMap rsMap,String type){
		
		int seq = 0;
		HSSFCell cell0 = hssfRow.createCell(seq++);
		cell0.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell0.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CONTRACT_NO"))));
		
		HSSFCell cell1 = hssfRow.createCell( seq++);
		cell1.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell1.setCellValue(new HSSFRichTextString(object2String(rsMap.get("BUSINESS_PARTNER_NME"))));
		
		HSSFCell cell2 = hssfRow.createCell( seq++);
		cell2.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell2.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CONTRACT_START_DTE"))));
		
		HSSFCell cell3 = hssfRow.createCell( seq++);
		cell3.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell3.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CONTRACT_TRM"))));

		HSSFCell cell3_1 = hssfRow.createCell( seq++);
		cell3_1.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell3_1.setCellValue(new HSSFRichTextString(object2String(rsMap.get("JL_FLAG"))));

		HSSFCell cell3_2 = hssfRow.createCell( seq++);
		cell3_2.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell3_2.setCellValue(new HSSFRichTextString(object2String(rsMap.get("JNT_FINC_SHRG_PCNT"))));

		HSSFCell cell3_3 = hssfRow.createCell( seq++);
		cell3_3.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell3_3.setCellValue(new HSSFRichTextString(object2String(rsMap.get("gac_pcnt"))));

		HSSFCell cell3_4 = hssfRow.createCell( seq++);
		cell3_4.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell3_4.setCellValue(new HSSFRichTextString(object2String(rsMap.get("BANK_NAME"))));
		
		HSSFCell cell4 = hssfRow.createCell( seq++);
		cell4.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell4.setCellValue(new HSSFRichTextString(object2String(rsMap.get("DUE_DTE"))));
		
		HSSFCell cell5 = hssfRow.createCell( seq++);
		cell5.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell5.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CMSWRITEOFFDATE"))));

		HSSFCell cell5_1 = hssfRow.createCell( seq++);
		cell5_1.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell5_1.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CMS_PACKAGE_PRINCIPAL_GAC"))));

		HSSFCell cell5_2 = hssfRow.createCell( seq++);
		cell5_2.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell5_2.setCellValue(new HSSFRichTextString(object2String(rsMap.get("APPLY_INTEREST_GAC"))));

		HSSFCell cell5_3 = hssfRow.createCell( seq++);
		cell5_3.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell5_3.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CMS_PACKAGE_OVINTEREST_GAC"))));

		HSSFCell cell5_4 = hssfRow.createCell( seq++);
		cell5_4.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell5_4.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CMS_PACKAGE_CHARGE_GAC"))));

		HSSFCell cell5_5 = hssfRow.createCell( seq++);
		cell5_5.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell5_5.setCellValue(new HSSFRichTextString(object2String(rsMap.get("SPECIFIC_PROVISION_AMT_GAC"))));
		
		HSSFCell cell6 = hssfRow.createCell( seq++);
		cell6.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell6.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CMS_PACKAGE_PRINCIPAL"))));
		
		HSSFCell cell7 = hssfRow.createCell( seq++);
		cell7.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell7.setCellValue(new HSSFRichTextString(object2String(rsMap.get("APPLY_INTEREST"))));
		
		HSSFCell cell8 = hssfRow.createCell( seq++);
		cell8.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell8.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CMS_PACKAGE_OVINTEREST"))));
		
		HSSFCell cell9 = hssfRow.createCell( seq++);
		cell9.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell9.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CMS_PACKAGE_CHARGE"))));
		
		HSSFCell cell10 = hssfRow.createCell( seq++);
		cell10.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell10.setCellValue(new HSSFRichTextString(object2String(rsMap.get("SPECIFIC_PROVISION_AMT"))));
		
		HSSFCell cell11 = hssfRow.createCell( seq++);
		cell11.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell11.setCellValue(new HSSFRichTextString(object2String(rsMap.get("STATUS"))));
		
		HSSFCell cell12 = hssfRow.createCell( seq++);
		cell12.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell12.setCellValue(new HSSFRichTextString(object2String(rsMap.get("DAYS"))));

		HSSFCell cell12_1 = hssfRow.createCell( seq++);
		cell12_1.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell12_1.setCellValue(new HSSFRichTextString(object2String(rsMap.get("WCS_INTEREST_GAC"))));

		HSSFCell cell12_2 = hssfRow.createCell( seq++);
		cell12_2.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell12_2.setCellValue(new HSSFRichTextString(object2String(rsMap.get("WCS_CHARGE_GAC"))));
		
		HSSFCell cell13 = hssfRow.createCell( seq++);
		cell13.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell13.setCellValue(new HSSFRichTextString(object2String(rsMap.get("WCS_INTEREST"))));
		
		HSSFCell cell14 = hssfRow.createCell( seq++);
		cell14.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell14.setCellValue(new HSSFRichTextString(object2String(rsMap.get("WCS_CHARGE"))));
		
		HSSFCell cell15 = hssfRow.createCell( seq++);
		cell15.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell15.setCellValue(new HSSFRichTextString(object2String(rsMap.get("ENTRY_TIME"))));

		HSSFCell cell15_1 = hssfRow.createCell( seq++);
		cell15_1.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell15_1.setCellValue(new HSSFRichTextString(object2String(rsMap.get("REPAYMENT_AMT_GAC"))));

		HSSFCell cell15_2 = hssfRow.createCell( seq++);
		cell15_2.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell15_2.setCellValue(new HSSFRichTextString(object2String(rsMap.get("PRINCIPAL_GAC"))));

		HSSFCell cell15_3 = hssfRow.createCell( seq++);
		cell15_3.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell15_3.setCellValue(new HSSFRichTextString(object2String(rsMap.get("INTEREST_GAC"))));

		HSSFCell cell15_4 = hssfRow.createCell( seq++);
		cell15_4.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell15_4.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CHARGE_GAC"))));

		HSSFCell cell15_5 = hssfRow.createCell( seq++);
		cell15_5.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell15_5.setCellValue(new HSSFRichTextString(object2String(rsMap.get("OTHER_CHARGE_GAC"))));
		
		HSSFCell cell16 = hssfRow.createCell( seq++);
		cell16.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell16.setCellValue(new HSSFRichTextString(object2String(rsMap.get("REPAYMENT_AMT"))));
		
		HSSFCell cell17 = hssfRow.createCell( seq++);
		cell17.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell17.setCellValue(new HSSFRichTextString(object2String(rsMap.get("PRINCIPAL"))));
		
		HSSFCell cell18 = hssfRow.createCell( seq++);
		cell18.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell18.setCellValue(new HSSFRichTextString(object2String(rsMap.get("INTEREST"))));
		
		HSSFCell cell19 = hssfRow.createCell( seq++);
		cell19.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell19.setCellValue(new HSSFRichTextString(object2String(rsMap.get("CHARGE"))));
		
		HSSFCell cell20 = hssfRow.createCell( seq++);
		cell20.setCellType(HSSFCell.CELL_TYPE_STRING);
		cell20.setCellValue(new HSSFRichTextString(object2String(rsMap.get("OTHER_CHARGE"))));
		
		if("waiveoff".equals(type)){
			HSSFCell cell21 = hssfRow.createCell( seq++);
			cell21.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell21.setCellValue(new HSSFRichTextString(object2String(rsMap.get("waive_type"))));
			
			HSSFCell cell22 = hssfRow.createCell( seq++);
			cell22.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell22.setCellValue(new HSSFRichTextString(object2String(rsMap.get("waive_amt"))));
			
			HSSFCell cell23 = hssfRow.createCell( seq++);
			cell23.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell23.setCellValue(new HSSFRichTextString(object2String(rsMap.get("approve_dt"))));
			
			HSSFCell cell24 = hssfRow.createCell( seq++);
			cell24.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell24.setCellValue(new HSSFRichTextString(object2String(rsMap.get("waive_percent"))));
			
			
			HSSFCell cell25 = hssfRow.createCell( seq++);
			cell25.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell25.setCellValue(new HSSFRichTextString(object2String(rsMap.get("proposer"))));
			
			
			HSSFCell cell26 = hssfRow.createCell( seq++);
			cell26.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell26.setCellValue(new HSSFRichTextString(object2String(rsMap.get("waive_rental"))));
			
			
			HSSFCell cell27 = hssfRow.createCell( seq++);
			cell27.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell27.setCellValue(new HSSFRichTextString(object2String(rsMap.get("charge_code"))));
			
			
			HSSFCell cell28 = hssfRow.createCell( seq++);
			cell28.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell28.setCellValue(new HSSFRichTextString(object2String(rsMap.get("is_approve"))));
			
			HSSFCell cell29 = hssfRow.createCell( seq++);
			cell29.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell29.setCellValue(new HSSFRichTextString(object2String(rsMap.get("is_syn"))));
		}
		
		if("writeoff".equals(type)){
			HSSFCell cell21 = hssfRow.createCell( seq++);
			cell21.setCellType(HSSFCell.CELL_TYPE_STRING);
			cell21.setCellValue(new HSSFRichTextString(object2String(rsMap.get("ABS_FLAG"))));
		}
	}
	
	
	private String object2String(Object o){
		return o != null ? o.toString() : null;
	}
	
	
	public String getCashDeposit(Object all,Object percent){
		Double allAmt = all != null ? new Double(all.toString()) : 0;
		Double pcent = percent != null ? new Double(percent.toString()) : 0;
		return new Double(allAmt * pcent * 0.01).toString();
	}
	
}
