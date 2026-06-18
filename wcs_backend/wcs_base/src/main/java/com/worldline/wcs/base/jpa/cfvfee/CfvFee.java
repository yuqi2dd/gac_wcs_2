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
@Table(name = "APP_CFV_FEE")
public class CfvFee {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "route_id", nullable = false, length = 64)
    private String routeId;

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

    @Column(name = "create_user_id", nullable = false, length = 20)
    private String createUserId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "create_datetime", nullable = false)
    private Date createDatetime;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRouteId() {
        return routeId;
    }

    public void setRouteId(String routeId) {
        this.routeId = routeId;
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

    public String getCreateUserId() {
        return createUserId;
    }

    public void setCreateUserId(String createUserId) {
        this.createUserId = createUserId;
    }

    public Date getCreateDatetime() {
        return createDatetime;
    }

    public void setCreateDatetime(Date createDatetime) {
        this.createDatetime = createDatetime;
    }
}
