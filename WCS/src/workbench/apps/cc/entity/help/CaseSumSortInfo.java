/**
 * Created on 2007-4-4
 * Copyright Atos Origin. All rights reserved.
 *
 */
package workbench.apps.cc.entity.help;

/**
 * DOCUMENT ME!
 * 
 * 
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2007-4-4
 */
public class CaseSumSortInfo implements Comparable{
	
	private String caseId;

	private double totalAmountDue;

	public String getCaseId() {
		return caseId;
	}

	public double getTotalAmountDue() {
		return totalAmountDue;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public void setTotalAmountDue(double totalAmountDue) {
		this.totalAmountDue = totalAmountDue;
	}

	public int compareTo(Object o) {
		return compareTo((CaseSumSortInfo)o);
	}
	
	/**
	 * Be carefule!!! this compareTo is totally different from Double#compareTo(Double another).
	 * @param anotherInfo
	 * @return
	 */
	public int compareTo(CaseSumSortInfo anotherInfo) {
		return Double.compare(anotherInfo.getTotalAmountDue(),this.totalAmountDue);
	}
	
	public String toString() {
		return "caseId:"+this.getCaseId() +"totalAmountDue:"+this.getTotalAmountDue();
	}
}
