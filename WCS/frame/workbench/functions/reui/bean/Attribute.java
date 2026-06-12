package workbench.functions.reui.bean;

import java.io.Serializable;

import workbench.functions.reui.BaseParamType;



/**
 * 
 * 描述一个实体的属性
 * 
 * @author CN01665
 *
 */
public class Attribute implements Serializable{

	private static final long serialVersionUID = -7172675792573460250L;
	
	private String description;
	private String note;//注释
	private Entity entity;//实体
	private String attr;//属性名
	private String unit;//单位
	private String enumKey;//可选项
	private BaseParamType paramType;
	private String dataType;//数据类型 校验合法性使用
	
	public String getDataType() {
		return dataType;
	}
	public void setDataType(String dataType) {
		this.dataType = dataType;
	}
	public BaseParamType getParamType() {
		return paramType;
	}
	public void setParamType(BaseParamType paramType) {
		this.paramType = paramType;
	}
	public String getAttr() {
		return attr;
	}
	public void setAttr(String attr) {
		this.attr = attr;
	}
	public Entity getEntity() {
		return entity;
	}
	public void setEntity(Entity entity) {
		this.entity = entity;
	}
	public String getNote() {
		return note;
	}
	public void setNote(String note) {
		this.note = note;
	}
	public String getEnumKey() {
		return enumKey;
	}
	public void setEnumKey(String enumKey) {
		this.enumKey = enumKey;
	}
	public String getUnit() {
		return unit;
	}
	public void setUnit(String unit) {
		this.unit = unit;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	
}
