package net.atos.wcs.entity.outsource;

import java.util.Date;

/**
 * CtOutsourceCity entity. @author MyEclipse Persistence Tools
 */

public class OutsourceCity implements java.io.Serializable {

	// Fields

	private OutsourceCityId id;
	private String cityName;
	private String updateBy;
	private java.sql.Timestamp updateTime;
	private Integer powerOne;
	private Integer powerTwo;
	private Integer powerThr;
	private Integer powerFour;
	private Integer powerFive;
	private Integer powerSix;
	private Integer powerSeven;
	private Integer powerEight;

	// Constructors

	/** default constructor */
	public OutsourceCity() {
	}

	// Property accessors

	public OutsourceCityId getId() {
		return this.id;
	}

	public void setId(OutsourceCityId id) {
		this.id = id;
	}

	public String getCityName() {
		return this.cityName;
	}

	public void setCityName(String cityName) {
		this.cityName = cityName;
	}

	public String getUpdateBy() {
		return this.updateBy;
	}

	public void setUpdateBy(String updateBy) {
		this.updateBy = updateBy;
	}

	public java.sql.Timestamp getUpdateTime() {
		return this.updateTime;
	}

	public void setUpdateTime(java.sql.Timestamp updateTime) {
		this.updateTime = updateTime;
	}

	public Integer getPowerOne() {
		return powerOne;
	}

	public void setPowerOne(Integer powerOne) {
		this.powerOne = powerOne;
	}

	public Integer getPowerTwo() {
		return powerTwo;
	}

	public void setPowerTwo(Integer powerTwo) {
		this.powerTwo = powerTwo;
	}

	public Integer getPowerThr() {
		return powerThr;
	}

	public void setPowerThr(Integer powerThr) {
		this.powerThr = powerThr;
	}

	public Integer getPowerFour() {
		return powerFour;
	}

	public void setPowerFour(Integer powerFour) {
		this.powerFour = powerFour;
	}

	public Integer getPowerFive() {
		return powerFive;
	}

	public void setPowerFive(Integer powerFive) {
		this.powerFive = powerFive;
	}

	public Integer getPowerSix() {
		return powerSix;
	}

	public void setPowerSix(Integer powerSix) {
		this.powerSix = powerSix;
	}

	public Integer getPowerSeven() {
		return powerSeven;
	}

	public void setPowerSeven(Integer powerSeven) {
		this.powerSeven = powerSeven;
	}

	public Integer getPowerEight() {
		return powerEight;
	}

	public void setPowerEight(Integer powerEight) {
		this.powerEight = powerEight;
	}
	

}