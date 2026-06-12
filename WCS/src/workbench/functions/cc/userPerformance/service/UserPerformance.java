package workbench.functions.cc.userPerformance.service;
import java.util.Map;
import java.util.HashMap;
/**
 * user performance object
 * @author CN02150
 * @Time Nov 19, 2008
 */
public class UserPerformance {
	private String userId;
	private String positionId;
	private int activeCaseCount=0;//活动的案件数
	private int pendingCaseCount=0;//待处理的案件数
	private int workedCaseCount=0;//处理过的任务数
	private int totalCaseCount=0;//案件汇总
	private int satisfiedCaseCount=0;//满意的案件
	private int newCaseCount=0;//新入案件
	private int shiftCaseCount=0;//转出案件
	private int moniCaseCount=0;//监控中案件
	private String showName;
	private Map map=new HashMap();
	//private String workedCaseCount;
	
	public void mapAdd(String id,String value){
		map.put(id, value);
	}
	
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getPositionId() {
		return positionId;
	}
	public void setPositionId(String positionId) {
		this.positionId = positionId;
	}
	public int getActiveCaseCount() {
		return activeCaseCount;
	}
	public void setActiveCaseCount(int activeCaseCount) {
		this.activeCaseCount = activeCaseCount;
	}
	public int getPendingCaseCount() {
		return pendingCaseCount;
	}
	public void setPendingCaseCount(int pendingCaseCount) {
		this.pendingCaseCount = pendingCaseCount;
	}
	public int getWorkedCaseCount() {
		return workedCaseCount;
	}
	public void setWorkedCaseCount(int workedCaseCount) {
		this.workedCaseCount = workedCaseCount;
	}
	public int getTotalCaseCount() {
		return totalCaseCount;
	}
	public void setTotalCaseCount(int totalCaseCount) {
		this.totalCaseCount = totalCaseCount;
	}
	public int getSatisfiedCaseCount() {
		return satisfiedCaseCount;
	}
	public void setSatisfiedCaseCount(int satisfiedCaseCount) {
		this.satisfiedCaseCount = satisfiedCaseCount;
	}
	public int getNewCaseCount() {
		return newCaseCount;
	}
	public void setNewCaseCount(int newCaseCount) {
		this.newCaseCount = newCaseCount;
	}
	public int getShiftCaseCount() {
		return shiftCaseCount;
	}
	public void setShiftCaseCount(int shiftCaseCount) {
		this.shiftCaseCount = shiftCaseCount;
	}
	public int getMoniCaseCount() {
		return moniCaseCount;
	}
	public void setMoniCaseCount(int moniCaseCount) {
		this.moniCaseCount = moniCaseCount;
	}
	public String getShowName() {
		return showName;
	}
	public void setShowName(String showName) {
		this.showName = showName;
	}
	public Map getMap() {
		return map;
	}
	public void setMap(Map map) {
		this.map = map;
	}
	
	
	
	
}
