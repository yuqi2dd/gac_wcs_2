package workbench.apps.cc.functions.agent.web;

import java.math.BigDecimal;

public class AgentCustActionBean {

	private String agentId;
	private String bankId;
	private String agentName;
	private String agentSeq;
	private String caseId;
	private String cardNo;
	private String custnbr;
	private BigDecimal amount;
	private String dueDate;
	private String faildReason;
	private String custIdnbr;
	private String custName;
	
	private String operator;
	private String createDateTime;
	private String closeDateTime;
	private String contactPerson;
	private String contactRelation;
	private String contactPlace;
	private String commitDate;
	private BigDecimal commitAmount;
	private String actionMethod;
	private String actionCode;
	private String comment;
	
	private String taskId;
	
	
	
	public String getTaskId() {
		return taskId;
	}
	public void setTaskId(String taskId) {
		this.taskId = taskId;
	}
	public String getContactRelation() {
		return contactRelation;
	}
	public void setContactRelation(String contactRelation) {
		this.contactRelation = contactRelation;
	}
	public String getActionCode() {
		return actionCode;
	}
	public void setActionCode(String actionCode) {
		this.actionCode = actionCode;
	}
	public String getActionMethod() {
		return actionMethod;
	}
	public void setActionMethod(String actionMethod) {
		this.actionMethod = actionMethod;
	}
	public String getCloseDateTime() {
		return closeDateTime;
	}
	public void setCloseDateTime(String closeDateTime) {
		this.closeDateTime = closeDateTime;
	}
	public String getComment() {
		return comment;
	}
	public void setComment(String comment) {
		this.comment = comment;
	}
	public BigDecimal getCommitAmount() {
		return commitAmount;
	}
	public void setCommitAmount(BigDecimal commitAmount) {
		this.commitAmount = commitAmount;
	}
	public String getCommitDate() {
		return commitDate;
	}
	public void setCommitDate(String commitDate) {
		this.commitDate = commitDate;
	}
	public String getContactPerson() {
		return contactPerson;
	}
	public void setContactPerson(String contactPerson) {
		this.contactPerson = contactPerson;
	}
	public String getContactPlace() {
		return contactPlace;
	}
	public void setContactPlace(String contactPlace) {
		this.contactPlace = contactPlace;
	}
	public String getCreateDateTime() {
		return createDateTime;
	}
	public void setCreateDateTime(String createDateTime) {
		this.createDateTime = createDateTime;
	}
	public String getOperator() {
		return operator;
	}
	public void setOperator(String operator) {
		this.operator = operator;
	}
	public String getCustIdnbr() {
		return custIdnbr;
	}
	public void setCustIdnbr(String custIdnbr) {
		this.custIdnbr = custIdnbr;
	}
	public String getCustName() {
		return custName;
	}
	public void setCustName(String custName) {
		this.custName = custName;
	}
	public String getBankId() {
		return bankId;
	}
	public void setBankId(String bankId) {
		this.bankId = bankId;
	}
	public String getAgentId() {
		return agentId;
	}
	public void setAgentId(String agentId) {
		this.agentId = agentId;
	}
	public String getAgentName() {
		return agentName;
	}
	public void setAgentName(String agentName) {
		this.agentName = agentName;
	}
	public String getAgentSeq() {
		return agentSeq;
	}
	public void setAgentSeq(String agentSeq) {
		this.agentSeq = agentSeq;
	}
	public BigDecimal getAmount() {
		return amount;
	}
	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}
	public String getCardNo() {
		return cardNo;
	}
	public void setCardNo(String cardNo) {
		this.cardNo = cardNo;
	}
	public String getCaseId() {
		return caseId;
	}
	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}
	public String getCustnbr() {
		return custnbr;
	}
	public void setCustnbr(String custnbr) {
		this.custnbr = custnbr;
	}
	public String getDueDate() {
		return dueDate;
	}
	public void setDueDate(String dueDate) {
		this.dueDate = dueDate;
	}
	public String getFaildReason() {
		return faildReason;
	}
	public void setFaildReason(String faildReason) {
		this.faildReason = faildReason;
	}
}
