/**
 * 
 */
package workbench.entites.helper;

/**
 * DOCUMENT ME!
 * 
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2006-7-17
 */
public class UserStat implements Comparable, IStat {
	private String userId;

	private int caseCount = 0;
	
	private Double weight;
	
	private String managelevel;

	public String getManagelevel() {
		return managelevel;
	}

	public void setManagelevel(String managelevel) {
		this.managelevel = managelevel;
	}

	public int getCaseCount() {
		return caseCount;
	}

	public void setCaseCount(int caseCount) {
		this.caseCount = caseCount;
	}
	
	public void addCaseCount(int caseCount) {
		this.caseCount += caseCount;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public int compareTo(UserStat userSat) {
		updateWeight();
//		userSat.updateWeight();
		return weight.compareTo(userSat.getWeight());
	}

	public int compareTo(Object o) {
		return compareTo((UserStat) o);
	}
	
	public Double getWeight(){
		if(weight == null) updateWeight();
		return weight;
	}
	
	public void updateWeight(){
		weight = new Double(caseCount);
	}

	public String getKey() {
		return getUserId();
	}
}
