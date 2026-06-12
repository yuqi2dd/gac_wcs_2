package workbench.apps.cc.functions.agent.web;

import java.util.Date;
import java.util.List;


public class AgentCaseTransferImportBean {

	private String caseId;
	private String faildReason;
	private String agentCode;
	private String acctBank;
	private String custIdNbr;
	private String acctNbr;
	private String taskTypeId;
	private Date dueDate;
	private String strDueDate;
	private String batchNumber;
	private Integer agentCaseId;
	
	private String taskId;
	private List  hxAcctList;
	private boolean isInAgent;
	private String batchId;
	
	private Integer agentHand3;
	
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
    
	public String getTaskTypeId() {
		return taskTypeId;
	}

	public void setTaskTypeId(String taskTypeId) {
		this.taskTypeId = taskTypeId;
	}

	public Date getDueDate() {
		return dueDate;
	}

	public void setDueDate(Date dueDate) {
		this.dueDate = dueDate;
	}

	public String getBatchNumber() {
		return batchNumber;
	}

	public void setBatchNumber(String batchNumber) {
		this.batchNumber = batchNumber;
	}	

	public boolean isInAgent() {
		return isInAgent;
	}

	public void setInAgent(boolean isInAgent) {
		this.isInAgent = isInAgent;
	}
	
	public String getBatchId() {
		return batchId;
	}

	public void setBatchId(String batchId) {
		this.batchId = batchId;
	}

	public Integer getAgentCaseId() {
		return agentCaseId;
	}

	public void setAgentCaseId(Integer agentCaseId) {
		this.agentCaseId = agentCaseId;
	}	
	
	public String getTaskId() {
		return taskId;
	}

	public void setTaskId(String taskId) {
		this.taskId = taskId;
	}	

	public String getStrDueDate() {
		return strDueDate;
	}

	public void setStrDueDate(String strDueDate) {
		this.strDueDate = strDueDate;
	}

	public List getHxAcctList() {
		return hxAcctList;
	}

	public void setHxAcctList(List hxAcctList) {
		this.hxAcctList = hxAcctList;
	}

	public Integer getAgentHand3() {
		return agentHand3;
	}

	public void setAgentHand3(Integer agentHand3) {
		this.agentHand3 = agentHand3;
	}

	public boolean equals(Object obj) {
		if (!(obj instanceof AgentCaseTransferImportBean)) {
			return false;
		}
		AgentCaseTransferImportBean inf = (AgentCaseTransferImportBean) obj;
		if(inf.getFaildReason() != null){
		    return false;
		}
		//if(inf.getAgentCaseId().compareTo(getAgentCaseId()) == 0 ) {
		if(inf.getCaseId().compareTo(getCaseId()) == 0 ) {
			return true;
		}
		return false;
	}

	public int hashCode() {
		//if(getAgentCaseId() == null) {
		if(getCaseId() == null) {
			return 17;
		}
		//return getAgentCaseId().hashCode();
		return getCaseId().hashCode();
	}	
}
