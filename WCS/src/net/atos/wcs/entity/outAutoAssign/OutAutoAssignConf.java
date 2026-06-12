package net.atos.wcs.entity.outAutoAssign;

import java.util.Date;

/**
 * 自动派案规则配置实体
 * @author generated
 */
public class OutAutoAssignConf implements java.io.Serializable {

	// Fields
	private String id;                      // 规则编号
	private Integer overdueDdStart;         // 逾期天数始
	private Integer overdueDdEnd;           // 逾期天数止
	private String placType;                // 外包方式
	private String weightCondition;         // 权重条件：HAND_TYPE-手别,RISK_LEVEL-风险等级,OUTSRC_AMT-外包金额总数,OUTSRC_CNT-外包合同总数
	private String weightScope;             // 权重口径：CURRENT_MONTH-当月存量,CURRENT_DAY-当日存量
	private Date returnDate;                // 退案日期
	private Integer assignFrequency;        // 派案频次
	private String createBy;                // 创建人
	private Date createTime;                // 创建时间
	private String updateBy;                // 更新人
	private Date updateTime;                // 更新时间
	private String status;                  // 状态

	// Constructors
	/** default constructor */
	public OutAutoAssignConf() {
	}

	/** full constructor */
	public OutAutoAssignConf(String id, Integer overdueDdStart, Integer overdueDdEnd,
			String placType, String weightCondition, String weightScope, Date returnDate, Integer assignFrequency,
			String createBy, Date createTime, String updateBy, Date updateTime,
			String status) {
		this.id = id;
		this.overdueDdStart = overdueDdStart;
		this.overdueDdEnd = overdueDdEnd;
		this.placType = placType;
		this.weightCondition = weightCondition;
		this.weightScope = weightScope;
		this.returnDate = returnDate;
		this.assignFrequency = assignFrequency;
		this.createBy = createBy;
		this.createTime = createTime;
		this.updateBy = updateBy;
		this.updateTime = updateTime;
		this.status = status;
	}

	// Property accessors
	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Integer getOverdueDdStart() {
		return this.overdueDdStart;
	}

	public void setOverdueDdStart(Integer overdueDdStart) {
		this.overdueDdStart = overdueDdStart;
	}

	public Integer getOverdueDdEnd() {
		return this.overdueDdEnd;
	}

	public void setOverdueDdEnd(Integer overdueDdEnd) {
		this.overdueDdEnd = overdueDdEnd;
	}

	public String getPlacType() {
		return this.placType;
	}

	public void setPlacType(String placType) {
		this.placType = placType;
	}

	public String getWeightCondition() {
		return this.weightCondition;
	}

	public void setWeightCondition(String weightCondition) {
		this.weightCondition = weightCondition;
	}

	public String getWeightScope() {
		return this.weightScope;
	}

	public void setWeightScope(String weightScope) {
		this.weightScope = weightScope;
	}

	public Date getReturnDate() {
		return this.returnDate;
	}

	public void setReturnDate(Date returnDate) {
		this.returnDate = returnDate;
	}

	public Integer getAssignFrequency() {
		return this.assignFrequency;
	}

	public void setAssignFrequency(Integer assignFrequency) {
		this.assignFrequency = assignFrequency;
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

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}
}