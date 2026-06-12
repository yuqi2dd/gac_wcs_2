package net.atos.wcs.litiga.web;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.litiga.LitigaCourt;
import net.atos.wcs.entity.litiga.LitigaDetail;
import net.atos.wcs.entity.litiga.LitigaEstimate;
import net.atos.wcs.entity.litiga.LitigaFee;
import net.atos.wcs.entity.litiga.LitigaHistory;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.litiga.helper.LitigaDetailHelper;
import net.atos.wcs.task.runtime.TaskEngineFactory;

import org.apache.commons.collections.map.ListOrderedMap;
import org.apache.commons.lang.StringUtils;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.ext.hibernate.SqlPageViewer;
import workbench.core.model.view.IPageViewer;
import workbench.core.model.view.Pager;
import workbench.core.web.DaoWebAction;
import workbench.entities.constants.ParamConstants;
import workbench.entities.generated.SystemParam;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.DateUtils;
import workbench.utils.ResourceBundleUtil;

public class LitigaDetailWebAction extends DaoWebAction
{
	public int pageSize = 100;

	public Object actNone()
	{
		return success();
	}

	/**
	 * 诉讼案件列表
	 * 
	 * @return 视图对象
	 */
	public Object actCaseList()
	{
		String type = request("type").stringValue();
		String cat = request("cat").stringValue();
		if (StringUtils.isEmpty(cat))
		{
			cat = "";
		}

		String searchfield = request("searchfield").stringValue();
		String fieldValue = request("fieldValue").stringValue();
		if (fieldValue != null)
		{
			fieldValue = fieldValue.trim();
		}

		String orderBy = request("orderField").stringValue();
		if (StringUtils.isEmpty(orderBy))
		{
			orderBy = "openTime";
		}
		String sort = request("asceDesce").stringValue();
		if (StringUtils.isEmpty(sort))
		{
			sort = "ASC";
		}

		String userId = getUserBySysParam();

		SqlBuilder sqlBuilder = LitigaDetailHelper.getCaseListSql(cat, type,
				userId);
		// 搜索
		if (fieldValue != null && fieldValue.length() > 0)
		{
			if (searchfield.equals("createDate"))
			{
				sqlBuilder.sql(
						"and to_char(litd.CREATE_DATE,'yyyy-MM-dd') = ?",
						fieldValue);
			}
			else if (searchfield.equals("openTime"))
			{
				sqlBuilder.sql("and to_char(openTime,'yyyy-MM-dd') = ?",
						fieldValue);
			}
			else if (searchfield.equals("litiStage"))
			{
				sqlBuilder.sql("and litd.LAW_STEP = ?", fieldValue);
			}
			else
			{
				sqlBuilder.sql("and " + searchfield + " like ?", "%"
						+ fieldValue + "%");
			}

			this.setTransientVar("fieldValue", fieldValue);
		}
		else
		{
			this.setTransientVar("fieldValue", null);
		}

		this.setTransientVar("searchfield", searchfield);

		sqlBuilder.sql(" order by " + orderBy + " " + sort);

		System.out.println(sqlBuilder.end().getText() + "***"
				+ sqlBuilder.end().getParams());
		SQL sql = sqlBuilder.end();

		this.makePager_SQL(sql);
		this.getHttpSession().setAttribute("stepMap",
				LitigaDetailHelper.getLawStepMap());
		Map<String, String> sortFieldMap = LitigaDetailHelper.getSortFieldMap();
		this.setTransientVar("sortFieldMap", sortFieldMap);
		this.setTransientVar("orderBy", sortFieldMap.get(orderBy));
		this.setTransientVar("sort", sort.equals("ASC") ? "Asce" : "Desce");

		this.getHttpSession().setAttribute("sortFieldMap", sortFieldMap);
		this.getHttpSession()
				.setAttribute("orderBy", sortFieldMap.get(orderBy));
		this.getHttpSession().setAttribute("sort",
				sort.equals("ASC") ? "Asce" : "Desce");

		// 外包事项
		this.setTransientVar("outsourcingEventMap",
				LitigaDetailHelper.getOutsourcingEventMap());
		// 法院
		this.setTransientVar("courtMap", LitigaDetailHelper.getCourtMap());
		
		// TODO 获取每个按键的法院信息时有未解决的问题
		
		//财产保全标识

		return success();
	}

	/**
	 * 复写翻页获取页数查询，如果在select中的字段中有?,则会截取
	 */
	protected void makePager_SQL(SQL cond)
	{
		SQL getCountSql = SQL.begin().sql("select count(1) from (").sql(cond)
				.sql(")").end();
		IPageViewer viewer = new SqlPageViewer(this.getEntityDao()
				.getSessionFactory(), getCountSql, cond);
		Pager pager = new Pager(viewer, getPageSize());
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
	}

	/**
	 * 诉讼案件维护/查看
	 * 
	 * @return 视图对象
	 */
	public Object actViewCase()
	{
		String caseId = request("caseId").stringValue();
		String taskId = request("taskId").stringValue();
		LitigaDetail lawCase = (LitigaDetail) HibernateTemplateEx.getInstance()
				.get(LitigaDetail.class, caseId);

		this.setTransientVar("lawsuit", lawCase);
		this.setTransientVar("taskId", taskId);	
		
		CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance()
				.get(CaseSumNew.class, caseId);
		this.setTransientVar("caseSum", caseSum);
		Long contractId=caseSum.getContractId();
		//内部合同号
		this.setTransientVar("internalContractNbr", caseSum.getContractId());
		
		//车牌号
		this.setTransientVar("vehicleRegNbr", caseSum.getVehicleRegNbr());
		
		//共同借款人、担保人的姓名、身份证号
		String sqlStr = "select bp.business_partner_nme bpname, bp.business_partner_nbr bpid "
			+"from bp_main bp inner join bp_role br "
			+"on bp.business_partner_id=br.business_partner_id inner join contract_bp cb "
			+"on bp.business_partner_id=cb.business_partner_id inner join bp_individual bi "
			+"on bp.business_partner_id=bi.business_partner_id "
			+"where cb.contract_id=? and br.role_cde=?";
		SQL sqlCoBorrower=SQL.begin().sql(sqlStr, contractId, "00004").end();
		Map<String, Object> cbfm = JdbcTemplateEx.getInstance().findFirst(sqlCoBorrower);
		
		SQL sqlGuarantor=SQL.begin().sql(sqlStr, contractId, "00005").end();
		Map<String, Object> gfm = JdbcTemplateEx.getInstance().findFirst(sqlGuarantor);
		
		this.setTransientVar("coborrowerName", cbfm!=null?cbfm.get("bpname"):null);
		this.setTransientVar("coborrowerIdNbr", cbfm!=null?cbfm.get("bpid"):null);
		this.setTransientVar("guarantee", gfm!=null?gfm.get("bpname"):null);
		this.setTransientVar("guaranteeIdNbr", gfm!=null?gfm.get("bpid"):null);
		
		//外包起始日期
		SQL sql2=SQL.begin().sql("select poc.plac_date ppd, poc.status ps from PM_OUTSOURCE_CASE poc where poc.case_id=?",caseId).end();
		Map<String, Object> m = JdbcTemplateEx.getInstance().findFirst(sql2);
		if (m!=null&&m.get("ps").equals("A"))
			this.setTransientVar("agentStartDate", m.get("ppd"));
		else
			this.setTransientVar("agentStartDate", null);	
		
		//客户房产信息
		SQL sql3=SQL.begin().sql("SELECT ptc.property_type_dsc FROM address_property ap ")
				.sql("inner join property_type_code ptc on ap.property_type_cde=ptc.property_type_cde ")
				.sql("WHERE ap.business_partner_id=?",caseSum.getBusinessPartnerId())
				.end();
		Map<String, Object> m1 = JdbcTemplateEx.getInstance().findFirst(sql3);
		if (m1!=null)
			this.setTransientVar("property_type_dsc", m1.get("property_type_dsc"));
		else
			this.setTransientVar("property_type_dsc", null);	
		
		// Region Code
		this.setTransientVar("regionName",
				this.getRegions().get(caseSum.getRegionCde()));
		
		// 案件信息
		if (lawCase != null)
		{

			// 财产保全标识：有“采取诉前保全时间”或者“采取诉讼保全时间”的就上标 ，系统自动判断显示
			String propertyProtectFlag = "N";
			
			// TODO 财产保全标识
			this.setTransientVar("propertyProtectFlag", propertyProtectFlag);

			// 法院
			this.setTransientVar("courtMap", LitigaDetailHelper.getCourtMap());

			// 审判人员类型
			this.setTransientVar("judgesTypeMap",
					LitigaDetailHelper.getJudgesTypeMap());

			// 费用类型
			this.setTransientVar("feeMap",
					LitigaDetailHelper.getLawsuitFeeMap());
			// 机构属性
			this.setTransientVar("agencyPropertyMap",
					LitigaDetailHelper.getAgencyPropertyMap());

			// case_info
			this.setTransientVar("flagMap", LitigaDetailHelper.getInstance()
					.getCaseFlag(lawCase.getCaseId()));


			// 岗位？
			this.setTransientVar("positionId", this.getPositionId());

			// 诉讼阶段
			this.setTransientVar("lawStepMap",
					LitigaDetailHelper.getLawStepMap());

			// 外包事项
			this.setTransientVar("outsourcingEventMap",
					LitigaDetailHelper.getOutsourcingEventMap());
		}
		return success();
	}

	/**
	 * 保存诉讼案件信息
	 * 
	 * @return 视图对象
	 * @throws Exception
	 */
	public Object actSaveLawCase() throws Exception
	{
		String[] dateField = new String[] { "advocateTime", "adjustTime",
				"judgmentTime", "caseAcceptedTime", "indictTimeSec",
				"adjustTimeSec", "effectTime", "executeTime",
				"agentExecuteTime", "adjustFinalTime", "executeAdjustTime",
				"lawFinishedTime", "advocateResultTime", "collDocTime",
				"fee2MyAccountTime", "fee2SystemTime", "docs2CourtTime",
				"caseDataTime", "otherArbitrationTime",
				"adjustFinalPaymentTime", "adjustFirstPaymentTime",
				"fileEffectTime", "fileSignedTime",
				"appellatePetitionSubmitedTime",
				"appellatePetitionReceivedTime", "fileEffectTimeSec",
				"fileSignedTimeSec", "retrialAppellatePetitionSubmitedTime",
				"feeReturnedDoc2CourtTime", "fee2AccountTime",
				"applyPropertyProtectTime", "takePropertyProtectTime",
				"propertyProtectStartTime", "propertyProtectEndTime",
				"executeMoney2AccountTime", "executeArbitrationForceTime",
				"executeJudgementTime", "executeAdjustPaymentTime",
				"fileEffectTimeRetrial", "fileSignedTimeRetrial",
				"executePayment2BorrowerAccountTime", "paymentTime" };

		String[] longDateField = new String[] { "courtOpentimeFst",
				"courtOpentimeFst2", "courtOpentimeSec", "courtOpentimeSec2",
				"courtOpentimeRetrial", "courtOpentimeRetrial2", };

		String[] stringField = new String[] { "lawStep", "outsourcingEvent",
				"protectedCourtPre", "adjustCourtPre", "advocateCourt",
				"fileCourt", "caseNbrFst", "courtSec", "caseNbrSec",
				"executeCourt", "executeCaseNbr", "agentExecuteCourt",
				"appointArbitration", "advocateResult", "arbitrationMoney",
				"courtOpenAddressFst", "courtOpenAddressFst2", "adjustResult",
				"otherArbitrationResult", "arbitrationResultFst", "appellor",
				"courtOpenAddressSec", "courtOpenAddressSec2",
				"arbitrationResultSec", "caseNbrRetrial", "retrialAppellor",
				"feeReturnedAfterJudgment", "courtOpenAddressRetrial",
				"courtOpenAddressRetrial2", "arbitrationResultRetrial",
				"propertyProtectType", "applyPropertyProtectStatus",
				"propertyProtectCarUnderControl", "executeAdjustContent",
				"executeResult", "operatorLawyerName", "operatorLawyerTel",
				"operatorLawyerAssistantName", "operatorLawyerAssistantTel",
				"operatorSpecialistName", "operatorSpecialistTel",
				"operatorNote", "judgmentResult", "hasContractOrig", "hasContractCopy",
				"hasVehicleCertOrig", "hasVehicleCertCopy", "hasTransferVoucher"};

		String[] numberField = new String[] { "arbitrationPrincipal",
				"arbitrationInterest", "arbitrationPenalty", "arbitrationFee",
				"abamMyNoteFee", "abamMyEvaluateFee", "abamMyJudgementFee",
				"abamMyAPF", "abamMyHoldFee", "abamMyOtherFee",
				"abamMyExecuteFee", "abamMyWinFee", "paymentAmount" };
		
		String[] integerField = new String[] { "paymentReturnDays" };
		
		//诉讼Portfolio信息判断是否提醒，判断ChangeId值是否有变更
		String[] changedField=new String[]{"lawStep","advocateTime","advocateResultTime","collDocTime","fee2MyAccountTime","caseNbrFst",
				"docs2CourtTime","caseAcceptedTime","courtOpentimeFst","courtOpentimeFst2","judgmentTime","adjustTime",
				"otherArbitrationTime","fileEffectTime","fileSignedTime","caseNbrSec","appellatePetitionSubmitedTime",
				"appellatePetitionReceivedTime","courtOpentimeSec","courtOpentimeSec","fileEffectTimeSec","fileSignedTimeSec",
				"caseNbrRetrial","retrialAppellatePetitionSubmitedTime","courtOpentimeRetrial","courtOpentimeRetrial2","fileEffectTimeRetrial",
				"fileSignedTimeRetrial","feeReturnedDoc2CourtTime","fee2AccountTime","applyPropertyProtectTime","takePropertyProtectTime",
				"propertyProtectCarUnderControl","propertyProtectStartTime","propertyProtectEndTime","executeCaseNbr","executeMoney2AccountTime",
				"executeArbitrationForceTime","executeJudgementTime","executeAdjustPaymentTime"};
		String caseId = request("caseId").stringValue();
		final LitigaDetail lawCase = (LitigaDetail) HibernateTemplateEx
				.getInstance().get(LitigaDetail.class, caseId);
		
		try
		{	
			//判断是否更新了诉讼信息，如果更新了changfield描述的字段，则添加更新记录
			LitigaHistory litigaHis=new LitigaHistory();
			litigaHis.setCaseId(caseId);
			for (int i = 0; i < changedField.length; i++){
				String valStr = request(changedField[i]).stripedStringValue();
				String hisValue=null;
				String exceptionFlag="Y";
				try{
					String getFunction=this.getGetMethodName(changedField[i]);
					Method method = lawCase.getClass().getMethod(getFunction);
					
					if(method.invoke(lawCase) !=null)
						hisValue=method.invoke(lawCase).toString();
					else hisValue=null;
				}
				catch (NoSuchMethodException ex)
				{	
					exceptionFlag="N";
					System.out.println(ex.getLocalizedMessage());
				}
				if(exceptionFlag.equals("Y")){
					if(hisValue ==null&&valStr!=null){
						litigaHis.setPramId(changedField[i]);
						litigaHis.setUpdateTime(DateUtils.getSysTimestamp());
					}
					if(hisValue !=null){
						if(!(hisValue.equals(valStr))){
						litigaHis.setPramId(changedField[i]);
						litigaHis.setUpdateTime(DateUtils.getSysTimestamp());
						if(litigaHis !=null){
						HibernateTemplateEx.getInstance().save(litigaHis);
						HibernateTemplateEx.getInstance().flush();
						}
						}
					}
				}
			}
			// date
			for (int i = 0; i < dateField.length; i++)
			{
				Object[] params = new Object[1];
				String valStr = request(dateField[i]).stripedStringValue();
				if (valStr == null)
				{
					params[0] = null;
				}
				else
				{
					params[0] = Date.valueOf(valStr);
				}
				this.setProperty(lawCase, dateField[i], "D", params);
			}

			// long Date
			for (int i = 0; i < longDateField.length; i++)
			{
				Object[] params = new Object[1];
				String valStr = request(longDateField[i]).stripedStringValue();

				if (valStr == null)
				{
					params[0] = null;
				}
				else
				{
					String[] patterns = { "yyyy-MM-dd", "yyyy-MM-dd HH:mm:ss" };
					params[0] = org.apache.commons.lang.time.DateUtils
							.parseDate(valStr, patterns);
				}

				this.setProperty(lawCase, longDateField[i], "U", params);
			}

			// string
			for (int i = 0; i < stringField.length; i++)
			{
				String valStr = request(stringField[i]).stripedStringValue();
				Object[] params = new Object[1];
				params[0] = valStr;

				this.setProperty(lawCase, stringField[i], "S", params);
			}

			// number
			for (int i = 0; i < numberField.length; i++)
			{
				String valStr = request(numberField[i]).stripedStringValue();
				Object[] params = new Object[1];
				if (valStr == null)
				{
					params[0] = null;
				}
				else
				{
					try
					{
						params[0] = new BigDecimal(valStr);
					}
					catch (NumberFormatException e)
					{
						params[0] = null;
					}
				}

				this.setProperty(lawCase, numberField[i], "N", params);
			}

			// Integer
			for (int i = 0; i < integerField.length; i++)
			{
				String valStr = request(integerField[i]).stripedStringValue();
				Object[] params = new Object[1];
				if (valStr == null)
				{
					params[0] = null;
				}
				else
				{
					try
					{
						params[0] = new Integer(valStr);
					}
					catch (NumberFormatException e)
					{
						params[0] = null;
					}
				}

				this.setProperty(lawCase, integerField[i], "I", params);
			}
			
			final CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx
					.getInstance().get(CaseSumNew.class, lawCase.getCaseId());
			final String userId=this.getUserId();
			
			HibernateTemplateEx.getInstance().runInTransaction(
					new HibernateRunnable()
					{

						public Object doInHibernate(Session session)
								throws HibernateException
						{
							HibernateTemplateEx.getInstance().update(lawCase);
							HibernateTemplateEx.getInstance().update(caseSum);
							return null;
						}
					});
		}
		catch (Exception e)
		{
			e.printStackTrace();
			throw e;
		}

		return actViewCase();
	}

	/**
	 * 返回属性的set方法名
	 * 
	 * @param propertyName
	 * @return set方法名
	 */
	private String getMethodName(String propertyName)
	{
		propertyName = propertyName.substring(0, 1).toUpperCase()
				+ propertyName.substring(1);
		return "set" + propertyName;
	}
	/**
	 * 返回属性的get方法名
	 * 
	 * @param propertyName
	 * @return get方法名
	 */
	private String getGetMethodName(String propertyName)
	{
		propertyName = propertyName.substring(0, 1).toUpperCase()
				+ propertyName.substring(1);
		return "get" + propertyName;
	}

	/**
	 * 使用set方法设置属性
	 * 
	 * @param lawCase
	 * @param propertyName
	 * @param propertyType
	 * @param args
	 * @throws Exception
	 */
	private void setProperty(LitigaDetail lawCase, String propertyName,
			String propertyType, Object[] args) throws Exception
	{
		Class[] paramType = new Class[1];
		Method method;
		if (propertyType.equals("S"))
		{
			paramType[0] = String.class;
		}
		else if (propertyType.equals("N"))
		{
			paramType[0] = BigDecimal.class;
		}
		else if (propertyType.equals("I"))
		{
			paramType[0] = Integer.class;
		}
		else
		{
			if (propertyType.equals("U"))
			{
				paramType[0] = java.util.Date.class;
			}
			else
			{
				paramType[0] = Date.class;
			}
		}

		try
		{
			method = lawCase.getClass().getMethod(
					this.getMethodName(propertyName), paramType);
			method.invoke(lawCase, args);
		}
		catch (NoSuchMethodException ex)
		{
			System.out.println(ex.getLocalizedMessage());
		}
	}
	/**
	 * 添加费用表单
	 * 
	 * @return 视图对象
	 */
	public Object actPreAddFee()
	{
		Map<String, String> feeMap = LitigaDetailHelper.getLawsuitFeeMap();
		Map<String, String> paymentMethodMap = LitigaDetailHelper
				.getPaymentMethodMap();

		this.setTransientVar("feeMap", feeMap);
		this.setTransientVar("paymentMethodMap", paymentMethodMap);
		return success();
	}

	/**
	 * 编辑费用表单
	 * 
	 * @return 视图对象
	 */
	public Object actPreEditFee()
	{
		String feeId = request("feeId").stringValue();
		LitigaFee lawFee = (LitigaFee) HibernateTemplateEx.getInstance().get(
				LitigaFee.class, feeId);
		this.setTransientVar("fee", lawFee);

		Map<String, String> feeMap = LitigaDetailHelper.getLawsuitFeeMap();
		Map<String, String> paymentMethodMap = LitigaDetailHelper
				.getPaymentMethodMap();

		this.setTransientVar("feeMap", feeMap);
		this.setTransientVar("paymentMethodMap", paymentMethodMap);
		return success();
	}

	/**
	 * 处理费用表单提交的数据
	 * 
	 * @return 诉讼费用
	 */
	private LitigaFee initFeeForAddEdit()
	{
		String feeId = request("feeId").stringValue();
		String accountFlag = request("accountFlag").stringValue();
		String feeType = request("feeType").stringValue();
		String feeAmount = request("feeAmount").stringValue();
		String feeDate = request("feeDate").stringValue();
		String contractNo = request("contractNo").stringValue();
		String caseId = request("caseId").stringValue();
		String paymentUser = request("paymentUser").stringValue();
		String paymentMethod = request("paymentMethod").stringValue();
		String invoiceReimbursementStatus = request(
				"invoiceReimbursementStatus").stringValue();
		String invoiceSubmitedStatus = request("invoiceSubmitedStatus")
				.stringValue();
		String refundStatus = request("refundStatus").stringValue();
		String memo = request("memo").stringValue();
		String canReturnMoney = request("canReturnMoney").stringValue();
		String refundAmount = request("refundAmount").stringValue();
		String invoice2FinanceDate = request("invoice2FinanceDate")
				.stringValue();
		String refundDate = request("refundDate").stringValue();

		LitigaFee lawFee = new LitigaFee();
		lawFee.setFeeId(feeId);
		lawFee.setAccountFlag(accountFlag);
		lawFee.setContractNo(contractNo);
		lawFee.setEnterUserId(this.getUserId());
		Timestamp operateDate = DateUtils.getBusinessTimestamp("0001");
		lawFee.setEnterTime(operateDate);
		lawFee.setFeeAmount(new BigDecimal(feeAmount));
		if(feeDate!=null&&feeDate!="")
			lawFee.setFeeDate(Date.valueOf(feeDate));
		lawFee.setFeeType(feeType);
		lawFee.setCaseId(caseId);
		lawFee.setPaymentUser(paymentUser);
		lawFee.setPaymentMethod(paymentMethod);
		lawFee.setInvoiceReimbursementStatus(invoiceReimbursementStatus);
		lawFee.setInvoiceSubmitedStatus(invoiceSubmitedStatus);
		lawFee.setRefundStatus(refundStatus);
		lawFee.setMemo(memo);
		lawFee.setCanReturnMoney(canReturnMoney);
		if(refundAmount!=null&&refundAmount!="")
			lawFee.setRefundAmount(new BigDecimal(refundAmount));
		if(invoice2FinanceDate!=null&&invoice2FinanceDate!="")
			lawFee.setInvoice2FinanceDate(Date.valueOf(invoice2FinanceDate));
		if(refundDate!=null&&refundDate!="")
			lawFee.setRefundDate(Date.valueOf(refundDate));

		CaseSumNew caseSum = new CaseSumNew();
		caseSum.setCaseId(caseId);

		lawFee.setCaseSumNew(caseSum);

		return lawFee;
	}

	private void setAjaxFeeInfo(LitigaFee lawFee){
		StringBuffer feeInfo = new StringBuffer("{");
		
		feeInfo.append("feeId:'").append(lawFee.getFeeId()).append("',");
		
		Map<String, String> feeMap = LitigaDetailHelper.getLawsuitFeeMap();
		String feeType = ResourceBundleUtil.getString(feeMap.get(lawFee.getFeeType())==null?"":feeMap.get(lawFee.getFeeType()));
		feeInfo.append("feeType:'").append(feeType==null?"":feeType).append("',");
		
		feeInfo.append("feeAmount:'").append(lawFee.getFeeAmount()==null?"":lawFee.getFeeAmount()).append("',");
		feeInfo.append("feeDate:'").append(lawFee.getFeeDate()==null?"":lawFee.getFeeDate()).append("',");
		feeInfo.append("paymentUser:'").append(lawFee.getPaymentUser()==null?"":lawFee.getPaymentUser()).append("',");
		feeInfo.append("invoiceReimbursementStatus:'").append(lawFee.getInvoiceReimbursementStatus()==null?"":lawFee.getInvoiceReimbursementStatus()).append("',");
		feeInfo.append("enterUserId:'").append(lawFee.getEnterUserId()==null?"":lawFee.getEnterUserId()).append("'}");
		
		setTransientVar("ajaxString", feeInfo.toString());
	}
	
	/**
	 * 保存编辑的费用
	 * 
	 * @return 视图对象
	 */
	public Object actEditFee()
	{

		LitigaFee lawFee = initFeeForAddEdit();

		HibernateTemplateEx.getInstance().update(lawFee);
		HibernateTemplateEx.getInstance().flush();

		this.setTransientVar("type", "saved");
		setAjaxFeeInfo(lawFee);
		return success();
	}

	/**
	 * 保存新增的费用
	 * 
	 * @return 视图对象
	 */
	public Object actAddFee()
	{

		LitigaFee lawFee = initFeeForAddEdit();
		lawFee.setAccountFlag("N");
		HibernateTemplateEx.getInstance().save(lawFee);
		HibernateTemplateEx.getInstance().flush();

		this.setTransientVar("type", "saved");
		setAjaxFeeInfo(lawFee);
		
		return success();
	}

	/**
	 * 移除费用
	 * 
	 * @return 视图对象
	 */
	public Object actRemoveFee()
	{
		String feeId = request("feeId").stringValue();

		LitigaFee lawFee = (LitigaFee) HibernateTemplateEx.getInstance().get(
				LitigaFee.class, feeId);
		if (lawFee != null && !"Y".equals(lawFee.getAccountFlag())){
			HibernateTemplateEx.getInstance().delete(lawFee);
			HibernateTemplateEx.getInstance().flush();
		}
		return actViewCase();
	}

	/**
	 * 添加评估公司表单
	 * 
	 * @return
	 */
	public Object actPreAddEstimate()
	{
		Map<String, String> agencyPropertyMap = LitigaDetailHelper
				.getAgencyPropertyMap();
		this.setTransientVar("agencyPropertyMap", agencyPropertyMap);
		return success();
	}

	/**
	 * 编辑评估公司表单
	 * 
	 * @return 视图对象
	 */
	public Object actPreEditEstimate()
	{
		Map<String, String> agencyPropertyMap = LitigaDetailHelper
				.getAgencyPropertyMap();
		this.setTransientVar("agencyPropertyMap", agencyPropertyMap);
		String estimateId = request("estimateId").stringValue();
		LitigaEstimate lawEstimate = (LitigaEstimate) HibernateTemplateEx
				.getInstance().get(LitigaEstimate.class, estimateId);
		this.setTransientVar("lawEstimate", lawEstimate);
		return success();
	}

	/**
	 * 处理评估公司表单提交的数据
	 * 
	 * @return 评估公司
	 */
	private LitigaEstimate initEstimateForAddEdit()
	{
		String estimateId = request("estimateId").stringValue();
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
		String orgName = request("orgName").stringValue();
		String address = request("address").stringValue();
		String linkman = request("linkman").stringValue();
		String phone = request("phone").stringValue();
		String estimateDate = request("estimateDate").stringValue();
		String estimateAmount = request("estimateAmount").stringValue();
		String memo = request("memo").stringValue();
		String agencyProperty = request("agencyProperty").stringValue();
		String startingPrice = request("startingPrice").stringValue();
		String auctionPrice = request("auctionPrice").stringValue();

		LitigaEstimate lawEstimate = new LitigaEstimate();
		CaseSumNew caseSum = new CaseSumNew();

		caseSum.setCaseId(caseId);
		lawEstimate.setEstimateId(estimateId);
		lawEstimate.setCaseSumNew(caseSum);

		lawEstimate.setContractNo(contractNo);
		lawEstimate.setMemo(memo);
		lawEstimate.setEnterTime(DateUtils.getBusinessTimestamp("0001"));
		lawEstimate.setEnterUserId(this.getUserId());

		if (estimateAmount != null && !estimateAmount.equals(""))
		{
			lawEstimate.setEstimateAmount(new BigDecimal(estimateAmount));
		}
		if (estimateDate != null && !estimateDate.equals(""))
		{
			lawEstimate.setEstimateTime(Date.valueOf(estimateDate));
		}

		lawEstimate.setAgencyProperty(agencyProperty);
		if (auctionPrice != null && !auctionPrice.equals(""))
		{
			lawEstimate.setAuctionPrice(new Long(auctionPrice));
		}
		if (startingPrice != null && !startingPrice.equals(""))
		{
			lawEstimate.setStartingPrice(new Long(startingPrice));
		}
		lawEstimate.setLinkman(linkman);
		lawEstimate.setOrgAddress(address);
		lawEstimate.setOrgName(orgName);
		lawEstimate.setPhone(phone);

		return lawEstimate;
	}

	private void setAjaxEstimateInfo(LitigaEstimate litigaEstimate){
		StringBuffer estimateInfo = new StringBuffer("{");
		
		estimateInfo.append("estimateId:'").append(litigaEstimate.getEstimateId()).append("',");
		
		Map<String,String> agencyPropertyMap = LitigaDetailHelper.getAgencyPropertyMap();
		
		estimateInfo.append("orgName:'").append(litigaEstimate.getOrgName()==null?"":litigaEstimate.getOrgName()).append("',");
		
		String tmpStr = agencyPropertyMap.get(litigaEstimate.getAgencyProperty());
		estimateInfo.append("agencyProperty:'").append(tmpStr==null?"":tmpStr).append("',");
		estimateInfo.append("orgAddress:'").append(litigaEstimate.getOrgAddress()==null?"":litigaEstimate.getOrgAddress()).append("',");
		estimateInfo.append("linkman:'").append(litigaEstimate.getLinkman()==null?"":litigaEstimate.getLinkman()).append("',");
		estimateInfo.append("phone:'").append(litigaEstimate.getPhone()==null?"":litigaEstimate.getPhone()).append("',");
		
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		estimateInfo.append("estimateTime:'").append(litigaEstimate.getEstimateTime()==null?"":dateFormat.format(litigaEstimate.getEstimateTime())).append("',");
		
		estimateInfo.append("estimateAmount:'").append(litigaEstimate.getEstimateAmount()==null?"":litigaEstimate.getEstimateAmount()).append("',");
		estimateInfo.append("enterUserId:'").append(litigaEstimate.getEnterUserId()==null?"":litigaEstimate.getEnterUserId()).append("',");
		
		dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		estimateInfo.append("enterTime:'").append(litigaEstimate.getEnterTime()==null?"":dateFormat.format(litigaEstimate.getEnterTime())).append("'}");
		
		setTransientVar("ajaxString", estimateInfo.toString());
	}
	
	/**
	 * 保存新增的评估公司
	 * 
	 * @return 视图对象
	 */
	public Object actAddEstimate()
	{
		LitigaEstimate lawEstimate = initEstimateForAddEdit();

		HibernateTemplateEx.getInstance().save(lawEstimate);
		HibernateTemplateEx.getInstance().flush();

		this.setTransientVar("type", "saved");
		setAjaxEstimateInfo(lawEstimate);
		
		return success();
	}

	/**
	 * 保存编辑的评估公司
	 * 
	 * @return 视图对象
	 */
	public Object actEditEstimate()
	{
		LitigaEstimate lawEstimate = initEstimateForAddEdit();

		HibernateTemplateEx.getInstance().update(lawEstimate);
		HibernateTemplateEx.getInstance().flush();

		this.setTransientVar("type", "saved");
		setAjaxEstimateInfo(lawEstimate);
		
		return success();
	}

	/**
	 * 移除评估公司
	 * 
	 * @return 视图对象
	 */
	public Object actRemoveEstimate()
	{
		String estimateId = request("estimateId").stringValue();

		LitigaEstimate lawEstimate = (LitigaEstimate) HibernateTemplateEx
				.getInstance().get(LitigaEstimate.class, estimateId);
		if (lawEstimate != null)
		{
			HibernateTemplateEx.getInstance().delete(lawEstimate);
			HibernateTemplateEx.getInstance().flush();
		}
		return actViewCase();
	}

	/**
	 * 添加法院表单
	 * 
	 * @return 视图对象
	 */
	public Object actPreAddCourt()
	{
		Map<String, String> courtMap = LitigaDetailHelper.getCourtMap();
		this.setTransientVar("courtMap", courtMap);
		Map<String, String> judgesTypeMap = LitigaDetailHelper
				.getJudgesTypeMap();
		this.setTransientVar("judgesTypeMap", judgesTypeMap);
		return success();
	}

	/**
	 * 编辑法院表单
	 * 
	 * @return 视图对象
	 */
	public Object actPreEditCourt()
	{
		Map<String, String> judgesTypeMap = LitigaDetailHelper
				.getJudgesTypeMap();
		this.setTransientVar("judgesTypeMap", judgesTypeMap);
		Map<String, String> courtMap = LitigaDetailHelper.getCourtMap();
		this.setTransientVar("courtMap", courtMap);
		String courtId = request("courtId").stringValue();
		LitigaCourt lawCourt = (LitigaCourt) HibernateTemplateEx.getInstance()
				.get(LitigaCourt.class, courtId);
		this.setTransientVar("court", lawCourt);
		return success();
	}

	/**
	 * 处理法院表单提交的数据
	 * 
	 * @return 法院信息
	 */
	private LitigaCourt initCourtForAddEdit()
	{
		String courtId = request("courtId").stringValue();
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
		String courtName = request("courtName").stringValue();
		String courtType = request("courtType").stringValue();
		String justice = request("justice").stringValue();
		String phone = request("phone").stringValue();
		String address = request("address").stringValue();
		String city = request("city").stringValue();
		String district = request("district").stringValue();
		String memo = request("memo").stringValue();
		String judgesType = request("judgesType").stringValue();
		String clerkName = request("clerkName").stringValue();

		LitigaCourt lawCourt = new LitigaCourt();
		CaseSumNew caseSum = new CaseSumNew();
		caseSum.setCaseId(caseId);
		lawCourt.setCaseSumNew(caseSum);

		lawCourt.setCourtId(courtId);
		lawCourt.setCity(city);
		lawCourt.setContractNo(contractNo);
		lawCourt.setCourtAddress(address);
		lawCourt.setCourtName(courtName);
		lawCourt.setCourtType(courtType);
		lawCourt.setDistrict(district);
		lawCourt.setEnterTime(DateUtils.getBusinessTimestamp("0001"));
		lawCourt.setEnterUserId(this.getUserId());
		lawCourt.setJustice(justice);
		lawCourt.setPhone(phone);
		lawCourt.setMemo(memo);
		lawCourt.setClerkName(clerkName);
		lawCourt.setJudgesType(judgesType);

		return lawCourt;
	}

	private void setAjaxCourtInfo(LitigaCourt lawCourt){
		StringBuffer court= new StringBuffer("{");
		court.append("courtName:'").append(lawCourt.getCourtName()==null?"":lawCourt.getCourtName()).append("',");
		
		Map<String, String> courtMap = LitigaDetailHelper.getCourtMap();
		court.append("courtType:'").append(courtMap.get(lawCourt.getCourtType())==null?"":courtMap.get(lawCourt.getCourtType())).append("',");
		
		court.append("justice:'").append(lawCourt.getJustice()==null?"":lawCourt.getJustice()).append("',");
		court.append("phone:'").append(lawCourt.getPhone()==null?"":lawCourt.getPhone()).append("',");
		court.append("courtAddress:'").append(lawCourt.getCourtAddress()==null?"":lawCourt.getCourtAddress()).append("',");
		court.append("city:'").append(lawCourt.getCity()==null?"":lawCourt.getCity()).append("',");
		court.append("district:'").append(lawCourt.getDistrict()==null?"":lawCourt.getDistrict()).append("',");
		court.append("enterUserId:'").append(lawCourt.getEnterUserId()==null?"":lawCourt.getEnterUserId()).append("',");
		
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		court.append("enterTime:'").append(lawCourt.getEnterTime()==null?"":dateFormat.format(lawCourt.getEnterTime())).append("',");
		
		court.append("courtId:'").append(lawCourt.getCourtId()).append("'}");
		
		setTransientVar("ajaxString", court.toString());
	}
	
	/**
	 * 保存的新增的法院
	 * 
	 * @return 视图对象
	 */
	public Object actAddCourt()
	{
		LitigaCourt lawCourt = initCourtForAddEdit();

		HibernateTemplateEx.getInstance().save(lawCourt);
		HibernateTemplateEx.getInstance().flush();

		this.setTransientVar("type", "saved");
		
		setAjaxCourtInfo(lawCourt);
		
		return success();
	}

	/**
	 * 保存编辑的法院
	 * 
	 * @return 视图对象
	 */
	public Object actEditCourt()
	{

		LitigaCourt lawCourt = initCourtForAddEdit();

		HibernateTemplateEx.getInstance().update(lawCourt);
		HibernateTemplateEx.getInstance().flush();

		this.setTransientVar("type", "saved");
		
		setAjaxCourtInfo(lawCourt);
		
		return success();
	}

	/**
	 * 移除法院
	 * 
	 * @return 视图对象
	 */
	public Object actRemoveCourt()
	{
		String courtId = request("courtId").stringValue();

		LitigaCourt lawCourt = (LitigaCourt) HibernateTemplateEx.getInstance()
				.get(LitigaCourt.class, courtId);
		if (lawCourt != null)
		{
			HibernateTemplateEx.getInstance().delete(lawCourt);
			HibernateTemplateEx.getInstance().flush();
		}
		return actViewCase();
	}

	/**
	 * 获取用户名
	 * 
	 * @return 用户名
	 */
	public String getUserBySysParam()
	{
		String userId = this.getUserId();
		String positionId = this.getPositionId();
		SystemParam sys = SysParamHandler.getInstance().getParam(
				ParamConstants.SYS_LI_MANAGER_POSITION);
		if (sys != null)
		{
			String sysValue = sys.getParamValue();
			if (sysValue != null)
			{
				String[] arry = sysValue.split(",");
				if (arry.length > 0)
				{
					for (int i = 0; i < arry.length; i++)
					{
						if ((arry[i].trim()).equals(positionId.trim()))
						{
							userId = "";
							break;
						}
					}
				}
			}
		}
		return userId;
	}

	/**
	 * 区域代码
	 * 
	 * @return 所有区域代码
	 */
	public Map<String, String> getRegions()
	{
		Map<String, String> regions = new HashMap<String, String>();
		SQL sql = SQL
				.begin()
				.sql("select REGION_CODE, REGION_NAME FROM CT_REGION CR WHERE CR.IS_VALID = 'Y'")
				.end();
		List sqlResultList = JdbcTemplateEx.getInstance().find(sql);
		for (Iterator iter = sqlResultList.iterator(); iter.hasNext();)
		{
			ListOrderedMap aCode = (ListOrderedMap) iter.next();
			regions.put((String) aCode.get("REGION_CODE"),
					(String) aCode.get("REGION_NAME"));
		}
		return regions;
	}

	public int getPageSize()
	{
		return pageSize;
	}

	public void setPageSize(int pageSize)
	{
		this.pageSize = pageSize;
	}
}
