package com.worldline.wcs.base.jpa.idcardtype;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "ID_CARD_TYPE")
public class IdCardType {

    @Id
    @Column(name = "ID_CARD_CDE", length = 5)
    private String idCardCde;

    @Column(name = "ID_CARD_DSC", length = 100)
    private String idCardDsc;

    @Column(name = "FINLINE_CDE", length = 20)
    private String finlineCde;

    @Column(name = "PBOC_CODE", length = 1)
    private String pbocCode;

    @Column(name = "SHANGHAI_CODE", length = 1)
    private String shanghaiCode;

    @Column(name = "ICBC_CODE", length = 1)
    private String icbcCode;

    @Column(name = "SOURCE_CODE", length = 20)
    private String sourceCode;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ETL_DATE")
    private Date etlDate;

    public String getIdCardCde() {
        return idCardCde;
    }

    public void setIdCardCde(String idCardCde) {
        this.idCardCde = idCardCde;
    }

    public String getIdCardDsc() {
        return idCardDsc;
    }

    public void setIdCardDsc(String idCardDsc) {
        this.idCardDsc = idCardDsc;
    }

    public String getFinlineCde() {
        return finlineCde;
    }

    public void setFinlineCde(String finlineCde) {
        this.finlineCde = finlineCde;
    }

    public String getPbocCode() {
        return pbocCode;
    }

    public void setPbocCode(String pbocCode) {
        this.pbocCode = pbocCode;
    }

    public String getShanghaiCode() {
        return shanghaiCode;
    }

    public void setShanghaiCode(String shanghaiCode) {
        this.shanghaiCode = shanghaiCode;
    }

    public String getIcbcCode() {
        return icbcCode;
    }

    public void setIcbcCode(String icbcCode) {
        this.icbcCode = icbcCode;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public Date getEtlDate() {
        return etlDate;
    }

    public void setEtlDate(Date etlDate) {
        this.etlDate = etlDate;
    }
}
