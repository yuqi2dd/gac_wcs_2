package net.atos.wcs.entity.cfvFee;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class CfvFeeApply {

	private String id ;
	private String procInstId;
	private String routeId;
	private String userId;
	private BigDecimal parkingFee;
	private BigDecimal tollFee;
	private BigDecimal hotelFee;
	private BigDecimal refuelingFee;
	private BigDecimal otherFee;
	private String feeDemo;
	
	private BigDecimal oldParkingFee;
	private BigDecimal oldTollFee;
	private BigDecimal oldHotelFee;
	private BigDecimal oldRefuelingFee;
	private BigDecimal oldOtherFee;
	private Timestamp createDate;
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
	public Timestamp getCreateDate() {
		return createDate;
	}
	public void setCreateDate(Timestamp createDate) {
		this.createDate = createDate;
	}
	public String getState() {
		return state;
	}
	public void setState(String state) {
		this.state = state;
	}
	
}
