package workbench.functions.security;

import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;

public class SessionCleanListener implements HttpSessionListener{
	
	public void sessionCreated(HttpSessionEvent arg0) {
	}

	public void sessionDestroyed(HttpSessionEvent event) {
		SessionManager.deletesession((String)event.getSession().getAttribute("sessionid"));		
	}

}
