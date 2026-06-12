package net.atos.wcs.entity.fieldcity;

import java.util.Date;

/**
 * FieldCity entity. @author MyEclipse Persistence Tools
 */

public class FieldCity implements java.io.Serializable {

	private FieldCityId id;
	private String cityName;
	private String updateBy;
	private java.sql.Timestamp updateTime;
	private Integer power;
	private String isController;
	public FieldCityId getId() {
		return id;
	}
	public void setId(FieldCityId id) {
		this.id = id;
	}
	public String getUpdateBy() {
		return updateBy;
	}
	public void setUpdateBy(String updateBy) {
		this.updateBy = updateBy;
	}
	public java.sql.Timestamp getUpdateTime() {
		return updateTime;
	}
	public void setUpdateTime(java.sql.Timestamp updateTime) {
		this.updateTime = updateTime;
	}
	public Integer getPower() {
		return power;
	}
	public void setPower(Integer power) {
		this.power = power;
	}
	public String getCityName() {
		return cityName;
	}
	public void setCityName(String cityName) {
		this.cityName = cityName;
	}
	public String getIsController() {
		return isController;
	}
	public void setIsController(String isController) {
		this.isController = isController;
	}
	
}