package net.atos.wcs.pbc.web;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.entity.pbc.*;
import org.apache.axis.client.Call;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import workbench.core.model.ds.EnumLoader;
import workbench.core.web.DaoWebAction;

import org.apache.axis.client.Service;
import org.apache.axis.encoding.XMLType;
import javax.xml.rpc.ParameterMode;
import javax.xml.namespace.QName;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PbcQueryWebAction extends DaoWebAction implements GacBatchConstants{
	private static final Log logger = LogFactory.getLog(PbcQueryWebAction.class);
	public Object actInit(){
		List idTypeList = EnumLoader.getInstance().loadByName("List","idType").getData();
		setTransientVar("idTypeList",idTypeList);
		List<PbcRecord> pbcRecordList = new ArrayList<PbcRecord>();
		return success();
	}

	public Object actListQuery(){
		//初始化下拉列表值
//		initSelectVal("","");
		List idTypeList = EnumLoader.getInstance().loadByName("List","idType").getData();
		setTransientVar("idTypeList",idTypeList);
		List<PbcRecord> pbcRecordList = new ArrayList<PbcRecord>();

		String requestId = this.getUserId() + System.currentTimeMillis();
		String idType = this.getRequest().getParameter("idType");
		String idNumber = this.getRequest().getParameter("idNumber");

		String result = "{'requestId':'111','errorCode':'01','errorMsg':'success',list:[{'idType':'idType','code':'code','idNumber':'idNumber','pkId':'pkId','searchDate':'searchDate','searchReason':'searchReason'},{'idType':'2','code':'02','idNumber':'02','pkId':'02','searchDate':'02','searchReason':'02'}]}";
		result = this.queryListFromWS(requestId, idType, idNumber);
		try {
			JSONObject returnObj = new JSONObject(result);
			JSONArray returnRecs = returnObj.getJSONArray("list");
			PbcRecord pbcRecord = null;
			for(int i = 0;i<returnRecs.length();i++){
				JSONObject recObj = returnRecs.getJSONObject(i);
				pbcRecord = new PbcRecord();
				pbcRecord.setIdType(recObj.getString("idType"));
				pbcRecord.setCode(recObj.getString("code"));
				pbcRecord.setIdNumber(recObj.getString("idNumber"));
				pbcRecord.setPkId(recObj.getString("searchDate"));
				pbcRecord.setSearchDate(recObj.getString("searchDate"));
				pbcRecord.setSearchReason(recObj.getString("searchReason"));
				pbcRecordList.add(pbcRecord);
			}
			setTransientVar("pbcRecordList", pbcRecordList);

		} catch (JSONException e) {
			logger.info("wusj---result=" + result);
			e.printStackTrace();
		}
		return success();
	}

	public Object actDetailQuery(){
		String requestId = this.getUserId() + System.currentTimeMillis();
		String code = this.getRequest().getParameter("code");
		String responseJson = "{requestId:'requestId',errorCode:'errorCode',errorMsg:'errorMsg',genInfo:{idenInfo:{name:'name',idType:'idType',idNumber:'idNumber',birthday:'birthday',spouseStatus:'spouseStatus',education:'education',qualification:'qualification',workStatus:'workStatus',nationality:'nationality',email:'email',postalAddress:'postalAddress',permanentAddress:'permanentAddress'}}}";
//		responseJson = "{requestId:'requestId',errorCode:'errorCode',errorMsg:'errorMsg',genInfo:{idenInfo:{name:'name',idType:'idType',idNumber:'idNumber',birthday:'birthday',spouseStatus:'spouseStatus',education:'education',qualification:'qualification',workStatus:'workStatus',nationality:'nationality',email:'email',postalAddress:'postalAddress',permanentAddress:'permanentAddress',phoneList:[{phone:'phone1',updateDate:'updateDate1'},{phone:'phone2',updateDate:'updateDate2'}]},spouseInfo:{spouseName:'spouseName',idType:'idType',idNumber:'idNumber',workCompany:'workCompany',phone:'phone'},resInfoList:[{address:'address1',phone:'phone1',situation:'situation1',updateDate:'updateDate1'},{address:'address2',phone:'phone2',situation:'situation2',updateDate:'updateDate2'}],careerInfoList:[{company:'company1',industry:'industry1',address:'address1',phone:'phone1'},{company:'company2',industry:'industry2',address:'address2',phone:'phone2'}]},infoSum:{digiInter:{score:'score',position:'position',factor:'factor'},tranInfoTips:{loan:{perHousLoan:{accCount:'accCount',firstMonth:'firstMonth'},comHouseLoan:{accCount:'accCount',firstMonth:'firstMonth'},otherLoan:{accCount:'accCount',firstMonth:'firstMonth'}},creditCard:{credCard:{accCount:'accCount',firstMonth:'firstMonth'},semiCreditCard:{accCount:'accCount',firstMonth:'firstMonth'}},other:{accCount:'accCount',firstMonth:'firstMonth'},sumAcc:'sumAcc',mininumMonth:'mininumMonth'},creditTransaDefaultInfo:{sumRecoverInfo:{assetDisposal:{accCount:'accCount',balance:'balance'},advances:{accCount:'accCount',balance:'balance'}},sumBadDebtInfo:{accCount:'accCount',balance:'balance'},sumOverdueInfo:{nonRevCredit:{accCount:'accCount',monthNum:'monthNum',maxAmt:'maxAmt',monthMaxNum:'monthMaxNum'},underRevLimit:{accCount:'accCount',monthNum:'monthNum',maxAmt:'maxAmt',monthMaxNum:'monthMaxNum'},revCredit:{accCount:'accCount',monthNum:'monthNum',maxAmt:'maxAmt',monthMaxNum:'monthMaxNum'},credCard:{accCount:'accCount',monthNum:'monthNum',maxAmt:'maxAmt',monthMaxNum:'monthMaxNum'},semiCreditCard:{accCount:'accCount',monthNum:'monthNum',maxAmt:'maxAmt',monthMaxNum:'monthMaxNum'}}},sumCreditAndLiabiInfo:{sumNonRevCreditAccInfo:{orgNum:'orgNum',accNum:'accNum',maxAmt:'maxAmt',balance:'balance',avgAmt:'avgAmt'},sumUnderRevLimitAccInfo:{orgNum:'orgNum',accNum:'accNum',maxAmt:'maxAmt',balance:'balance',avgAmt:'avgAmt'},sumRevCreditAccInfo:{orgNum:'orgNum',accNum:'accNum',maxAmt:'maxAmt',balance:'balance',avgAmt:'avgAmt'},sumCredCardAccInfo:{orgNum:'orgNum',accNum:'accNum',maxAmt:'maxAmt',usedAmt:'usedAmt',avgAmt:'avgAmt'},sumSemiCreditCardAccInfo:{orgNum:'orgNum',accNum:'accNum',maxAmt:'maxAmt',usedAmt:'usedAmt',avgAmt:'avgAmt'},sumRepayResponsInfo:{personal:{guarLiability:{accNum:'accNum',guarAmt:'guarAmt',balance:'balance'},otherRepayRespon:{accNum:'accNum',repymentAmt:'repymentAmt',balance:'balance'}},enterprise:{guarLiability:{accNum:'accNum',guarAmt:'guarAmt',balance:'balance'},otherRepayRespon:{accNum:'accNum',repymentAmt:'repymentAmt',balance:'balance'}}}},publicInfoTips:{sumPublicInfo:{taxArrearsInfo:{num:'num',amt:'amt'},civilJudgInfo:{num:'num',amt:'amt'},enforcementInfo:{num:'num',amt:'amt'},AdminisPenaltyInfo:{num:'num',amt:'amt'}}},queryTips:{lastQueryDate:'lastQueryDate',lastOrgCode:'lastOrgCode',lastReason:'lastReason'}},credTranDetailInfo:{recoveredInfo:{disposalAssets:[{org:'org1',busType:'busType1',loanAmt:'loanAmt1',repaymentStatus:'repaymentStatus1'},{org:'org2',busType:'busType2',loanAmt:'loanAmt2',repaymentStatus:'repaymentStatus2'}],compensatoryDebt:[{org:'org3',busType:'busType3',loanAmt:'loanAmt3',repaymentStatus:'repaymentStatus3'},{org:'org4',busType:'busType4',loanAmt:'loanAmt4',repaymentStatus:'repaymentStatus4'}]},relRepaymentLiabInfo:{perLoansRepayObli:[{org:'org1',busType:'busType1',issuanceDate:'issuanceDate1',dueDate:'dueDate1',dutyType:'dutyType1',dutyAmt:'dutyAmt1',currency:'currency1',guarContractCode:'guarContractCode1',updateDate:'updateDate1',balance:'balance1',fiveClass:'fiveClass1',repaymentStatus:'repaymentStatus1'},{org:'org2',busType:'busType2',issuanceDate:'issuanceDate2',dueDate:'dueDate2',dutyType:'dutyType2',dutyAmt:'dutyAmt2',currency:'currency2',guarContractCode:'guarContractCode2',updateDate:'updateDate2',balance:'balance2',fiveClass:'fiveClass2',repaymentStatus:'repaymentStatus2'}],corLoansRepayObli:[{org:'org1',busType:'busType1',issuanceDate:'issuanceDate1',dueDate:'dueDate1',dutyType:'dutyType1',dutyAmt:'dutyAmt1',currency:'currency1',guarContractCode:'guarContractCode1',updateDate:'updateDate1',balance:'balance1',fiveClass:'fiveClass1',dueMonthNum:'dueMonthNum1'},{org:'org2',busType:'busType2',issuanceDate:'issuanceDate2',dueDate:'dueDate2',dutyType:'dutyType2',dutyAmt:'dutyAmt2',currency:'currency2',guarContractCode:'guarContractCode2',updateDate:'updateDate2',balance:'balance2',fiveClass:'fiveClass2',dueMonthNum:'dueMonthNum2'}]}},publicInfoDetails:{taxArrearsRecord:[{taxAuthority:'taxAuthority1',taxAmt:'taxAmt1',taxDate:'taxDate1'},{taxAuthority:'taxAuthority2',taxAmt:'taxAmt2',taxDate:'taxDate2'}],civilJudgmentRecord:[{initiateCourt:'initiateCourt',cause:'cause',initiateDate:'initiateDate',settlementType:'settlementType',mediationResult:'mediationResult',effectiveDate:'effectiveDate',actionObject:'actionObject',objectAmt:'objectAmt'},{initiateCourt:'initiateCourt1',cause:'cause1',initiateDate:'initiateDate1',settlementType:'settlementType1',mediationResult:'mediationResult1',effectiveDate:'effectiveDate1',actionObject:'actionObject1',objectAmt:'objectAmt1'}],enforcementRecord:[{executionCourt:'executionCourt',executionCause:'executionCause',initiateDate:'initiateDate',settlementDate:'settlementDate',Case_Status:'Case_Status',applyExecution:'applyExecution',executionWorth:'executionWorth',executionSubject:'executionSubject',executionSubjectAmt:'executionSubjectAmt',settlementType:'settlementType'},{executionCourt:'executionCourt2',executionCause:'executionCause2',initiateDate:'initiateDate2',settlementDate:'settlementDate2',Case_Status:'Case_Status2',applyExecution:'applyExecution2',executionWorth:'executionWorth2',executionSubject:'executionSubject2',executionSubjectAmt:'executionSubjectAmt2',settlementType:'settlementType2'}],adminisPenaltyRecord:[{org:'org',penaltyContent:'penaltyContent',penaltyAmt:'penaltyAmt',effectiveDate:'effectiveDate',expirationDate:'expirationDate',reconsiderationResult:'reconsiderationResult'},{org:'org1',penaltyContent:'penaltyContent1',penaltyAmt:'penaltyAmt1',effectiveDate:'effectiveDate1',expirationDate:'expirationDate1',reconsiderationResult:'reconsiderationResult1'}],housProviRecord:[{paymentCompany:'paymentCompany',paymentPlace:'paymentPlace',paymentDate:'paymentDate',beginPayMonth:'beginPayMonth',payToMonth:'payToMonth',paymentStatus:'paymentStatus',paymentAmt:'paymentAmt',personPercent:'personPercent',companyPercent:'companyPercent',updateDate:'updateDate'},{paymentCompany:'paymentCompany2',paymentPlace:'paymentPlace2',paymentDate:'paymentDate2',beginPayMonth:'beginPayMonth2',payToMonth:'payToMonth2',paymentStatus:'paymentStatus2',paymentAmt:'paymentAmt2',personPercent:'personPercent2',companyPercent:'companyPercent2',updateDate:'updateDate2'}],subsiAllowancesRecord:[{personType:'personType',location:'location',workCompany:'workCompany',familyIncome:'familyIncome',applyDate:'applyDate',approvalDate:'approvalDate',updateDate:'updateDate'},{personType:'personType2',location:'location2',workCompany:'workCompany2',familyIncome:'familyIncome2',applyDate:'applyDate2',approvalDate:'approvalDate2',updateDate:'updateDate2'}],profesQualificRecord:[{qualifyName:'qualifyName',grade:'grade',getDate:'getDate',dueDate:'dueDate',revocationDate:'revocationDate',authority:'authority',institutionLocated:'institutionLocated'},{qualifyName:'qualifyName1',grade:'grade1',getDate:'getDate1',dueDate:'dueDate1',revocationDate:'revocationDate1',authority:'authority1',institutionLocated:'institutionLocated1'}]}}";
//		responseJson = "{requestId:'requestId',errorCode:'errorCode',errorMsg:'errorMsg',genInfo:{idenInfo:{name:'name',idType:'idType',idNumber:'idNumber',birthday:'birthday',spouseStatus:'spouseStatus',education:'education',qualification:'qualification',workStatus:'workStatus',nationality:'nationality',email:'email',postalAddress:'postalAddress',permanentAddress:'permanentAddress',phoneList:[{phone:'phone1',updateDate:'updateDate1'},{phone:'phone2',updateDate:'updateDate2'}]},spouseInfo:{spouseName:'spouseName',idType:'idType',idNumber:'idNumber',workCompany:'workCompany',phone:'phone'},resInfoList:[{address:'address1',phone:'phone1',situation:'situation1',updateDate:'updateDate1'},{address:'address2',phone:'phone2',situation:'situation2',updateDate:'updateDate2'}],careerInfoList:[{company:'company1',industry:'industry1',address:'address1',phone:'phone1'},{company:'company2',industry:'industry2',address:'address2',phone:'phone2'}]},infoSum:{digiInter:{score:'score',position:'position',factor:'factor'},tranInfoTips:{loan:{perHousLoan:{accCount:'accCount',firstMonth:'firstMonth'},comHouseLoan:{accCount:'accCount',firstMonth:'firstMonth'},otherLoan:{accCount:'accCount',firstMonth:'firstMonth'}},creditCard:{credCard:{accCount:'accCount',firstMonth:'firstMonth'},semiCreditCard:{accCount:'accCount',firstMonth:'firstMonth'}},other:{accCount:'accCount',firstMonth:'firstMonth'},sumAcc:'sumAcc',mininumMonth:'mininumMonth'},creditTransaDefaultInfo:{sumRecoverInfo:{assetDisposal:{accCount:'accCount',balance:'balance'},advances:{accCount:'accCount',balance:'balance'}},sumBadDebtInfo:{accCount:'accCount',balance:'balance'},sumOverdueInfo:{nonRevCredit:{accCount:'accCount',monthNum:'monthNum',maxAmt:'maxAmt',monthMaxNum:'monthMaxNum'},underRevLimit:{accCount:'accCount',monthNum:'monthNum',maxAmt:'maxAmt',monthMaxNum:'monthMaxNum'},revCredit:{accCount:'accCount',monthNum:'monthNum',maxAmt:'maxAmt',monthMaxNum:'monthMaxNum'},credCard:{accCount:'accCount',monthNum:'monthNum',maxAmt:'maxAmt',monthMaxNum:'monthMaxNum'},semiCreditCard:{accCount:'accCount',monthNum:'monthNum',maxAmt:'maxAmt',monthMaxNum:'monthMaxNum'}}},sumCreditAndLiabiInfo:{sumNonRevCreditAccInfo:{orgNum:'orgNum',accNum:'accNum',maxAmt:'maxAmt',balance:'balance',avgAmt:'avgAmt'},sumUnderRevLimitAccInfo:{orgNum:'orgNum',accNum:'accNum',maxAmt:'maxAmt',balance:'balance',avgAmt:'avgAmt'},sumRevCreditAccInfo:{orgNum:'orgNum',accNum:'accNum',maxAmt:'maxAmt',balance:'balance',avgAmt:'avgAmt'},sumCredCardAccInfo:{orgNum:'orgNum',accNum:'accNum',maxAmt:'maxAmt',usedAmt:'usedAmt',avgAmt:'avgAmt'},sumSemiCreditCardAccInfo:{orgNum:'orgNum',accNum:'accNum',maxAmt:'maxAmt',usedAmt:'usedAmt',avgAmt:'avgAmt'},sumRepayResponsInfo:{personal:{guarLiability:{accNum:'accNum',guarAmt:'guarAmt',balance:'balance'},otherRepayRespon:{accNum:'accNum',repymentAmt:'repymentAmt',balance:'balance'}},enterprise:{guarLiability:{accNum:'accNum',guarAmt:'guarAmt',balance:'balance'},otherRepayRespon:{accNum:'accNum',repymentAmt:'repymentAmt',balance:'balance'}}}},publicInfoTips:{sumPublicInfo:{taxArrearsInfo:{num:'num',amt:'amt'},civilJudgInfo:{num:'num',amt:'amt'},enforcementInfo:{num:'num',amt:'amt'},AdminisPenaltyInfo:{num:'num',amt:'amt'}}},queryTips:{lastQueryDate:'lastQueryDate',lastOrgCode:'lastOrgCode',lastReason:'lastReason'}},credTranDetailInfo:{recoveredInfo:{disposalAssets:[{org:'org1',busType:'busType1',loanAmt:'loanAmt1',repaymentStatus:'repaymentStatus1'},{org:'org2',busType:'busType2',loanAmt:'loanAmt2',repaymentStatus:'repaymentStatus2'}],compensatoryDebt:[{org:'org3',busType:'busType3',loanAmt:'loanAmt3',repaymentStatus:'repaymentStatus3'},{org:'org4',busType:'busType4',loanAmt:'loanAmt4',repaymentStatus:'repaymentStatus4'}]},relRepaymentLiabInfo:{perLoansRepayObli:[{org:'org1',busType:'busType1',issuanceDate:'issuanceDate1',dueDate:'dueDate1',dutyType:'dutyType1',dutyAmt:'dutyAmt1',currency:'currency1',guarContractCode:'guarContractCode1',updateDate:'updateDate1',balance:'balance1',fiveClass:'fiveClass1',repaymentStatus:'repaymentStatus1'},{org:'org2',busType:'busType2',issuanceDate:'issuanceDate2',dueDate:'dueDate2',dutyType:'dutyType2',dutyAmt:'dutyAmt2',currency:'currency2',guarContractCode:'guarContractCode2',updateDate:'updateDate2',balance:'balance2',fiveClass:'fiveClass2',repaymentStatus:'repaymentStatus2'}],corLoansRepayObli:[{org:'org1',busType:'busType1',issuanceDate:'issuanceDate1',dueDate:'dueDate1',dutyType:'dutyType1',dutyAmt:'dutyAmt1',currency:'currency1',guarContractCode:'guarContractCode1',updateDate:'updateDate1',balance:'balance1',fiveClass:'fiveClass1',dueMonthNum:'dueMonthNum1'},{org:'org2',busType:'busType2',issuanceDate:'issuanceDate2',dueDate:'dueDate2',dutyType:'dutyType2',dutyAmt:'dutyAmt2',currency:'currency2',guarContractCode:'guarContractCode2',updateDate:'updateDate2',balance:'balance2',fiveClass:'fiveClass2',dueMonthNum:'dueMonthNum2'}]}},publicInfoDetails:{taxArrearsRecord:[{taxAuthority:'taxAuthority1',taxAmt:'taxAmt1',taxDate:'taxDate1'},{taxAuthority:'taxAuthority2',taxAmt:'taxAmt2',taxDate:'taxDate2'}],civilJudgmentRecord:[{initiateCourt:'initiateCourt',cause:'cause',initiateDate:'initiateDate',settlementType:'settlementType',mediationResult:'mediationResult',effectiveDate:'effectiveDate',actionObject:'actionObject',objectAmt:'objectAmt'},{initiateCourt:'initiateCourt1',cause:'cause1',initiateDate:'initiateDate1',settlementType:'settlementType1',mediationResult:'mediationResult1',effectiveDate:'effectiveDate1',actionObject:'actionObject1',objectAmt:'objectAmt1'}],enforcementRecord:[{executionCourt:'executionCourt',executionCause:'executionCause',initiateDate:'initiateDate',settlementDate:'settlementDate',Case_Status:'Case_Status',applyExecution:'applyExecution',executionWorth:'executionWorth',executionSubject:'executionSubject',executionSubjectAmt:'executionSubjectAmt',settlementType:'settlementType'},{executionCourt:'executionCourt2',executionCause:'executionCause2',initiateDate:'initiateDate2',settlementDate:'settlementDate2',Case_Status:'Case_Status2',applyExecution:'applyExecution2',executionWorth:'executionWorth2',executionSubject:'executionSubject2',executionSubjectAmt:'executionSubjectAmt2',settlementType:'settlementType2'}],adminisPenaltyRecord:[{org:'org',penaltyContent:'penaltyContent',penaltyAmt:'penaltyAmt',effectiveDate:'effectiveDate',expirationDate:'expirationDate',reconsiderationResult:'reconsiderationResult'},{org:'org1',penaltyContent:'penaltyContent1',penaltyAmt:'penaltyAmt1',effectiveDate:'effectiveDate1',expirationDate:'expirationDate1',reconsiderationResult:'reconsiderationResult1'}],housProviRecord:[{paymentCompany:'paymentCompany',paymentPlace:'paymentPlace',paymentDate:'paymentDate',beginPayMonth:'beginPayMonth',payToMonth:'payToMonth',paymentStatus:'paymentStatus',paymentAmt:'paymentAmt',personPercent:'personPercent',companyPercent:'companyPercent',updateDate:'updateDate'},{paymentCompany:'paymentCompany2',paymentPlace:'paymentPlace2',paymentDate:'paymentDate2',beginPayMonth:'beginPayMonth2',payToMonth:'payToMonth2',paymentStatus:'paymentStatus2',paymentAmt:'paymentAmt2',personPercent:'personPercent2',companyPercent:'companyPercent2',updateDate:'updateDate2'}],subsiAllowancesRecord:[{personType:'personType',location:'location',workCompany:'workCompany',familyIncome:'familyIncome',applyDate:'applyDate',approvalDate:'approvalDate',updateDate:'updateDate'},{personType:'personType2',location:'location2',workCompany:'workCompany2',familyIncome:'familyIncome2',applyDate:'applyDate2',approvalDate:'approvalDate2',updateDate:'updateDate2'}],profesQualificRecord:[{qualifyName:'qualifyName',grade:'grade',getDate:'getDate',dueDate:'dueDate',revocationDate:'revocationDate',authority:'authority',institutionLocated:'institutionLocated'},{qualifyName:'qualifyName1',grade:'grade1',getDate:'getDate1',dueDate:'dueDate1',revocationDate:'revocationDate1',authority:'authority1',institutionLocated:'institutionLocated1'}],AdminiRewardRecord:[{awardOrg:'awardOrg',awardContent:'awardContent',effectiveDate:'effectiveDate',expirationDate:'expirationDate'},{awardOrg:'awardOrg2',awardContent:'awardContent2',effectiveDate:'effectiveDate2',expirationDate:'expirationDate2'}]}}";
		responseJson = this.queryDetailFromWS(requestId, code);
//		responseJson = "{\"requestId\":\"zhangy1616473489657\",\"errorCode\":\"CBIS0001\",\"errorMsg\":\"\",\"genInfo\":{\"idenInfo\":{\"name\":\"许仙\",\"idType\":\"身份证\",\"idNumber\":\"445224198905071239\",\"birthday\":\"1989/5/7 0:00:00\",\"spouseStatus\":\"已婚\",\"education\":\"高中\",\"qualification\":\"\",\"workStatus\":\"在职\",\"nationality\":\"中国\",\"email\":\"\",\"postalAddress\":\"广东深圳深圳罗湖区东门耀华楼第一单元4楼404房\",\"permanentAddress\":\"广东省揭阳市惠来县神泉镇金东管理区北畔七巷15号\",\"phoneList\":[{\"phone\":\"13662200077\",\"updateDate\":\"2019/6/17 0:00:00\"}]},\"spouseInfo\":{\"spouseName\":\"\",\"idType\":\"\",\"idNumber\":\"\",\"workCompany\":\"\",\"phone\":\"\"},\"resInfoList\":[{\"address\":\"广东深圳深圳罗湖区东门耀华楼第一单元4楼404房\",\"phone\":\"\",\"situation\":\"其他\",\"updateDate\":\"2019/6/17 0:00:00\"},{\"address\":\"广东省深圳市罗湖区东门耀华楼一单元４楼４０４房\",\"phone\":\"\",\"situation\":\"自置\",\"updateDate\":\"2019/6/5 0:00:00\"},{\"address\":\"广东省深圳市罗湖区东门街道耀华楼1单元404房\",\"phone\":\"\",\"situation\":\"租房\",\"updateDate\":\"2019/4/26 0:00:00\"},{\"address\":\"广东省揭阳市惠来县神泉镇金东管理区北\",\"phone\":\"075582249362\",\"situation\":\"租房\",\"updateDate\":\"2019/1/22 0:00:00\"},{\"address\":\"广东省深圳市罗湖区新白马商场二楼2020深圳市罗湖区欣儿服装商行\",\"phone\":\"\",\"situation\":\"\",\"updateDate\":\"2018/12/13 0:00:00\"}],\"careerInfoList\":[{\"company\":\"深圳市欣兒服饰\",\"industry\":\"批发和零售业\",\"address\":\"广东深圳罗湖区东门立新路白马2楼2020档\",\"phone\":\"89963128\"},{\"company\":\"深圳市罗湖区欣儿潮流服装店\",\"industry\":\"\",\"address\":\"广东省深圳市罗湖区东门街道白马批发城2020号\",\"phone\":\"\"},{\"company\":\"欣兒时装批发\",\"industry\":\"\",\"address\":\"广东省深圳市罗湖区主新路新白马服装批发市场二楼2020档\",\"phone\":\"\"},{\"company\":\"深圳市罗湖区欣儿服装商行\",\"industry\":\"\",\"address\":\"\",\"phone\":\"\"},{\"company\":\"欣儿服装店\",\"industry\":\"批发和零售业\",\"address\":\"广东省深圳市广东省深圳市罗湖区东门街道立新白马服装批发城2\",\"phone\":\"\"}]},\"infoSum\":{\"digiInter\":{\"score\":\"764\",\"position\":\"70%\",\"factor\":\"当前信用卡额度使用率相对较高\"},\"tranInfoTips\":{\"loan\":{\"perHousLoan\":{\"accCount\":\"\",\"firstMonth\":\"\"},\"comHouseLoan\":{\"accCount\":\"\",\"firstMonth\":\"\"},\"otherLoan\":{\"accCount\":\"\",\"firstMonth\":\"\"}},\"creditCard\":{\"credCard\":{\"accCount\":\"19\",\"firstMonth\":\"2016.07\"},\"semiCreditCard\":{\"accCount\":\"\",\"firstMonth\":\"\"}},\"other\":{\"accCount\":\"1\",\"firstMonth\":\"2017.01\"},\"sumAcc\":\"20\",\"mininumMonth\":\"2016.07\"},\"creditTransaDefaultInfo\":{\"sumBadDebtInfo\":{\"accCount\":\"\",\"balance\":\"\"},\"sumOverdueInfo\":{\"nonRevCredit\":{\"accCount\":\"\",\"monthNum\":\"\",\"maxAmt\":\"\",\"monthMaxNum\":\"\"},\"underRevLimit\":{\"accCount\":\"\",\"monthNum\":\"\",\"maxAmt\":\"\",\"monthMaxNum\":\"\"},\"revCredit\":{\"accCount\":\"\",\"monthNum\":\"\",\"maxAmt\":\"\",\"monthMaxNum\":\"\"},\"credCard\":{\"accCount\":\"\",\"monthNum\":\"\",\"maxAmt\":\"\",\"monthMaxNum\":\"\"},\"semiCreditCard\":{\"accCount\":\"\",\"monthNum\":\"\",\"maxAmt\":\"\",\"monthMaxNum\":\"\"}}},\"sumCreditAndLiabiInfo\":{\"sumNonRevCreditAccInfo\":{\"orgNum\":\"\",\"accNum\":\"\",\"maxAmt\":\"\",\"balance\":\"\",\"avgAmt\":\"\"},\"sumUnderRevLimitAccInfo\":{\"orgNum\":\"\",\"accNum\":\"\",\"maxAmt\":\"\",\"balance\":\"\",\"avgAmt\":\"\"},\"sumRevCreditAccInfo\":{\"orgNum\":\"\",\"accNum\":\"\",\"maxAmt\":\"\",\"balance\":\"\",\"avgAmt\":\"\"},\"sumCredCardAccInfo\":{\"orgNum\":\"7\",\"accNum\":\"7\",\"maxAmt\":\"108000\",\"usedAmt\":\"80129\",\"avgAmt\":\"50265\"},\"sumSemiCreditCardAccInfo\":{\"orgNum\":\"\",\"accNum\":\"\",\"maxAmt\":\"\",\"usedAmt\":\"\",\"avgAmt\":\"\"}},\"queryTips\":{\"lastQueryDate\":\"2019/11/17 0:00:00\",\"lastOrgCode\":\"商业银行\\\"CZ\\\"\",\"lastReason\":\"贷款审批\"}},\"credTranDetailInfo\":{},\"publicInfoDetails\":{}}";
		logger.info("wusj---actDetailQuery--responseJson=" + responseJson);
		this.parseDetailReport(responseJson);

		return success();
	}

	private String queryListFromWS(String requestId, String idType, String idNumber){
		logger.info("wusj---queryListFromWS--URL=" + PBC_WEBSERVICE_URL+",idType=" + idType + ",idNumber=" + idNumber);
		String result = "";
		try {
			Service service = new Service();
			Call call = (Call) service.createCall();
			call.setUseSOAPAction(true);
			call.setTargetEndpointAddress(PBC_WEBSERVICE_URL);
			call.setSOAPActionURI("http://tempuri.org/QueryPersonalPBOCList");
			call.setOperationName(new QName("http://tempuri.org/", "QueryPersonalPBOCList"));// 调用的方法名
			call.addParameter(new QName("http://tempuri.org/", "requestId"), XMLType.XSD_STRING, ParameterMode.IN);//参数名//XSD_STRING:String类型//.IN入参
			call.addParameter(new QName("http://tempuri.org/", "idType"), XMLType.XSD_STRING, ParameterMode.IN);//参数名//XSD_STRING:String类型//.IN入参
			call.addParameter(new QName("http://tempuri.org/", "idNumber"), XMLType.XSD_STRING, ParameterMode.IN);//参数名//XSD_STRING:String类型//.IN入参
			call.setReturnType(XMLType.XSD_STRING); 	// 返回值类型：String
			result = (String) call.invoke(new Object[] {requestId,idType,idNumber});// 远程调用
		} catch (Exception e) {
			result = "{'requestId':'111','errorCode':'01','errorMsg':'success',list:[{'idType':'idType','code':'test1','idNumber':'idNumber','pkId':'pkId','searchDate':'searchDate','searchReason':'searchReason'},{'idType':'2','code':'test2','idNumber':'02','pkId':'02','searchDate':'02','searchReason':'02'}]}";
			e.printStackTrace();
			logger.info("wusj---queryListFromWS--error=" + e.getMessage());
		}

		return result;
	}

	private String queryDetailFromWS(String requestId, String code){
		String result = "";
		try {
			Service service = new Service();
			Call call = (Call) service.createCall();
			call.setUseSOAPAction(true);
			call.setTargetEndpointAddress(PBC_WEBSERVICE_URL);
			call.setSOAPActionURI("http://tempuri.org/QueryPersonalPBOCDetail");
			call.setOperationName(new QName("http://tempuri.org/", "QueryPersonalPBOCDetail"));// 调用的方法名
			call.addParameter(new QName("http://tempuri.org/", "requestId"), XMLType.XSD_STRING, ParameterMode.IN);
			call.addParameter(new QName("http://tempuri.org/", "code"), XMLType.XSD_STRING, ParameterMode.IN);//参数名//XSD_STRING:String类型//.IN入参
			call.setReturnType(XMLType.XSD_STRING); 	// 返回值类型：String
			result = (String) call.invoke(new Object[] {requestId,code});// 远程调用
		} catch (Exception e) {
			logger.info("wusj---queryDetailFromWS--error=" + e.getMessage());
			e.printStackTrace();
			result = "{requestId:'requestId',errorCode:'errorCode',errorMsg:'errorMsg',genInfo:{idenInfo:{name:'name',idType:'idType',idNumber:'idNumber',birthday:'birthday',spouseStatus:'spouseStatus',education:'education',qualification:'qualification',workStatus:'workStatus',nationality:'nationality',email:'email',postalAddress:'postalAddress',permanentAddress:'permanentAddress',phoneList:[{phone:'phone1',updateDate:'updateDate1'},{phone:'phone2',updateDate:'updateDate2'}]},spouseInfo:{spouseName:'spouseName',idType:'idType',idNumber:'idNumber',workCompany:'workCompany',phone:'phone'},resInfoList:[{address:'address1',phone:'phone1',situation:'situation1',updateDate:'updateDate1'},{address:'address2',phone:'phone2',situation:'situation2',updateDate:'updateDate2'}],careerInfoList:[{company:'company1',industry:'industry1',address:'address1',phone:'phone1'},{company:'company2',industry:'industry2',address:'address2',phone:'phone2'}]},infoSum:{digiInter:{score:'score',position:'position',factor:'factor'},tranInfoTips:{loan:{perHousLoan:{accCount:'accCount',firstMonth:'firstMonth'},comHouseLoan:{accCount:'accCount',firstMonth:'firstMonth'},otherLoan:{accCount:'accCount',firstMonth:'firstMonth'}},creditCard:{credCard:{accCount:'accCount',firstMonth:'firstMonth'},semiCreditCard:{accCount:'accCount',firstMonth:'firstMonth'}},other:{accCount:'accCount',firstMonth:'firstMonth'},sumAcc:'sumAcc',mininumMonth:'mininumMonth'},creditTransaDefaultInfo:{sumRecoverInfo:{assetDisposal:{accCount:'accCount',balance:'balance'},advances:{accCount:'accCount',balance:'balance'}},sumBadDebtInfo:{accCount:'accCount',balance:'balance'},sumOverdueInfo:{nonRevCredit:{accCount:'accCount',monthNum:'monthNum',maxAmt:'maxAmt',monthMaxNum:'monthMaxNum'},underRevLimit:{accCount:'accCount',monthNum:'monthNum',maxAmt:'maxAmt',monthMaxNum:'monthMaxNum'},revCredit:{accCount:'accCount',monthNum:'monthNum',maxAmt:'maxAmt',monthMaxNum:'monthMaxNum'},credCard:{accCount:'accCount',monthNum:'monthNum',maxAmt:'maxAmt',monthMaxNum:'monthMaxNum'},semiCreditCard:{accCount:'accCount',monthNum:'monthNum',maxAmt:'maxAmt',monthMaxNum:'monthMaxNum'}}},sumCreditAndLiabiInfo:{sumNonRevCreditAccInfo:{orgNum:'orgNum',accNum:'accNum',maxAmt:'maxAmt',balance:'balance',avgAmt:'avgAmt'},sumUnderRevLimitAccInfo:{orgNum:'orgNum',accNum:'accNum',maxAmt:'maxAmt',balance:'balance',avgAmt:'avgAmt'},sumRevCreditAccInfo:{orgNum:'orgNum',accNum:'accNum',maxAmt:'maxAmt',balance:'balance',avgAmt:'avgAmt'},sumCredCardAccInfo:{orgNum:'orgNum',accNum:'accNum',maxAmt:'maxAmt',usedAmt:'usedAmt',avgAmt:'avgAmt'},sumSemiCreditCardAccInfo:{orgNum:'orgNum',accNum:'accNum',maxAmt:'maxAmt',usedAmt:'usedAmt',avgAmt:'avgAmt'},sumRepayResponsInfo:{personal:{guarLiability:{accNum:'accNum',guarAmt:'guarAmt',balance:'balance'},otherRepayRespon:{accNum:'accNum',repymentAmt:'repymentAmt',balance:'balance'}},enterprise:{guarLiability:{accNum:'accNum',guarAmt:'guarAmt',balance:'balance'},otherRepayRespon:{accNum:'accNum',repymentAmt:'repymentAmt',balance:'balance'}}}},publicInfoTips:{sumPublicInfo:{taxArrearsInfo:{num:'num',amt:'amt'},civilJudgInfo:{num:'num',amt:'amt'},enforcementInfo:{num:'num',amt:'amt'},AdminisPenaltyInfo:{num:'num',amt:'amt'}}},queryTips:{lastQueryDate:'lastQueryDate',lastOrgCode:'lastOrgCode',lastReason:'lastReason'}},credTranDetailInfo:{recoveredInfo:{disposalAssets:[{org:'org1',busType:'busType1',loanAmt:'loanAmt1',repaymentStatus:'repaymentStatus1'},{org:'org2',busType:'busType2',loanAmt:'loanAmt2',repaymentStatus:'repaymentStatus2'}],compensatoryDebt:[{org:'org3',busType:'busType3',loanAmt:'loanAmt3',repaymentStatus:'repaymentStatus3'},{org:'org4',busType:'busType4',loanAmt:'loanAmt4',repaymentStatus:'repaymentStatus4'}]},relRepaymentLiabInfo:{perLoansRepayObli:[{org:'org1',busType:'busType1',issuanceDate:'issuanceDate1',dueDate:'dueDate1',dutyType:'dutyType1',dutyAmt:'dutyAmt1',currency:'currency1',guarContractCode:'guarContractCode1',updateDate:'updateDate1',balance:'balance1',fiveClass:'fiveClass1',repaymentStatus:'repaymentStatus1'},{org:'org2',busType:'busType2',issuanceDate:'issuanceDate2',dueDate:'dueDate2',dutyType:'dutyType2',dutyAmt:'dutyAmt2',currency:'currency2',guarContractCode:'guarContractCode2',updateDate:'updateDate2',balance:'balance2',fiveClass:'fiveClass2',repaymentStatus:'repaymentStatus2'}],corLoansRepayObli:[{org:'org1',busType:'busType1',issuanceDate:'issuanceDate1',dueDate:'dueDate1',dutyType:'dutyType1',dutyAmt:'dutyAmt1',currency:'currency1',guarContractCode:'guarContractCode1',updateDate:'updateDate1',balance:'balance1',fiveClass:'fiveClass1',dueMonthNum:'dueMonthNum1'},{org:'org2',busType:'busType2',issuanceDate:'issuanceDate2',dueDate:'dueDate2',dutyType:'dutyType2',dutyAmt:'dutyAmt2',currency:'currency2',guarContractCode:'guarContractCode2',updateDate:'updateDate2',balance:'balance2',fiveClass:'fiveClass2',dueMonthNum:'dueMonthNum2'}]}},publicInfoDetails:{taxArrearsRecord:[{taxAuthority:'taxAuthority1',taxAmt:'taxAmt1',taxDate:'taxDate1'},{taxAuthority:'taxAuthority2',taxAmt:'taxAmt2',taxDate:'taxDate2'}],civilJudgmentRecord:[{initiateCourt:'initiateCourt',cause:'cause',initiateDate:'initiateDate',settlementType:'settlementType',mediationResult:'mediationResult',effectiveDate:'effectiveDate',actionObject:'actionObject',objectAmt:'objectAmt'},{initiateCourt:'initiateCourt1',cause:'cause1',initiateDate:'initiateDate1',settlementType:'settlementType1',mediationResult:'mediationResult1',effectiveDate:'effectiveDate1',actionObject:'actionObject1',objectAmt:'objectAmt1'}],enforcementRecord:[{executionCourt:'executionCourt',executionCause:'executionCause',initiateDate:'initiateDate',settlementDate:'settlementDate',Case_Status:'Case_Status',applyExecution:'applyExecution',executionWorth:'executionWorth',executionSubject:'executionSubject',executionSubjectAmt:'executionSubjectAmt',settlementType:'settlementType'},{executionCourt:'executionCourt2',executionCause:'executionCause2',initiateDate:'initiateDate2',settlementDate:'settlementDate2',Case_Status:'Case_Status2',applyExecution:'applyExecution2',executionWorth:'executionWorth2',executionSubject:'executionSubject2',executionSubjectAmt:'executionSubjectAmt2',settlementType:'settlementType2'}],adminisPenaltyRecord:[{org:'org',penaltyContent:'penaltyContent',penaltyAmt:'penaltyAmt',effectiveDate:'effectiveDate',expirationDate:'expirationDate',reconsiderationResult:'reconsiderationResult'},{org:'org1',penaltyContent:'penaltyContent1',penaltyAmt:'penaltyAmt1',effectiveDate:'effectiveDate1',expirationDate:'expirationDate1',reconsiderationResult:'reconsiderationResult1'}],housProviRecord:[{paymentCompany:'paymentCompany',paymentPlace:'paymentPlace',paymentDate:'paymentDate',beginPayMonth:'beginPayMonth',payToMonth:'payToMonth',paymentStatus:'paymentStatus',paymentAmt:'paymentAmt',personPercent:'personPercent',companyPercent:'companyPercent',updateDate:'updateDate'},{paymentCompany:'paymentCompany2',paymentPlace:'paymentPlace2',paymentDate:'paymentDate2',beginPayMonth:'beginPayMonth2',payToMonth:'payToMonth2',paymentStatus:'paymentStatus2',paymentAmt:'paymentAmt2',personPercent:'personPercent2',companyPercent:'companyPercent2',updateDate:'updateDate2'}],subsiAllowancesRecord:[{personType:'personType',location:'location',workCompany:'workCompany',familyIncome:'familyIncome',applyDate:'applyDate',approvalDate:'approvalDate',updateDate:'updateDate'},{personType:'personType2',location:'location2',workCompany:'workCompany2',familyIncome:'familyIncome2',applyDate:'applyDate2',approvalDate:'approvalDate2',updateDate:'updateDate2'}],profesQualificRecord:[{qualifyName:'qualifyName',grade:'grade',getDate:'getDate',dueDate:'dueDate',revocationDate:'revocationDate',authority:'authority',institutionLocated:'institutionLocated'},{qualifyName:'qualifyName1',grade:'grade1',getDate:'getDate1',dueDate:'dueDate1',revocationDate:'revocationDate1',authority:'authority1',institutionLocated:'institutionLocated1'}],AdminiRewardRecord:[{awardOrg:'awardOrg',awardContent:'awardContent',effectiveDate:'effectiveDate',expirationDate:'expirationDate'},{awardOrg:'awardOrg2',awardContent:'awardContent2',effectiveDate:'effectiveDate2',expirationDate:'expirationDate2'}]}}";
		}

		return result;
	}

	private void parseDetailReport(String responseJson){
		try {
			JSONObject returnObj = new JSONObject(responseJson);
			BasicInfo basicInfo = new BasicInfo();
			InfoSumm infoSumm = new InfoSumm();
			CreditInfo creditInfo = new CreditInfo();
			PublicInfo publicInfo = new PublicInfo();
			//封装“个人基本信息”
			if(returnObj.has("genInfo")){
				JSONObject genInfoObj = returnObj.getJSONObject("genInfo");
				//身份信息
				if(genInfoObj.has("idenInfo")){
					JSONObject idenInfoObj = genInfoObj.getJSONObject("idenInfo");
					basicInfo.setCustName(idenInfoObj.getString("name"));
					basicInfo.setIdType(idenInfoObj.getString("idType"));
					basicInfo.setIdNumber(idenInfoObj.getString("idNumber"));
					basicInfo.setBirthday(idenInfoObj.getString("birthday"));
					basicInfo.setSpouseStatus(idenInfoObj.getString("spouseStatus"));
					basicInfo.setEducation(idenInfoObj.getString("education"));
					basicInfo.setQualification(idenInfoObj.getString("qualification"));
					basicInfo.setWorkStatus(idenInfoObj.getString("workStatus"));
					basicInfo.setNationality(idenInfoObj.getString("nationality"));
					basicInfo.setEmail(idenInfoObj.getString("email"));
					basicInfo.setContactAddress(idenInfoObj.getString("postalAddress"));
					basicInfo.setHukouAddress(idenInfoObj.getString("permanentAddress"));
					if(idenInfoObj.has("phoneList")){
						Map phoneMap = new HashMap();
						JSONArray phoneListObj = idenInfoObj.getJSONArray("phoneList");
						for(int i = 0;i<phoneListObj.length();i++){
							phoneMap.put(phoneListObj.getJSONObject(i).getString("phone"), phoneListObj.getJSONObject(i).getString("updateDate"));
						}
						basicInfo.setPhoneMap(phoneMap);
					}
				}
				//配偶信息
				if(genInfoObj.has("spouseInfo")){
					JSONObject spouseInfoObj = genInfoObj.getJSONObject("spouseInfo");
					basicInfo.setSpouseName(spouseInfoObj.getString("spouseName"));
					basicInfo.setSpouseIdType(spouseInfoObj.getString("idType"));
					basicInfo.setSpouseIdNumber(spouseInfoObj.getString("idNumber"));
					basicInfo.setSpouseWorkCompany(spouseInfoObj.getString("workCompany"));
					basicInfo.setSpousePhone(spouseInfoObj.getString("phone"));
				}
				//居住信息
				if(genInfoObj.has("resInfoList")){
					List<AddressInfo> addressInfoList = new ArrayList<AddressInfo>();
					AddressInfo addressInfo = null;
					JSONArray resInfoListObj = genInfoObj.getJSONArray("resInfoList");
					for(int i = 0;i<resInfoListObj.length();i++){
						addressInfo = new AddressInfo();
						JSONObject resInfoObj = resInfoListObj.getJSONObject(i);
						addressInfo.setAddress(resInfoObj.getString("address"));
						addressInfo.setPhone(resInfoObj.getString("phone"));
						addressInfo.setSituation(resInfoObj.getString("situation"));
						addressInfo.setUpdateDate(resInfoObj.getString("updateDate"));
						addressInfoList.add(addressInfo);
					}
					basicInfo.setAddressInfoList(addressInfoList);
				}
				//职业信息
				if(genInfoObj.has("careerInfoList")){
					List<OccupationInfo> occupationInfoList = new ArrayList<OccupationInfo>();
					OccupationInfo occupationInfo = null;
					JSONArray careerInfoListObj = genInfoObj.getJSONArray("careerInfoList");
					for(int i = 0;i<careerInfoListObj.length();i++){
						occupationInfo = new OccupationInfo();
						JSONObject careerInfoObj = careerInfoListObj.getJSONObject(i);
						occupationInfo.setCompany(careerInfoObj.getString("company"));
						occupationInfo.setIndustry(careerInfoObj.getString("industry"));
						occupationInfo.setAddress(careerInfoObj.getString("address"));
						occupationInfo.setPhone(careerInfoObj.getString("phone"));
						occupationInfoList.add(occupationInfo);
					}
					basicInfo.setOccupationInfoList(occupationInfoList);
				}

			}

			//封装“信息概要”
			if(returnObj.has("infoSum")){
				JSONObject infoSumObj = returnObj.getJSONObject("infoSum");
				//数字解读
				if(infoSumObj.has("digiInter")){
					JSONObject digiInterObj = infoSumObj.getJSONObject("digiInter");
					infoSumm.setScore(digiInterObj.getString("score"));
					infoSumm.setPosition(digiInterObj.getString("position"));
					infoSumm.setFactor(digiInterObj.getString("factor"));
				}
				//交易信息提示
				if(infoSumObj.has("tranInfoTips")){
					JSONObject tranInfoTipsObj = infoSumObj.getJSONObject("tranInfoTips");
					if(tranInfoTipsObj.has("loan")){
						if(tranInfoTipsObj.getJSONObject("loan").has("perHousLoan")){
							infoSumm.setHouseLoanBits(tranInfoTipsObj.getJSONObject("loan").getJSONObject("perHousLoan").getString("accCount"));
							infoSumm.setHlFirstMonth(tranInfoTipsObj.getJSONObject("loan").getJSONObject("perHousLoan").getString("firstMonth"));
						}
						if(tranInfoTipsObj.getJSONObject("loan").has("comHouseLoan")){
							infoSumm.setCommercialHouseLoanBits(tranInfoTipsObj.getJSONObject("loan").getJSONObject("comHouseLoan").getString("accCount"));
							infoSumm.setChlFirstMonth(tranInfoTipsObj.getJSONObject("loan").getJSONObject("comHouseLoan").getString("firstMonth"));
						}
						if(tranInfoTipsObj.getJSONObject("loan").has("otherLoan")){
							infoSumm.setOtherLoanBits(tranInfoTipsObj.getJSONObject("loan").getJSONObject("otherLoan").getString("accCount"));
							infoSumm.setOlFirstMonth(tranInfoTipsObj.getJSONObject("loan").getJSONObject("otherLoan").getString("firstMonth"));
						}
					}
					if(tranInfoTipsObj.has("creditCard")){
						if(tranInfoTipsObj.getJSONObject("creditCard").has("credCard")){
							infoSumm.setCreditAccNum(tranInfoTipsObj.getJSONObject("creditCard").getJSONObject("credCard").getString("accCount"));
							infoSumm.setCaFirstMonth(tranInfoTipsObj.getJSONObject("creditCard").getJSONObject("credCard").getString("firstMonth"));
						}
						if(tranInfoTipsObj.getJSONObject("creditCard").has("semiCreditCard")){
							infoSumm.setDebitAccNum(tranInfoTipsObj.getJSONObject("creditCard").getJSONObject("semiCreditCard").getString("accCount"));
							infoSumm.setDaFirstMonth(tranInfoTipsObj.getJSONObject("creditCard").getJSONObject("semiCreditCard").getString("firstMonth"));
						}
					}
					if(tranInfoTipsObj.has("other")){
						infoSumm.setOtherCategoryLoanBits(tranInfoTipsObj.getJSONObject("other").getString("accCount"));
						infoSumm.setOclFirstMonth(tranInfoTipsObj.getJSONObject("other").getString("firstMonth"));
					}
					if(tranInfoTipsObj.has("sumAcc")){
						infoSumm.setSumOfAbove(tranInfoTipsObj.getString("sumAcc"));
					}
					if(tranInfoTipsObj.has("mininumMonth")){
						infoSumm.setMinimumOfAbove(tranInfoTipsObj.getString("mininumMonth"));
					}
				}
				//信贷交易违约信息摘要
				if(infoSumObj.has("creditTransaDefaultInfo")){
					JSONObject creditTransaDefaultInfoObj = infoSumObj.getJSONObject("creditTransaDefaultInfo");
					if(creditTransaDefaultInfoObj.has("sumRecoverInfo")){
						if(creditTransaDefaultInfoObj.getJSONObject("sumRecoverInfo").has("assetDisposal")){
							infoSumm.setAssetAccNum(creditTransaDefaultInfoObj.getJSONObject("sumRecoverInfo").getJSONObject("assetDisposal").getString("accCount"));
							infoSumm.setAssetBal(creditTransaDefaultInfoObj.getJSONObject("sumRecoverInfo").getJSONObject("assetDisposal").getString("balance"));
						}
						if(creditTransaDefaultInfoObj.getJSONObject("sumRecoverInfo").has("advances")){
							infoSumm.setAdvancesAccNum(creditTransaDefaultInfoObj.getJSONObject("sumRecoverInfo").getJSONObject("advances").getString("accCount"));
							infoSumm.setAdvancesBal(creditTransaDefaultInfoObj.getJSONObject("sumRecoverInfo").getJSONObject("advances").getString("balance"));
						}
					}
					if(creditTransaDefaultInfoObj.has("sumBadDebtInfo")){
						infoSumm.setBadDebtsBits(creditTransaDefaultInfoObj.getJSONObject("sumBadDebtInfo").getString("accCount"));
						infoSumm.setBadDebtsBal(creditTransaDefaultInfoObj.getJSONObject("sumBadDebtInfo").getString("balance"));
					}
					if(creditTransaDefaultInfoObj.has("sumOverdueInfo")){
						if(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").has("nonRevCredit")){
							infoSumm.setNoCyclicODAccNum(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").getJSONObject("nonRevCredit").getString("accCount"));
							infoSumm.setNoCyclicODMonthNum(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").getJSONObject("nonRevCredit").getString("monthNum"));
							infoSumm.setNoCyclicODMaxAmt(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").getJSONObject("nonRevCredit").getString("maxAmt"));
							infoSumm.setNoCyclicODMaxNum(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").getJSONObject("nonRevCredit").getString("monthMaxNum"));
						}
						if(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").has("underRevLimit")){
							infoSumm.setCyclicODAccNum(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").getJSONObject("underRevLimit").getString("accCount"));
							infoSumm.setCyclicODMonthNum(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").getJSONObject("underRevLimit").getString("monthNum"));
							infoSumm.setCyclicODMaxAmt(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").getJSONObject("underRevLimit").getString("maxAmt"));
							infoSumm.setCyclicODMaxNum(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").getJSONObject("underRevLimit").getString("monthMaxNum"));
						}
						if(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").has("revCredit")){
							infoSumm.setCyclicQuotaODAccNum(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").getJSONObject("revCredit").getString("accCount"));
							infoSumm.setCyclicQuotaODMonthNum(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").getJSONObject("revCredit").getString("monthNum"));
							infoSumm.setCyclicQuotaODMaxAmt(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").getJSONObject("revCredit").getString("maxAmt"));
							infoSumm.setCyclicQuotaODMaxNum(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").getJSONObject("revCredit").getString("monthMaxNum"));
						}
						if(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").has("credCard")){
							infoSumm.setCreditODAccNum(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").getJSONObject("credCard").getString("accCount"));
							infoSumm.setCreditODMonthNum(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").getJSONObject("credCard").getString("monthNum"));
							infoSumm.setCreditODMaxAmt(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").getJSONObject("credCard").getString("maxAmt"));
							infoSumm.setCreditODMaxNum(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").getJSONObject("credCard").getString("monthMaxNum"));
						}
						if(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").has("semiCreditCard")){
							infoSumm.setDebitODAccNum(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").getJSONObject("semiCreditCard").getString("accCount"));
							infoSumm.setDebitODMonthNum(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").getJSONObject("semiCreditCard").getString("monthNum"));
							infoSumm.setDebitODMaxAmt(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").getJSONObject("semiCreditCard").getString("maxAmt"));
							infoSumm.setDebitODMaxNum(creditTransaDefaultInfoObj.getJSONObject("sumOverdueInfo").getJSONObject("semiCreditCard").getString("monthMaxNum"));
						}
					}
				}
				//信贷交易授信及负债信息概要
				if(infoSumObj.has("sumCreditAndLiabiInfo")){
					JSONObject sumCreditAndLiabiInfoObj = infoSumObj.getJSONObject("sumCreditAndLiabiInfo");
					if(sumCreditAndLiabiInfoObj.has("sumNonRevCreditAccInfo")){
						infoSumm.setNormalNoCyclicOrgNum(sumCreditAndLiabiInfoObj.getJSONObject("sumNonRevCreditAccInfo").getString("orgNum"));
						infoSumm.setNormalNoCyclicAccNum(sumCreditAndLiabiInfoObj.getJSONObject("sumNonRevCreditAccInfo").getString("accNum"));
						infoSumm.setNormalNoCyclicMaxAmt(sumCreditAndLiabiInfoObj.getJSONObject("sumNonRevCreditAccInfo").getString("maxAmt"));
						infoSumm.setNormalNoCyclicBal(sumCreditAndLiabiInfoObj.getJSONObject("sumNonRevCreditAccInfo").getString("balance"));
						infoSumm.setNormalNoCyclicAvgAmt(sumCreditAndLiabiInfoObj.getJSONObject("sumNonRevCreditAccInfo").getString("avgAmt"));
					}
					if(sumCreditAndLiabiInfoObj.has("sumUnderRevLimitAccInfo")){
						infoSumm.setNormalCyclicQuotaOrgNum(sumCreditAndLiabiInfoObj.getJSONObject("sumUnderRevLimitAccInfo").getString("orgNum"));
						infoSumm.setNormalCyclicQuotaAccNum(sumCreditAndLiabiInfoObj.getJSONObject("sumUnderRevLimitAccInfo").getString("accNum"));
						infoSumm.setNormalCyclicQuotaMaxAmt(sumCreditAndLiabiInfoObj.getJSONObject("sumUnderRevLimitAccInfo").getString("maxAmt"));
						infoSumm.setNormalCyclicQuotaBal(sumCreditAndLiabiInfoObj.getJSONObject("sumUnderRevLimitAccInfo").getString("balance"));
						infoSumm.setNormalCyclicQuotaAvgAmt(sumCreditAndLiabiInfoObj.getJSONObject("sumUnderRevLimitAccInfo").getString("avgAmt"));
					}
					if(sumCreditAndLiabiInfoObj.has("sumRevCreditAccInfo")){
						infoSumm.setNormalCyclicOrgNum(sumCreditAndLiabiInfoObj.getJSONObject("sumRevCreditAccInfo").getString("orgNum"));
						infoSumm.setNormalCyclicAccNum(sumCreditAndLiabiInfoObj.getJSONObject("sumRevCreditAccInfo").getString("accNum"));
						infoSumm.setNormalCyclicMaxAmt(sumCreditAndLiabiInfoObj.getJSONObject("sumRevCreditAccInfo").getString("maxAmt"));
						infoSumm.setNormalCyclicBal(sumCreditAndLiabiInfoObj.getJSONObject("sumRevCreditAccInfo").getString("balance"));
						infoSumm.setNormalCyclicAvgAmt(sumCreditAndLiabiInfoObj.getJSONObject("sumRevCreditAccInfo").getString("avgAmt"));
					}
					if(sumCreditAndLiabiInfoObj.has("sumCredCardAccInfo")){
						infoSumm.setNormalCreditOrgNum(sumCreditAndLiabiInfoObj.getJSONObject("sumCredCardAccInfo").getString("orgNum"));
						infoSumm.setNormalCreditAccNum(sumCreditAndLiabiInfoObj.getJSONObject("sumCredCardAccInfo").getString("accNum"));
						infoSumm.setNormalCreditMaxAmt(sumCreditAndLiabiInfoObj.getJSONObject("sumCredCardAccInfo").getString("maxAmt"));
						infoSumm.setNormalCreditBal(sumCreditAndLiabiInfoObj.getJSONObject("sumCredCardAccInfo").getString("usedAmt"));
						infoSumm.setNormalCreditAvgAmt(sumCreditAndLiabiInfoObj.getJSONObject("sumCredCardAccInfo").getString("avgAmt"));
					}
					if(sumCreditAndLiabiInfoObj.has("sumSemiCreditCardAccInfo")){
						infoSumm.setNormalDebitOrgNum(sumCreditAndLiabiInfoObj.getJSONObject("sumSemiCreditCardAccInfo").getString("orgNum"));
						infoSumm.setNormalDebitAccNum(sumCreditAndLiabiInfoObj.getJSONObject("sumSemiCreditCardAccInfo").getString("accNum"));
						infoSumm.setNormalDebitMaxAmt(sumCreditAndLiabiInfoObj.getJSONObject("sumSemiCreditCardAccInfo").getString("maxAmt"));
						infoSumm.setNormalDebitBal(sumCreditAndLiabiInfoObj.getJSONObject("sumSemiCreditCardAccInfo").getString("usedAmt"));
						infoSumm.setNormalDebitAvgAmt(sumCreditAndLiabiInfoObj.getJSONObject("sumSemiCreditCardAccInfo").getString("avgAmt"));
					}
					if(sumCreditAndLiabiInfoObj.has("sumRepayResponsInfo")){
						if(sumCreditAndLiabiInfoObj.getJSONObject("sumRepayResponsInfo").has("personal")){
							if(sumCreditAndLiabiInfoObj.getJSONObject("sumRepayResponsInfo").getJSONObject("personal").has("guarLiability")){
								JSONObject guarLiabilityObj = sumCreditAndLiabiInfoObj.getJSONObject("sumRepayResponsInfo").getJSONObject("personal").getJSONObject("guarLiability");
								infoSumm.setSrdPersonalAccNum(guarLiabilityObj.getString("accNum"));
								infoSumm.setSrdPersonalAmt(guarLiabilityObj.getString("guarAmt"));
								infoSumm.setSrdPersonalBal(guarLiabilityObj.getString("balance"));
							}
							if(sumCreditAndLiabiInfoObj.getJSONObject("sumRepayResponsInfo").getJSONObject("personal").has("otherRepayRespon")){
								JSONObject otherRepayResponObj = sumCreditAndLiabiInfoObj.getJSONObject("sumRepayResponsInfo").getJSONObject("personal").getJSONObject("otherRepayRespon");
								infoSumm.setOtherPersonalAccNum(otherRepayResponObj.getString("accNum"));
								infoSumm.setOtherPersonalAmt(otherRepayResponObj.getString("repymentAmt"));
								infoSumm.setOtherPersonalBal(otherRepayResponObj.getString("balance"));
							}
						}
						if(sumCreditAndLiabiInfoObj.getJSONObject("sumRepayResponsInfo").has("enterprise")){
							if(sumCreditAndLiabiInfoObj.getJSONObject("sumRepayResponsInfo").getJSONObject("enterprise").has("guarLiability")){
								JSONObject guarLiability2 = sumCreditAndLiabiInfoObj.getJSONObject("sumRepayResponsInfo").getJSONObject("enterprise").getJSONObject("guarLiability");
								infoSumm.setSrdEnterpriseAccNum(guarLiability2.getString("accNum"));
								infoSumm.setSrdEnterpriseAmt(guarLiability2.getString("guarAmt"));
								infoSumm.setSrdEnterpriseBal(guarLiability2.getString("balance"));
							}
							if(sumCreditAndLiabiInfoObj.getJSONObject("sumRepayResponsInfo").getJSONObject("enterprise").has("otherRepayRespon")){
								JSONObject otherRepayResponObj2 = sumCreditAndLiabiInfoObj.getJSONObject("sumRepayResponsInfo").getJSONObject("enterprise").getJSONObject("otherRepayRespon");
								infoSumm.setOtherEnterpriseAccNum(otherRepayResponObj2.getString("accNum"));
								infoSumm.setOtherEnterpriseAmt(otherRepayResponObj2.getString("repymentAmt"));
								infoSumm.setOtherEnterpriseBal(otherRepayResponObj2.getString("balance"));
							}
						}
					}
				}
				//公共信息概要
				if(infoSumObj.has("publicInfoTips")){
					JSONObject publicInfoTipsObj = infoSumObj.getJSONObject("publicInfoTips");
					if(publicInfoTipsObj.has("sumPublicInfo")){
						if(publicInfoTipsObj.getJSONObject("sumPublicInfo").has("taxArrearsInfo")){
							infoSumm.setTaxInfoNum(publicInfoTipsObj.getJSONObject("sumPublicInfo").getJSONObject("taxArrearsInfo").getString("num"));
							infoSumm.setTaxInfoAmt(publicInfoTipsObj.getJSONObject("sumPublicInfo").getJSONObject("taxArrearsInfo").getString("amt"));
						}
						if(publicInfoTipsObj.getJSONObject("sumPublicInfo").has("civilJudgInfo")){
							infoSumm.setJudgInfoNum(publicInfoTipsObj.getJSONObject("sumPublicInfo").getJSONObject("civilJudgInfo").getString("num"));
							infoSumm.setJudgInfoAmt(publicInfoTipsObj.getJSONObject("sumPublicInfo").getJSONObject("civilJudgInfo").getString("amt"));
						}
						if(publicInfoTipsObj.getJSONObject("sumPublicInfo").has("enforcementInfo")){
							infoSumm.setEnforcementInfoNum(publicInfoTipsObj.getJSONObject("sumPublicInfo").getJSONObject("enforcementInfo").getString("num"));
							infoSumm.setEnforcementInfoAmt(publicInfoTipsObj.getJSONObject("sumPublicInfo").getJSONObject("enforcementInfo").getString("amt"));
						}
						if(publicInfoTipsObj.getJSONObject("sumPublicInfo").has("AdminisPenaltyInfo")){
							infoSumm.setPenaltyInfoNum(publicInfoTipsObj.getJSONObject("sumPublicInfo").getJSONObject("AdminisPenaltyInfo").getString("num"));
							infoSumm.setPenaltyInfoAmt(publicInfoTipsObj.getJSONObject("sumPublicInfo").getJSONObject("AdminisPenaltyInfo").getString("amt"));
						}
					}
				}
				//查询记录概要
				if(infoSumObj.has("queryTips")){
					JSONObject queryTipsObj = infoSumObj.getJSONObject("queryTips");
					infoSumm.setLastQueryDate(queryTipsObj.getString("lastQueryDate"));
					infoSumm.setLastOrgCode(queryTipsObj.getString("lastOrgCode"));
					infoSumm.setLastReason(queryTipsObj.getString("lastReason"));
				}

			}

			//封装“信贷摘要信息明细”
			if(returnObj.has("credTranDetailInfo")){
				JSONObject credTranDetailInfoObj = returnObj.getJSONObject("credTranDetailInfo");
				if(credTranDetailInfoObj.has("recoveredInfo")){
					if(credTranDetailInfoObj.getJSONObject("recoveredInfo").has("disposalAssets")){
						List<RecoveryInfo> recoveryInfoList = new ArrayList<RecoveryInfo>();
						RecoveryInfo recoveryInfo = null;
						JSONArray disposalAssetsListObj = credTranDetailInfoObj.getJSONObject("recoveredInfo").getJSONArray("disposalAssets");
						for(int i = 0;i<disposalAssetsListObj.length();i++){
							recoveryInfo = new RecoveryInfo();
							JSONObject disposalAssetsObj = disposalAssetsListObj.getJSONObject(i);
							recoveryInfo.setOrg(disposalAssetsObj.getString("org"));
							recoveryInfo.setBusType(disposalAssetsObj.getString("busType"));
							recoveryInfo.setLoanAmt(disposalAssetsObj.getString("loanAmt"));
							recoveryInfo.setRepaymentStatus(disposalAssetsObj.getString("repaymentStatus"));
							recoveryInfoList.add(recoveryInfo);
						}
						creditInfo.setDisposalAssets(recoveryInfoList);
					}
					if(credTranDetailInfoObj.getJSONObject("recoveredInfo").has("compensatoryDebt")){
						List<RecoveryInfo> recoveryInfoList = new ArrayList<RecoveryInfo>();
						RecoveryInfo recoveryInfo = null;
						JSONArray compensatoryDebtListObj = credTranDetailInfoObj.getJSONObject("recoveredInfo").getJSONArray("compensatoryDebt");
						for(int i = 0;i<compensatoryDebtListObj.length();i++){
							recoveryInfo = new RecoveryInfo();
							JSONObject compensatoryDebtObj = compensatoryDebtListObj.getJSONObject(i);
							recoveryInfo.setOrg(compensatoryDebtObj.getString("org"));
							recoveryInfo.setBusType(compensatoryDebtObj.getString("busType"));
							recoveryInfo.setLoanAmt(compensatoryDebtObj.getString("loanAmt"));
							recoveryInfo.setRepaymentStatus(compensatoryDebtObj.getString("repaymentStatus"));
							recoveryInfoList.add(recoveryInfo);
						}
						creditInfo.setCompensatoryDebts(recoveryInfoList);
					}
				}
				if(credTranDetailInfoObj.has("relRepaymentLiabInfo")){
					if(credTranDetailInfoObj.getJSONObject("relRepaymentLiabInfo").has("perLoansRepayObli")){
						List<RepayInfo> repayInfoList = new ArrayList<RepayInfo>();
						RepayInfo repayInfo = null;
						JSONArray perLoansRepayObliListObj = credTranDetailInfoObj.getJSONObject("relRepaymentLiabInfo").getJSONArray("perLoansRepayObli");
						for(int i = 0;i<perLoansRepayObliListObj.length();i++){
							repayInfo = new RepayInfo();
							JSONObject perLoansRepayObliObj = perLoansRepayObliListObj.getJSONObject(i);
							repayInfo.setOrg(perLoansRepayObliObj.getString("org"));
							repayInfo.setBusType(perLoansRepayObliObj.getString("busType"));
							repayInfo.setIssuanceDate(perLoansRepayObliObj.getString("issuanceDate"));
							repayInfo.setDueDate(perLoansRepayObliObj.getString("dueDate"));
							repayInfo.setDutyType(perLoansRepayObliObj.getString("dutyType"));
							repayInfo.setDutyAmt(perLoansRepayObliObj.getString("dutyAmt"));
							repayInfo.setCurrency(perLoansRepayObliObj.getString("currency"));
							repayInfo.setGuarContractCode(perLoansRepayObliObj.getString("guarContractCode"));
							repayInfo.setUpdateDate(perLoansRepayObliObj.getString("updateDate"));
							repayInfo.setBalance(perLoansRepayObliObj.getString("balance"));
							repayInfo.setFiveClass(perLoansRepayObliObj.getString("fiveClass"));
							repayInfo.setRepaymentStatus(perLoansRepayObliObj.getString("repaymentStatus"));
							repayInfoList.add(repayInfo);
						}
						creditInfo.setPerLoansRepays(repayInfoList);
					}
					if(credTranDetailInfoObj.getJSONObject("relRepaymentLiabInfo").has("corLoansRepayObli")){
						List<RepayInfo> repayInfoList = new ArrayList<RepayInfo>();
						RepayInfo repayInfo = null;
						JSONArray corLoansRepayObliListObj = credTranDetailInfoObj.getJSONObject("relRepaymentLiabInfo").getJSONArray("corLoansRepayObli");
						for(int i = 0;i<corLoansRepayObliListObj.length();i++){
							repayInfo = new RepayInfo();
							JSONObject corLoansRepayObliObj = corLoansRepayObliListObj.getJSONObject(i);
							repayInfo.setOrg(corLoansRepayObliObj.getString("org"));
							repayInfo.setBusType(corLoansRepayObliObj.getString("busType"));
							repayInfo.setIssuanceDate(corLoansRepayObliObj.getString("issuanceDate"));
							repayInfo.setDueDate(corLoansRepayObliObj.getString("dueDate"));
							repayInfo.setDutyType(corLoansRepayObliObj.getString("dutyType"));
							repayInfo.setDutyAmt(corLoansRepayObliObj.getString("dutyAmt"));
							repayInfo.setCurrency(corLoansRepayObliObj.getString("currency"));
							repayInfo.setGuarContractCode(corLoansRepayObliObj.getString("guarContractCode"));
							repayInfo.setUpdateDate(corLoansRepayObliObj.getString("updateDate"));
							repayInfo.setBalance(corLoansRepayObliObj.getString("balance"));
							repayInfo.setFiveClass(corLoansRepayObliObj.getString("fiveClass"));
							repayInfo.setDueMonthNum(corLoansRepayObliObj.getString("dueMonthNum"));
							repayInfoList.add(repayInfo);
						}
						creditInfo.setCorLoansRepays(repayInfoList);
					}
				}

			}

			//封装“公共信息明细”
			if(returnObj.has("publicInfoDetails")){
				JSONObject publicInfoDetailsObj = returnObj.getJSONObject("publicInfoDetails");
				if(publicInfoDetailsObj.has("taxArrearsRecord")){
					List<TaxOwingRec> taxOwingRecList = new ArrayList<TaxOwingRec>();
					TaxOwingRec taxOwingRec = null;
					JSONArray taxArrearsRecordListObj = publicInfoDetailsObj.getJSONArray("taxArrearsRecord");
					for(int i = 0;i<taxArrearsRecordListObj.length();i++){
						taxOwingRec = new TaxOwingRec();
						JSONObject taxArrearsRecordObj = taxArrearsRecordListObj.getJSONObject(i);
						taxOwingRec.setTaxAuthority(taxArrearsRecordObj.getString("taxAuthority"));
						taxOwingRec.setTaxAmt(taxArrearsRecordObj.getString("taxAmt"));
						taxOwingRec.setTaxDate(taxArrearsRecordObj.getString("taxDate"));
						taxOwingRecList.add(taxOwingRec);
					}
					publicInfo.setTaxOwingRecList(taxOwingRecList);
				}
				if(publicInfoDetailsObj.has("civilJudgmentRecord")){
					List<JudgmentRec> judgmentRecList = new ArrayList<JudgmentRec>();
					JudgmentRec judgmentRec = null;
					JSONArray civilJudgmentRecordListObj = publicInfoDetailsObj.getJSONArray("civilJudgmentRecord");
					for(int i = 0;i<civilJudgmentRecordListObj.length();i++){
						judgmentRec = new JudgmentRec();
						JSONObject civilJudgmentRecordObj = civilJudgmentRecordListObj.getJSONObject(i);
						judgmentRec.setInitiateCourt(civilJudgmentRecordObj.getString("initiateCourt"));
						judgmentRec.setCause(civilJudgmentRecordObj.getString("cause"));
						judgmentRec.setInitiateDate(civilJudgmentRecordObj.getString("initiateDate"));
						judgmentRec.setSettlementType(civilJudgmentRecordObj.getString("settlementType"));
						judgmentRec.setMediationResult(civilJudgmentRecordObj.getString("mediationResult"));
						judgmentRec.setEffectiveDate(civilJudgmentRecordObj.getString("effectiveDate"));
						judgmentRec.setActionObject(civilJudgmentRecordObj.getString("actionObject"));
						judgmentRec.setObjectAmt(civilJudgmentRecordObj.getString("objectAmt"));
						judgmentRecList.add(judgmentRec);
					}
					publicInfo.setJudgmentRecList(judgmentRecList);
				}
				if(publicInfoDetailsObj.has("enforcementRecord")){
					List<EnforcementRec> enforcementRecList = new ArrayList<EnforcementRec>();
					EnforcementRec enforcementRec = null;
					JSONArray enforcementRecordListObj = publicInfoDetailsObj.getJSONArray("enforcementRecord");
					for(int i = 0;i<enforcementRecordListObj.length();i++){
						enforcementRec = new EnforcementRec();
						JSONObject enforcementRecordObj = enforcementRecordListObj.getJSONObject(i);
						enforcementRec.setExecutionCourt(enforcementRecordObj.getString("executionCourt"));
						enforcementRec.setExecutionCause(enforcementRecordObj.getString("executionCause"));
						enforcementRec.setInitiateDate(enforcementRecordObj.getString("initiateDate"));
						enforcementRec.setSettlementDate(enforcementRecordObj.getString("settlementDate"));
						enforcementRec.setCaseStatus(enforcementRecordObj.getString("Case_Status"));
						enforcementRec.setApplyExecution(enforcementRecordObj.getString("applyExecution"));
						enforcementRec.setExecutionWorth(enforcementRecordObj.getString("executionWorth"));
						enforcementRec.setExecutionSubject(enforcementRecordObj.getString("executionSubject"));
						enforcementRec.setExecutionSubjectAmt(enforcementRecordObj.getString("executionSubjectAmt"));
						enforcementRec.setSettlementType(enforcementRecordObj.getString("settlementType"));
						enforcementRecList.add(enforcementRec);
					}
					publicInfo.setEnforcementRecList(enforcementRecList);
				}
				if(publicInfoDetailsObj.has("adminisPenaltyRecord")){
					List<PenaltyRec> penaltyRecList = new ArrayList<PenaltyRec>();
					PenaltyRec penaltyRec = null;
					JSONArray adminisPenaltyRecordListObj = publicInfoDetailsObj.getJSONArray("adminisPenaltyRecord");
					for(int i = 0;i<adminisPenaltyRecordListObj.length();i++){
						penaltyRec = new PenaltyRec();
						JSONObject adminisPenaltyRecordObj = adminisPenaltyRecordListObj.getJSONObject(i);
						penaltyRec.setOrg(adminisPenaltyRecordObj.getString("org"));
						penaltyRec.setPenaltyContent(adminisPenaltyRecordObj.getString("penaltyContent"));
						penaltyRec.setPenaltyAmt(adminisPenaltyRecordObj.getString("penaltyAmt"));
						penaltyRec.setEffectiveDate(adminisPenaltyRecordObj.getString("effectiveDate"));
						penaltyRec.setExpirationDate(adminisPenaltyRecordObj.getString("expirationDate"));
						penaltyRec.setReconsiderationResult(adminisPenaltyRecordObj.getString("reconsiderationResult"));
						penaltyRecList.add(penaltyRec);
					}
					publicInfo.setPenaltyRecList(penaltyRecList);
				}
				if(publicInfoDetailsObj.has("housProviRecord")){
					List<ProvidentFundRec> providentFundRecList = new ArrayList<ProvidentFundRec>();
					ProvidentFundRec providentFundRec = null;
					JSONArray housProviRecordListObj = publicInfoDetailsObj.getJSONArray("housProviRecord");
					for(int i = 0;i<housProviRecordListObj.length();i++){
						providentFundRec = new ProvidentFundRec();
						JSONObject housProviRecordObj = housProviRecordListObj.getJSONObject(i);
						providentFundRec.setPaymentCompany(housProviRecordObj.getString("paymentCompany"));
						providentFundRec.setPaymentPlace(housProviRecordObj.getString("paymentPlace"));
						providentFundRec.setPaymentDate(housProviRecordObj.getString("paymentDate"));
						providentFundRec.setBeginPayMonth(housProviRecordObj.getString("beginPayMonth"));
						providentFundRec.setPayToMonth(housProviRecordObj.getString("payToMonth"));
						providentFundRec.setPaymentStatus(housProviRecordObj.getString("paymentStatus"));
						providentFundRec.setPaymentAmt(housProviRecordObj.getString("paymentAmt"));
						providentFundRec.setPersonPercent(housProviRecordObj.getString("personPercent"));
						providentFundRec.setCompanyPercent(housProviRecordObj.getString("companyPercent"));
						providentFundRec.setUpdateDate(housProviRecordObj.getString("updateDate"));
						providentFundRecList.add(providentFundRec);
					}
					publicInfo.setProvidentFundRecList(providentFundRecList);
				}
				if(publicInfoDetailsObj.has("subsiAllowancesRecord")){
					List<SecurityRec> securityRecList = new ArrayList<SecurityRec>();
					SecurityRec securityRec = null;
					JSONArray subsiAllowancesRecordListObj = publicInfoDetailsObj.getJSONArray("subsiAllowancesRecord");
					for(int i = 0;i<subsiAllowancesRecordListObj.length();i++){
						securityRec = new SecurityRec();
						JSONObject subsiAllowancesRecordObj = subsiAllowancesRecordListObj.getJSONObject(i);
						securityRec.setPersonType(subsiAllowancesRecordObj.getString("personType"));
						securityRec.setLocation(subsiAllowancesRecordObj.getString("location"));
						securityRec.setWorkCompany(subsiAllowancesRecordObj.getString("workCompany"));
						securityRec.setFamilyIncome(subsiAllowancesRecordObj.getString("familyIncome"));
						securityRec.setApplyDate(subsiAllowancesRecordObj.getString("applyDate"));
						securityRec.setApprovalDate(subsiAllowancesRecordObj.getString("approvalDate"));
						securityRec.setUpdateDate(subsiAllowancesRecordObj.getString("updateDate"));
						securityRecList.add(securityRec);
					}
					publicInfo.setSecurityRecList(securityRecList);
				}
				if(publicInfoDetailsObj.has("profesQualificRecord")){
					List<ProfessionalRec> professionalRecList = new ArrayList<ProfessionalRec>();
					ProfessionalRec professionalRec = null;
					JSONArray profesQualificRecordListObj = publicInfoDetailsObj.getJSONArray("profesQualificRecord");
					for(int i = 0;i<profesQualificRecordListObj.length();i++){
						professionalRec = new ProfessionalRec();
						JSONObject profesQualificRecordObj = profesQualificRecordListObj.getJSONObject(i);
						professionalRec.setQualifyName(profesQualificRecordObj.getString("qualifyName"));
						professionalRec.setGrade(profesQualificRecordObj.getString("grade"));
						professionalRec.setGetDate(profesQualificRecordObj.getString("getDate"));
						professionalRec.setDueDate(profesQualificRecordObj.getString("dueDate"));
						professionalRec.setRevocationDate(profesQualificRecordObj.getString("revocationDate"));
						professionalRec.setAuthority(profesQualificRecordObj.getString("authority"));
						professionalRec.setInstitutionLocated(profesQualificRecordObj.getString("institutionLocated"));
						professionalRecList.add(professionalRec);
					}
					publicInfo.setProfessionalRecList(professionalRecList);
				}
				if(publicInfoDetailsObj.has("AdminiRewardRecord")){
					List<RewardRec> rewardRecList = new ArrayList<RewardRec>();
					RewardRec rewardRec = null;
					JSONArray adminiRewardRecordListObj = publicInfoDetailsObj.getJSONArray("AdminiRewardRecord");
					for(int i = 0;i<adminiRewardRecordListObj.length();i++){
						rewardRec = new RewardRec();
						JSONObject adminiRewardRecordObj = adminiRewardRecordListObj.getJSONObject(i);
						rewardRec.setAwardOrg(adminiRewardRecordObj.getString("awardOrg"));
						rewardRec.setAwardContent(adminiRewardRecordObj.getString("awardContent"));
						rewardRec.setEffectiveDate(adminiRewardRecordObj.getString("effectiveDate"));
						rewardRec.setExpirationDate(adminiRewardRecordObj.getString("expirationDate"));
						rewardRecList.add(rewardRec);
					}
					publicInfo.setRewardRecList(rewardRecList);
				}

			}
			setTransientVar("basicInfo", basicInfo);
			setTransientVar("infoSumm", infoSumm);
			setTransientVar("creditInfo", creditInfo);
			setTransientVar("publicInfo", publicInfo);

		} catch (JSONException e) {
			e.printStackTrace();
		}
	}

}
