package workbench.apps.cc.functions.cases.legal;

/**
 * 
 * @author CN02532
 * 法催批量退案信息
 */
public class LegalCaseInfo {
	private String caseId;
	private String rebackReason;
	private String faildReason;
	
	public String getCaseId() {
		return caseId;
	}
	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public String getFaildReason() {
		return faildReason;
	}
	public void setFaildReason(String faildReason) {
		this.faildReason = faildReason;
	}
	public String getRebackReason() {
		return rebackReason;
	}
	public void setRebackReason(String rebackReason) {
		this.rebackReason = rebackReason;
	}
	

}
