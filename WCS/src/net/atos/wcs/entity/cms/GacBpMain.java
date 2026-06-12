package net.atos.wcs.entity.cms;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

/**
 * BpMain entity. @author MyEclipse Persistence Tools
 */

public class GacBpMain implements java.io.Serializable {

	// Fields

	private long businessPartnerId;
	private String marketingMaterialInd;
	private String legalStatusCde;
	private String shareInformationInd;
	private String insertedBy;
	private String businessPartnerNme;
	private Date executionDte;
	private String businessPartnerNbr;
	private String suedInd;
	private String exposureInd;
	private String collectionLetterInd;
	private String pmsDealerNbr;
	private String tradeNme;
	private String defaultInd;
	private String customerTyp;
	private String businessPartnerNmeMlg;
	private String bpCofcCde;
	private Long applicationRunningNbr;
	private Long ddRefNbr;
	private GacBpIndividual bpIndividual;
	private Set<GacBpPhone> bpPhones = new HashSet(0);
	private Set<GacBpAddress> bpAddresses = new HashSet(0);

	// Constructors

	/** default constructor */
	public GacBpMain() {
	}

	/** minimal constructor */
	public GacBpMain(long businessPartnerId) {
		this.businessPartnerId = businessPartnerId;
	}

	// Property accessors

	public long getBusinessPartnerId() {
		return this.businessPartnerId;
	}

	public void setBusinessPartnerId(long businessPartnerId) {
		this.businessPartnerId = businessPartnerId;
	}

	public String getMarketingMaterialInd() {
		return this.marketingMaterialInd;
	}

	public void setMarketingMaterialInd(String marketingMaterialInd) {
		this.marketingMaterialInd = marketingMaterialInd;
	}

	public String getLegalStatusCde() {
		return this.legalStatusCde;
	}

	public void setLegalStatusCde(String legalStatusCde) {
		this.legalStatusCde = legalStatusCde;
	}

	public String getShareInformationInd() {
		return this.shareInformationInd;
	}

	public void setShareInformationInd(String shareInformationInd) {
		this.shareInformationInd = shareInformationInd;
	}

	public String getInsertedBy() {
		return this.insertedBy;
	}

	public void setInsertedBy(String insertedBy) {
		this.insertedBy = insertedBy;
	}

	public String getBusinessPartnerNme() {
		return this.businessPartnerNme;
	}

	public void setBusinessPartnerNme(String businessPartnerNme) {
		this.businessPartnerNme = businessPartnerNme;
	}

	public Date getExecutionDte() {
		return this.executionDte;
	}

	public void setExecutionDte(Date executionDte) {
		this.executionDte = executionDte;
	}

	public String getBusinessPartnerNbr() {
		return this.businessPartnerNbr;
	}

	public void setBusinessPartnerNbr(String businessPartnerNbr) {
		this.businessPartnerNbr = businessPartnerNbr;
	}

	public String getSuedInd() {
		return this.suedInd;
	}

	public void setSuedInd(String suedInd) {
		this.suedInd = suedInd;
	}

	public String getExposureInd() {
		return this.exposureInd;
	}

	public void setExposureInd(String exposureInd) {
		this.exposureInd = exposureInd;
	}

	public String getCollectionLetterInd() {
		return this.collectionLetterInd;
	}

	public void setCollectionLetterInd(String collectionLetterInd) {
		this.collectionLetterInd = collectionLetterInd;
	}

	public String getPmsDealerNbr() {
		return this.pmsDealerNbr;
	}

	public void setPmsDealerNbr(String pmsDealerNbr) {
		this.pmsDealerNbr = pmsDealerNbr;
	}

	public String getTradeNme() {
		return this.tradeNme;
	}

	public void setTradeNme(String tradeNme) {
		this.tradeNme = tradeNme;
	}

	public String getDefaultInd() {
		return this.defaultInd;
	}

	public void setDefaultInd(String defaultInd) {
		this.defaultInd = defaultInd;
	}

	public String getCustomerTyp() {
		return this.customerTyp;
	}

	public void setCustomerTyp(String customerTyp) {
		this.customerTyp = customerTyp;
	}

	public String getBusinessPartnerNmeMlg() {
		return this.businessPartnerNmeMlg;
	}

	public void setBusinessPartnerNmeMlg(String businessPartnerNmeMlg) {
		this.businessPartnerNmeMlg = businessPartnerNmeMlg;
	}

	public String getBpCofcCde() {
		return this.bpCofcCde;
	}

	public void setBpCofcCde(String bpCofcCde) {
		this.bpCofcCde = bpCofcCde;
	}

	public Long getApplicationRunningNbr() {
		return this.applicationRunningNbr;
	}

	public void setApplicationRunningNbr(Long applicationRunningNbr) {
		this.applicationRunningNbr = applicationRunningNbr;
	}

	public Long getDdRefNbr() {
		return this.ddRefNbr;
	}

	public void setDdRefNbr(Long ddRefNbr) {
		this.ddRefNbr = ddRefNbr;
	}

	public GacBpIndividual getBpIndividual() {
		return bpIndividual;
	}

	public void setBpIndividual(GacBpIndividual bpIndividual) {
		this.bpIndividual = bpIndividual;
	}

	public Set<GacBpPhone> getBpPhones() {
		return bpPhones;
	}

	public void setBpPhones(Set<GacBpPhone> bpPhones) {
		this.bpPhones = bpPhones;
	}

	public Set<GacBpAddress> getBpAddresses() {
		return bpAddresses;
	}

	public void setBpAddresses(Set<GacBpAddress> bpAddresses) {
		this.bpAddresses = bpAddresses;
	}

}