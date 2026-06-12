package net.atos.wcs.entity.cms;

import java.util.Date;

/**
 * GacBpRole entity. @author MyEclipse Persistence Tools
 */

public class GacBpRole implements java.io.Serializable {

	// Fields

	private GacBpRoleId id;
	private Date roleFromDte;
	private Date roleToDte;
	private String correspondenceInd;
	private Date executionDte;
	private String insertedBy;
	private String approvedInd;
	private Short chartPriorityRnk;
	private String activateInd;
	private String selfRegInd;
	private String selfInsInd;
	private Double insuranceCommPct;
	private String assetRegistrationInd;
	private String activatedInd;
	private String clearingCde;
	private String cityCde;
	private String stateCde;
	private String noteDsc;
	private Double avgFamilyIncome;
	private String lrGuaranteeInd;
	private String dealerNetoffInd;
	private String guaranteeMethodCde;

	// Constructors

	/** default constructor */
	public GacBpRole() {
	}

	/** minimal constructor */
	public GacBpRole(GacBpRoleId id) {
		this.id = id;
	}

	/** full constructor */
	public GacBpRole(GacBpRoleId id, Date roleFromDte, Date roleToDte,
			String correspondenceInd, Date executionDte, String insertedBy,
			String approvedInd, Short chartPriorityRnk, String activateInd,
			String selfRegInd, String selfInsInd, Double insuranceCommPct,
			String assetRegistrationInd, String activatedInd,
			String clearingCde, String cityCde, String stateCde,
			String noteDsc, Double avgFamilyIncome, String lrGuaranteeInd,
			String dealerNetoffInd, String guaranteeMethodCde) {
		this.id = id;
		this.roleFromDte = roleFromDte;
		this.roleToDte = roleToDte;
		this.correspondenceInd = correspondenceInd;
		this.executionDte = executionDte;
		this.insertedBy = insertedBy;
		this.approvedInd = approvedInd;
		this.chartPriorityRnk = chartPriorityRnk;
		this.activateInd = activateInd;
		this.selfRegInd = selfRegInd;
		this.selfInsInd = selfInsInd;
		this.insuranceCommPct = insuranceCommPct;
		this.assetRegistrationInd = assetRegistrationInd;
		this.activatedInd = activatedInd;
		this.clearingCde = clearingCde;
		this.cityCde = cityCde;
		this.stateCde = stateCde;
		this.noteDsc = noteDsc;
		this.avgFamilyIncome = avgFamilyIncome;
		this.lrGuaranteeInd = lrGuaranteeInd;
		this.dealerNetoffInd = dealerNetoffInd;
		this.guaranteeMethodCde = guaranteeMethodCde;
	}

	// Property accessors

	public GacBpRoleId getId() {
		return this.id;
	}

	public void setId(GacBpRoleId id) {
		this.id = id;
	}

	public Date getRoleFromDte() {
		return this.roleFromDte;
	}

	public void setRoleFromDte(Date roleFromDte) {
		this.roleFromDte = roleFromDte;
	}

	public Date getRoleToDte() {
		return this.roleToDte;
	}

	public void setRoleToDte(Date roleToDte) {
		this.roleToDte = roleToDte;
	}

	public String getCorrespondenceInd() {
		return this.correspondenceInd;
	}

	public void setCorrespondenceInd(String correspondenceInd) {
		this.correspondenceInd = correspondenceInd;
	}

	public Date getExecutionDte() {
		return this.executionDte;
	}

	public void setExecutionDte(Date executionDte) {
		this.executionDte = executionDte;
	}

	public String getInsertedBy() {
		return this.insertedBy;
	}

	public void setInsertedBy(String insertedBy) {
		this.insertedBy = insertedBy;
	}

	public String getApprovedInd() {
		return this.approvedInd;
	}

	public void setApprovedInd(String approvedInd) {
		this.approvedInd = approvedInd;
	}

	public Short getChartPriorityRnk() {
		return this.chartPriorityRnk;
	}

	public void setChartPriorityRnk(Short chartPriorityRnk) {
		this.chartPriorityRnk = chartPriorityRnk;
	}

	public String getActivateInd() {
		return this.activateInd;
	}

	public void setActivateInd(String activateInd) {
		this.activateInd = activateInd;
	}

	public String getSelfRegInd() {
		return this.selfRegInd;
	}

	public void setSelfRegInd(String selfRegInd) {
		this.selfRegInd = selfRegInd;
	}

	public String getSelfInsInd() {
		return this.selfInsInd;
	}

	public void setSelfInsInd(String selfInsInd) {
		this.selfInsInd = selfInsInd;
	}

	public Double getInsuranceCommPct() {
		return this.insuranceCommPct;
	}

	public void setInsuranceCommPct(Double insuranceCommPct) {
		this.insuranceCommPct = insuranceCommPct;
	}

	public String getAssetRegistrationInd() {
		return this.assetRegistrationInd;
	}

	public void setAssetRegistrationInd(String assetRegistrationInd) {
		this.assetRegistrationInd = assetRegistrationInd;
	}

	public String getActivatedInd() {
		return this.activatedInd;
	}

	public void setActivatedInd(String activatedInd) {
		this.activatedInd = activatedInd;
	}

	public String getClearingCde() {
		return this.clearingCde;
	}

	public void setClearingCde(String clearingCde) {
		this.clearingCde = clearingCde;
	}

	public String getCityCde() {
		return this.cityCde;
	}

	public void setCityCde(String cityCde) {
		this.cityCde = cityCde;
	}

	public String getStateCde() {
		return this.stateCde;
	}

	public void setStateCde(String stateCde) {
		this.stateCde = stateCde;
	}

	public String getNoteDsc() {
		return this.noteDsc;
	}

	public void setNoteDsc(String noteDsc) {
		this.noteDsc = noteDsc;
	}

	public Double getAvgFamilyIncome() {
		return this.avgFamilyIncome;
	}

	public void setAvgFamilyIncome(Double avgFamilyIncome) {
		this.avgFamilyIncome = avgFamilyIncome;
	}

	public String getLrGuaranteeInd() {
		return this.lrGuaranteeInd;
	}

	public void setLrGuaranteeInd(String lrGuaranteeInd) {
		this.lrGuaranteeInd = lrGuaranteeInd;
	}

	public String getDealerNetoffInd() {
		return this.dealerNetoffInd;
	}

	public void setDealerNetoffInd(String dealerNetoffInd) {
		this.dealerNetoffInd = dealerNetoffInd;
	}

	public String getGuaranteeMethodCde() {
		return this.guaranteeMethodCde;
	}

	public void setGuaranteeMethodCde(String guaranteeMethodCde) {
		this.guaranteeMethodCde = guaranteeMethodCde;
	}

}