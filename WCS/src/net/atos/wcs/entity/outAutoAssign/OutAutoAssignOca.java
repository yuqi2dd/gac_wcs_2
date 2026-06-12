package net.atos.wcs.entity.outAutoAssign;

import java.util.Date;

/**
 * OCA明细表实体
 * @author generated
 */
public class OutAutoAssignOca implements java.io.Serializable {

	// Fields
	private OutAutoAssignOcaId id;     // 复合主键
	private Integer weight;            // 权重
	private String createBy;           // 创建人
	private Date createTime;           // 创建时间
	private String updateBy;           // 更新人
	private Date updateTime;           // 更新时间

	// Constructors
	/** default constructor */
	public OutAutoAssignOca() {
	}

	/** full constructor */
	public OutAutoAssignOca(OutAutoAssignOcaId id, Integer weight,
			String createBy, Date createTime, String updateBy, Date updateTime) {
		this.id = id;
		this.weight = weight;
		this.createBy = createBy;
		this.createTime = createTime;
		this.updateBy = updateBy;
		this.updateTime = updateTime;
	}

	// Property accessors
	public OutAutoAssignOcaId getId() {
		return this.id;
	}

	public void setId(OutAutoAssignOcaId id) {
		this.id = id;
	}

	public Integer getWeight() {
		return this.weight;
	}

	public void setWeight(Integer weight) {
		this.weight = weight;
	}

	public String getCreateBy() {
		return this.createBy;
	}

	public void setCreateBy(String createBy) {
		this.createBy = createBy;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getUpdateBy() {
		return this.updateBy;
	}

	public void setUpdateBy(String updateBy) {
		this.updateBy = updateBy;
	}

	public Date getUpdateTime() {
		return this.updateTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}
}