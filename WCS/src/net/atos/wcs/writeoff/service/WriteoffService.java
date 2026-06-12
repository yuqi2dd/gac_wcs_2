package net.atos.wcs.writeoff.service;

import java.io.File;
import java.io.FileWriter;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import net.atos.wcs.docexport.ContentMapGenerator;
import net.atos.wcs.docexport.SMEContentMapGenerator;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.repossessionentry.RepossEntry;
import net.atos.wcs.entity.writeoff.Interest;
import net.atos.wcs.entity.writeoff.Writeoffs;
import net.atos.wcs.entity.writeoffAmt.WriteoffAmt;
import net.atos.wcs.repossession.service.RepossHelper;
import net.atos.wcs.task.helper.TaskHelper;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.springframework.jdbc.core.RowMapper;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.entities.generated.User;
import workbench.utils.CSVWriter;
import workbench.utils.DateUtils;
import workbench.utils.PropertiesFileUtil;
import workbench.utils.StringUtils;

/**
 * @author Administrator
 *
 */

public class WriteoffService{
	private WriteoffService writeoffservice;
	
	static Properties p =PropertiesFileUtil.loadProperties("Interface.properties", 5); 
	
	private static String CMS_LINK_NAME_INTERFACE  = p.getProperty("WCS_DBLINK_NAME");
	
	static Logger logger = Logger.getLogger(WriteoffService.class );
	
	//查询待核销案件
	public static SQL getPreWriteoffSQL(String contractNo,String writeOffFlag,String customName,String loanClassificationDsc,String cityRegion,String stateNme,String cityNme,String lnclsOverdue,String lnclsOperator,String createDateOperator,String writeOffCreateDate) {
		SqlBuilder sb = SQL.begin();
		/*sb.sql("SELECT cc.CASE_ID as caseId,ct.CONTRACT_ID as contractId,wo.WRITE_OFF_FLAG as writeOffFlag, cc.write_off_reason as writeOffReason, " +
				"wo.contractNo,wo.customerName,cc.REGION_CDE as CityRegion,cc.STATE_NME AS stateNme,cc.city_nme AS cityNme," +
				"CC.FINANCED_AMT as FinancedAmt,CC.OVERDUE_DD as overdueDD,CC.RESIDE_DUE_PRINCIPAL_AMT as residuePrincipalAmt,lc.LOAN_CLASSIFICATION_DSC loanClassificationDsc,WO.CMSREMARK from BD_WRITEOFFS wo " +
				"LEFT JOIN CM_CASE_SUM cc ON wo.case_id=cc.case_id LEFT JOIN CONTRACT ct ON cc.CONTRACT_ID=CT.CONTRACT_ID LEFT JOIN LOAN_CLASSIFICATION_CODE lc ON ct.LOAN_CLASSIFICATION_CDE=LC.LOAN_CLASSIFICATION_CDE WHERE CC.DISPLAY_FLAG!='N'");*/
		sb.sql("SELECT cc.CASE_ID as caseId,ct.CONTRACT_ID as contractId,wo.WRITE_OFF_FLAG as writeOffFlag, cc.write_off_reason as writeOffReason, " +
		"wo.contractNo,wo.customerName,cc.REGION_CDE as CityRegion,cc.STATE_NME AS stateNme,cc.city_nme AS cityNme," +
		"CC.FINANCED_AMT as FinancedAmt,CC.OVERDUE_DD as overdueDD,CC.RESIDE_DUE_PRINCIPAL_AMT as residuePrincipalAmt," +
		"lc.LOAN_CLASSIFICATION_DSC loanClassificationDsc,WO.CMSREMARK,wo.CHECK_REJECT_REASON rejectReason," +
		"c.suspense_dd suspenseDd,cc.abs_flag absFlag,c.lncls_overdue_dd lnclsOverdueDd " +
		"from BD_WRITEOFFS wo " +
		"join th_ru_task  trt  on trt.case_id=wo.case_id and trt.task_category_id='PRE_WRTOFF' and trt.closed_time is null " +
		"LEFT JOIN CM_CASE_SUM cc ON wo.case_id=cc.case_id LEFT JOIN CONTRACT ct ON cc.CONTRACT_ID=CT.CONTRACT_ID " +
		"LEFT JOIN LOAN_CLASSIFICATION_CODE lc ON ct.LOAN_CLASSIFICATION_CDE=LC.LOAN_CLASSIFICATION_CDE " +
		"LEFT JOIN contract c on c.external_contract_nbr=wo.contractno "+
		"WHERE CC.DISPLAY_FLAG!='N'  and CC.SME_FLAG = 'N'");
		if(contractNo!=null && !"".equals(contractNo)){
			sb.sql(" and wo.contractNo like ?","%"+contractNo.trim()+"%");
		}
		if(customName!=null && !"".equals(customName)){
			sb.sql(" and wo.customerName like ?","%"+customName.trim()+"%");
		}
		if(loanClassificationDsc!=null && !"".equals(loanClassificationDsc)){
			sb.sql(" and lc.LOAN_CLASSIFICATION_DSC like ?","%"+loanClassificationDsc.trim()+"%");
		}
		if(writeOffFlag!=null && !"".equals(writeOffFlag)){
			sb.sql(" and wo.write_Off_Flag=?",writeOffFlag);
		}else{
			sb.sql(" and wo.write_Off_Flag!=?","Y");
		}
		
		if(cityRegion!=null && !"".equals(cityRegion)){
			sb.sql(" and cc.REGION_CDE like ?","%"+cityRegion.trim()+"%");
		}
		
		if(stateNme!=null && !"".equals(stateNme)){
			sb.sql(" and cc.STATE_NME like ?","%"+stateNme.trim()+"%");
		}
		
		if(cityNme!=null && !"".equals(cityNme)){
			sb.sql(" and cc.city_nme like ?","%"+cityNme.trim()+"%");
		}
		if(lnclsOverdue!=null && !"".equals(lnclsOverdue)){
			if("1".equals(lnclsOperator)){
				sb.sql(" and c.lncls_overdue_dd  > ?",lnclsOverdue.trim());
			}else if("2".equals(lnclsOperator)){
				sb.sql(" and c.lncls_overdue_dd  < ?",lnclsOverdue.trim());
			}else{
				sb.sql(" and c.lncls_overdue_dd  = ?",lnclsOverdue.trim());
			}
		}
		if(writeOffCreateDate!=null && !"".equals(writeOffCreateDate)){
			if("1".equals(createDateOperator)){
				sb.sql(" and to_date(to_char(trt.create_time,'yyyy-mm-dd'),'yyyy-mm-dd') > to_date('"+writeOffCreateDate+"','yyyy-mm-dd') ");
			}else if("2".equals(createDateOperator)){
				sb.sql(" and to_date(to_char(trt.create_time,'yyyy-mm-dd'),'yyyy-mm-dd') < to_date('"+writeOffCreateDate+"','yyyy-mm-dd') ");
			}else{
				sb.sql(" and to_date(to_char(trt.create_time,'yyyy-mm-dd'),'yyyy-mm-dd') = to_date('"+writeOffCreateDate+"','yyyy-mm-dd') ");
			}
			
		}
		
		sb.sql(" order by DECODE(wo.WRITE_OFF_FLAG,'P',1,'R',2,'E',3,'B',4,'W',5)");
		SQL sqlUserStr = sb.end();
		return sqlUserStr;
	}
	//查询SME待核销案件
	public static SQL getSMEPreWriteoffSQL(String contractNo,String writeOffFlag,String customName,String loanClassificationDsc,String cityRegion,String stateNme,String cityNme,String lnclsOverdue,String lnclsOperator,String createDateOperator,String writeOffCreateDate) {
		SqlBuilder sb = SQL.begin();
		sb.sql("SELECT wo.CASE_ID as caseId,wo.CONTRACT_ID as contractId,wo.WRITE_OFF_FLAG as writeOffFlag, cc.write_off_reason as writeOffReason, " +
				"wo.contractNo,wo.customerName,cc.REGION_CDE as CityRegion,cc.STATE_NME AS stateNme,cc.city_nme AS cityNme," +
				"CC.FINANCED_AMT as FinancedAmt,CC.OVERDUE_DD as overdueDD,CC.RESIDE_DUE_PRINCIPAL_AMT as residuePrincipalAmt," +
				"lc.LOAN_CLASSIFICATION_DSC loanClassificationDsc,WO.CMSREMARK,wo.CHECK_REJECT_REASON rejectReason," +
				"c.suspense_dd suspenseDd,cc.abs_flag absFlag,c.lncls_overdue_dd lnclsOverdueDd " +
				"from BD_WRITEOFFS wo " +
				"join th_ru_task  trt  on trt.case_id=wo.case_id and trt.task_category_id='PRE_SMEOFF' and trt.closed_time is null " +
				"LEFT JOIN CM_CASE_SUM cc ON wo.case_id=cc.case_id LEFT JOIN CONTRACT ct ON cc.CONTRACT_ID=CT.CONTRACT_ID " +
				"LEFT JOIN LOAN_CLASSIFICATION_CODE lc ON ct.LOAN_CLASSIFICATION_CDE=LC.LOAN_CLASSIFICATION_CDE " +
				"LEFT JOIN contract c on c.external_contract_nbr=wo.contractno "+
				"WHERE CC.DISPLAY_FLAG!='N'  and CC.SME_FLAG = 'Y'");
		if(contractNo!=null && !"".equals(contractNo)){
			sb.sql(" and wo.contractNo like ?","%"+contractNo.trim()+"%");
		}
		if(customName!=null && !"".equals(customName)){
			sb.sql(" and wo.customerName like ?","%"+customName.trim()+"%");
		}
		if(loanClassificationDsc!=null && !"".equals(loanClassificationDsc)){
			sb.sql(" and lc.LOAN_CLASSIFICATION_DSC like ?","%"+loanClassificationDsc.trim()+"%");
		}
		if(writeOffFlag!=null && !"".equals(writeOffFlag)){
			sb.sql(" and wo.write_Off_Flag=?",writeOffFlag);
		}else{
			sb.sql(" and wo.write_Off_Flag!=?","Y");
		}
		
		if(cityRegion!=null && !"".equals(cityRegion)){
			sb.sql(" and cc.REGION_CDE like ?","%"+cityRegion.trim()+"%");
		}
		
		if(stateNme!=null && !"".equals(stateNme)){
			sb.sql(" and cc.STATE_NME like ?","%"+stateNme.trim()+"%");
		}
		
		if(cityNme!=null && !"".equals(cityNme)){
			sb.sql(" and cc.city_nme like ?","%"+cityNme.trim()+"%");
		}
		
		if(lnclsOverdue!=null && !"".equals(lnclsOverdue)){
			if("1".equals(lnclsOperator)){
				sb.sql(" and c.lncls_overdue_dd  > ?",lnclsOverdue.trim());
			}else if("2".equals(lnclsOperator)){
				sb.sql(" and c.lncls_overdue_dd  < ?",lnclsOverdue.trim());
			}else{
				sb.sql(" and c.lncls_overdue_dd  = ?",lnclsOverdue.trim());
			}
		}
		if(writeOffCreateDate!=null && !"".equals(writeOffCreateDate)){
			if("1".equals(createDateOperator)){
				sb.sql(" and to_date(to_char(trt.create_time,'yyyy-mm-dd'),'yyyy-mm-dd') > to_date('"+writeOffCreateDate+"','yyyy-mm-dd') ");
			}else if("2".equals(createDateOperator)){
				sb.sql(" and to_date(to_char(trt.create_time,'yyyy-mm-dd'),'yyyy-mm-dd') < to_date('"+writeOffCreateDate+"','yyyy-mm-dd') ");
			}else{
				sb.sql(" and to_date(to_char(trt.create_time,'yyyy-mm-dd'),'yyyy-mm-dd') = to_date('"+writeOffCreateDate+"','yyyy-mm-dd') ");
			}
			
		}
		
		sb.sql(" order by DECODE(wo.WRITE_OFF_FLAG,'P',1,'R',2,'E',3,'B',4,'W',5)");
		SQL sqlUserStr = sb.end();
		return sqlUserStr;
	}
	
	public void writeOff(String caseid, String requestUserID,
			String reqeustUserName, Double approvedPrincipal,
			Double approvedInterest, Double approvedODI, Double approvedCharge,
			String strApprovedDate, String ncaWriteoffFlag,
			String writeOffReason, String remark) {
		String caseSql = "update CM_CASE_SUM set WRITE_OFF_FLAG ='P',WRITE_OFF_REASON = '"
				+ writeOffReason + "' where CASE_ID ='" + caseid + "'";

		String writeoffsql = "update BD_WRITEOFFS set NCA_WRITEOFF_FLAG = '"
				+ ncaWriteoffFlag
				+ "',USERID='"
				+ requestUserID
				+ "',USERNAME='"
				+ reqeustUserName
				+ "',WRITE_OFF_FLAG ='P',APPLY_PRICIPAL="
				+ approvedPrincipal
				+ ",APPLY_INTEREST="
				+ approvedInterest
				+ ","
				+ "APPLY_PENALTY="
				+ approvedODI
				+ ",APPLY_CHARGE="
				+ approvedCharge
				+ ",APPROVED_DATE=TO_DATE('"
				+ strApprovedDate
				+ "', 'yyyyMMdd'),remark='"
				+ remark
				+ "' where CASE_ID ='"
				+ caseid + "'";
		if (caseid != null && !"".equals(caseid)) {
			CaseSumNew csn = (CaseSumNew) HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseid);
			if (csn != null) {
				BigDecimal eTCharge = TaskHelper.getEtCharge(csn);// 提前还款手续费
				BigDecimal litiFee = new ContentMapGenerator(caseid).getLitiFee();// 诉讼费
				RepossEntry ry =RepossHelper.getInstance().getRepossByContractNo(caseid, null);
						//(RepossEntry) HibernateTemplateEx.getInstance().get(RepossEntry.class, caseid);
				BigDecimal parkingFee = new BigDecimal(0);// 停车费
				if (ry != null && ry.getParkingFee() != null) {
					parkingFee = new BigDecimal(ry.getParkingFee());
				}
				BigDecimal odChargeAmt = csn.getOdChargeAmt() == null ? new BigDecimal(0) : csn.getOdChargeAmt().setScale(2,BigDecimal.ROUND_HALF_UP);// 逾期费用=收车+催收工本费+其他费用
				BigDecimal repossFeeAmt = csn.getRespossFeeAmt() == null ? new BigDecimal(0) : csn.getRespossFeeAmt().setScale(2,BigDecimal.ROUND_HALF_UP);// 收车费
				BigDecimal odCollFeeAmt = csn.getOdCollFeeAmt() == null ? new BigDecimal(0) : csn.getOdCollFeeAmt().setScale(2,BigDecimal.ROUND_HALF_UP);// 催收工本费
				BigDecimal otherFee = odChargeAmt.subtract(repossFeeAmt).subtract(odCollFeeAmt).setScale(2, BigDecimal.ROUND_HALF_UP);// 其他费用

				// 核销申请记录当前案件的各金额值，用于核销后诉讼文书导出
				WriteoffAmt writeoffamt = new WriteoffAmt();
				writeoffamt.setCaseId(caseid);
				writeoffamt.setContractNo(csn.getContractNo());
				writeoffamt.setOdInterestAmt(csn.getOdInterestAmt() == null ? new BigDecimal(0) : csn.getOdInterestAmt());// 到期利息
				writeoffamt.setUndueInterestAmt(csn.getUndueInterestAmt() == null ? new BigDecimal(0) : csn.getUndueInterestAmt());// 应收利息
				writeoffamt.setOdPenaltyAmt(csn.getOdPenaltyAmt() == null ? new BigDecimal(0) : csn.getOdPenaltyAmt());// 逾期罚息
				writeoffamt.setEtCharge(eTCharge);// 提前还款手续费
				writeoffamt.setOdCollFeeAmt(odCollFeeAmt);// 催收工本费
				writeoffamt.setParkingFee(repossFeeAmt.add(parkingFee));// 收车费
				writeoffamt.setLitiFee(litiFee);// 诉讼费用
				writeoffamt.setOtherFee(otherFee);// 其他费用
				HibernateTemplateEx.getInstance().save(writeoffamt);
			}
		}
		this.updWriteOffFlag(caseSql, writeoffsql);
	}
	public void SMEwriteOff(String caseid,String contractNo, String requestUserID,
			String reqeustUserName, Double approvedPrincipal,
			Double approvedInterest, Double approvedODI, Double approvedCharge,
			String strApprovedDate, String ncaWriteoffFlag,
			String writeOffReason, String remark) {
		String caseSql = "update CM_CONTRACT_SUM set WRITE_OFF_FLAG ='P',WRITE_OFF_REASON = '"
				+ writeOffReason + "' where CASE_ID ='" + caseid + "' and CONTRACT_NO = '"+contractNo+"'";
		
		String writeoffsql = "update BD_WRITEOFFS set NCA_WRITEOFF_FLAG = '"
				+ ncaWriteoffFlag
				+ "',USERID='"
				+ requestUserID
				+ "',USERNAME='"
				+ reqeustUserName
				+ "',WRITE_OFF_FLAG ='P',APPLY_PRICIPAL="
				+ approvedPrincipal
				+ ",APPLY_INTEREST="
				+ approvedInterest
				+ ","
				+ "APPLY_PENALTY="
				+ approvedODI
				+ ",APPLY_CHARGE="
				+ approvedCharge
				+ ",APPROVED_DATE=TO_DATE('"
				+ strApprovedDate
				+ "', 'yyyyMMdd'),remark='"
				+ remark
				+ "' where CASE_ID ='"
				+ caseid + "'"
				+ " and CONTRACTNO = '"
				+ contractNo + "'";
		if (caseid != null && !"".equals(caseid)) {
			//根据caseid和合同号查询汇总信息
			SQL hql = SQL.begin().sql("from ContractSum where caseId=?",caseid)
					.sql(" and contractNo=?",contractNo).end();
			ContractSum csn = (ContractSum)HibernateTemplateEx.getInstance().findOneByHql(hql);
			if (csn != null) {
				BigDecimal eTCharge = TaskHelper.getContractEtCharge(csn);// 提前还款手续费
				BigDecimal litiFee = new SMEContentMapGenerator(caseid,contractNo).getLitiFee();// 诉讼费
				//根据caseid和合同号查询收车登记信息
//				SQL repossEntryhql = SQL.begin().sql("from RepossEntry where caseId=?",caseid)
//						.sql(" and contractNo=?",contractNo).end();
				RepossEntry ry = RepossHelper.getInstance().getRepossByContractNo(caseid, contractNo);
				//(RepossEntry)HibernateTemplateEx.getInstance().findOneByHql(repossEntryhql);
				//RepossEntry ry = (RepossEntry) HibernateTemplateEx.getInstance().get(RepossEntry.class, caseid);
				BigDecimal parkingFee = new BigDecimal(0);// 停车费
				if (ry != null && ry.getParkingFee() != null) {
					parkingFee = new BigDecimal(ry.getParkingFee());
				}
				BigDecimal odChargeAmt = csn.getOdChargeAmt() == null ? new BigDecimal(0) : csn.getOdChargeAmt().setScale(2,BigDecimal.ROUND_HALF_UP);// 逾期费用=收车+催收工本费+其他费用
				BigDecimal repossFeeAmt = csn.getRespossFeeAmt() == null ? new BigDecimal(0) : csn.getRespossFeeAmt().setScale(2,BigDecimal.ROUND_HALF_UP);// 收车费
				BigDecimal odCollFeeAmt = csn.getOdCollFeeAmt() == null ? new BigDecimal(0) : csn.getOdCollFeeAmt().setScale(2,BigDecimal.ROUND_HALF_UP);// 催收工本费
				BigDecimal otherFee = odChargeAmt.subtract(repossFeeAmt).subtract(odCollFeeAmt).setScale(2, BigDecimal.ROUND_HALF_UP);// 其他费用
				
				// 核销申请记录当前案件的各金额值，用于核销后诉讼文书导出
				WriteoffAmt writeoffamt = new WriteoffAmt();
				writeoffamt.setCaseId(caseid);
				writeoffamt.setContractNo(contractNo);
				writeoffamt.setOdInterestAmt(csn.getOdInterestAmt() == null ? new BigDecimal(0) : csn.getOdInterestAmt());// 到期利息
				writeoffamt.setUndueInterestAmt(csn.getUndueInterestAmt() == null ? new BigDecimal(0) : csn.getUndueInterestAmt());// 应收利息
				writeoffamt.setOdPenaltyAmt(csn.getOdPenaltyAmt() == null ? new BigDecimal(0) : csn.getOdPenaltyAmt());// 逾期罚息
				writeoffamt.setEtCharge(eTCharge);// 提前还款手续费
				writeoffamt.setOdCollFeeAmt(odCollFeeAmt);// 催收工本费
				writeoffamt.setParkingFee(repossFeeAmt.add(parkingFee));// 收车费
				writeoffamt.setLitiFee(litiFee);// 诉讼费用
				writeoffamt.setOtherFee(otherFee);// 其他费用
				HibernateTemplateEx.getInstance().save(writeoffamt);
			}
		}
		this.updWriteOffFlag(caseSql, writeoffsql);
	}
	//查询核销清单数据
	public static SQL getWriteOffDataSQL(String contractNo,String writeOffFlag,String customName,String loanClassificationDsc,String cityRegion,String stateNme,String cityNme,String lnclsOverdue,String lnclsOperator,String createDateOperator,String writeOffCreateDate){
		SqlBuilder sb = SQL.begin();
		sb.sql("SELECT wo.contractNo," +
				"(cc.reside_due_principal_amt*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS reside_principal_gac," +
				"to_char(trt.create_time,'yyyy-mm-dd')," +
				"(cc.residue_interest_amt*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS residue_interest_gac," +
				"(cc.od_Penalty_Amt*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS penalty_gac," +
				" 0 as total_et_charge_gac," +
				" (cc.OD_CHARGE_AMT*(100-NVL(ca.JNT_FINC_SHRG_PCNT,0)) *0.01) AS total_collection_charge_gac," +
				"'' AS APPLY_PRICIPAL_gac," +
				"cc.WRITE_OFF_REASON," +
				"decode(wo.NCA_WRITEOFF_FLAG,'Y','是','N','否') as NCA_WRITEOFF_FLAG," +
				"ct.proposal_nbr proposqlNbr,cc.business_partner_nme businessPartnerNme," +
				"cc.overdue_dd overdueDD,lc.LOAN_CLASSIFICATION_DSC loanClassificationDsc,decode(cc.reposs_status,'Y','已收车','N','未收车','P','已放车') repossStatus," +
				"cc.abs_flag absFlag,to_char(cc.CONTRACT_START_DATE,'yyyy-mm-dd') contractStartDate,cc.financed_amt financedAmt_gac,ct.lncls_overdue_dd  lnclsOverdueDd," +
				"cc.JL_FLAG," +
				"ca.JNT_FINC_SHRG_PCNT," +
				"(100-ca.JNT_FINC_SHRG_PCNT) AS gac_pcnt," +
				"bm.BUSINESS_PARTNER_NME," +
				"cc.financed_amt financedAmt," +
				"cc.reside_due_principal_amt," +
				"cc.residue_interest_amt," +
				"cc.od_Penalty_Amt," +
				"0 AS total_et_charge," +
				"cc.OD_CHARGE_AMT AS total_collection_charge," +
				"'' AS APPLY_PRICIPAL" +
				" from BD_WRITEOFFS wo " +
				" JOIN th_ru_task trt ON trt.case_id = wo.case_id AND trt.task_category_id = 'PRE_WRTOFF' AND trt.closed_time IS NULL"+
				" LEFT JOIN CM_CASE_SUM cc ON wo.case_id=cc.case_id left join BD_REPOSS_ENTRY re on cc.case_id = re.case_id " +
				" LEFT JOIN contract ct on ct.contract_Id=cc.contract_Id "+
				" LEFT JOIN LOAN_CLASSIFICATION_CODE lc ON ct.LOAN_CLASSIFICATION_CDE=LC.LOAN_CLASSIFICATION_CDE " +
				" LEFT JOIN CONTRACT_ASSET ca ON cc.CONTRACT_ID = ca.CONTRACT_ID " +
				" LEFT JOIN BP_MAIN bm ON ct.JNT_FNCR_BP_ID = bm.BUSINESS_PARTNER_ID " +
				" WHERE CC.DISPLAY_FLAG!='N'   and CC.SME_FLAG = 'N'");
		if(contractNo!=null && !"".equals(contractNo)){
			sb.sql(" and wo.contractNo like ?","%"+contractNo.trim()+"%");
		}
		if(customName!=null && !"".equals(customName)){
			sb.sql(" and wo.customerName like ?","%"+customName.trim()+"%");
		}
		if(loanClassificationDsc!=null && !"".equals(loanClassificationDsc)){
			sb.sql(" and lc.LOAN_CLASSIFICATION_DSC like ?","%"+loanClassificationDsc.trim()+"%");
		}
		if(writeOffFlag!=null && !"".equals(writeOffFlag)){
			sb.sql(" and wo.write_Off_Flag=?",writeOffFlag);
		}else{
			sb.sql(" and wo.write_Off_Flag!='Y'");
		}
		if(cityRegion!=null && !"".equals(cityRegion)){
			sb.sql(" and cc.REGION_CDE like ?","%"+cityRegion.trim()+"%");
		}
		
		if(stateNme!=null && !"".equals(stateNme)){
			sb.sql(" and cc.STATE_NME like ?","%"+stateNme.trim()+"%");
		}
		
		if(cityNme!=null && !"".equals(cityNme)){
			sb.sql(" and cc.city_nme like ?","%"+cityNme.trim()+"%");
		}
		if(lnclsOverdue!=null && !"".equals(lnclsOverdue)){
			if("1".equals(lnclsOperator)){
				sb.sql(" and ct.lncls_overdue_dd  > ?",lnclsOverdue.trim());
			}else if("2".equals(lnclsOperator)){
				sb.sql(" and ct.lncls_overdue_dd  < ?",lnclsOverdue.trim());
			}else{
				sb.sql(" and ct.lncls_overdue_dd  = ?",lnclsOverdue.trim());
			}
		}
		if(writeOffCreateDate!=null && !"".equals(writeOffCreateDate)){
			if("1".equals(createDateOperator)){
				sb.sql(" and to_date(to_char(trt.create_time,'yyyy-mm-dd'),'yyyy-mm-dd') > to_date('"+writeOffCreateDate+"','yyyy-mm-dd') ");
			}else if("2".equals(createDateOperator)){
				sb.sql(" and to_date(to_char(trt.create_time,'yyyy-mm-dd'),'yyyy-mm-dd') < to_date('"+writeOffCreateDate+"','yyyy-mm-dd') ");
			}else{
				sb.sql(" and to_date(to_char(trt.create_time,'yyyy-mm-dd'),'yyyy-mm-dd') = to_date('"+writeOffCreateDate+"','yyyy-mm-dd') ");
			}
			
		}
		SQL sqlUserStr = sb.end();
		return sqlUserStr;
	}
	//查询SME核销清单数据
	public static SQL getSMEWriteOffDataSQL(String contractNo,String writeOffFlag,String customName,String loanClassificationDsc,String cityRegion,String stateNme,String cityNme,String lnclsOverdue,String lnclsOperator,String createDateOperator,String writeOffCreateDate){
		SqlBuilder sb = SQL.begin();
		sb.sql("SELECT wo.contractNo,cc.reside_due_principal_amt,to_char(trt.create_time,'yyyy-mm-dd')," +
				"cc.residue_interest_amt,cc.od_Penalty_Amt," +
				" 0 as total_et_charge," +
				" cc.OD_CHARGE_AMT as total_collection_charge," +
				"'' as APPLY_PRICIPAL,cc.WRITE_OFF_REASON," +
				"decode(wo.NCA_WRITEOFF_FLAG,'Y','是','N','否') as NCA_WRITEOFF_FLAG," +
				"ct.proposal_nbr proposqlNbr,cc.business_partner_nme businessPartnerNme," +
				"cc.overdue_dd overdueDD,lc.LOAN_CLASSIFICATION_DSC loanClassificationDsc,decode(cc.reposs_status,'Y','已收车','N','未收车','P','已放车') repossStatus," +
				"cc.abs_flag absFlag,to_char(cc.CONTRACT_START_DATE,'yyyy-mm-dd') contractStartDate,cc.financed_amt financedAmt,ct.lncls_overdue_dd  lnclsOverdueDd from BD_WRITEOFFS wo " +
				" JOIN th_ru_task trt ON trt.case_id = wo.case_id AND trt.task_category_id = 'PRE_SMEOFF' AND trt.closed_time IS NULL"+
				" LEFT JOIN CM_CASE_SUM cc ON wo.case_id=cc.case_id left join BD_REPOSS_ENTRY re on cc.case_id = re.case_id " +
				" LEFT JOIN contract ct on ct.contract_Id=cc.contract_Id "+
				" LEFT JOIN LOAN_CLASSIFICATION_CODE lc ON ct.LOAN_CLASSIFICATION_CDE=LC.LOAN_CLASSIFICATION_CDE " +
				" WHERE CC.DISPLAY_FLAG!='N' and CC.SME_FLAG = 'Y'");
		if(contractNo!=null && !"".equals(contractNo)){
			sb.sql(" and wo.contractNo like ?","%"+contractNo.trim()+"%");
		}
		if(customName!=null && !"".equals(customName)){
			sb.sql(" and wo.customerName like ?","%"+customName.trim()+"%");
		}
		if(loanClassificationDsc!=null && !"".equals(loanClassificationDsc)){
			sb.sql(" and lc.LOAN_CLASSIFICATION_DSC like ?","%"+loanClassificationDsc.trim()+"%");
		}
		if(writeOffFlag!=null && !"".equals(writeOffFlag)){
			sb.sql(" and wo.write_Off_Flag=?",writeOffFlag);
		}else{
			sb.sql(" and wo.write_Off_Flag!='Y'");
		}
		if(cityRegion!=null && !"".equals(cityRegion)){
			sb.sql(" and cc.REGION_CDE like ?","%"+cityRegion.trim()+"%");
		}
		
		if(stateNme!=null && !"".equals(stateNme)){
			sb.sql(" and cc.STATE_NME like ?","%"+stateNme.trim()+"%");
		}
		
		if(cityNme!=null && !"".equals(cityNme)){
			sb.sql(" and cc.city_nme like ?","%"+cityNme.trim()+"%");
		}
		if(lnclsOverdue!=null && !"".equals(lnclsOverdue)){
			if("1".equals(lnclsOperator)){
				sb.sql(" and ct.lncls_overdue_dd  > ?",lnclsOverdue.trim());
			}else if("2".equals(lnclsOperator)){
				sb.sql(" and ct.lncls_overdue_dd  < ?",lnclsOverdue.trim());
			}else{
				sb.sql(" and ct.lncls_overdue_dd  = ?",lnclsOverdue.trim());
			}
		}
		if(writeOffCreateDate!=null && !"".equals(writeOffCreateDate)){
			if("1".equals(createDateOperator)){
				sb.sql(" and to_date(to_char(trt.create_time,'yyyy-mm-dd'),'yyyy-mm-dd') > to_date('"+writeOffCreateDate+"','yyyy-mm-dd') ");
			}else if("2".equals(createDateOperator)){
				sb.sql(" and to_date(to_char(trt.create_time,'yyyy-mm-dd'),'yyyy-mm-dd') < to_date('"+writeOffCreateDate+"','yyyy-mm-dd') ");
			}else{
				sb.sql(" and to_date(to_char(trt.create_time,'yyyy-mm-dd'),'yyyy-mm-dd') = to_date('"+writeOffCreateDate+"','yyyy-mm-dd') ");
			}
			
		}
		SQL sqlUserStr = sb.end();
		return sqlUserStr;
	}
	//查询已核销台账记录
	public static SQL getWriteoffExport(String currentDate) {
		SQL sqlUserStr = SQL.begin().sql("SELECT WO.contractno,WO.BUSINESS_PARTNER_NME,to_char(wo.CONTRACT_START_DTE,'yyyy-mm-dd'),WO.CONTRACT_TRM," +
				"to_char(WO.due_dte,'yyyy-mm-dd'),to_char(wo.CMSWRITEOFFDATE,'yyyy-mm-dd'),WO.CMS_PACKAGE_PRINCIPAL,WO.CMS_PACKAGE_INTEREST,WO.CMS_PACKAGE_CHARGE," +
				"WO.SPECIFIC_PROVISION_AMT,WO.STATUS, wo.dates,WO.WCS_INTEREST,WO.WCS_CHARGE,"+
				"to_char(EY.ENTRY_TIME,'yyyy-mm-dd')," +
				"EY.REPAYMENT_AMT,EY.PRINCIPAL,NVL(EY.PACKAGE_INTEREST1,0) + NVL(EY.PACKAGE_INTEREST2,0) AS INTEREST," +
				"NVL(EY.PACKAGE_CHARGE1,0) + NVL(EY.PACKAGE_CHARGE2,0) as CHARGE,EY.OTHER_CHARGE," +
				" fee.waive_type,fee.waive_amt,fee.approve_dt,fee.waive_percent, fee.proposer,fee.waive_rental,fee.charge_code,fee.is_approve,fee.is_syn from WRITEOFFVIEW2 " +
				"wo LEFT JOIN ENTRYVIEW ey ON WO.CASE_ID = EY.CASE_ID and ey.entry_id not in ( select bwh.waiveoff_id from bd_writeoffs_his bwh where bwh.status = 'Y' and bwh.case_id = ey.CASE_ID and bwh.operate_flag = '2') "+
				"left join FEEVIEW FEE on FEE.case_id=WO.case_id and fee.id not in ( select bwh.waiveoff_id from bd_writeoffs_his bwh where bwh.status = 'Y' and bwh.case_id =fee.CASE_ID and bwh.operate_flag = '1') " 
				).end();
		return sqlUserStr;
	}
	
	 //查询催收记录
	
	public  List getCollectRecords(String caseId) {
		List list = null;
		String sql = "select to_char(bcc.CREATE_DATETIME,'yyyy-MM-dd') ||'/'|| bcc.COLLECTION_USER ||'/'|| bcc.COLLECTION_CODE_NAME ||'/'|| bcc.COLLECTION_CODE_COMMENT ||'/'|| bcc.COLLECTION_COMMENT  as \"时间/催收员/催收代码/名称/备注\" " +
				"from BD_CUST_COLLECTION bcc  where bcc.case_id=? order by bcc.CREATE_DATETIME";
		list = JdbcTemplateEx.getInstance().query(sql, new String[] { caseId },new MyRowMapper());
		return list;
	}
	
	public  List getWCSCollectRecords(Long contractId) {
		List list = null;
		String sql = "select to_char(cfd.EXECUTION_DTE,'yyyy-MM-dd') ||'/'|| cfd.COLLECTOR_COMMENT_TXT as \"行动时间/备注\" " +
				"from COLLECTION_FOLLOWUP_DETAIL cfd  where cfd.CONTRACT_ID=? order by cfd.EXECUTION_DTE";
		list = JdbcTemplateEx.getInstance().query(sql, new Long[] { contractId },new MyRowMapper());
		return list;
	}
	
	//更新核销标志
	private void updWriteOffFlag(String caseSql,String writeoffsql) {
				JdbcTemplateEx.getInstance().execute(caseSql);
				JdbcTemplateEx.getInstance().execute(writeoffsql);
	}
	
	//保存核销记录
	public void saveWriteOff(final CaseSumNew caseSum,final Writeoffs writeOffs) {
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				HibernateTemplateEx.getInstance().save(writeOffs);
				HibernateTemplateEx.getInstance().update(caseSum);
				return null;
			}
		});
	}
	
	//查询已核销案件
	public static SQL getWriteoffSQL(String contractNo,String customName) {

		SqlBuilder sb = SQL.begin();
		sb.sql("SELECT wo.writeoff_id writeoffId,wo.status status,cc.CASE_ID as caseId,decode(wo.WRITE_OFF_FLAG,'Y','已核销') as writeOffFlag,wo.NCA_WRITEOFF_FLAG as ncaWriteoffFlag,cc.write_off_reason as writeOffReason,cc.display_flag as collectionStatus, " +
				"wo.contractNo,wo.customerName,cc.REGION_CDE as CityRegion,cc.STATE_NME AS stateNme,cc.city_nme AS cityNme," +
				"CC.FINANCED_AMT as FinancedAmt,CC.OVERDUE_DD as overdueDD,wo.CMS_PACKAGE_PRINCIPAL as cmsPackagePrincipal,wo.CMS_PACKAGE_INTEREST as cmsPackageInterest," +
				"wo.CMS_PACKAGE_CHARGE as cmsPackageCharge,wo.PACKAGE_PRINCIPAL as packagePrincipal,wo.PACKAGE_INTEREST as packageInterest,wo.PACKAGE_CHARGE as packageCharge," +
				"wo.WCS_INTEREST wcsInterest,wo.WCS_CHARGE as wcsCharge, CC.ABS_FLAG as absFlag ,c.lncls_overdue_dd as lnclsOverdueDd from BD_WRITEOFFS wo " +
				"LEFT JOIN CM_CASE_SUM cc ON wo.case_id=cc.case_id LEFT JOIN CONTRACT c ON wo.CONTRACTNO = c.EXTERNAL_CONTRACT_NBR WHERE wo.write_off_flag ='Y' and cc.DISPLAY_FLAG!='N' and CC.SME_FLAG = 'N'");
		if(contractNo!=null && !"".equals(contractNo)){
			sb.sql(" and wo.contractNo like ?","%"+contractNo.trim()+"%");
		}
		if(customName!=null && !"".equals(customName)){
			sb.sql(" and wo.customerName like ?","%"+customName.trim()+"%");
		}
		sb.sql(" order by wo.CMSWRITEOFFDATE desc");

		SQL sqlUserStr = sb.end();
		return sqlUserStr;
	}
	//查询已核销案件
	public static SQL getSMEWriteoffSQL(String contractNo,String customName) {

		SqlBuilder sb = SQL.begin();
		sb.sql("SELECT wo.writeoff_id writeoffId,wo.status status,cc.CASE_ID as caseId,decode(wo.WRITE_OFF_FLAG,'Y','已核销') as writeOffFlag,wo.NCA_WRITEOFF_FLAG as ncaWriteoffFlag,cc.write_off_reason as writeOffReason,cc.display_flag as collectionStatus, " +
				"wo.contractNo,wo.customerName,cc.REGION_CDE as CityRegion,cc.STATE_NME AS stateNme,cc.city_nme AS cityNme," +
				"CC.FINANCED_AMT as FinancedAmt,CC.OVERDUE_DD as overdueDD,wo.CMS_PACKAGE_PRINCIPAL as cmsPackagePrincipal,wo.CMS_PACKAGE_INTEREST as cmsPackageInterest," +
				"wo.CMS_PACKAGE_CHARGE as cmsPackageCharge,wo.PACKAGE_PRINCIPAL as packagePrincipal,wo.PACKAGE_INTEREST as packageInterest,wo.PACKAGE_CHARGE as packageCharge," +
				"wo.WCS_INTEREST wcsInterest,wo.WCS_CHARGE as wcsCharge,CC.ABS_FLAG as absFlag from BD_WRITEOFFS wo " +
				"LEFT JOIN CM_CASE_SUM cc ON wo.case_id=cc.case_id WHERE wo.write_off_flag ='Y' and cc.DISPLAY_FLAG!='N' and cc.SME_FLAG = 'Y'");
		if(contractNo!=null && !"".equals(contractNo)){
			sb.sql(" and wo.contractNo like ?","%"+contractNo.trim()+"%");
		}
		if(customName!=null && !"".equals(customName)){
			sb.sql(" and wo.customerName like ?","%"+customName.trim()+"%");
		}
		sb.sql(" order by wo.CMSWRITEOFFDATE desc");

		SQL sqlUserStr = sb.end();
		return sqlUserStr;
	}

	//按查询条件查询核销复核案件
	public static SQL getCheckWriteoffSQL(String contractNo,String customername,String writeoffReason){
		SqlBuilder sb = SQL.begin();
		sb.sql("select bw.writeoff_id writeoffId,bw.case_id caseId,bw.contractno contractNo,bw.customername customerName,bw.write_off_flag writeoffFlag,bw.remark remark," +
		"bw.approved_date approvedDate,bw.apply_pricipal applyPricipal,bw.apply_interest applyInterest,bw.apply_penalty applyPenalty,bw.apply_charge applyCharge," +
		"bw.userid userId,ccs.write_off_reason writeoffReason,bw.NCA_WRITEOFF_FLAG ncaWriteoffFlag,ccs.overdue_dd overdueDD,lc.LOAN_CLASSIFICATION_DSC loanClassificationDsc " +
		"from BD_WRITEOFFS bw join th_ru_task  trt  on trt.case_id=bw.case_id and trt.task_category_id='PRE_WRTOFF' and trt.closed_time is null and bw.write_off_flag='P' " +
		"LEFT JOIN CM_CASE_SUM ccs ON bw.case_id=ccs.case_id LEFT JOIN CONTRACT ct ON ccs.CONTRACT_ID=CT.CONTRACT_ID LEFT JOIN LOAN_CLASSIFICATION_CODE lc ON ct.LOAN_CLASSIFICATION_CDE=LC.LOAN_CLASSIFICATION_CDE WHERE CCs.DISPLAY_FLAG!='N' and CCS.SME_FLAG = 'N'");
		if(contractNo!=null && !"".equals(contractNo)){
			sb.sql(" and bw.contractNo like ?","%"+contractNo.trim()+"%");
		}
		if(customername!=null && !"".equals(customername)){
			sb.sql(" and bw.customername like ?","%"+customername.trim()+"%");
		}
		if(writeoffReason!=null && !"".equals(writeoffReason)){
			sb.sql(" and ccs.write_off_reason like ?","%"+writeoffReason.trim()+"%");
		}
		SQL sqlUserStr = sb.end();
		return sqlUserStr;
	}
	//按查询条件查询核销复核案件
	public static SQL getSMECheckWriteoffSQL(String contractNo,String customername,String writeoffReason){
		SqlBuilder sb = SQL.begin();
		sb.sql("select bw.writeoff_id writeoffId,bw.case_id caseId,bw.contractno contractNo,bw.customername customerName,bw.write_off_flag writeoffFlag,bw.remark remark," +
				"bw.approved_date approvedDate,bw.apply_pricipal applyPricipal,bw.apply_interest applyInterest,bw.apply_penalty applyPenalty,bw.apply_charge applyCharge," +
				"bw.userid userId,ccs.write_off_reason writeoffReason,bw.NCA_WRITEOFF_FLAG ncaWriteoffFlag,ccs.overdue_dd overdueDD,lc.LOAN_CLASSIFICATION_DSC loanClassificationDsc " +
				"from BD_WRITEOFFS bw join th_ru_task  trt  on trt.case_id=bw.case_id and trt.task_category_id='PRE_WRTOFF' and trt.closed_time is null and bw.write_off_flag='P' " +
				"LEFT JOIN CM_CASE_SUM ccs ON bw.case_id=ccs.case_id LEFT JOIN CONTRACT ct ON ccs.CONTRACT_ID=CT.CONTRACT_ID LEFT JOIN LOAN_CLASSIFICATION_CODE lc ON ct.LOAN_CLASSIFICATION_CDE=LC.LOAN_CLASSIFICATION_CDE WHERE CCs.DISPLAY_FLAG!='N'  and CCS.SME_FLAG = 'Y'");
		if(contractNo!=null && !"".equals(contractNo)){
			sb.sql(" and bw.contractNo like ?","%"+contractNo.trim()+"%");
		}
		if(customername!=null && !"".equals(customername)){
			sb.sql(" and bw.customername like ?","%"+customername.trim()+"%");
		}
		if(writeoffReason!=null && !"".equals(writeoffReason)){
			sb.sql(" and ccs.write_off_reason like ?","%"+writeoffReason.trim()+"%");
		}
		SQL sqlUserStr = sb.end();
		return sqlUserStr;
	}
	//复核不通过
	public static List<String> batchRejectCheck(final List<String> writeoffIdList,
			final String currUserId,final String rejectReason){
		final List<String> errorList = new ArrayList<String>();
		for (Iterator iterator = writeoffIdList.iterator(); iterator.hasNext();) {

			final String writeoffId = (String) iterator.next();
			final Writeoffs writeoff = (Writeoffs) EntityManager.get(Writeoffs.class,writeoffId);
			final CaseSumNew casesum=(CaseSumNew) EntityManager.get(CaseSumNew.class,writeoff.getCaseId());
			final WriteoffAmt writeoffAmt=BatchWrireoffHandler.getInstance().getWriteoffAmtByContractNo(writeoff.getCaseId(), writeoff.getContractno());
			if(writeoff.getWriteOffFlag().equals("P")){

				try{
					HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
						public Object doInHibernate(Session session) throws HibernateException {
							casesum.setWriteOffFlag("R");
							writeoff.setWriteOffFlag("R");
							writeoff.setCheckMan(currUserId);
							writeoff.setCheckTime(DateUtils.getSysTimestamp());
							writeoff.setRejectReason(rejectReason);
							HibernateTemplateEx.getInstance().update(writeoff);
							HibernateTemplateEx.getInstance().update(casesum);
							if(writeoffAmt!=null){
								HibernateTemplateEx.getInstance().delete(writeoffAmt);
							}
							HibernateTemplateEx.getInstance().flush();
							HibernateTemplateEx.getInstance().clear();
							return null;
						}
					});
				}
				catch(Exception e){
					e.printStackTrace();
					String contractNo=casesum.getContractNo();
					errorList.add(contractNo);
				}


			}
			else{
				String contractNo=casesum.getContractNo();
				errorList.add(contractNo+"非待复核状态");
			}
		}

		return errorList;
	}
	//SME复核不通过
	public static List<String> SMEbatchRejectCheck(final List<String> writeoffIdList,
			final String currUserId,final String rejectReason){
		final List<String> errorList = new ArrayList<String>();
		for (Iterator iterator = writeoffIdList.iterator(); iterator.hasNext();) {

			final String writeoffId = (String) iterator.next();
			final Writeoffs writeoff = (Writeoffs) EntityManager.get(Writeoffs.class,writeoffId);
			//根据caseid和合同号查询汇总信息
			SQL hql1 = SQL.begin().sql("from ContractSum where caseId=?",writeoff.getCaseId())
					.sql(" and contractNo=?",writeoff.getContractno()).end();
			final ContractSum casesum = (ContractSum)HibernateTemplateEx.getInstance().findOneByHql(hql1);
			SQL hql2 = SQL.begin().sql("from WriteoffAmt where caseId=?",writeoff.getCaseId())
					.sql(" and contractNo=?",writeoff.getContractno()).end();
			final WriteoffAmt writeoffAmt = (WriteoffAmt)HibernateTemplateEx.getInstance().findOneByHql(hql2);
			if(writeoff.getWriteOffFlag().equals("P")){

				try{
					HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
						public Object doInHibernate(Session session) throws HibernateException {
							casesum.setWriteOffFlag("R");
							writeoff.setWriteOffFlag("R");
							writeoff.setCheckMan(currUserId);
							writeoff.setCheckTime(DateUtils.getSysTimestamp());
							writeoff.setRejectReason(rejectReason);
							HibernateTemplateEx.getInstance().update(writeoff);
							HibernateTemplateEx.getInstance().update(casesum);
							if(writeoffAmt!=null){
								HibernateTemplateEx.getInstance().delete(writeoffAmt);
							}
							HibernateTemplateEx.getInstance().flush();
							HibernateTemplateEx.getInstance().clear();
							return null;
						}
					});
				}
				catch(Exception e){
					e.printStackTrace();
					String contractNo=casesum.getContractNo();
					errorList.add(contractNo);
				}


			}
			else{
				String contractNo=casesum.getContractNo();
				errorList.add(contractNo+"非待复核状态");
			}
		}

		return errorList;
	}
	//复核通过
	public static List<String> batchPassCheck(final List<String> writeoffIdList, final String currUserId){
		final List<String> errorList = new ArrayList<String>();
		for (Iterator iterator = writeoffIdList.iterator(); iterator.hasNext();) {
			final String writeoffId = (String) iterator.next();

			final Writeoffs writeoff = (Writeoffs) EntityManager.get(Writeoffs.class,writeoffId);
			final CaseSumNew casesum=(CaseSumNew) EntityManager.get(CaseSumNew.class,writeoff.getCaseId());

			if(writeoff.getWriteOffFlag().equals("P")){
				try {
					HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
						public Object doInHibernate(Session session) throws HibernateException {
							casesum.setWriteOffFlag("B");
							writeoff.setWriteOffFlag("B");
							writeoff.setCheckMan(currUserId);
							writeoff.setCheckTime(DateUtils.getSysTimestamp());
								//插入数据到中间数据库核销记录表中
								insertCMS(casesum,writeoff);
								HibernateTemplateEx.getInstance().update(writeoff);
								HibernateTemplateEx.getInstance().update(casesum);
								return null;
						}
					});
					} catch (Exception e) {
						logger.error("",e);
						String contractNo=casesum.getContractNo();
						errorList.add(contractNo);
					}
			}
			else{
				String contractNo=casesum.getContractNo();
				errorList.add(contractNo+"非待复核状态");
			}
		}
		return errorList;
	}
	//SME复核通过
	public static List<String> SMEbatchPassCheck(final List<String> writeoffIdList, final String currUserId){
		final List<String> errorList = new ArrayList<String>();
		for (Iterator iterator = writeoffIdList.iterator(); iterator.hasNext();) {
			final String writeoffId = (String) iterator.next();

			final Writeoffs writeoff = (Writeoffs) EntityManager.get(Writeoffs.class,writeoffId);
			//根据caseid和合同号查询汇总信息
			SQL hql1 = SQL.begin().sql("from ContractSum where caseId=?",writeoff.getCaseId())
					.sql(" and contractNo=?",writeoff.getContractno()).end();
			final ContractSum casesum = (ContractSum)HibernateTemplateEx.getInstance().findOneByHql(hql1);

			if(writeoff.getWriteOffFlag().equals("P")){
				try {
					HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
						public Object doInHibernate(Session session) throws HibernateException {
							casesum.setWriteOffFlag("B");
							writeoff.setWriteOffFlag("B");
							writeoff.setCheckMan(currUserId);
							writeoff.setCheckTime(DateUtils.getSysTimestamp());
							//插入数据到中间数据库核销记录表中
							SMEinsertCMS(casesum,writeoff);
							HibernateTemplateEx.getInstance().update(writeoff);
							HibernateTemplateEx.getInstance().update(casesum);
							return null;
						}
					});
				} catch (Exception e) {
					e.printStackTrace();
					String contractNo=casesum.getContractNo();
					errorList.add(contractNo);
				}
			}
			else{
				String contractNo=casesum.getContractNo();
				errorList.add(contractNo+"非待复核状态");
			}
		}
		return errorList;
	}
	//插入数据到中间数据库核销记录表中
	public static void insertCMS(CaseSumNew casesum, Writeoffs writeoff){
		String contractno=casesum.getContractNo();
		String borrowername=casesum.getBusinessPartnerName();
		Double approvedPrincipal=writeoff.getApplyPricipal();
		Double approvedCharge=writeoff.getApplyCharge();
		Double approvedInterest=writeoff.getApplyInterest();
		Double approvedODI=writeoff.getApplyPenalty();
		Double approvedTotal = approvedPrincipal + approvedInterest + approvedODI + approvedCharge;
		SimpleDateFormat sfdate = new SimpleDateFormat("yyyyMMdd");
		String strApprovedDate=sfdate.format(writeoff.getApprovedDate());
		String requestDate = DateUtils.getBusinessDate("yyyyMMdd","0001");
		String requestTime = DateUtils.getBusinessTime("0001");
		String requestUserID=writeoff.getUserid();
		User user=(User) EntityManager.get(User.class,writeoff.getUserid());
		String requestUserName=user.getUserNameCn();
		String RequestStatus="0";
		String remark=writeoff.getRemark();
		SQL sql = SQL.begin()
				.sql("SELECT SEQ_MIDDLEWRITEOFF.NEXTVAL FROM dual").end();
		List listSEQ = JdbcTemplateEx.getInstance().find(sql);
		Map map = (Map) listSEQ.get(0);
		long writeoffId = Long.valueOf(map.get("NEXTVAL").toString());
		String sqlMiddleStr = "insert into MIDDLEWRITEOFF@"+CMS_LINK_NAME_INTERFACE+" (SEQNO,CONTRACTNO,BORROWERNAME,APPROVEDPRINCIPAL,"
				+ "APPROVEDINTEREST,APPROVEDODI,APPROVEDCHARGE,APPROVEDTOTAL,APPROVEDDATE,REQUESTDATE,REQUESTIME,"
				+ "REQUESTUSERID,REQEUSTUSERNAME,REQUESTSTATUS,REQUESTWCSREMARK) values "
				+ "("
				+ writeoffId
				+ ",'"
				+ contractno
				+ "','"
				+ borrowername
				+ "',"
				+ approvedPrincipal
				+ ","
				+ approvedInterest
				+ ","
				+ approvedODI
				+ ","
				+ approvedCharge
				+ ","
				+ approvedTotal
				+ ",'"
				+ strApprovedDate
				+ "','"
				+ requestDate
				+ "','"
				+ requestTime
				+ "','"
				+ requestUserID
				+ "','"
				+ requestUserName
				+ "','" + RequestStatus + "','" + remark + "')";

		JdbcTemplateEx.getInstance().execute(sqlMiddleStr);
	}
	//插入数据到中间数据库核销记录表中
	public static void SMEinsertCMS(ContractSum casesum, Writeoffs writeoff){
		String contractno=casesum.getContractNo();
		String borrowername=casesum.getBusinessPartnerName();
		Double approvedPrincipal=writeoff.getApplyPricipal();
		Double approvedCharge=writeoff.getApplyCharge();
		Double approvedInterest=writeoff.getApplyInterest();
		Double approvedODI=writeoff.getApplyPenalty();
		Double approvedTotal = approvedPrincipal + approvedInterest + approvedODI + approvedCharge;
		SimpleDateFormat sfdate = new SimpleDateFormat("yyyyMMdd");
		String strApprovedDate=sfdate.format(writeoff.getApprovedDate());
		String requestDate = DateUtils.getBusinessDate("yyyyMMdd","0001");
		String requestTime = DateUtils.getBusinessTime("0001");
		String requestUserID=writeoff.getUserid();
		User user=(User) EntityManager.get(User.class,writeoff.getUserid());
		String requestUserName=user.getUserNameCn();
		String RequestStatus="0";
		String remark=writeoff.getRemark();
		SQL sql = SQL.begin()
				.sql("SELECT SEQ_MIDDLEWRITEOFF.NEXTVAL FROM dual").end();
		List listSEQ = JdbcTemplateEx.getInstance().find(sql);
		Map map = (Map) listSEQ.get(0);
		long writeoffId = Long.valueOf(map.get("NEXTVAL").toString());
		String sqlMiddleStr = "insert into MIDDLEWRITEOFF@"+CMS_LINK_NAME_INTERFACE+" (SEQNO,CONTRACTNO,BORROWERNAME,APPROVEDPRINCIPAL,"
				+ "APPROVEDINTEREST,APPROVEDODI,APPROVEDCHARGE,APPROVEDTOTAL,APPROVEDDATE,REQUESTDATE,REQUESTIME,"
				+ "REQUESTUSERID,REQEUSTUSERNAME,REQUESTSTATUS,REQUESTWCSREMARK) values "
				+ "("
				+ writeoffId
				+ ",'"
				+ contractno
				+ "','"
				+ borrowername
				+ "',"
				+ approvedPrincipal
				+ ","
				+ approvedInterest
				+ ","
				+ approvedODI
				+ ","
				+ approvedCharge
				+ ","
				+ approvedTotal
				+ ",'"
				+ strApprovedDate
				+ "','"
				+ requestDate
				+ "','"
				+ requestTime
				+ "','"
				+ requestUserID
				+ "','"
				+ requestUserName
				+ "','" + RequestStatus + "','" + remark + "')";

		JdbcTemplateEx.getInstance().execute(sqlMiddleStr);
	}

	//核销复合通过后，将该案件本金、到期利息记录、罚息记录。
	public static void saveAmt(CaseSumNew casesum){
		String caseId=casesum.getCaseId();
		Long contractId=casesum.getContractId();
		String sql1="insert into rental_amortization select * from rental_amortization_schedule where contract_id ='"+contractId+"'";
		String sql2="insert into rental_overdue_wcs select * from rental_overdue where contract_id ='"+contractId+"'";
		String sql3="insert into rental_trans_wcs select * from rental_trans where contract_id ='"+contractId+"'";
		String sql4="insert into repayment_plan_wcs select * from repayment_plan where contract_id ='"+contractId+"'";
		String sql5="insert into ctr_charge_receivable_wcs select * from ctr_charge_receivable where contract_id ='"+contractId+"'";
		//将这些数据保留
		JdbcTemplateEx.getInstance().execute(sql1);
		JdbcTemplateEx.getInstance().execute(sql2);
		JdbcTemplateEx.getInstance().execute(sql3);
		JdbcTemplateEx.getInstance().execute(sql4);
		JdbcTemplateEx.getInstance().execute(sql5);

	}


	class MyRowMapper implements RowMapper {
		public Object mapRow(ResultSet arg0, int arg1) throws SQLException {
			Map map = new LinkedHashMap();
			ResultSetMetaData metadata = arg0.getMetaData();
			int columnCount = metadata.getColumnCount();
			String columnName = null;
			for (int i = 1; i <= columnCount; i++) {
				columnName = metadata.getColumnName(i);
				map.put(columnName, arg0.getString(columnName));
			}
			return map;
		}
	}
		
	/**
	 * 核销后撤销利息计算
	 * @param packagePrincipal
	 * @param packageInterest
	 * @param wcsInterest
	 * @param bizDate
	 * @param revDate
	 * @param ncaDate
	 * @param NCAWriteOffFlag
	 * @return
	 * @throws ParseException
	 */
	public Double calcIntreast(Long contractId,Double packagePrincipal,Double packageInterest,Double wcsInterest,
			Date bizDate,Date revDate,Date ncaDate,String NCAWriteOffFlag,String optType){
		SQL sql = SQL.begin().sql("SELECT cs.overdue_DD,decode(fa.ACTUAL_RTE,NULL,0,fa.ACTUAL_RTE) AS interest_rte from BD_WRITEOFFS dw ")
					.sql("LEFT JOIN FINANCIAL_AGREEMENT fa ON dw.CONTRACT_ID = fa.CONTRACT_ID LEFT JOIN CM_CASE_SUM cs ON  ")
					.sql("dw.case_id = cs.case_id WHERE  DW.CONTRACT_ID = ?",contractId).end();
		Map map = JdbcTemplateEx.getInstance().findFirst(sql);
		int overdueDD = 0;
		Double interestRte =0.0;
		if(map != null){
			overdueDD = Integer.parseInt( map.get("overdue_DD").toString());
			interestRte = Double.parseDouble(map.get("interest_rte")+"");
		}
		if(overdueDD>0){
			interestRte = interestRte*1.5;
		}
		SimpleDateFormat sdf =   new SimpleDateFormat( "yyyy-MM-dd" );
		//if("JM".equals(optType)){//RZ入账；JM减免
			Calendar   calendar   =   new   GregorianCalendar();
			 calendar.setTime(revDate);
			 calendar.add(calendar.DATE,1);
			 revDate=calendar.getTime();
		//}
		String str = sdf.format(revDate);
		 try {
			 revDate = sdf.parse(str);
			   } catch (ParseException e) {
				e.printStackTrace();
			   }
		if("Y".equals(NCAWriteOffFlag)){
			while(revDate.before( bizDate)){
				if(  ncaDate.before(revDate)){
					break;
				}
				if(wcsInterest.doubleValue()==0){
					wcsInterest = (packagePrincipal + packageInterest)*interestRte/36000;
				} else {
					wcsInterest = wcsInterest + wcsInterest*interestRte/36000 + (packagePrincipal + packageInterest)*interestRte/36000;
				}
				logger.info(revDate);
				System.out.println(revDate);
				revDate = getSpecifiedDayAfter(revDate) ;
			}
		}else{
			while(revDate.before( bizDate)){
				if(wcsInterest.doubleValue()==0){
					wcsInterest = (packagePrincipal + packageInterest)*interestRte/36000;
				} else {
					wcsInterest = wcsInterest + wcsInterest*interestRte/36000 + (packagePrincipal + packageInterest)*interestRte/36000;
				}
				revDate = getSpecifiedDayAfter(revDate) ;
				System.out.println(revDate);
			}
		}

		BigDecimal   b   =   new   BigDecimal(wcsInterest);
		double   f1   =   b.setScale(2,   BigDecimal.ROUND_HALF_UP).doubleValue();
		return f1;
	}

	public void addIntreastHis(String caseId,Long contractId,Double packageCharge,Double packageInterest,Double packagePrincipal,
			Double newWcsInterest,Date preBizDate,Double wcsBeforeInterest){
		Interest interest = new Interest();
		interest.setCaseId(caseId);
		interest.setContractId(contractId);
		interest.setPackageCharge(packageCharge);
		interest.setPackageInterest(packageInterest);
		interest.setPackagePrincipal(packagePrincipal);
		interest.setWcsInterest(newWcsInterest);
		interest.setWcsDate(preBizDate);
		interest.setWcsBeforeinterest(wcsBeforeInterest);
		HibernateTemplateEx.getInstance().save(interest);
	}

	public static Date getSpecifiedDayAfter(Date date) {
		Calendar c = Calendar.getInstance();
		c.setTime(date);
		int day = c.get(Calendar.DATE);
		c.set(Calendar.DATE, day + 1);
		return  c.getTime();
	}

	public List<String> getCollectList(String caseId){
		CaseSumNew caseSum = (CaseSumNew) EntityManager.get(CaseSumNew.class,
				caseId);
		List collectActionList = this.getCollectRecords(caseId);
		List collectList = this.formatCollectionRecord(collectActionList);
		if (collectList == null) {
			collectList = new ArrayList();
		}
		List wcsList = this.getWCSCollectRecords(caseSum.getContractId());
		List wcsContentList = this.formatCollectionRecord(wcsList);

		Map titleMap = new LinkedHashMap();
		titleMap.put("title", "催收记录、诉讼事件、外包行动记录");
		collectList.add(0, titleMap);
		Map nameMap = new LinkedHashMap();
		nameMap.put("title", "客户姓名:");
		nameMap.put("客户姓名", caseSum.getBpMain().getBusinessPartnerNme());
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
		return collectList;
	}

	public List<String> formatCollectionRecord(List collectionRecords) {
		List<String> formatedList = new ArrayList<String>();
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

}
