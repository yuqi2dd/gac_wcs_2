/*
 * Created on Apr 12, 2007
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.core.java.util;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.util.Properties;

import org.apache.log4j.Logger;

import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.common.web.servlet.WorkbenchContextLoaderServlet;

/**
 * @author Ivan Yang
 * 123
 */
public class WorkbenchConfig {

	static Logger logger = Logger.getLogger(WorkbenchConfig.class);

	public static final String RESOURCE_PATH = "resourcePath";

	public static final String WORKBENCH_PATH = "workbenchPath";

	public static final String WCS_ATTACHMENT_PATH = "WCSATMTBasePath";
	
	public static final String WCS_ATTACHMENT_PACKAGE_PATH = "WCSATMTPackagePath";
	
	public static final String WCS_AGENT_ATTACH_PATH = "AgentAttachPath";
	
	public static final String PROPERTIE_FILE = "path.properties";

	private static String rootPath = null;

	private static String workbenchPath = null;
	private static String wcsatmtPath = null;
	private static String wcsAtmtPackagePath = null; 
	private static String agentAttachPath = null; 
	private static String version = "1.6.10.2759_20140909A";
	
	private static String init(String key) throws FileNotFoundException,
			IOException {
		Properties properties = new Properties();
		ClassLoader loader = Thread.currentThread().getContextClassLoader();
		InputStream in = loader.getResourceAsStream(PROPERTIE_FILE);
		if (in == null)
			in = loader.getResourceAsStream("/" + PROPERTIE_FILE);
		properties.load(in);
		String value = properties.getProperty(key);
		if (value == null)
			throw new IllegalArgumentException("Not config the path:" + key);
		logger.info("Path Initialized [" + key + "/" + value + "]");
		return value;
	}

	public static String getResourcePath() {
		try {
			if (rootPath == null) {
				//ClassLoader loader = Thread.currentThread().getContextClassLoader();
				if(WorkbenchContextLoaderServlet.getWorkbenchServletContext()==null)
					rootPath = pathWrap(URLDecoder.decode(Thread.currentThread().getContextClassLoader().getResource("/").getPath(), "UTF-8"), init(RESOURCE_PATH));
				rootPath = pathWrap(URLDecoder.decode(WorkbenchContextLoaderServlet.getWorkbenchServletContext().getRealPath("/") + "/WEB-INF/classes", "UTF-8"), init(RESOURCE_PATH));
			}
			return rootPath;
		} catch (Exception e) {
			throw Exceptions.source(e);
		}
	}

	public static String getResourcePath(String subdirectory) {
		if (subdirectory == null)
			return getResourcePath();
		return pathWrap(getResourcePath(), subdirectory);
	}

	public static String getWorkbenchPath() {
		try {
			if (workbenchPath == null)
				workbenchPath = init(WORKBENCH_PATH);
			return workbenchPath;
		} catch (Exception e) {
			throw Exceptions.source(e);
		}
	}
	public static String getAgentCheckPath() {
		try {
			if (agentAttachPath == null)
				agentAttachPath = init(WCS_AGENT_ATTACH_PATH);
			return agentAttachPath;
		} catch (Exception e) {
			throw Exceptions.source(e);
		}
	}
	
	public static String getWCSATMTPackagePath() {
		try {
			if (wcsAtmtPackagePath == null)
				wcsAtmtPackagePath = init(WCS_ATTACHMENT_PACKAGE_PATH);
			return wcsAtmtPackagePath;
		} catch (Exception e) {
			throw Exceptions.source(e);
		}
	}
	
	public static String getWCSATMTPath() {
		try {
			if (wcsatmtPath == null)
				wcsatmtPath = init(WCS_ATTACHMENT_PATH);
			return wcsatmtPath;
		} catch (Exception e) {
			throw Exceptions.source(e);
		}
	}
	
	public static String getWorkbenchPath(String subdirectory) {
		if (subdirectory == null)
			return getWorkbenchPath();
		return pathWrap(getWorkbenchPath(), subdirectory);
	}
	
	public static String getVersion() {
		return version;
	}

	private static String pathWrap(String path, String subPath) {
		String tempPath = path + "/" + subPath;
		int i = 0;
		i = tempPath.length();
		while (true) {
			tempPath = tempPath.replaceAll("\\\\", "/");
			if (i == tempPath.length())
				break;
			else
				i = tempPath.length();
		}
		i = tempPath.length();
		while (true) {
			tempPath = tempPath.replaceAll("//", "/");
			if (i == tempPath.length())
				break;
			else
				i = tempPath.length();
		}
		return tempPath;
	}
	public static void toBeDel(String[] args) {
//		System.out.println(getResourcePath());
//		System.out.println(WorkbenchConfig.getWorkbenchPath("/"));
		System.out.println(getVersion());
	}
}