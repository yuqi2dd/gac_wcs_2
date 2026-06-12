/*
 * Created on 2005¦~9¤ë30¤é
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package workbench.functions.security;


import java.util.HashMap;
import java.util.LinkedList;
/**
 * @author Administrator
 *
 * TODO To change the template for this generated type comment go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
public class UserSession {
	protected String id;
    protected String userName;
    protected long loginTime;
    protected HashMap sessionProperties;

    protected LinkedList positionItems;
    public UserSession() {
    }

    public LinkedList getPositionItems() {
		return positionItems;
	}

	public void setPositionItems(LinkedList positionItems) {
		this.positionItems = positionItems;
	}


  

    public void logEvent()
    {
        
    }

	public HashMap getSessionProperties() {
		return sessionProperties;
	}

	public void setSessionProperties(HashMap sessionProperties) {
		this.sessionProperties = sessionProperties;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public long getLoginTime() {
		return loginTime;
	}

	public void setLoginTime(long loginTime) {
		this.loginTime = loginTime;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}
}
