package net.atos.wcs.field.web;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.field.CfvRecord;
import net.atos.wcs.entity.field.CfvResult;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.field.CFVConstants;
import net.atos.wcs.task.TaskConstant;

import org.apache.commons.lang.StringUtils;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.User;
import workbench.utils.DateUtils;
import workbench.utils.ResourceBundleUtil;
import cern.colt.Arrays;

/**
 * 
 * 该类实现CFV(实地)催收相关的操作
 *
 */
public class SMECFVInfoWebAction extends DaoWebAction {

	/**
	 * 查看CFV相关的信息
	 * 
	 */
	public Object actViewCfvInfo() {
		String caseId = request("caseId").stringValue();
		String contractNo = request("contractNo").stringValue();
		String rentalAmt = null;
		CaseSumNew caseMain = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
		this.setTransientVar("caseMain", caseMain);
		SQL subhql = SQL.begin().sql(" select max(overdueDD) from ContractSum where caseId=? ",caseId).end();
		Integer overdueDD = (Integer) HibernateTemplateEx.getInstance().findOneByHql(subhql);
		SQL mainhql = SQL.begin().sql("from ContractSum where caseId=?",caseId)
				.sql(" and overdueDD = ?",overdueDD).end();
		ContractSum caseSum = (ContractSum)HibernateTemplateEx.getInstance().findOneByHql(mainhql);
		String currRentalId=caseSum.getCurrRentalId()==null?"":(caseSum.getCurrRentalId()+"");
		SQL sqlcurr = SQL.begin().sql("select * from REPAYMENT_PLAN t where t.contract_id=?",caseSum.getContractId())
        .sql( "and t.rental_id=?",currRentalId)
        .end();
		
		Map Mapcurr =JdbcTemplateEx.getInstance().findFirst(sqlcurr);
		if(Mapcurr==null)
			rentalAmt="0";
		else
			rentalAmt=Mapcurr.get("rental_amt")==null?"0":Mapcurr.get("rental_amt")+"";
		CfvResult cfvResult = getCfvResult(caseId,caseSum.getTotalOdAmt(),caseSum.getOverdueDD(),rentalAmt);
		
		// 判断是否只读
		boolean readonly = true;
		
		// 查询该案件实地任务
		SQL sql = SQL.begin().sql("select rt from RuTask rt where rt.caseId=? and rt.taskCategoryId=? order by rt.createTime desc", caseId, TaskConstant.CFV_SME_FIELD_CATEGORY).end();
		List<?> taskList = HibernateTemplateEx.getInstance().findByHQL(sql);
		if(taskList.size() < 1){
			this.setTransientVar("errorMsg", ResourceBundleUtil.getString("cfv_no_cfv_info"));
			this.setTransientVar("allocationDate", "");
		}
		else{
			RuTask cfvTask = (RuTask)taskList.get(0);
			
			this.setTransientVar("allocationDate", DateUtils.format(cfvTask.getCreateTime(), DateUtils.DATE_PATTERN_S));
			// 必要时更新当前cfv用户
			if(cfvResult.getCfvUserId()==null || !cfvResult.getCfvUserId().equals(cfvTask.getUserId())){
			   cfvResult.setCfvUserId(cfvTask.getUserId());
			   HibernateTemplateEx.getInstance().update(cfvResult);
			}
		}
		
		// 只有当前用户是案件的实地任务用户才可以编辑
		if(StringUtils.equals(cfvResult.getCfvUserId(), this.getUserId())){
			readonly = false;
		}
		this.setTransientVar("readonly", String.valueOf(readonly));
		
		this.setTransientVar("cfvResult", cfvResult);
		String timeLocatedCar = null;
		if(cfvResult.getTimeLocatedCar()!=null){
			timeLocatedCar = DateUtils.format(cfvResult.getTimeLocatedCar(), DateUtils.DEFAULT_PATTERN);
		}
		this.setTransientVar("timeLocatedCar", timeLocatedCar);
		
		// 已选择的 欺诈主体
		HashMap<String, String> selFraudObjectsMap = new HashMap<String, String>();
		String fraudObjects = cfvResult.getFraudObjects();
		if(fraudObjects!=null){
			StringTokenizer strToken = new StringTokenizer(fraudObjects, ",");
			while(strToken.hasMoreTokens()){
				String fraudObj = StringUtils.trim(strToken.nextToken());
				selFraudObjectsMap.put(fraudObj, fraudObj);
			}
		}
		this.setTransientVar("selFraudObjectsMap", selFraudObjectsMap);
		
		String ptpDueDate = null;
		if(cfvResult.getPtpDueDate()!=null){
			ptpDueDate = DateUtils.format(cfvResult.getPtpDueDate(), DateUtils.DATE_PATTERN_S);
		}
		this.setTransientVar("ptpDueDate", ptpDueDate);
		
		// 用户信息
		User cfvUser =null;
		if(cfvResult.getCfvUserId()!=null){
		   cfvUser = (User) HibernateTemplateEx.getInstance()
				.get(User.class, cfvResult.getCfvUserId());
		}
		this.setTransientVar("cfvUser", cfvUser==null?"":cfvUser.getUserNameCn());

		// 案件信息
	
		this.setTransientVar("caseSum", caseSum);
		
		Long contractId=caseSum.getContractId();
		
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
		this.setTransientVar("guarantee", gfm!=null?gfm.get("bpname"):null);
		
		// CFV记录
		SQL sqlCfvRecords = SQL.begin().sql("select t from CfvRecord t where t.caseId=? and t.cfvUserId=?",caseId, cfvResult.getCfvUserId()).end();
		
		List cfvRecords = HibernateTemplateEx.getInstance().findByHQL(sqlCfvRecords);
		this.setTransientVar("cfvRecords", cfvRecords);
		
		/*显示下拉框需要的*/
		this.setTransientVar("phoneVerifyMap0", getPhoneVerifyMap(0));
		this.setTransientVar("phoneVerifyMap1", getPhoneVerifyMap(1));
		this.setTransientVar("phoneVerifyMap2", getPhoneVerifyMap(2));
		
		this.setTransientVar("addrVerifyMap0", getAddrVerifyMap(0));
		this.setTransientVar("addrVerifyMap1", getAddrVerifyMap(1));
		this.setTransientVar("addrSureMap", addrSureMap());
		this.setTransientVar("addrVerifyMap2", getAddrVerifyMap(2));
		this.setTransientVar("addrVerifyMap3", getAddrVerifyMap(3));
		this.setTransientVar("addrVerifyMap4", getAddrVerifyMap(4));
		this.setTransientVar("addrVerifyMap5", getAddrVerifyMap(5));
		
		this.setTransientVar("livingAddrMap", getLivingAddrMap());
		this.setTransientVar("meetingStatusMap", getMeetingStatusMap());
		
		this.setTransientVar("commonMap0", getCommonMap(0));
		this.setTransientVar("commonMap1", getCommonMap(1));
		this.setTransientVar("commonMap2", getCommonMap(2));
		
		this.setTransientVar("maritalStatusMap", getMaritalStatusMap());
		this.setTransientVar("customerStatusMap", getCustomerStatusMap());
		this.setTransientVar("housingStatusMap", getHousingStatusMap());
		this.setTransientVar("customerTypeMap", getCustomerTypeMap());
		this.setTransientVar("carStatusMap", getCarStatusMap());
		this.setTransientVar("carEvalMarkMap", getCarEvalMarkMap());
		this.setTransientVar("reasonNotPayMap", getReasonNotPayMap());
		this.setTransientVar("fraudTypeMap", getFraudTypeMap());
		this.setTransientVar("fraudObjMap", getFraudObjMap());
		this.setTransientVar("confidenceLvlMap", getConfidenceLvlMap());
		this.setTransientVar("emergencyLvlMap", getEmergencyLvlMap());
		
		this.setTransientVar("visitAddrTypeMap", getVisitAddrTypeMap());
		this.setTransientVar("cfvNextActionMap", getCfvNextActionMap());
		return finish();
	}
	
	/**
	 * 保存实地信息
	 * @throws ParseException 
	 * 
	 */
	public Object actSaveCfvInfo() throws ParseException{
		String caseId = request("caseId").stringValue();
		Timestamp busDate=DateUtils.getSysTimestamp();
		
		CfvResult cfvResult = getCfvResult(caseId);
		
		String odAmountWhenAlloc = request("odAmountWhenAlloc").stringValue();
		if(StringUtils.isNotBlank(odAmountWhenAlloc)){
			cfvResult.setOdAmountWhenAlloc(Double.parseDouble(odAmountWhenAlloc));
		}
		else{
			cfvResult.setOdAmountWhenAlloc(null);
		}
		
		String odDaysWhenAlloc = request("odDaysWhenAlloc").stringValue();
		if(StringUtils.isNotBlank(odDaysWhenAlloc)){
			cfvResult.setOdDaysWhenAlloc(Integer.parseInt(odDaysWhenAlloc));
		}
		
		cfvResult.setCustMobileVerifyRslt(request("custMobileVerifyRslt").stringValue()); 
		cfvResult.setCustHmPhoneVerifyRslt(request("custHmPhoneVerifyRslt").stringValue()); 
		cfvResult.setCustWkPhoneVerifyRslt(request("custWkPhoneVerifyRslt").stringValue()); 
		cfvResult.setCoAplcMobileVerifyRslt(request("coAplcMobileVerifyRslt").stringValue()); 
		cfvResult.setCoAplcHmPhoneVerifyRslt(request("coAplcHmPhoneVerifyRslt").stringValue()); 
		cfvResult.setCoAplcWkPhoneVerifyRslt(request("coAplcWkPhoneVerifyRslt").stringValue()); 
		cfvResult.setGuarantorMobileVerifyRslt(request("guarantorMobileVerifyRslt").stringValue()); 
		cfvResult.setGuarantorHmPhoneVerifyRslt(request("guarantorHmPhoneVerifyRslt").stringValue()); 
		cfvResult.setGuarantorWkPhoneVerifyRslt(request("guarantorWkPhoneVerifyRslt").stringValue()); 
		cfvResult.setParentMobileVerifyRslt(request("parentMobileVerifyRslt").stringValue()); 
		cfvResult.setParentHmPhoneVerifyRslt(request("parentHmPhoneVerifyRslt").stringValue()); 
		cfvResult.setParentWkPhoneVerifyRslt(request("parentWkPhoneVerifyRslt").stringValue());
		cfvResult.setOtherMobilesVerifyRslt(request("otherMobilesVerifyRslt").stringValue());
		cfvResult.setOtherHmPhoneVerifyRslt(request("otherHmPhoneVerifyRslt").stringValue());
		cfvResult.setOtherWkPhoneVerifyRslt(request("otherWkPhoneVerifyRslt").stringValue());
		cfvResult.setAddtnlStatusOnGmap(request("addtnlStatusOnGmap").stringValue());
		cfvResult.setCustAddrConfirmedOnPhone(request("custAddrConfirmedOnPhone").stringValue());
		cfvResult.setCustAddrConfirmedOnCfv(request("custAddrConfirmedOnCfv").stringValue());
		cfvResult.setCustLivesInTheAddr(request("custLivesInTheAddr").stringValue());
		cfvResult.setMetCustAtTheAddr(request("metCustAtTheAddr").stringValue());
		cfvResult.setCustLivedInTheAddr(request("custLivedInTheAddr").stringValue());
		cfvResult.setAplcWkAddrConfirmedOnCfv(request("aplcWkAddrConfirmedOnCfv").stringValue());
		cfvResult.setCoAplcWkAddrCfmOnCfv(request("coAplcWkAddrCfmOnCfv").stringValue());
		cfvResult.setAplcParentHmAddrCollected(request("aplcParentHmAddrCollected").stringValue());
		cfvResult.setAplcParentWkAddrCollected(request("aplcParentWkAddrCollected").stringValue());
		cfvResult.setCoAplcParentHmAddrClct(request("coAplcParentHmAddrClct").stringValue());
		cfvResult.setCoAplcParentWkAddrClct(request("coAplcParentWkAddrClct").stringValue());
		cfvResult.setGuarantorHmAddrConfirmed(request("guarantorHmAddrConfirmed").stringValue());
		cfvResult.setGuarantorWkAddrConfirmed(request("guarantorWkAddrConfirmed").stringValue());
		cfvResult.setGuarantorContacted(request("guarantorContacted").stringValue());
		cfvResult.setOtherContactsHmAddrClct(request("otherContactsHmAddrClct").stringValue());
		cfvResult.setOtherContactsWkAddrClct(request("otherContactsWkAddrClct").stringValue());
		cfvResult.setAddrOtherInfo(request("addrOtherInfo").stringValue());
		cfvResult.setMaritalStatus(request("maritalStatus").stringValue());
		cfvResult.setUpdateDate(busDate);
		
		String peopleInFamily = request("peopleInFamily").stringValue();
		if(StringUtils.isNotBlank(peopleInFamily)){
			cfvResult.setPeopleInFamily(Short.parseShort(peopleInFamily));
		}
		
		cfvResult.setCustomerSituation(request("customerSituation").stringValue());
		
		String aplcSalary = request("aplcSalary").stringValue();
		if(StringUtils.isNotBlank(aplcSalary)){
			cfvResult.setAplcSalary(Double.parseDouble(aplcSalary));
		}
		
		String coAplcSalary = request("coAplcSalary").stringValue();
		if(StringUtils.isNotBlank(coAplcSalary)){
			cfvResult.setCoAplcSalary(Double.parseDouble(coAplcSalary));
		}
		
		cfvResult.setHousingStatus(request("housingStatus").stringValue());
		
		String monthlyOutgo4OtherLoan = request("monthlyOutgo4OtherLoan").stringValue();
		if(StringUtils.isNotBlank(monthlyOutgo4OtherLoan)){
			cfvResult.setMonthlyOutgo4OtherLoan(Double.parseDouble(monthlyOutgo4OtherLoan));
		}
		
		String monthlyAvaiIncome = request("monthlyAvaiIncome").stringValue();
		if(StringUtils.isNotBlank(monthlyAvaiIncome)){
			cfvResult.setMonthlyAvaiIncome(Double.parseDouble(monthlyAvaiIncome));
		}
		
		String monthlyOutgo4Gsafc = request("monthlyOutgo4Gsafc").stringValue();
		if(StringUtils.isNotBlank(monthlyOutgo4Gsafc)){
			cfvResult.setMonthlyOutgo4Gsafc(Double.parseDouble(monthlyOutgo4Gsafc));
		}
		
		cfvResult.setCustType4PhPtp(request("custType4PhPtp").stringValue());
		cfvResult.setCustPtpOnPhone(request("custPtpOnPhone").stringValue());
		cfvResult.setCustType4CfvPtp(request("custType4CfvPtp").stringValue());
		cfvResult.setCustPtpOnCfv(request("custPtpOnCfv").stringValue());
		cfvResult.setCustRefusedToPay(request("custRefusedToPay").stringValue());
		
		String ptpDueDate = request("ptpDueDate").stringValue();
		if(StringUtils.isNotBlank(ptpDueDate)){
			cfvResult.setPtpDueDate(new Timestamp(DateUtils.parse(ptpDueDate, DateUtils.DATE_PATTERN_S).getTime()));
		}
		
		String ptpAmount = request("ptpAmount").stringValue();
		if(StringUtils.isNotBlank(ptpAmount)){
			cfvResult.setPtpAmount(Double.parseDouble(ptpAmount));
		}
		
		cfvResult.setCarAtHmAddr(request("carAtHmAddr").stringValue());
		cfvResult.setCarAtWkAddr(request("carAtWkAddr").stringValue());
		cfvResult.setCarIsInHandOfDebtor(request("carIsInHandOfDebtor").stringValue());
		cfvResult.setCarSituation(request("carSituation").stringValue());
		
		String days3rdPartyCtrlCar = request("days3rdPartyCtrlCar").stringValue();
		if(StringUtils.isNotBlank(days3rdPartyCtrlCar)){
			cfvResult.setDays3rdPartyCtrlCar(Integer.parseInt(days3rdPartyCtrlCar));
		}
		
		cfvResult.setCfvLocatedCar(request("cfvLocatedCar").stringValue());
		cfvResult.setCfvCfmStickGps(request("cfvCfmStickGps").stringValue());
		cfvResult.setCfvConfirmedCarLctn(request("cfvConfirmedCarLctn").stringValue());
		cfvResult.setCfvConfirmedCarKcode(request("cfvConfirmedCarKcode").stringValue());
		
		String timeLocatedCar = request("timeLocatedCar").stringValue();
		if(StringUtils.isNotBlank(timeLocatedCar)){
			cfvResult.setTimeLocatedCar(new Timestamp(DateUtils.parse(timeLocatedCar, DateUtils.DEFAULT_PATTERN).getTime()));
		}
		
		cfvResult.setCustCarEvaluation(request("custCarEvaluation").stringValue());
		cfvResult.setCfvCarEvaluation(request("cfvCarEvaluation").stringValue());
		cfvResult.setCustReasonOfNotPay(request("custReasonOfNotPay").stringValue());
		cfvResult.setCfvReasonOfNotPay(request("cfvReasonOfNotPay").stringValue());
		cfvResult.setDetailOfNotPay(request("detailOfNotPay").stringValue());
		cfvResult.setSignedAgrChgJrdtn(request("signedAgrChgJrdtn").stringValue());
		cfvResult.setFraudFlag(request("fraudFlag").stringValue());
		cfvResult.setFraudType(request("fraudType").stringValue());
		
		/*欺诈主体, 可多选*/
		List fraudObjects = request("fraudObjects").listValue();
		if(fraudObjects!=null){
			String theFraudObjects = StringUtils.remove(Arrays.toString(fraudObjects.toArray()),"[");
			theFraudObjects = StringUtils.remove(theFraudObjects,"]");
			cfvResult.setFraudObjects(theFraudObjects);
		}
		else{
			cfvResult.setFraudObjects(null);
		}
		
		cfvResult.setBorrowerWkUnitFake(request("borrowerWkUnitFake").stringValue());
		cfvResult.setFakeAddrInAplcnForm(request("fakeAddrInAplcnForm").stringValue());
		cfvResult.setConfidenceLevel(request("confidenceLevel").stringValue());
		cfvResult.setEmergencyLevel(request("emergencyLevel").stringValue());
		
		HibernateTemplateEx.getInstance().saveOrUpdate(cfvResult);
		
		actViewCfvInfo();
		return finish();
	}
	
	/*从数据库取案件的CFV信息*/
	private CfvResult getCfvResult(String caseId,BigDecimal totalOdAmt,Integer overDueDD,String rentalAmt){
		CfvResult cfvResult = (CfvResult) HibernateTemplateEx.getInstance()
				.get(CfvResult.class, caseId);
		// 如果该案件还没有CFV的记录 ，则新建一个对象
		if(cfvResult==null){
			cfvResult = new CfvResult();
			cfvResult.setCaseId(caseId);
			if(totalOdAmt!=null){
				cfvResult.setOdAmountWhenAlloc(totalOdAmt.doubleValue());
			}
			if(overDueDD!=null){
			cfvResult.setOdDaysWhenAlloc(overDueDD);
			}
			if(StringUtils.isNotBlank(rentalAmt)){				
				cfvResult.setMonthlyOutgo4Gsafc(Double.parseDouble(rentalAmt));
			}
			HibernateTemplateEx.getInstance().save(cfvResult);
		}
		
		return cfvResult;
	}
	/*从数据库取案件的CFV信息*/
	private CfvResult getCfvResult(String caseId){
		CfvResult cfvResult = (CfvResult) HibernateTemplateEx.getInstance()
				.get(CfvResult.class, caseId);
		// 如果该案件还没有CFV的记录 ，则新建一个对象
		if(cfvResult==null){
			cfvResult = new CfvResult();
			cfvResult.setCaseId(caseId);
			
			HibernateTemplateEx.getInstance().save(cfvResult);
		}
		
		return cfvResult;
	}
	/**
	 * 添加实地访问记录
	 * @return
	 */
	public Object actPreAddCfvRecord(){
		CfvRecord cfvRecord = new CfvRecord();
		this.setTransientVar("cfvRecord", cfvRecord);
		
		this.setTransientVar("commonMap0", getCommonMap(0));
		this.setTransientVar("visitAddrTypeMap", getVisitAddrTypeMap());
		this.setTransientVar("cfvNextActionMap", getCfvNextActionMap());
		return finish();
	}
	
	/**
	 * 编辑实地访问记录
	 * @return
	 * @throws ParseException 
	 */
	public Object actPreEditCfvRecord() throws ParseException{
		String cfvRecordId = request("cfvRecordId").stringValue(); 
		
		CfvRecord cfvRecord = (CfvRecord)HibernateTemplateEx.getInstance().get(CfvRecord.class, cfvRecordId);
		
		String visitDate = DateUtils.format(cfvRecord.getVisitDate(), DateUtils.DEFAULT_PATTERN);
		this.setTransientVar("visitDate", visitDate);
		
		String nextReviewDate = DateUtils.format(cfvRecord.getNextReviewDate(), DateUtils.DATE_PATTERN_S);
		this.setTransientVar("nextReviewDate", nextReviewDate);
		
		this.setTransientVar("cfvRecord", cfvRecord);
		
		this.setTransientVar("commonMap0", getCommonMap(0));
		this.setTransientVar("visitAddrTypeMap", getVisitAddrTypeMap());
		this.setTransientVar("cfvNextActionMap", getCfvNextActionMap());
		return finish();
	}
	
	/**
	 * 保存/更新实地访问记录
	 * @return
	 * @throws ParseException 
	 */
	public Object actSaveCfvRecord() throws ParseException{
		// 空，表示执行正常
		String errorMsg = "";
		
		String cfvRecordId = request("cfvRecordId").stringValue(); 
		String caseId = request("caseId").stringValue(); 		
		String cfvUserId = this.getUserId();
		String visitDate = request("visitDate").stringValue();
		String visitType = request("visitType").stringValue();
		String contactedBfVisit = request("contactedBfVisit").stringValue();
		String odAmountWhenVisit = request("odAmountWhenVisit").stringValue();
		String nextAction = request("nextAction").stringValue();
		String detailOfNextAction = request("detailOfNextAction").stringValue();
		String nextReviewDate = request("nextReviewDate").stringValue();
		
		CfvRecord cfvRecord = (CfvRecord)HibernateTemplateEx.getInstance()
		.get(CfvRecord.class, cfvRecordId);
		
		if(cfvRecord==null){
			cfvRecord = new CfvRecord();
		}
			
		cfvRecord.setCaseId(caseId);
		cfvRecord.setCfvUserId(cfvUserId);
		cfvRecord.setVisitType(visitType);
		if(StringUtils.isNotBlank(visitDate)){
			cfvRecord.setVisitDate(new Timestamp(DateUtils.parse(visitDate, DateUtils.DEFAULT_PATTERN).getTime()));
		}
		
		cfvRecord.setContactedBfVisit(contactedBfVisit);
		
		if(StringUtils.isNotBlank(odAmountWhenVisit)){
			cfvRecord.setOdAmountWhenVisit(Double.parseDouble(odAmountWhenVisit));
		}
		
		cfvRecord.setNextAction(nextAction);
		cfvRecord.setDetailOfNextAction(detailOfNextAction);
		if(StringUtils.isNotBlank(nextReviewDate)){
			cfvRecord.setNextReviewDate(new Timestamp(DateUtils.parse(nextReviewDate, DateUtils.DATE_PATTERN_S).getTime()));
		}
		
		HibernateTemplateEx.getInstance().saveOrUpdate(cfvRecord);
		
		// 设置Ajax对象，提供给页面显示
		setAjaxCfvRecordInfo(cfvRecord, errorMsg);
		
		return success();
	}
	
	/**
	 * 设置Ajax对象，提供给页面显示
	 * @param cfvRecord
	 */
	private void setAjaxCfvRecordInfo(CfvRecord cfvRecord, String errorMsg){
		StringBuffer cfvRecordInfo = new StringBuffer("{");
		cfvRecordInfo.append("errorMsg:'").append(errorMsg).append("',");
		cfvRecordInfo.append("caseId:'").append(cfvRecord.getCaseId()).append("',");
		cfvRecordInfo.append("cfvRecordId:'").append(cfvRecord.getCfvRecordId()).append("',");		
		cfvRecordInfo.append("visitDate:'").append(DateUtils.format(cfvRecord.getVisitDate(), DateUtils.DEFAULT_PATTERN)).append("',");
		cfvRecordInfo.append("visitType:'").append(getVisitAddrTypeMap().get(cfvRecord.getVisitType())).append("',");
		
		cfvRecordInfo.append("contactedBfVisit:'").append(cfvRecord.getContactedBfVisit()).append("',");
		cfvRecordInfo.append("odAmountWhenVisit:'").append(cfvRecord.getOdAmountWhenVisit()==null?"":cfvRecord.getOdAmountWhenVisit()).append("',");
		cfvRecordInfo.append("nextAction:'").append(getCfvNextActionMap().get(cfvRecord.getNextAction())).append("',");
		
		cfvRecordInfo.append("detailOfNextAction:'").append(cfvRecord.getDetailOfNextAction()).append("',");
		cfvRecordInfo.append("nextReviewDate:'").append(DateUtils.format(cfvRecord.getNextReviewDate(), DateUtils.DATE_PATTERN_S)).append("'}");
		
		setTransientVar("ajaxString", cfvRecordInfo.toString());
	}
	
	/**
	 * 删除CFV记录
	 * 
	 * @return 视图对象
	 */
	public Object actRemoveCfvRecord()
	{
		String cfvRecordId = request("cfvRecordId").stringValue();

		CfvRecord cfvRecord = (CfvRecord)HibernateTemplateEx.getInstance()
				.get(CfvRecord.class, cfvRecordId);
		
		if (cfvRecord != null)
		{
			HibernateTemplateEx.getInstance().delete(cfvRecord);
			HibernateTemplateEx.getInstance().flush();
		}
		
		return finish();
	}
	
	/**
	 * option: 0, 普通的选项(1--6)
	 * option: 1, 普通的选项 + 选项7(共申人相关需要的)
	 * option: 2, 普通的选项 + 选项8(担保人相关需要的)
	 * option: 3, 选项 (1--8)
	 * @return 用于显示电话号码验证效果下拉框的key/value
	 */
	private Map<String, String> getPhoneVerifyMap(int option){
		LinkedHashMap<String, String> retMap=new LinkedHashMap<String, String>(){
			{
			   put("", ResourceBundleUtil.getString("cfv_select_def_txt"));
			   put(CFVConstants.PHONE_VERIFY_RSLT_1, ResourceBundleUtil.getString("cfv_phone_verify_rslt_1"));
			   put(CFVConstants.PHONE_VERIFY_RSLT_2, ResourceBundleUtil.getString("cfv_phone_verify_rslt_2"));
			   put(CFVConstants.PHONE_VERIFY_RSLT_3, ResourceBundleUtil.getString("cfv_phone_verify_rslt_3"));
			   put(CFVConstants.PHONE_VERIFY_RSLT_4, ResourceBundleUtil.getString("cfv_phone_verify_rslt_4"));
			   put(CFVConstants.PHONE_VERIFY_RSLT_5, ResourceBundleUtil.getString("cfv_phone_verify_rslt_5"));
			   put(CFVConstants.PHONE_VERIFY_RSLT_6, ResourceBundleUtil.getString("cfv_phone_verify_rslt_6"));
			}
		};
	
		// 共申人相关需要的
		if((option & 1) == 1){
			retMap.put(CFVConstants.PHONE_VERIFY_RSLT_7, ResourceBundleUtil.getString("cfv_phone_verify_rslt_7"));
		}
		
		// 担保人相关需要的
		if((option & 2)==2){
			retMap.put(CFVConstants.PHONE_VERIFY_RSLT_8, ResourceBundleUtil.getString("cfv_phone_verify_rslt_8"));
		}
		return retMap;
	}
	
	/**
	 * option: 0, 普通的选项(1--5)
	 * option: 1, 普通的选项 + 选项6,选项7(公司地址相关需要的)
	 * option: 2, 普通的选项 + 选项8(共申人相关需要的)
	 * option: 4, 普通的选项 + 选项9(担保人相关需要的)
	 * @return 用于显示地址验证效果下拉框的key/value
	 */
	private Map<String, String> getAddrVerifyMap(int option){
		LinkedHashMap<String, String> retMap=new LinkedHashMap<String, String>(){
			{
			   put("", ResourceBundleUtil.getString("cfv_select_def_txt"));			  
			   put(CFVConstants.ADDR_VERIFY_RSLT_1, ResourceBundleUtil.getString("cfv_addr_verify_rslt_1"));
			   put(CFVConstants.ADDR_VERIFY_RSLT_2, ResourceBundleUtil.getString("cfv_addr_verify_rslt_2"));
			   put(CFVConstants.ADDR_VERIFY_RSLT_3, ResourceBundleUtil.getString("cfv_addr_verify_rslt_3"));
			   put(CFVConstants.ADDR_VERIFY_RSLT_4, ResourceBundleUtil.getString("cfv_addr_verify_rslt_4"));
			   put(CFVConstants.ADDR_VERIFY_RSLT_5, ResourceBundleUtil.getString("cfv_addr_verify_rslt_5"));
			}
		};
	
		// 公司地址相关需要的
		if((option & 1) == 1){
			retMap.put(CFVConstants.ADDR_VERIFY_RSLT_6, ResourceBundleUtil.getString("cfv_addr_verify_rslt_6"));
			retMap.put(CFVConstants.ADDR_VERIFY_RSLT_7, ResourceBundleUtil.getString("cfv_addr_verify_rslt_7"));
		}
		
		// 共申人相关需要的
		if((option & 2)==2){
			retMap.put(CFVConstants.ADDR_VERIFY_RSLT_8, ResourceBundleUtil.getString("cfv_addr_verify_rslt_8"));
		}
		
		// 担保人相关需要的
		if((option & 4)==4){
			retMap.put(CFVConstants.ADDR_VERIFY_RSLT_9, ResourceBundleUtil.getString("cfv_addr_verify_rslt_9"));
		}
		
		return retMap;
	}
	
	/**
	 * 
	 * @return 用于显示地址居住状态下拉框的key/value
	 */
	private Map<String, String> getLivingAddrMap(){
		LinkedHashMap<String, String> retMap=new LinkedHashMap<String, String>(){
			{
			   put("", ResourceBundleUtil.getString("cfv_select_def_txt"));
			   put(CFVConstants.LIVING_ADDR_1, ResourceBundleUtil.getString("cfv_living_addr_1"));
			   put(CFVConstants.LIVING_ADDR_2, ResourceBundleUtil.getString("cfv_living_addr_2"));
			   put(CFVConstants.LIVING_ADDR_3, ResourceBundleUtil.getString("cfv_living_addr_3"));
			   put(CFVConstants.LIVING_ADDR_4, ResourceBundleUtil.getString("cfv_living_addr_4"));
			}
		};
		
		return retMap;
	}
	
	/**
	 * 
	 * @return 用于显示会见情况下拉框的key/value
	 */
	private Map<String, String> getMeetingStatusMap(){
		LinkedHashMap<String, String> retMap=new LinkedHashMap<String, String>(){
			{
			   put("", ResourceBundleUtil.getString("cfv_select_def_txt"));
			   put(CFVConstants.MEETING_STATUS_1, ResourceBundleUtil.getString("cfv_meeting_status_1"));
			   put(CFVConstants.MEETING_STATUS_2, ResourceBundleUtil.getString("cfv_meeting_status_2"));
			   put(CFVConstants.MEETING_STATUS_3, ResourceBundleUtil.getString("cfv_meeting_status_3"));
			   put(CFVConstants.MEETING_STATUS_4, ResourceBundleUtil.getString("cfv_meeting_status_4"));
			   put(CFVConstants.MEETING_STATUS_5, ResourceBundleUtil.getString("cfv_meeting_status_5"));
			   put(CFVConstants.MEETING_STATUS_6, ResourceBundleUtil.getString("cfv_meeting_status_6"));
			   put(CFVConstants.MEETING_STATUS_7, ResourceBundleUtil.getString("cfv_meeting_status_7"));
			}
		};
		
		return retMap;
	}
	
	
	/**
	 * option: 0, 普通的选项, yes/no
	 * option: 1, yes/no/不确定
	 * option: 2, yes/no/无担保人
	 * @return 用于显示通用下拉框的key/value
	 */
	private Map<String, String> addrSureMap(){
		LinkedHashMap<String, String> retMap=new LinkedHashMap<String, String>(){
			{
			   put("", ResourceBundleUtil.getString("cfv_select_def_txt"));
			   put(CFVConstants.YES, ResourceBundleUtil.getString("cfv_yes"));
			   put(CFVConstants.NO, ResourceBundleUtil.getString("cfv_no"));
			}
		};
				
		return retMap;
	}
	/**
	 * option: 0, 普通的选项, yes/no
	 * option: 1, yes/no/不确定
	 * option: 2, yes/no/无担保人
	 * @return 用于显示通用下拉框的key/value
	 */
	public static Map<String, String> getCommonMap(int option){
		LinkedHashMap<String, String> retMap=new LinkedHashMap<String, String>(){
			{
			   put("", ResourceBundleUtil.getString("cfv_select_def_txt"));
			   put(CFVConstants.YES, ResourceBundleUtil.getString("cfv_yes"));
			   put(CFVConstants.NO, ResourceBundleUtil.getString("cfv_no"));
			}
		};
		
		// 无法确认
		if((option & 1)==1){
			retMap.put(CFVConstants.DONT_KNOW, ResourceBundleUtil.getString("cfv_dont_know"));
		}
				
		// 担保人相关需要的
		if((option & 2)==2){
			retMap.put(CFVConstants.NO_GUARANTOR, ResourceBundleUtil.getString("cfv_no_guarantor"));
		}
		
		return retMap;
	}
	
	/**
	 * 
	 * @return 用于显示婚姻状况下拉框的key/value
	 */
	private Map<String, String> getMaritalStatusMap(){
		LinkedHashMap<String, String> retMap=new LinkedHashMap<String, String>(){
			{
			   put("", ResourceBundleUtil.getString("cfv_select_def_txt"));
			   put(CFVConstants.MARITAL_STATUS_1, ResourceBundleUtil.getString("cfv_marital_status_1"));
			   put(CFVConstants.MARITAL_STATUS_2, ResourceBundleUtil.getString("cfv_marital_status_2"));
			   put(CFVConstants.MARITAL_STATUS_3, ResourceBundleUtil.getString("cfv_marital_status_3"));
			   put(CFVConstants.MARITAL_STATUS_4, ResourceBundleUtil.getString("cfv_marital_status_4"));
			}
		};
		
		return retMap;
	}
	
	/**
	 * 
	 * @return 用于显示客户状态下拉框的key/value
	 */
	private Map<String, String> getCustomerStatusMap(){
		LinkedHashMap<String, String> retMap=new LinkedHashMap<String, String>(){
			{
			   put("", ResourceBundleUtil.getString("cfv_select_def_txt"));
			   put(CFVConstants.CUSTOMER_STATUS_1, ResourceBundleUtil.getString("cfv_customer_status_1"));
			   put(CFVConstants.CUSTOMER_STATUS_1, ResourceBundleUtil.getString("cfv_customer_status_2"));
			   put(CFVConstants.CUSTOMER_STATUS_3, ResourceBundleUtil.getString("cfv_customer_status_3"));
			   put(CFVConstants.CUSTOMER_STATUS_4, ResourceBundleUtil.getString("cfv_customer_status_4"));
			   put(CFVConstants.CUSTOMER_STATUS_5, ResourceBundleUtil.getString("cfv_customer_status_5"));
			   put(CFVConstants.CUSTOMER_STATUS_6, ResourceBundleUtil.getString("cfv_customer_status_6"));
			}
		};
		
		return retMap;
	}
	
	/**
	 * 
	 * @return 用于显示住房状况下拉框的key/value
	 */
	private Map<String, String> getHousingStatusMap(){
		LinkedHashMap<String, String> retMap=new LinkedHashMap<String, String>(){
			{
			   put("", ResourceBundleUtil.getString("cfv_select_def_txt"));
			   put(CFVConstants.HOUSING_STATUS_1, ResourceBundleUtil.getString("cfv_housing_status_1"));
			   put(CFVConstants.HOUSING_STATUS_2, ResourceBundleUtil.getString("cfv_housing_status_2"));
			   put(CFVConstants.HOUSING_STATUS_3, ResourceBundleUtil.getString("cfv_housing_status_3"));
			   put(CFVConstants.HOUSING_STATUS_4, ResourceBundleUtil.getString("cfv_housing_status_4"));
			   put(CFVConstants.HOUSING_STATUS_5, ResourceBundleUtil.getString("cfv_housing_status_5"));
			   put(CFVConstants.HOUSING_STATUS_6, ResourceBundleUtil.getString("cfv_housing_status_6"));
			}
		};
		
		return retMap;
	}
	
	/**
	 * 
	 * @return 用于显示客户类型下拉框的key/value
	 */
	private Map<String, String> getCustomerTypeMap(){
		LinkedHashMap<String, String> retMap=new LinkedHashMap<String, String>(){
			{
			   put("", ResourceBundleUtil.getString("cfv_select_def_txt"));
			   put(CFVConstants.CUSTOMER_TYPE_1, ResourceBundleUtil.getString("cfv_customer_type_1"));
			   put(CFVConstants.CUSTOMER_TYPE_2, ResourceBundleUtil.getString("cfv_customer_type_2"));
			   put(CFVConstants.CUSTOMER_TYPE_3, ResourceBundleUtil.getString("cfv_customer_type_3"));
			   put(CFVConstants.CUSTOMER_TYPE_4, ResourceBundleUtil.getString("cfv_customer_type_4"));
			   put(CFVConstants.CUSTOMER_TYPE_5, ResourceBundleUtil.getString("cfv_customer_type_5"));
			}
		};
		
		return retMap;
	}
	
	/**
	 * 
	 * @return 用于显示车子状况下拉框的key/value
	 */
	public static Map<String, String> getCarStatusMap(){
		LinkedHashMap<String, String> retMap=new LinkedHashMap<String, String>(){
			{
			   put("", ResourceBundleUtil.getString("cfv_select_def_txt"));
			   put(CFVConstants.CAR_STATUS_1, ResourceBundleUtil.getString("cfv_car_status_1"));
			   put(CFVConstants.CAR_STATUS_2, ResourceBundleUtil.getString("cfv_car_status_2"));
			   put(CFVConstants.CAR_STATUS_3, ResourceBundleUtil.getString("cfv_car_status_3"));
			   put(CFVConstants.CAR_STATUS_4, ResourceBundleUtil.getString("cfv_car_status_4"));
			   put(CFVConstants.CAR_STATUS_5, ResourceBundleUtil.getString("cfv_car_status_5"));
			}
		};
		
		return retMap;
	}
	
	/**
	 * 
	 * @return 用于显示车子评估分数下拉框的key/value
	 */
	private Map<String, String> getCarEvalMarkMap(){
		LinkedHashMap<String, String> retMap=new LinkedHashMap<String, String>(){
			{
			   put("", ResourceBundleUtil.getString("cfv_select_def_txt"));
			   put(CFVConstants.CAR_EVAL_MARK_1, ResourceBundleUtil.getString("cfv_car_eval_mark_1"));
			   put(CFVConstants.CAR_EVAL_MARK_2, ResourceBundleUtil.getString("cfv_car_eval_mark_2"));
			   put(CFVConstants.CAR_EVAL_MARK_3, ResourceBundleUtil.getString("cfv_car_eval_mark_3"));
			}
		};
		
		return retMap;
	}
	
	/**
	 * 
	 * @return 用于显示没还款(逾期)原因下拉框的key/value
	 */
	private Map<String, String> getReasonNotPayMap(){
		LinkedHashMap<String, String> retMap=new LinkedHashMap<String, String>(){
			{
			   put("", ResourceBundleUtil.getString("cfv_select_def_txt"));
			   put(CFVConstants.REASON_NOT_PAY_1, ResourceBundleUtil.getString("cfv_reason_not_pay_1"));
			   put(CFVConstants.REASON_NOT_PAY_2, ResourceBundleUtil.getString("cfv_reason_not_pay_2"));
			   put(CFVConstants.REASON_NOT_PAY_3, ResourceBundleUtil.getString("cfv_reason_not_pay_3"));
			   put(CFVConstants.REASON_NOT_PAY_4, ResourceBundleUtil.getString("cfv_reason_not_pay_4"));
			   put(CFVConstants.REASON_NOT_PAY_5, ResourceBundleUtil.getString("cfv_reason_not_pay_5"));
			   put(CFVConstants.REASON_NOT_PAY_6, ResourceBundleUtil.getString("cfv_reason_not_pay_6"));
			   put(CFVConstants.REASON_NOT_PAY_7, ResourceBundleUtil.getString("cfv_reason_not_pay_7"));
			   put(CFVConstants.REASON_NOT_PAY_8, ResourceBundleUtil.getString("cfv_reason_not_pay_8"));
			   put(CFVConstants.REASON_NOT_PAY_9, ResourceBundleUtil.getString("cfv_reason_not_pay_9"));
			   put(CFVConstants.REASON_NOT_PAY_10, ResourceBundleUtil.getString("cfv_reason_not_pay_10"));
			}
		};
		
		return retMap;
	}
	
	/**
	 * 
	 * @return 用于显示欺诈类型下拉框的key/value
	 */
	private Map<String, String> getFraudTypeMap(){
		LinkedHashMap<String, String> retMap=new LinkedHashMap<String, String>(){
			{
			   put("", ResourceBundleUtil.getString("cfv_select_def_txt"));
			   put(CFVConstants.FRAUD_TYPE_1, ResourceBundleUtil.getString("cfv_fraud_type_1"));
			   put(CFVConstants.FRAUD_TYPE_2, ResourceBundleUtil.getString("cfv_fraud_type_2"));
			   put(CFVConstants.FRAUD_TYPE_3, ResourceBundleUtil.getString("cfv_fraud_type_3"));
			   put(CFVConstants.FRAUD_TYPE_4, ResourceBundleUtil.getString("cfv_fraud_type_4"));
			   put(CFVConstants.FRAUD_TYPE_5, ResourceBundleUtil.getString("cfv_fraud_type_5"));
			   put(CFVConstants.FRAUD_TYPE_6, ResourceBundleUtil.getString("cfv_fraud_type_6"));
			   put(CFVConstants.FRAUD_TYPE_7, ResourceBundleUtil.getString("cfv_fraud_type_7"));
			   put(CFVConstants.FRAUD_TYPE_8, ResourceBundleUtil.getString("cfv_fraud_type_8"));
			   put(CFVConstants.FRAUD_TYPE_9, ResourceBundleUtil.getString("cfv_fraud_type_9"));
			}
		};
		
		return retMap;
	}
	
	/**
	 * 
	 * @return 用于显示欺诈主体下拉框的key/value
	 */
	private Map<String, String> getFraudObjMap(){
		LinkedHashMap<String, String> retMap=new LinkedHashMap<String, String>(){
			{
			   put(CFVConstants.FRAUD_OBJ_0, "");
			   put(CFVConstants.FRAUD_OBJ_1, ResourceBundleUtil.getString("cfv_fraud_obj_1"));
			   put(CFVConstants.FRAUD_OBJ_2, ResourceBundleUtil.getString("cfv_fraud_obj_2"));
			   put(CFVConstants.FRAUD_OBJ_3, ResourceBundleUtil.getString("cfv_fraud_obj_3"));
			   put(CFVConstants.FRAUD_OBJ_4, ResourceBundleUtil.getString("cfv_fraud_obj_4"));
			   put(CFVConstants.FRAUD_OBJ_5, ResourceBundleUtil.getString("cfv_fraud_obj_5"));
			}
		};
		
		return retMap;
	}
	
	/**
	 * 
	 * @return 用于显示还款信心程度 下拉框的key/value
	 */
	private Map<String, String> getConfidenceLvlMap(){
		LinkedHashMap<String, String> retMap=new LinkedHashMap<String, String>(){
			{
			   put("", ResourceBundleUtil.getString("cfv_select_def_txt"));
			   put(CFVConstants.CONFIDENCE_LVL_1, ResourceBundleUtil.getString("cfv_confidence_lvl_1"));
			   put(CFVConstants.CONFIDENCE_LVL_2, ResourceBundleUtil.getString("cfv_confidence_lvl_2"));
			   put(CFVConstants.CONFIDENCE_LVL_3, ResourceBundleUtil.getString("cfv_confidence_lvl_3"));
			}
		};
		
		return retMap;
	}
	
	/**
	 * 
	 * @return 用于显示案件紧急程度下拉框的key/value
	 */
	private Map<String, String> getEmergencyLvlMap(){
		LinkedHashMap<String, String> retMap=new LinkedHashMap<String, String>(){
			{
			   put("", ResourceBundleUtil.getString("cfv_select_def_txt"));
			   put(CFVConstants.EMERGENCY_LVL_1, ResourceBundleUtil.getString("cfv_emergency_lvl_1"));
			   put(CFVConstants.EMERGENCY_LVL_2, ResourceBundleUtil.getString("cfv_emergency_lvl_2"));
			   put(CFVConstants.EMERGENCY_LVL_3, ResourceBundleUtil.getString("cfv_emergency_lvl_3"));
			   put(CFVConstants.EMERGENCY_LVL_4, ResourceBundleUtil.getString("cfv_emergency_lvl_4"));
			}
		};
		
		return retMap;
	}
	
	/**
	 * 
	 * @return 用于显示家访地址类型下拉框的key/value
	 */
	public static Map<String, String> getVisitAddrTypeMap(){
		LinkedHashMap<String, String> retMap=new LinkedHashMap<String, String>(){
			{
			   put("", ResourceBundleUtil.getString("cfv_select_def_txt"));
			   put(CFVConstants.VISIT_ADDR_TYPE_1, ResourceBundleUtil.getString("cfv_visit_addr_type_1"));
			   put(CFVConstants.VISIT_ADDR_TYPE_2, ResourceBundleUtil.getString("cfv_visit_addr_type_2"));
			   put(CFVConstants.VISIT_ADDR_TYPE_3, ResourceBundleUtil.getString("cfv_visit_addr_type_3"));
			   put(CFVConstants.VISIT_ADDR_TYPE_4, ResourceBundleUtil.getString("cfv_visit_addr_type_4"));
			   put(CFVConstants.VISIT_ADDR_TYPE_5, ResourceBundleUtil.getString("cfv_visit_addr_type_5"));
			   put(CFVConstants.VISIT_ADDR_TYPE_6, ResourceBundleUtil.getString("cfv_visit_addr_type_6"));
			   put(CFVConstants.VISIT_ADDR_TYPE_7, ResourceBundleUtil.getString("cfv_visit_addr_type_7"));
			   put(CFVConstants.VISIT_ADDR_TYPE_8, ResourceBundleUtil.getString("cfv_visit_addr_type_8"));
			   put(CFVConstants.VISIT_ADDR_TYPE_9, ResourceBundleUtil.getString("cfv_visit_addr_type_9"));
			   put(CFVConstants.VISIT_ADDR_TYPE_10, ResourceBundleUtil.getString("cfv_visit_addr_type_10"));
			}
		};
		
		return retMap;
	}
	
	/**
	 * 
	 * @return 用于显示下一步行动建议下拉框的key/value
	 */
	private Map<String, String> getCfvNextActionMap(){
		LinkedHashMap<String, String> retMap=new LinkedHashMap<String, String>(){
			{
			   put("", ResourceBundleUtil.getString("cfv_select_def_txt"));
			   put(CFVConstants.NEXT_ACTION_1, ResourceBundleUtil.getString("cfv_next_action_1"));
			   put(CFVConstants.NEXT_ACTION_2, ResourceBundleUtil.getString("cfv_next_action_2"));
			   put(CFVConstants.NEXT_ACTION_3, ResourceBundleUtil.getString("cfv_next_action_3"));
			   put(CFVConstants.NEXT_ACTION_4, ResourceBundleUtil.getString("cfv_next_action_4"));
			   put(CFVConstants.NEXT_ACTION_5, ResourceBundleUtil.getString("cfv_next_action_5"));
			}
		};
		
		return retMap;
	}
}
