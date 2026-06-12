package workbench.apps.cc.functions.agent.web;


public class AgentCustActionInfoBean {

	private String caseId;
	private String faildReason;
	private String agentCode;
	private String acctBank;
	private String custIdNbr;
	private String acctNbr;
	private String accountRebackCode;
	private String agentComment;
	private Integer agentCaseId;
	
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

	public String getAgentCode() {
		return agentCode;
	}

	public void setAgentCode(String agentCode) {
		this.agentCode = agentCode;
	}

	public String getAcctBank() {
		return acctBank;
	}

	public void setAcctBank(String acctBank) {
		this.acctBank = acctBank;
	}

	public String getCustIdNbr() {
		return custIdNbr;
	}

	public void setCustIdNbr(String custIdNbr) {
		this.custIdNbr = custIdNbr;
	}

	public String getAcctNbr() {
		return acctNbr;
	}

	public void setAcctNbr(String acctNbr) {
		this.acctNbr = acctNbr;
	}

	public String getAccountRebackCode() {
		return accountRebackCode;
	}

	public void setAccountRebackCode(String accountRebackCode) {
		this.accountRebackCode = accountRebackCode.trim();
	}

	public String getAgentComment() {
		return agentComment;
	}

	public void setAgentComment(String agentComment) {
		this.agentComment = agentComment;
	}

	public Integer getAgentCaseId() {
		return agentCaseId;
	}

	public void setAgentCaseId(Integer agentCaseId) {
		this.agentCaseId = agentCaseId;
	}
	
	public boolean equals(Object obj) {
		if (!(obj instanceof AgentCustActionInfoBean)) {
			return false;
		}
		AgentCustActionInfoBean inf = (AgentCustActionInfoBean) obj;
		if(inf.getAgentCaseId().compareTo(getAgentCaseId()) == 0 ) {
			return true;
		}
		return false;
	}

	public int hashCode() {
		if(getAgentCaseId() == null) {
			return 17;
		}
		return getAgentCaseId().hashCode();
	}
}
