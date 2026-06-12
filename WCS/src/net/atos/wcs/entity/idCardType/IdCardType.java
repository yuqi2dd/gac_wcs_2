package net.atos.wcs.entity.idCardType;


import java.util.Date;


/**
 * IdCardTypeId entity. @author MyEclipse Persistence Tools
 */

public class IdCardType  implements java.io.Serializable {


    // Fields    

     private String idCardCde;
     private String idCardDsc;
     private String finlineCde;
     private String pbocCode;
     private String shanghaiCode;
     private String icbcCode;
     private String sourceCode;
     private Date etlDate;

    public String getIdCardCde() {
        return this.idCardCde;
    }
    
    public void setIdCardCde(String idCardCde) {
        this.idCardCde = idCardCde;
    }

    public String getIdCardDsc() {
        return this.idCardDsc;
    }
    
    public void setIdCardDsc(String idCardDsc) {
        this.idCardDsc = idCardDsc;
    }

    public String getFinlineCde() {
        return this.finlineCde;
    }
    
    public void setFinlineCde(String finlineCde) {
        this.finlineCde = finlineCde;
    }

    public String getPbocCode() {
        return this.pbocCode;
    }
    
    public void setPbocCode(String pbocCode) {
        this.pbocCode = pbocCode;
    }

    public String getShanghaiCode() {
        return this.shanghaiCode;
    }
    
    public void setShanghaiCode(String shanghaiCode) {
        this.shanghaiCode = shanghaiCode;
    }

    public String getIcbcCode() {
        return this.icbcCode;
    }
    
    public void setIcbcCode(String icbcCode) {
        this.icbcCode = icbcCode;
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


}