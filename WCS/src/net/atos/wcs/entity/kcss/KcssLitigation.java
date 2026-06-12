package net.atos.wcs.entity.kcss;

/**
 * 职责：诉讼信息数据库映射对象
 *
 * @author linjl
 *
 */
public class KcssLitigation implements java.io.Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	private String id;

	/**
	 * 经销商ID
	 */
	private Long dealerId;

	/**
	 * 主机厂名称
	 */
	private String distributorName;

	/**
	 * 经销商代码
	 */
	private String distributorDealerCode;

	/**
	 * 经销商名称
	 */
	private String dealerNameInChinese;

	/**
	 * 联合贷标识
	 */
	private String portfolioFlag;

	/**
	 * 合同数
	 */
	private String contractCount;

	/**
	 * 合同是否约定仲裁
	 */
	private String arbitrateOrNot;

	/**
	 * 案件受理日期
	 */
	private java.util.Date caseAcceptanceDate;

	/**
	 * 一审第一次开庭时间
	 */
	private java.util.Date check1HearingTime1;

	/**
	 * 一审第二次开庭时间
	 */
	private java.util.Date check1HearingTime2;

	/**
	 * 一审判决 / 裁决时间
	 */
	private java.util.Date check1JudgmentTime;

	/**
	 * 一审案号
	 */
	private String check1CaseNo;

	/**
	 * 签收一审裁判文书日期
	 */
	private java.util.Date check1DocSignDate;

	/**
	 * 诉讼 / 仲裁材料提交日期
	 */
	private java.util.Date materialSubmitDate;

	/**
	 * 诉讼 / 仲裁标的额
	 */
	private String subjectAmount;

	/**
	 * 一审裁判文书生效日期
	 */
	private java.util.Date check1DocEffectiveDate;

	/**
	 * 申请财产保全日期
	 */
	private java.util.Date propPreservationApplyDate;

	/**
	 * 财产保全案号
	 */
	private String propPreservationCaseNo;

	/**
	 * 上诉人
	 */
	private String appellant;

	/**
	 * 提交上诉日期
	 */
	private java.util.Date appealSubmitDate;

	/**
	 * 二审第一次开庭日期
	 */
	private java.util.Date check2HearingDate1;

	/**
	 * 二审第二次开庭日期
	 */
	private java.util.Date check2HearingDate2;

	/**
	 * 二审判决 / 裁决时间
	 */
	private java.util.Date check2JudgmentTime;

	/**
	 * 收到上诉日期
	 */
	private java.util.Date appealReceiveDate;

	/**
	 * 二审案号
	 */
	private String check2CaseNo;

	/**
	 * 签收二审裁判文书日期
	 */
	private java.util.Date check2DocSignDate;

	/**
	 * 再审申请人
	 */
	private String retrialApplicant;

	/**
	 * 再审案号
	 */
	private String retrialCaseNo;

	/**
	 * 提交 / 收到再审申请书日期
	 */
	private java.util.Date retrialApplicationDate;

	/**
	 * 再审第一次开庭日期
	 */
	private java.util.Date retrialFirstHearingDate;

	/**
	 * 再审判决 / 裁决时间
	 */
	private java.util.Date retrialJudgmentTime;

	/**
	 * 再审第二次开庭日期
	 */
	private java.util.Date retrialSecondHearingDate;

	/**
	 * 签收再审裁判文书日期
	 */
	private java.util.Date retrialDocSignDate;

	/**
	 * 申请强制执行日期
	 */
	private java.util.Date enforcementApplyDate;

	/**
	 * 执行裁定书日期
	 */
	private java.util.Date enforcementRulingDate;

	/**
	 * 执行案号
	 */
	private String enforcementCaseNo;

	/**
	 * 执行裁定书签收日期
	 */
	private java.util.Date enforcementRulingSignDate;

	/**
	 * 备注
	 */
	private String memo;

	/**
	 * 逻辑删除
	 */
	private String isDelete;

	/**
	 * 创建时间
	 */
	private java.util.Date createTime;

	/**
	 * 更新时间
	 */
	private java.util.Date updateTime;

	/**
	 * 删除时间
	 */
	private java.util.Date deleteTime;

	/**
	 * 更新人
	 */
	private String updateUserName;

	/**
	 * 更新人标识
	 */
	private String updateUser;

	/**
	 * 创建人
	 */
	private String createUserName;

	/**
	 * 创建人标识
	 */
	private String createUser;

	/**
	 * 诉讼标识
	 */
	private String tagCode;

	/**
	 * 诉讼标识时间
	 */
	private java.util.Date tagTime;
	public KcssLitigation(){
	}

	public String getId(){
		return this.id;
	}

	public void setId(String id){
		this.id = id;
	}

	public Long getDealerId(){
		return this.dealerId;
	}

	public void setDealerId(Long dealerId){
		this.dealerId = dealerId;
	}

	public String getDistributorName(){
		return this.distributorName;
	}

	public void setDistributorName(String distributorName){
		this.distributorName = distributorName;
	}

	public String getDistributorDealerCode(){
		return this.distributorDealerCode;
	}

	public void setDistributorDealerCode(String distributorDealerCode){
		this.distributorDealerCode = distributorDealerCode;
	}

	public String getDealerNameInChinese(){
		return this.dealerNameInChinese;
	}

	public void setDealerNameInChinese(String dealerNameInChinese){
		this.dealerNameInChinese = dealerNameInChinese;
	}

	public String getPortfolioFlag(){
		return this.portfolioFlag;
	}

	public void setPortfolioFlag(String portfolioFlag){
		this.portfolioFlag = portfolioFlag;
	}

	public String getContractCount(){
		return this.contractCount;
	}

	public void setContractCount(String contractCount){
		this.contractCount = contractCount;
	}

	public String getArbitrateOrNot(){
		return this.arbitrateOrNot;
	}

	public void setArbitrateOrNot(String arbitrateOrNot){
		this.arbitrateOrNot = arbitrateOrNot;
	}

	public java.util.Date getCaseAcceptanceDate(){
		return this.caseAcceptanceDate;
	}

	public void setCaseAcceptanceDate(java.util.Date caseAcceptanceDate){
		this.caseAcceptanceDate = caseAcceptanceDate;
	}

	public java.util.Date getCheck1HearingTime1(){
		return this.check1HearingTime1;
	}

	public void setCheck1HearingTime1(java.util.Date check1HearingTime1){
		this.check1HearingTime1 = check1HearingTime1;
	}

	public java.util.Date getCheck1HearingTime2(){
		return this.check1HearingTime2;
	}

	public void setCheck1HearingTime2(java.util.Date check1HearingTime2){
		this.check1HearingTime2 = check1HearingTime2;
	}

	public java.util.Date getCheck1JudgmentTime(){
		return this.check1JudgmentTime;
	}

	public void setCheck1JudgmentTime(java.util.Date check1JudgmentTime){
		this.check1JudgmentTime = check1JudgmentTime;
	}

	public String getCheck1CaseNo(){
		return this.check1CaseNo;
	}

	public void setCheck1CaseNo(String check1CaseNo){
		this.check1CaseNo = check1CaseNo;
	}

	public java.util.Date getCheck1DocSignDate(){
		return this.check1DocSignDate;
	}

	public void setCheck1DocSignDate(java.util.Date check1DocSignDate){
		this.check1DocSignDate = check1DocSignDate;
	}

	public java.util.Date getMaterialSubmitDate(){
		return this.materialSubmitDate;
	}

	public void setMaterialSubmitDate(java.util.Date materialSubmitDate){
		this.materialSubmitDate = materialSubmitDate;
	}

	public String getSubjectAmount(){
		return this.subjectAmount;
	}

	public void setSubjectAmount(String subjectAmount){
		this.subjectAmount = subjectAmount;
	}

	public java.util.Date getCheck1DocEffectiveDate(){
		return this.check1DocEffectiveDate;
	}

	public void setCheck1DocEffectiveDate(java.util.Date check1DocEffectiveDate){
		this.check1DocEffectiveDate = check1DocEffectiveDate;
	}

	public java.util.Date getPropPreservationApplyDate(){
		return this.propPreservationApplyDate;
	}

	public void setPropPreservationApplyDate(java.util.Date propPreservationApplyDate){
		this.propPreservationApplyDate = propPreservationApplyDate;
	}

	public String getPropPreservationCaseNo(){
		return this.propPreservationCaseNo;
	}

	public void setPropPreservationCaseNo(String propPreservationCaseNo){
		this.propPreservationCaseNo = propPreservationCaseNo;
	}

	public String getAppellant(){
		return this.appellant;
	}

	public void setAppellant(String appellant){
		this.appellant = appellant;
	}

	public java.util.Date getAppealSubmitDate(){
		return this.appealSubmitDate;
	}

	public void setAppealSubmitDate(java.util.Date appealSubmitDate){
		this.appealSubmitDate = appealSubmitDate;
	}

	public java.util.Date getCheck2HearingDate1(){
		return this.check2HearingDate1;
	}

	public void setCheck2HearingDate1(java.util.Date check2HearingDate1){
		this.check2HearingDate1 = check2HearingDate1;
	}

	public java.util.Date getCheck2HearingDate2(){
		return this.check2HearingDate2;
	}

	public void setCheck2HearingDate2(java.util.Date check2HearingDate2){
		this.check2HearingDate2 = check2HearingDate2;
	}

	public java.util.Date getCheck2JudgmentTime(){
		return this.check2JudgmentTime;
	}

	public void setCheck2JudgmentTime(java.util.Date check2JudgmentTime){
		this.check2JudgmentTime = check2JudgmentTime;
	}

	public java.util.Date getAppealReceiveDate(){
		return this.appealReceiveDate;
	}

	public void setAppealReceiveDate(java.util.Date appealReceiveDate){
		this.appealReceiveDate = appealReceiveDate;
	}

	public String getCheck2CaseNo(){
		return this.check2CaseNo;
	}

	public void setCheck2CaseNo(String check2CaseNo){
		this.check2CaseNo = check2CaseNo;
	}

	public java.util.Date getCheck2DocSignDate(){
		return this.check2DocSignDate;
	}

	public void setCheck2DocSignDate(java.util.Date check2DocSignDate){
		this.check2DocSignDate = check2DocSignDate;
	}

	public String getRetrialApplicant(){
		return this.retrialApplicant;
	}

	public void setRetrialApplicant(String retrialApplicant){
		this.retrialApplicant = retrialApplicant;
	}

	public String getRetrialCaseNo(){
		return this.retrialCaseNo;
	}

	public void setRetrialCaseNo(String retrialCaseNo){
		this.retrialCaseNo = retrialCaseNo;
	}

	public java.util.Date getRetrialApplicationDate(){
		return this.retrialApplicationDate;
	}

	public void setRetrialApplicationDate(java.util.Date retrialApplicationDate){
		this.retrialApplicationDate = retrialApplicationDate;
	}

	public java.util.Date getRetrialFirstHearingDate(){
		return this.retrialFirstHearingDate;
	}

	public void setRetrialFirstHearingDate(java.util.Date retrialFirstHearingDate){
		this.retrialFirstHearingDate = retrialFirstHearingDate;
	}

	public java.util.Date getRetrialJudgmentTime(){
		return this.retrialJudgmentTime;
	}

	public void setRetrialJudgmentTime(java.util.Date retrialJudgmentTime){
		this.retrialJudgmentTime = retrialJudgmentTime;
	}

	public java.util.Date getRetrialSecondHearingDate(){
		return this.retrialSecondHearingDate;
	}

	public void setRetrialSecondHearingDate(java.util.Date retrialSecondHearingDate){
		this.retrialSecondHearingDate = retrialSecondHearingDate;
	}

	public java.util.Date getRetrialDocSignDate(){
		return this.retrialDocSignDate;
	}

	public void setRetrialDocSignDate(java.util.Date retrialDocSignDate){
		this.retrialDocSignDate = retrialDocSignDate;
	}

	public java.util.Date getEnforcementApplyDate(){
		return this.enforcementApplyDate;
	}

	public void setEnforcementApplyDate(java.util.Date enforcementApplyDate){
		this.enforcementApplyDate = enforcementApplyDate;
	}

	public java.util.Date getEnforcementRulingDate(){
		return this.enforcementRulingDate;
	}

	public void setEnforcementRulingDate(java.util.Date enforcementRulingDate){
		this.enforcementRulingDate = enforcementRulingDate;
	}

	public String getEnforcementCaseNo(){
		return this.enforcementCaseNo;
	}

	public void setEnforcementCaseNo(String enforcementCaseNo){
		this.enforcementCaseNo = enforcementCaseNo;
	}

	public java.util.Date getEnforcementRulingSignDate(){
		return this.enforcementRulingSignDate;
	}

	public void setEnforcementRulingSignDate(java.util.Date enforcementRulingSignDate){
		this.enforcementRulingSignDate = enforcementRulingSignDate;
	}

	public String getMemo(){
		return this.memo;
	}

	public void setMemo(String memo){
		this.memo = memo;
	}

	public String getIsDelete(){
		return this.isDelete;
	}

	public void setIsDelete(String isDelete){
		this.isDelete = isDelete;
	}

	public java.util.Date getCreateTime(){
		return this.createTime;
	}

	public void setCreateTime(java.util.Date createTime){
		this.createTime = createTime;
	}

	public java.util.Date getUpdateTime(){
		return this.updateTime;
	}

	public void setUpdateTime(java.util.Date updateTime){
		this.updateTime = updateTime;
	}

	public java.util.Date getDeleteTime(){
		return this.deleteTime;
	}

	public void setDeleteTime(java.util.Date deleteTime){
		this.deleteTime = deleteTime;
	}

	public String getUpdateUserName(){
		return this.updateUserName;
	}

	public void setUpdateUserName(String updateUserName){
		this.updateUserName = updateUserName;
	}

	public String getUpdateUser(){
		return this.updateUser;
	}

	public void setUpdateUser(String updateUser){
		this.updateUser = updateUser;
	}

	public String getCreateUserName(){
		return this.createUserName;
	}

	public void setCreateUserName(String createUserName){
		this.createUserName = createUserName;
	}

	public String getCreateUser(){
		return this.createUser;
	}

	public void setCreateUser(String createUser){
		this.createUser = createUser;
	}

	public String getTagCode(){
		return this.tagCode;
	}

	public void setTagCode(String tagCode){
		this.tagCode = tagCode;
	}

	public java.util.Date getTagTime(){
		return this.tagTime;
	}

	public void setTagTime(java.util.Date tagTime){
		this.tagTime = tagTime;
	}
}