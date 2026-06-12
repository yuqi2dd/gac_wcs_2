package workbench.functions.common.services;

public class UserToken {
	private String userId;
	private long token;
	public long getToken() {
		return token;
	}
	public void setToken(long time) {
		this.token = time;
	}
	public UserToken(String userId, long time) {
		super();
		this.userId = userId;
		this.token = time;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	
	public String toString() {
		// TODO Auto-generated method stub
		return "userId:"+getUserId()+";token:"+getToken();
	}
	
}

