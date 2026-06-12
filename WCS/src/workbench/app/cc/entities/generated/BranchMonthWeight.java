/**
 * Created on 2007-5-22
 * Copyright Atos Origin. All rights reserved.
 *
 */
package workbench.app.cc.entities.generated;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * DOCUMENT ME!
 * 
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2007-5-22
 */
public class BranchMonthWeight implements Serializable {

	private String branch;
	private BigDecimal month1Weight;
	private BigDecimal month2Weight;
	private BigDecimal month3Weight;
	
	public String getBranch() {
		return branch;
	}
	public BigDecimal getMonth1Weight() {
		return month1Weight;
	}
	public BigDecimal getMonth2Weight() {
		return month2Weight;
	}
	public BigDecimal getMonth3Weight() {
		return month3Weight;
	}
	public void setBranch(String branch) {
		this.branch = branch;
	}
	public void setMonth1Weight(BigDecimal month1Weight) {
		this.month1Weight = month1Weight;
	}
	public void setMonth2Weight(BigDecimal month2Weight) {
		this.month2Weight = month2Weight;
	}
	public void setMonth3Weight(BigDecimal month3Weight) {
		this.month3Weight = month3Weight;
	}
	
	
}
