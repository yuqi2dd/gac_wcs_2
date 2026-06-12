/**
 * 
 */
package workbench.utils;

import workbench.core.java.util.GenericBean;
import workbench.exceptions.global.exceptions.Exceptions;

/**
 * DOCUMENT ME!
 * 
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2007-4-5
 */
public abstract class BeanUtils  extends org.springframework.beans.BeanUtils{

	/**
	 * Copy properties exception the properties for hibernate lazy loading.
	 * @param source
	 * @param target
	 */
	public static  void copyPropertiesExceptionHibernateLazy(Object source, Object target) {
		String[] ignoreProperties = { "class", "callbacks", "callback",
				"hibernateLazyInitializer" };
		BeanUtils.copyProperties(source, target, ignoreProperties);
	}
	
	/**
	 * Clean object with cglib proxy object.
	 * @param orig
	 * @return
	 */
	public static  Object cleanObject(Object orig) {
		Object dest = null;
		String className = orig.getClass().getName();
		className = className.substring(0, className.indexOf("$$"));
		try {
			dest = Class.forName(className).newInstance();
		} catch (Exception e) {
			throw Exceptions.source(e);
		}
		// dest = orig.getClass().newInstance();
		String[] ignoreProperties = { "class", "callbacks", "callback",
				"hibernateLazyInitializer" };
		BeanUtils.copyProperties(orig, dest, ignoreProperties);
		return dest;
	}
	public static Object getPropertyValue(Object entity,String propName){
		//Object value=null;
		GenericBean obj=new GenericBean(entity);
		return obj.safeGetPropertyValue(propName);
	
	}
	
	
	
}
