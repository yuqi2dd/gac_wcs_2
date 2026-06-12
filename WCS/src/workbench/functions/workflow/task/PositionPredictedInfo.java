package workbench.functions.workflow.task;

import java.math.BigDecimal;

/**
 * @author kevinwong
 *
 */
public class PositionPredictedInfo {
	//根据岗位队列权重预算该岗位能分配到的案件数量 四舍五入
	public Integer caseCountPredicted;
	//根据岗位队列权重预算该岗位能分配到的金额总数 四舍五入
	public BigDecimal amtPredicted;
	
	public PositionPredictedInfo() {
		
	}
	
	public PositionPredictedInfo(Integer caseCountPredicted,
			BigDecimal amtPredicted) {
		super();
		this.caseCountPredicted = caseCountPredicted;
		this.amtPredicted = amtPredicted;
	}
	
	public Integer getCaseCountPredicted() {
		return caseCountPredicted;
	}
	public void setCaseCountPredicted(Integer caseCountPredicted) {
		this.caseCountPredicted = caseCountPredicted;
	}
	public BigDecimal getAmtPredicted() {
		return amtPredicted;
	}
	public void setAmtPredicted(BigDecimal amtPredicted) {
		this.amtPredicted = amtPredicted;
	}
	
}
