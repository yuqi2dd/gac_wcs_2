package net.atos.wcs.entity.gl;

import java.math.BigDecimal;
import java.util.Date;


/**
 * GlViewId entity. @author MyEclipse Persistence Tools
 */

public class GlView  implements java.io.Serializable {


    // Fields    

    private Long contractId;
    private String externalContractNbr;
    private Date contractStartDte;
    private Date contractEndDte;
    private Long financialProductId;
    private String assetConditionCde;
    private Integer contractTrm;
    private String assetBrandCde;
    private String loanClassificationCde;
    private String pmsDealerNbr;
    private String ddAccountNbr;
    private String gsafcAccountNbr;
    private String repossStatus;	//收车状态（N未收车，Y已收车，P已放车）
    private String jlFlag;//联合贷标识
    private BigDecimal jntFincShrgPcnt;//联合贷资方银行出资比例

    // Constructors

    /** default constructor */
    public GlView() {
    }

	/** minimal constructor */
    public GlView(Long contractId) {
        this.contractId = contractId;
    }
    
    /** full constructor */
    public GlView(Long contractId, String externalContractNbr, Date contractStartDte, Long financialProductId, String assetConditionCde, Integer contractTrm, String assetBrandCde, String loanClassificationCde, String pmsDealerNbr) {
        this.contractId = contractId;
        this.externalContractNbr = externalContractNbr;
        this.contractStartDte = contractStartDte;
        this.financialProductId = financialProductId;
        this.assetConditionCde = assetConditionCde;
        this.contractTrm = contractTrm;
        this.assetBrandCde = assetBrandCde;
        this.loanClassificationCde = loanClassificationCde;
        this.pmsDealerNbr = pmsDealerNbr;
    }

   
    // Property accessors

    public Long getContractId() {
        return this.contractId;
    }
    
    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public String getExternalContractNbr() {
        return this.externalContractNbr;
    }
    
    public void setExternalContractNbr(String externalContractNbr) {
        this.externalContractNbr = externalContractNbr;
    }

    public Date getContractStartDte() {
        return this.contractStartDte;
    }
    
    public void setContractStartDte(Date contractStartDte) {
        this.contractStartDte = contractStartDte;
    }
    
    public Date getContractEndDte() {
		return contractEndDte;
	}

	public void setContractEndDte(Date contractEndDte) {
		this.contractEndDte = contractEndDte;
	}

	public Long getFinancialProductId() {
        return this.financialProductId;
    }
    
    public void setFinancialProductId(Long financialProductId) {
        this.financialProductId = financialProductId;
    }

    public String getAssetConditionCde() {
        return this.assetConditionCde;
    }
    
    public void setAssetConditionCde(String assetConditionCde) {
        this.assetConditionCde = assetConditionCde;
    }

    public Integer getContractTrm() {
        return this.contractTrm;
    }
    
    public void setContractTrm(Integer contractTrm) {
        this.contractTrm = contractTrm;
    }

    public String getAssetBrandCde() {
        return this.assetBrandCde;
    }
    
    public void setAssetBrandCde(String assetBrandCde) {
        this.assetBrandCde = assetBrandCde;
    }

    public String getLoanClassificationCde() {
        return this.loanClassificationCde;
    }
    
    public void setLoanClassificationCde(String loanClassificationCde) {
        this.loanClassificationCde = loanClassificationCde;
    }

    public String getPmsDealerNbr() {
        return this.pmsDealerNbr;
    }
    
    public void setPmsDealerNbr(String pmsDealerNbr) {
        this.pmsDealerNbr = pmsDealerNbr;
    }

    public String getDdAccountNbr() {
		return ddAccountNbr;
	}

	public void setDdAccountNbr(String ddAccountNbr) {
		this.ddAccountNbr = ddAccountNbr;
	}

	public String getGsafcAccountNbr() {
		return gsafcAccountNbr;
	}

	public void setGsafcAccountNbr(String gsafcAccountNbr) {
		this.gsafcAccountNbr = gsafcAccountNbr;
	}

	public String getRepossStatus() {
		return repossStatus;
	}

	public void setRepossStatus(String repossStatus) {
		this.repossStatus = repossStatus;
	}

    public String getJlFlag() {
        return jlFlag;
    }

    public void setJlFlag(String jlFlag) {
        this.jlFlag = jlFlag;
    }

    public BigDecimal getJntFincShrgPcnt() {
        return jntFincShrgPcnt;
    }

    public void setJntFincShrgPcnt(BigDecimal jntFincShrgPcnt) {
        this.jntFincShrgPcnt = jntFincShrgPcnt;
    }

    public boolean equals(Object other) {
         if ( (this == other ) ) return true;
		 if ( (other == null ) ) return false;
		 if ( !(other instanceof GlView) ) return false;
		 GlView castOther = ( GlView ) other; 
         
		 return ( (this.getContractId()==castOther.getContractId()) || ( this.getContractId()!=null && castOther.getContractId()!=null && this.getContractId().equals(castOther.getContractId()) ) )
 && ( (this.getExternalContractNbr()==castOther.getExternalContractNbr()) || ( this.getExternalContractNbr()!=null && castOther.getExternalContractNbr()!=null && this.getExternalContractNbr().equals(castOther.getExternalContractNbr()) ) )
 && ( (this.getContractStartDte()==castOther.getContractStartDte()) || ( this.getContractStartDte()!=null && castOther.getContractStartDte()!=null && this.getContractStartDte().equals(castOther.getContractStartDte()) ) )
 && ( (this.getFinancialProductId()==castOther.getFinancialProductId()) || ( this.getFinancialProductId()!=null && castOther.getFinancialProductId()!=null && this.getFinancialProductId().equals(castOther.getFinancialProductId()) ) )
 && ( (this.getAssetConditionCde()==castOther.getAssetConditionCde()) || ( this.getAssetConditionCde()!=null && castOther.getAssetConditionCde()!=null && this.getAssetConditionCde().equals(castOther.getAssetConditionCde()) ) )
 && ( (this.getContractTrm()==castOther.getContractTrm()) || ( this.getContractTrm()!=null && castOther.getContractTrm()!=null && this.getContractTrm().equals(castOther.getContractTrm()) ) )
 && ( (this.getAssetBrandCde()==castOther.getAssetBrandCde()) || ( this.getAssetBrandCde()!=null && castOther.getAssetBrandCde()!=null && this.getAssetBrandCde().equals(castOther.getAssetBrandCde()) ) )
 && ( (this.getLoanClassificationCde()==castOther.getLoanClassificationCde()) || ( this.getLoanClassificationCde()!=null && castOther.getLoanClassificationCde()!=null && this.getLoanClassificationCde().equals(castOther.getLoanClassificationCde()) ) )
 && ( (this.getPmsDealerNbr()==castOther.getPmsDealerNbr()) || ( this.getPmsDealerNbr()!=null && castOther.getPmsDealerNbr()!=null && this.getPmsDealerNbr().equals(castOther.getPmsDealerNbr()) ) )
 && ( (this.getDdAccountNbr()==castOther.getDdAccountNbr()) || ( this.getDdAccountNbr()!=null && castOther.getDdAccountNbr()!=null && this.getDdAccountNbr().equals(castOther.getDdAccountNbr()) ) )
 && ( (this.getGsafcAccountNbr()==castOther.getGsafcAccountNbr()) || ( this.getGsafcAccountNbr()!=null && castOther.getGsafcAccountNbr()!=null && this.getGsafcAccountNbr().equals(castOther.getGsafcAccountNbr()) ) )
 && ( (this.getRepossStatus()==castOther.getRepossStatus()) || ( this.getRepossStatus()!=null && castOther.getRepossStatus()!=null && this.getRepossStatus().equals(castOther.getRepossStatus()) ) )
 && ( (this.getJlFlag()==castOther.getJlFlag()) || ( this.getJlFlag()!=null && castOther.getJlFlag()!=null && this.getJlFlag().equals(castOther.getJlFlag()) ) )
 && ( (this.getJntFincShrgPcnt()==castOther.getJntFincShrgPcnt()) || ( this.getJntFincShrgPcnt()!=null && castOther.getJntFincShrgPcnt()!=null && this.getJntFincShrgPcnt().equals(castOther.getJntFincShrgPcnt()) ) );
   }
   
   public int hashCode() {
         int result = 17;
         
         result = 37 * result + ( getContractId() == null ? 0 : this.getContractId().hashCode() );
         result = 37 * result + ( getExternalContractNbr() == null ? 0 : this.getExternalContractNbr().hashCode() );
         result = 37 * result + ( getContractStartDte() == null ? 0 : this.getContractStartDte().hashCode() );
         result = 37 * result + ( getFinancialProductId() == null ? 0 : this.getFinancialProductId().hashCode() );
         result = 37 * result + ( getAssetConditionCde() == null ? 0 : this.getAssetConditionCde().hashCode() );
         result = 37 * result + ( getContractTrm() == null ? 0 : this.getContractTrm().hashCode() );
         result = 37 * result + ( getAssetBrandCde() == null ? 0 : this.getAssetBrandCde().hashCode() );
         result = 37 * result + ( getLoanClassificationCde() == null ? 0 : this.getLoanClassificationCde().hashCode() );
         result = 37 * result + ( getPmsDealerNbr() == null ? 0 : this.getPmsDealerNbr().hashCode() );
         return result;
   }   





}