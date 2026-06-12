package workbench.apps.cc.functions.cases.helper;

import java.sql.Timestamp;

public class LastSendInfoHelper {
	
	private Timestamp lastTime;
	private String lastUser;
	private String lastTmp;
	
	public LastSendInfoHelper(String lastUser,String lastTmp,Timestamp lastTime){
		this.lastTime=lastTime;
		this.lastTmp=lastTmp;
		this.lastUser=lastUser;
	}
	public Timestamp getLastTime() {
		return lastTime;
	}
	public void setLastTime(Timestamp lastTime) {
		this.lastTime = lastTime;
	}
	public String getLastUser() {
		return lastUser;
	}
	public void setLastUser(String lastUser) {
		this.lastUser = lastUser;
	}
	public String getLastTmp() {
		return lastTmp;
	}
	public void setLastTmp(String lastTmp) {
		this.lastTmp = lastTmp;
	}
	
	

}
