package net.atos.wcs.entity.csuserarea;
import net.atos.wcs.entity.csuserarea.CsUserAreaId;

/**
 * CsUserArea entity. @author MyEclipse Persistence Tools
 */

public class CsUserArea implements java.io.Serializable {

	// Fields

	private CsUserAreaId id;

	
	
	// Constructors

	/** default constructor */
	public CsUserArea() {
	}

	/** full constructor */
	public CsUserArea(CsUserAreaId id) {
		this.id = id;
	}

	// Property accessors

	public CsUserAreaId getId() {
		return this.id;
	}

	public void setId(CsUserAreaId id) {
		this.id = id;
	}

}