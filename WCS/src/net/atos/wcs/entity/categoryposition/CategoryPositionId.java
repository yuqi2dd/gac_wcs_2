package net.atos.wcs.entity.categoryposition;

/**
 * CategoryPositionId entity. @author MyEclipse Persistence Tools
 */

public class CategoryPositionId implements java.io.Serializable {

	// Fields

	private String taskCategoryId;
	private String positionId;

	// Constructors

	/** default constructor */
	public CategoryPositionId() {
	}

	/** full constructor */
	public CategoryPositionId(String taskCategoryId, String positionId) {
		this.taskCategoryId = taskCategoryId;
		this.positionId = positionId;
	}

	// Property accessors

	public String getTaskCategoryId() {
		return this.taskCategoryId;
	}

	public void setTaskCategoryId(String taskCategoryId) {
		this.taskCategoryId = taskCategoryId;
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
		if (!(other instanceof CategoryPositionId))
			return false;
		CategoryPositionId castOther = (CategoryPositionId) other;

		return ((this.getTaskCategoryId() == castOther.getTaskCategoryId()) || (this
				.getTaskCategoryId() != null
				&& castOther.getTaskCategoryId() != null && this
				.getTaskCategoryId().equals(castOther.getTaskCategoryId())))
				&& ((this.getPositionId() == castOther.getPositionId()) || (this
						.getPositionId() != null
						&& castOther.getPositionId() != null && this
						.getPositionId().equals(castOther.getPositionId())));
	}

	public int hashCode() {
		int result = 17;

		result = 37
				* result
				+ (getTaskCategoryId() == null ? 0 : this.getTaskCategoryId()
						.hashCode());
		result = 37
				* result
				+ (getPositionId() == null ? 0 : this.getPositionId()
						.hashCode());
		return result;
	}

}