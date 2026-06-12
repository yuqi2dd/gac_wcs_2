package workbench.functions.security;

import java.util.Hashtable;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.utils.DateUtils;

/**
 * What's the usage...
 */
public class SessionManager {

	static Log logger = LogFactory.getLog(SessionManager.class);

	protected static Map sessions = new Hashtable();

	public static UserSession getSession(String sessionid) {
		if (sessionid == null)
			throw new AuthenticateException("auth.err_invalid_user");
		return (UserSession) sessions.get(sessionid);
	}

	/**
	 * create a new session related with a user
	 * 
	 * @param userName
	 * @return sessionid
	 */
	public synchronized  static String createsession(String userName) {
		String sessionid = userName + String.valueOf(100 * Math.random());// random  number
		UserSession usersession = new UserSession();
		usersession.id = sessionid;
		usersession.userName = userName;
		usersession.loginTime = System.currentTimeMillis();

		sessions.put(sessionid, usersession);
		return sessionid;
//		return userName;
	}
	public synchronized  static String generateSessionId(String userName) {
		String sessionid = userName +DateUtils.getSysDate("yyyyMMddHHmmss");// random  number
		return sessionid;
	}

	public synchronized static void deletesession(String sessionid) {
		sessions.remove(sessionid);
		logger.info("remove session:" + sessionid);
	}

}
