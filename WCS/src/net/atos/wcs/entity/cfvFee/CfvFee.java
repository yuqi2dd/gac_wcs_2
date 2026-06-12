package net.atos.wcs.entity.cfvFee;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;


public class CfvFee implements java.io.Serializable {


	/**
	 * App ∂À  CFVÃÌº”∑—”√
	 */
	private static final long serialVersionUID = 1L;
	private String id;
	private String routeId;
	private BigDecimal parkingFee;
	private BigDecimal tollFee;
	private BigDecimal hotelFee;
	private BigDecimal refuelingFee;
	private BigDecimal otherFee;
	private String feeDemo;
//	private String createPositionId;
	private String createUserId;
	private Timestamp createDatetime;
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getFeeDemo() {
		return feeDemo;
	}
	public void setFeeDemo(String feeDemo) {
		this.feeDemo = feeDemo;
	}
//	public String getCreatePositionId() {
//		return createPositionId;
//	}
//	public void setCreatePositionId(String createPositionId) {
//		this.createPositionId = createPositionId;
//	}
	public String getCreateUserId() {
		return createUserId;
	}
	public void setCreateUserId(String createUserId) {
		this.createUserId = createUserId;
	}
	public Timestamp getCreateDatetime() {
		return createDatetime;
	}
	public void setCreateDatetime(Timestamp createDatetime) {
		this.createDatetime = createDatetime;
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
	
	
	
}