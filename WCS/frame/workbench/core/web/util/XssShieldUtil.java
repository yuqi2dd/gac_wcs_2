package workbench.core.web.util;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringEscapeUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import workbench.core.web.struts.XssAndSqlHttpServletRequestWrapper;

@SuppressWarnings({"rawtypes","unchecked"})
public class XssShieldUtil {

	private static XssShieldUtil _inst = null;
	private static Object _obj = new Object();
	private static final Logger logger = LoggerFactory.getLogger(XssAndSqlHttpServletRequestWrapper.class);	
	
	
	private static List OP_LIST = new ArrayList();
	private static List PARAM_NAME_LIST = new ArrayList();
	private XssShieldUtil(){
		OP_LIST.add("=");
		OP_LIST.add("<");
		OP_LIST.add(">");
		OP_LIST.add("<=");
		OP_LIST.add(">=");
		OP_LIST.add("in");
		OP_LIST.add("not in");
		OP_LIST.add("like");
		PARAM_NAME_LIST.add("redirect");
		PARAM_NAME_LIST.add("REDIRECT_URL");
		PARAM_NAME_LIST.add("id");
	}
	public static XssShieldUtil getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new XssShieldUtil();
			}
		}
		return _inst;
	}


	public String stripXss(String value) {
		return stripXss(null,value);
	}
	   
	public String stripXss(String name,String value) {
		if(StringUtils.isNotBlank(value)) {
			/**
	         */
			if(StringUtils.isNotBlank(name)){
				if(PARAM_NAME_LIST.contains(name)||(name.startsWith("OP_")&&OP_LIST.contains(value))){
					return value;
				}
			}
			value = StringEscapeUtils.escapeSql(value);
			value = htmlSpecialChars(value);
		}
		return value;
	}
	

	public static String htmlSpecialChars( String s ){
		s = s.replaceAll( "&", "&amp;" );
		s = s.replaceAll( "\"", "&quot;" );
		s = s.replaceAll( "<", "&lt;" );
		s = s.replaceAll( ">", "&gt;" );
		return s;
	}

}

