package net.atos.wcs.cache;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;


public class MyServlet  extends HttpServlet   implements java.io.Serializable{
//	private SmsAutoSendThread smsAutoSendThread;

	private static CacheManager m;
	private static Cache cacheMap;
//	private static Cache ruleMap;
	public MyServlet() {
	}

	public void init() {
		m=CacheManager.create();
		cacheMap = m.getCache("userCache");
//		ruleMap = m.getCache("RuleCache");
		
	}

	public void doGet(HttpServletRequest httpservletrequest,
			HttpServletResponse httpservletresponse) throws ServletException,
			IOException {
	}

	public void destory() {
	}
}
