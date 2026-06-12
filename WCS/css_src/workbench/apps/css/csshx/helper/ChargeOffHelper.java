package workbench.apps.css.csshx.helper;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.RowMapper;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.DateUtils;

public class ChargeOffHelper {
	public static String TRANS_PENDING = "N";
	public static String TRANS_CLOSED = "Y";
	public static String CHARGEOFF_STATE_APPLY = "1";
	public static String CHARGEOFF_STATE_PREHX = "2";
	public static String CHARGEOFF_STATE_HX = "3";
	public static final String EXPORT_FILE_PATH = "ChargeOffExport";
	public static final String EXPORT_FILE_PATH2 = "CollRecExport";

	private static Object obj = new Object();
	private static ChargeOffHelper _instance = null;

	public static ChargeOffHelper getInstance() {
		if (_instance == null) {
			synchronized (obj) {
				if (_instance == null)
					_instance = new ChargeOffHelper();
			}
		}
		return _instance;
	}

	public boolean isChargeOffAuditing(String currStatus) {
		if (currStatus == null)
			return false;
		else {
			currStatus = currStatus.trim();
			boolean flag = currStatus
					.equals(ChargeOffHelper.CHARGEOFF_STATE_APPLY)
					|| currStatus.equals(ChargeOffHelper.CHARGEOFF_STATE_PREHX)
					|| currStatus.equals(ChargeOffHelper.CHARGEOFF_STATE_HX);
			return flag;
		}
	}

	public SQL getPreChargeOffCaseList() {
		SQL sql = SQL
				.begin()
				.sql(
						"SELECT  ccs.case_id caseId,'待核销' writeoffFlag,ccs.contract_no contractNo,"
								+ "bm.business_partner_nme custName,vi.ASSET_GROUP_DSC assetGroupDesc,"
								+ "cr.region_name regionName,ccs.city_nme cityName,fa.FINANCED_AMT financedAmt,"
								+ "ccs.PRINCIPAL_OS_AMT principalOsAmt,ccs.TOTAL_OD_AMT totalOdAmt,"
								+ "ccs.OD_1_DUE_DATE odDueDate,ccs.OD_1_DUE_DAYS odDueDays "
								+ "from cm_case_sum ccs inner join BP_MAIN bm on ccs.business_partner_id=bm.business_partner_id "
								+ "inner join VEHICLE_INFORMATION vi on ccs.contract_id=vi.contract_id "
								+ "inner join FINANCIAL_AGREEMENT fa on ccs.contract_id=fa.contract_id "
								+ "left join ct_city_info cci on ccs.city_cde=cci.city_code "
								+ "left join ct_region cr on cci.region_code=cr.region_code "
								+ " where ccs.UPDATE_FLAG !='D' and ccs.writeoff_flag=?",
						ChargeOffHelper.CHARGEOFF_STATE_PREHX).sql(
						" and ccs.DISPLAY_FLAG!='N'").end();
		return sql;
		/*
		 * select
		 * ccs.writeoff_sn,bm.business_partner_nme,fa.FINANCED_AMT,c.CONTRACT_START_DTE,
		 * c.CONTRACT_END_DTE,ccs.TOTAL_OD_AMT,c.LNCLS_OVERDUE_DD,ccs.PRINCIPAL_OS_AMT,
		 * ccs.OD_PENALTY_AMT,'.....',
		 * c.LOAN_CLASSIFICATION_DSC,c.PROPOSAL_APPROVED_BY,vi.ASSET_CONDITION_DSC
		 * 
		 * 
		 * from cm_case_sum ccs inner join BP_MAIN bm on
		 * ccs.business_partner_id=bm.business_partner_id inner join
		 * FINANCIAL_AGREEMENT fa on ccs.contract_id=fa.contract_id inner join
		 * CONTRACT c on ccs.contract_id=c.contract_id inner join
		 * VEHICLE_INFORMATION vi on ccs.contract_id=vi.contract_id
		 * 
		 * //共同贷款人姓名00004 select ccs.case_id,bm.business_partner_nme from
		 * cm_case_sum ccs inner join CONTRACT_BP cb on
		 * ccs.contract_id=cb.contract_id inner join bp_main bm on
		 * cb.business_partner_id=bm.business_partner_id and
		 * cb.role_cde='000004' //担保人00005 select
		 * ccs.case_id,bm.business_partner_nme from cm_case_sum ccs inner join
		 * CONTRACT_BP cb on ccs.contract_id=cb.contract_id inner join bp_main
		 * bm on cb.business_partner_id=bm.business_partner_id and
		 * cb.role_cde='000005'
		 */
	}

	public Map<String, String> getExportDocFieldByCaseId(String caseId) {
		Map<String, String> fieldMap = new HashMap<String, String>();
		SQL sql = SQL
				.begin()
				.sql(
						"select ccs.case_id CASEID,ccs.writeoff_sn WRITEOFFSN,bm.business_partner_nme BUSINESSPARTNERNME, ")
				.sql(
						"ccs.contract_no CONTRACTNO,fa.FINANCED_AMT FINANCEDAMT,c.CONTRACT_START_DTE CONTRACTSTARTDTE,")
				.sql(
						"c.CONTRACT_END_DTE CONTRACTENDDTE,ccs.TOTAL_OD_AMT TOTALODAMT,")
				.sql(
						"c.LNCLS_OVERDUE_DD LNCLSOVERDUEDD,ccs.OD_1_DUE_DAYS OD1DUEDAYS,ccs.PRINCIPAL_OS_AMT PRINCIPALOSAMT,")
				.sql(
						"ccs.OD_PENALTY_AMT ODPENALTYAMT,c.LOAN_CLASSIFICATION_DSC LOAN,")
				.sql(
						"c.PROPOSAL_APPROVED_BY APPROVAL,vi.ASSET_CONDITION_DSC,bi.GENDER_STS GENDERSTS,bi.NID_NBR NIDNBR ")
				.sql(
						"from cm_case_sum ccs inner join BP_MAIN bm on ccs.business_partner_id=bm.business_partner_id ")
				.sql(
						"inner join FINANCIAL_AGREEMENT fa on ccs.contract_id=fa.contract_id ")
				.sql("inner join CONTRACT c on ccs.contract_id=c.contract_id ")
				.sql(
						"inner join VEHICLE_INFORMATION vi on ccs.contract_id=vi.contract_id ")
				.sql(
						"inner join BP_INDIVIDUAL bi on ccs.business_partner_id=bi.business_partner_id ")
				.sql("and ccs.case_id=?", caseId).end();
		Map m = JdbcTemplateEx.getInstance().findFirst(sql);
		for (Iterator<?> it = m.keySet().iterator(); it.hasNext();) {
			Object key = it.next();
			Object v = m.get(key);
			String val = v == null ? "" : v.toString();
			fieldMap.put(key.toString(), val);
		}
		m.clear();
		// 共同贷款人姓名00004
		String partnerName = this.getPartnerName4Doc(caseId, "00004");
		fieldMap.put("PARTNERNAME", partnerName);
		// 担保人00005
		String guarantor = this.getPartnerName4Doc(caseId, "00005");
		fieldMap.put("GUARANTOR", guarantor);
		// 生成时间
		Calendar cal = Calendar.getInstance();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		fieldMap.put("APPLYDATE", sdf.format(cal.getTime()));
		return fieldMap;
	}

	private String getPartnerName4Doc(String caseId, String roleId) {
		SQL sqlPa = SQL
				.begin()
				.sql(
						"select ccs.case_id CASEID,bm.business_partner_nme PARTNERNAME ")
				.sql(
						"from cm_case_sum ccs inner join CONTRACT_BP cb on ccs.contract_id=cb.contract_id ")
				.sql(
						"inner join bp_main bm on cb.business_partner_id=bm.business_partner_id ")
				.sql("and ccs.case_id=?", caseId).sql("and cb.role_cde=?",
						roleId).end();
		List partnerList = JdbcTemplateEx.getInstance().find(sqlPa);
		String partnerName = "";
		for (Iterator<?> it = partnerList.iterator(); it.hasNext();) {
			Map m2 = (Map) it.next();
			String p = (String) m2.get("PARTNERNAME");
			if (p != null && !p.trim().equals(""))
				partnerName += "," + p;
		}
		if (!partnerName.equals(""))
			partnerName = partnerName.substring(1);
		return partnerName;
	}

	public String generateChargeOffSN(String cityCde) {
		String sql = "select SEQ_CHARGEOFF_SN.nextval as SN from dual";
		Map m = JdbcTemplateEx.getInstance().findFirst(new SQL(sql));
		String seq = ((BigDecimal) m.get("SN")).toString();
		while (seq.length() < 7) {
			seq = "0" + seq;
		}
		Calendar cal = Calendar.getInstance();
		cal.setTime(DateUtils.getBusinessDate("0001"));
		String sn = cityCde + "-" + cal.get(Calendar.YEAR) + "-" + seq;
		return sn;
	}

	/**
	 * 催收行动记录
	 * 
	 * @param caseId
	 * @return
	 */
	public List getCollectRecords(String caseId) {
		List list = null;
//		String sql = "select to_char(ca.create_datetime,'yyyy-MM-dd') ||'/'|| cac.action_code_name ||'/'||cac.action_code_comment ||'/'||ca.action_comment as \"时间/催收代码/名称/备注\" " +
//				"from cm_action_code cac inner join cm_action ca on(ca.action_type_id=cac.action_code_id) where ca.case_id=?";
		String sql ="select to_char(bcc.CREATE_DATETIME,'yyyy-MM-dd') ||'/'|| bcc.COLLECTION_USER ||'/'|| bcc.COLLECTION_CODE_NAME ||'/'||bcc.COLLECTION_CODE_COMMENT ||'/'||bcc.COLLECTION_COMMENT as \"时间/催收员/催收代码/名称/备注\" " +
		"from BD_CUST_COLLECTION bcc where bcc.case_id=?";
		list = JdbcTemplateEx.getInstance().query(sql, new String[] { caseId },
				new MyRowMapper());
		return list;
	}

	/**
	 * 诉讼事件记录
	 * 
	 * @param caseId
	 * @return
	 */
	public List getLawRecords(String caseId) {
		List list = null;
		String sql = "select to_char(cle.create_time,'yyyy-MM-dd') ||'/'|| cle.event_name ||'/'||cle.memo " +
				"as \"行动时间/行动名称/备注\" from CM_LAWSUIT_EVENT cle " +
				"inner join cm_lawsuit_case clc on(clc.lawsuit_case_id=cle.lawsuit_case_id) " +
				"where clc.case_id=? order by cle.create_time desc";

		list = JdbcTemplateEx.getInstance().query(sql, new String[] { caseId },
				new MyRowMapper());
		return list;
	}

	/**
	 * CMS历史审讯数据
	 */
	public List getCMSLawRecords(Long contractId) {
		List list = null;
		String sql = "SELECT REPLACE(LHD.HEARING_DSC, CHR(10), '') as \"历史审讯数据\"" +
				" FROM CV_LITIGATED_CONTRACT_SECTION LCS, CV_LITIGATION_HEARING_DETAIL LHD"+
			" WHERE LCS.CONTRACT_ID = ? AND LCS.LITIGATION_ID = LHD.LITIGATION_ID order by LHD.HEARING_DTE desc";
		list = JdbcTemplateEx.getInstance().queryForList(sql, new Object[] { contractId });
		return list;
	}
	
	/**
	 * 外包行动记录
	 * 
	 * @param caseId
	 * @return
	 */
	public List getAgentRecords(String caseId) {
		List list = null;
		String sql = "select to_char(caea.action_time,'yyyy-MM-dd')||'/'||caea.operation_type||'/'||caea.comments  " +
				" as \"行动时间/行动名称/备注\" from CM_AGENT_EX_ACTION caea where case_id=? order by caea.action_time desc";

		list = JdbcTemplateEx.getInstance().query(sql, new String[] { caseId },
				new MyRowMapper());
		return list;
	}
	/**
	 * wcs催收记录
	 * 
	 * @param caseId
	 * @return
	 */
	public List getWCSRecords(String caseId) {
		List list = null;
		//,ccfd.special_note_txt 特别备注
		String sql = "select to_char(ccfd.creation_dte,'yyyy-MM-dd') ||'/'|| ccfd.collector_comment_txt as \"行动时间/备注\"" +
				"from CV_COLLECTION_FOLLOWUP_DETAIL ccfd inner join cm_case_sum ccs on(ccs.contract_id=ccfd.contract_id) " +
				"where ccs.case_id = ? order by ccfd.creation_dte desc";

		list = JdbcTemplateEx.getInstance().query(sql, new String[] { caseId },
				new MyRowMapper());
		return list;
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
}
