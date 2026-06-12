package workbench.core.web.spi;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

import org.springframework.aop.framework.ReflectiveMethodInvocation;

import workbench.core.web.WebConstants;
import workbench.exceptions.global.exceptions.Exceptions;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-2-24
 */
public class ActionMethodInvocation extends ReflectiveMethodInvocation{
	public ActionMethodInvocation(Object thisObj, String objectEvent, List interceptors){
		super(null, thisObj, mapToMethod(thisObj.getClass(),objectEvent), new Object[0],
			    thisObj.getClass(), interceptors == null ? Collections.EMPTY_LIST : interceptors);
	}
	
	public ActionMethodInvocation(Object thisObj, Method method, List interceptors){
		super(null, thisObj, method, new Object[0],
			    thisObj.getClass(), interceptors == null ? Collections.EMPTY_LIST : interceptors);		
	}
	
	static Method mapToMethod(Class clazz, String objectEvent){
		try{
			return clazz.getMethod(WebConstants.ACT_PREFIX+objectEvent, new Class[0]);
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
}
