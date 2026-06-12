package net.atos.wcs.entity.outAutoAssign;

/**
 * OCA明细表复合主键
 * @author generated
 */
public class OutAutoAssignOcaId implements java.io.Serializable {

	// Fields
	private String ruleId;      // 规则编号
	private String agentId;     // OCA公司ID
	private String positionId;  // 岗位ID

	// Constructors
	/** default constructor */
	public OutAutoAssignOcaId() {
	}

	/** full constructor */
	public OutAutoAssignOcaId(String ruleId, String agentId, String positionId) {
		this.ruleId = ruleId;
		this.agentId = agentId;
		this.positionId = positionId;
	}

	// Property accessors
	public String getRuleId() {
		return this.ruleId;
	}

	public void setRuleId(String ruleId) {
		this.ruleId = ruleId;
	}

	public String getAgentId() {
		return this.agentId;
	}

	public void setAgentId(String agentId) {
		this.agentId = agentId;
	}

	public String getPositionId() {
		return this.positionId;
	}

	public void setPositionId(String positionId) {
		this.positionId = positionId;
	}

	public boolean equals(Object other) {
		if ((this == other))
			return true;
		if ((other == null))
			return false;
		if (!(other instanceof OutAutoAssignOcaId))
			return false;
		OutAutoAssignOcaId castOther = (OutAutoAssignOcaId) other;

		return ((this.getRuleId() == castOther.getRuleId()) || (this
				.getRuleId() != null && castOther.getRuleId() != null && this
				.getRuleId().equals(castOther.getRuleId())))
				&& ((this.getAgentId() == castOther.getAgentId()) || (this
						.getAgentId() != null
						&& castOther.getAgentId() != null && this
						.getAgentId().equals(castOther.getAgentId())))
				&& ((this.getPositionId() == castOther.getPositionId()) || (this
						.getPositionId() != null
						&& castOther.getPositionId() != null && this
						.getPositionId().equals(castOther.getPositionId())));
	}

	public int hashCode() {
		int result = 17;

		result = 37 * result
				+ (getRuleId() == null ? 0 : this.getRuleId().hashCode());
		result = 37
				* result
				+ (getAgentId() == null ? 0 : this.getAgentId()
						.hashCode());
		result = 37
				* result
				+ (getPositionId() == null ? 0 : this.getPositionId()
						.hashCode());
		return result;
	}
}