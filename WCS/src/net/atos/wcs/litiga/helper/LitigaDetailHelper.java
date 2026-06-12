package net.atos.wcs.litiga.helper;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.atos.wcs.outsorc.OutsourceConstant;

import org.apache.axis.utils.StringUtils;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.DateUtils;

public class LitigaDetailHelper {
	private static Map<String, String> LAWSUIT_FEE = Collections.synchronizedMap(new LinkedHashMap<String, String>());
	private static Map<String, String> COURT_TYPE = Collections.synchronizedMap(new LinkedHashMap<String, String>());
	private static Map<String, String> LAW_STEP = Collections.synchronizedMap(new LinkedHashMap<String, String>());
	private static Map<String, String> SORTFIELD_MAP = Collections.synchronizedMap(new LinkedHashMap<String, String>());
	private static Map<String, String> JUDGES_TYPE = Collections.synchronizedMap(new LinkedHashMap<String, String>());
	private static Map<String, String> AGENCY_PROPERTY = Collections.synchronizedMap(new LinkedHashMap<String, String>());
	private static Map<String, String> PAYMENT_METHOD = Collections.synchronizedMap(new LinkedHashMap<String, String>());
	private static Map<String, String> OUTSOURCING_EVENT = Collections.synchronizedMap(new LinkedHashMap<String, String>());

	static {
		LAWSUIT_FEE.put("F1", "LSFEE_FstInstPrepaid");// 一审预交诉讼费
		LAWSUIT_FEE.put("F2", "LSFEE_FstInstBackpaid");// 一审补缴诉讼费
		LAWSUIT_FEE.put("F3", "LSFEE_FstInstReturn");// 一审判决后需退诉讼费
		LAWSUIT_FEE.put("F4", "LSFEE_FstInstNote");// 一审公告费
		LAWSUIT_FEE.put("F5", "LSFEE_FstInstLawyer");// 一审律师费
		LAWSUIT_FEE.put("F6", "LSFEE_PPF");// 财产保全费
		LAWSUIT_FEE.put("F7", "LSFEE_CashDeposit");// 保证金
		LAWSUIT_FEE.put("F8", "LSFEE_PPF2Return");// 需退保全费
		LAWSUIT_FEE.put("F9", "LSFEE_PPLawyer");// 财产保全律师费
		LAWSUIT_FEE.put("F10", "LSFEE_SndInst");// 二审预交诉讼费
		LAWSUIT_FEE.put("F11", "LSFEE_SndInstReturn");// 二审判决后需退诉讼费
		LAWSUIT_FEE.put("F12", "LSFEE_SndInstLawyer");// 二审律师费
		LAWSUIT_FEE.put("F13", "LSFEE_Arbitration");// 仲裁费
		LAWSUIT_FEE.put("F14", "LSFEE_Post");// 邮寄费
		LAWSUIT_FEE.put("F15", "LSFEE_Execute");// 执行费
		LAWSUIT_FEE.put("F16", "LSFEE_SndInstNote");// 二审公告费

		// 支付方式
		PAYMENT_METHOD.put("M1", "PM_BYLawyer");// 律师事务所代付
		PAYMENT_METHOD.put("M2", "PM_ByEmployee");// 员工代付
		PAYMENT_METHOD.put("M3", "PM_ByCompany");// 公司支付
		PAYMENT_METHOD.put("M4", "PM_Other");// 其他

		// 法院类型
		COURT_TYPE.put("C1", "受理债权主张法院");
		COURT_TYPE.put("C2", "仲裁委员会");
		COURT_TYPE.put("C3", "一审法院");
		COURT_TYPE.put("C4", "保全法院");
		COURT_TYPE.put("C5", "二审法院");
		COURT_TYPE.put("C6", "执行法院");
		COURT_TYPE.put("C7", "再审法院");
		COURT_TYPE.put("C8", "委外执行法院");

		// 机构属性
		AGENCY_PROPERTY.put("A1", "一次拍卖");
		AGENCY_PROPERTY.put("A2", "二次拍卖");
		AGENCY_PROPERTY.put("A3", "变卖");
		AGENCY_PROPERTY.put("A4", "评估");

		// 审判人员类型
		JUDGES_TYPE.put("J1", "债权主张");
		JUDGES_TYPE.put("J2", "仲裁");
		JUDGES_TYPE.put("J3", "一审");
		JUDGES_TYPE.put("J4", "保全");
		JUDGES_TYPE.put("J5", "二审");
		JUDGES_TYPE.put("J6", "执行");
		JUDGES_TYPE.put("J7", "再审");
		JUDGES_TYPE.put("J8", "委外执行");

		// 诉讼阶段
		LAW_STEP.put(" ", " ");
		LAW_STEP.put("S9", "等待提交立案");
		LAW_STEP.put("S1", "等候诉前调解");
		LAW_STEP.put("S2", "等候开庭");
		LAW_STEP.put("S3", "等候判决");
		LAW_STEP.put("S4", "等候二审开庭");
		LAW_STEP.put("S5", "等候二审判决");
		LAW_STEP.put("S6", "等候判决生效");
		LAW_STEP.put("S7", "准备申请执行");
		LAW_STEP.put("S8", "申请执行");
		LAW_STEP.put("S10", "执行中");
		LAW_STEP.put("S11", "执行中止");
		LAW_STEP.put("S12", "执行终结");
		LAW_STEP.put("S13", "已裁决");

		// 排序字段
		SORTFIELD_MAP.put("lc.NOTIFY_TIME", "appointmentTime");
		SORTFIELD_MAP.put("ccs.OD_1_DUE_DAYS", "PAYoverDD");
		SORTFIELD_MAP.put("openTime", "lawsuit.openTime");

		// 外包事项：诉讼流程、诉讼流程及催收、其他
		OUTSOURCING_EVENT.put("OE1", "OE_LitigationFlow");
		OUTSOURCING_EVENT.put("OE2", "OE_LitigationFlow_Collection");
		OUTSOURCING_EVENT.put("OE3", "OE_Other");

	}

	private static Object obj = new Object();
	private static LitigaDetailHelper _instance = null;

	private LitigaDetailHelper() {
	};

	public static LitigaDetailHelper getInstance() {
		if (_instance == null) {
			synchronized (obj) {
				if (_instance == null)
					_instance = new LitigaDetailHelper();
			}
		}
		return _instance;
	}

	public static Map<String, String> getLawsuitFeeMap() {
		return LAWSUIT_FEE;
	}

	public static Map<String, String> getPaymentMethodMap() {
		return PAYMENT_METHOD;
	}

	public static Map<String, String> getCourtMap() {
		return COURT_TYPE;
	}

	public static Map<String, String> getSortFieldMap() {
		return SORTFIELD_MAP;
	}

	public static Map<String, String> getLawStepMap() {
		return LAW_STEP;
	}

	public static Map<String, String> getJudgesTypeMap() {
		return JUDGES_TYPE;
	}

	public static String getLawsuitFeeIdByName(String lfName) {
		if (lfName == null || "".equals(lfName)) {
			return "";
		}
		Map<String, String> tmpMap = new HashMap<String, String>();
		tmpMap.put("一审预交诉讼费", "LSFEE_FstInstPrepaid");// 一审预交诉讼费
		tmpMap.put("一审补缴诉讼费", "LSFEE_FstInstBackpaid");// 一审补缴诉讼费
		tmpMap.put("一审判决后需退诉讼费", "LSFEE_FstInstReturn");// 一审判决后需退诉讼费
		tmpMap.put("一审公告费", "LSFEE_FstInstNote");// 一审公告费
		tmpMap.put("一审律师费", "LSFEE_FstInstLawyer");// 一审律师费
		tmpMap.put("财产保全费", "LSFEE_PPF");// 财产保全费
		tmpMap.put("保证金", "LSFEE_CashDeposit");// 保证金
		tmpMap.put("需退保全费", "LSFEE_PPF2Return");// 需退保全费
		tmpMap.put("财产保全律师费", "LSFEE_PPLawyer");// 财产保全律师费
		tmpMap.put("二审预交诉讼费", "LSFEE_SndInst");// 二审预交诉讼费
		tmpMap.put("二审判决后需退诉讼费", "LSFEE_SndInstReturn");// 二审判决后需退诉讼费
		tmpMap.put("二审律师费", "LSFEE_SndInstLawyer");// 二审律师费
		tmpMap.put("仲裁费", "LSFEE_Arbitration");// 仲裁费
		tmpMap.put("邮寄费", "LSFEE_Post");// 邮寄费
		tmpMap.put("执行费", "LSFEE_Execute");// 执行费
		tmpMap.put("二审公告费", "LSFEE_SndInstNote");// 二审公告费

		for (String key : LAWSUIT_FEE.keySet()) {
			if (LAWSUIT_FEE.get(key).toString().equals(tmpMap.get(lfName.trim()))) {
				return key;
			}
		}
		return "";
	}

	public static String getPayMethodIdByName(String pmName) {
		if (pmName == null || "".equals(pmName)) {
			return "";
		}

		Map<String, String> tmpMap = new HashMap<String, String>();
		tmpMap.put("律师事务所代付", "PM_BYLawyer");// 律师事务所代付
		tmpMap.put("员工代付", "PM_ByEmployee");// 员工代付
		tmpMap.put("公司支付", "PM_ByCompany");// 公司支付
		tmpMap.put("其他", "PM_Other");// 其他

		for (String key : PAYMENT_METHOD.keySet()) {
			if (PAYMENT_METHOD.get(key).toString().equals(tmpMap.get(pmName.trim()))) {
				return key;
			}
		}
		return "";
	}

	public static String getCourtTypeIdByName(String ctName) {
		if (ctName == null || "".equals(ctName)) {
			return "";
		}
		for (String key : COURT_TYPE.keySet()) {
			if (COURT_TYPE.get(key).toString().equals(ctName.trim())) {
				return key;
			}
		}
		return "";
	}

	public static String getJudgesTypeIdByName(String jtName) {
		if (jtName == null || "".equals(jtName)) {
			return "";
		}
		for (String key : JUDGES_TYPE.keySet()) {
			if (JUDGES_TYPE.get(key).toString().equals(jtName.trim())) {
				return key;
			}
		}
		return "";
	}

	public static String getLawStepIdByName(String lsName) {
		if (lsName == null || "".equals(lsName)) {
			return "";
		}
		for (String key : LAW_STEP.keySet()) {
			if (LAW_STEP.get(key).toString().equals(lsName.trim())) {
				return key;
			}
		}
		return "";
	}

	public static Map<String, String> getAgencyPropertyMap() {
		return AGENCY_PROPERTY;
	}

	public static Map<String, String> getOutsourcingEventMap() {
		return OUTSOURCING_EVENT;
	}

	public Map<String, String> getCaseFlag(String caseId) {
		SQL sql = SQL.begin().sql("select contract_id contractId,WRITE_OFF_FLAG writeOffFlag ").sql("from cm_case_sum where case_id=?", caseId).end();

		Map<String, String> flagMap = JdbcTemplateEx.getInstance().findFirst(sql);
		Object tempObj = flagMap.get("writeoffFlag");
		if (tempObj == null) {
			flagMap.put("writeoffFlag", "N");
		} else if (tempObj.toString().trim().equals("3")) {
			flagMap.put("writeoffFlag", "Y");
		} else {
			flagMap.put("writeoffFlag", "N");
		}
		return flagMap;
	}

	/**
	 * 在诉讼案件处理，列表与案子数目采用同一个sql，防止发生不一致
	 * 
	 * @param cat
	 * @param lawCaseType
	 * @return
	 */
	public static SqlBuilder getCaseListSql(String cat, String lawCaseType, String lawOwner) {
		SqlBuilder sqlBuilder = SQL
				.begin()
				.sql("select bm.business_partner_nme custName,ccs.CONTRACT_NO contractNo,ccs.state_nme stateName,ccs.city_nme cityName,cr.region_name regionName,ccs.OVERDUE_DD odDueDays,"
						+ "ccs.reposs_status vehicleRepoFlag, "// add by cjl
						// +"(select plc.court_name from Pm_Litiga_Court plc where plc.court_type='C1' and plc.case_id=ccs.case_id) as c1,"
						+ "(select plc.court_name from Pm_Litiga_Court plc where plc.court_type='C2' and plc.case_id=ccs.case_id) as c2,"
						+ "(select plc.court_name from Pm_Litiga_Court plc where plc.court_type='C3' and plc.case_id=ccs.case_id) as c3,"
						// +"(select plc.court_name from Pm_Litiga_Court plc where plc.court_type='C4' and plc.case_id=ccs.case_id) as c4,"//add
						// by cjl
						+ "(select plc.court_name from Pm_Litiga_Court plc where plc.court_type='C5' and plc.case_id=ccs.case_id) as c5,"// add
																																			// by
																																			// cjl
						+ "(select plc.court_name from Pm_Litiga_Court plc where plc.court_type='C6' and plc.case_id=ccs.case_id) as c6,"// add
																																			// by
																																			// cjl
						+ "(select plc.court_name from Pm_Litiga_Court plc where plc.court_type='C7' and plc.case_id=ccs.case_id) as c7,"// add
																																			// by
																																			// cjl
						+ " litd.apply_property_protect_time lappttd,"// add by
																		// cjl
						+ "(CASE poc.status WHEN	 'P' THEN '预派案' WHEN 'A' THEN '派案中' WHEN 'R' THEN '已退案' when 'C' then '取消派案' else '' end) outsourcingStatus,"// add
																																								// by
																																								// cjl
						+ "ccs.case_id caseId,(case ccs.WRITE_OFF_FLAG when '3' then 'Y' else 'N' end) writeoffFlag,"
						+ "litd.law_step lawStep,litd.outsourcing_event outsourcingEvent, litd.EXECUTE_CASE_NBR executeCaseNbr,litd.OPERATOR_NOTE operatorNote,"
						+ "nvl(nvl(nvl(nvl(nvl(COURT_OPENTIME_RETRIAL2,COURT_OPENTIME_RETRIAL),COURT_OPENTIME_SEC2),COURT_OPENTIME_SEC),COURT_OPENTIME_FST2),COURT_OPENTIME_FST) openTime,"
						+ "nvl(OPERATOR_LAWYER_NAME, OPERATOR_SPECIALIST_NAME) agentUser,litd.LAWSUIT_SN lawsuitSn,litd.CASE_NBR_FST caseNbrFst");
		sqlBuilder.sql(" from cm_case_sum ccs inner join BP_MAIN bm on ccs.business_partner_id=bm.business_partner_id ");

		sqlBuilder.sql(" inner join pm_litiga_detail litd on ccs.case_id=litd.case_id");
		if (!StringUtils.isEmpty(lawOwner)) {
			sqlBuilder.sql(" inner join pm_litiga_case plc on ccs.case_id=plc.case_id");
		} else {
			sqlBuilder.sql(" inner join pm_litiga_case plc on ccs.case_id=plc.case_id and plc.operator=?", lawOwner.trim());
		}
		sqlBuilder.sql(" left join ct_city_info cci on ccs.city_cde=cci.city_code");
		sqlBuilder.sql(" left join ct_region cr on cci.region_code=cr.region_code ");
		sqlBuilder.sql(" and plc.status=?", OutsourceConstant.OUTSOURCE_STATUS_ASSIGNING);

		// add by cjl;
		sqlBuilder.sql(" left join pm_outsource_case poc on ccs.case_id=poc.case_id");

		return sqlBuilder;
	}

	/**
	 * 生成诉讼案件编号
	 * 
	 * @param lawOwner
	 *            内部诉讼专员 /外包诉讼机构（OLF）
	 * @return 诉讼案件编号
	 */
	public synchronized String makeLawsuitSN(String lawOwner) {
		String monthcode = new SimpleDateFormat("yyyy-MM").format((Date) DateUtils.getSysDate());

		String sql = "select SERIAL_NUMBER as SN from CT_LAWOWNER_INFO where MONTH_CODE = ? and LAW_OWNER= ? ";
		List<String> list = new ArrayList<String>();
		list.add(monthcode);
		list.add(lawOwner);

		BigDecimal serialNumber = null;
		String seq = "";
		String sn = "";

		Map m = JdbcTemplateEx.getInstance().findFirst(new SQL(sql, list));

		if (m != null && !m.isEmpty()) {
			serialNumber = ((BigDecimal) m.get("SN")).add(BigDecimal.ONE);
			seq = serialNumber.toString();
			while (seq.length() < 4) {
				seq = "0" + seq;
			}
			saveLawsuitNumber(monthcode, lawOwner);
			sn = monthcode + "-" + lawOwner + "-" + seq;

		} else {
			String modifyDatetime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format((Date) DateUtils.getSysDate());

			String sqlIn = "insert into CT_LAWOWNER_INFO values('" + monthcode + "','" + lawOwner + "',to_date('" + modifyDatetime + "','YYYY-MM-DD HH24:MI:SS'),1)";
			JdbcTemplateEx.getInstance().execute(sqlIn);

			seq = "0001";
			sn = monthcode + "-" + lawOwner + "-" + seq;

		}

		return sn;
	}

	/**
	 * 为诉讼案件编号创建参数值
	 * 
	 * @param monthcode
	 *            月份
	 * @param lawOwner
	 *            内部诉讼专员/外包诉讼机构
	 */
	private void saveLawsuitNumber(String monthcode, String lawOwner) {
		String sql = "update CT_LAWOWNER_INFO set SERIAL_NUMBER = SERIAL_NUMBER + 1 where MONTH_CODE=? and LAW_OWNER=?";
		Object[] args = new Object[] { monthcode, lawOwner };
		JdbcTemplateEx.getInstance().update(sql, args);
	}
}
