package workbench.app.cc.entities.hx;

import java.io.Serializable;

public class HXPaymentPriSetting implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 2823541465161449109L;

	private Integer id;

	private Integer hxPrincipal;

	private Integer hxBeginInterest;

	private Integer hxBeginFee;

	private Integer hxAfterInterest;

	private Integer hxAfterFee;

	/**
	 * @return Returns the id.
	 */
	public Integer getId() {
		return id;
	}

	/**
	 * @param id
	 *            The id to set.
	 */
	public void setId(Integer id) {
		this.id = id;
	}

	/**
	 * @return the hxAfterFee
	 */
	public Integer getHxAfterFee() {
		return hxAfterFee;
	}

	/**
	 * @param hxAfterFee the hxAfterFee to set
	 */
	public void setHxAfterFee(Integer hxAfterFee) {
		this.hxAfterFee = hxAfterFee;
	}

	/**
	 * @return the hxAfterInterest
	 */
	public Integer getHxAfterInterest() {
		return hxAfterInterest;
	}

	/**
	 * @param hxAfterInterest the hxAfterInterest to set
	 */
	public void setHxAfterInterest(Integer hxAfterInterest) {
		this.hxAfterInterest = hxAfterInterest;
	}

	/**
	 * @return the hxBeginFee
	 */
	public Integer getHxBeginFee() {
		return hxBeginFee;
	}

	/**
	 * @param hxBeginFee the hxBeginFee to set
	 */
	public void setHxBeginFee(Integer hxBeginFee) {
		this.hxBeginFee = hxBeginFee;
	}

	/**
	 * @return the hxBeginInterest
	 */
	public Integer getHxBeginInterest() {
		return hxBeginInterest;
	}

	/**
	 * @param hxBeginInterest the hxBeginInterest to set
	 */
	public void setHxBeginInterest(Integer hxBeginInterest) {
		this.hxBeginInterest = hxBeginInterest;
	}

	/**
	 * @return the hxPrincipal
	 */
	public Integer getHxPrincipal() {
		return hxPrincipal;
	}

	/**
	 * @param hxPrincipal the hxPrincipal to set
	 */
	public void setHxPrincipal(Integer hxPrincipal) {
		this.hxPrincipal = hxPrincipal;
	}


	
}