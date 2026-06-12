package net.atos.wcs.entity.contractAsset;
// default package

import java.math.BigDecimal;
import java.util.Date;


/**
 * ContractAssetId entity. @author MyEclipse Persistence Tools
 */

public class ContractAsset  implements java.io.Serializable {


    // Fields    

     private ContractAssetId id;
     private Date executionDte;
     private String insertedBy;
     private String maintenancePolicySts;
     private String makemodelGroupCde;
     private String sourceCode;
     private Date etlDate;
     private BigDecimal jntFincShrgPcnt;

    

    public ContractAssetId getId() {
		return id;
	}

	public void setId(ContractAssetId id) {
		this.id = id;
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

    public String getMaintenancePolicySts() {
        return this.maintenancePolicySts;
    }
    
    public void setMaintenancePolicySts(String maintenancePolicySts) {
        this.maintenancePolicySts = maintenancePolicySts;
    }

    public String getMakemodelGroupCde() {
        return this.makemodelGroupCde;
    }
    
    public void setMakemodelGroupCde(String makemodelGroupCde) {
        this.makemodelGroupCde = makemodelGroupCde;
    }

    public String getSourceCode() {
        return this.sourceCode;
    }
    
    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public Date getEtlDate() {
        return this.etlDate;
    }
    
    public void setEtlDate(Date etlDate) {
        this.etlDate = etlDate;
    }

    public BigDecimal getJntFincShrgPcnt() {
        return jntFincShrgPcnt;
    }

    public void setJntFincShrgPcnt(BigDecimal jntFincShrgPcnt) {
        this.jntFincShrgPcnt = jntFincShrgPcnt;
    }
}