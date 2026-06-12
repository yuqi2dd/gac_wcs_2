package workbench.apps.cc.functions.agent.services;

public class AgentHandlerCounter {
	
	private boolean scuccess = true;
	private int totalCount = 0;
	private int checkErrorCount = 0;
	private int savedCount = 0;
	private int savedErrorCount =0;
	private int savedSingleCount = 0;
	private int timeOutCount = 0;
	private boolean timeOut = false;
	
	public boolean isTimeOut() {
		return timeOut;
	}

	public void setTimeOut(boolean timeOut) {
		this.timeOut = timeOut;
	}

	public int getSavedSingleCount() {
		return savedSingleCount;
	}
	
	public void setSavedSingleCount(int savedSingleCount) {
		this.savedSingleCount = savedSingleCount;
	}
	
	
	public void addSavedSingleCount(int count) {
		this.savedSingleCount  = this.savedSingleCount + count;
	}
	public int getCheckErrorCount() {
		return checkErrorCount;
	}
	public void setCheckErrorCount(int checkErrorCount) {
		this.checkErrorCount = checkErrorCount;
	}
	public int getSavedCount() {
		return savedCount;
	}
	public void setSavedCount(int savedCount) {
		this.savedCount = savedCount;
	}
	public int getSavedErrorCount() {
		return savedErrorCount;
	}
	public void setSavedErrorCount(int savedErrorCount) {
		this.savedErrorCount = savedErrorCount;
	}
	public boolean isScuccess() {
		return scuccess;
	}
	public void setScuccess(boolean scuccess) {
		this.scuccess = scuccess;
	}
	public int getTotalCount() {
		return totalCount;
	}
	public void setTotalCount(int totalCount) {
		this.totalCount = totalCount;
	}

	
	public void addSavedCount(){
		this.savedCount ++;
	}
	public void addSavedCount(int number){
		savedCount = this.savedCount + number;
	}
	
	public void addSavedErrorCount(){
		this.savedErrorCount++;
	}
	
	public void addcheckErrorCount(){
		this.checkErrorCount++;
	}

	public int getTimeOutCount() {
		return timeOutCount;
	}

	public void setTimeOutCount(int timeOutCount) {
		this.timeOutCount = timeOutCount;
	}
	
	public void addTimeOutCount() {
		this.timeOutCount++;
	}
	

}
