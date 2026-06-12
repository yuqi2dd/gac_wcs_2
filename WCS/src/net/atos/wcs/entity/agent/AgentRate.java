package net.atos.wcs.entity.agent;

/**
 * PmAgentRate entity. @author MyEclipse Persistence Tools
 */

public class AgentRate implements java.io.Serializable {

	// Fields

	private String agentId;
	private Double rateFirst;
	private Double rateSecond;
	private Double rateThird;
	private Double rateFour;
	private Double rateFive;
	private Double rateSix;
	private Double rateSeven;
	private Double rateEight;

	// Constructors

	/** default constructor */
	public AgentRate() {
	}

	// Property accessors

	public String getAgentId() {
		return this.agentId;
	}

	public void setAgentId(String agentId) {
		this.agentId = agentId;
	}

	public Double getRateFirst() {
		return this.rateFirst;
	}

	public void setRateFirst(Double rateFirst) {
		this.rateFirst = rateFirst;
	}

	public Double getRateSecond() {
		return this.rateSecond;
	}

	public void setRateSecond(Double rateSecond) {
		this.rateSecond = rateSecond;
	}

	public Double getRateThird() {
		return this.rateThird;
	}

	public void setRateThird(Double rateThird) {
		this.rateThird = rateThird;
	}

	public Double getRateFour() {
		return this.rateFour;
	}

	public void setRateFour(Double rateFour) {
		this.rateFour = rateFour;
	}

	public Double getRateFive() {
		return this.rateFive;
	}

	public void setRateFive(Double rateFive) {
		this.rateFive = rateFive;
	}

	public Double getRateSix() {
		return this.rateSix;
	}

	public void setRateSix(Double rateSix) {
		this.rateSix = rateSix;
	}

	public Double getRateSeven() {
		return this.rateSeven;
	}

	public void setRateSeven(Double rateSeven) {
		this.rateSeven = rateSeven;
	}

	public Double getRateEight() {
		return this.rateEight;
	}

	public void setRateEight(Double rateEight) {
		this.rateEight = rateEight;
	}

}