package com.worldline.wcs.base.jpa.carinfo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_CARINFO_IMPORT_LOG")
public class CarInfoImportLog {

    @Id
    @Column(name = "ID", length = 42)
    private String id;

    @Column(name = "CONTRACT_NO", length = 20)
    private String contractNo;

    @Column(name = "VEHICLE_NO", length = 12)
    private String vehicleNo;

    @Column(name = "VIN_NBR", length = 60)
    private String vinNbr;

    @Column(name = "ENGINE_NO", length = 60)
    private String engineNo;

    @Column(name = "IMP_USER", length = 60)
    private String impUser;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_TIME")
    private Date createTime;

    @Column(name = "IMP_FILENAME", length = 60)
    private String impFilename;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public String getVehicleNo() {
        return vehicleNo;
    }

    public void setVehicleNo(String vehicleNo) {
        this.vehicleNo = vehicleNo;
    }

    public String getVinNbr() {
        return vinNbr;
    }

    public void setVinNbr(String vinNbr) {
        this.vinNbr = vinNbr;
    }

    public String getEngineNo() {
        return engineNo;
    }

    public void setEngineNo(String engineNo) {
        this.engineNo = engineNo;
    }

    public String getImpUser() {
        return impUser;
    }

    public void setImpUser(String impUser) {
        this.impUser = impUser;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getImpFilename() {
        return impFilename;
    }

    public void setImpFilename(String impFilename) {
        this.impFilename = impFilename;
    }
}
