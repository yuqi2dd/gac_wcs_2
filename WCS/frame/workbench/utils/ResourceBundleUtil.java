package workbench.utils;

import java.util.Iterator;
import java.util.List;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

import org.hibernate.JDBCException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.i18n.LocaleContextHolder;

import workbench.core.i18n.WebContextLocaleUtils;
import workbench.exceptions.global.exceptions.CommonException;
import workbench.functions.security.AuthenticateException;

public class ResourceBundleUtil
{
	public static final String errorBase = "ErrorCodeResources";
	public static final String base="workbench_strings";
	public static final ResourceBundle errorResourceBundle = ResourceBundle.getBundle(errorBase,LocaleContextHolder.getLocale());
	//public static final ResourceBundle resourceBundle=ResourceBundle.getBundle(base,LocaleContextHolder.getLocale());
	private static final Logger logger = LoggerFactory.getLogger(ResourceBundleUtil.class);	
	
	public static String getString(String key)
	{
		ResourceBundle resourceBundle=ResourceBundle.getBundle(base,WebContextLocaleUtils.getWebContextLocale());
		String value = "";
		try
		{
			value = resourceBundle.getString(key);
		} 
		catch (MissingResourceException e)
		{
			// TODO: handle exception
			logger.error("",e);
			value = "!"+key+"!";
		}
		return value;
	}
	public static String getErrorCode(String code)
	{
		String value = "";
		try
		{
			value = errorResourceBundle.getString(code);
		} 
		catch (MissingResourceException e)
		{
			// TODO: handle exception
			logger.error("",e);
			value = errorResourceBundle.getString("global.err_unknown") + " " + code;
		}
		return value;
	}
	
	public static String getErrorMessage(Throwable t){
		
		if(t instanceof CommonException){
			return getWholeErrorCode((CommonException)t);
		}else if(t instanceof JDBCException){
			String name = t.getClass().getName();
			name = name.substring(name.lastIndexOf(".")+1);
			return getErrorCode("db.err_"+name);
		}else if(t instanceof AuthenticateException)
		{
			return getErrorCode("auth.err_invalid_user");
		}else if(t instanceof RuntimeException){
			if(t.getCause()!=null&&(t.getCause() instanceof CommonException))
			   return getWholeErrorCode((CommonException)t.getCause());
			logger.error("",t);
			return getErrorCode("sysError");
		}
		logger.error("",t);
		return t.getMessage();
	}
	public  static String getWholeErrorCode(CommonException t){
		String errorCode=getErrorCode(((CommonException)t).getErrorCode());
		List paras=((CommonException)t).getParams();
		if(paras!=null){
			for(Iterator it=paras.iterator();it.hasNext();){
				Object obj=it.next();
				if(obj!=null)
				   errorCode=errorCode+"|"+obj.toString();
			}
			
		}
		return errorCode;
	}
	public static void toBeDel(String[] args)
	{
		System.out.println(getString("message.error.title"));
	}
}
