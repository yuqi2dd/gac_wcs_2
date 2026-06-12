/* 
 */
package workbench.apps.cc.functions.rules.rulebean;

import java.math.BigDecimal;
import java.util.Date;

import net.atos.wcs.entity.cases.CaseSumNew;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.utils.DateUtils;


/**
 * DOCUMENT ME!
 * 
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2007-3-22
 */
public class CaseSumNewWrapper {

	protected Log logger = LogFactory.getLog(this.getClass());
	Date currentDate;
	CaseSumNew caseSumNew;
	String taskType;
	String hxSign;
	String dxSign;
	
    String isWhiteList = "N";

    String fieldPriority;
    
    String riskLevelCheck;

	String m2RiskLevelCheck;

	String outsourceLitigaFlag;

	public String getOutsourceLitigaFlag() {
		return outsourceLitigaFlag;
	}

	public void setOutsourceLitigaFlag(String outsourceLitigaFlag) {
		this.outsourceLitigaFlag = outsourceLitigaFlag;
	}

	public String getRiskLevelCheck() {
		return this.riskLevelCheck == null ? "": "".equals(riskLevelCheck.trim())?"":riskLevelCheck;
	}

	public void setRiskLevelCheck(String riskLevelCheck) {
		this.riskLevelCheck = riskLevelCheck;
	}

	public void setM2RiskLevelCheck(String m2RiskLevelCheck) {
		this.m2RiskLevelCheck = m2RiskLevelCheck;
	}

	public String getM2RiskLevelCheck() {
		return this.m2RiskLevelCheck == null ? "": "".equals(m2RiskLevelCheck.trim())?"":m2RiskLevelCheck;
	}

	public CaseSumNewWrapper() {
		super();
		// TODO Auto-generated constructor stub
	}

	public CaseSumNewWrapper(CaseSumNew sum) {
		super();
		caseSumNew = sum;
//		if (sum.getCustomer().getCuststmtcy() != null)
//			this.custstmtcyStr = sum.getCustomer().getCuststmtcy().toString();
	}
	
	public String toString() {
		return getCaseSumNew().toString();
	}
	
	public boolean equals(Object obj) {
		return getCaseSumNew().equals(obj);
	}
	
	public int hashCode() {
		return getCaseSumNew().hashCode();
	}
	
	/*=======================================================================
	 * CITIC 保留字段
	 *======================================================================*/
	public String getDxSign() {
		return dxSign;
	}

	public void setDxSign(String dxSign) {
		this.dxSign = dxSign;
	}

	public String getHxSign() {
		return hxSign;
	}

	public void setHxSign(String hxSign) {
		this.hxSign = hxSign;
	}


	public String getTaskType() {
		return taskType;
	}

	public void setTaskType(String taskType) {
		this.taskType = taskType;
	}
	
	

	public Date getCurrentDate() {
		return currentDate;
	}

	public void setCurrentDate(Date currentDate) {
		this.currentDate = currentDate;
	}


	public String getCaseId() {
		return getCaseSumNew().getCaseId();
	}


	public Date getUpdateDate() {
		return getCaseSumNew().getUpdateDate();
	}


	public void setCaseId(String caseId) {
		getCaseSumNew().setCaseId(caseId);
	}


	public void setUpdateDate(Date updateDate) {
		getCaseSumNew().setUpdateDate(updateDate);
	}

	public String getIsSatisfied() {
		if (getCaseSumNew().getUpdateFlag() == null)
			return "N";
		return getCaseSumNew().getUpdateFlag().equals("D") ? "Y" : "N";
	}
	
	public int getOverdueDD(){
		//return (caseSum.getPrincipalOsAmt() == null) ? 0d : caseSum.getPrincipalOsAmt().doubleValue() ;
		//return this.caseSum.getSpecialCode() == null ? "NONE": "".equals(caseSum.getSpecialCode().trim())?"NONE":caseSum.getSpecialCode();
		return (caseSumNew.getOverdueDD() == null)? 0 :caseSumNew.getOverdueDD().intValue();
	}
	
	public String getFirstInputFlag(){
		return this.caseSumNew.getFirstInputFlag() == null ? "NONE" : "".equals(caseSumNew.getFirstInputFlag().trim())?"NONE":caseSumNew.getFirstInputFlag().trim();
	}
	
	public String getLastHand(){
		return this.caseSumNew.getLastHand() == null ? "0" : "".equals(caseSumNew.getLastHand().trim())?"0":caseSumNew.getLastHand().trim();
	}
	
	public String getFraudCode(){
		return this.caseSumNew.getFraudCode() == null ? "N" : "".equals(caseSumNew.getFraudCode().trim())?"N":"Y";
	}
	
	public String getOccupationCde(){
		return this.caseSumNew.getOccupationCde() == null ? "NONE" : "".equals(caseSumNew.getOccupationCde().trim())?"NONE":caseSumNew.getOccupationCde().trim();
	}
	
	public String getLostContactFlag(){
		return this.caseSumNew.getLostContactFlag() == null ? "N" : "".equals(caseSumNew.getLostContactFlag().trim())?"N":caseSumNew.getLostContactFlag();
	}
	
	public String getSignJurisdictionFlag(){
		return this.caseSumNew.getSignJurisdictionFlag() == null ? "N" : "".equals(caseSumNew.getSignJurisdictionFlag().trim())?"N":caseSumNew.getSignJurisdictionFlag();
	}
	
	public String getStrawbuyerFlag(){
		return this.caseSumNew.getStrawbuyerFlag() == null ? "N" : "".equals(caseSumNew.getStrawbuyerFlag().trim())?"N":caseSumNew.getStrawbuyerFlag();
	}
	
	public String getIsWhiteList() {
		return isWhiteList;
	}

	public void setIsWhiteList(String isWhiteList) {
		this.isWhiteList = isWhiteList;
	}


	public String getFieldPriority() {
		return fieldPriority;
	}

	public void setFieldPriority(String fieldPriority) {
		this.fieldPriority = fieldPriority;
	}
	
	public String getRepossHistory(){
		return this.caseSumNew.getRepossDate() == null ? "N": "Y";
	}
	
	public int getRepossDays(){
		int ret = 0;
		// 获得当前时间
		long currentTime = DateUtils.getBusinessDate("0001").getTime();
//		if (this.currentDate != null) {
//			currentTime = this.currentDate.getTime();
//		}
		if(this.getCaseSumNew().getRepossDate() == null){
			return 0;
		}
		long placDt = this.getCaseSumNew().getRepossDate().getTime();
		//计算差值 返回天数
		ret = (int) ((currentTime - placDt) / (1000 * 60 * 60 * 24));
		return (int)ret;
	}
	
	public String getOutHistory(){
		return this.caseSumNew.getLastHand() == null ? "N": "".equals(caseSumNew.getLastHand().trim())?"N":"Y";
	}

	public String getRiskLevel() {
		return this.caseSumNew.getRiskLevel() == null ?"": "".equals(caseSumNew.getRiskLevel().trim())?"":caseSumNew.getRiskLevel().trim();
	}

	public String getM2RiskLevel() {
		return this.caseSumNew.getM2RiskLevel() == null ?"": "".equals(caseSumNew.getM2RiskLevel().trim())?"":caseSumNew.getM2RiskLevel().trim();
	}

	public void setRiskRuleLevel(String riskLevel){
		getCaseSumNew().setRiskLevel(riskLevel);
		setRiskLevelCheck(riskLevel);
	}

	public String getR1OdFlag(){
		return this.caseSumNew.getR1OdFlag() == null ? "NONE": "".equals(caseSumNew.getR1OdFlag().trim())?"NONE":caseSumNew.getR1OdFlag().trim();
	}
	public String getFinancialProductNme() {
		return this.caseSumNew.getFinancialProductNme() == null ? "NONE": "".equals(caseSumNew.getFinancialProductNme().trim())?"NONE":caseSumNew.getFinancialProductNme().trim();
	}
	
	public String getStateCde(){
		return this.caseSumNew.getStateCde() == null ? "NONE":"".equals(caseSumNew.getStateCde().trim())?"NONE":caseSumNew.getStateCde().trim();
	}
	
	public String getCityCde(){
		return this.caseSumNew.getCityCde() == null ? "NONE":"".equals(caseSumNew.getCityCde().trim())?"NONE":caseSumNew.getCityCde().trim();
	}
	
	public String getRegionCde(){
		return this.caseSumNew.getRegionCde() == null ? "NONE":"".equals(caseSumNew.getRegionCde().trim())?"NONE":caseSumNew.getRegionCde().trim();
	}
	
	public double getResidueTotalAmt(){
		return (this.caseSumNew.getResidueTotalAmt() == null) ? 0d : this.caseSumNew.getResidueTotalAmt().doubleValue();
	}
	
	public double getTotalOdAmt(){
		return (this.caseSumNew.getTotalOdAmt() == null) ? 0d : this.caseSumNew.getTotalOdAmt().doubleValue();
	}
	
	public double getScoreCard(){
		return (this.caseSumNew.getScoreCard() == null) ? 0d : this.caseSumNew.getScoreCard().doubleValue();
	}

	public double getM2ScoreCard(){

		return (this.caseSumNew.getM2ScoreCard() == null) ?  -1d : this.caseSumNew.getM2ScoreCard().doubleValue();
	}
	
	public String getFalseApplicationMaterials(){
		return this.caseSumNew.getFraudCode() == null ? "N":caseSumNew.getFraudCode().trim().contains("10005")?"Y":"N";
	}
	
	public String getStrawBuying(){
		return this.caseSumNew.getFraudCode() == null ? "N":caseSumNew.getFraudCode().trim().contains("20003")?"Y":"N";
	}
	
	public String getSuspectedOfFraudulentOrganization(){
		return this.caseSumNew.getFraudCode() == null ? "N":caseSumNew.getFraudCode().trim().contains("20002")?"Y":"N";
	}
	
	public String getForgedGreenBooks(){
		return this.caseSumNew.getFraudCode() == null ? "N":caseSumNew.getFraudCode().trim().contains("10004")?"Y":"N";
	}
	
	public String getFakeSignatureOrOneCarTwoLoans(){
		return this.caseSumNew.getFraudCode() == null ? "N":caseSumNew.getFraudCode().trim().contains("20001")?"Y":"N";
	}
	
	public String getFinancialProductId(){
		return this.caseSumNew.getFinancialProductId() == null ? "NONE":"".equals(caseSumNew.getFinancialProductId().trim())?"NONE":caseSumNew.getFinancialProductId().trim();
	}
	
	public String getManualRiskFlag(){
		return this.caseSumNew.getManualRiskFlag() == null ? "NONE":"".equals(caseSumNew.getManualRiskFlag().trim())?"NONE":caseSumNew.getManualRiskFlag().trim();
	}
	
	public String getRepossStatus(){
		return this.caseSumNew.getRepossStatus() == null ? "NONE":"".equals(caseSumNew.getRepossStatus().trim())?"NONE":caseSumNew.getRepossStatus().trim();
	}
	
	public String getFieldTypeFlag(){
		return this.caseSumNew.getFieldTypeFlag() ==  null ? "NONE":"".equals(caseSumNew.getFieldTypeFlag().trim())?"NONE":caseSumNew.getFieldTypeFlag().trim();
	}
	
	public String getAbsFlag(){
		return this.caseSumNew.getAbsFlag() == null ? "N" : "Y".equals(caseSumNew.getAbsFlag().trim())?"Y":"N";
	}
	
	public String getReasonCode(){
		return this.caseSumNew.getReasonCode() == null ? "NONE" : "".equals(caseSumNew.getReasonCode().trim()) ? "NONE" : caseSumNew.getReasonCode().trim();
	}
	
	public String getSpecialCode(){
		return this.caseSumNew.getSpecialCode() == null ? "NONE" : "".equals(caseSumNew.getSpecialCode().trim()) ? "NONE" : caseSumNew.getSpecialCode().trim();
	}
	public String getLowRiskFlag(){
		return this.caseSumNew.getLowRiskFlag() ==null ? "N" : "Y".equals(caseSumNew.getLowRiskFlag().trim())?"Y":"N";
	}
	//add by 20151026
	public String getOutStatus(){
		String outStatus = this.caseSumNew.getOutStatus();
//		logger.error(caseSumNew.getContractNo()+"=====:"+outStatus+":"+caseSumNew.getOutStatus());
		if(outStatus != null){
			if("P".equals(outStatus) || "O".equals(outStatus)){
//				logger.error(caseSumNew.getContractNo()+"=====:"+outStatus+":Y");
				return "Y";
			}else{
//				logger.error(caseSumNew.getContractNo()+"=====:"+outStatus+":N");
				return "N";
			}
		}else{
//			logger.error(caseSumNew.getContractNo()+"=====:"+outStatus+":NN");
			return "N";
		}
	}
	
	public int getOutClosedDate() {
		//外包关闭30天不进入CFV
		String outStatus = this.caseSumNew.getOutStatus();
		if(outStatus != null){
			if("P".equals(outStatus) || "O".equals(outStatus) || "OC".equals(outStatus)){
				return 0;
			}else {
				int ret = 0;
				Date  outClosedDate = this.caseSumNew.getOutClosedDate();
				if(outClosedDate != null){
					long closeTime = outClosedDate.getTime();
					long currentTime = DateUtils.getBusinessDate("0001").getTime();
					//计算差值 返回天数
					ret = (int) ((currentTime - closeTime) / (1000 * 60 * 60 * 24));
					return (int)ret;
				}else{
					return 9999;
				}
			}
		}else{
			return 9999;
		}
	}
	
	public String getManWriteoffColl(){
		return this.caseSumNew.getManWriteoffColl() == null ? "N" : "Y".equals(caseSumNew.getManWriteoffColl().trim())?"Y":"N";
	}
	
	public String getRepairStatus(){
		return this.caseSumNew.getRepairStatus();
	}
	
	public String getOverdueInterestInd() {
		return this.caseSumNew.getOverdueInterestInd();
	}

	public String getSmeFlag() {
		return this.caseSumNew.getSmeFlag() == null ? "N" : "Y".equals(caseSumNew.getSmeFlag().trim())?"Y":"N";
	}
	
	public CaseSumNew getCaseSumNew() {
		return caseSumNew;
	}

	public void setCaseSumNew(CaseSumNew caseSumNew) {
		this.caseSumNew = caseSumNew;
	}

	//add by wusj 20200901
	public String getMortageFlag(){
		return this.caseSumNew.getMortageFlag() == null ? "N" : "Y".equals(caseSumNew.getMortageFlag().trim())?"Y":"N";
	}

	public String getIsPreOutsrc(){
		return this.caseSumNew.getOutStatus() == null ? "N" : "P".equals(caseSumNew.getOutStatus().trim())?"Y":"N";
	}

	public String getIsOutsrc(){
		return this.caseSumNew.getOutStatus() == null ? "N" : "O".equals(caseSumNew.getOutStatus().trim())?"Y":"N";
	}

	/**
	 * 判断是否有M2风险等级
	 * 通过判断M2评分卡分数是否为空或0来确定
	 * @return Y-有M2风险等级 N-无M2风险等级
	 */
	public String getHasM2RiskLevel(){
		BigDecimal m2Score = this.caseSumNew.getM2ScoreCard();
		if (m2Score == null || m2Score.compareTo(BigDecimal.ZERO) == 0) {
			return "N";
		}
		return "Y";
	}

	/**
	 * 判断是否为CFV分流案件
	 * 通过合同号最后一位数字判断:
	 * - 最后一位为奇数返回Y
	 * - 最后一位为偶数返回N
	 * @return Y-是CFV分流案件 N-不是CFV分流案件
	 */
	public String getIsCfvDiverted(){
		if(this.caseSumNew.getContractNo() == null) {
			return "N";
		}
		String contractNo = this.caseSumNew.getContractNo();
		char lastChar = contractNo.charAt(contractNo.length() - 1);
		int lastDigit = Character.getNumericValue(lastChar);
		return lastDigit % 2 == 1 ? "Y" : "N";
	}

	/**
	 * 是否联合贷
	 * @return
	 */
	public String getJlFlag(){
		return this.caseSumNew.getJlFlag() == null ? "N" : "Y".equals(caseSumNew.getJlFlag().trim())?"Y":"N";
	}

	/**
	 * 是否人工打诉讼外包标
	 * @return
	 */
	public String getOutsourceLitigaType() {
		return this.caseSumNew.getOutsourceLitigaType();
	}
}
