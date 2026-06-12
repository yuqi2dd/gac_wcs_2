package net.atos.wcs.entity.csuserarea;

/**
 * CsUserAreaId entity. @author MyEclipse Persistence Tools
 */

public class CsUserAreaId implements java.io.Serializable {

	// Fields

	private String userId;
	private String areaCode;
	private String taskCategory;
	private String positionId;
	private Integer odDaysStart;
	private Integer odDaysEnd;
	private String type;
	private String outsourceLitigaFlag;
	
	// Constructors

	/** default constructor */
	public CsUserAreaId() {
	}

	/** full constructor */
	public CsUserAreaId(String userId, String areaCode, String taskCategory,
			String positionId) {
		this.userId = userId;
		this.areaCode = areaCode;
		this.taskCategory = taskCategory;
		this.positionId = positionId;
	}

	// Property accessors

	public String getUserId() {
		return this.userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getAreaCode() {
		return this.areaCode;
	}

	public void setAreaCode(String areaCode) {
		this.areaCode = areaCode;
	}

	public String getTaskCategory() {
		return this.taskCategory;
	}

	public void setTaskCategory(String taskCategory) {
		this.taskCategory = taskCategory;
	}

	public String getPositionId() {
		return this.positionId;
	}

	public void setPositionId(String positionId) {
		this.positionId = positionId;
	}
	
	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public Integer getOdDaysStart() {
		return odDaysStart;
	}

	public void setOdDaysStart(Integer odDaysStart) {
		this.odDaysStart = odDaysStart;
	}

	public Integer getOdDaysEnd() {
		return odDaysEnd;
	}

	public void setOdDaysEnd(Integer odDaysEnd) {
		this.odDaysEnd = odDaysEnd;
	}

	public String getOutsourceLitigaFlag() {
		return outsourceLitigaFlag;
	}

	public void setOutsourceLitigaFlag(String outsourceLitigaFlag) {
		this.outsourceLitigaFlag = outsourceLitigaFlag;
	}

	public boolean equals(Object other) {
		if ((this == other))
			return true;
		if ((other == null))
			return false;
		if (!(other instanceof CsUserAreaId))
			return false;
		CsUserAreaId castOther = (CsUserAreaId) other;

		return ((this.getUserId() == castOther.getUserId()) || (this
				.getUserId() != null && castOther.getUserId() != null && this
				.getUserId().equals(castOther.getUserId())))
				&& ((this.getAreaCode() == castOther.getAreaCode()) || (this
						.getAreaCode() != null
						&& castOther.getAreaCode() != null && this
						.getAreaCode().equals(castOther.getAreaCode())))
				&& ((this.getTaskCategory() == castOther.getTaskCategory()) || (this
						.getTaskCategory() != null
						&& castOther.getTaskCategory() != null && this
						.getTaskCategory().equals(castOther.getTaskCategory())))
				&& ((this.getPositionId() == castOther.getPositionId()) || (this
						.getPositionId() != null
						&& castOther.getPositionId() != null && this
						.getPositionId().equals(castOther.getPositionId()))
				&&(this.getType()==castOther.getType()||
				     (this.getType()!=null&&castOther.getType()!=null&&this.getType().equals(castOther.getType()))));
	}

	public int hashCode() {
		int result = 17;

		result = 37 * result + (getUserId() == null ? 0 : this.getUserId().hashCode());
		result = 37 * result + (getAreaCode() == null ? 0 : this.getAreaCode().hashCode());
		result = 37 * result + (getTaskCategory() == null ? 0 : this.getTaskCategory().hashCode());
		result = 37 * result + (getType() == null ? 0 : this.getType().hashCode());
		result = 37 * result + (getPositionId() == null ? 0 : this.getPositionId().hashCode());
		return result;
	}

}