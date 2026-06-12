package net.atos.wcs.entity.cmsvalidate;

/**
 * CustomerValidate entity - BD_CMS_CUSTOMER_VALIDATE
 * CMS客户验证信息表
 */
public class CustomerValidate implements java.io.Serializable {

	// Fields
	
	private String id;
	private String contractId;
	private String businessPartnerId;
	private String businessPartnerRoleCde;
	private String phoneTypeCde;
	private String isValidate;
	private String isSmsDefault;
	private String phoneSeq;
	private String addressTypeCde;
	private String addressSeq;
	private String emailSeq;
	private String emailTypeCde;
	private String defautlPhoneNo;
	private String isMailingDefault;
	private String defautlAddressDetail;
    private String caseId;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

    public String getCaseId() {
        return caseId;
    }
    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

	public String getContractId() {
		return this.contractId;
	}

	public void setContractId(String contractId) {
		this.contractId = contractId;
	}

	public String getBusinessPartnerId() {
		return this.businessPartnerId;
	}

	public void setBusinessPartnerId(String businessPartnerId) {
		this.businessPartnerId = businessPartnerId;
	}

	public String getBusinessPartnerRoleCde() {
		return this.businessPartnerRoleCde;
	}

	public void setBusinessPartnerRoleCde(String businessPartnerRoleCde) {
		this.businessPartnerRoleCde = businessPartnerRoleCde;
	}

	public String getPhoneTypeCde() {
		return this.phoneTypeCde;
	}

	public void setPhoneTypeCde(String phoneTypeCde) {
		this.phoneTypeCde = phoneTypeCde;
	}

	public String getIsValidate() {
		return this.isValidate;
	}

	public void setIsValidate(String isValidate) {
		this.isValidate = isValidate;
	}

	public String getIsSmsDefault() {
		return this.isSmsDefault;
	}

	public void setIsSmsDefault(String isSmsDefault) {
		this.isSmsDefault = isSmsDefault;
	}

	public String getPhoneSeq() {
		return this.phoneSeq;
	}

	public void setPhoneSeq(String phoneSeq) {
		this.phoneSeq = phoneSeq;
	}

	public String getAddressTypeCde() {
		return this.addressTypeCde;
	}

	public void setAddressTypeCde(String addressTypeCde) {
		this.addressTypeCde = addressTypeCde;
	}

	public String getAddressSeq() {
		return this.addressSeq;
	}

	public void setAddressSeq(String addressSeq) {
		this.addressSeq = addressSeq;
	}

	public String getEmailSeq() {
		return this.emailSeq;
	}

	public void setEmailSeq(String emailSeq) {
		this.emailSeq = emailSeq;
	}

	public String getEmailTypeCde() {
		return this.emailTypeCde;
	}

	public void setEmailTypeCde(String emailTypeCde) {
		this.emailTypeCde = emailTypeCde;
	}

	public String getDefautlPhoneNo() {
		return this.defautlPhoneNo;
	}

	public void setDefautlPhoneNo(String defautlPhoneNo) {
		this.defautlPhoneNo = defautlPhoneNo;
	}

	public String getIsMailingDefault() {
		return this.isMailingDefault;
	}

	public void setIsMailingDefault(String isMailingDefault) {
		this.isMailingDefault = isMailingDefault;
	}

	public String getDefautlAddressDetail() {
		return this.defautlAddressDetail;
	}

	public void setDefautlAddressDetail(String defautlAddressDetail) {
		this.defautlAddressDetail = defautlAddressDetail;
	}
}

