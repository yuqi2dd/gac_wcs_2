package net.atos.wcs.entity.categoryposition;

/**
 * CategoryPosition entity. @author MyEclipse Persistence Tools
 */

public class CategoryPosition implements java.io.Serializable {

	// Fields

	private CategoryPositionId id;
	private Integer power;

	// Constructors

	/** default constructor */
	public CategoryPosition() {
	}

	/** minimal constructor */
	public CategoryPosition(CategoryPositionId id) {
		this.id = id;
	}

	/** full constructor */
	public CategoryPosition(CategoryPositionId id, Integer power) {
		this.id = id;
		this.power = power;
	}

	// Property accessors

	public CategoryPositionId getId() {
		return this.id;
	}

	public void setId(CategoryPositionId id) {
		this.id = id;
	}

	public Integer getPower() {
		return this.power;
	}

	public void setPower(Integer power) {
		this.power = power;
	}

}