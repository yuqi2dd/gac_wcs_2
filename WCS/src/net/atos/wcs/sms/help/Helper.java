package net.atos.wcs.sms.help;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import workbench.utils.DateFormatUtils;

public class Helper {
	public static final Map TOKEN_MAP = Collections.synchronizedMap(new HashMap());

	public static Map getTokenMap() {
		return TOKEN_MAP;
	}
	private static String generateToken(String serverTokenKey){
		String token = serverTokenKey + DateFormatUtils.getSysDate("ddHHmmssSSS");
		getTokenMap().put(serverTokenKey, token);
		return token;
	}
	public static String genToken(String userId, String actionName) {
		return generateToken(userId+actionName);
	}
	
	public static boolean isTokenOk(String pageToken, String serverTokenKey) {
		if(pageToken == null)
			return false;
		if(pageToken.equals(getTokenMap().get(serverTokenKey))){
			generateToken(serverTokenKey);
			return true;
		}
		return false;
	}
	public static boolean isNullOrEmpty(String str){
		if(str == null)
			return true;
		else if("".equals(str))
			return true;
		else
			return false;
	}
}
