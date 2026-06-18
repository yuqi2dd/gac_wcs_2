package com.worldline.wcs.base.jpa.cfvfee;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "APP_CFV_FEE_APPLY")
public class CfvFeeApply {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "PROC_INST_ID", length = 32)
    private String procInstId;

    @Column(name = "route_id", nullable = false, length = 64)
    private String routeId;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "parking_Fee")
    private BigDecimal parkingFee;

    @Column(name = "toll_Fee")
    private BigDecimal tollFee;

    @Column(name = "hotel_Fee")
    private BigDecimal hotelFee;

    @Column(name = "refueling_Fee")
    private BigDecimal refuelingFee;

    @Column(name = "other_Fee")
    private BigDecimal otherFee;

    @Column(name = "fee_Demo", length = 500)
    private String feeDemo;

    @Column(name = "old_parking_Fee")
    private BigDecimal oldParkingFee;

    @Column(name = "old_toll_Fee")
    private BigDecimal oldTollFee;

    @Column(name = "old_hotel_Fee")
    private BigDecimal oldHotelFee;

    @Column(name = "old_refueling_Fee")
    private BigDecimal oldRefuelingFee;

    @Column(name = "old_other_Fee")
    private BigDecimal oldOtherFee;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "create_date")
    private Date createDate;

    @Column(name = "state")
    private String state;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getProcInstId() {
        return procInstId;
    }

    public void setProcInstId(String procInstId) {
        this.procInstId = procInstId;
    }

    public String getRouteId() {
        return routeId;
    }

    public void setRouteId(String routeId) {
        this.routeId = routeId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public BigDecimal getParkingFee() {
        return parkingFee;
    }

    public void setParkingFee(BigDecimal parkingFee) {
        this.parkingFee = parkingFee;
    }

    public BigDecimal getTollFee() {
        return tollFee;
    }

    public void setTollFee(BigDecimal tollFee) {
        this.tollFee = tollFee;
    }

    public BigDecimal getHotelFee() {
        return hotelFee;
    }

    public void setHotelFee(BigDecimal hotelFee) {
        this.hotelFee = hotelFee;
    }

    public BigDecimal getRefuelingFee() {
        return refuelingFee;
    }

    public void setRefuelingFee(BigDecimal refuelingFee) {
        this.refuelingFee = refuelingFee;
    }

    public BigDecimal getOtherFee() {
        return otherFee;
    }

    public void setOtherFee(BigDecimal otherFee) {
        this.otherFee = otherFee;
    }

    public String getFeeDemo() {
        return feeDemo;
    }

    public void setFeeDemo(String feeDemo) {
        this.feeDemo = feeDemo;
    }

    public BigDecimal getOldParkingFee() {
        return oldParkingFee;
    }

    public void setOldParkingFee(BigDecimal oldParkingFee) {
        this.oldParkingFee = oldParkingFee;
    }

    public BigDecimal getOldTollFee() {
        return oldTollFee;
    }

    public void setOldTollFee(BigDecimal oldTollFee) {
        this.oldTollFee = oldTollFee;
    }

    public BigDecimal getOldHotelFee() {
        return oldHotelFee;
    }

    public void setOldHotelFee(BigDecimal oldHotelFee) {
        this.oldHotelFee = oldHotelFee;
    }

    public BigDecimal getOldRefuelingFee() {
        return oldRefuelingFee;
    }

    public void setOldRefuelingFee(BigDecimal oldRefuelingFee) {
        this.oldRefuelingFee = oldRefuelingFee;
    }

    public BigDecimal getOldOtherFee() {
        return oldOtherFee;
    }

    public void setOldOtherFee(BigDecimal oldOtherFee) {
        this.oldOtherFee = oldOtherFee;
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }
}
