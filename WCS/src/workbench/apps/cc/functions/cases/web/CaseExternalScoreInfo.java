package workbench.apps.cc.functions.cases.web;


public class CaseExternalScoreInfo {
	private String faildReason ="";
	private int lineNum;
	private String contractNo;
	private int externalScore;
	
	public String getContractNo() {
		return contractNo;
	}
	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}
	public int getExternalScore() {
		return externalScore;
	}
	public void setExternalScore(int externalScore) {
		this.externalScore = externalScore;
	}

	public String getFaildReason() {
		return faildReason;
	}
	public void setFaildReason(String faildReason) {
		this.faildReason = faildReason;
	}
	public int getLineNum() {
		return lineNum;
	}
	public void setLineNum(int lineNum) {
		this.lineNum = lineNum;
	}
	

}
