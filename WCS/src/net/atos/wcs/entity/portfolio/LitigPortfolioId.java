package net.atos.wcs.entity.portfolio;

/**
 * LitigPortfolioId entity. @author MyEclipse Persistence Tools
 */

public class LitigPortfolioId implements java.io.Serializable {

	// Fields

	private String taskId;
	private Integer stage;

	// Constructors

	/** default constructor */
	public LitigPortfolioId() {
	}

	/** full constructor */
	public LitigPortfolioId(String taskId, Integer stage) {
		this.taskId = taskId;
		this.stage = stage;
	}

	// Property accessors

	public String getTaskId() {
		return this.taskId;
	}

	public void setTaskId(String taskId) {
		this.taskId = taskId;
	}

	public Integer getStage() {
		return this.stage;
	}

	public void setStage(Integer stage) {
		this.stage = stage;
	}

	public boolean equals(Object other) {
		if ((this == other))
			return true;
		if ((other == null))
			return false;
		if (!(other instanceof LitigPortfolioId))
			return false;
		LitigPortfolioId castOther = (LitigPortfolioId) other;

		return ((this.getTaskId() == castOther.getTaskId()) || (this
				.getTaskId() != null && castOther.getTaskId() != null && this
				.getTaskId().equals(castOther.getTaskId())))
				&& ((this.getStage() == castOther.getStage()) || (this
						.getStage() != null && castOther.getStage() != null && this
						.getStage().equals(castOther.getStage())));
	}

	public int hashCode() {
		int result = 17;

		result = 37 * result
				+ (getTaskId() == null ? 0 : this.getTaskId().hashCode());
		result = 37 * result
				+ (getStage() == null ? 0 : this.getStage().hashCode());
		return result;
	}

}