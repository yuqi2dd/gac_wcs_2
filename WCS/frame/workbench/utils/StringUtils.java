package workbench.utils;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 */
public class StringUtils {
	public static String strip(String s) {
		if (s == null)
			return null;
		s = s.trim();
		if (s.length() <= 0)
			return null;
		return s;
	}

	public static Map removeEmptyString(Map map) {
		Set keyset = map.keySet();
		Iterator it = keyset.iterator();
		Map newMap = new HashMap();
		while (it.hasNext()) {
			String key = (String) it.next();
			Object value = map.get(key);
			if (value instanceof String) {
				if (value.toString().length() > 0) {
					newMap.put(key, value);
				}
			} else
				newMap.put(key, value);
		}
		return newMap;
	}

	public static String[] objectArrToStringArr(Object[] objs) {
		if (objs == null)
			return null;
		String[] str = new String[objs.length];
		for (int i = 0; i < objs.length; i++) {
			Object obj = objs[i];
			if (obj != null)
				str[i] = obj.toString();
			else
				str[i] = "";
		}
		return str;

	}
    public static String objectArrToString(Object[]objs,String operator,boolean isNeedP,String LeftNeedP,String rightP){
    	String result="";
    	if(objs.length==0){
    		return null;
    	}
    	for (int i = 0; i < objs.length; i++) {
			Object obj = objs[i];
			if (obj != null)
				{
				    if(isNeedP)
				    	result = result + LeftNeedP+obj.toString()+rightP+operator;
				    else
				    	result =result+obj.toString()+operator;
				}
			else
				{
				      if(isNeedP)
			    	        result = result + LeftNeedP+""+rightP+operator;
			         else
			    	    result =result+""+operator;
				}
		}
    	
    	return result.substring(0,result.lastIndexOf(operator));
    }
	public static String[] objectArrToStringArr(Object[] objs, int fromIndex) {
		if (objs == null)
			return null;
		String[] str = new String[objs.length - fromIndex];
		for (int i = fromIndex; i < objs.length; i++) {
			Object obj = objs[i];
			if (obj != null)
				str[i - fromIndex] = obj.toString();
			else
				str[i - fromIndex] = "";
		}
		return str;

	}

	public static String[] MapToStringArr(Map map) {
		if (map == null)
			return null;
		String[] str = new String[map.size()];
		Set keySet = map.keySet();
		Iterator it = keySet.iterator();
		int i = 0;
		while (it.hasNext()) {
			String key = (String) it.next();
			Object obj = map.get(key);
			if (obj != null)
				str[i++] = obj.toString();
			else
				str[i++] = "";
		}
		return str;

	}

	public static String getSpaceStr(int len) {
		if (len <= 0)
			return "";
		String space = "";

		for (int i = 0; i < len; i++) {
			space = space + " ";
		}
		return space;
	}

	public static String getZeroStr(int len) {
		if (len <= 0)
			return "";
		String space = "";

		for (int i = 0; i < len; i++) {
			space = space + "0";
		}
		return space;
	}
	
	public static String replaceNull(String s) {
		if(s == null || s.equals("null")){
			s = "";
		}
		return s;
	}
	
	public static boolean isNullOrEmpty(String str){
		if(str == null)
			return true;
		else if("".equals(str.trim()))
			return true;
		else
			return false;
	}
}
